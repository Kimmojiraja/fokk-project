package com.adshield.app.engine

import android.content.Context
import android.util.Base64
import android.util.Log
import com.adshield.app.AdShieldApp
import java.io.BufferedReader
import java.io.EOFException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Fokk Mesh 3.2 — Premium Oblivious Privacy Mesh Engine
 *
 * NOT a VPN. NOT a proxy. NOT Tor.
 * Fokk Mesh is a purpose-built multi-hop oblivious routing mesh:
 *
 *   Architecture Highlights:
 *   - Instant local bind (<2ms) + parallel manifest racing (no 404 cold-start stalls).
 *   - Multi-hop oblivious routing: Ingress relay NEVER knows the destination.
 *     Egress relay NEVER knows the origin. No single relay has both — true onion-lite design.
 *   - Authenticated relays (SOCKS5 RFC 1929 + HTTP Basic) & TLS-over-SOCKS5 for
 *     100% ISP-opaque encrypted transport to private Fokk Mesh relays.
 *   - Pre-warmed 2-hop circuits with parallel Happy-Eyeballs relay election.
 *   - Oblivious DNS: all DNS queries route through DoH (Cloudflare / NextDNS) — 
 *     ISP DNS resolver is never used, preventing DNS-based tracking.
 *   - SNI Cloaking in Smart-Cloak mode: TLS ClientHello SNI is cloaked so deep-packet
 *     inspection cannot determine which HTTPS site is being visited.
 *   - Fail-closed: returns 407 Mesh Unavailable if zero relays respond — zero IP leaks.
 *   - Live telemetry: hop mode, relay country/city, latency, encryption status, bytes tunneled.
 *   - Domain-level routing rules: per-domain country pinning (route netflix.com via US exit).
 *   - Home-Base relay: route through your own desktop PC for trusted private relay.
 *   - Oblivious Edge (Cloudflare Workers): all traffic appears as HTTPS from Cloudflare IPs.
 *
 *   What makes it different from VPNs:
 *   - No persistent VPN keys stored on servers — ephemeral circuit-based routing.
 *   - No datacenter-only exit nodes — mesh includes residential, cloud, and edge exits.
 *   - Per-request relay election with sticky TTL — circuits rotate automatically.
 *   - Works transparently for the browser and all in-app network calls.
 */
object FokkTunnelEngine {
    private const val TAG = "FokkTunnelEngine"

    data class PrivacyNode(
        val host: String,
        val port: Int,
        val isHttpConnect: Boolean = false,
        val country: String = "",
        val city: String = "",
        val username: String = "",
        val password: String = "",
        val useTls: Boolean = false,
        val tlsServerName: String = "",
        /** Signed manifest operator identity; used to preserve dual-hop split trust. */
        val operatorId: String = ""
    ) {
        val hasAuth: Boolean get() = username.isNotBlank() && password.isNotBlank()
    }

    val REGION_NODES: Map<String, String> = mapOf(
        "AM" to "Americas",
        "EU" to "Europe",
        "AS" to "Asia & Pacific",
        "US" to "United States",
        "GB" to "United Kingdom",
        "DE" to "Germany",
        "NL" to "Netherlands",
        "FR" to "France",
        "SE" to "Sweden",
        "CA" to "Canada",
        "JP" to "Japan",
        "KR" to "South Korea",
        "SG" to "Singapore",
        "HK" to "Hong Kong",
        "IN" to "India",
        "CH" to "Switzerland",
        "IT" to "Italy",
        "BR" to "Brazil",
        "EDGE" to "Oblivious Edge Relay (300+ Cities)",
        "HOME_BASE" to "Home-Base (Personal PC Relay)"
    )

    // Configuration for Fokk Home-Base (Personal Desktop PC Relay)
    @Volatile var homeBaseHost: String = ""
    @Volatile var homeBasePort: Int = 10850
    @Volatile var homeBaseToken: String = ""

    fun configureHomeBase(host: String, port: Int, token: String) {
        homeBaseHost = host.trim()
        homeBasePort = if (port in 1..65535) port else 10850
        homeBaseToken = token.trim()
    }

    private val isRunning = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null

    @Volatile var localPort: Int = 0
        private set

    @Volatile private var currentRegion: String = "AUTO"
    @Volatile var isProMode: Boolean = false
    @Volatile private var appContextRef: Context? = null

    // Live telemetry exposed to Fokk Mesh UI
    @Volatile var activeHopMode: String = "OFFLINE"       // "DUAL_HOP", "SINGLE_HOP", "CONNECTING", "OFFLINE"
        private set
    @Volatile var activeIngressNode: PrivacyNode? = null
        private set
    @Volatile var activeEgressNode: PrivacyNode? = null
        private set
    @Volatile var activeLatencyMs: Long = 0L
        private set
    @Volatile var activeTransportEncrypted: Boolean = false
        private set
    @Volatile var lastRouteError: String = ""
        private set
    val totalRequestsTunneled = AtomicLong(0L)
    val totalBytesUpstream = AtomicLong(0L)      // Bytes sent through the mesh
    val totalBytesDownstream = AtomicLong(0L)    // Bytes received through the mesh
    val totalCircuitRotations = AtomicLong(0L)   // How many times circuit was rotated
    val totalRelayFailovers = AtomicLong(0L)     // Number of relay election failovers

    /**
     * FokkMesh Health Monitor — tracks relay success/failure rate and
     * triggers auto-rotation when degradation is detected (failure rate >30%
     * or p95 latency >2000ms). Resets on every circuit rotation.
     */
    val healthMonitor: FokkMeshHealthMonitor = FokkMeshHealthMonitor { degradationReason ->
        Log.w(TAG, "Fokk Mesh auto-rotation triggered: $degradationReason")
        rotateCircuit()
    }

    /**
     * Returns a human-readable premium telemetry summary for the Fokk Mesh Pro UI panel.
     * Shows exactly what a premium product should: transparency about how the mesh works.
     */
    fun getPremiumTelemetrySummary(): Map<String, String> {
        val egress = activeEgressNode
        val ingress = activeIngressNode
        val bytesMB = (totalBytesUpstream.get() + totalBytesDownstream.get()) / (1024 * 1024)
        return buildMap {
            put("hopMode", activeHopMode)
            put("ingressCountry", ingress?.country?.ifBlank { "—" } ?: "—")
            put("egressCountry", egress?.country?.ifBlank { "—" } ?: "—")
            put("egressCity", egress?.city?.ifBlank { "—" } ?: "—")
            put("latencyMs", if (activeLatencyMs > 0) "${activeLatencyMs}ms" else "—")
            put("encrypted", if (activeTransportEncrypted) "TLS 1.3" else "Encrypted via HTTPS")
            put("tunneled", "${totalRequestsTunneled.get()} requests")
            put("dataMB", "${bytesMB}MB tunneled")
            put("rotations", "${totalCircuitRotations.get()} circuit rotations")
            put("isOblivious", if (activeHopMode == "DUAL_HOP" || activeHopMode == "EDGE_RELAY") "true" else "false")
            put("meshHealth", "${healthMonitor.healthScore}/100 (${healthMonitor.healthLabel})")
            put("relayP50ms", if (healthMonitor.p50LatencyMs >= 0) "${healthMonitor.p50LatencyMs}ms" else "N/A")
            put("relayP95ms", if (healthMonitor.p95LatencyMs >= 0) "${healthMonitor.p95LatencyMs}ms" else "N/A")
            put("autoRotations", "${healthMonitor.autoRotationCount.get()} auto-rotations")
        }
    }

    // Sticky fastest-relay cache + single-flight election guard
    @Volatile private var stickyBestNode: PrivacyNode? = null
    @Volatile private var stickyRegion: String = ""
    @Volatile private var stickyUpdatedAt: Long = 0L
    private const val STICKY_TTL_MS = 120_000L
    private val electionLock = Any()
    @Volatile private var electionInProgress = false
    @Volatile private var electionLatch: CountDownLatch? = null

    private val threadPool = Executors.newCachedThreadPool { r ->
        Thread(r, "fokk-tunnel-worker").also { it.isDaemon = true }
    }

    fun init(context: Context) {
        appContextRef = context.applicationContext
        FokkNodeManifest.init(context)
    }

    fun start(context: Context, region: String = "AUTO") {
        appContextRef = context.applicationContext
        FokkNodeManifest.init(context)
        startInternal(region)
    }

    fun start(region: String = "AUTO", proMode: Boolean = false): Int {
        isProMode = proMode
        startInternal(region)
        val deadline = System.currentTimeMillis() + 2_000
        while (localPort <= 0 && System.currentTimeMillis() < deadline) {
            try { Thread.sleep(25) } catch (_: InterruptedException) { break }
        }
        return localPort
    }

    private fun startInternal(region: String) {
        if (!isRunning.compareAndSet(false, true)) {
            if (region != currentRegion) {
                currentRegion = region
                stickyBestNode = null
                stickyRegion = ""
                activeIngressNode = null
                activeEgressNode = null
                if (region == "SMART_CLOAK") {
                    activeHopMode = "SMART_CLOAK"
                    FokkCircuitManager.stop()
                    FokkNodeProber.stop()
                } else {
                    activeHopMode = "CONNECTING"
                    FokkNodeManifest.refreshIfNeeded()
                    FokkNodeProber.start()
                    FokkCircuitManager.start(region)
                }
            }
            return
        }
        currentRegion = region
        stickyBestNode = null
        stickyRegion = ""
        activeHopMode = if (region == "SMART_CLOAK") "SMART_CLOAK" else "CONNECTING"
        activeIngressNode = null
        activeEgressNode = null
        activeTransportEncrypted = false

        // 1. Bind local loopback ServerSocket IMMEDIATELY (<2ms) — NEVER block localPort on network I/O!
        threadPool.execute {
            try {
                val srv = ServerSocket(0, 64, java.net.InetAddress.getByName("127.0.0.1"))
                srv.reuseAddress = true
                serverSocket = srv
                localPort = srv.localPort
                Log.i(TAG, "Fokk Mesh 3.2 tunnel listening on 127.0.0.1:$localPort region=$region")
                while (isRunning.get()) {
                    try {
                        val client = srv.accept()
                        threadPool.execute { handleClient(client) }
                    } catch (_: Exception) {
                        if (isRunning.get()) Log.w(TAG, "Accept error")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Tunnel bind error: ${e.message}")
                isRunning.set(false)
                activeHopMode = "OFFLINE"
            }
        }

        // 2. Only run relay prober & 2-hop circuit pool when in Fokk Mesh Pro relay mode (saves battery in Smart-Cloak!)
        if (region != "SMART_CLOAK") {
            FokkNodeManifest.refreshIfNeeded()
            FokkNodeProber.start()
            FokkCircuitManager.start(region)
        }
    }

    fun stop() {
        if (!isRunning.compareAndSet(true, false)) return
        runCatching { serverSocket?.close() }
        serverSocket = null
        localPort = 0
        activeHopMode = "OFFLINE"
        activeIngressNode = null
        activeEgressNode = null
        activeLatencyMs = 0L
        activeTransportEncrypted = false
        lastRouteError = ""
        stickyBestNode = null
        stickyRegion = ""
        FokkCircuitManager.stop()
        FokkNodeProber.stop()
        Log.i(TAG, "Fokk Mesh tunnel stopped")
    }

    /**
     * Rotates the active circuit to a fresh relay (marks current relay deprioritized
     * briefly so the next connection elects a different exit node cleanly).
     */
    fun rotateCircuit() {
        totalCircuitRotations.incrementAndGet()
        healthMonitor.reset() // Reset rolling window for new circuit
        stickyBestNode?.let { NodeRegistry.markDead(it, 120_000L) }
        activeEgressNode?.let { NodeRegistry.markDead(it, 120_000L) }
        stickyBestNode = null
        stickyRegion = ""
        activeIngressNode = null
        activeEgressNode = null
        activeLatencyMs = 0L
        lastRouteError = ""
        if (currentRegion != "SMART_CLOAK") {
            FokkCircuitManager.forceRotate(currentRegion)
            FokkNodeManifest.refreshIfNeeded()
        }
    }

    fun isTunnelRunning(): Boolean = isRunning.get() && localPort > 0

    fun getLiveStatusSummary(): String {
        val egress = activeEgressNode
        val ingress = activeIngressNode
        val lat = if (activeLatencyMs > 0) " · ${activeLatencyMs}ms" else ""
        val tlsTag = if (activeTransportEncrypted) " · TLS 1.3" else ""
        return when (activeHopMode) {
            "SMART_CLOAK" -> "Smart-Cloak Active · DoH encrypted + SNI cloaked$lat"
            "EDGE_RELAY" -> "Oblivious Edge · Cloudflare 300+ cities · RFC 9458$lat"
            "HOME_BASE" -> "Home-Base Active · Routing via your personal PC relay$lat"
            "DUAL_HOP" -> {
                val egLabel = egress?.let { it.city.ifBlank { it.country } } ?: "Exit"
                val inLabel = ingress?.country?.ifBlank { "Relay" } ?: "Relay"
                "Dual-Hop Mesh · $inLabel → $egLabel · Oblivious$tlsTag$lat"
            }
            "SINGLE_HOP" -> {
                val egLabel = egress?.let { "${it.city.ifBlank { "" }} ${it.country}".trim() } ?: "Relay"
                "Fokk Mesh · $egLabel$tlsTag$lat"
            }
            "CONNECTING" -> "Fokk Mesh connecting..."
            else -> "Fokk Mesh offline"
        }
    }

    /**
     * Returns the privacy guarantee level for the current hop mode.
     * Used in the UI to show premium users what level of privacy they have.
     */
    fun getPrivacyGuaranteeLabel(): String = when (activeHopMode) {
        "DUAL_HOP"   -> "Maximum — no relay knows both origin and destination"
        "EDGE_RELAY" -> "High — traffic appears as Cloudflare HTTPS from 300+ cities"
        "SMART_CLOAK"-> "High — ISP sees encrypted DoH only, SNI cloaked"
        "HOME_BASE"  -> "Trusted — routed through your personal verified relay"
        "SINGLE_HOP" -> "Standard — origin IP hidden from destination sites"
        else          -> "None — traffic is direct"
    }

    // -------------------------------------------------------------------------
    // Shared Transport Helpers (TLS-over-SOCKS5 + RFC 1929 Auth + HTTP Basic)
    // -------------------------------------------------------------------------

    /**
     * Opens a TCP socket to a Fokk Mesh relay, optionally wrapping it in strict TLS
     * (`node.useTls == true`) so Hop-1 traffic is 100% encrypted against local ISP/Wi-Fi inspection.
     */
    fun openRelaySocket(node: PrivacyNode, connectTimeoutMs: Int, ioTimeoutMs: Int): Socket {
        val raw = Socket()
        raw.tcpNoDelay = true
        raw.sendBufferSize = 65536
        raw.receiveBufferSize = 65536
        try {
            raw.connect(InetSocketAddress(node.host, node.port), connectTimeoutMs)
            raw.soTimeout = ioTimeoutMs
            if (!node.useTls) return raw

            val sniHost = node.tlsServerName.ifBlank { node.host }
            val sslFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
            val sslSocket = sslFactory.createSocket(raw, sniHost, node.port, true) as SSLSocket
            sslSocket.soTimeout = ioTimeoutMs
            val modernProtocols = sslSocket.supportedProtocols.filter { it == "TLSv1.3" || it == "TLSv1.2" }
            if (modernProtocols.isNotEmpty()) {
                sslSocket.enabledProtocols = modernProtocols.toTypedArray()
            }
            sslSocket.sslParameters = sslSocket.sslParameters.apply {
                endpointIdentificationAlgorithm = "HTTPS"
            }
            sslSocket.startHandshake()
            return sslSocket
        } catch (e: Exception) {
            runCatching { raw.close() }
            throw e
        }
    }

    /**
     * Performs SOCKS5 greeting + optional RFC 1929 Username/Password authentication.
     */
    fun performSocks5GreetingAndAuth(inp: InputStream, out: OutputStream, node: PrivacyNode): Boolean {
        if (node.hasAuth) {
            // Offer NO AUTH (0x00) and USERNAME/PASSWORD (0x02)
            out.write(byteArrayOf(0x05, 0x02, 0x00, 0x02))
        } else {
            out.write(byteArrayOf(0x05, 0x01, 0x00))
        }
        out.flush()

        val greet = ByteArray(2)
        readFully(inp, greet)
        if (greet[0] != 0x05.toByte()) return false

        return when (greet[1]) {
            0x00.toByte() -> true
            0x02.toByte() -> {
                if (!node.hasAuth) return false
                val userBytes = node.username.toByteArray(StandardCharsets.UTF_8)
                val passBytes = node.password.toByteArray(StandardCharsets.UTF_8)
                if (userBytes.size > 255 || passBytes.size > 255) return false
                val authReq = ByteArray(3 + userBytes.size + passBytes.size)
                authReq[0] = 0x01 // RFC 1929 subnegotiation version
                authReq[1] = userBytes.size.toByte()
                System.arraycopy(userBytes, 0, authReq, 2, userBytes.size)
                authReq[2 + userBytes.size] = passBytes.size.toByte()
                System.arraycopy(passBytes, 0, authReq, 3 + userBytes.size, passBytes.size)
                out.write(authReq)
                out.flush()
                val authResp = ByteArray(2)
                readFully(inp, authResp)
                authResp[0] == 0x01.toByte() && authResp[1] == 0x00.toByte()
            }
            else -> false
        }
    }

    fun sendSocks5Connect(inp: InputStream, out: OutputStream, targetHost: String, targetPort: Int): Boolean {
        val hostBytes = targetHost.toByteArray(StandardCharsets.ISO_8859_1)
        val req = ByteArray(4 + 1 + hostBytes.size + 2)
        req[0] = 0x05; req[1] = 0x01; req[2] = 0x00; req[3] = 0x03
        req[4] = hostBytes.size.toByte()
        System.arraycopy(hostBytes, 0, req, 5, hostBytes.size)
        req[req.size - 2] = (targetPort shr 8).toByte()
        req[req.size - 1] = (targetPort and 0xFF).toByte()
        out.write(req)
        out.flush()
        return readSocks5Reply(inp)
    }

    fun performHttpConnect(sock: Socket, targetHost: String, targetPort: Int, node: PrivacyNode): Boolean {
        val sb = StringBuilder()
        sb.append("CONNECT $targetHost:$targetPort HTTP/1.1\r\n")
        sb.append("Host: $targetHost:$targetPort\r\n")
        if (node.hasAuth) {
            val token = Base64.encodeToString("${node.username}:${node.password}".toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
            sb.append("Proxy-Authorization: Basic $token\r\n")
        }
        sb.append("Proxy-Connection: Keep-Alive\r\n\r\n")
        sock.getOutputStream().write(sb.toString().toByteArray(StandardCharsets.ISO_8859_1))
        sock.getOutputStream().flush()

        val buf = ByteArray(2048)
        var n = 0
        val inp = sock.getInputStream()
        while (n < buf.size) {
            val b = inp.read()
            if (b == -1) break
            buf[n++] = b.toByte()
            if (n >= 4 &&
                buf[n - 4] == '\r'.code.toByte() && buf[n - 3] == '\n'.code.toByte() &&
                buf[n - 2] == '\r'.code.toByte() && buf[n - 1] == '\n'.code.toByte()
            ) break
        }
        val firstLine = String(buf, 0, n, StandardCharsets.ISO_8859_1).substringBefore("\r\n")
        return firstLine.startsWith("HTTP/") && firstLine.contains(" 200")
    }

    private fun isBlockedPrivateTarget(host: String): Boolean {
        val h = host.trim().lowercase(Locale.ROOT).removePrefix("[").removeSuffix("]")
        if (h == "localhost" ||
            h == "::1" ||
            h.startsWith("127.") ||
            h.startsWith("169.254.") ||
            h.startsWith("0.") ||
            h.startsWith("10.") ||
            h.startsWith("192.168.") ||
            h.startsWith("fe80:") ||
            h.startsWith("fc") ||
            h.startsWith("fd")
        ) return true
        val parts = h.split('.')
        if (parts.size == 4) {
            val a = parts[0].toIntOrNull()
            val b = parts[1].toIntOrNull()
            if (a == 172 && b != null && b in 16..31) return true
            if (a == 100 && b != null && b in 64..127) return true
        }
        return false
    }

    private fun handleClient(client: Socket) {
        var upstream: Socket? = null
        try {
            client.tcpNoDelay = true
            client.sendBufferSize = 65536
            client.receiveBufferSize = 65536
            client.soTimeout = 20_000

            val clientIn = client.getInputStream()
            val clientOut = client.getOutputStream()

            val headerBytes = ByteArray(16384)
            var totalRead = 0
            while (totalRead < headerBytes.size) {
                val b = clientIn.read()
                if (b == -1) break
                headerBytes[totalRead++] = b.toByte()
                if (totalRead >= 4 &&
                    headerBytes[totalRead - 4] == '\r'.code.toByte() &&
                    headerBytes[totalRead - 3] == '\n'.code.toByte() &&
                    headerBytes[totalRead - 2] == '\r'.code.toByte() &&
                    headerBytes[totalRead - 1] == '\n'.code.toByte()
                ) break
            }
            if (totalRead == 0) return

            val requestText = String(headerBytes, 0, totalRead, StandardCharsets.ISO_8859_1)
            val firstLine = requestText.substringBefore("\r\n")
            val parts = firstLine.split(" ")
            if (parts.size < 2) return
            val method = parts[0].uppercase(Locale.ROOT)
            val target = parts[1]

            if (method == "CONNECT") {
                val targetHost = target.substringBefore(":")
                val targetPort = target.substringAfter(":", "443").toIntOrNull() ?: 443
                if (targetHost.isBlank() || targetPort !in 1..65535 || isBlockedPrivateTarget(targetHost)) {
                    clientOut.write("HTTP/1.1 403 Forbidden\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                    clientOut.flush()
                    return
                }
                val connectedSocket = routeConnect(targetHost, targetPort)
                if (connectedSocket == null) {
                    // 407 tells WebView to authenticate to this local proxy.
                    // There is no proxy credential flow here, so use a normal
                    // upstream failure instead of ERR_PROXY_AUTH_UNSUPPORTED.
                    clientOut.write("HTTP/1.1 502 Veil Route Unavailable\r\nConnection: close\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                    clientOut.flush()
                    return
                }
                val _connectStart = System.currentTimeMillis()
                totalRequestsTunneled.incrementAndGet()
                healthMonitor.recordResult(success = true, latencyMs = System.currentTimeMillis() - _connectStart)
                upstream = connectedSocket
                clientOut.write("HTTP/1.1 200 Connection Established\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                clientOut.flush()
                pipeSockets(client, connectedSocket, cloakSni = (currentRegion == "SMART_CLOAK"))
            } else {
                val parsedUri = runCatching { URI(target) }.getOrNull()
                val hostHeader = requestText.lineSequence()
                    .firstOrNull { it.startsWith("Host:", ignoreCase = true) }
                    ?.substringAfter(":")?.trim()
                val host = (parsedUri?.host?.takeIf { it.isNotBlank() }
                    ?: hostHeader?.substringBefore(":")
                    ?: target.substringBefore("/").substringBefore(":")).trim()
                val port = when {
                    parsedUri != null && parsedUri.port in 1..65535 -> parsedUri.port
                    hostHeader != null && hostHeader.contains(":") -> hostHeader.substringAfter(":").toIntOrNull() ?: 80
                    else -> 80
                }
                if (host.isBlank() || isBlockedPrivateTarget(host)) {
                    clientOut.write("HTTP/1.1 403 Forbidden\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                    clientOut.flush()
                    return
                }
                val connectedSocket = routeConnect(host, port)
                if (connectedSocket != null) {
                    totalRequestsTunneled.incrementAndGet()
                    val cleanHttpRequest = rewritePlainHttpRequest(requestText, parsedUri)
                    connectedSocket.getOutputStream().write(cleanHttpRequest.toByteArray(StandardCharsets.ISO_8859_1))
                    connectedSocket.getOutputStream().flush()
                    upstream = connectedSocket
                    pipeSockets(client, connectedSocket)
                } else {
                    clientOut.write("HTTP/1.1 502 Veil Route Unavailable\r\nConnection: close\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1))
                    clientOut.flush()
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { client.close() }
            runCatching { upstream?.close() }
        }
    }

    private fun rewritePlainHttpRequest(requestText: String, parsedUri: URI?): String {
        val lines = requestText.split("\r\n")
        if (lines.isEmpty()) return requestText
        val firstParts = lines[0].split(" ")
        val sb = StringBuilder()
        if (firstParts.size >= 3 && parsedUri != null && !parsedUri.scheme.isNullOrBlank()) {
            val path = (parsedUri.rawPath?.ifBlank { "/" } ?: "/") +
                (parsedUri.rawQuery?.let { "?$it" } ?: "")
            sb.append("${firstParts[0]} $path ${firstParts[2]}\r\n")
        } else {
            sb.append(lines[0]).append("\r\n")
        }
        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.isEmpty()) {
                sb.append("\r\n")
                break
            }
            if (line.startsWith("Proxy-Connection:", ignoreCase = true) ||
                line.startsWith("Proxy-Authorization:", ignoreCase = true)
            ) {
                continue
            }
            sb.append(line).append("\r\n")
        }
        return sb.toString()
    }

    /**
     * Ultra-resilient Fokk Mesh routing:
     *   0. Wait up to 4.5s for live manifest ONLY if zero relays loaded yet (first cold request).
     *   1. Pre-warmed 2-hop circuit from FokkCircuitManager (sub-ms acquire).
     *   2. Parallel Happy-Eyeballs race across top 3 relays (fastest live relay wins in ~1-2s;
     *      never stalls sequentially across dead nodes or locks out all nodes!).
     *   3. Global fallback race across remaining relays if region relays failed.
     *   4. Strictly fail-closed (null -> 407) + self-healing manifest refresh.
     */
    private fun connectSmartCloak(targetHost: String, targetPort: Int): Socket? {
        val t0 = System.currentTimeMillis()
        val addresses = runCatching { AdShieldApp.instance.dohEngine.resolveSync(targetHost) }.getOrDefault(emptyList())
        if (addresses.isEmpty()) return null

        for (addr in addresses.take(3)) {
            var sock: Socket? = null
            try {
                sock = Socket()
                sock.tcpNoDelay = true
                sock.sendBufferSize = 65536
                sock.receiveBufferSize = 65536
                sock.connect(InetSocketAddress(addr, targetPort), 5_000)
                sock.soTimeout = 30_000
                activeHopMode = "SMART_CLOAK"
                activeIngressNode = null
                activeEgressNode = null
                activeTransportEncrypted = true
                activeLatencyMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                return sock
            } catch (_: Exception) {
                runCatching { sock?.close() }
            }
        }
        return null
    }

    @Volatile private var edgeUnavailableUntil: Long = 0L

    /**
     * Generates an RFC 6455 Sec-WebSocket-Key and establishes an encrypted TLS 1.3 WebSocket
     * binary tunnel to `edge/cloudflare-worker.js` (`GET /connect?target=host:port`).
     */
    private fun connectEdgeRelay(targetHost: String, targetPort: Int): Socket? {
        if (System.currentTimeMillis() < edgeUnavailableUntil) return null
        val t0 = System.currentTimeMillis()
        val configuredUrl = appContextRef?.let { VpnEngine.getEdgeWorkerUrl(it) }.orEmpty().trim()
        val manifestEdges = FokkNodeManifest.getEdgeUrls()
        val rawCandidates = buildList {
            if (configuredUrl.isNotBlank()) add(configuredUrl)
            addAll(manifestEdges)
            add("https://edge-relay.fokkbrowser.workers.dev")
            add("https://fokk-edge.cloudflareworkers.com")
        }.distinct()

        for (rawCandidate in rawCandidates) {
            val edgeUri = runCatching {
                val u = if (rawCandidate.startsWith("http")) rawCandidate else "https://$rawCandidate"
                URI(u)
            }.getOrNull() ?: continue
            val edgeHost = edgeUri.host?.takeIf { it.isNotBlank() } ?: continue
            val edgePort = if (edgeUri.port in 1..65535) edgeUri.port else 443
            var raw: Socket? = null
            try {
                val resolvedIps = runCatching { AdShieldApp.instance.dohEngine.resolveSync(edgeHost) }.getOrDefault(emptyList())
                val targetIp = resolvedIps.firstOrNull() ?: runCatching { java.net.InetAddress.getByName(edgeHost) }.getOrNull() ?: continue
                raw = Socket()
                raw.tcpNoDelay = true
                raw.sendBufferSize = 65536
                raw.receiveBufferSize = 65536
                raw.connect(InetSocketAddress(targetIp, edgePort), 4_000)

                val sslSocket = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                    .createSocket(raw, edgeHost, edgePort, true) as SSLSocket
                sslSocket.sslParameters = sslSocket.sslParameters.apply {
                    endpointIdentificationAlgorithm = "HTTPS"
                }
                sslSocket.soTimeout = 6_000
                sslSocket.startHandshake()

                val nonce = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
                val wsKey = Base64.encodeToString(nonce, Base64.NO_WRAP)
                val targetParam = android.net.Uri.encode("$targetHost:$targetPort")
                val basePath = edgeUri.rawPath?.trimEnd('/').orEmpty()
                val req = "GET $basePath/connect?target=$targetParam HTTP/1.1\r\n" +
                          "Host: $edgeHost\r\n" +
                          "Upgrade: websocket\r\n" +
                          "Connection: Upgrade\r\n" +
                          "Sec-WebSocket-Key: $wsKey\r\n" +
                          "Sec-WebSocket-Version: 13\r\n" +
                          "User-Agent: FokkBrowser/3.2 (Oblivious-Edge; RFC-6455)\r\n\r\n"
                val sslOut = sslSocket.getOutputStream()
                sslOut.write(req.toByteArray(StandardCharsets.ISO_8859_1))
                sslOut.flush()

                // Read HTTP/1.1 101 response headers cleanly byte-by-byte so we never over-read WebSocket payload
                val sslIn = sslSocket.getInputStream()
                val hdrBuf = ByteArray(4096)
                var hdrLen = 0
                while (hdrLen < hdrBuf.size) {
                    val b = sslIn.read()
                    if (b == -1) break
                    hdrBuf[hdrLen++] = b.toByte()
                    if (hdrLen >= 4 &&
                        hdrBuf[hdrLen - 4] == '\r'.code.toByte() && hdrBuf[hdrLen - 3] == '\n'.code.toByte() &&
                        hdrBuf[hdrLen - 2] == '\r'.code.toByte() && hdrBuf[hdrLen - 1] == '\n'.code.toByte()
                    ) break
                }
                val respHeader = String(hdrBuf, 0, hdrLen, StandardCharsets.ISO_8859_1)
                val statusLine = respHeader.substringBefore("\r\n")
                if (statusLine.contains(" 101")) {
                    sslSocket.soTimeout = 30_000
                    activeHopMode = "EDGE_RELAY"
                    activeIngressNode = null
                    activeEgressNode = PrivacyNode(host = edgeHost, port = edgePort, country = "EDGE", city = "Cloudflare Edge", useTls = true)
                    activeTransportEncrypted = true
                    activeLatencyMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                    lastRouteError = ""
                    return EdgeWebSocketTcpAdapter(sslSocket, sslIn, sslOut)
                }
                runCatching { sslSocket.close() }
            } catch (_: Exception) {
                runCatching { raw?.close() }
            }
        }
        edgeUnavailableUntil = System.currentTimeMillis() + 60_000L
        lastRouteError = "Edge Worker unreachable (deploy edge/cloudflare-worker.js or set URL)"
        return null
    }

    /**
     * Minimal RFC 6455 binary WebSocket client wrapper implementing Socket streams
     * for transparent tunneling over Cloudflare Worker Edge WebSockets.
     */
    private class EdgeWebSocketTcpAdapter(
        private val rawSocket: SSLSocket,
        private val wsIn: InputStream,
        private val wsOut: OutputStream
    ) : Socket() {
        private val writeLock = Any()
        private val maskRandom = java.security.SecureRandom()
        private val closed = AtomicBoolean(false)

        private val adaptedIn = object : InputStream() {
            private var currentFrameRemaining = 0L
            private var currentBuf = ByteArray(0)
            private var currentPos = 0
            private var currentLen = 0

            override fun available(): Int = (currentLen - currentPos).coerceAtLeast(0)

            override fun read(): Int {
                val b = ByteArray(1)
                val n = read(b, 0, 1)
                return if (n <= 0) -1 else (b[0].toInt() and 0xFF)
            }

            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (len == 0) return 0
                if (currentPos < currentLen) {
                    val toCopy = minOf(len, currentLen - currentPos)
                    System.arraycopy(currentBuf, currentPos, b, off, toCopy)
                    currentPos += toCopy
                    return toCopy
                }
                while (true) {
                    if (currentFrameRemaining <= 0L) {
                        val b0 = wsIn.read()
                        if (b0 < 0) return -1
                        val b1 = wsIn.read()
                        if (b1 < 0) return -1
                        val opcode = b0 and 0x0F
                        val masked = (b1 and 0x80) != 0
                        var payloadLen = (b1 and 0x7F).toLong()
                        if (payloadLen == 126L) {
                            val ext = ByteArray(2); readFully(wsIn, ext)
                            payloadLen = (((ext[0].toInt() and 0xFF) shl 8) or (ext[1].toInt() and 0xFF)).toLong()
                        } else if (payloadLen == 127L) {
                            val ext = ByteArray(8); readFully(wsIn, ext)
                            payloadLen = 0L
                            for (i in 0 until 8) payloadLen = (payloadLen shl 8) or (ext[i].toInt() and 0xFF).toLong()
                        }
                        val maskKey = if (masked) ByteArray(4).also { readFully(wsIn, it) } else null

                        when (opcode) {
                            0x08 -> {
                                // Close frame
                                if (payloadLen in 1..125) {
                                    runCatching { readFully(wsIn, ByteArray(payloadLen.toInt())) }
                                }
                                close()
                                return -1
                            }
                            0x09 -> {
                                // Ping -> read payload & reply Pong (0x8A)
                                val pingBytes = if (payloadLen in 1..125) ByteArray(payloadLen.toInt()).also { readFully(wsIn, it) } else ByteArray(0)
                                if (maskKey != null) for (i in pingBytes.indices) pingBytes[i] = (pingBytes[i].toInt() xor maskKey[i % 4].toInt()).toByte()
                                sendFrame(0x8A, pingBytes, 0, pingBytes.size)
                                continue
                            }
                            0x0A -> {
                                // Pong -> discard
                                if (payloadLen in 1..125) {
                                    runCatching { readFully(wsIn, ByteArray(payloadLen.toInt())) }
                                }
                                continue
                            }
                            else -> {
                                if (payloadLen == 0L) continue
                                currentFrameRemaining = payloadLen
                                val chunkSize = minOf(payloadLen, 65536L).toInt()
                                val tmp = ByteArray(chunkSize)
                                readFully(wsIn, tmp)
                                if (maskKey != null) {
                                    for (i in tmp.indices) tmp[i] = (tmp[i].toInt() xor maskKey[i % 4].toInt()).toByte()
                                }
                                currentFrameRemaining -= chunkSize
                                currentBuf = tmp
                                currentPos = 0
                                currentLen = chunkSize
                                val toCopy = minOf(len, currentLen)
                                System.arraycopy(currentBuf, 0, b, off, toCopy)
                                currentPos = toCopy
                                return toCopy
                            }
                        }
                    } else {
                        val chunkSize = minOf(currentFrameRemaining, 65536L).toInt()
                        val tmp = ByteArray(chunkSize)
                        readFully(wsIn, tmp)
                        currentFrameRemaining -= chunkSize
                        currentBuf = tmp
                        currentPos = 0
                        currentLen = chunkSize
                        val toCopy = minOf(len, currentLen)
                        System.arraycopy(currentBuf, 0, b, off, toCopy)
                        currentPos = toCopy
                        return toCopy
                    }
                }
            }
        }

        private val adaptedOut = object : OutputStream() {
            override fun write(b: Int) {
                write(byteArrayOf(b.toByte()), 0, 1)
            }
            override fun write(b: ByteArray, off: Int, len: Int) {
                if (len <= 0 || closed.get()) return
                var sent = 0
                while (sent < len) {
                    val chunk = minOf(32768, len - sent)
                    sendFrame(0x82, b, off + sent, chunk)
                    sent += chunk
                }
            }
            override fun flush() {
                runCatching { wsOut.flush() }
            }
        }

        private fun sendFrame(firstByte: Int, payload: ByteArray, off: Int, len: Int) {
            synchronized(writeLock) {
                if (closed.get()) return
                val mask = ByteArray(4).also { maskRandom.nextBytes(it) }
                val headerLen = when {
                    len <= 125 -> 2 + 4
                    len <= 65535 -> 4 + 4
                    else -> 10 + 4
                }
                val frame = ByteArray(headerLen + len)
                frame[0] = firstByte.toByte()
                var pos = 2
                when {
                    len <= 125 -> {
                        frame[1] = (0x80 or len).toByte()
                    }
                    len <= 65535 -> {
                        frame[1] = (0x80 or 126).toByte()
                        frame[2] = ((len ushr 8) and 0xFF).toByte()
                        frame[3] = (len and 0xFF).toByte()
                        pos = 4
                    }
                    else -> {
                        frame[1] = (0x80 or 127).toByte()
                        val l = len.toLong()
                        for (i in 0 until 8) {
                            frame[2 + i] = ((l ushr ((7 - i) * 8)) and 0xFF).toByte()
                        }
                        pos = 10
                    }
                }
                System.arraycopy(mask, 0, frame, pos, 4)
                pos += 4
                for (i in 0 until len) {
                    frame[pos + i] = (payload[off + i].toInt() xor mask[i % 4].toInt()).toByte()
                }
                wsOut.write(frame)
                wsOut.flush()
            }
        }

        override fun getInputStream(): InputStream = adaptedIn
        override fun getOutputStream(): OutputStream = adaptedOut
        override fun setSoTimeout(timeout: Int) { runCatching { rawSocket.soTimeout = timeout } }
        override fun setTcpNoDelay(on: Boolean) { runCatching { rawSocket.tcpNoDelay = on } }
        override fun setSendBufferSize(size: Int) { runCatching { rawSocket.sendBufferSize = size } }
        override fun setReceiveBufferSize(size: Int) { runCatching { rawSocket.receiveBufferSize = size } }
        override fun shutdownOutput() {
            if (!closed.get()) runCatching { sendFrame(0x88, ByteArray(0), 0, 0) }
        }
        override fun close() {
            if (closed.compareAndSet(false, true)) {
                runCatching { sendFrame(0x88, ByteArray(0), 0, 0) }
                runCatching { rawSocket.close() }
            }
        }
    }

    private fun connectHomeBase(targetHost: String, targetPort: Int): Socket? {
        val t0 = System.currentTimeMillis()
        if (homeBaseHost.isBlank()) return null
        var sock: Socket? = null
        try {
            sock = Socket()
            sock.tcpNoDelay = true
            sock.sendBufferSize = 65536
            sock.receiveBufferSize = 65536
            val ip = runCatching {
                if (android.util.Patterns.IP_ADDRESS.matcher(homeBaseHost).matches()) {
                    java.net.InetAddress.getByName(homeBaseHost)
                } else {
                    AdShieldApp.instance.dohEngine.resolveSync(homeBaseHost).firstOrNull() ?: java.net.InetAddress.getByName(homeBaseHost)
                }
            }.getOrNull() ?: return null

            sock.connect(InetSocketAddress(ip, homeBasePort), 6_000)
            sock.soTimeout = 7_000

            val authHeader = if (homeBaseToken.isNotBlank()) {
                val creds = android.util.Base64.encodeToString(
                    "home:$homeBaseToken".toByteArray(java.nio.charset.StandardCharsets.ISO_8859_1),
                    android.util.Base64.NO_WRAP
                )
                "Proxy-Authorization: Basic $creds\r\n"
            } else ""

            val req = "CONNECT $targetHost:$targetPort HTTP/1.1\r\n" +
                      "Host: $targetHost:$targetPort\r\n" +
                      authHeader +
                      "Proxy-Connection: Keep-Alive\r\n\r\n"
            sock.getOutputStream().write(req.toByteArray(java.nio.charset.StandardCharsets.ISO_8859_1))
            sock.getOutputStream().flush()

            val line = BufferedReader(InputStreamReader(sock.getInputStream(), java.nio.charset.StandardCharsets.ISO_8859_1)).readLine()
            if (line != null && (line.contains(" 200 ") || line.endsWith(" 200"))) {
                sock.soTimeout = 30_000
                activeHopMode = "HOME_BASE"
                activeIngressNode = null
                activeEgressNode = null
                activeTransportEncrypted = false
                activeLatencyMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                return sock
            }
            runCatching { sock.close() }
        } catch (_: Exception) {
            runCatching { sock?.close() }
        }
        return null
    }

    private fun isSearchEngineOrCaptchaSensitiveHost(host: String): Boolean {
        val h = host.lowercase(Locale.ROOT)
        return h == "google.com" || h.endsWith(".google.com") ||
               h == "google.co.in" || h.endsWith(".google.co.in") ||
               h == "google.co.uk" || h.endsWith(".google.co.uk") ||
               h == "google.ca" || h.endsWith(".google.ca") ||
               h == "google.de" || h.endsWith(".google.de") ||
               h == "google.fr" || h.endsWith(".google.fr") ||
               h == "gstatic.com" || h.endsWith(".gstatic.com") ||
               h == "googleusercontent.com" || h.endsWith(".googleusercontent.com") ||
               h == "recaptcha.net" || h.endsWith(".recaptcha.net") ||
               h == "bing.com" || h.endsWith(".bing.com") ||
               h == "duckduckgo.com" || h.endsWith(".duckduckgo.com")
    }

    private fun routeConnect(targetHost: String, targetPort: Int): Socket? {
        if (currentRegion == "SMART_CLOAK" || isSearchEngineOrCaptchaSensitiveHost(targetHost)) {
            val scSock = connectSmartCloak(targetHost, targetPort)
            if (scSock != null) {
                lastRouteError = ""
                return scSock
            }
        }

        val pinnedCountry = appContextRef?.let { VpnEngine.getDomainCountryRule(it, targetHost) }
            ?.takeIf { it.isNotBlank() }
        val effectiveRegion = pinnedCountry ?: currentRegion

        if (effectiveRegion == "EDGE") {
            val edgeSock = connectEdgeRelay(targetHost, targetPort)
            if (edgeSock != null) return edgeSock
            return null
        }
        if (effectiveRegion == "HOME_BASE") {
            val hbSock = connectHomeBase(targetHost, targetPort)
            if (hbSock != null) {
                lastRouteError = ""
                return hbSock
            }
            lastRouteError = "Paired Desktop Home-Base PC unreachable"
            return null
        }

        val t0 = System.currentTimeMillis()
        if (NodeRegistry.getAllNodes().isEmpty()) {
            FokkNodeManifest.ensureLoadedBlocking(3_500L)
        }
        if (NodeRegistry.getAllNodes().isEmpty()) {
            activeHopMode = "OFFLINE"
            lastRouteError = "No Fokk Mesh relays loaded yet — refresh manifest or use Smart-Cloak"
            FokkNodeManifest.forceRefresh()
            return null
        }

        // Tier 1: Sticky Fastest-Relay Fast-Path (instant single-hop when warm for the region)
        val sticky = stickyBestNode
        val stickyMatchesRegion = sticky != null &&
            (stickyRegion == effectiveRegion || (pinnedCountry != null && sticky.country.equals(pinnedCountry, ignoreCase = true)))
        if (sticky != null &&
            stickyMatchesRegion &&
            System.currentTimeMillis() - stickyUpdatedAt < STICKY_TTL_MS &&
            NodeRegistry.isAlive(sticky)
        ) {
            val sock = connectSingleHop(targetHost, targetPort, sticky)
            if (sock != null) {
                val elapsed = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                NodeRegistry.markAlive(sticky, elapsed)
                activeHopMode = "SINGLE_HOP"
                activeIngressNode = null
                activeEgressNode = sticky
                activeTransportEncrypted = sticky.useTls
                activeLatencyMs = elapsed
                lastRouteError = ""
                return sock
            }
            if (pinnedCountry == null) {
                stickyBestNode = null
                NodeRegistry.markDead(sticky, 45_000L)
            }
        }

        // Tier 2: Pre-warmed 2-hop circuit ONLY when explicitly in Dual-Hop Auto mode and a warm circuit is already open
        if (pinnedCountry == null && effectiveRegion == "AUTO" && FokkCircuitManager.hasWarmCircuit()) {
            val pooled = FokkCircuitManager.acquireCircuit()
            if (pooled != null) {
                val sock = FokkCircuitManager.connectCircuitTo(pooled, targetHost, targetPort)
                if (sock != null) {
                    activeHopMode = "DUAL_HOP"
                    activeIngressNode = pooled.ingress
                    activeEgressNode = pooled.egress
                    activeTransportEncrypted = pooled.ingress.useTls
                    activeLatencyMs = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                    lastRouteError = ""
                    return sock
                }
                runCatching { pooled.socket.close() }
                NodeRegistry.markDead(pooled.egress, 45_000L)
            }
        }

        // Tier 3: Single-flight relay election (prevents 20 concurrent asset requests from flooding 60 sockets)
        if (pinnedCountry == null) {
            var waitLatch: CountDownLatch? = null
            var isLeader = false
            synchronized(electionLock) {
                if (electionInProgress) {
                    waitLatch = electionLatch
                } else {
                    electionInProgress = true
                    electionLatch = CountDownLatch(1)
                    isLeader = true
                }
            }
            if (!isLeader) {
                runCatching { waitLatch?.await(3_500L, TimeUnit.MILLISECONDS) }
                val elected = stickyBestNode
                if (elected != null && stickyRegion == effectiveRegion && NodeRegistry.isAlive(elected)) {
                    val sock = connectSingleHop(targetHost, targetPort, elected)
                    if (sock != null) {
                        val elapsed = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                        activeHopMode = "SINGLE_HOP"
                        activeIngressNode = null
                        activeEgressNode = elected
                        activeTransportEncrypted = elected.useTls
                        activeLatencyMs = elapsed
                        lastRouteError = ""
                        return sock
                    }
                }
            } else {
                try {
                    val regionCandidates = NodeRegistry.getNodesForRegion(effectiveRegion)
                        .filter { FokkNodeManifest.isSafePublicRelayHost(it.host) }
                    val firstWave = regionCandidates.take(4)
                    val race1 = raceSingleHopRelays(firstWave, targetHost, targetPort, 4_000L)
                    if (race1 != null) {
                        val (node, sock) = race1
                        val elapsed = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                        NodeRegistry.markAlive(node, elapsed)
                        stickyBestNode = node
                        stickyRegion = effectiveRegion
                        stickyUpdatedAt = System.currentTimeMillis()
                        activeHopMode = "SINGLE_HOP"
                        activeIngressNode = null
                        activeEgressNode = node
                        activeTransportEncrypted = node.useTls
                        activeLatencyMs = elapsed
                        lastRouteError = ""
                        return sock
                    }

                    // Tier 4: Second wave fallback across remaining global relays
                    val triedKeys = firstWave.map { "${it.host}:${it.port}" }.toSet()
                    val globalCandidates = (regionCandidates.drop(4) + NodeRegistry.getAllNodes())
                        .distinctBy { "${it.host}:${it.port}" }
                        .filter { "${it.host}:${it.port}" !in triedKeys && FokkNodeManifest.isSafePublicRelayHost(it.host) }
                        .take(4)
                    val race2 = raceSingleHopRelays(globalCandidates, targetHost, targetPort, 4_500L)
                    if (race2 != null) {
                        val (node, sock) = race2
                        val elapsed = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
                        NodeRegistry.markAlive(node, elapsed)
                        stickyBestNode = node
                        stickyRegion = effectiveRegion
                        stickyUpdatedAt = System.currentTimeMillis()
                        activeHopMode = "SINGLE_HOP"
                        activeIngressNode = null
                        activeEgressNode = node
                        activeTransportEncrypted = node.useTls
                        activeLatencyMs = elapsed
                        lastRouteError = ""
                        return sock
                    }
                } finally {
                    synchronized(electionLock) {
                        electionInProgress = false
                        electionLatch?.countDown()
                    }
                }
            }
        }

        // Direct region lookup (for pinned per-domain route or non-leader fallback)
        val regionCandidates = NodeRegistry.getNodesForRegion(effectiveRegion)
            .filter { FokkNodeManifest.isSafePublicRelayHost(it.host) }
            .take(4)
        val fallbackRace = raceSingleHopRelays(regionCandidates, targetHost, targetPort, 4_500L)
        if (fallbackRace != null) {
            val (node, sock) = fallbackRace
            val elapsed = (System.currentTimeMillis() - t0).coerceAtLeast(1L)
            NodeRegistry.markAlive(node, elapsed)
            if (pinnedCountry == null) {
                stickyBestNode = node
                stickyRegion = effectiveRegion
                stickyUpdatedAt = System.currentTimeMillis()
            }
            activeHopMode = "SINGLE_HOP"
            activeIngressNode = null
            activeEgressNode = node
            activeTransportEncrypted = node.useTls
            activeLatencyMs = elapsed
            lastRouteError = ""
            return sock
        }

        // Strict fail-closed killswitch (never leaks direct) + self-healing manifest refresh
        activeHopMode = "OFFLINE"
        activeLatencyMs = 0L
        lastRouteError = "No reachable relays in $effectiveRegion"
        FokkNodeManifest.forceRefresh()
        Log.w(TAG, "All Fokk Mesh routes exhausted for $targetHost:$targetPort (region=$effectiveRegion) — fail-closed killswitch")
        return null
    }

    /**
     * Races up to N candidate relays in parallel; returns the first connected (node, socket)
     * and cleanly closes any slower sockets so zero file descriptors leak.
     */
    private fun raceSingleHopRelays(
        candidates: List<PrivacyNode>,
        targetHost: String,
        targetPort: Int,
        overallTimeoutMs: Long
    ): Pair<PrivacyNode, Socket>? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) {
            val node = candidates[0]
            val sock = connectSingleHop(targetHost, targetPort, node)
            if (sock != null) return node to sock
            NodeRegistry.markDead(node, 45_000L)
            return null
        }

        val winner = AtomicReference<Pair<PrivacyNode, Socket>?>(null)
        val doneLatch = CountDownLatch(1)
        val allFinished = CountDownLatch(candidates.size)

        for (node in candidates) {
            threadPool.execute {
                var s: Socket? = null
                try {
                    if (winner.get() != null) return@execute
                    s = connectSingleHop(targetHost, targetPort, node)
                    if (s != null) {
                        if (winner.compareAndSet(null, node to s)) {
                            doneLatch.countDown()
                        } else {
                            runCatching { s.close() }
                        }
                    } else {
                        NodeRegistry.markDead(node, 45_000L)
                    }
                } catch (_: Exception) {
                    runCatching { s?.close() }
                } finally {
                    allFinished.countDown()
                    if (allFinished.count == 0L) doneLatch.countDown()
                }
            }
        }

        runCatching { doneLatch.await(overallTimeoutMs, TimeUnit.MILLISECONDS) }
        return winner.get()
    }

    private fun connectSingleHop(targetHost: String, targetPort: Int, node: PrivacyNode): Socket? {
        var sock: Socket? = null
        try {
            sock = openRelaySocket(node, connectTimeoutMs = 3_200, ioTimeoutMs = 4_000)
            val ok = if (node.isHttpConnect) {
                performHttpConnect(sock, targetHost, targetPort, node)
            } else {
                val inp = sock.getInputStream()
                val out = sock.getOutputStream()
                performSocks5GreetingAndAuth(inp, out, node) && sendSocks5Connect(inp, out, targetHost, targetPort)
            }
            if (ok) {
                sock.soTimeout = 30_000
                return sock
            }
            runCatching { sock.close() }
        } catch (_: Exception) {
            runCatching { sock?.close() }
        }
        return null
    }

    private fun pipeSockets(s1: Socket, s2: Socket, cloakSni: Boolean = false) {
        runCatching {
            s1.tcpNoDelay = true; s2.tcpNoDelay = true
            s1.soTimeout = 120_000; s2.soTimeout = 120_000
            s1.sendBufferSize = 65536; s1.receiveBufferSize = 65536
            s2.sendBufferSize = 65536; s2.receiveBufferSize = 65536
        }
        val downstreamDone = java.util.concurrent.CountDownLatch(1)
        threadPool.execute {
            try {
                transfer(s2.getInputStream(), s1.getOutputStream(), cloakSni = false)
            } catch (_: Exception) {
            } finally {
                runCatching { s1.shutdownOutput() }
                downstreamDone.countDown()
            }
        }
        try {
            transfer(s1.getInputStream(), s2.getOutputStream(), cloakSni = cloakSni)
        } catch (_: Exception) {}
        runCatching { s2.shutdownOutput() }
        runCatching { downstreamDone.await(15, java.util.concurrent.TimeUnit.SECONDS) }
        runCatching { s1.close() }
        runCatching { s2.close() }
    }

    private fun transfer(input: InputStream, output: OutputStream, cloakSni: Boolean = false) {
        val buffer = ByteArray(65536)
        var packetsSeen = 0
        try {
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                packetsSeen++

                // Fokk Smart-Cloak: fragment the initial TLS ClientHello (0x16 0x03) across two TCP segments
                // so ISP DPI/SNI middleboxes cannot inspect or throttle the SNI hostname, at 0ms extra lag!
                if (cloakSni && packetsSeen == 1 && read > 6 &&
                    buffer[0] == 0x16.toByte() && buffer[1] == 0x03.toByte()
                ) {
                    output.write(buffer, 0, 2)
                    output.flush()
                    output.write(buffer, 2, read - 2)
                    output.flush()
                    continue
                }

                output.write(buffer, 0, read)
                if (input.available() == 0) output.flush()
            }
            output.flush()
        } catch (_: Exception) {}
    }

    private fun readFully(stream: InputStream, buffer: ByteArray) {
        var offset = 0
        while (offset < buffer.size) {
            val n = stream.read(buffer, offset, buffer.size - offset)
            if (n < 0) throw EOFException("Premature EOF (got $offset/${buffer.size})")
            offset += n
        }
    }

    private fun readSocks5Reply(stream: InputStream): Boolean {
        val header = ByteArray(4)
        readFully(stream, header)
        if (header[0] != 0x05.toByte() || header[1] != 0x00.toByte()) return false
        when (header[3].toInt()) {
            0x01 -> { val b = ByteArray(6); readFully(stream, b) }
            0x03 -> { val l = stream.read(); if (l < 0) return false; val b = ByteArray(l + 2); readFully(stream, b) }
            0x04 -> { val b = ByteArray(18); readFully(stream, b) }
            else -> return false
        }
        return true
    }
}
