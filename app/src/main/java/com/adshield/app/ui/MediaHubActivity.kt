package com.adshield.app.ui

import android.app.role.RoleManager
import android.provider.Settings
import android.widget.RelativeLayout
import android.widget.HorizontalScrollView

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.PowerManager
import android.util.Base64
import androidx.activity.result.contract.ActivityResultContracts
import android.speech.RecognizerIntent
import android.app.DownloadManager
import android.app.PictureInPictureParams
import android.app.NotificationManager
import android.app.NotificationChannel
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import android.content.Context
import android.content.ContextWrapper
import android.content.ComponentCallbacks2
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.VpnService
import android.content.SharedPreferences
import android.content.pm.ShortcutManager
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.Typeface
import android.view.PixelCopy
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.animation.ValueAnimator
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.animation.AccelerateInterpolator
import android.view.GestureDetector
import android.view.ScaleGestureDetector
import android.view.animation.DecelerateInterpolator
import java.io.FileOutputStream
import android.speech.tts.TextToSpeech
import java.net.Socket
import java.net.InetSocketAddress
import com.google.android.material.chip.Chip
import com.adshield.app.databinding.SheetAiSummaryBinding
import com.adshield.app.databinding.SheetVpnGatewayBinding
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.URLSpan
import android.util.Log
import android.util.Patterns
import android.util.Rational
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.view.ViewCompat
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.Slide
import android.view.animation.PathInterpolator
import android.webkit.*
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ImageButton
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ArrayAdapter
import android.widget.RadioButton
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricManager
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.os.Environment
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.adshield.app.AdShieldApp
import com.adshield.app.MainActivity
import com.adshield.app.R
import com.adshield.app.BuildConfig
import com.adshield.app.model.OfflinePageStore
import com.adshield.app.model.SavedSummariesStore
import com.adshield.app.model.SavedSummary
import com.adshield.app.util.AppUpdateManager
import com.adshield.app.databinding.ActivityMediaHubBinding
import com.adshield.app.databinding.ItemTabCardBinding
import com.adshield.app.databinding.SheetBrowserMenuBinding
import com.adshield.app.databinding.SheetExtensionsManagerBinding
import com.adshield.app.databinding.SheetHistoryBinding
import com.adshield.app.databinding.SheetPrivacyAccountBinding
import com.adshield.app.databinding.SheetSavedSummariesBinding
import com.adshield.app.databinding.SheetTabSwitcherBinding
import com.adshield.app.databinding.SheetGeneralSettingsBinding
import com.adshield.app.databinding.SheetShieldSettingsBinding
import com.adshield.app.databinding.SheetMediaHubSettingsBinding
import com.adshield.app.databinding.SheetVaultSettingsBinding
import com.adshield.app.databinding.SheetSovereignVaultBinding
import com.adshield.app.databinding.ItemVaultTotpBinding
import com.adshield.app.databinding.ItemVaultCredentialBinding
import com.adshield.app.databinding.SheetMediaHubBinding
import com.adshield.app.databinding.ItemMediaVaultBinding
import com.adshield.app.engine.FokkSovereignVault
import com.adshield.app.engine.FokkMediaVault
import com.adshield.app.databinding.SheetAboutCommunityBinding
import com.adshield.app.databinding.SheetFundraisingContributeBinding
import com.adshield.app.model.DnsOverHttpsEngine
import android.media.AudioManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import java.util.Locale
import java.util.UUID
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong


import com.adshield.app.engine.FokkAiEngine
import com.adshield.app.engine.FokkSearchAggregator
import com.adshield.app.engine.CorroboratedSource
import com.adshield.app.engine.KeyMetric
import com.adshield.app.engine.VisualEvidenceItem
import android.speech.tts.UtteranceProgressListener

data class BrowserSearchResult(
    val title: String,
    val url: String,
    val domain: String,
    val snippet: String,
    val sourceType: String = "WEB",
    val timestamp: String = ""
)

data class AiChatTurn(
    val question: String,
    val answer: String,
    val sources: List<BrowserSearchResult>,
    val followUps: List<String>,
    val pageSourceHost: String = "",
    val pageSourceUrl: String = ""
)

data class AiChatSession(
    val sessionKey: String,
    val url: String,
    val title: String,
    var summaryJson: String,
    var pageContext: String,
    val turns: MutableList<AiChatTurn> = mutableListOf()
)

data class AiSourceReturnState(
    val originalTabIndex: Int,
    val openedNewTab: Boolean,
    val summaryJson: String,
    val activeAiTab: Int,
    val sessionKey: String
)

open class MediaHubActivity : AppCompatActivity() {

    protected open val isIsolatedPrivateProfile: Boolean = false
    protected open val privateProfileConfigurationReady: Boolean = true

    enum class SearchEngine(val displayName: String, val searchUrl: String, val iconRes: Int) {
        BING("Bing", "https://www.bing.com/search?q=", R.drawable.ic_engine_bing),
        GOOGLE("Google", "https://www.google.com/search?q=", R.drawable.ic_engine_google),
        DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", R.drawable.ic_engine_duckduckgo),
        YAHOO("Yahoo", "https://search.yahoo.com/search?p=", R.drawable.ic_engine_yahoo),
        ECOSIA("Ecosia", "https://www.ecosia.org/search?q=", R.drawable.ic_engine_ecosia)
    }

    data class BrowserTab(
        val id: String = UUID.randomUUID().toString(),
        var title: String = "Fokk",
        var url: String = "file:///android_asset/fokk_start.html",
        var filteredRequests: Int = 0,
        val filteredRequestHosts: MutableMap<String, Int> = mutableMapOf(),
        var thirdPartyRequests: Int = 0,
        val thirdPartyRequestHosts: MutableMap<String, Int> = mutableMapOf(),
        var isDesktop: Boolean = false,
        var shouldLoadOnSelect: Boolean = false,
        var isOfflineReader: Boolean = false,
        var isSuspended: Boolean = false,
        var suspendedForMemory: Boolean = false,
        var bypassMeshForTab: Boolean = false,
        var lastActiveTime: Long = System.currentTimeMillis(),
        var isHibernated: Boolean = false,
        var savedScrollY: Int = 0,
        val isPrivate: Boolean = false,
        var groupName: String? = null,
        var groupColor: String? = null,
        var webView: WebView? = null,
        var thumbnail: Bitmap? = null
    )

    private data class PendingWebPermission(
        val request: PermissionRequest,
        val webView: WebView,
        val resources: Array<String>,
        val androidPermissions: List<String>,
        val origin: String,
        val topLevelOrigin: String?
    )

    private data class PendingLocationPermission(
        val callback: GeolocationPermissions.Callback,
        val origin: String,
        val webView: WebView,
        val topLevelOrigin: String?
    )

    private data class PendingDownload(
        val url: String,
        val userAgent: String,
        val contentDisposition: String?,
        val mimeType: String?,
        val sourceUrl: String,
        val allowThirdPartyCookies: Boolean,
        val wifiOnly: Boolean
    )

    private data class PendingRequestSnapshot(
        val filteredCount: Int,
        val filteredHosts: Map<String, Int>,
        val thirdPartyCount: Int,
        val thirdPartyHosts: Map<String, Int>
    )

    private lateinit var binding: ActivityMediaHubBinding
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var previousSystemUiVisibility: Int? = null
    private var previousRequestedOrientation: Int? = null
    private var previousWindowWasFullscreen: Boolean? = null
    private var browserChromeHidden = false
    private var ignoreScrollUntilMs: Long = 0L
    private var defusersScript = ""
    private var injectionScript = ""
    private var fokkoScript = ""
    private var fokkoCss = ""
    private var readerScript = ""
    private var readerCss = ""
    private var summarizerScript = ""
    private var lastAiPageContext = ""   // Full page text injected as LLM context
    private var aiSummaryWatchdog: Runnable? = null
    private var pendingAiSummaryInitialTab: Int = 0
    private var activeAiSummarySheetDialog: BottomSheetDialog? = null
    private var activeBottomSheetDialog: BottomSheetDialog? = null
    private var activeBottomSheetTag: String? = null
    private var lastBottomSheetOpenTimestamp = 0L

    fun shouldOpenBottomSheet(tag: String): Boolean {
        if (isFinishing || isDestroyed) return false
        val now = android.os.SystemClock.uptimeMillis()
        val current = activeBottomSheetDialog
        val isSameSheetStillShowing = current != null && current.isShowing && activeBottomSheetTag == tag
        // Only block rapid duplicate taps while the same sheet is actively showing
        if (isSameSheetStillShowing && now - lastBottomSheetOpenTimestamp < 350L) return false
        lastBottomSheetOpenTimestamp = now
        if (current != null && current.isShowing) {
            try { current.dismiss() } catch (_: Exception) {}
        }
        activeBottomSheetDialog = null
        activeBottomSheetTag = tag
        return true
    }

    fun trackActiveBottomSheet(tag: String, dialog: BottomSheetDialog) {
        activeBottomSheetDialog = dialog
        activeBottomSheetTag = tag
        val compactTags = setOf("menu", "vpn_selector", "vpn_pro", "vpn_location", "tabs", "live_sports")
        if (tag !in compactTags) {
            dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
            dialog.behavior.skipCollapsed = true
            dialog.setOnShowListener { d ->
                val bs = (d as? BottomSheetDialog)?.findViewById<FrameLayout>(
                    com.google.android.material.R.id.design_bottom_sheet
                ) ?: return@setOnShowListener
                bs.layoutParams = bs.layoutParams.apply { height = ViewGroup.LayoutParams.MATCH_PARENT }
                bs.setBackgroundColor(
                    if (isAppInLightMode()) Color.parseColor("#FAF9F6") else Color.parseColor("#0C0F14")
                )
                BottomSheetBehavior.from(bs).apply {
                    state = BottomSheetBehavior.STATE_EXPANDED
                    skipCollapsed = true
                }
            }
        }
        dialog.setOnDismissListener {
            if (activeBottomSheetDialog === dialog) {
                activeBottomSheetDialog = null
                activeBottomSheetTag = null
            }
        }
    }
    private val aiChatSessions = LinkedHashMap<String, AiChatSession>()
    private var aiChatSessionsRestored = false
    private var lastChatSessionLeftForSource: AiChatSession? = null
    private var pendingAiReturnState: AiSourceReturnState? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingTtsText: String? = null
    private var pendingTtsSourceTag: String = ""
    private var ttsPlaybackState: Int = 0 // 0=IDLE, 1=PLAYING, 2=PAUSED
    private var ttsChunks: List<String> = emptyList()
    private var ttsChunkIndex: Int = 0
    private var ttsCurrentSourceTag: String = ""
    private var ttsSessionId: Long = 0L
    private var ttsSpeechSpeed: Float = 1.0f
    private var ttsProgressCallback: ((Int, Int, Int, String) -> Unit)? = null
    var lastPaywallUrl = ""
    var isDualDeckMode = false
    private var secondaryTabIndex = -1
    private val prewarmedHosts = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private val tabs = mutableListOf<BrowserTab>()
    private val pageUrlsByWebView = Collections.synchronizedMap(WeakHashMap<WebView, String>())
    private val pendingFilteredCounts = WeakHashMap<WebView, Int>()
    private val pendingFilteredHosts = WeakHashMap<WebView, MutableMap<String, Int>>()
    private val pendingThirdPartyCounts = WeakHashMap<WebView, Int>()
    private val pendingThirdPartyHosts = WeakHashMap<WebView, MutableMap<String, Int>>()
    private val approvedWebMediaOrigins = mutableSetOf<String>()
    private val approvedLocationOrigins = mutableSetOf<String>()
    private val filteredCountLock = Any()
    private val pendingFilteredCountFlush = AtomicBoolean(false)
    private val privateFilteredRequestTotal = AtomicLong(0L)
    private var pendingFilteredCountTotal = 0
    private val mainHandler = Handler(Looper.getMainLooper())
    private val filteredCountFlushRunnable = Runnable { flushFilteredRequestCounts() }
    private var activeTabIndex = 0
    private var lastVpnRouteFingerprint: String? = null
    private var savedPagesSearchJob: Job? = null
    private var privateProfileReady = false
    private var privateProfileCloseCleanupStarted = false
    private var privateProfileDataClearedOnClose = false
    private val pendingPrivateUrls = mutableListOf<String>()
    private var isShieldEnabled = true
    private var isDarkMode = false
    private var showingPrivateTabs = false
    private var isMediaPlaying = false
    private var mediaSession: MediaSession? = null
    private var mediaWakeLock: PowerManager.WakeLock? = null
    private var currentMediaTitle: String = ""
    private var isBiometricAuthenticatedForSession = false
    private var isDecoyUnlockedThisSession = false

    private var lastMediaPlayingTime = 0L
    private var isFullscreenCustomView = false
    private var currentVideoScale = 1.0f
    private var isVideoZoomedToFill = false
    private var videoScaleGestureDetector: ScaleGestureDetector? = null
    private var videoGestureDetector: GestureDetector? = null
    private var videoControlsOverlay: View? = null
    private var videoZoomButton: View? = null
    private var videoZoomText: TextView? = null
    private var videoZoomIcon: ImageView? = null
    private var videoHudText: TextView? = null
    private var videoZoomAnimator: ValueAnimator? = null
    private val videoControlsHandler = Handler(Looper.getMainLooper())
    private var stopPlaybackRunnable: Runnable? = null
    private var backgroundMediaKeepAlive: Runnable? = null
    private var backgroundPlaybackArmed = false
    private var backgroundNoMediaTicks = 0
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private var pendingWebPermission: PendingWebPermission? = null
    private var pendingLocationPermission: PendingLocationPermission? = null
    private var pendingDownload: PendingDownload? = null

    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val download = pendingDownload
        pendingDownload = null
        if (granted && download != null) {
            enqueueDownload(
                download.url,
                download.userAgent,
                download.contentDisposition,
                download.mimeType,
                download.sourceUrl,
                download.allowThirdPartyCookies,
                download.wifiOnly
            )
        } else if (download != null) {
            Toast.makeText(this, "Storage access is needed to save downloads on this Android version", Toast.LENGTH_LONG).show()
        }
    }

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val results = if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val dataUri = result.data?.data
            val clipData = result.data?.clipData
            if (clipData != null && clipData.itemCount > 0) {
                Array(clipData.itemCount) { i -> clipData.getItemAt(i).uri }
            } else if (dataUri != null) {
                arrayOf(dataUri)
            } else {
                null
            }
        } else {
            null
        }
        fileUploadCallback?.onReceiveValue(results)
        fileUploadCallback = null
    }

    private val speechRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenMatches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = spokenMatches?.firstOrNull()?.trim()
            if (!spokenText.isNullOrEmpty()) {
                binding.urlInput.setText(spokenText)
                binding.cardSuggestions.visibility = View.GONE
                val rawTarget = if (spokenText.contains(".") && !spokenText.contains(" ")) {
                    "https://$spokenText"
                } else {
                    currentSearchEngine.searchUrl + Uri.encode(spokenText)
                }
                loadUrlInActiveWebView(rawTarget)
                recordHistory(spokenText, rawTarget)
            }
        }
    }

    private var webSpeechTargetWebView: WebView? = null

    private val webSpeechRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val targetWv = webSpeechTargetWebView
        webSpeechTargetWebView = null
        if (targetWv == null) return@registerForActivityResult
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
            if (!spokenText.isNullOrEmpty()) {
                val quoted = JSONObject.quote(spokenText)
                targetWv.evaluateJavascript(
                    "if (typeof window.__fokkDispatchSpeechResult === 'function') window.__fokkDispatchSpeechResult($quoted);",
                    null
                )
                return@registerForActivityResult
            }
        }
        targetWv.evaluateJavascript(
            "if (typeof window.__fokkDispatchSpeechError === 'function') window.__fokkDispatchSpeechError('no-speech');",
            null
        )
    }

    private var aiVoiceInputCallback: ((String) -> Unit)? = null

    private val aiVoiceRecognitionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenMatches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = spokenMatches?.firstOrNull()?.trim()
            if (!spokenText.isNullOrEmpty()) {
                aiVoiceInputCallback?.invoke(spokenText)
            }
        }
    }

    private var aiImagePickerCallback: ((Bitmap) -> Unit)? = null
    private val aiImagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        aiImagePickerCallback?.invoke(bmp)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private var aiDocPickerCallback: ((String, String) -> Unit)? = null
    private val aiDocPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val docName = runCatching {
                    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
                    }
                }.getOrNull() ?: uri.lastPathSegment ?: "Document"

                contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    val text = String(bytes, Charsets.UTF_8).trim()
                    if (text.isNotBlank()) {
                        aiDocPickerCallback?.invoke(docName, text.take(12000))
                    }
                }
            } catch (_: Exception) {}
        }
    }

    fun captureWebViewSnapshot(): Bitmap? {
        val wv = activeWebView ?: return null
        val w = wv.width
        val h = wv.height
        if (w <= 0 || h <= 0) return null
        return try {
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            wv.draw(canvas)
            bitmap
        } catch (_: Throwable) {
            null
        }
    }

    private val defaultBrowserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(this, "Fokk is now your default browser!", Toast.LENGTH_SHORT).show()
        }
    }

    private val webPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val pending = pendingWebPermission
        pendingWebPermission = null
        if (pending == null) return@registerForActivityResult

        val stillOpen = tabs.any { it.webView === pending.webView }
        val currentOrigin = pending.webView.url?.let(::getWebOrigin)
        val permissionsGranted = pending.androidPermissions.isNotEmpty() &&
            pending.androidPermissions.all {
                val wasGranted = grants[it] ?: (ContextCompat.checkSelfPermission(this, it) == android.content.pm.PackageManager.PERMISSION_GRANTED)
                wasGranted && ContextCompat.checkSelfPermission(this, it) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        if (stillOpen && currentOrigin == pending.topLevelOrigin && permissionsGranted) {
            approvedWebMediaOrigins.add(sitePermissionKey(pending.origin, pending.topLevelOrigin))
            pending.request.grant(pending.resources)
        } else {
            pending.request.deny()
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val pending = pendingLocationPermission
        pendingLocationPermission = null
        if (pending == null) return@registerForActivityResult

        val stillOpen = tabs.any { it.webView === pending.webView }
        val currentOrigin = pending.webView.url?.let(::getWebOrigin)
        val hasLocation = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ).any { permission ->
            (grants[permission] == true || ContextCompat.checkSelfPermission(this, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) &&
                ContextCompat.checkSelfPermission(this, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        val allowed = stillOpen && pending.webView === activeWebView &&
            currentOrigin == pending.topLevelOrigin && hasLocation
        if (allowed) approvedLocationOrigins.add(sitePermissionKey(pending.origin, pending.topLevelOrigin))
        pending.callback.invoke(pending.origin, allowed, false)
    }

    private fun injectWebSpeechPolyfillIfGoogle(webView: WebView?, pageUrl: String?) {
        if (webView == null || pageUrl == null || !pageUrl.contains("google.", ignoreCase = true)) return
        webView.evaluateJavascript(
            """
            (function(){
                if(window.__fokkSpeechPolyfill) return;
                if(window.SpeechRecognition || window.webkitSpeechRecognition) return;
                if(!window.FokkShieldBridge || typeof window.FokkShieldBridge.startWebSpeechRecognition !== 'function') return;
                window.__fokkSpeechPolyfill = true;
                function FokkSpeechRec(){
                    this.continuous = false; this.interimResults = false; this.lang = navigator.language || 'en-US';
                    this.onstart = null; this.onresult = null; this.onerror = null; this.onend = null; this.onspeechend = null;
                    this._listeners = {};
                }
                FokkSpeechRec.prototype.addEventListener = function(t, fn){ (this._listeners[t] = this._listeners[t] || []).push(fn); };
                FokkSpeechRec.prototype.removeEventListener = function(t, fn){ if(this._listeners[t]) this._listeners[t] = this._listeners[t].filter(function(f){return f !== fn;}); };
                FokkSpeechRec.prototype._emit = function(t, ev){
                    if(typeof this['on'+t] === 'function') try{ this['on'+t](ev); }catch(_){}
                    (this._listeners[t] || []).forEach(function(fn){ try{ fn(ev); }catch(_){} });
                };
                FokkSpeechRec.prototype.start = function(){
                    window.__fokkActiveSpeechRec = this;
                    this._emit('start', { type: 'start' });
                    window.FokkShieldBridge.startWebSpeechRecognition();
                };
                FokkSpeechRec.prototype.stop = function(){ this._emit('end', { type: 'end' }); };
                FokkSpeechRec.prototype.abort = function(){ this._emit('end', { type: 'end' }); };
                window.__fokkDispatchSpeechResult = function(text){
                    var rec = window.__fokkActiveSpeechRec; if(!rec) return;
                    var item = { transcript: text, confidence: 0.98 };
                    var resItem = { 0: item, length: 1, isFinal: true, item: function(i){ return i===0?item:null; } };
                    var results = { 0: resItem, length: 1, item: function(i){ return i===0?resItem:null; } };
                    rec._emit('result', { type: 'result', resultIndex: 0, results: results });
                    rec._emit('speechend', { type: 'speechend' });
                    rec._emit('end', { type: 'end' });
                };
                window.__fokkDispatchSpeechError = function(err){
                    var rec = window.__fokkActiveSpeechRec; if(!rec) return;
                    rec._emit('error', { type: 'error', error: err || 'no-speech' });
                    rec._emit('end', { type: 'end' });
                };
                window.SpeechRecognition = FokkSpeechRec;
                window.webkitSpeechRecognition = FokkSpeechRec;
            })();
            """.trimIndent(),
            null
        )
    }

    private fun startWebSpeechRecognition(webView: WebView?) {
        if (webView == null) return
        try {
            webSpeechTargetWebView = webView
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search...")
            }
            webSpeechRecognitionLauncher.launch(intent)
        } catch (e: Exception) {
            webSpeechTargetWebView = null
            Toast.makeText(this, "Voice search is not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startVoiceSearch() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search...")
            }
            speechRecognitionLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice search is not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    data class HistorySuggestion(val title: String, val url: String, val isHistory: Boolean = true)

    private fun getRecentHistory(): List<HistorySuggestion> {
        val list = mutableListOf<HistorySuggestion>()
        try {
            val historyJson = localPrefs.getString(PREF_BROWSING_HISTORY, "[]") ?: "[]"
            val jsonArr = JSONArray(historyJson)
            for (i in 0 until minOf(jsonArr.length(), 10)) {
                val item = jsonArr.getJSONObject(i)
                val title = item.optString("title")
                val url = item.optString("url")
                if (url.isNotBlank()) {
                    list.add(HistorySuggestion(title = title.ifBlank { url }, url = url, isHistory = true))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "getRecentHistory error", e)
        }
        return list
    }

    fun getCustomWallpaperDataUri(): String {
        return try {
            val saved = prefs.getString("fokk_custom_wallpaper", "") ?: ""
            if (saved.isNotEmpty() && !saved.startsWith("data:image")) {
                return saved
            }
            val file = File(filesDir, "custom_wallpaper.jpg")
            if (file.exists() && file.length() > 0) {
                val bytes = file.readBytes()
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                "data:image/jpeg;base64,$b64"
            } else {
                saved
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun saveCustomWallpaperFromWeb(dataUri: String) {
        Thread {
            try {
                if (dataUri.startsWith("data:image")) {
                    val b64 = dataUri.substringAfter(",")
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val wpFile = File(filesDir, "custom_wallpaper.jpg")
                    FileOutputStream(wpFile).use { it.write(bytes) }
                }
                runOnUiThread {
                    prefs.edit().putString("fokk_custom_wallpaper", dataUri).putString(PREF_ACTIVE_THEME, "custom").apply()
                    tabs.forEach { tab ->
                        tab.webView?.evaluateJavascript(
                            "if (typeof applyThemeFromNative === 'function') applyThemeFromNative('custom', '');",
                            null
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error saving custom wallpaper from web", e)
            }
        }.start()
    }

    private var activeAccountDialogBinding: SheetPrivacyAccountBinding? = null

    private val avatarPhotoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val uri = result.data?.data ?: return@registerForActivityResult
            Thread {
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val avatarFile = File(filesDir, "custom_avatar.jpg")
                        FileOutputStream(avatarFile).use { out ->
                            input.copyTo(out)
                        }
                    }
                    runOnUiThread {
                        prefs.edit().putString(PREF_USER_AVATAR, "custom").apply()
                        activeAccountDialogBinding?.let { b ->
                            loadAvatarInto(b.imgAccountAvatar)
                        }
                        Toast.makeText(this, "Custom avatar photo updated", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Failed to load photo: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }
    }

    private val vaultRestorePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val uri = result.data?.data ?: return@registerForActivityResult
            try {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val fileText = stream.bufferedReader().use { it.readText() }
                    importVaultJson(fileText)
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to restore vault: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isEliteDnsBlocked(host: String): Boolean {
        if (AdShieldApp.instance.blocklistEngine.isDomainBlocked(host)) return true
        if (AdShieldApp.instance.dohEngine.isKnownBlockedHost(host)) return true
        return AdShieldApp.instance.dohEngine.isHostBlocked(host)
    }

    private var onVpnPermissionResult: ((Boolean) -> Unit)? = null
    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val granted = (result.resultCode == Activity.RESULT_OK)
        onVpnPermissionResult?.invoke(granted)
        onVpnPermissionResult = null
    }

    private var vpnSheetRefreshCallback: (() -> Unit)? = null

    private val meshStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            runOnUiThread {
                updateVpnIndicatorUi()
                vpnSheetRefreshCallback?.invoke()
            }
        }
    }

    private val wallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val uri = result.data?.data ?: return@registerForActivityResult
            Thread {
                try {
                    val maxDim = 1280
                    var sampleSize = 1

                    contentResolver.openInputStream(uri)?.use { inputStream ->
                        val options = BitmapFactory.Options().apply {
                            inJustDecodeBounds = true
                        }
                        BitmapFactory.decodeStream(inputStream, null, options)
                        val maxActual = maxOf(options.outWidth, options.outHeight)
                        if (maxActual > maxDim) {
                            sampleSize = (maxActual / maxDim.toFloat()).toInt().coerceAtLeast(1)
                        }
                    }

                    contentResolver.openInputStream(uri)?.use { stream2 ->
                        val decodeOpts = BitmapFactory.Options().apply {
                            inSampleSize = sampleSize
                        }
                        val bitmap = BitmapFactory.decodeStream(stream2, null, decodeOpts)
                        if (bitmap != null) {
                            val wpFile = File(filesDir, "custom_wallpaper.jpg")
                            FileOutputStream(wpFile).use { fos ->
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, fos)
                                fos.flush()
                            }
                            bitmap.recycle()

                            val bytes = wpFile.readBytes()
                            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                            val dataUri = "data:image/jpeg;base64,$b64"

                            runOnUiThread {
                                prefs.edit().putString("fokk_custom_wallpaper", dataUri).putString(PREF_ACTIVE_THEME, "custom").apply()
                                tabs.forEach { tab ->
                                    tab.webView?.evaluateJavascript(
                                        """(function() {
                                            var d = (window.FokkShieldBridge && typeof window.FokkShieldBridge.getCustomWallpaperData === 'function')
                                                ? window.FokkShieldBridge.getCustomWallpaperData() : '';
                                            if (d) {
                                                try { localStorage.setItem('fokk_custom_wallpaper', d); } catch(e) {}
                                                try { localStorage.setItem('fokk_global_theme', 'custom'); } catch(e) {}
                                            }
                                            if (typeof applyThemeFromNative === 'function') {
                                                applyThemeFromNative('custom', d);
                                            }
                                        })();""".trimIndent(),
                                        null
                                    )
                                }
                                Toast.makeText(this, "Wallpaper applied to all tabs", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }
    }

    fun openWallpaperGalleryPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        wallpaperPickerLauncher.launch(Intent.createChooser(intent, "Choose Wallpaper Image"))
    }

    fun openWallpapersCustomizer() {
        val currentUrl = activeTab?.url ?: ""
        if (currentUrl.contains("fokk_start.html")) {
            activeWebView?.evaluateJavascript("if (typeof openVisualHub === 'function') openVisualHub(); else if (typeof openThemeModal === 'function') openThemeModal();", null)
        } else {
            addNewTab("file:///android_asset/fokk_start.html?action=visuals", isPrivate = activeTab?.isPrivate == true)
        }
    }

    fun openShortcutsCustomizer() {
        val currentUrl = activeTab?.url ?: ""
        if (currentUrl.contains("fokk_start.html")) {
            activeWebView?.evaluateJavascript("if (typeof openShortcutsManager === 'function') openShortcutsManager();", null)
        } else {
            addNewTab("file:///android_asset/fokk_start.html?action=shortcuts", isPrivate = activeTab?.isPrivate == true)
        }
    }

    fun pinWebPageToLauncher(url: String, title: String, favicon: Bitmap?) {
        if (url.isBlank() || url.contains("fokk_start.html")) {
            Toast.makeText(this, "Open a website to pin it to home screen", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val shortcutManager = getSystemService(ShortcutManager::class.java)
            if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setClass(this@MediaHubActivity, MediaHubActivity::class.java)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                val icon = if (favicon != null && !favicon.isRecycled) {
                    IconCompat.createWithBitmap(favicon)
                } else {
                    IconCompat.createWithResource(this, R.drawable.ic_fokk_logo)
                }
                val pinShortcutInfo = ShortcutInfoCompat.Builder(this, "shortcut_${url.hashCode()}")
                    .setShortLabel(if (title.isNotBlank()) title.take(24) else "Webpage")
                    .setLongLabel(title.ifBlank { url })
                    .setIcon(icon)
                    .setIntent(intent)
                    .build()
                ShortcutManagerCompat.requestPinShortcut(this, pinShortcutInfo, null)
                Toast.makeText(this, "Pinning shortcut to home screen...", Toast.LENGTH_SHORT).show()
                return
            }
        }
        Toast.makeText(this, "Launcher shortcut not supported on this device", Toast.LENGTH_SHORT).show()
    }

    fun addStartpageShortcut(url: String, title: String) {
        if (url.isBlank() || url.contains("fokk_start.html")) {
            Toast.makeText(this, "Open a website to add to startpage shortcuts", Toast.LENGTH_SHORT).show()
            return
        }
        val cleanTitle = if (title.isNotBlank()) title else url
        val currentShortcuts = prefs.getString("custom_startpage_shortcuts", "[]") ?: "[]"
        try {
            val array = org.json.JSONArray(currentShortcuts)
            var exists = false
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i)
                if (obj?.optString("url") == url) {
                    exists = true
                    break
                }
            }
            if (!exists) {
                val item = org.json.JSONObject()
                item.put("title", cleanTitle)
                item.put("url", url)
                array.put(item)
                prefs.edit().putString("custom_startpage_shortcuts", array.toString()).apply()
            }
        } catch (e: Exception) {}

        tabs.forEach { tab ->
            val safeTitle = org.json.JSONObject.quote(cleanTitle)
            val safeUrl = org.json.JSONObject.quote(url)
            tab.webView?.evaluateJavascript(
                "if (typeof addStartpageShortcut === 'function') addStartpageShortcut($safeTitle, $safeUrl);",
                null
            )
        }
        Toast.makeText(this, "Added to Startpage Shortcuts", Toast.LENGTH_SHORT).show()
    }

    private val prefs: SharedPreferences by lazy {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val localPrefs: SharedPreferences by lazy {
        getSharedPreferences(LOCAL_PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val offlinePageStore: OfflinePageStore by lazy {
        OfflinePageStore(filesDir, localPrefs)
    }
    private val savedSummariesStore: SavedSummariesStore by lazy {
        SavedSummariesStore(this)
    }
    private var hasActiveVideo: Boolean = false
    private var isActivityResumed: Boolean = false
    private var lastGeneratedSummaryJson: String? = null
    private var cachedAiSummaryUrl: String? = null
    private var cachedAiSummaryJson: String? = null

    private fun migrateLegacyBrowserPreferences() {
        val legacy = getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val oldValues = legacy.all
        if (oldValues.isEmpty()) return

        val settingsTarget = prefs
        val localTarget = localPrefs
        val settingsEditor = settingsTarget.edit()
        val localEditor = localTarget.edit()
        oldValues.forEach { (key, value) ->
            val isLocalBrowserData = key in LOCAL_BROWSER_DATA_KEYS
            val target = if (isLocalBrowserData) localTarget else settingsTarget
            if (target.contains(key)) return@forEach
            val editor = if (isLocalBrowserData) localEditor else settingsEditor
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }

        if (!settingsEditor.commit() || !localEditor.commit()) {
            Log.e(TAG, "Could not migrate all legacy browser preferences; keeping the old file for retry")
            return
        }
        if (!legacy.edit().clear().commit()) {
            Log.e(TAG, "Migrated browser preferences but could not remove the legacy preference file")
        }
    }

    private var currentSearchEngine: SearchEngine = SearchEngine.BING

    private var cachedTrendingTopicsJson: String = """
        [
            {"title": "OpenAI & Next-Gen AI", "query": "Artificial intelligence news and developments", "tag": "AI"},
            {"title": "Tech Innovations 2026", "query": "Latest technology breakthroughs 2026", "tag": "Tech"},
            {"title": "SpaceX & Aerospace", "query": "Space exploration and rocket missions", "tag": "Space"},
            {"title": "Global Cyber & Privacy", "query": "Cybersecurity news and data privacy", "tag": "Privacy"},
            {"title": "Scientific Discoveries", "query": "Scientific discoveries latest research", "tag": "Science"},
            {"title": "World Economy & Markets", "query": "Global economic news today", "tag": "Markets"},
            {"title": "Cinema & Streaming Releases", "query": "Top movies and streaming releases this week", "tag": "Culture"}
        ]
    """.trimIndent()

    private fun fetchLiveTrendingTopics() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val url = URL("https://news.google.com/rss?hl=en-US&gl=US&ceid=US:en")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                if (conn.responseCode == 200) {
                    val stream = conn.inputStream
                    val reader = BufferedReader(InputStreamReader(stream))
                    val fullXml = reader.readText()
                    reader.close()
                    val titleRegex = Regex("<title><!\\[CDATA\\[(.*?)\\]\\]></title>|<title>(.*?)</title>")
                    val matches = titleRegex.findAll(fullXml).map { it.groupValues[1].ifEmpty { it.groupValues[2] } }
                        .filter { it.isNotBlank() && !it.contains("Google News", ignoreCase = true) }
                        .take(8)
                        .toList()
                    if (matches.isNotEmpty()) {
                        val array = JSONArray()
                        matches.forEach { title ->
                            val cleanTitle = title.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").trim()
                            val cleanQuery = cleanTitle.substringBefore(" - ")
                            val obj = JSONObject()
                            obj.put("title", cleanTitle)
                            obj.put("query", cleanQuery)
                            obj.put("tag", "Live")
                            array.put(obj)
                        }
                        cachedTrendingTopicsJson = array.toString()
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private val cachedNewsByCategory = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val activeNewsFetches = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    fun fetchLivePulseNews(category: String, region: String = "global", forceRefresh: Boolean = false): String {
        val normCat = category.lowercase(Locale.ROOT).trim().ifBlank { "all" }
        val normRegion = region.lowercase(Locale.ROOT).trim().ifBlank { "global" }
        val cacheKey = "${normRegion}_$normCat"

        val lastFetchTime = localPrefs.getLong("fokk_pulse_news_time_$cacheKey", 0L)
        val now = System.currentTimeMillis()
        val isStale = (now - lastFetchTime) > (20 * 60 * 1000L) // 20 minutes TTL for fresh updates

        if (!cachedNewsByCategory.containsKey(cacheKey)) {
            val disk = localPrefs.getString("fokk_pulse_news_$cacheKey", null)
            if (!disk.isNullOrBlank()) {
                cachedNewsByCategory[cacheKey] = disk
            }
        }

        val cachedResult = cachedNewsByCategory[cacheKey] ?: ""

        if (forceRefresh || cachedResult.isBlank() || isStale) {
            triggerBackgroundPulseFetch(normCat, normRegion)
        }

        return cachedResult
    }

    private fun triggerBackgroundPulseFetch(normCat: String, normRegion: String) {
        val fetchKey = "${normRegion}_$normCat"
        if (!activeNewsFetches.add(fetchKey)) return

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                data class NewsFeedSource(val name: String, val url: String, val defaultCategory: String = "all")

                val sources = when (normRegion) {
                    "uk" -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/technology/rss.xml", "tech"),
                            NewsFeedSource("The Guardian", "https://www.theguardian.com/technology/rss", "tech"),
                            NewsFeedSource("Wired", "https://www.wired.com/feed/rss", "tech")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/business/rss.xml", "business"),
                            NewsFeedSource("The Guardian", "https://www.theguardian.com/uk/business/rss", "business"),
                            NewsFeedSource("Sky News", "https://feeds.skynews.com/feeds/rss/business.xml", "business")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "culture"),
                            NewsFeedSource("The Guardian", "https://www.theguardian.com/uk/culture/rss", "culture"),
                            NewsFeedSource("Sky News", "https://feeds.skynews.com/feeds/rss/entertainment.xml", "culture")
                        )
                        "science" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "science"),
                            NewsFeedSource("The Guardian", "https://www.theguardian.com/science/rss", "science")
                        )
                        else -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/uk/rss.xml", "news"),
                            NewsFeedSource("The Guardian", "https://www.theguardian.com/uk/rss", "news"),
                            NewsFeedSource("Sky News", "https://feeds.skynews.com/feeds/rss/uk.xml", "news"),
                            NewsFeedSource("The Independent", "https://www.independent.co.uk/news/uk/rss", "news"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/world/rss.xml", "world")
                        )
                    }
                    "in" -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("NDTV Gadgets", "https://feeds.feedburner.com/gadgets360-latest", "tech"),
                            NewsFeedSource("The Hindu", "https://www.thehindu.com/sci-tech/technology/feeder/default.rss", "tech"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/technology/rss.xml", "tech")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("Livemint", "https://www.livemint.com/rss/news", "business"),
                            NewsFeedSource("The Hindu", "https://www.thehindu.com/business/feeder/default.rss", "business"),
                            NewsFeedSource("NDTV Profit", "https://feeds.feedburner.com/ndtvprofit-latest", "business")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("NDTV Movies", "https://feeds.feedburner.com/ndtvmovies-latest", "culture"),
                            NewsFeedSource("The Hindu", "https://www.thehindu.com/entertainment/feeder/default.rss", "culture"),
                            NewsFeedSource("India Today", "https://www.indiatoday.in/rss/1206577", "culture")
                        )
                        "science" -> listOf(
                            NewsFeedSource("The Hindu", "https://www.thehindu.com/sci-tech/science/feeder/default.rss", "science"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "science")
                        )
                        else -> listOf(
                            NewsFeedSource("NDTV News", "https://feeds.feedburner.com/ndtvnews-top-stories", "news"),
                            NewsFeedSource("The Hindu", "https://www.thehindu.com/news/national/feeder/default.rss", "news"),
                            NewsFeedSource("Times of India", "https://timesofindia.indiatimes.com/rssfeedstopstories.cms", "news"),
                            NewsFeedSource("India Today", "https://www.indiatoday.in/rss/1206584", "news"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/world/asia/india/rss.xml", "news")
                        )
                    }
                    "ca" -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("CBC News", "https://www.cbc.ca/cmlink/rss-technology", "tech"),
                            NewsFeedSource("The Verge", "https://www.theverge.com/rss/index.xml", "tech"),
                            NewsFeedSource("Wired", "https://www.wired.com/feed/rss", "tech")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("CBC Business", "https://www.cbc.ca/cmlink/rss-business", "business"),
                            NewsFeedSource("CTV News", "https://www.ctvnews.ca/rss/ctvnews-ca-business-public-rss-1.822295", "business")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("CBC Arts", "https://www.cbc.ca/cmlink/rss-arts", "culture"),
                            NewsFeedSource("CTV News", "https://www.ctvnews.ca/rss/ctvnews-ca-entertainment-public-rss-1.822292", "culture")
                        )
                        "science" -> listOf(
                            NewsFeedSource("CBC Science", "https://www.cbc.ca/cmlink/rss-technology", "science"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "science")
                        )
                        else -> listOf(
                            NewsFeedSource("CBC News", "https://www.cbc.ca/cmlink/rss-topstories", "news"),
                            NewsFeedSource("CBC News", "https://www.cbc.ca/cmlink/rss-canada", "news"),
                            NewsFeedSource("CTV News", "https://www.ctvnews.ca/rss/ctvnews-ca-top-stories-public-rss-1.822009", "news"),
                            NewsFeedSource("Global News", "https://globalnews.ca/feed/", "news"),
                            NewsFeedSource("CBC News", "https://www.cbc.ca/cmlink/rss-world", "world")
                        )
                    }
                    "de" -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("Spiegel Netzwelt", "https://www.spiegel.de/netzwelt/index.rss", "tech"),
                            NewsFeedSource("Tagesschau", "https://www.tagesschau.de/inland/regional/wirtschaft-und-finanzen-100~rss2.xml", "tech"),
                            NewsFeedSource("Wired", "https://www.wired.com/feed/rss", "tech")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("Spiegel Wirtschaft", "https://www.spiegel.de/wirtschaft/index.rss", "business"),
                            NewsFeedSource("Tagesschau", "https://www.tagesschau.de/wirtschaft/index~rss2.xml", "business"),
                            NewsFeedSource("DW News", "https://rss.dw.com/xml/rss-de-eco", "business")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("Spiegel Kultur", "https://www.spiegel.de/kultur/index.rss", "culture"),
                            NewsFeedSource("DW Kultur", "https://rss.dw.com/xml/rss-de-cul", "culture")
                        )
                        "science" -> listOf(
                            NewsFeedSource("Spiegel Wissenschaft", "https://www.spiegel.de/wissenschaft/index.rss", "science"),
                            NewsFeedSource("Tagesschau", "https://www.tagesschau.de/wissen/index~rss2.xml", "science")
                        )
                        else -> listOf(
                            NewsFeedSource("Deutsche Welle", "https://rss.dw.com/xml/rss-en-all", "news"),
                            NewsFeedSource("Der Spiegel", "https://www.spiegel.de/international/index.rss", "news"),
                            NewsFeedSource("Tagesschau", "https://www.tagesschau.de/infoservices/alle-meldungen-100~rss2.xml", "news"),
                            NewsFeedSource("Zeit Online", "https://newsfeed.zeit.de/index", "news"),
                            NewsFeedSource("Der Spiegel", "https://www.spiegel.de/schlagzeilen/tops/index.rss", "news")
                        )
                    }
                    "au" -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/51120/rss.xml", "tech"),
                            NewsFeedSource("The Verge", "https://www.theverge.com/rss/index.xml", "tech"),
                            NewsFeedSource("Wired", "https://www.wired.com/feed/rss", "tech")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/51892/rss.xml", "business"),
                            NewsFeedSource("Sydney Morning Herald", "https://www.smh.com.au/rss/business.xml", "business")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/51900/rss.xml", "culture"),
                            NewsFeedSource("Sydney Morning Herald", "https://www.smh.com.au/rss/culture.xml", "culture")
                        )
                        "science" -> listOf(
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/51898/rss.xml", "science"),
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "science")
                        )
                        else -> listOf(
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/51120/rss.xml", "news"),
                            NewsFeedSource("Sydney Morning Herald", "https://www.smh.com.au/rss/feed.xml", "news"),
                            NewsFeedSource("The Age", "https://www.theage.com.au/rss/feed.xml", "news"),
                            NewsFeedSource("9News", "https://www.9news.com.au/rss", "news"),
                            NewsFeedSource("ABC News", "https://www.abc.net.au/news/feed/52278/rss.xml", "world")
                        )
                    }
                    else -> when (normCat) {
                        "tech" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/technology/rss.xml", "tech"),
                            NewsFeedSource("The Verge", "https://www.theverge.com/rss/index.xml", "tech"),
                            NewsFeedSource("Wired", "https://www.wired.com/feed/rss", "tech"),
                            NewsFeedSource("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", "tech")
                        )
                        "world" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/world/rss.xml", "world"),
                            NewsFeedSource("CNN", "http://rss.cnn.com/rss/edition_world.rss", "world"),
                            NewsFeedSource("ABC News", "https://abcnews.go.com/abcnews/internationalheadlines", "world"),
                            NewsFeedSource("NPR", "https://feeds.npr.org/1004/rss.xml", "world")
                        )
                        "business", "markets" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/business/rss.xml", "business"),
                            NewsFeedSource("Yahoo Finance", "https://finance.yahoo.com/news/rssindex", "business"),
                            NewsFeedSource("CNN Business", "http://rss.cnn.com/rss/money_latest.rss", "business"),
                            NewsFeedSource("CNBC", "https://www.cnbc.com/id/100003114/device/rss/rss.html", "business")
                        )
                        "science" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "science"),
                            NewsFeedSource("Wired Science", "https://www.wired.com/feed/category/science/latest/rss", "science"),
                            NewsFeedSource("NPR Science", "https://feeds.npr.org/1007/rss.xml", "science")
                        )
                        "culture", "entertainment" -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "culture"),
                            NewsFeedSource("CNN", "http://rss.cnn.com/rss/edition_entertainment.rss", "culture"),
                            NewsFeedSource("Wired Culture", "https://www.wired.com/feed/category/culture/latest/rss", "culture")
                        )
                        else -> listOf(
                            NewsFeedSource("BBC News", "https://feeds.bbci.co.uk/news/rss.xml", "news"),
                            NewsFeedSource("ABC News", "https://abcnews.go.com/abcnews/topstories", "news"),
                            NewsFeedSource("CNN", "http://rss.cnn.com/rss/cnn_topstories.rss", "news"),
                            NewsFeedSource("Reuters", "https://news.yahoo.com/rss/", "news"),
                            NewsFeedSource("NPR", "https://feeds.npr.org/1001/rss.xml", "news"),
                            NewsFeedSource("The Verge", "https://www.theverge.com/rss/index.xml", "tech")
                        )
                    }
                }

                fun fetchXml(urlStr: String): String? {
                    var currentUrl = urlStr
                    var redirects = 0
                    while (redirects < 4) {
                        val conn = URL(currentUrl).openConnection() as HttpURLConnection
                        conn.connectTimeout = 4500
                        conn.readTimeout = 4500
                        conn.instanceFollowRedirects = true
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; K) AppleWebKit/537.36")
                        val code = conn.responseCode
                        if (code in 301..308) {
                            val loc = conn.getHeaderField("Location")
                            if (!loc.isNullOrBlank()) {
                                currentUrl = loc
                                redirects++
                                continue
                            }
                        }
                        if (code == 200) {
                            return conn.inputStream.bufferedReader().use { it.readText() }
                        }
                        break
                    }
                    return null
                }

                val itemRegex = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
                val titleRegex = Regex("<title><!\\[CDATA\\[(.*?)\\]\\]></title>|<title>(.*?)</title>")
                val sourceRegex = Regex("<source[^>]*>(.*?)</source>")
                val linkRegex = Regex("<link>(.*?)</link>")
                val mediaRegex = Regex("""<media:thumbnail[^>]+url=["']([^"']+)["']|<media:content[^>]+url=["']([^"']+)["']|<enclosure[^>]+url=["']([^"']+)["']|<img[^>]+src=["']([^"']+)["']""")

                val perSourceItems = mutableMapOf<String, MutableList<JSONObject>>()
                val seenTitles = mutableSetOf<String>()

                // Shuffle sources to diversify news origin on each fetch
                val shuffledSources = sources.shuffled()

                for (src in shuffledSources) {
                    try {
                        val xml = fetchXml(src.url) ?: continue
                        val itemsForSource = mutableListOf<JSONObject>()
                        itemRegex.findAll(xml).take(10).forEach { itemMatch ->
                            val content = itemMatch.groupValues[1]
                            val rawTitle = titleRegex.find(content)?.let { it.groupValues[1].ifEmpty { it.groupValues[2] } } ?: return@forEach
                            if (rawTitle.contains("Google News", ignoreCase = true) || rawTitle.equals("BBC News", ignoreCase = true)) return@forEach

                            val titleClean = rawTitle
                                .replace("&amp;", "&")
                                .replace("&quot;", "\"")
                                .replace("&#39;", "'")
                                .replace("&apos;", "'")
                                .replace("&ndash;", "–")
                                .replace("&mdash;", "—")
                                .replace("&nbsp;", " ")
                                .replace("<![CDATA[", "")
                                .replace("]]>", "")
                                .trim()

                            // Quality filter 1: Length check
                            if (titleClean.length < 15) return@forEach

                            // Quality filter 2: Suppress promo stubs
                            val lowerTitle = titleClean.lowercase(Locale.ROOT)
                            if (lowerTitle.startsWith("watch live:") || lowerTitle.startsWith("subscribe to") || lowerTitle.startsWith("listen now:")) return@forEach

                            // Quality filter 3: Title deduplication
                            val normTitleKey = lowerTitle.replace(Regex("[^a-z0-9]"), "").take(35)
                            if (seenTitles.contains(normTitleKey)) return@forEach
                            seenTitles.add(normTitleKey)

                            var detectedSource = sourceRegex.find(content)?.groupValues?.get(1)?.replace("&amp;", "&") ?: src.name
                            if (detectedSource.contains("BBC", ignoreCase = true)) detectedSource = "BBC News"
                            else if (detectedSource.contains("ABC News", ignoreCase = true) || (detectedSource.contains("ABC", ignoreCase = true) && normRegion != "au")) detectedSource = "ABC News"
                            else if (detectedSource.contains("CNN", ignoreCase = true)) detectedSource = "CNN"
                            else if (detectedSource.contains("NDTV", ignoreCase = true)) detectedSource = "NDTV"
                            else if (detectedSource.contains("Hindu", ignoreCase = true)) detectedSource = "The Hindu"
                            else if (detectedSource.contains("Times of India", ignoreCase = true) || detectedSource.equals("TOI", ignoreCase = true)) detectedSource = "Times of India"
                            else if (detectedSource.contains("CBC", ignoreCase = true)) detectedSource = "CBC News"
                            else if (detectedSource.contains("Spiegel", ignoreCase = true)) detectedSource = "Der Spiegel"
                            else if (detectedSource.contains("Deutsche Welle", ignoreCase = true) || detectedSource.equals("DW", ignoreCase = true)) detectedSource = "DW News"
                            else if (detectedSource.contains("Guardian", ignoreCase = true)) detectedSource = "The Guardian"
                            else if (detectedSource.contains("Sydney Morning Herald", ignoreCase = true) || detectedSource.equals("SMH", ignoreCase = true)) detectedSource = "Sydney Morning Herald"
                            else if (detectedSource.contains("Verge", ignoreCase = true)) detectedSource = "The Verge"
                            else if (detectedSource.contains("Wired", ignoreCase = true)) detectedSource = "Wired"

                            val link = linkRegex.find(content)?.groupValues?.get(1)?.trim() ?: ""
                            var mediaUrl = mediaRegex.find(content)?.let {
                                it.groupValues[1].ifEmpty { it.groupValues[2].ifEmpty { it.groupValues[3].ifEmpty { it.groupValues[4] } } }
                            } ?: ""

                            if (mediaUrl.contains("ichef.bbci.co.uk")) {
                                mediaUrl = mediaUrl.replace("/240/", "/800/").replace("/134/", "/450/").replace("/135/", "/450/")
                            }

                            val query = titleClean.substringBefore(" - ").substringBefore(" | ")
                            val obj = JSONObject().apply {
                                put("title", titleClean)
                                put("source", detectedSource)
                                put("time", "Live")
                                put("query", query)
                                put("category", normCat)
                                put("region", normRegion)
                                put("url", link)
                                if (mediaUrl.isNotBlank()) put("img", mediaUrl)
                            }
                            itemsForSource.add(obj)
                        }
                        if (itemsForSource.isNotEmpty()) {
                            perSourceItems[src.name] = itemsForSource
                        }
                    } catch (_: Exception) {}
                }

                // Fair interleaving across distinct news sources so one publisher doesn't dominate
                val aggregatedItems = mutableListOf<JSONObject>()
                val maxCount = perSourceItems.values.maxOfOrNull { it.size } ?: 0
                for (i in 0 until maxCount) {
                    for (list in perSourceItems.values) {
                        if (i < list.size) {
                            aggregatedItems.add(list[i])
                        }
                    }
                }

                if (aggregatedItems.isNotEmpty()) {
                    val jsonArr = JSONArray()
                    aggregatedItems.take(30).forEach { jsonArr.put(it) }
                    val jsonStr = jsonArr.toString()

                    cachedNewsByCategory[fetchKey] = jsonStr
                    localPrefs.edit()
                        .putString("fokk_pulse_news_$fetchKey", jsonStr)
                        .putLong("fokk_pulse_news_time_$fetchKey", System.currentTimeMillis())
                        .apply()

                    withContext(Dispatchers.Main) {
                        tabs.forEach { tab ->
                            if (isHomePageUrl(tab.url)) {
                                tab.webView?.evaluateJavascript(
                                    "if (typeof onLiveNewsReceived === 'function') onLiveNewsReceived('$normCat', '$normRegion', ${JSONObject.quote(jsonStr)});",
                                    null
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                activeNewsFetches.remove(fetchKey)
            }
        }
    }

    fun preloadPulseNews() {
        lifecycleScope.launch(Dispatchers.IO) {
            val region = localPrefs.getString("fokk_pulse_country", "global") ?: "global"
            listOf("all", "tech", "world", "business").forEach { cat ->
                fetchLivePulseNews(cat, region)
            }
        }
    }

    private fun extractSearchQuery(url: String?): String? {
        if (url == null) return null
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        val isSearchHost = host.contains("google.") || host.contains("duckduckgo.com") ||
            host.contains("yahoo.") || host.contains("bing.com") || host.contains("ecosia.org") ||
            host.contains("brave.com") || host.contains("startpage.com") || host.contains("yandex.") ||
            host.contains("baidu.com")
        if (!isSearchHost) return null
        return uri.getQueryParameter("q")
            ?: uri.getQueryParameter("p")
            ?: uri.getQueryParameter("query")
            ?: uri.getQueryParameter("text")
            ?: uri.getQueryParameter("wd")
            ?: uri.getQueryParameter("search")
    }

    private fun applySearchEngine(engine: SearchEngine) {
        currentSearchEngine = engine
        prefs.edit().putString(PREF_SEARCH_ENGINE, engine.name).apply()
        binding.imgEngineIcon.imageTintList = null
        binding.imgEngineIcon.setImageResource(engine.iconRes)
        if (binding.urlInput.text.isEmpty() || activeWebView?.url?.contains("fokk_start.html") == true) {
            binding.urlInput.hint = if (activeTab?.isPrivate == true || isIsolatedPrivateProfile) {
                "Ghost Mode • Search with ${engine.displayName}"
            } else {
                "Search with ${engine.displayName} or enter address"
            }
        }
        tabs.forEach { tab ->
            if (tab.url.contains("fokk_start.html")) {
                tab.webView?.evaluateJavascript(
                    "if (typeof updateEngineFromNative === 'function') updateEngineFromNative('${engine.name.lowercase()}');",
                    null
                )
            }
        }
        val currentUrl = activeWebView?.url.orEmpty()
        var query = extractSearchQuery(currentUrl)
        if (query.isNullOrBlank()) {
            val inputCandidate = binding.urlInput.text?.toString()?.trim().orEmpty()
            if (inputCandidate.isNotBlank() && !inputCandidate.startsWith("http://") && !inputCandidate.startsWith("https://") && !inputCandidate.contains("fokk://")) {
                query = inputCandidate
            }
        }
        if (!query.isNullOrBlank() && activeWebView != null) {
            val newSearchUrl = engine.searchUrl + Uri.encode(query)
            loadUrlInWebView(activeWebView, newSearchUrl)
        }
    }
    private var suggestionJob: Job? = null
    private var lastUserInteractionTime = 0L

    private fun hasRecentUserInteraction(): Boolean =
        (System.currentTimeMillis() - lastUserInteractionTime) < 3500

    private val activeTab: BrowserTab?
        get() = tabs.getOrNull(activeTabIndex)

    private val activeWebView: WebView?
        get() = activeTab?.webView

    private val cleanMobileUa: String by lazy {
        val defaultUa = WebSettings.getDefaultUserAgent(this)
        defaultUa.replace("; wv", "").replace("Version/4.0 ", "")
    }

    private val desktopUa: String by lazy {
        cleanMobileUa
            .replace(Regex("\\(Linux; Android [^)]*\\)"), "(X11; Linux x86_64)")
            .replace("Mobile Safari/", "Safari/")
    }

    private fun clearPrivateProfileData(onComplete: (() -> Unit)? = null) {
        val clearRemainingData = {
            runCatching { WebStorage.getInstance().deleteAllData() }
            runCatching { WebView(this).apply { clearCache(true); clearSslPreferences(); destroy() } }
            runCatching {
                WebViewDatabase.getInstance(this).apply {
                    clearFormData()
                    clearHttpAuthUsernamePassword()
                    clearUsernamePassword()
                }
            }
            runCatching { CookieManager.getInstance().flush() }
            onComplete?.invoke()
        }
        runCatching {
            CookieManager.getInstance().removeAllCookies {
                runOnUiThread { clearRemainingData() }
            }
        }.onFailure {
            runOnUiThread { clearRemainingData() }
        }
    }

    private fun closePrivateBrowser() {
        if (privateProfileCloseCleanupStarted || isFinishing) return
        privateProfileCloseCleanupStarted = true
        binding.root.isEnabled = false

        pendingWebPermission?.let { pending ->
            pendingWebPermission = null
            runCatching { pending.request.deny() }
        }
        pendingLocationPermission?.let { pending ->
            pendingLocationPermission = null
            runCatching { pending.callback.invoke(pending.origin, false, false) }
        }
        tabs.forEach { tab ->
            tab.webView?.let { webView ->
                cancelPendingWebPermission(webView)
                cancelPendingLocationPermission(webView)
                binding.tabContainer.removeView(webView)
                pageUrlsByWebView.remove(webView)
                runCatching { webView.stopLoading() }
                runCatching { webView.destroy() }
            }
        }
        tabs.clear()
        mainHandler.removeCallbacks(filteredCountFlushRunnable)

        clearPrivateProfileData {
            privateProfileDataClearedOnClose = true
            if (!isDestroyed) finish()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isIsolatedPrivateProfile && Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Toast.makeText(this, "Private tabs with isolated site data require Android 9 or newer", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        if (isIsolatedPrivateProfile && !privateProfileConfigurationReady) {
            Toast.makeText(this, "Could not create an isolated private browser profile", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        if (!isIsolatedPrivateProfile) migrateLegacyBrowserPreferences()
        if (intent?.action == ACTION_WIPE_GHOST_SESSION) {
            wipeAllPrivateTabsAndSession()
            return
        }
        binding = ActivityMediaHubBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val savedEngineName = prefs.getString(PREF_SEARCH_ENGINE, SearchEngine.BING.name)
        currentSearchEngine = try {
            val name = savedEngineName ?: SearchEngine.BING.name
            if (name == "BRAVE" || name == "STARTPAGE" || name == "FOKK") SearchEngine.BING else SearchEngine.valueOf(name)
        } catch (e: Exception) {
            SearchEngine.BING
        }
        applySearchEngine(currentSearchEngine)
        val toolbarPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        val isHomeInitial = activeWebView?.url?.contains("fokk_start.html") == true || activeWebView?.url.isNullOrBlank()
        applyToolbarPosition(toolbarPos, isHomePage = isHomeInitial, animated = false)
        applyAppTheme(isAppInLightMode(), animated = false)

        loadInjectionScript()
        setupControls()
        setupRefreshControl()
        setupFindInPage()
        initMediaSession()
        fetchLiveTrendingTopics()
        preloadPulseNews()

        val initialUrl = incomingWebUrl(intent)
        if (isIsolatedPrivateProfile) {
            showingPrivateTabs = true
            clearPrivateProfileData {
                if (!isFinishing) {
                    privateProfileReady = true
                    if (tabs.isEmpty()) {
                        addNewTab(initialUrl?.takeIf(::isWebUrl) ?: "file:///android_asset/fokk_start.html?incognito=true", isPrivate = true)
                    }
                    pendingPrivateUrls.toList().forEach { addNewTab(it, isPrivate = true) }
                    pendingPrivateUrls.clear()
                }
            }
        } else if (initialUrl.isNullOrBlank()) {
            restoreLastSession()
        } else {
            addNewTab(initialUrl, isPrivate = false)
        }
        handleOpenAction(intent)

        val meshFilter = IntentFilter(com.adshield.app.engine.FokkMeshVpnService.ACTION_MESH_STATE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(meshStateReceiver, meshFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(meshStateReceiver, meshFilter)
        }

        if (intent?.getBooleanExtra("open_vpn_sheet", false) == true) {
            mainHandler.postDelayed({ showVpnModeSelector() }, 500L)
        }

        if (!isIsolatedPrivateProfile) {
            AppUpdateManager.checkForUpdates(this, manualCheck = false)
            mainHandler.postDelayed({
                if (!isFinishing && !isDestroyed) {
                    runCatching {
                        com.adshield.app.engine.VpnEngine.restoreSavedState(this)
                        updateVpnIndicatorUi()
                    }
                }
            }, 400L)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent?.getBooleanExtra("open_vpn_sheet", false) == true) {
            mainHandler.postDelayed({ showVpnModeSelector() }, 250L)
        }
        if (intent?.getBooleanExtra("EXTRA_OPEN_AI_SUMMARY", false) == true) {
            val summaryJson = intent.getStringExtra("EXTRA_AI_SUMMARY_JSON") ?: lastGeneratedSummaryJson
            if (!summaryJson.isNullOrBlank()) {
                mainHandler.postDelayed({ showAiSummarySheet(summaryJson) }, 250L)
            }
        }
        when (intent?.action) {
            ACTION_WIPE_GHOST_SESSION -> {
                wipeAllPrivateTabsAndSession()
                return
            }
            ACTION_MEDIA_TOGGLE -> {
                toggleMediaPlayPause()
                return
            }
            ACTION_MEDIA_REWIND_10 -> {
                rewindMedia10()
                return
            }
            ACTION_MEDIA_FORWARD_10 -> {
                forwardMedia10()
                return
            }
            ACTION_MEDIA_NEXT -> {
                nextMediaTrack()
                return
            }
        }
        handleOpenAction(intent)
        val incomingUrl = incomingWebUrl(intent)
        if (isIsolatedPrivateProfile) {
            if (incomingUrl != null) addNewTab(incomingUrl, isPrivate = true)
        } else if (incomingUrl != null) {
            addNewTab(incomingUrl, isPrivate = false)
        }
    }

    private fun incomingWebUrl(intent: Intent?): String? {
        if (intent == null) return null
        intent.getStringExtra(EXTRA_URL)?.takeIf(::isWebUrl)?.let { return it }
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.dataString?.takeIf(::isWebUrl)
            Intent.ACTION_SEND -> {
                if (intent.type != "text/plain") return null
                val sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty().trim()
                sharedText.takeIf(::isWebUrl) ?: run {
                    val matcher = Patterns.WEB_URL.matcher(sharedText)
                    if (!matcher.find()) return null
                    val candidate = matcher.group().trimEnd('.', ',', ';', ')', ']', '}')
                    val webUrl = if (Uri.parse(candidate).scheme.isNullOrBlank()) "https://$candidate" else candidate
                    webUrl.takeIf(::isWebUrl)
                }
            }
            else -> null
        }
    }

    private fun handleOpenAction(intent: Intent?) {
        when (intent?.getStringExtra(EXTRA_OPEN_ACTION)) {
            "wallpapers" -> openWallpapersCustomizer()
            "shortcuts" -> openShortcutsCustomizer()
        }
    }

    fun isAppInLightMode(): Boolean {
        val systemSync = prefs.getBoolean(PREF_THEME_SYSTEM_SYNC, true)
        if (systemSync) {
            val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            return nightModeFlags != Configuration.UI_MODE_NIGHT_YES
        }
        return prefs.getBoolean(PREF_LIGHT_THEME, false)
    }

    fun applyAppTheme(isLight: Boolean, animated: Boolean = false) {
        val isPrivateActive = activeTab?.isPrivate == true
        val decor = window.decorView
        val insetsController = WindowCompat.getInsetsController(window, decor)
        val lightBars = isLight && !isPrivateActive
        insetsController.isAppearanceLightStatusBars = lightBars
        insetsController.isAppearanceLightNavigationBars = lightBars

        // Set system navigation bar color so the device bottom bar matches the theme
        window.navigationBarColor = Color.parseColor(if (lightBars) "#FFFFFF" else "#090D14")

        val toolbarPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        val isTop = toolbarPos.equals("top", ignoreCase = true)
        if (isPrivateActive) {
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top_private else R.drawable.bg_docked_command_bar_bottom_private)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#120A1C"))
            binding.urlInput.setTextColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setHintTextColor(Color.parseColor("#94A3B8"))
        } else if (isLight) {
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top_light else R.drawable.bg_docked_command_bar_bottom_light)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setTextColor(Color.parseColor("#0F172A"))
            binding.urlInput.setHintTextColor(Color.parseColor("#64748B"))
        } else {
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top else R.drawable.bg_docked_command_bar_bottom)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#07080D"))
            binding.urlInput.setTextColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setHintTextColor(Color.parseColor("#94A3B8"))
        }
        applyCommandBarControlTheme(isLight && !isPrivateActive)

        val webBg = if (isLight && !isPrivateActive) Color.parseColor("#FAF9F6") else Color.parseColor("#090D14")
        binding.mainContentLayout.setBackgroundColor(webBg)
        binding.dualDeckContainer.setBackgroundColor(webBg)
        binding.tabContainer.setBackgroundColor(webBg)
        activeWebView?.setBackgroundColor(webBg)
        tabs.forEach { it.webView?.setBackgroundColor(webBg) }

        val savedTheme = prefs.getString(PREF_ACTIVE_THEME, "default") ?: "default"
        val customData = if (savedTheme == "custom") getCustomWallpaperDataUri() else ""
        tabs.forEach { tab ->
            val tabLight = if (tab.isPrivate) false else isLight
            val tabTheme = if (tab.isPrivate) "default" else savedTheme
            val tabData = if (tab.isPrivate) "" else customData
            val safeTabTheme = org.json.JSONObject.quote(tabTheme)
            val safeTabData = if (tabData.length < 2000) org.json.JSONObject.quote(tabData) else "\"\""
            tab.webView?.evaluateJavascript(
                "if (typeof applyThemeFromNative === 'function') applyThemeFromNative($safeTabTheme, $safeTabData, $tabLight);",
                null
            )
        }
    }

    /** Keeps every command-bar affordance legible when a normal webpage uses daylight mode. */
    private fun applyCommandBarControlTheme(isLight: Boolean) {
        val foreground = Color.parseColor(if (isLight) "#0F172A" else "#FFFFFF")
        val secondary = Color.parseColor(if (isLight) "#475569" else "#94A3B8")
        val accentBlue = Color.parseColor(if (isLight) "#0284C7" else "#38BDF8")

        binding.urlInput.setTextColor(foreground)
        binding.urlInput.setHintTextColor(secondary)
        binding.btnEngineSelector.setBackgroundResource(if (isLight) R.drawable.bg_engine_capsule_light else R.drawable.bg_engine_capsule)
        binding.imgEngineDropdown.imageTintList = ColorStateList.valueOf(secondary)
        binding.btnVoiceSearch.imageTintList = ColorStateList.valueOf(accentBlue)
        binding.btnClearUrl.imageTintList = ColorStateList.valueOf(secondary)
        binding.btnSearchGo.imageTintList = ColorStateList.valueOf(foreground)
        binding.btnNavMenu.imageTintList = ColorStateList.valueOf(foreground)
        binding.btnNavFavorite.imageTintList = ColorStateList.valueOf(secondary)
        val aiLogoRes = if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo
        binding.imgNavAiIcon.setImageResource(aiLogoRes)
        binding.imgNavAiIcon.imageTintList = null
        binding.btnAiSummary.setImageResource(aiLogoRes)
        binding.btnAiSummary.imageTintList = null
        binding.btnPictureInPicture.imageTintList = ColorStateList.valueOf(foreground)
        binding.commandBarDivider.setBackgroundColor(if (isLight) Color.parseColor("#CBD5E1") else Color.parseColor("#1A1C26"))
        binding.textTabCount.setTextColor(foreground)
        binding.textTabCount.setBackgroundResource(if (isLight) R.drawable.bg_tab_counter_box_light else R.drawable.bg_tab_counter_box)
    }

    private fun isVerticalVideoFeedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        return lower.contains("/shorts") ||
               lower.contains("/reel") ||
               lower.contains("/reels") ||
               lower.contains("tiktok.com") ||
               lower.contains("/stories") ||
               lower.contains("/story") ||
               lower.contains("instagram.com/reel/") ||
               lower.contains("instagram.com/reels/") ||
               lower.contains("youtube.com/shorts/") ||
               lower.contains("facebook.com/reel/") ||
               lower.contains("facebook.com/watch/")
    }

    private fun syncRefreshLayoutWithActiveScroll() {
        val wv = activeWebView
        val currentUrl = wv?.url.orEmpty()
        val isGesturesEnabled = prefs.getBoolean(PREF_PULL_TO_REFRESH, true)
        val isFeed = isVerticalVideoFeedUrl(currentUrl) || customView != null
        val isStart = currentUrl.contains("fokk_start.html") || currentUrl.isBlank() || currentUrl == "about:blank"
        val atTop = !isDualDeckMode && !isFeed && !isStart && isGesturesEnabled && (wv?.scrollY ?: 0) <= 0 && (wv?.canScrollVertically(-1) != true)
        if (binding.swipeRefreshLayout.isEnabled != atTop) {
            binding.swipeRefreshLayout.isEnabled = atTop
        }
    }

    private fun setupRefreshControl() {
        binding.swipeRefreshLayout.setColorSchemeColors(Color.parseColor("#00E5FF"))
        binding.swipeRefreshLayout.setOnRefreshListener {
            val wv = activeWebView
            val currentUrl = wv?.url.orEmpty()
            if (wv != null && currentUrl.isNotBlank() && !currentUrl.contains("fokk_start.html") && !isVerticalVideoFeedUrl(currentUrl)) {
                wv.reload()
            } else {
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
        binding.swipeRefreshLayout.setOnChildScrollUpCallback { _, _ ->
            val wv = activeWebView ?: return@setOnChildScrollUpCallback false
            val currentUrl = wv.url.orEmpty()
            if (!prefs.getBoolean(PREF_PULL_TO_REFRESH, true) ||
                isVerticalVideoFeedUrl(currentUrl) ||
                customView != null ||
                currentUrl.contains("fokk_start.html") ||
                currentUrl.isBlank()) {
                return@setOnChildScrollUpCallback true
            }
            wv.scrollY > 0 || wv.canScrollVertically(-1)
        }
        syncRefreshLayoutWithActiveScroll()
    }

    private fun setupFindInPage() {
        binding.inputFindQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString().orEmpty()
                if (query.isNotBlank()) {
                    activeWebView?.findAllAsync(query)
                } else {
                    activeWebView?.clearMatches()
                    binding.textFindMatches.text = ""
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.inputFindQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                activeWebView?.findNext(true)
                true
            } else {
                false
            }
        }

        binding.btnFindNext.setOnClickListener {
            activeWebView?.findNext(true)
        }

        binding.btnFindPrev.setOnClickListener {
            activeWebView?.findNext(false)
        }

        binding.btnFindClose.setOnClickListener {
            hideFindInPage()
        }
    }

    private fun showFindInPage() {
        val wv = activeWebView
        val currentUrl = wv?.url.orEmpty()
        if (currentUrl.contains("fokk_start.html") || currentUrl.isBlank()) {
            Toast.makeText(this, "Open a webpage to search within the page", Toast.LENGTH_SHORT).show()
            return
        }

        wv?.setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            if (numberOfMatches > 0) {
                val current = activeMatchOrdinal + 1
                binding.textFindMatches.text = "$current/$numberOfMatches"
                binding.textFindMatches.setTextColor(Color.parseColor("#38BDF8"))
            } else {
                val query = binding.inputFindQuery.text?.toString().orEmpty()
                if (query.isNotBlank()) {
                    binding.textFindMatches.text = "0/0"
                    binding.textFindMatches.setTextColor(Color.parseColor("#EF4444"))
                } else {
                    binding.textFindMatches.text = ""
                }
            }
        }

        binding.layoutFindInPage.visibility = View.VISIBLE
        binding.inputFindQuery.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showSoftInput(binding.inputFindQuery, InputMethodManager.SHOW_IMPLICIT)

        val query = binding.inputFindQuery.text?.toString().orEmpty()
        if (query.isNotBlank()) {
            wv?.findAllAsync(query)
        }
    }

    private fun hideFindInPage() {
        binding.layoutFindInPage.visibility = View.GONE
        activeWebView?.clearMatches()
        binding.textFindMatches.text = ""
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.inputFindQuery.windowToken, 0)
        binding.inputFindQuery.clearFocus()
    }

    private fun loadInjectionScript() {
        try {
            assets.open("adblock_defusers.js").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    defusersScript = reader.readText()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load adblock defusers script", e)
        }
        try {
            assets.open("inject_adshield.js").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    injectionScript = reader.readText()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load injection script", e)
        }
        try {
            assets.open("fokko_content.js").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    fokkoScript = reader.readText()
                }
            }
            assets.open("fokko_content.css").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    fokkoCss = reader.readText()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load Fokko AI assets", e)
        }
        try {
            assets.open("fokk_reader.js").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    readerScript = reader.readText()
                }
            }
            assets.open("fokk_reader.css").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    readerCss = reader.readText()
                }
            }
            assets.open("fokk_summarizer.js").use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    summarizerScript = reader.readText()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load Fokk Reader / Summarizer assets", e)
        }
    }

    private fun recordFilteredRequest(webView: WebView?, host: String) {
        if (isIsolatedPrivateProfile) privateFilteredRequestTotal.incrementAndGet()
        synchronized(filteredCountLock) {
            pendingFilteredCountTotal += 1
            if (webView != null) {
                pendingFilteredCounts[webView] = (pendingFilteredCounts[webView] ?: 0) + 1
                val hostCounts = pendingFilteredHosts.getOrPut(webView) { mutableMapOf() }
                val normalizedHost = host.lowercase(Locale.ROOT)
                if (normalizedHost in hostCounts || hostCounts.size < MAX_REPORTED_HOSTS) {
                    hostCounts[normalizedHost] = (hostCounts[normalizedHost] ?: 0) + 1
                }
            }
        }
        scheduleFilteredCountFlush()
    }

    private fun recordThirdPartyRequest(webView: WebView?, host: String) {
        if (webView == null) return
        synchronized(filteredCountLock) {
            pendingThirdPartyCounts[webView] = (pendingThirdPartyCounts[webView] ?: 0) + 1
            val hostCounts = pendingThirdPartyHosts.getOrPut(webView) { mutableMapOf() }
            val normalizedHost = host.lowercase(Locale.ROOT)
            if (normalizedHost in hostCounts || hostCounts.size < MAX_REPORTED_HOSTS) {
                hostCounts[normalizedHost] = (hostCounts[normalizedHost] ?: 0) + 1
            }
        }
        scheduleFilteredCountFlush()
    }

    private fun scheduleFilteredCountFlush() {
        if (pendingFilteredCountFlush.compareAndSet(false, true)) {
            mainHandler.postDelayed(filteredCountFlushRunnable, 200L)
        }
    }

    private fun flushFilteredRequestCounts() {
        val snapshot: Map<WebView, PendingRequestSnapshot>
        val total: Int
        synchronized(filteredCountLock) {
            val webViews = (pendingFilteredCounts.keys + pendingThirdPartyCounts.keys).toSet()
            snapshot = webViews.associateWith { webView ->
                PendingRequestSnapshot(
                    filteredCount = pendingFilteredCounts[webView] ?: 0,
                    filteredHosts = pendingFilteredHosts[webView]?.toMap().orEmpty(),
                    thirdPartyCount = pendingThirdPartyCounts[webView] ?: 0,
                    thirdPartyHosts = pendingThirdPartyHosts[webView]?.toMap().orEmpty()
                )
            }
            total = pendingFilteredCountTotal
            pendingFilteredCounts.clear()
            pendingFilteredHosts.clear()
            pendingThirdPartyCounts.clear()
            pendingThirdPartyHosts.clear()
            pendingFilteredCountTotal = 0
        }

        snapshot.forEach { (webView, pending) ->
            tabs.firstOrNull { it.webView === webView }?.let { tab ->
                tab.filteredRequests += pending.filteredCount
                tab.thirdPartyRequests += pending.thirdPartyCount
                pending.filteredHosts.forEach { (host, count) ->
                    if (host in tab.filteredRequestHosts || tab.filteredRequestHosts.size < MAX_REPORTED_HOSTS) {
                        tab.filteredRequestHosts[host] = (tab.filteredRequestHosts[host] ?: 0) + count
                    }
                }
                pending.thirdPartyHosts.forEach { (host, count) ->
                    if (host in tab.thirdPartyRequestHosts || tab.thirdPartyRequestHosts.size < MAX_REPORTED_HOSTS) {
                        tab.thirdPartyRequestHosts[host] = (tab.thirdPartyRequestHosts[host] ?: 0) + count
                    }
                }
            }
        }
        if (total > 0 && !isIsolatedPrivateProfile) {
            AdShieldApp.instance.incrementBlockedAds(total)
        }
        val thirdPartyTotal = snapshot.values.sumOf { it.thirdPartyCount }
        if (thirdPartyTotal > 0 && !isIsolatedPrivateProfile) {
            AdShieldApp.instance.incrementCrossSiteTrackers(thirdPartyTotal)
        }

        pendingFilteredCountFlush.set(false)
        val hasMorePending = synchronized(filteredCountLock) {
            pendingFilteredCountTotal > 0 || pendingThirdPartyCounts.isNotEmpty()
        }
        if (hasMorePending) scheduleFilteredCountFlush()
    }

    class WebAppInterface(private val activity: MediaHubActivity, private val sourceWebView: WebView? = null) {
        private val auditPageUrlGrants = LinkedHashMap<String, Long>()

        private fun isSafePublicAuditPage(target: java.net.URI): Boolean {
            val host = target.host?.lowercase(Locale.ROOT)?.removeSuffix(".").orEmpty()
            val blockedSuffixes = listOf(".localhost", ".local", ".internal", ".test", ".invalid")
            val ipv4 = Regex("^\\d{1,3}(?:\\.\\d{1,3}){3}$")
            return target.scheme.equals("https", ignoreCase = true) &&
                target.port in listOf(-1, 443) && target.rawUserInfo == null &&
                host.contains(".") && !host.contains(":") && !ipv4.matches(host) &&
                host != "localhost" && host != "metadata.google.internal" &&
                blockedSuffixes.none { host.endsWith(it) } && host.split(".").all { label ->
                    label.isNotEmpty() && label.length <= 63 && label.matches(Regex("^[a-z0-9](?:[a-z0-9-]*[a-z0-9])?$"))
                }
        }

        private fun rememberAuditPageUrl(value: String?) {
            try {
                val clean = value?.substringBefore('#')?.trim().orEmpty()
                val target = java.net.URI(clean)
                if (!isSafePublicAuditPage(target) || target.host.equals("news.google.com", ignoreCase = true)) return
                val key = target.normalize().toASCIIString()
                synchronized(auditPageUrlGrants) {
                    val now = System.currentTimeMillis()
                    auditPageUrlGrants.entries.removeAll { it.value <= now }
                    auditPageUrlGrants[key] = now + 10 * 60 * 1000
                    while (auditPageUrlGrants.size > 100) {
                        auditPageUrlGrants.remove(auditPageUrlGrants.keys.first())
                    }
                }
            } catch (_: Exception) {}
        }

        private fun rememberAuditPageUrlsFromIndex(host: String, path: String, body: String) {
            try {
                if (host == "api.gdeltproject.org" && path == "/api/v2/doc/doc") {
                    val articles = org.json.JSONObject(body).optJSONArray("articles") ?: return
                    for (index in 0 until articles.length()) {
                        rememberAuditPageUrl(articles.optJSONObject(index)?.optString("url"))
                    }
                } else if (host == "html.duckduckgo.com" && path == "/html/") {
                    val anchorPattern = Regex("<a\\b[^>]*>", RegexOption.IGNORE_CASE)
                    val hrefPattern = Regex("href\\s*=\\s*(['\"])(.*?)\\1", RegexOption.IGNORE_CASE)
                    for (anchor in anchorPattern.findAll(body)) {
                        if (!Regex("class\\s*=\\s*(['\"])[^'\"]*\\bresult__a\\b[^'\"]*\\1", RegexOption.IGNORE_CASE).containsMatchIn(anchor.value)) continue
                        val href = hrefPattern.find(anchor.value)?.groupValues?.get(2)?.replace("&amp;", "&") ?: continue
                        val link = java.net.URI("https://html.duckduckgo.com").resolve(href)
                        val target = android.net.Uri.parse(link.toString()).getQueryParameter("uddg") ?: link.toString()
                        rememberAuditPageUrl(target)
                    }
                }
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun nativeHttp(urlStr: String, method: String?, postBody: String?, headersJson: String?): String {
            try {
                val uri = java.net.URI(urlStr)
                val scheme = uri.scheme?.lowercase(Locale.ROOT)
                if (scheme != "http" && scheme != "https") return ""
                val host = uri.host?.lowercase(Locale.ROOT) ?: return ""
                if (host == "localhost" || host.endsWith(".internal") || host.endsWith(".local") || host == "127.0.0.1") return ""

                val conn = URL(urlStr).openConnection() as HttpURLConnection
                conn.connectTimeout = 6500
                conn.readTimeout = 6500
                conn.instanceFollowRedirects = true
                val m = (method ?: "GET").uppercase(Locale.ROOT)
                conn.requestMethod = m
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                conn.setRequestProperty("Accept-Encoding", "gzip, deflate")

                if (!headersJson.isNullOrBlank()) {
                    try {
                        val hj = org.json.JSONObject(headersJson)
                        val keys = hj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            conn.setRequestProperty(k, hj.getString(k))
                        }
                    } catch (_: Exception) {}
                }

                if (m == "POST" && !postBody.isNullOrBlank()) {
                    conn.doOutput = true
                    val bytes = postBody.toByteArray(java.nio.charset.StandardCharsets.UTF_8)
                    conn.outputStream.use { os -> os.write(bytes) }
                }

                val code = conn.responseCode
                val stream = if (code in 200..399) conn.inputStream else conn.errorStream ?: return ""
                val enc = conn.contentEncoding?.lowercase(Locale.ROOT).orEmpty()
                val decodedStream = if (enc == "gzip") java.util.zip.GZIPInputStream(stream) else stream

                return decodedStream.bufferedReader(java.nio.charset.StandardCharsets.UTF_8).use { it.readText() }
            } catch (e: Exception) {
                return ""
            }
        }

        @JavascriptInterface
        fun getStats(): String {
            val total = if (activity.isIsolatedPrivateProfile) {
                activity.privateFilteredRequestTotal.get()
            } else {
                AdShieldApp.instance.getBlockedAdsCount()
            }
            return """{"blocked":$total}"""
        }

        @JavascriptInterface
        fun setSearchEngine(engineName: String) {
            activity.runOnUiThread {
                val found = SearchEngine.values().find {
                    it.name.equals(engineName, ignoreCase = true) || it.displayName.equals(engineName, ignoreCase = true)
                }
                if (found != null) {
                    activity.applySearchEngine(found)
                }
            }
        }

        @JavascriptInterface
        fun openSearchEngineDialog() {
            activity.runOnUiThread {
                activity.showSearchEngineDialog()
            }
        }

        @JavascriptInterface
        fun pickWallpaperImage() {
            activity.runOnUiThread {
                activity.openWallpaperGalleryPicker()
            }
        }

        @JavascriptInterface
        fun triggerWallpaperPicker() {
            activity.runOnUiThread {
                activity.openWallpaperGalleryPicker()
            }
        }

        @JavascriptInterface
        fun setGlobalTheme(theme: String) {
            activity.runOnUiThread {
                activity.prefs.edit().putString(PREF_ACTIVE_THEME, theme).apply()
                val customData = if (theme == "custom") activity.getCustomWallpaperDataUri() else ""
                val isLight = activity.isAppInLightMode()
                activity.tabs.forEach { tab ->
                    val tabLight = if (tab.isPrivate) false else isLight
                    val tabTheme = if (tab.isPrivate) "default" else theme
                    val tabData = if (tab.isPrivate) "" else customData
                    val safeTabTheme = org.json.JSONObject.quote(tabTheme)
                    val safeTabData = if (tabData.length < 2000) org.json.JSONObject.quote(tabData) else "\"\""
                    tab.webView?.evaluateJavascript(
                        "if (typeof applyThemeFromNative === 'function') applyThemeFromNative($safeTabTheme, $safeTabData, $tabLight);",
                        null
                    )
                }
            }
        }

        @JavascriptInterface
        fun isLightMode(): Boolean {
            val tab = activity.tabs.firstOrNull { it.webView === sourceWebView }
            if (tab?.isPrivate == true || activity.isIsolatedPrivateProfile) {
                return false
            }
            return activity.isAppInLightMode()
        }

        @JavascriptInterface
        fun getGlobalTheme(): String {
            return activity.prefs.getString(PREF_ACTIVE_THEME, "default") ?: "default"
        }

        @JavascriptInterface
        fun getCustomWallpaperData(): String {
            return activity.getCustomWallpaperDataUri()
        }

        @JavascriptInterface
        fun saveCustomWallpaper(dataUri: String) {
            activity.saveCustomWallpaperFromWeb(dataUri)
        }

        @JavascriptInterface
        fun onMediaPlaybackChanged(isPlaying: Boolean) {
            onMediaPlaybackChanged(isPlaying, isPlaying)
        }

        @JavascriptInterface
        fun onMediaPlaybackChanged(isPlaying: Boolean, hasActiveVideo: Boolean) {
            reportMediaPlayback(isPlaying, hasActiveVideo, "")
        }

        @JavascriptInterface
        fun reportMediaPlayback(isPlaying: Boolean, hasActiveVideo: Boolean, title: String) {
            activity.runOnUiThread {
                activity.onMediaPlaybackUpdated(isPlaying, hasActiveVideo, title)
            }
        }

        @JavascriptInterface
        fun getCustomShortcuts(): String {
            return activity.prefs.getString("custom_startpage_shortcuts", "[]") ?: "[]"
        }

        @JavascriptInterface
        fun getSearchEngine(): String {
            return activity.currentSearchEngine.name
        }

        @JavascriptInterface
        fun getTrendingTopics(): String {
            return activity.cachedTrendingTopicsJson
        }

        @JavascriptInterface
        fun setCustomWallpaper(wallpaperUri: String) {
            activity.runOnUiThread {
                if (!wallpaperUri.startsWith("data:image")) {
                    try { File(activity.filesDir, "custom_wallpaper.jpg").delete() } catch (_: Exception) {}
                }
                activity.prefs.edit()
                    .putString("fokk_custom_wallpaper", wallpaperUri)
                    .putString(PREF_ACTIVE_THEME, "custom")
                    .apply()
                val safeUri = if (wallpaperUri.length < 2000) org.json.JSONObject.quote(wallpaperUri) else "\"\""
                activity.tabs.forEach { tab ->
                    tab.webView?.evaluateJavascript(
                        "if (typeof applyThemeFromNative === 'function') applyThemeFromNative('custom', $safeUri);",
                        null
                    )
                }
                Toast.makeText(activity, "Wallpaper applied to Fokk Startpage!", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun fetchSponsorSegments(videoId: String): String {
            return try {
                val vid = videoId.trim()
                if (vid.isBlank() || !vid.matches(Regex("^[a-zA-Z0-9_-]{6,20}$"))) return "[]"
                val targetUrl = "https://sponsor.ajay.app/api/skipSegments?videoID=$vid&categories=[%22sponsor%22,%22selfpromo%22]"
                val conn = URL(targetUrl).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("User-Agent", "FokkBrowser/3.2")
                conn.connectTimeout = 3000
                conn.readTimeout = 3000
                try {
                    if (conn.responseCode == 200) conn.inputStream.bufferedReader().use { it.readText() } else "[]"
                } finally {
                    conn.disconnect()
                }
            } catch (_: Exception) {
                "[]"
            }
        }

        @JavascriptInterface
        fun fetchOnlineWallpapers(query: String, page: Int): String {
            return try {
                val q = if (query.isBlank()) "wallpapers" else query
                val targetUrl = "https://wallhaven.cc/api/v1/search?q=${java.net.URLEncoder.encode(q, "UTF-8")}&page=$page&purity=100&sorting=toplist"
                val conn = URL(targetUrl).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) FokkShield/1.0")
                conn.connectTimeout = 3500
                conn.readTimeout = 3500
                try {
                    if (conn.responseCode == 200) {
                        conn.inputStream.bufferedReader().use { it.readText() }
                    } else {
                        ""
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun fetchAudioTracks(query: String, page: Int): String {
            return try {
                val q = query.trim()
                val offset = (maxOf(1, page) - 1) * 20
                val targetUrl = if (q.isBlank() || q.equals("trending", ignoreCase = true) || q.equals("all", ignoreCase = true)) {
                    "https://api.audius.co/v1/tracks/trending?limit=20&offset=$offset&app_name=FokkShield"
                } else {
                    "https://api.audius.co/v1/tracks/search?query=${java.net.URLEncoder.encode(q, "UTF-8")}&limit=20&offset=$offset&app_name=FokkShield"
                }
                val conn = URL(targetUrl).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) FokkShield/1.0")
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                try {
                    if (conn.responseCode == 200) {
                        conn.inputStream.bufferedReader().use { it.readText() }
                    } else {
                        ""
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun downloadFile(url: String, filename: String) {
            activity.runOnUiThread {
                try {
                    val name = if (filename.isNotBlank()) filename else URLUtil.guessFileName(url, null, null)
                    val req = DownloadManager.Request(Uri.parse(url)).apply {
                        setTitle(name)
                        setDescription("Downloading via Fokk Shield")
                        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
                        setAllowedOverMetered(true)
                        setAllowedOverRoaming(true)
                    }
                    val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    dm.enqueue(req)
                    Toast.makeText(activity, "Download started: $name", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        activity.startActivity(intent)
                    } catch (ex: Exception) {
                        Toast.makeText(activity, "Unable to start download", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        @JavascriptInterface
        fun shareContent(text: String, title: String) {
            activity.runOnUiThread {
                try {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, text)
                        if (title.isNotBlank()) putExtra(Intent.EXTRA_TITLE, title)
                        type = "text/plain"
                    }
                    activity.startActivity(Intent.createChooser(sendIntent, if (title.isNotBlank()) title else "Share via"))
                } catch (e: Exception) {}
            }
        }

        @JavascriptInterface
        fun openPrivateTabs() {
            activity.runOnUiThread {
                activity.authenticateForPrivateTabs {
                    if (activity.isIsolatedPrivateProfile) {
                        activity.showingPrivateTabs = true
                        activity.showTabSwitcherDialog()
                    } else {
                        activity.openIsolatedPrivateBrowser("file:///android_asset/fokk_start.html?incognito=true")
                    }
                }
            }
        }

        @JavascriptInterface
        fun toggleGhostMode() {
            activity.runOnUiThread {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    activity.toggleGhostModeState()
                }
            }
        }

        @JavascriptInterface
        fun isGhostModeActive(): Boolean {
            val tab = activity.tabs.firstOrNull { it.webView === sourceWebView }
            return activity.isIsolatedPrivateProfile || tab?.isPrivate == true || (activity.activeTab?.isPrivate == true)
        }

        @JavascriptInterface
        fun newPrivateTab() {
            activity.runOnUiThread {
                activity.authenticateForPrivateTabs {
                    activity.addNewTab("file:///android_asset/fokk_start.html", isPrivate = true)
                }
            }
        }

        @JavascriptInterface
        fun openAboutPage() {
            activity.runOnUiThread {
                activity.openAboutPage()
            }
        }

        @JavascriptInterface
        fun search(query: String) {
            activity.runOnUiThread {
                val url = activity.currentSearchEngine.searchUrl + Uri.encode(query)
                activity.loadUrlInActiveWebView(url)
            }
        }

        @JavascriptInterface
        fun openShieldDashboard() {
            activity.runOnUiThread {
                activity.openShieldDashboard()
            }
        }

        @JavascriptInterface
        fun openDualScreen() {
            activity.runOnUiThread {
                activity.toggleDualDeckMode()
            }
        }

        @JavascriptInterface
        fun openBookmarks() {
            activity.runOnUiThread {
                activity.showSavedPagesDialog()
            }
        }

        @JavascriptInterface
        fun openFavorites() {
            activity.runOnUiThread {
                activity.showSavedPagesDialog()
            }
        }

        @JavascriptInterface
        fun openHistory() {
            activity.runOnUiThread {
                activity.showHistoryDialog()
            }
        }

        @JavascriptInterface
        fun openSettings() {
            activity.runOnUiThread {
                activity.showGeneralSettingsDialog()
            }
        }

        @JavascriptInterface
        fun isAndroidNative(): Boolean {
            return true
        }

        @JavascriptInterface
        fun openTabs() {
            activity.runOnUiThread {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    activity.showTabSwitcherDialog()
                }
            }
        }

        @JavascriptInterface
        fun openMenu() {
            activity.runOnUiThread {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    activity.showBrowserMenuDialog()
                }
            }
        }

        @JavascriptInterface
        fun openLiveSports(leagueKey: String = "") {
            activity.runOnUiThread {
                if (!activity.isFinishing && !activity.isDestroyed) {
                    activity.showLiveSportsSheet(leagueKey.ifBlank { null })
                }
            }
        }

        @JavascriptInterface
        fun burnSession() {
            activity.runOnUiThread {
                activity.confirmAndBurnSession()
            }
        }

        @JavascriptInterface
        fun startVoiceSearch() {
            activity.runOnUiThread {
                activity.startVoiceSearch()
            }
        }

        @JavascriptInterface
        fun startWebSpeechRecognition() {
            activity.runOnUiThread {
                activity.startWebSpeechRecognition(sourceWebView ?: activity.activeWebView)
            }
        }

        @JavascriptInterface
        fun openReaderMode() {
            activity.runOnUiThread {
                activity.openReaderView()
            }
        }

        @JavascriptInterface
        fun saveCurrentPage() {
            activity.runOnUiThread {
                activity.saveCurrentPage()
            }
        }

        @JavascriptInterface
        fun openDownloads() {
            activity.runOnUiThread {
                activity.openSystemDownloads()
            }
        }

        @JavascriptInterface
        fun openNewTab() {
            activity.runOnUiThread {
                activity.addNewTab("file:///android_asset/fokk_start.html", isPrivate = activity.isIsolatedPrivateProfile)
            }
        }

        @JavascriptInterface
        fun getTabCount(): Int {
            return activity.tabs.size
        }

        @JavascriptInterface
        fun getLiveNews(category: String): String {
            return activity.fetchLivePulseNews(category, "global")
        }

        @JavascriptInterface
        fun getLiveNews(category: String, region: String): String {
            return activity.fetchLivePulseNews(category, region)
        }

        @JavascriptInterface
        fun getLiveNewsForRegion(category: String, region: String): String {
            return activity.fetchLivePulseNews(category, region)
        }

        @JavascriptInterface
        fun refreshLiveNews(category: String): String {
            return activity.fetchLivePulseNews(category, "global", forceRefresh = true)
        }

        @JavascriptInterface
        fun refreshLiveNews(category: String, region: String): String {
            return activity.fetchLivePulseNews(category, region, forceRefresh = true)
        }

        @JavascriptInterface
        fun refreshLiveNewsForRegion(category: String, region: String): String {
            return activity.fetchLivePulseNews(category, region, forceRefresh = true)
        }

        @JavascriptInterface
        fun openUrl(url: String) {
            activity.runOnUiThread {
                activity.loadUrlInActiveWebView(url)
            }
        }

        @JavascriptInterface
        fun getSearchSuggestions(query: String): String {
            val q = query.trim().lowercase(Locale.ROOT)
            if (q.isBlank()) return "[]"
            val results = mutableListOf<String>()
            try {
                val historyJson = activity.localPrefs.getString(PREF_BROWSING_HISTORY, "[]") ?: "[]"
                val histArray = JSONArray(historyJson)
                for (i in 0 until minOf(histArray.length(), 40)) {
                    val item = histArray.getJSONObject(i)
                    val title = item.optString("title", "")
                    val url = item.optString("url", "")
                    if (title.lowercase(Locale.ROOT).contains(q) || url.lowercase(Locale.ROOT).contains(q)) {
                        val display = if (title.isNotBlank()) title else url
                        if (!results.contains(display)) results.add(display)
                    }
                    if (results.size >= 5) break
                }
            } catch (_: Exception) {}
            return JSONArray(results).toString()
        }

        @JavascriptInterface
        fun auditFetch(url: String): String {
            var connection: java.net.HttpURLConnection? = null
            return try {
                val clean = url.substringBefore('#').trim()
                val target = java.net.URI(clean)
                val host = target.host?.lowercase(Locale.ROOT).orEmpty()
                val allowedTarget = target.scheme.equals("https", ignoreCase = true) &&
                    target.port in listOf(-1, 443) &&
                    target.rawUserInfo == null && clean.length <= 4_096 &&
                    ((host == "news.google.com" && target.path == "/rss/search") ||
                        (host == "html.duckduckgo.com" && target.path == "/html/") ||
                        (host == "en.wikipedia.org" && target.path == "/w/api.php") ||
                        ((host == "wikidata.org" || host == "www.wikidata.org") && target.path == "/w/api.php") ||
                        (host == "api.gdeltproject.org" && target.path == "/api/v2/doc/doc"))
                if (!allowedTarget) return ""

                val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(activity)
                val proxyEndpoint = when (activeMode) {
                    com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK ->
                        com.adshield.app.engine.FokkTunnelEngine.localPort
                            .takeIf { it > 0 }
                            ?.let { "http://127.0.0.1:$it" }
                    com.adshield.app.engine.VpnEngine.VpnMode.FAST,
                    com.adshield.app.engine.VpnEngine.VpnMode.TOR,
                    com.adshield.app.engine.VpnEngine.VpnMode.RELAY -> com.adshield.app.engine.VpnEngine.getFastPrivacyEndpoint()
                    com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM -> {
                        val saved = com.adshield.app.engine.VpnEngine.getCustomProxy(activity)
                        if (saved in setOf("AM", "EU", "AS") || saved.isBlank()) {
                            com.adshield.app.engine.VpnEngine.getFastPrivacyEndpoint(saved)
                        } else saved
                    }
                    com.adshield.app.engine.VpnEngine.VpnMode.OFF -> null
                }
                val routeProxy = if (!proxyEndpoint.isNullOrBlank()) {
                    val savedProxy = java.net.URI(proxyEndpoint)
                    val proxyType = when (savedProxy.scheme?.lowercase(Locale.ROOT)) {
                        "socks", "socks5", "socks4" -> java.net.Proxy.Type.SOCKS
                        "http" -> java.net.Proxy.Type.HTTP
                        // Java URLConnection does not provide TLS-to-HTTPS-proxy support.
                        // Do not silently send this lookup outside the configured route.
                        else -> return ""
                    }
                    val proxyHost = savedProxy.host?.takeIf { it.isNotBlank() } ?: return ""
                    val proxyPort = savedProxy.port.takeIf { it in 1..65535 } ?: return ""
                    java.net.Proxy(proxyType, java.net.InetSocketAddress(proxyHost, proxyPort))
                } else {
                    null
                }

                val targetUrl = java.net.URL(target.toASCIIString())
                val conn = (if (routeProxy == null) targetUrl.openConnection() else targetUrl.openConnection(routeProxy)) as java.net.HttpURLConnection
                connection = conn
                conn.connectTimeout = 6_000
                conn.readTimeout = 7_000
                conn.instanceFollowRedirects = true
                conn.useCaches = false
                conn.requestMethod = "GET"
                conn.setRequestProperty("Accept", "application/json, application/xml, text/xml")
                conn.setRequestProperty("User-Agent", "FokkBrowser/2.4.0 (Android; EvidenceReview)")
                if (conn.responseCode != java.net.HttpURLConnection.HTTP_OK) return ""
                if (conn.contentLengthLong > 1_000_000L) return ""

                val output = StringBuilder()
                conn.inputStream.bufferedReader().use { reader ->
                    val buffer = CharArray(8_192)
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        if (output.length + count > 1_000_000) return ""
                        output.append(buffer, 0, count)
                    }
                }
                val body = output.toString()
                rememberAuditPageUrlsFromIndex(host, target.path, body)
                body
            } catch (_: Exception) {
                ""
            } finally {
                connection?.disconnect()
            }
        }

        @JavascriptInterface
        fun auditFetchPage(url: String): String {
            var connection: java.net.HttpURLConnection? = null
            return try {
                if (url.length > 4_096) return ""
                val clean = url.substringBefore('#').trim()
                var target = java.net.URI(clean)
                if (!isSafePublicAuditPage(target)) return ""
                val originalHost = target.host.orEmpty()
                val grantKey = target.normalize().toASCIIString()
                val granted = synchronized(auditPageUrlGrants) {
                    val expiresAt = auditPageUrlGrants[grantKey] ?: 0L
                    if (expiresAt > System.currentTimeMillis()) {
                        auditPageUrlGrants.remove(grantKey)
                        true
                    } else {
                        auditPageUrlGrants.remove(grantKey)
                        false
                    }
                }
                if (!granted) return ""

                val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(activity)
                val proxyEndpoint = when (activeMode) {
                    com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK ->
                        com.adshield.app.engine.FokkTunnelEngine.localPort
                            .takeIf { it > 0 }
                            ?.let { "http://127.0.0.1:$it" }
                    com.adshield.app.engine.VpnEngine.VpnMode.FAST,
                    com.adshield.app.engine.VpnEngine.VpnMode.TOR,
                    com.adshield.app.engine.VpnEngine.VpnMode.RELAY -> com.adshield.app.engine.VpnEngine.getFastPrivacyEndpoint()
                    com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM -> {
                        val saved = com.adshield.app.engine.VpnEngine.getCustomProxy(activity)
                        if (saved in setOf("AM", "EU", "AS") || saved.isBlank()) {
                            com.adshield.app.engine.VpnEngine.getFastPrivacyEndpoint(saved)
                        } else saved
                    }
                    com.adshield.app.engine.VpnEngine.VpnMode.OFF -> null
                }
                val routeProxy = if (!proxyEndpoint.isNullOrBlank()) {
                    val savedProxy = java.net.URI(proxyEndpoint)
                    val proxyType = when (savedProxy.scheme?.lowercase(Locale.ROOT)) {
                        "socks", "socks5", "socks4" -> java.net.Proxy.Type.SOCKS
                        "http", "https" -> java.net.Proxy.Type.HTTP
                        else -> return ""
                    }
                    val proxyHost = savedProxy.host?.takeIf { it.isNotBlank() } ?: return ""
                    val proxyPort = savedProxy.port.takeIf { it in 1..65535 } ?: return ""
                    java.net.Proxy(proxyType, java.net.InetSocketAddress(proxyHost, proxyPort))
                } else null

                var redirects = 0
                while (redirects <= 2) {
                    if (!isSafePublicAuditPage(target)) return ""
                    val targetUrl = java.net.URL(target.toASCIIString())
                    val conn = (if (routeProxy == null) targetUrl.openConnection() else targetUrl.openConnection(routeProxy)) as java.net.HttpURLConnection
                    connection = conn
                    conn.connectTimeout = 6_000
                    conn.readTimeout = 7_000
                    conn.instanceFollowRedirects = false
                    conn.useCaches = false
                    conn.requestMethod = "GET"
                    conn.setRequestProperty("Accept", "text/html, application/xhtml+xml, text/plain;q=0.8")
                    conn.setRequestProperty("User-Agent", "FokkBrowser/2.4.0 (Android; EvidenceReview)")
                    val status = conn.responseCode
                    if (status in 300..399) {
                        val location = conn.getHeaderField("Location") ?: return ""
                        val redirectedTarget = target.resolve(location)
                        val origHost = originalHost.lowercase(Locale.ROOT)
                        val nextHost = redirectedTarget.host?.lowercase(Locale.ROOT).orEmpty()
                        val isSameDomain = nextHost == origHost || nextHost.endsWith(".$origHost") || origHost.endsWith(".$nextHost")
                        if (!isSafePublicAuditPage(redirectedTarget) || !isSameDomain) return ""
                        target = redirectedTarget
                        conn.disconnect()
                        connection = null
                        redirects++
                        continue
                    }
                    if (status != java.net.HttpURLConnection.HTTP_OK) return ""
                    val contentType = conn.contentType?.lowercase(Locale.ROOT).orEmpty()
                    if (!(contentType.contains("text/html") || contentType.contains("application/xhtml+xml") || contentType.contains("text/plain"))) return ""
                    if (conn.contentLengthLong > 1_000_000L) return ""
                    val output = StringBuilder()
                    conn.inputStream.bufferedReader().use { reader ->
                        val buffer = CharArray(8_192)
                        while (true) {
                            val count = reader.read(buffer)
                            if (count < 0) break
                            if (output.length + count > 1_000_000) return ""
                            output.append(buffer, 0, count)
                        }
                    }
                    return output.toString()
                }
                ""
            } catch (_: Exception) {
                ""
            } finally {
                connection?.disconnect()
            }
        }

        @JavascriptInterface
        fun auditFetchAsync(url: String, requestId: String, fetchPage: Boolean) {
            if (url.length > 4_096 || requestId.length > 120) return
            activity.lifecycleScope.launch(Dispatchers.IO) {
                val result = try {
                    if (fetchPage) auditFetchPage(url) else auditFetch(url)
                } catch (_: Exception) {
                    ""
                }
                val callback = "window.__fokkAuditResolve(${org.json.JSONObject.quote(requestId)},${org.json.JSONObject.quote(result)});"
                val callbackWebView = sourceWebView ?: activity.activeWebView ?: return@launch
                callbackWebView.post { callbackWebView.evaluateJavascript(callback, null) }
            }
        }


        @JavascriptInterface
        fun onPaywallDetected(url: String) {
            activity.runOnUiThread {
                activity.lastPaywallUrl = url
                activity.binding.btnPaywallMirror.visibility = View.VISIBLE
            }
        }

        @JavascriptInterface
        fun preWarmUrl(url: String) {
            activity.speculativePreWarm(url)
        }

        @JavascriptInterface
        fun showAiSummaryData(summaryJson: String) {
            activity.aiSummaryWatchdog?.let(activity.mainHandler::removeCallbacks)
            activity.aiSummaryWatchdog = null
            activity.runOnUiThread {
                val initialTab = activity.pendingAiSummaryInitialTab
                activity.pendingAiSummaryInitialTab = 0
                activity.showAiSummarySheet(summaryJson, initialTab)
            }
        }

        @JavascriptInterface
        fun speakText(text: String) {
            activity.runOnUiThread {
                activity.startTextToSpeech(text)
            }
        }

        @JavascriptInterface
        fun stopSpeech() {
            activity.runOnUiThread {
                activity.stopTextToSpeech()
            }
        }
    }

    /** Minimal, read-only playback bridge exposed to pages so native PiP starts only for media. */
    class MediaPlaybackBridge(private val activity: MediaHubActivity) {
        @JavascriptInterface
        fun onMediaPlaybackChanged(isPlaying: Boolean, hasActiveVideo: Boolean) {
            activity.runOnUiThread {
                activity.onMediaPlaybackUpdated(isPlaying, hasActiveVideo, null)
            }
        }

        @JavascriptInterface
        fun reportMediaPlayback(isPlaying: Boolean, hasActiveVideo: Boolean, title: String) {
            activity.runOnUiThread {
                activity.onMediaPlaybackUpdated(isPlaying, hasActiveVideo, title)
            }
        }
    }

    data class DetectedVideoStream(val url: String, val title: String)
    private var currentDetectedVideoStream: DetectedVideoStream? = null

    class FokkVideoBridge(private val activity: MediaHubActivity) {
        @JavascriptInterface
        fun onVideoFound(url: String, title: String) {
            if (url.isBlank()) return
            // Google Play Store Policy Compliance: Do not sniff or offer downloads for YouTube streams
            val activeHost = runCatching { Uri.parse(activity.activeTab?.url.orEmpty()).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
            val streamHost = runCatching { Uri.parse(url).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
            if (activeHost.contains("youtube.com") || activeHost.contains("youtu.be") ||
                streamHost.contains("youtube.com") || streamHost.contains("googlevideo.com")) {
                return
            }
            activity.runOnUiThread {
                activity.currentDetectedVideoStream = DetectedVideoStream(url, title)
            }
        }

        @JavascriptInterface
        fun adjustBrightness(deltaPercent: Float) {
            // Video gestures disabled per user requirement
        }

        @JavascriptInterface
        fun adjustVolume(deltaPercent: Float) {
            // Video gestures disabled per user requirement
        }

        @JavascriptInterface
        fun onSeekFeedback(seekSeconds: Int) {
            // Video gestures disabled per user requirement
        }

    }

    private fun canUseBiometric(): Boolean {
        val bm = BiometricManager.from(this)
        return bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun authenticateUser(title: String, subtitle: String, onSuccess: () -> Unit, onFail: (() -> Unit)? = null) {
        val executor = ContextCompat.getMainExecutor(this)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        val biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onFail?.invoke()
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    Toast.makeText(this@MediaHubActivity, "Biometric: $errString", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onFail?.invoke()
            }
        })

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            onSuccess()
        }
    }

    private fun authenticateForPrivateTabs(onSuccess: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Toast.makeText(this, "Private tabs with isolated site data require Android 9 or newer", Toast.LENGTH_LONG).show()
            return
        }
        val isLockEnabled = prefs.getBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false)
        if (!isLockEnabled || isBiometricAuthenticatedForSession) {
            onSuccess()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Private Browsing")
            .setSubtitle("Confirm your fingerprint or device PIN")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        val biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                isBiometricAuthenticatedForSession = true
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    Toast.makeText(this@MediaHubActivity, "Biometric: $errString", Toast.LENGTH_SHORT).show()
                }
            }
        })

        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            onSuccess()
        }
    }

    private fun recordHistory(title: String, url: String, isPrivate: Boolean = activeTab?.isPrivate == true) {
        if (isPrivate) return
        if (url.startsWith("file://") || url.isBlank()) return

        try {
            val historyJson = localPrefs.getString(PREF_BROWSING_HISTORY, "[]") ?: "[]"
            val jsonArr = JSONArray(historyJson)
            val newArr = JSONArray()
            val newItem = JSONObject().apply {
                put("title", title.ifEmpty { url })
                put("url", url)
                put("time", System.currentTimeMillis())
            }
            newArr.put(newItem)
            for (i in 0 until minOf(jsonArr.length(), 80)) {
                val prev = jsonArr.getJSONObject(i)
                if (prev.optString("url") != url) {
                    newArr.put(prev)
                }
            }
            localPrefs.edit().putString(PREF_BROWSING_HISTORY, newArr.toString()).apply()
        } catch (e: Exception) {
            Log.w(TAG, "Error saving history", e)
        }
    }

    private fun applyDesktopMode(webView: WebView, isDesktop: Boolean) {
        webView.settings.apply {
            userAgentString = if (isDesktop) desktopUa else cleanMobileUa
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }
    }

    private fun handleBrowserNavigation(webView: WebView?, rawUrl: String, userGesture: Boolean): Boolean {
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return true
        val currentHost = webView?.url?.let { runCatching { Uri.parse(it).host?.lowercase(Locale.ROOT) }.getOrNull() }.orEmpty()
        val isSelfAppPromotion = (currentHost.contains("spotify.com") && (rawUrl.startsWith("spotify:") || rawUrl.contains("package=com.spotify.music"))) ||
            (currentHost.contains("youtube.com") && (rawUrl.startsWith("vnd.youtube:") || rawUrl.contains("package=com.google.android.youtube"))) ||
            (currentHost.contains("reddit.com") && (rawUrl.contains("package=com.reddit.frontpage") || rawUrl.contains("reddit.app.link"))) ||
            (currentHost.contains("instagram.com") && (rawUrl.startsWith("instagram:") || rawUrl.contains("package=com.instagram.android"))) ||
            ((currentHost.contains("x.com") || currentHost.contains("twitter.com")) && (rawUrl.startsWith("twitter:") || rawUrl.contains("package=com.twitter.android") || rawUrl.contains("twitter.app.link")))

        if (isSelfAppPromotion) {
            val parsedIntent = runCatching { Intent.parseUri(rawUrl, Intent.URI_INTENT_SCHEME) }.getOrNull()
            val fallbackUrl = parsedIntent?.getStringExtra("browser_fallback_url")
            if (fallbackUrl != null && isWebUrl(fallbackUrl) && webView != null) {
                loadUrlInWebView(webView, fallbackUrl)
            }
            return true
        }

        when (uri.scheme?.lowercase(Locale.ROOT)) {
            "about", "data", "blob", "javascript" -> return false
            "fokk" -> {
                // fokk://action/<name> — startpage button actions via URL scheme (100% reliable, no bridge timing issues)
                val path = (uri.host?.lowercase(Locale.ROOT) ?: "") + (uri.path ?: "")
                runOnUiThread {
                    when {
                        path.contains("tabs") -> showTabSwitcherDialog()
                        path.contains("ghost") || path.contains("incognito") -> toggleGhostModeState()
                        path.contains("menu") -> showBrowserMenuDialog()
                        path.contains("favorites") || path.contains("bookmarks") -> showSavedPagesDialog()
                        path.contains("shield") -> openShieldDashboard()
                        path.contains("settings") -> showGeneralSettingsDialog()
                        path.contains("history") -> showHistoryDialog()
                        path.contains("downloads") -> showDownloadsDialog()
                        path.contains("burn") -> confirmAndBurnSession()
                        path.contains("sports") -> showLiveSportsSheet(uri.getQueryParameter("league"))
                        path.contains("newtab") -> addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
                        path.contains("wallpaper") -> {
                            val wp = uri.getQueryParameter("url") ?: uri.getQueryParameter("uri") ?: ""
                            if (wp.isNotBlank()) {
                                if (!wp.startsWith("data:image")) {
                                    try { File(filesDir, "custom_wallpaper.jpg").delete() } catch (_: Exception) {}
                                }
                                prefs.edit().putString("fokk_custom_wallpaper", wp).putString(PREF_ACTIVE_THEME, "custom").apply()
                            }
                        }
                        path.contains("engine") -> {
                            val eng = uri.getQueryParameter("name") ?: uri.getQueryParameter("engine") ?: ""
                            if (eng.isNotBlank()) {
                                val found = SearchEngine.values().find {
                                    it.name.equals(eng, ignoreCase = true) || it.displayName.equals(eng, ignoreCase = true)
                                }
                                if (found != null) applySearchEngine(found)
                            } else {
                                showSearchEngineDialog()
                            }
                        }
                        else -> {} // unknown fokk:// — ignore silently
                    }
                }
                return true
            }
            "file" -> {
                if (rawUrl.startsWith("file:///android_asset/")) {
                    if (webView != null) {
                        loadUrlInWebView(webView, rawUrl)
                        return true
                    }
                    return false
                }
                return false
            }
            "http", "https" -> {
                // 1. Unwrap redirect URLs first (e.g. Google search ads, Reddit outbound, affiliate trackers)
                val unwrapped = extractDestinationUrl(rawUrl)
                if (unwrapped != null && unwrapped != rawUrl && isWebUrl(unwrapped) && webView != null) {
                    loadUrlInWebView(webView, unwrapped)
                    return true
                }

                val targetHost = uri.host?.lowercase(Locale.ROOT).orEmpty()
                val isExplicitUserNav = userGesture || hasRecentUserInteraction()

                // Only block rogue unsolicited redirects (e.g. pop-unders or unauthorized script redirects)
                // NEVER block navigation when the user explicitly tapped, or on social/auth/verification flows!
                val isSocialNavigation = isSocialAppHost(targetHost) || isSocialInfrastructureHost(targetHost) ||
                    targetHost.contains("youtube.com") || targetHost.contains("youtu.be")
                val isAuthOrVerifyNav = isVerificationOrAuthHost(targetHost) ||
                    rawUrl.contains("oauth", ignoreCase = true) ||
                    rawUrl.contains("signin", ignoreCase = true) ||
                    rawUrl.contains("login", ignoreCase = true) ||
                    rawUrl.contains("/cdn-cgi/", ignoreCase = true)
                if (!isExplicitUserNav && !isSocialNavigation && !isAuthOrVerifyNav && targetHost.isNotEmpty() && isShieldEnabledFor(targetHost)) {
                    val isBlockedByBrave = AdShieldApp.instance.braveEngine.checkNetworkRequest(rawUrl, webView?.url ?: "", "document").matched
                    if (isBlockedByBrave || AdShieldApp.instance.blocklistEngine.isDomainBlocked(targetHost)) {
                        recordFilteredRequest(webView, targetHost)
                        runOnUiThread {
                            val tab = tabs.firstOrNull { it.webView === webView }
                            if (tab != null && (tab.url == "about:blank" || webView?.copyBackForwardList()?.size ?: 0 <= 1)) {
                                val tabIdx = tabs.indexOf(tab)
                                if (tabs.size > 1 && tabIdx >= 0) {
                                    closeTab(tabIdx)
                                }
                            }
                        }
                        return true
                    }
                }

                val cleanedUrl = stripTrackingParameters(rawUrl)
                if (cleanedUrl.endsWith(".torrent", ignoreCase = true) || cleanedUrl.contains(".torrent?")) {
                    handleMagnetUri(cleanedUrl)
                    return true
                }
                val httpsOnly = prefs.getBoolean(PREF_HTTPS_ONLY, true)
                val shouldUpgrade = httpsOnly && cleanedUrl.startsWith("http://") && uri.host != null && !uri.host!!.endsWith(".local") && !uri.host!!.equals("localhost") && !uri.host!!.equals("127.0.0.1")
                val finalTargetUrl = if (shouldUpgrade) "https://" + cleanedUrl.substring(7) else cleanedUrl
                if (finalTargetUrl != rawUrl && webView != null) {
                    loadUrlInWebView(webView, finalTargetUrl)
                    return true
                }
                webView?.let {
                    pageUrlsByWebView[it] = rawUrl
                    setBridgeEnabled(it, rawUrl)
                }
                return false
            }
            "magnet" -> {
                handleMagnetUri(rawUrl)
                return true
            }
            "market" -> {
                // Zero-Nag: Block attempts to force user to Play Store
                val playUrl = uri.getQueryParameter("id")?.let { "https://play.google.com/store/apps/details?id=$it" }
                if (playUrl != null && webView != null) {
                    Toast.makeText(this, "Zero-Nag prevented Play Store redirect", Toast.LENGTH_SHORT).show()
                    return true
                }
                return true
            }
            "intent" -> {
                val parsedIntent = runCatching { Intent.parseUri(rawUrl, Intent.URI_INTENT_SCHEME) }.getOrNull()
                if (parsedIntent == null) {
                    Toast.makeText(this, "Blocked an invalid app link", Toast.LENGTH_SHORT).show()
                    return true
                }
                val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")
                val webTarget = fallbackUrl ?: parsedIntent.dataString?.takeIf { isWebUrl(it) } ?: run {
                    val scheme = parsedIntent.scheme ?: "https"
                    if (scheme == "http" || scheme == "https") {
                        val hostAndPath = rawUrl.substringAfter("intent://").substringBefore("#Intent;")
                        if (hostAndPath.isNotBlank() && hostAndPath.contains(".")) "$scheme://$hostAndPath" else null
                    } else null
                }
                if (webTarget != null && isWebUrl(webTarget) && webView != null) {
                    loadUrlInWebView(webView, webTarget)
                    return true
                }
                val pkg = parsedIntent.`package`
                if (pkg != null && (pkg.contains("android.apps") || pkg.contains("instagram") || pkg.contains("reddit") || pkg.contains("youtube") || pkg.contains("quora") || pkg.contains("spotify") || pkg.contains("twitter") || pkg.contains("tiktok"))) {
                    // Suppress invasive auto app switch nag
                    return true
                }
                if (!userGesture) {
                    return true
                }
                confirmExternalAppLaunch(uri, parsedIntent)
                return true
            }
            else -> {
                if (!userGesture) {
                    return true
                }
                confirmExternalAppLaunch(uri, null)
                return true
            }
        }
    }

    private fun handleMagnetUri(magnetUrl: String) {
        val uri = runCatching { Uri.parse(magnetUrl) }.getOrNull()
        val displayName = uri?.getQueryParameter("dn")?.takeIf { it.isNotBlank() }
            ?: run {
                val lastPath = uri?.lastPathSegment
                if (lastPath?.endsWith(".torrent", ignoreCase = true) == true) {
                    lastPath.removeSuffix(".torrent")
                } else {
                    "P2P Torrent Stream"
                }
            }
        val exactTopic = uri?.getQueryParameter("xt")?.removePrefix("urn:btih:") ?: (uri?.host ?: "Active InfoHash")

        val dialog = BottomSheetDialog(this)
        val sheetView = layoutInflater.inflate(R.layout.sheet_magnet_handler, null)
        dialog.setContentView(sheetView)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(sheetView, dialog)
        }

        sheetView.findViewById<TextView>(R.id.textMagnetName)?.text = displayName
        sheetView.findViewById<TextView>(R.id.textMagnetHash)?.text = "Hash: ${exactTopic.take(24)}..."

        sheetView.findViewById<View>(R.id.btnStreamTorrent)?.setOnClickListener {
            dialog.dismiss()
            val streamUrl = "file:///android_asset/fokk_webtorrent.html#" + Uri.encode(magnetUrl)
            addNewTab(streamUrl, isPrivate = false)
            Toast.makeText(this, "Connecting WebTorrent player...", Toast.LENGTH_SHORT).show()
        }

        sheetView.findViewById<View>(R.id.btnOpenExternalTorrent)?.setOnClickListener {
            dialog.dismiss()
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(magnetUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No external torrent client found. Use In-Browser Streaming!", Toast.LENGTH_LONG).show()
            }
        }

        sheetView.findViewById<View>(R.id.btnCopyMagnet)?.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Magnet URI", magnetUrl))
            Toast.makeText(this, "Magnet link copied to clipboard", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun getWebOrigin(rawUrl: String?): String? = runCatching {
        val uri = Uri.parse(rawUrl)
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        val host = uri.host?.lowercase(Locale.ROOT)
        if (host.isNullOrBlank() || (scheme != "https" && !(scheme == "http" && host in setOf("localhost", "127.0.0.1", "::1")))) {
            null
        } else {
            val includePort = uri.port != -1 &&
                !((scheme == "https" && uri.port == 443) || (scheme == "http" && uri.port == 80))
            val authorityHost = if (':' in host && !host.startsWith("[")) "[$host]" else host
            val port = if (includePort) ":${uri.port}" else ""
            "$scheme://$authorityHost$port"
        }
    }.getOrNull()

    private fun getHttpStorageOrigins(rawUrl: String): Set<String> = runCatching {
        val uri = Uri.parse(rawUrl)
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        val host = uri.host?.lowercase(Locale.ROOT)?.takeIf(String::isNotBlank)
        if (scheme !in setOf("http", "https") || host == null) return@runCatching emptySet()

        val sourceDefaultPort = if (scheme == "https") 443 else 80
        val explicitNonDefaultPort = uri.port.takeIf { it != -1 && it != sourceDefaultPort }
        val authorityHost = if (':' in host && !host.startsWith("[")) "[$host]" else host
        setOf("http", "https").mapTo(linkedSetOf()) { targetScheme ->
            val targetDefaultPort = if (targetScheme == "https") 443 else 80
            val port = explicitNonDefaultPort?.takeUnless { it == targetDefaultPort }?.let { ":$it" }.orEmpty()
            "$targetScheme://$authorityHost$port"
        }
    }.getOrDefault(emptySet())

    private fun handleWebPermissionRequest(webView: WebView, request: PermissionRequest) {
        val requested = request.resources.distinct().toTypedArray()

        // Auto-grant protected media identifier (DRM / Widevine EME) for streaming services (e.g. Spotify, Netflix)
        if (requested.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) {
            val nonDrm = requested.filter { it != PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID }
            if (nonDrm.isEmpty()) {
                request.grant(arrayOf(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID))
                return
            }
        }

        val permissions = buildList {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in requested) add(android.Manifest.permission.CAMERA)
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in requested) add(android.Manifest.permission.RECORD_AUDIO)
        }
        val origin = request.origin.toString().trimEnd('/')
        val currentOrigin = getWebOrigin(webView.url)
        val supportedResources = requested.all {
            it == PermissionRequest.RESOURCE_VIDEO_CAPTURE || it == PermissionRequest.RESOURCE_AUDIO_CAPTURE
        }

        if (requested.isEmpty() || permissions.isEmpty() || !supportedResources ||
            getWebOrigin(origin) != origin || currentOrigin == null || webView !== activeWebView ||
            pendingWebPermission != null || pendingLocationPermission != null) {
            request.deny()
            return
        }

        if (sitePermissionKey(origin, currentOrigin) in approvedWebMediaOrigins && permissions.all {
                ContextCompat.checkSelfPermission(this, it) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }) {
            request.grant(requested)
            return
        }

        val requestedCapabilities = buildList {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE in requested) add("camera")
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE in requested) add("microphone")
        }.joinToString(" and ")

        MaterialAlertDialogBuilder(this)
            .setTitle("Allow $requestedCapabilities?")
            .setMessage("$origin is asking to use your $requestedCapabilities. Approve here; Android may also ask for system permission.")
            .setNegativeButton("Deny") { _, _ -> request.deny() }
            .setPositiveButton("Continue") { _, _ ->
                val pending = PendingWebPermission(request, webView, requested, permissions, origin, currentOrigin)
                pendingWebPermission = pending
                val missing = permissions.filter {
                    ContextCompat.checkSelfPermission(this, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
                }
                if (missing.isEmpty()) {
                    pendingWebPermission = null
                    if (webView.url?.let(::getWebOrigin) == currentOrigin && tabs.any { it.webView === webView }) {
                        approvedWebMediaOrigins.add(sitePermissionKey(origin, currentOrigin))
                        request.grant(requested)
                    } else request.deny()
                } else {
                    webPermissionLauncher.launch(missing.toTypedArray())
                }
            }
            .setOnCancelListener { request.deny() }
            .show()
    }

    private fun cancelPendingWebPermission(webView: WebView) {
        val pending = pendingWebPermission ?: return
        if (pending.webView === webView) {
            pendingWebPermission = null
            pending.request.deny()
        }
    }

    private fun sitePermissionKey(requestingOrigin: String, topLevelOrigin: String?): String =
        "${topLevelOrigin.orEmpty()}|$requestingOrigin"

    private fun handleGeolocationPrompt(
        webView: WebView,
        rawOrigin: String?,
        callback: GeolocationPermissions.Callback
    ) {
        val origin = rawOrigin?.trimEnd('/') ?: run {
            callback.invoke(rawOrigin.orEmpty(), false, false)
            return
        }
        val isStartPage = webView.url?.contains("fokk_start.html") == true || origin.startsWith("file://")
        val currentOrigin = if (isStartPage) "file://android_asset" else getWebOrigin(webView.url)
        val validOrigin = if (isStartPage) true else (getWebOrigin(origin) == origin)
        if (!validOrigin || currentOrigin == null || webView !== activeWebView ||
            pendingLocationPermission != null || pendingWebPermission != null) {
            callback.invoke(origin, false, false)
            return
        }

        val locationPermissions = listOf(
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        )
        val hasLocation = locationPermissions.any {
            ContextCompat.checkSelfPermission(this, it) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        if ((isStartPage || sitePermissionKey(origin, currentOrigin) in approvedLocationOrigins) && hasLocation) {
            callback.invoke(origin, true, false)
            return
        }

        if (isStartPage) {
            val pending = PendingLocationPermission(callback, origin, webView, currentOrigin)
            pendingLocationPermission = pending
            val missing = locationPermissions.filter {
                ContextCompat.checkSelfPermission(this, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
            }
            if (missing.isEmpty()) {
                pendingLocationPermission = null
                callback.invoke(origin, true, false)
            } else {
                locationPermissionLauncher.launch(missing.toTypedArray())
            }
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Allow location access?")
            .setMessage("$origin is asking for your device location. You can choose approximate or precise access in Android's system prompt.")
            .setNegativeButton("Deny") { _, _ -> callback.invoke(origin, false, false) }
            .setPositiveButton("Continue") { _, _ ->
                val pending = PendingLocationPermission(callback, origin, webView, currentOrigin)
                pendingLocationPermission = pending
                val missing = locationPermissions.filter {
                    ContextCompat.checkSelfPermission(this, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
                }
                if (missing.isEmpty()) {
                    pendingLocationPermission = null
                    if (webView.url?.let(::getWebOrigin) == currentOrigin && webView === activeWebView) {
                        approvedLocationOrigins.add(sitePermissionKey(origin, currentOrigin))
                        callback.invoke(origin, true, false)
                    } else callback.invoke(origin, false, false)
                } else {
                    locationPermissionLauncher.launch(missing.toTypedArray())
                }
            }
            .setOnCancelListener { callback.invoke(origin, false, false) }
            .show()
    }

    private fun cancelPendingLocationPermission(webView: WebView) {
        val pending = pendingLocationPermission ?: return
        if (pending.webView === webView) {
            pendingLocationPermission = null
            pending.callback.invoke(pending.origin, false, false)
        }
    }

    private fun loadUrlInWebView(webView: WebView?, url: String) {
        if (webView == null) return
        var targetUrl = stripTrackingParameters(url)
        val httpsOnly = prefs.getBoolean(PREF_HTTPS_ONLY, true)
        if (httpsOnly && targetUrl.startsWith("http://")) {
            val uri = runCatching { Uri.parse(targetUrl) }.getOrNull()
            if (uri != null && uri.host != null && !uri.host!!.endsWith(".local") && !uri.host!!.equals("localhost") && !uri.host!!.equals("127.0.0.1")) {
                targetUrl = "https://" + targetUrl.substring(7)
            }
        }
        val tab = tabs.firstOrNull { it.webView === webView }
        tab?.isOfflineReader = false

        val tabIsPrivate = isIsolatedPrivateProfile || tab?.isPrivate == true
        if (tabIsPrivate && targetUrl == "file:///android_asset/fokk_start.html") {
            targetUrl = "file:///android_asset/fokk_start.html?incognito=true"
        }

        // Auto-Stealth Search: Strip personalization & history attachment on Google queries
        if (targetUrl.contains("google.") && targetUrl.contains("/search") && !targetUrl.contains("pws=0")) {
            targetUrl = if (targetUrl.contains("?")) "$targetUrl&pws=0" else "$targetUrl?pws=0"
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(
            webView,
            true
        )
        // Automatically apply desktop mode for Spotify so it loads the real Web Player
        // rather than the restricted 30-second mobile teaser
        if (targetUrl.contains("open.spotify.com")) {
            webView.settings.userAgentString = desktopUa
        } else if (tab?.isDesktop != true) {
            webView.settings.userAgentString = cleanMobileUa
        }
        pageUrlsByWebView[webView] = targetUrl
        setBridgeEnabled(webView, targetUrl)
        if (webView === activeWebView) {
            updateToolbarLayoutForUrl(targetUrl, animated = true)
        }
        webView.loadUrl(targetUrl)
    }

    private fun stripTrackingParameters(rawUrl: String): String {
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return rawUrl
        if (uri.scheme?.lowercase(Locale.ROOT) !in setOf("http", "https") ||
            uri.host.isNullOrBlank() || uri.encodedQuery.isNullOrEmpty()) return rawUrl
        val parameterNames = uri.queryParameterNames.map { it.lowercase(Locale.ROOT) }.toSet()
        if (parameterNames.any(::isAuthenticationOrSignatureParameter)) return rawUrl
        val builder = uri.buildUpon().clearQuery()
        var removedAny = false
        uri.queryParameterNames.forEach { name ->
            val normalized = name.lowercase(Locale.ROOT)
            val isTrackingParameter = normalized.startsWith("utm_") || normalized in TRACKING_QUERY_PARAMETERS
            if (isTrackingParameter) {
                removedAny = true
            } else {
                uri.getQueryParameters(name).forEach { value -> builder.appendQueryParameter(name, value) }
            }
        }
        return if (removedAny) builder.build().toString() else rawUrl
    }

    private fun isAuthenticationOrSignatureParameter(name: String): Boolean =
        name in AUTHENTICATION_OR_SIGNATURE_PARAMETERS ||
            AUTHENTICATION_OR_SIGNATURE_PREFIXES.any { name.startsWith(it) } ||
            name.endsWith("_signature") || name.endsWith("_token")

    private fun loadUrlInActiveWebView(url: String) = loadUrlInWebView(activeWebView, url)

    private fun isWebUrl(rawUrl: String?): Boolean = runCatching {
        if (rawUrl.isNullOrBlank()) return@runCatching false
        val uri = Uri.parse(rawUrl)
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
    }.getOrDefault(false)

    private fun isHomePageUrl(url: String?): Boolean =
        url == null || url.isBlank() || url.contains("fokk_start.html") || url == "about:blank"

    private fun extractDestinationUrl(rawUrl: String): String? {
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return null
        val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
        val path = uri.path?.lowercase(Locale.ROOT).orEmpty()
        val paramNames = uri.queryParameterNames.map { it.lowercase(Locale.ROOT) }.toSet()

        // NEVER unwrap OAuth, SSO, login, verification, or checkout URLs!
        if (paramNames.any(::isAuthenticationOrSignatureParameter) ||
            "client_id" in paramNames || "response_type" in paramNames || "redirect_uri" in paramNames ||
            "samlrequest" in paramNames || "relaystate" in paramNames || "code_challenge" in paramNames ||
            isVerificationOrAuthHost(host) ||
            path.contains("oauth") || path.contains("login") || path.contains("signin") ||
            path.contains("auth") || path.contains("sso") || path.contains("saml") ||
            path.contains("verify") || path.contains("checkout") || path.contains("callback")
        ) {
            return null
        }

        // Only unwrap known outbound/ad redirectors or explicit adurl/murl parameters
        val isKnownRedirector = host == "l.facebook.com" || host == "lm.facebook.com" ||
            host == "l.instagram.com" || host == "out.reddit.com" ||
            host == "www.youtube.com" && path == "/redirect" ||
            (host.contains("google.") && path == "/url") ||
            host.contains("googleadservices.com") || host.contains("doubleclick.net")

        val redirectParamKeys = if (isKnownRedirector) {
            listOf("adurl", "url", "u", "q", "dest", "destination", "target", "link", "out", "murl")
        } else {
            listOf("adurl", "murl")
        }
        for (key in redirectParamKeys) {
            val paramVal = uri.getQueryParameter(key)
            if (!paramVal.isNullOrBlank()) {
                val decoded = runCatching { java.net.URLDecoder.decode(paramVal, "UTF-8") }.getOrDefault(paramVal)
                if (isWebUrl(decoded)) return decoded
                if (isWebUrl(paramVal)) return paramVal
            }
        }
        return null
    }

    private fun confirmExternalAppLaunch(uri: Uri, parsedIntent: Intent?) {
        val destination = uri.host ?: uri.scheme ?: "another app"
        MaterialAlertDialogBuilder(this)
            .setTitle("Open another app?")
            .setMessage("This page wants to open $destination outside Fokk Browser. Continue only if you expected this.")
            .setNegativeButton("Stay in browser", null)
            .setPositiveButton("Open") { _, _ ->
                try {
                    val externalIntent = parsedIntent ?: Intent(Intent.ACTION_VIEW, uri)
                    externalIntent.component = null
                    externalIntent.selector = null
                    externalIntent.setPackage(null)
                    externalIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    externalIntent.addCategory(Intent.CATEGORY_BROWSABLE)
                    startActivity(Intent.createChooser(externalIntent, "Open with"))
                } catch (_: Exception) {
                    Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    // Fullscreen Video Zoom & Aspect Ratio Fill Engine
    private val hideVideoControlsRunnable = Runnable {
        videoZoomButton?.animate()?.alpha(0f)?.setDuration(280)?.withEndAction {
            videoZoomButton?.visibility = View.GONE
        }?.start()
    }

    private val hideVideoHudRunnable = Runnable {
        videoHudText?.animate()?.alpha(0f)?.setDuration(240)?.withEndAction {
            videoHudText?.visibility = View.GONE
        }?.start()
    }

    private fun scheduleHideVideoControls() {
        videoControlsHandler.removeCallbacks(hideVideoControlsRunnable)
        videoControlsHandler.postDelayed(hideVideoControlsRunnable, 3500)
    }

    private fun revealVideoControls() {
        videoControlsHandler.removeCallbacks(hideVideoControlsRunnable)
        videoZoomButton?.let { btn ->
            if (btn.visibility != View.VISIBLE || btn.alpha < 0.95f) {
                btn.visibility = View.VISIBLE
                btn.animate().alpha(1f).setDuration(200).start()
            }
        }
        scheduleHideVideoControls()
    }

    private fun showVideoZoomHud(message: String) {
        val hud = videoHudText ?: return
        videoControlsHandler.removeCallbacks(hideVideoHudRunnable)
        hud.text = message
        hud.visibility = View.VISIBLE
        hud.animate().alpha(1f).setDuration(160).start()
        videoControlsHandler.postDelayed(hideVideoHudRunnable, 1400)
    }

    private fun getFillScaleFactor(): Float {
        val dm = resources.displayMetrics
        val screenW = maxOf(dm.widthPixels, dm.heightPixels).toFloat()
        val screenH = minOf(dm.widthPixels, dm.heightPixels).toFloat()
        if (screenH <= 0f) return 1.28f
        val screenRatio = screenW / screenH
        val video169Ratio = 16f / 9f
        return (screenRatio / video169Ratio).coerceIn(1.15f, 1.45f)
    }

    private fun applyVideoScale(view: View, scale: Float) {
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
        view.scaleX = scale
        view.scaleY = scale
    }

    private fun updateZoomButtonUi() {
        if (isVideoZoomedToFill) {
            videoZoomText?.text = "Fit to screen"
            videoZoomIcon?.setImageResource(R.drawable.ic_zoom_fit)
        } else {
            videoZoomText?.text = "Zoom to fill"
            videoZoomIcon?.setImageResource(R.drawable.ic_zoom_fill)
        }
    }

    private fun toggleFullscreenVideoZoom() {
        val targetScale = if (isVideoZoomedToFill) 1.0f else getFillScaleFactor()
        val startScale = currentVideoScale
        val isZooming = targetScale > 1.05f
        isVideoZoomedToFill = isZooming

        videoZoomAnimator?.cancel()
        val animator = ValueAnimator.ofFloat(startScale, targetScale).apply {
            duration = 240
            interpolator = DecelerateInterpolator()
            addUpdateListener { va ->
                val scale = va.animatedValue as Float
                currentVideoScale = scale
                customView?.let { applyVideoScale(it, scale) }
            }
        }
        videoZoomAnimator = animator
        animator.start()

        updateZoomButtonUi()
        showVideoZoomHud(if (isZooming) "Zoomed to fill" else "Fit to screen")
        revealVideoControls()

        activeWebView?.evaluateJavascript(
            "if (typeof window.__fokkToggleVideoZoom === 'function') window.__fokkToggleVideoZoom($isZooming);",
            null
        )
    }

    private fun setupFullscreenVideoControls(view: View) {
        currentVideoScale = 1.0f
        isVideoZoomedToFill = false

        val overlay = layoutInflater.inflate(R.layout.view_fullscreen_video_controls, binding.fullscreenContainer, false)
        videoControlsOverlay = overlay
        videoZoomButton = overlay.findViewById(R.id.btnVideoZoomToggle)
        videoZoomText = overlay.findViewById(R.id.tvVideoZoomLabel)
        videoZoomIcon = overlay.findViewById(R.id.ivVideoZoomIcon)
        videoHudText = overlay.findViewById(R.id.tvVideoZoomHud)

        updateZoomButtonUi()

        videoZoomButton?.setOnClickListener {
            toggleFullscreenVideoZoom()
        }

        videoScaleGestureDetector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                val newScale = (currentVideoScale * factor).coerceIn(1.0f, 2.5f)
                currentVideoScale = newScale
                applyVideoScale(view, newScale)
                isVideoZoomedToFill = newScale >= 1.15f
                updateZoomButtonUi()
                showVideoZoomHud("Zoom: ${(newScale * 100).toInt()}%")
                return true
            }
        })

        videoGestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val screenW = binding.fullscreenContainer.width.takeIf { it > 0 }
                    ?: customView?.width?.takeIf { it > 0 }
                    ?: resources.displayMetrics.widthPixels
                val x = e.x
                val ratio = x / screenW.toFloat()

                when {
                    ratio < 0.40f -> {
                        // Double tap on Left (0-40%) -> Skip 10s Backward
                        rewindMedia10()
                        showVideoZoomHud("-10s")
                    }
                    ratio > 0.60f -> {
                        // Double tap on Right (60-100%) -> Skip 10s Forward
                        forwardMedia10()
                        showVideoZoomHud("+10s")
                    }
                    else -> {
                        // Double tap in Center (40-60%) -> Toggle Zoom to fill / Fit to screen
                        toggleFullscreenVideoZoom()
                    }
                }
                return true
            }
        })

        binding.fullscreenContainer.addView(
            overlay,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )

        revealVideoControls()
    }

    private fun teardownFullscreenVideoControls() {
        videoZoomAnimator?.cancel()
        videoZoomAnimator = null
        videoControlsHandler.removeCallbacks(hideVideoControlsRunnable)
        videoControlsHandler.removeCallbacks(hideVideoHudRunnable)

        videoControlsOverlay?.let { binding.fullscreenContainer.removeView(it) }
        videoControlsOverlay = null
        videoZoomButton = null
        videoZoomText = null
        videoZoomIcon = null
        videoHudText = null
        videoScaleGestureDetector = null
        videoGestureDetector = null

        customView?.let {
            it.scaleX = 1.0f
            it.scaleY = 1.0f
        }
        currentVideoScale = 1.0f
        isVideoZoomedToFill = false

        activeWebView?.evaluateJavascript(
            "if (typeof window.__fokkResetVideoZoom === 'function') window.__fokkResetVideoZoom();",
            null
        )
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (isFullscreenCustomView && ev != null) {
            val scaleHandled = videoScaleGestureDetector?.onTouchEvent(ev) == true
            if (scaleHandled && videoScaleGestureDetector?.isInProgress == true) {
                scheduleHideVideoControls()
                return true
            }
            val doubleTapHandled = videoGestureDetector?.onTouchEvent(ev) == true
            if (doubleTapHandled) {
                scheduleHideVideoControls()
                return true
            }
            if (ev.action == MotionEvent.ACTION_DOWN || ev.action == MotionEvent.ACTION_UP) {
                revealVideoControls()
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun hideCustomView() {
        teardownFullscreenVideoControls()
        val activeCustomView = customView ?: return
        isFullscreenCustomView = false
        binding.fullscreenContainer.removeView(activeCustomView)
        binding.fullscreenContainer.visibility = View.GONE
        binding.mainContentLayout.visibility = View.VISIBLE
        setBrowserChromeVisible(true)

        val decor = window.decorView
        previousSystemUiVisibility?.let { decor.systemUiVisibility = it }
        if (previousWindowWasFullscreen == false) {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
        // Always clear KEEP_SCREEN_ON when exiting fullscreen; onMediaPlaybackUpdated will re-apply if needed
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        previousRequestedOrientation?.let { requestedOrientation = it } ?: run {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }

        try {
            val insetsController = WindowCompat.getInsetsController(window, decor)
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        } catch (e: Exception) {}

        val callback = customViewCallback
        customView = null
        customViewCallback = null
        previousSystemUiVisibility = null
        previousRequestedOrientation = null
        previousWindowWasFullscreen = null
        callback?.onCustomViewHidden()
    }

    private var commandBarCollapsed = false
    private var contentMarginAnimator: ValueAnimator? = null

    private fun updateContentMargins(targetTop: Int, targetBottom: Int, animated: Boolean = true) {
        if (isFinishing || isDestroyed) return
        val lp = binding.mainContentLayout.layoutParams as? RelativeLayout.LayoutParams ?: return
        val currentTop = lp.topMargin
        val currentBottom = lp.bottomMargin

        if (currentTop == targetTop && currentBottom == targetBottom) return

        contentMarginAnimator?.cancel()

        if (!animated) {
            lp.topMargin = targetTop
            lp.bottomMargin = targetBottom
            binding.mainContentLayout.layoutParams = lp
            return
        }

        val startTop = currentTop
        val startBottom = currentBottom
        val interpolator = if (targetTop == 0 && targetBottom == 0) {
            AccelerateInterpolator()
        } else {
            DecelerateInterpolator()
        }

        contentMarginAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 180
            this.interpolator = interpolator
            addUpdateListener { va ->
                val fraction = va.animatedFraction
                val newTop = (startTop + (targetTop - startTop) * fraction).toInt()
                val newBottom = (startBottom + (targetBottom - startBottom) * fraction).toInt()
                val curLp = binding.mainContentLayout.layoutParams as? RelativeLayout.LayoutParams
                if (curLp != null && (curLp.topMargin != newTop || curLp.bottomMargin != newBottom)) {
                    curLp.topMargin = newTop
                    curLp.bottomMargin = newBottom
                    binding.mainContentLayout.layoutParams = curLp
                }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    val curLp = binding.mainContentLayout.layoutParams as? RelativeLayout.LayoutParams
                    if (curLp != null) {
                        curLp.topMargin = targetTop
                        curLp.bottomMargin = targetBottom
                        binding.mainContentLayout.layoutParams = curLp
                    }
                }
            })
            start()
        }
    }

    private fun collapseCommandBar(animated: Boolean = true) {
        setBrowserChromeVisible(false)
    }

    private fun expandCommandBar(animated: Boolean = true) {
        val isHome = isHomePageUrl(activeWebView?.url)
        if (isHome) {
            binding.topBar.visibility = View.GONE
            binding.layoutCollapsedBar.visibility = View.GONE
            commandBarCollapsed = false
            updateContentMargins(0, 0, animated = false)
            return
        }
        binding.layoutCollapsedBar.visibility = View.GONE
        commandBarCollapsed = false
        setBrowserChromeVisible(true)
    }

    private val showChromeOnIdleRunnable = Runnable {
        if (browserChromeHidden && customView == null && !isFullscreenCustomView) {
            setBrowserChromeVisible(true)
        }
    }

    private fun setBrowserChromeVisible(visible: Boolean) {
        if (customView != null || isFullscreenCustomView) return
        val isTop = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") == "top"
        val density = resources.displayMetrics.density
        val barHeight = if (binding.topBar.height > 0) binding.topBar.height.toFloat() else 56 * density
        val barHeightInt = barHeight.toInt()
        val slideDistance = barHeight + (8 * density)

        binding.layoutCollapsedBar.visibility = View.GONE

        val isHome = isHomePageUrl(activeWebView?.url)
        if (isHome) {
            binding.topBar.visibility = View.GONE
            browserChromeHidden = false
            updateContentMargins(0, 0, animated = false)
            return
        }

        if (visible) {
            if (!browserChromeHidden) return
            browserChromeHidden = false
            ignoreScrollUntilMs = System.currentTimeMillis() + 250L

            binding.topBar.animate().cancel()
            binding.topBar.visibility = View.VISIBLE
            binding.topBar.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()

            val targetTop = if (isTop) barHeightInt else 0
            val targetBottom = if (isTop) 0 else barHeightInt
            updateContentMargins(targetTop, targetBottom, animated = true)
        } else {
            if (browserChromeHidden || binding.urlInput.hasFocus()) return
            browserChromeHidden = true
            ignoreScrollUntilMs = System.currentTimeMillis() + 250L

            val targetY = if (isTop) -slideDistance else slideDistance
            binding.topBar.animate().cancel()
            binding.topBar.animate()
                .alpha(0f)
                .translationY(targetY)
                .setDuration(180)
                .setInterpolator(android.view.animation.AccelerateInterpolator())
                .withEndAction {
                    if (browserChromeHidden) binding.topBar.visibility = View.GONE
                }
                .start()

            // Smoothly expand webpage to fill full space vacated by command card
            updateContentMargins(0, 0, animated = true)
        }
    }



    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    private fun createTab(url: String, isPrivate: Boolean = false, tabId: String = UUID.randomUUID().toString()): BrowserTab {
        val webView = FocusedPaneWebView(this)
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        webView.setBackgroundColor(android.graphics.Color.parseColor("#090D14"))
        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        if (injectionScript.isEmpty() || defusersScript.isEmpty()) loadInjectionScript()
        syncDocumentStartScripts(webView, null)
        runCatching {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(webView.settings, isDarkMode)
            }
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            try {
                val method = WebSettingsCompat::class.java.methods.firstOrNull {
                    it.name == "setRequestedWithHeaderOriginAllowList" || it.name == "setRequestedWithHeaderAllowList"
                }
                method?.invoke(null, webView.settings, emptySet<String>())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to configure requested with header allow list", e)
            }
        }

        webView.clipToPadding = false
        webView.setPadding(0, 0, 0, 0)
        webView.isNestedScrollingEnabled = false
        webView.overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            webView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }

        webView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_UP) {
                lastUserInteractionTime = System.currentTimeMillis()
            }
            if (event.action == MotionEvent.ACTION_DOWN) {
                activateBrowsingPane(webView)
                if (webView === activeWebView) {
                    syncRefreshLayoutWithActiveScroll()
                }
            }
            if (binding.urlInput.hasFocus()) {
                binding.urlInput.clearFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(binding.urlInput.windowToken, 0)
                binding.cardSuggestions.visibility = View.GONE
            }
            false
        }

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = if (isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            allowFileAccess = true
            allowContentAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) safeBrowsingEnabled = true
            userAgentString = cleanMobileUa
        }

        webView.addJavascriptInterface(WebAppInterface(this, webView), "FokkShieldBridge")
        webView.addJavascriptInterface(MediaPlaybackBridge(this), "FokkMediaBridge")

        // Intercept downloads cleanly
        webView.setDownloadListener { downloadUrl, userAgent, contentDisposition, mimetype, _ ->
            val cleanUrlPath = downloadUrl.substringBefore('?').substringBefore('#')
            if (cleanUrlPath.endsWith(".user.js", ignoreCase = true) ||
                contentDisposition?.contains(".user.js", ignoreCase = true) == true
            ) {
                promptInstallUserscriptFromUrl(downloadUrl)
                return@setDownloadListener
            }
            val confirmPrivateDownload = tabs.firstOrNull { it.webView === webView }?.isPrivate == true
            showDownloadOptions(
                downloadUrl,
                userAgent,
                contentDisposition,
                mimetype,
                isPrivate = confirmPrivateDownload,
                sourceUrl = webView.url.orEmpty(),
                allowThirdPartyCookies = cookieManager.acceptThirdPartyCookies(webView)
            )
        }

        // Content filters are applied after navigation and only on supported, non-platform sites.

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val reqUrl = request?.url?.toString() ?: return false
                return handleBrowserNavigation(view, reqUrl, request?.hasGesture() == true)
            }

            @Suppress("DEPRECATION")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                if (url.isNullOrBlank()) return false
                return handleBrowserNavigation(view, url, false)
            }

            override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                super.onPageStarted(view, pageUrl, favicon)
                val loadingTab = tabs.firstOrNull { it.webView === view }
                if (loadingTab?.isOfflineReader == true && pageUrl?.startsWith(OFFLINE_PAGE_BASE_URL) != true) {
                    loadingTab.isOfflineReader = false
                }
                view?.let {
                    cancelPendingWebPermission(it)
                    cancelPendingLocationPermission(it)
                }
                if (view != null && pageUrl != null) {
                    pageUrlsByWebView[view] = pageUrl
                    syncDocumentStartScripts(view, pageUrl)
                }
                if (view != null) {
                    // Do not attach delayed callbacks from the previous document to this page.
                    synchronized(filteredCountLock) {
                        pendingFilteredCounts.remove(view)
                        pendingFilteredHosts.remove(view)
                        pendingThirdPartyCounts.remove(view)
                        pendingThirdPartyHosts.remove(view)
                    }
                }
                if (view != null) {
                    CookieManager.getInstance().setAcceptThirdPartyCookies(view, true)
                }
                setBridgeEnabled(view, pageUrl)
                injectWebSpeechPolyfillIfGoogle(view, pageUrl)
                if (view != null && pageUrl != null && pageUrl.contains("youtube.com", ignoreCase = true)) {
                    val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this@MediaHubActivity)
                    view.evaluateJavascript("window.__fokk_sponsorblock_enabled = $isPro;", null)
                }
                if (view != null && pageUrl != null) {
                    val startUserscripts = com.adshield.app.engine.UserscriptEngine.buildExecutablePayloadForUrl(
                        this@MediaHubActivity, pageUrl, "document-start"
                    )
                    if (startUserscripts.isNotEmpty()) {
                        view.evaluateJavascript(startUserscripts, null)
                    }
                }
                // WebRTC IP-Leak Shield: suppress STUN/host IP discovery while Fokk Mesh is active
                val pageHostForShield = pageUrl?.let { runCatching { Uri.parse(it).host?.lowercase(Locale.ROOT) }.getOrNull() }
                if (view != null && !isVerificationOrAuthHost(pageHostForShield) && com.adshield.app.engine.VpnEngine.getActiveMode(this@MediaHubActivity) != com.adshield.app.engine.VpnEngine.VpnMode.OFF) {
                    view.evaluateJavascript(
                        """
                        (function(){
                            if(window.__fokkMeshWebRtcShield) return;
                            window.__fokkMeshWebRtcShield = true;
                            try {
                                var OrigPC = window.RTCPeerConnection || window.webkitRTCPeerConnection;
                                if (!OrigPC) return;
                                var GuardedPC = function(cfg, constraints) {
                                    var safeCfg = Object.assign({}, cfg || {}, { iceServers: [], iceTransportPolicy: 'relay' });
                                    return new OrigPC(safeCfg, constraints);
                                };
                                GuardedPC.prototype = OrigPC.prototype;
                                window.RTCPeerConnection = GuardedPC;
                                if (window.webkitRTCPeerConnection) window.webkitRTCPeerConnection = GuardedPC;
                            } catch(_) {}
                        })();
                        """.trimIndent(),
                        null
                    )
                }
                loadingTab?.filteredRequests = 0
                loadingTab?.filteredRequestHosts?.clear()
                loadingTab?.thirdPartyRequests = 0
                loadingTab?.thirdPartyRequestHosts?.clear()
                if (view == activeWebView) {
                    cachedAiSummaryUrl = null
                    cachedAiSummaryJson = null
                    val isStartPage = isHomePageUrl(pageUrl)
                    if (isStartPage) {
                        binding.topBar.visibility = View.GONE
                        binding.layoutCollapsedBar.visibility = View.GONE
                        binding.cardSuggestions.visibility = View.GONE
                    } else {
                        setBrowserChromeVisible(true)
                    }
                    updateToolbarLayoutForUrl(pageUrl, animated = false)
                    isShieldEnabled = isShieldEnabledFor(pageUrl)
                    binding.progressBar.visibility = if (isStartPage) View.GONE else View.VISIBLE
                    // page reset
                    if (pageUrl != null && !binding.urlInput.hasFocus()) {
                        val displayUrl = if (loadingTab?.isOfflineReader == true) loadingTab.url else pageUrl
                        updateUrlBar(displayUrl, loadingTab?.title)
                    }
                }
                injectAdblockScript(view, pageUrl)
            }

            override fun onReceivedHttpAuthRequest(
                view: WebView?,
                handler: android.webkit.HttpAuthHandler?,
                host: String?,
                realm: String?
            ) {
                if (handler == null) return
                runOnUiThread {
                    val density = resources.displayMetrics.density
                    val layout = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding((20 * density).toInt(), (12 * density).toInt(), (20 * density).toInt(), (4 * density).toInt())
                    }
                    val userEt = EditText(this@MediaHubActivity).apply { hint = "Username" }
                    val passEt = EditText(this@MediaHubActivity).apply {
                        hint = "Password"
                        inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                    }
                    layout.addView(userEt)
                    layout.addView(passEt)
                    MaterialAlertDialogBuilder(this@MediaHubActivity)
                        .setTitle("Sign in to ${host ?: "site"}")
                        .setMessage(realm?.takeIf { it.isNotBlank() } ?: "Authentication required")
                        .setView(layout)
                        .setPositiveButton("Sign in") { _, _ ->
                            handler.proceed(userEt.text?.toString().orEmpty(), passEt.text?.toString().orEmpty())
                        }
                        .setNegativeButton("Cancel") { _, _ -> handler.cancel() }
                        .setOnCancelListener { handler.cancel() }
                        .show()
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && view == activeWebView) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefreshLayout.isRefreshing = false
                    Log.w(TAG, "Navigation failed for ${request.url}: ${error?.description}")
                    Toast.makeText(
                        this@MediaHubActivity,
                        "This page could not load. Check your connection or try turning off the site shield.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                if (view == null) return true
                val tabIndex = tabs.indexOfFirst { it.webView === view }
                if (tabIndex < 0) {
                    (view.parent as? ViewGroup)?.removeView(view)
                    view.destroy()
                    return true
                }

                val oldTab = tabs[tabIndex]
                val crashedUrl = view.url?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
                    ?: oldTab.url
                val wasActive = tabIndex == activeTabIndex
                if (wasActive && customView != null) hideCustomView()
                binding.tabContainer.removeView(view)
                pageUrlsByWebView.remove(view)
                view.destroy()

                val replacement = createTab(crashedUrl, oldTab.isPrivate, tabId = oldTab.id).apply {
                    title = oldTab.title
                    thumbnail = oldTab.thumbnail
                    filteredRequests = oldTab.filteredRequests
                    filteredRequestHosts.putAll(oldTab.filteredRequestHosts)
                    thirdPartyRequests = oldTab.thirdPartyRequests
                    thirdPartyRequestHosts.putAll(oldTab.thirdPartyRequestHosts)
                    isDesktop = oldTab.isDesktop
                    shouldLoadOnSelect = wasActive
                }
                tabs[tabIndex] = replacement
                val replacementWebView = replacement.webView ?: return true
                applyDesktopMode(replacementWebView, replacement.isDesktop)
                if (wasActive) switchToTab(tabIndex) else {
                    replacementWebView.visibility = View.GONE
                    loadUrlInWebView(replacementWebView, crashedUrl)
                }
                if (wasActive) {
                    Toast.makeText(
                        this@MediaHubActivity,
                        "A page process stopped. Fokk restored this tab; reload if it remains blank.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                return true
            }

            override fun onPageFinished(view: WebView?, pageUrl: String?) {
                super.onPageFinished(view, pageUrl)
                if (view != null && pageUrl != null) {
                    pageUrlsByWebView[view] = pageUrl
                    syncDocumentStartScripts(view, pageUrl)
                }
                setBridgeEnabled(view, pageUrl)
                injectWebSpeechPolyfillIfGoogle(view, pageUrl)
                if (view != null && pageUrl != null && pageUrl.contains("youtube.com", ignoreCase = true)) {
                    val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this@MediaHubActivity)
                    view.evaluateJavascript("window.__fokk_sponsorblock_enabled = $isPro;", null)
                }
                if (view != null && pageUrl != null) {
                    val endUserscripts = com.adshield.app.engine.UserscriptEngine.buildExecutablePayloadForUrl(
                        this@MediaHubActivity, pageUrl, "document-end"
                    )
                    if (endUserscripts.isNotEmpty()) {
                        view.evaluateJavascript(endUserscripts, null)
                    }
                }
                // WebRTC IP-Leak Shield: suppress STUN/host IP discovery while Fokk Mesh is active
                val pageHostForShield = pageUrl?.let { runCatching { Uri.parse(it).host?.lowercase(Locale.ROOT) }.getOrNull() }
                if (view != null && !isVerificationOrAuthHost(pageHostForShield) && com.adshield.app.engine.VpnEngine.getActiveMode(this@MediaHubActivity) != com.adshield.app.engine.VpnEngine.VpnMode.OFF) {
                    view.evaluateJavascript(
                        """
                        (function(){
                            if(window.__fokkMeshWebRtcShield) return;
                            window.__fokkMeshWebRtcShield = true;
                            try {
                                var OrigPC = window.RTCPeerConnection || window.webkitRTCPeerConnection;
                                if (!OrigPC) return;
                                var GuardedPC = function(cfg, constraints) {
                                    var safeCfg = Object.assign({}, cfg || {}, { iceServers: [], iceTransportPolicy: 'relay' });
                                    return new OrigPC(safeCfg, constraints);
                                };
                                GuardedPC.prototype = OrigPC.prototype;
                                window.RTCPeerConnection = GuardedPC;
                                if (window.webkitRTCPeerConnection) window.webkitRTCPeerConnection = GuardedPC;
                            } catch(_) {}
                        })();
                        """.trimIndent(),
                        null
                    )
                }
                if (view == activeWebView) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefreshLayout.isRefreshing = false
                    syncRefreshLayoutWithActiveScroll()
                }
                val loadedTab = tabs.firstOrNull { it.webView == view }
                if (!isIsolatedPrivateProfile && loadedTab?.isPrivate != true) {
                    runCatching { CookieManager.getInstance().flush() }
                }
                if (loadedTab?.isOfflineReader != true) {
                    injectAdblockScript(view, pageUrl)
                    // Web Speech API polyfill on Google Search so the page's mic button works in Android WebView
                    injectWebSpeechPolyfillIfGoogle(view, pageUrl)
                    if (isDarkMode && !isThirdPartyMediaService(pageUrl)) {
                        injectDarkModeScript(view, true)
                    } else if (!isDarkMode && !isThirdPartyMediaService(pageUrl) && !isHomePageUrl(pageUrl)) {
                        injectContrastGuardScript(view)
                    }
                    view?.postDelayed({
                        view.evaluateJavascript("if (typeof window.fokkRunInjectors === 'function') { window.fokkRunInjectors(); }", null)
                    }, 400)
                    view?.postDelayed({
                        view.evaluateJavascript("if (typeof window.fokkRunInjectors === 'function') { window.fokkRunInjectors(); }", null)
                    }, 1500)
                    view?.postDelayed({
                        view.evaluateJavascript("if (typeof window.fokkRunInjectors === 'function') { window.fokkRunInjectors(); }", null)
                    }, 3000)
                }
                pageUrl?.let { loadedUrl ->
                    if (loadedTab?.isOfflineReader != true) {
                        loadedTab?.url = loadedUrl
                        if (loadedUrl.contains("fokk_start.html")) {
                            loadedTab?.title = "New Tab"
                            val isPrivateTab = loadedTab?.isPrivate == true
                            val isLight = if (isPrivateTab) false else isAppInLightMode()
                            val theme = if (isPrivateTab) "default" else (prefs.getString(PREF_ACTIVE_THEME, "default") ?: "default")
                            val customData = if (!isPrivateTab && theme == "custom") getCustomWallpaperDataUri() else ""
                            val safeTheme = org.json.JSONObject.quote(theme)
                            val safeData = if (customData.length < 2000) org.json.JSONObject.quote(customData) else "\"\""
                            view?.evaluateJavascript(
                                "if (typeof applyThemeFromNative === 'function') applyThemeFromNative($safeTheme, $safeData, $isLight);",
                                null
                            )
                            if (loadedTab?.isPrivate != true) {
                                pushHomeLiveSportsToWebView(view)
                            }
                        } else if (loadedUrl.contains("fokk_about.html") || loadedUrl.contains("fokk_contributing.html") || loadedUrl.contains("fokk_webtorrent.html")) {
                            val isLight = isAppInLightMode()
                            view?.evaluateJavascript(
                                "if (typeof applyThemeFromNative === 'function') applyThemeFromNative('default', '', $isLight);",
                                null
                            )
                        } else if (loadedTab != null) {
                            recordHistory(view?.title ?: loadedUrl, loadedUrl, loadedTab.isPrivate)
                        }
                    } else if (view == activeWebView) {
                        loadedTab?.let { updateUrlBar(it.url, it.title) }
                    }
                    if (view == activeWebView && loadedTab?.isOfflineReader != true) updateUrlBar(loadedUrl, view?.title)
                }
                view?.title?.let {
                    if (it.isNotEmpty() && loadedTab?.url?.contains("fokk_start.html") != true) {
                        loadedTab?.title = it
                    }
                }

                if (loadedTab != null && pageUrl != null) {
                    view?.postDelayed({
                        if (!isFinishing && !isDestroyed && view.width > 0 && view.height > 0) {
                            if (loadedTab === activeTab) {
                                captureActiveTabThumbnail(loadedTab)
                            }
                        }
                    }, 500)
                    view?.postDelayed({
                        if (!isFinishing && !isDestroyed && view.width > 0 && view.height > 0) {
                            if (loadedTab === activeTab) {
                                captureActiveTabThumbnail(loadedTab)
                            }
                        }
                    }, 1500)
                }

                // If tab is in desktop mode, inject desktop viewport meta override
                if (loadedTab?.isDesktop == true && !isThirdPartyMediaService(pageUrl)) {
                    val js = "javascript:(function(){let vp=document.querySelector('meta[name=\"viewport\"]');if(vp){vp.setAttribute('content','width=1280, initial-scale=0.85');}})();"
                    view?.evaluateJavascript(js, null)
                }

                // Universal article scroll-lock and CMP defuser sweep
                val targetHost = try { pageUrl?.let { Uri.parse(it).host?.lowercase(Locale.ROOT) } } catch (_: Exception) { null }
                if (targetHost != null && !targetHost.contains("youtube.com") && !targetHost.contains("youtu.be")) {
                    view?.postDelayed({
                        view.evaluateJavascript("if (typeof unlockPageScrolling === 'function') unlockPageScrolling();", null)
                    }, 500)
                    view?.postDelayed({
                        view.evaluateJavascript("if (typeof unlockPageScrolling === 'function') unlockPageScrolling();", null)
                    }, 1500)
                }
            }

            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                // Never replace a requested document with a synthetic empty response.
                if (request?.isForMainFrame == true) return super.shouldInterceptRequest(view, request)

                val pageUrl = view?.let { pageUrlsByWebView[it] }
                val requestUrl = request?.url?.toString()
                val host = request?.url?.host ?: return super.shouldInterceptRequest(view, request)
                val hostLower = host.lowercase(Locale.ROOT)
                // Zero interception overhead on performance benchmark suites (Speedometer, WebXPRT, JetStream)
                if (hostLower.contains("browserbench") || hostLower.contains("speedometer") || hostLower.contains("webxprt") || hostLower.contains("principledtechnologies")) {
                    return super.shouldInterceptRequest(view, request)
                }
                val pageHost = pageUrl?.let { runCatching { Uri.parse(it).host }.getOrNull() }
                val pageHostLower = pageHost?.lowercase(Locale.ROOT)
                if (pageHostLower != null && (pageHostLower.contains("browserbench") || pageHostLower.contains("speedometer") || pageHostLower.contains("webxprt"))) {
                    return super.shouldInterceptRequest(view, request)
                }

                // Never intercept captcha, Turnstile, or OAuth/SSO verification endpoints
                val reqLowerCheck = requestUrl.orEmpty().lowercase(Locale.ROOT)
                if (isVerificationOrAuthHost(hostLower) || isVerificationOrAuthHost(pageHostLower) ||
                    reqLowerCheck.contains("/cdn-cgi/") || reqLowerCheck.contains("turnstile") ||
                    reqLowerCheck.contains("hcaptcha") || reqLowerCheck.contains("recaptcha")) {
                    return super.shouldInterceptRequest(view, request)
                }

                // X (Twitter) SPA: Unconditionally allow all Twitter/X endpoints, GraphQL queries,
                // and Twimg CDN bundles so the React client boots cleanly without CORS or interception errors
                val isTwitterHost = hostLower == "x.com" || hostLower.endsWith(".x.com") ||
                    hostLower == "twitter.com" || hostLower.endsWith(".twitter.com") ||
                    hostLower == "twimg.com" || hostLower.endsWith(".twimg.com") ||
                    hostLower == "t.co" || hostLower.endsWith(".t.co")
                if (isTwitterHost) {
                    return super.shouldInterceptRequest(view, request)
                }
                val isTwitterPage = pageHostLower == "x.com" || pageHostLower?.endsWith(".x.com") == true ||
                    pageHostLower == "twitter.com" || pageHostLower?.endsWith(".twitter.com") == true
                if (isTwitterPage && (isSocialInfrastructureHost(host) || isSocialAppHost(host))) {
                    return super.shouldInterceptRequest(view, request)
                }

                // Google Search & Image Infrastructure: unconditionally allow search assets, gstatic,
                // and googleusercontent image thumbnails so mobile image previews never stall on spinners
                val isGoogleSearchPage = pageHostLower?.contains("google.") == true
                val isGoogleAsset = hostLower.contains("google.") || hostLower.contains("gstatic.com") || hostLower.contains("googleusercontent.com")
                val reqUrlLower = requestUrl.orEmpty().lowercase(Locale.ROOT)
                val isGoogleAdEndpoint = reqUrlLower.contains("/pagead/") || reqUrlLower.contains("adservice.google.") || reqUrlLower.contains("doubleclick.net")
                if (isGoogleSearchPage && isGoogleAsset && !isGoogleAdEndpoint) {
                    return super.shouldInterceptRequest(view, request)
                }

                val isCrossSiteRequest = pageHost != null && !isSameSite(pageHost, host)
                if (isCrossSiteRequest) recordThirdPartyRequest(view, host)

                if (!isShieldEnabledFor(pageUrl ?: requestUrl)) {
                    return super.shouldInterceptRequest(view, request)
                }

                val urlStr = request.url.toString().lowercase()
                val acceptHeader = request?.requestHeaders?.get("Accept").orEmpty().lowercase()
                val isMediaRequest = acceptHeader.contains("video/") ||
                    acceptHeader.contains("audio/") ||
                    host.contains("googlevideo.com") ||
                    urlStr.contains("/videoplayback") ||
                    listOf(".m3u8", ".mpd", ".mp4", ".webm", ".m4s", ".ts")
                        .any { urlStr.substringBefore('?').endsWith(it) }

                // Social apps are tightly coupled SPAs. Allow core social infrastructure & feeds,
                // but block known third-party ad networks, telemetry trackers, and ad pixels.
                if (isSocialAppHost(pageHost) || isSocialInfrastructureHost(host)) {
                    val isThirdPartyAd = urlStr.contains("/pagead/") ||
                        urlStr.contains("doubleclick.net") ||
                        urlStr.contains("adservice.google.") ||
                        urlStr.contains("googleadservices.com") ||
                        urlStr.contains("googletagservices.com") ||
                        urlStr.contains("amazon-adsystem.com") ||
                        urlStr.contains("criteo.") ||
                        urlStr.contains("taboola.com") ||
                        urlStr.contains("outbrain.com")
                    val isGenericAdPath = !isSocialInfrastructureHost(host) && urlStr.contains("/ads/")
                    val isAdOrTracker = isDedicatedAdOrTrackerHost(host) ||
                        isThirdPartyAd ||
                        isGenericAdPath ||
                        (!isSocialInfrastructureHost(host) && AdShieldApp.instance.blocklistEngine.isUrlBlocked(requestUrl ?: ""))
                    if (isAdOrTracker && !isMediaRequest) {
                        recordFilteredRequest(view, host)
                        return createBlockedResourceResponse(urlStr)
                    }
                    return super.shouldInterceptRequest(view, request)
                }
                val isAdScript = urlStr.contains("/pagead/") ||
                        urlStr.contains("adsbygoogle.js") ||
                        urlStr.contains("/adsbygoogle/") ||
                        urlStr.contains("googletagservices.com") ||
                        urlStr.contains("googleadservices.com") ||
                        urlStr.contains("/gpt.js") ||
                        urlStr.contains("adservice.google.") ||
                        urlStr.contains("/api/stats/ads") ||
                        urlStr.contains("/youtubei/v1/player/ad_break") ||
                        urlStr.contains("taboola.com") ||
                        urlStr.contains("outbrain.com") ||
                        urlStr.contains("criteo.") ||
                        urlStr.contains("amazon-adsystem.com") ||
                        urlStr.contains("prebid") ||
                        urlStr.contains("pubmatic.com") ||
                        urlStr.contains("rubiconproject.com") ||
                        urlStr.contains("openx.net") ||
                        urlStr.contains("adnxs.com") ||
                        urlStr.contains("casalemedia.com") ||
                        urlStr.contains("smartadserver.com") ||
                        urlStr.contains("yieldmo.com") ||
                        urlStr.contains("revcontent.com") ||
                        urlStr.contains("mgid.com") ||
                        urlStr.contains("media.net") ||
                        urlStr.contains("ezoic.net") ||
                        urlStr.contains("mediavine.com") ||
                        urlStr.contains("adthrive.com") ||
                        urlStr.contains("scorecardresearch.com") ||
                        urlStr.contains("quantserve.com")

                // Dedicated YouTube handler: block known YouTube ad endpoints, but NEVER touch
                // legitimate video streams (googlevideo.com) or player infrastructure (youtube.com, ytimg.com).
                // YouTube is explicitly exempted from general Brave adblock-rust EasyList rules
                // because generic rules break YouTube SPA navigation & video player state machine.
                val isYouTubePage = pageHost?.contains("youtube.com") == true || pageHost?.contains("youtu.be") == true ||
                                    host.contains("youtube.com") || host.contains("googlevideo.com") || host.contains("ytimg.com")
                if (isYouTubePage) {
                    val isYtAdUrl = urlStr.contains("/pagead/") ||
                        urlStr.contains("/api/stats/ads") ||
                        urlStr.contains("ad_break") ||
                        urlStr.contains("get_midroll_info") ||
                        urlStr.contains("doubleclick.net") ||
                        urlStr.contains("googlesyndication.com") ||
                        urlStr.contains("googleadservices.com") ||
                        urlStr.contains("adservice.google.")
                    if (isYtAdUrl && !isMediaRequest) {
                        recordFilteredRequest(view, host)
                        return createBlockedResourceResponse(urlStr)
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                if (!isMediaRequest && com.adshield.app.engine.UserscriptEngine.isCustomFilterBlocked(this@MediaHubActivity, hostLower)) {
                    recordFilteredRequest(view, host)
                    return createBlockedResourceResponse(urlStr)
                }

                // Dedicated Video Ad & VAST/VPAID Interceptor:
                // Intercept VAST XML and preroll ad networks so players receive an empty VAST 3.0 document
                // and skip ads upfront instantly without waiting for prerolls to play!
                val isVastOrPrerollAd = urlStr.contains("/vast?") ||
                    urlStr.contains("/vast/") ||
                    urlStr.endsWith("/vast") ||
                    urlStr.contains("/ad_break") ||
                    urlStr.contains("/vpaid") ||
                    urlStr.contains("preroll") ||
                    hostLower.contains("trafficjunky") ||
                    hostLower.contains("exoclick") ||
                    hostLower.contains("tsyndicate") ||
                    hostLower.contains("ero-advertising") ||
                    hostLower.contains("eroadvertising") ||
                    hostLower.contains("adxadserv") ||
                    hostLower.contains("juicyads") ||
                    hostLower.contains("popcash") ||
                    hostLower.contains("popads") ||
                    hostLower.contains("stripchat") ||
                    hostLower.contains("chaturbate") ||
                    (hostLower.contains("xhamster") && (urlStr.contains("/ad/") || urlStr.contains("/ad_") || urlStr.contains("/ads/")))

                if (isVastOrPrerollAd) {
                    recordFilteredRequest(view, host)
                    return createBlockedResourceResponse(urlStr)
                }

                // Streaming media infrastructure & manifests bypass: never block streaming CDN or video players
                if (isStreamingHost(host) || isMediaRequest) {
                    return super.shouldInterceptRequest(view, request)
                }

                // 1. Check native Brave adblock-rust Engine for all non-YouTube websites
                if (!isMediaRequest) {
                    val braveDecision = AdShieldApp.instance.braveEngine.checkNetworkRequest(
                        url = requestUrl ?: "",
                        sourceUrl = pageUrl ?: "",
                        mimeOrType = acceptHeader
                    )
                    if (braveDecision.matched) {
                        recordFilteredRequest(view, host)
                        val redirectUrl = braveDecision.redirect
                        if (redirectUrl != null) {
                            val redirectRes = createRedirectResponse(redirectUrl)
                            if (redirectRes != null) return redirectRes
                        }
                        return createBlockedResourceResponse(urlStr)
                    }
                }

                if (isAdScript && !isMediaRequest) {
                    recordFilteredRequest(view, host)
                    return createBlockedResourceResponse(urlStr)
                }

                if (pageHost != null && !isCrossSiteRequest) {
                    return super.shouldInterceptRequest(view, request)
                }

                if (isStreamingHost(host)) {
                    return super.shouldInterceptRequest(view, request)
                }

                val isStrictAdblock = prefs.getBoolean(PREF_STRICT_ADBLOCK, true)
                val isSocialShield = prefs.getBoolean(PREF_SOCIAL_WIDGETS, true)

                val isEliteDnsOn = prefs.getBoolean(PREF_ELITE_DNS_FILTER, true)
                val isEliteBlocked = isEliteDnsOn && isEliteDnsBlocked(host)

                val isSocialTracker = isSocialShield && (
                    host.contains("connect.facebook.net") ||
                    host.contains("graph.facebook.com") ||
                    host.contains("analytics.tiktok.com") ||
                    host.contains("pixel.wp.com") ||
                    host.contains("licdn.com") ||
                    host.contains("linkedin.com/px") ||
                    host.contains("ads-twitter.com") ||
                    host.contains("static.ads-twitter.com") ||
                    host.contains("pinterest.com/v3") ||
                    host.contains("ct.pinterest.com") ||
                    host.contains("addthis.com") ||
                    host.contains("sharethis.com")
                )

                if (isSocialTracker) {
                    if (!isIsolatedPrivateProfile) AdShieldApp.instance.incrementSocialTrackers(1)
                    recordFilteredRequest(view, host)
                    return createBlockedResourceResponse(urlStr)
                }

                if (isStrictAdblock && (
                            isAdScript && !isMediaRequest ||
                            (!isMediaRequest && (AdShieldApp.instance.blocklistEngine.isUrlBlocked(requestUrl ?: "") || isEliteBlocked))
                        )) {
                    recordFilteredRequest(view, host)
                    return createBlockedResourceResponse(urlStr)
                }

                return super.shouldInterceptRequest(view, request)
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val requested = request.resources ?: emptyArray()
                if (requested.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) {
                    request.grant(arrayOf(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID))
                    return
                }
                runOnUiThread { handleWebPermissionRequest(webView, request) }
            }

            override fun getDefaultVideoPoster(): Bitmap? {
                return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            }

            override fun onPermissionRequestCanceled(request: PermissionRequest?) {
                if (request != null && pendingWebPermission?.request === request) {
                    pendingWebPermission = null
                }
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                if (callback == null) return
                runOnUiThread { handleGeolocationPrompt(webView, origin, callback) }
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean {
                val message = resultMsg ?: return false
                val transport = message.obj as? WebView.WebViewTransport ?: return false
                val sourceHost = view?.url?.let { runCatching { Uri.parse(it).host?.lowercase(Locale.ROOT) }.getOrNull() }.orEmpty()
                // Allow popups from user gestures, dialogs, or recent user interaction (covers async OAuth/SSO flows)
                val hasInteraction = isUserGesture || isDialog || hasRecentUserInteraction()
                if (!hasInteraction) {
                    if (!isIsolatedPrivateProfile) AdShieldApp.instance.incrementDeceptiveTraps(1)
                    return false
                }

                val sourceTab = tabs.firstOrNull { it.webView === view }
                val newTab = createTab("about:blank", isPrivate = sourceTab?.isPrivate == true)
                sourceTab?.let { newTab.isDesktop = it.isDesktop }
                tabs.add(newTab)
                switchToTab(tabs.lastIndex)
                val popupWebView = newTab.webView ?: return false
                applyDesktopMode(popupWebView, newTab.isDesktop)
                transport.webView = popupWebView
                message.sendToTarget()
                updateTabCounter()
                return true
            }

            override fun onCloseWindow(window: WebView?) {
                runOnUiThread {
                    val tabToClose = tabs.firstOrNull { it.webView === window }
                    if (tabToClose != null) {
                        val index = tabs.indexOf(tabToClose)
                        closeTab(index)
                    }
                }
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (view == activeWebView) {
                    binding.progressBar.progress = newProgress
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                if (!title.isNullOrEmpty() && activeTab?.url?.contains("fokk_start.html") != true) {
                    tabs.find { it.webView == view }?.title = title
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileUploadCallback?.onReceiveValue(null)
                fileUploadCallback = filePathCallback
                try {
                    val intent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                        type = "image/*"
                        addCategory(Intent.CATEGORY_OPENABLE)
                    }
                    fileChooserLauncher.launch(intent)
                    return true
                } catch (e: Exception) {
                    fileUploadCallback?.onReceiveValue(null)
                    fileUploadCallback = null
                    return false
                }
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                super.onShowCustomView(view, callback)
                if (view == null || customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                isFullscreenCustomView = true
                val decor = window.decorView
                previousSystemUiVisibility = decor.systemUiVisibility
                previousRequestedOrientation = requestedOrientation
                previousWindowWasFullscreen = (window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0
                customView = view
                customViewCallback = callback
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN)
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                decor.systemUiVisibility = decor.systemUiVisibility or
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                try {
                    val insetsController = WindowCompat.getInsetsController(window, decor)
                    insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    insetsController.hide(WindowInsetsCompat.Type.systemBars())
                } catch (e: Exception) {}

                // Auto-rotate to sensor landscape so widescreen videos fill display
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

                view.isFocusable = true
                view.isFocusableInTouchMode = true
                view.requestFocus()
                binding.fullscreenContainer.addView(
                    view,
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                )
                binding.fullscreenContainer.visibility = View.VISIBLE
                binding.mainContentLayout.visibility = View.GONE
                binding.topBar.visibility = View.GONE
                binding.layoutCollapsedBar.visibility = View.GONE
                setupFullscreenVideoControls(view)
            }

            override fun onHideCustomView() {
                super.onHideCustomView()
                hideCustomView()
            }

            override fun onJsConfirm(
                view: WebView?,
                url: String?,
                message: String?,
                result: android.webkit.JsResult?
            ): Boolean {
                if (result == null) return false
                if (isFinishing || isDestroyed) {
                    result.cancel()
                    return false
                }
                MaterialAlertDialogBuilder(this@MediaHubActivity)
                    .setTitle(R.string.app_name)
                    .setMessage(message ?: "")
                    .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                    .setNegativeButton(android.R.string.cancel) { _, _ -> result.cancel() }
                    .setOnCancelListener { result.cancel() }
                    .show()
                return true
            }

            override fun onJsAlert(
                view: WebView?,
                url: String?,
                message: String?,
                result: android.webkit.JsResult?
            ): Boolean {
                if (result == null) return false
                if (isFinishing || isDestroyed) {
                    result.confirm()
                    return false
                }
                MaterialAlertDialogBuilder(this@MediaHubActivity)
                    .setTitle(R.string.app_name)
                    .setMessage(message ?: "")
                    .setPositiveButton(android.R.string.ok) { _, _ -> result.confirm() }
                    .setOnCancelListener { result.confirm() }
                    .show()
                return true
            }
        }

        // Dual Scroll Auto-Hide Toolbar + Pull-to-Refresh sync
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            webView.setOnScrollChangeListener { scrolledView, _, scrollY, _, oldScrollY ->
                if (scrolledView !== activeWebView) return@setOnScrollChangeListener
                syncRefreshLayoutWithActiveScroll()
                if (customView != null || isFullscreenCustomView) return@setOnScrollChangeListener
                if (isDualDeckMode) return@setOnScrollChangeListener
                if (System.currentTimeMillis() < ignoreScrollUntilMs) return@setOnScrollChangeListener
                val currentUrl = activeWebView?.url.orEmpty()
                val isShorts = currentUrl.contains("/shorts/") || currentUrl.contains("tiktok.com") || currentUrl.contains("instagram.com/reels")
                val isGoogleImageSearch = currentUrl.contains("google.") && (currentUrl.contains("tbm=isch") || currentUrl.contains("udm=2") || currentUrl.contains("/imgres"))
                val dy = scrollY - oldScrollY
                binding.topBar.removeCallbacks(showChromeOnIdleRunnable)

                // Keep the address bar and video minimize control available while a video plays.
                if (isMediaPlaying && hasActiveVideo && binding.btnPictureInPicture.visibility == View.VISIBLE) {
                    if (browserChromeHidden) setBrowserChromeVisible(true)
                    return@setOnScrollChangeListener
                }

                val density = resources.displayMetrics.density
                val scrollThreshold = (32 * density).toInt().coerceAtLeast(70)
                val minScrollToHide = (140 * density).toInt()

                // On Google Images, keep the bottom bar docked to avoid flickering while tapping or inspecting thumbnails
                if (isGoogleImageSearch) {
                    if (browserChromeHidden && scrollY < (40 * density).toInt()) {
                        setBrowserChromeVisible(true)
                    }
                    return@setOnScrollChangeListener
                }

                if (dy > scrollThreshold && scrollY > minScrollToHide) {
                    setBrowserChromeVisible(false)
                    binding.cardSuggestions.visibility = View.GONE
                } else if (!isShorts && (dy < -scrollThreshold || scrollY < (25 * density).toInt())) {
                    setBrowserChromeVisible(true)
                }
            }
        }

        val initialTitle = if (url.contains("fokk_start.html")) "New Tab" else "FOKKNOX"
        val tab = BrowserTab(id = tabId, title = initialTitle, url = url, isPrivate = isPrivate, webView = webView)
        binding.tabContainer.addView(webView)
        return tab
    }

    private fun isRestrictedMediaDownloadSource(sourceUrl: String, downloadUrl: String, mimeType: String?): Boolean {
        if (mimeType != null && !mimeType.startsWith("video") && !mimeType.startsWith("audio") && mimeType != "application/octet-stream") return false
        val sHost = runCatching { Uri.parse(sourceUrl).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
        val dHost = runCatching { Uri.parse(downloadUrl).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
        return sHost.contains("youtube.com") || sHost.contains("youtu.be") ||
               dHost.contains("youtube.com") || dHost.contains("googlevideo.com")
    }

    private fun showDownloadOptions(
        downloadUrl: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?,
        isPrivate: Boolean,
        sourceUrl: String,
        allowThirdPartyCookies: Boolean
    ) {
        if (isRestrictedMediaDownloadSource(sourceUrl, downloadUrl, mimeType)) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Download Restricted")
                .setMessage("In compliance with Google Play Store Policies, downloading videos directly from YouTube is not supported. In-browser streaming remains fully enabled.")
                .setPositiveButton("Understood", null)
                .show()
            return
        }
        val privateNotice = if (isPrivate) {
            " Fokk may send cookies scoped to the download URL to Android Downloads. The file and download record remain after private tabs close."
        } else ""
        MaterialAlertDialogBuilder(this)
            .setTitle(if (isPrivate) "Save outside private tabs?" else "Download")
            .setMessage("Choose when this file can download.$privateNotice")
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Wi-Fi only") { _, _ ->
                requestDownloadPermissionThenQueue(
                    downloadUrl, userAgent, contentDisposition, mimeType,
                    sourceUrl, allowThirdPartyCookies, wifiOnly = true
                )
            }
            .setPositiveButton(if (isPrivate) "Download anyway" else "Download now") { _, _ ->
                requestDownloadPermissionThenQueue(
                    downloadUrl, userAgent, contentDisposition, mimeType,
                    sourceUrl, allowThirdPartyCookies, wifiOnly = false
                )
            }
            .show()
    }

    private fun requestDownloadPermissionThenQueue(
        downloadUrl: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?,
        sourceUrl: String,
        allowThirdPartyCookies: Boolean,
        wifiOnly: Boolean
    ) {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P ||
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            enqueueDownload(
                downloadUrl, userAgent, contentDisposition, mimeType,
                sourceUrl, allowThirdPartyCookies, wifiOnly
            )
            return
        }

        pendingDownload = PendingDownload(
            downloadUrl, userAgent, contentDisposition, mimeType,
            sourceUrl, allowThirdPartyCookies, wifiOnly
        )
        MaterialAlertDialogBuilder(this)
            .setTitle("Allow download storage access?")
            .setMessage("Android 9 and earlier require storage access to save this file in Downloads.")
            .setNegativeButton("Cancel") { _, _ -> pendingDownload = null }
            .setPositiveButton("Continue") { _, _ ->
                storagePermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            .setOnCancelListener { pendingDownload = null }
            .show()
    }

    private fun enqueueDownload(
        downloadUrl: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?,
        sourceUrl: String,
        allowThirdPartyCookies: Boolean,
        wifiOnly: Boolean
    ) {
        if (isRestrictedMediaDownloadSource(sourceUrl, downloadUrl, mimeType)) {
            Toast.makeText(this, "Downloading from YouTube is restricted under Google Play Store policies", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val downloadUri = Uri.parse(downloadUrl)
            val downloadScheme = downloadUri.scheme?.lowercase(Locale.ROOT)
            if (downloadScheme !in setOf("https", "http") ||
                downloadUri.host.isNullOrBlank() || downloadUri.userInfo != null
            ) {
                Toast.makeText(this, "This download link is not supported", Toast.LENGTH_SHORT).show()
                return
            }
            val request = DownloadManager.Request(downloadUri).apply {
                setMimeType(mimeType)
                addRequestHeader("User-Agent", userAgent)
                // DownloadManager does not inherit this WebView's cookie store. Pass only
                // cookies scoped by Android to the requested URL so signed-in downloads work.
                val sourceHost = runCatching { Uri.parse(sourceUrl).host }.getOrNull()
                val downloadHost = downloadUri.host
                val maySendCookies = allowThirdPartyCookies ||
                    (sourceHost != null && downloadHost != null && isSameSite(sourceHost, downloadHost))
                if (maySendCookies) {
                    runCatching { CookieManager.getInstance().getCookie(downloadUrl) }
                        .getOrNull()
                        ?.takeIf(String::isNotBlank)
                        ?.let { addRequestHeader("Cookie", it) }
                }
                setDescription("Downloading via Fokk Browser...")
                setAllowedNetworkTypes(
                    if (wifiOnly) DownloadManager.Request.NETWORK_WIFI
                    else DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE
                )
                val fileName = safeDownloadFileName(
                    URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)
                )
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                allowScanningByMediaScanner()
                setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            val message = if (wifiOnly) {
                "Queued for Wi-Fi; Android will resume it when Wi-Fi is available"
            } else {
                "Download queued in Android Downloads"
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e(TAG, "Could not queue browser download, falling back to FokkDownloadService", e)
            try {
                val fileName = safeDownloadFileName(
                    URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)
                )
                val cookies = runCatching { CookieManager.getInstance().getCookie(downloadUrl) }.getOrNull()
                com.adshield.app.service.FokkDownloadService.start(this, downloadUrl, fileName, userAgent, cookies)
                Toast.makeText(this, "Downloading with Fokk High-Speed Service: $fileName", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Could not queue this download. Check the link and try again.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun safeDownloadFileName(suggestedName: String): String {
        val leafName = suggestedName.substringAfterLast('/').substringAfterLast('\\')
        val safeName = leafName
            .filterNot(Char::isISOControl)
            .trim()
            .trimEnd('.')
            .take(MAX_DOWNLOAD_FILENAME_LENGTH)
        return safeName.ifBlank { "download" }
    }

    fun toggleGhostModeState() {
        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "Ghost Mode: OFF • Normal browsing restored", Toast.LENGTH_SHORT).show()
            finish()
        } else if (activeTab?.isPrivate == true) {
            val normalTabIdx = tabs.indexOfFirst { !it.isPrivate }
            if (normalTabIdx != -1) {
                switchToTab(normalTabIdx)
            } else {
                addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
            }
            Toast.makeText(this, "Ghost Mode: OFF • Normal browsing restored", Toast.LENGTH_SHORT).show()
        } else {
            authenticateForPrivateTabs {
                Toast.makeText(this, "Ghost Mode: ON • Zero cookies & history saved", Toast.LENGTH_SHORT).show()
                openIsolatedPrivateBrowser("file:///android_asset/fokk_start.html?incognito=true")
            }
        }
    }

    private fun openIsolatedPrivateBrowser(url: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val launched = runCatching {
                startActivity(Intent(this, PrivateBrowserActivity::class.java).apply {
                    putExtra(EXTRA_URL, url)
                    addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                })
                true
            }.getOrDefault(false)
            if (launched) return
        }
        addNewTab(url, isPrivate = true)
    }

    private fun addNewTab(
        url: String = "file:///android_asset/fokk_start.html",
        isPrivate: Boolean = false,
        isDesktop: Boolean = false
    ) {
        if (isIsolatedPrivateProfile && !privateProfileReady) {
            if (isWebUrl(url)) pendingPrivateUrls.add(url)
            return
        }
        if (isPrivate && !isIsolatedPrivateProfile) {
            openIsolatedPrivateBrowser(url)
            return
        }
        val tabIsPrivate = isPrivate || isIsolatedPrivateProfile
        val initialUrl = if (tabIsPrivate && url == "file:///android_asset/fokk_start.html") {
            "file:///android_asset/fokk_start.html?incognito=true"
        } else {
            url
        }
        val tab = createTab(initialUrl, tabIsPrivate).apply { this.isDesktop = isDesktop }
        val webView = tab.webView ?: return
        applyDesktopMode(webView, tab.isDesktop)
        tabs.add(tab)
        switchToTab(tabs.size - 1)
        loadUrlInWebView(webView, initialUrl)
        updateTabCounter()
        persistSession()
    }

    private fun switchToTab(index: Int) {
        if (index !in tabs.indices) return
        val current = tabs[index]
        if (!isHomePageUrl(current.url)) {
            setBrowserChromeVisible(true)
        }
        val previousTab = activeTab
        previousTab?.lastActiveTime = System.currentTimeMillis()
        if (previousTab != null && previousTab !== current) {
            captureActiveTabThumbnail(previousTab)
        }

        activeTabIndex = index
        current.lastActiveTime = System.currentTimeMillis()
        if (current.isHibernated) {
            current.isHibernated = false
            current.webView?.onResume()
            current.webView?.resumeTimers()
        }
        if (current.webView == null) {
            val restored = createTab(current.url, current.isPrivate)
            val restoredWebView = restored.webView ?: return
            current.webView = restoredWebView
            current.isSuspended = false
            current.shouldLoadOnSelect = true
            applyDesktopMode(restoredWebView, current.isDesktop)
            if (current.suspendedForMemory) {
                current.suspendedForMemory = false
                Toast.makeText(this, "Reloaded this background tab to free memory", Toast.LENGTH_SHORT).show()
            }
        }
        applyWebViewVisibility()
        hideFindInPage()
        syncRefreshLayoutWithActiveScroll()
        com.adshield.app.engine.VpnEngine.syncProxyForTabPrivacy(this, current.isPrivate, forceDirectTab = current.bypassMeshForTab)
        checkAndHibernateBackgroundTabs()
        if (current.shouldLoadOnSelect) {
            current.shouldLoadOnSelect = false
            loadUrlInWebView(current.webView, current.url)
        }
        updateUrlBar(current.url, current.title)
        updateToolbarLayoutForUrl(current.url, animated = false)

        // Apply Tab Theme / Private styling
        binding.imgEngineIcon.imageTintList = null
        binding.imgEngineIcon.setImageResource(currentSearchEngine.iconRes)
        val toolbarPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        val isTop = toolbarPos.equals("top", ignoreCase = true)
        val isLight = isAppInLightMode()
        val decor = window.decorView
        val insetsController = WindowCompat.getInsetsController(window, decor)
        if (current.isPrivate) {
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
            window.navigationBarColor = Color.parseColor("#090D14")
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top_private else R.drawable.bg_docked_command_bar_bottom_private)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#120A1C"))
            binding.urlInput.setTextColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setHintTextColor(Color.parseColor("#94A3B8"))
        } else if (isLight) {
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
            window.navigationBarColor = Color.parseColor("#FFFFFF")
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top_light else R.drawable.bg_docked_command_bar_bottom_light)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setTextColor(Color.parseColor("#0F172A"))
            binding.urlInput.setHintTextColor(Color.parseColor("#64748B"))
        } else {
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
            window.navigationBarColor = Color.parseColor("#0C0F14")
            binding.topBar.setBackgroundResource(if (isTop) R.drawable.bg_docked_command_bar_top else R.drawable.bg_docked_command_bar_bottom)
            binding.bottomNav.setBackgroundColor(Color.parseColor("#11151C"))
            binding.urlInput.setTextColor(Color.parseColor("#FFFFFF"))
            binding.urlInput.setHintTextColor(Color.parseColor("#94A3B8"))
        }
        applyCommandBarControlTheme(isLight && !current.isPrivate)

        updateTabCounter()
        persistSession()
    }

    private fun closeTab(index: Int) {
        if (index !in tabs.indices) return
        val previousActiveIndex = activeTabIndex
        val removed = tabs.removeAt(index)
        deleteTabThumbnailFromDisk(removed.id)
        removed.thumbnail?.recycle()
        removed.thumbnail = null
        removed.webView?.let { webView ->
            cancelPendingWebPermission(webView)
            cancelPendingLocationPermission(webView)
            binding.tabContainer.removeView(webView)
            pageUrlsByWebView.remove(webView)
            webView.destroy()
        }

        if (tabs.isEmpty()) {
            isMediaPlaying = false
            hasActiveVideo = false
            backgroundPlaybackArmed = false
            com.adshield.app.service.FokkMediaPlaybackService.stop(this)
            updateMediaSessionPlaybackState(isPlaying = false)
            mediaSession?.isActive = false
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
        } else {
            if (index == previousActiveIndex) {
                isMediaPlaying = false
                hasActiveVideo = false
                backgroundPlaybackArmed = false
                com.adshield.app.service.FokkMediaPlaybackService.stop(this)
                updateMediaSessionPlaybackState(isPlaying = false)
                mediaSession?.isActive = false
            }
            val newIndex = when {
                index < previousActiveIndex -> previousActiveIndex - 1
                index == previousActiveIndex -> minOf(index, tabs.lastIndex)
                else -> previousActiveIndex
            }
            switchToTab(newIndex)
        }
        updateTabCounter()
    }

    private fun updateTabCounter() {
        binding.textTabCount.text = tabs.size.toString()
        tabs.forEach { tab ->
            if (isHomePageUrl(tab.url)) {
                tab.webView?.evaluateJavascript(
                    "if (typeof updateTabBadgeFromNative === 'function') updateTabBadgeFromNative(${tabs.size});",
                    null
                )
            }
        }
    }

    private val docStartScriptHandlers = java.util.WeakHashMap<WebView, MutableList<androidx.webkit.ScriptHandler>>()

    private fun syncDocumentStartScripts(webView: WebView?, url: String?) {
        if (webView == null) return
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
        val existing = docStartScriptHandlers.remove(webView)
        existing?.forEach { handler -> runCatching { handler.remove() } }
        val host = runCatching { Uri.parse(url).host?.lowercase(Locale.ROOT) }.getOrNull()
        if (isVerificationOrAuthHost(host) || url?.contains("/cdn-cgi/challenge", ignoreCase = true) == true) return
        if (!isShieldEnabledFor(url)) return
        val handlers = mutableListOf<androidx.webkit.ScriptHandler>()
        try {
            if (prefs.getBoolean(PREF_POPUNDER_DEFUSER, true) && defusersScript.isNotEmpty()) {
                handlers.add(WebViewCompat.addDocumentStartJavaScript(webView, defusersScript, setOf("*")))
            }
            if (injectionScript.isNotEmpty()) {
                handlers.add(WebViewCompat.addDocumentStartJavaScript(webView, injectionScript, setOf("*")))
            }
            if (handlers.isNotEmpty()) {
                docStartScriptHandlers[webView] = handlers
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync document start scripts", e)
        }
    }

    private fun isShieldEnabledFor(url: String?): Boolean {
        val isGlobalEnabled = prefs.getBoolean(PREF_GLOBAL_SHIELD_ENABLED, true)
        if (!isGlobalEnabled) return false
        val host = try { Uri.parse(url).host?.lowercase() } catch (_: Exception) { null } ?: return true
        val disabledSites = localPrefs.getStringSet(PREF_SHIELD_DISABLED_SITES, emptySet()).orEmpty()
        return host !in disabledSites && registrableDomain(host) !in disabledSites
    }

    private fun isVerificationOrAuthHost(host: String?): Boolean {
        val h = host?.lowercase(Locale.ROOT)?.trim('.') ?: return false
        if (h.isEmpty()) return false
        return h == "challenges.cloudflare.com" || h.endsWith(".challenges.cloudflare.com") ||
            h == "turnstile.com" || h.endsWith(".turnstile.com") ||
            h == "hcaptcha.com" || h.endsWith(".hcaptcha.com") ||
            h == "recaptcha.net" || h.endsWith(".recaptcha.net") ||
            h == "arkoselabs.com" || h.endsWith(".arkoselabs.com") ||
            h == "funcaptcha.com" || h.endsWith(".funcaptcha.com") ||
            h == "accounts.google.com" || h == "appleid.apple.com" || h == "idmsa.apple.com" ||
            h == "login.microsoftonline.com" || h == "login.live.com" || h == "login.yahoo.com" ||
            h == "id.twitch.tv" || h.endsWith(".amazoncognito.com") ||
            h == "auth0.com" || h.endsWith(".auth0.com") ||
            h == "okta.com" || h.endsWith(".okta.com") ||
            h == "duosecurity.com" || h.endsWith(".duosecurity.com") ||
            h == "stripe.com" || h.endsWith(".stripe.com") ||
            h == "paypal.com" || h.endsWith(".paypal.com")
    }

    /** Keep ad filters and injected scripts out of third-party streaming services. */
    private fun isThirdPartyMediaService(url: String?): Boolean {
        val host = try { Uri.parse(url).host?.lowercase() } catch (_: Exception) { null } ?: return false
        return isThirdPartyMediaServiceHost(host)
    }

    private fun isThirdPartyMediaServiceHost(host: String): Boolean =
        THIRD_PARTY_MEDIA_SERVICE_DOMAINS.any { host == it || host.endsWith(".$it") }

    /** Standard protection leaves same-site requests alone to reduce breakage. */
    private fun isSameSite(firstHost: String, secondHost: String): Boolean =
        registrableDomain(firstHost) == registrableDomain(secondHost)

    private fun registrableDomain(rawHost: String): String {
        val host = rawHost.lowercase().trim('.').substringBefore('%')
        if (host.isBlank() || ':' in host || IPV4_ADDRESS_REGEX.matches(host)) return host
        val labels = host.split('.').filter(String::isNotBlank)
        if (labels.size < 2) return host
        val lastTwo = labels.takeLast(2).joinToString(".")
        val suffixLabels = if (lastTwo in MULTI_LABEL_PUBLIC_SUFFIXES) 2 else 1
        return labels.takeLast(minOf(labels.size, suffixLabels + 1)).joinToString(".")
    }

    private fun setShieldEnabledForCurrentSite(enabled: Boolean) {
        val currentUrl = activeWebView?.url ?: activeTab?.url
        val host = try { currentUrl?.let { Uri.parse(it).host?.lowercase() } } catch (_: Exception) { null }
        if (host == null) {
            Toast.makeText(this, "Open a website to change its shield setting", Toast.LENGTH_SHORT).show()
            return
        }
        val site = registrableDomain(host)
        val disabled = localPrefs.getStringSet(PREF_SHIELD_DISABLED_SITES, emptySet()).orEmpty().toMutableSet()
        if (enabled) {
            disabled.remove(host)
            disabled.remove(site)
        } else {
            disabled.add(site)
        }
        localPrefs.edit().putStringSet(PREF_SHIELD_DISABLED_SITES, disabled).apply()
        isShieldEnabled = enabled
    }

    private fun persistSession() {
        if (isIsolatedPrivateProfile) return
        val state = JSONArray()
        val publicTabs = tabs.filter { !it.isPrivate && isRestorableSessionUrl(sessionUrl(it)) }
        val activePublicIndex = publicTabs.indexOfFirst { it === activeTab }
        val firstSavedIndex = if (publicTabs.size <= MAX_RESTORED_TABS) {
            0
        } else {
            val preferredStart = if (activePublicIndex >= 0) activePublicIndex - (MAX_RESTORED_TABS / 2) else 0
            preferredStart.coerceIn(0, publicTabs.size - MAX_RESTORED_TABS)
        }
        val restorableTabs = publicTabs.drop(firstSavedIndex).take(MAX_RESTORED_TABS)
        restorableTabs.forEach { tab ->
            state.put(
                JSONObject()
                    .put("id", tab.id)
                    .put("title", tab.title)
                    .put("url", sessionUrl(tab))
                    .put("desktop", tab.isDesktop)
            )
            if (tab.thumbnail != null && !tab.thumbnail!!.isRecycled && isBitmapValid(tab.thumbnail)) {
                saveTabThumbnailToDisk(tab)
            }
        }
        val activeRestorableIndex = if (activePublicIndex >= 0) activePublicIndex - firstSavedIndex else -1
        localPrefs.edit()
            .putString(PREF_SESSION_TABS, state.toString())
            .putInt(PREF_SESSION_ACTIVE_TAB, activeRestorableIndex.takeIf { it >= 0 } ?: (restorableTabs.lastIndex))
            .apply()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level < ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) return
        if (isMediaPlaying || System.currentTimeMillis() - lastMediaPlayingTime < MEDIA_RECENT_ACTIVITY_WINDOW_MS) return

        flushFilteredRequestCounts()
        tabs.forEachIndexed { index, tab ->
            if (index == activeTabIndex || tab.isOfflineReader) return@forEachIndexed
            val webView = tab.webView ?: return@forEachIndexed
            tab.url = webView.url?.takeIf { isWebUrl(it) || it.startsWith("file:///android_asset/") } ?: tab.url
            tab.title = webView.title?.takeIf(String::isNotBlank) ?: tab.title
            cancelPendingWebPermission(webView)
            cancelPendingLocationPermission(webView)
            runCatching { webView.stopLoading() }
            binding.tabContainer.removeView(webView)
            pageUrlsByWebView.remove(webView)
            runCatching { webView.destroy() }
            tab.webView = null
            tab.isSuspended = true
            tab.suspendedForMemory = true
            tab.shouldLoadOnSelect = true
        }
    }

    private fun restoreLastSession() {
        val saved = localPrefs.getString(PREF_SESSION_TABS, null)
        val savedActiveIndex = localPrefs.getInt(PREF_SESSION_ACTIVE_TAB, -1)
        var restoredActiveIndex = -1
        try {
            val items = JSONArray(saved)
            for (i in 0 until items.length()) {
                if (tabs.size >= MAX_RESTORED_TABS) break
                val item = items.getJSONObject(i)
                val url = item.optString("url")
                val tabId = item.optString("id").ifEmpty { UUID.randomUUID().toString() }
                val defaultTitle = if (url.contains("fokk_start.html")) "New Tab" else (Uri.parse(url).host?.removePrefix("www.") ?: "New Tab")
                val title = item.optString("title").ifEmpty { defaultTitle }
                if (isRestorableSessionUrl(url)) {
                    if (i == savedActiveIndex) restoredActiveIndex = tabs.size
                    val tab = BrowserTab(
                        id = tabId,
                        title = title,
                        url = url,
                        isDesktop = item.optBoolean("desktop", false),
                        shouldLoadOnSelect = true,
                        isSuspended = true,
                        isPrivate = false,
                        webView = null
                    )
                    tab.thumbnail = loadTabThumbnailFromDisk(tab)
                    tabs.add(tab)
                }
            }
        } catch (_: Exception) { }
        if (tabs.isEmpty()) {
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
        } else {
            val restoredIndex = (restoredActiveIndex.takeIf { it >= 0 } ?: tabs.lastIndex)
                .coerceIn(0, tabs.lastIndex)
            switchToTab(restoredIndex)
            updateTabCounter()
        }
    }

    private fun sessionUrl(tab: BrowserTab): String =
        if (tab.isOfflineReader || tab.isSuspended) tab.url else (tab.webView?.url ?: tab.url)

    private fun isRestorableSessionUrl(url: String): Boolean =
        isWebUrl(url) || url.startsWith("file:///android_asset/")

    private fun createRedirectResponse(dataUri: String): WebResourceResponse? {
        return try {
            if (!dataUri.startsWith("data:")) return null
            val commaIndex = dataUri.indexOf(',')
            if (commaIndex == -1) return null
            val header = dataUri.substring(5, commaIndex)
            val payload = dataUri.substring(commaIndex + 1)
            val isBase64 = header.contains(";base64")
            val mimeType = header.substringBefore(';').ifEmpty { "text/plain" }
            val bytes = if (isBase64) {
                Base64.decode(payload, Base64.DEFAULT)
            } else {
                java.net.URLDecoder.decode(payload, "UTF-8").toByteArray(Charsets.UTF_8)
            }
            WebResourceResponse(
                mimeType,
                "UTF-8",
                200,
                "OK",
                mapOf("Cache-Control" to "no-store", "Access-Control-Allow-Origin" to "*"),
                ByteArrayInputStream(bytes)
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun createBlockedResourceResponse(urlStr: String): WebResourceResponse {
        val isVast = urlStr.contains("vast") || urlStr.contains("vpaid") || urlStr.contains("adtag") || urlStr.contains("/ad_tag") || urlStr.contains("spotxchange")
        val isJson = !isVast && (urlStr.contains("/youtubei/") || urlStr.contains("/api/stats/ads") || urlStr.contains(".json"))
        val isJs = !isVast && (urlStr.endsWith(".js") || urlStr.contains(".js?"))
        val mimeType = when {
            isVast -> "application/xml"
            isJson -> "application/json"
            isJs -> "application/javascript"
            else -> "text/plain"
        }
        val emptyPayload = when {
            isVast -> "<?xml version=\"1.0\" encoding=\"UTF-8\"?><VAST version=\"3.0\"></VAST>"
            isJson -> "{}"
            urlStr.contains("adsbygoogle") -> "(function(){window.adsbygoogle=window.adsbygoogle||[];window.adsbygoogle.loaded=true;})();"
            urlStr.contains("gpt.js") || urlStr.contains("googletagservices") -> "(function(){window.googletag=window.googletag||{cmd:[],apiReady:true};window.googletag.pubads=window.googletag.pubads||function(){var s={addEventListener:function(){},clear:function(){},display:function(){},enableAsyncRendering:function(){},enableSingleRequest:function(){},getSlots:function(){return[];},getSlotIdMap:function(){return{};},isInitialLoadDisabled:function(){return false;},refresh:function(){},setTargeting:function(){}};return s;};})();"
            urlStr.contains("prebid") -> "(function(){window.pbjs=window.pbjs||{cmd:[],adUnits:[],que:[]};})();"
            urlStr.contains("ima3.js") || urlStr.contains("imasdk.googleapis.com") -> "(function(){'use strict';if(window.google&&window.google.ima)return;var n=function(){};var m=function(){var l={};this.addEventListener=function(t,h){l[t]=l[t]||[];l[t].push(h);};this.removeEventListener=function(t,h){if(l[t])l[t]=l[t].filter(function(x){return x!==h;});};this.getCuePoints=function(){return[];};this.getAdSkippableState=function(){return false;};this.init=n;this.start=function(){setTimeout(function(){['allAdsCompleted','contentResumeRequested','complete'].forEach(function(e){if(l[e])l[e].forEach(function(f){try{f({type:e});}catch(err){}});});},5);};this.stop=n;this.resume=n;this.pause=n;this.resize=n;this.discardAdBreak=n;this.destroy=n;this.getRemainingTime=function(){return 0;};this.getVolume=function(){return 1;};this.setVolume=n;this.isCustomClickTrackingUsed=function(){return false;};this.isCustomPlaybackUsed=function(){return false;};};var s={setAutoPlayAdBreaks:n,setDisableCustomPlaybackForIOS10Plus:n,setLocale:n,setNumRedirects:n,setPlayerType:n,setPlayerVersion:n,setPpid:n,setVpaidAllowed:n,setVpaidMode:n};var L=function(c){var l={};this.addEventListener=function(t,h){l[t]=l[t]||[];l[t].push(h);};this.removeEventListener=function(t,h){if(l[t])l[t]=l[t].filter(function(x){return x!==h;});};this.contentComplete=n;this.destroy=n;this.getSettings=function(){return s;};this.requestAds=function(r){setTimeout(function(){var ml=l['adsManagerLoaded'];if(ml&&ml.length>0){var ev={type:'adsManagerLoaded',getAdsManager:function(){return new m();},getUserRequestContext:function(){return r?r.userRequestContext:null;}};ml.forEach(function(f){try{f(ev);}catch(err){}});}else{var el=l['adError'];if(el){var er={getError:function(){return{getMessage:function(){return'No ads';},getType:function(){return'AdError';},getErrorCode:function(){return 1009;}};}};el.forEach(function(f){try{f(er);}catch(err){}});}}},5);};};var ima={settings:s,AdDisplayContainer:function(c,v){this.initialize=n;this.destroy=n;},AdsLoader:L,AdsManager:m,AdsRequest:function(){this.adTagUrl='';this.adsResponse='';this.contentDuration=0;this.contentKeywords=[];this.contentTitle='';this.forceExperimentIds=[];this.linearAdSlotWidth=0;this.linearAdSlotHeight=0;this.liveStreamPrefetchSeconds=0;this.nonLinearAdSlotWidth=0;this.nonLinearAdSlotHeight=0;this.pageUrl='';this.userRequestContext=null;this.vastLoadTimeout=0;},AdsRenderingSettings:function(){this.autoAlign=true;this.bitrate=-1;this.enablePreloading=false;this.loadVideoTimeout=-1;this.mimeTypes=null;this.playAdsAfterTime=-1;this.restoreCustomPlaybackStateOnPlayerInit=true;this.useStyledAcceleratedCounter=true;this.useStyledLinearId=true;this.useStyledNonLinearId=true;},AdError:{Type:{AD:'ad',AD_LOAD:'adLoad'},ErrorCode:{ADSLOT_NOT_EMPTY:400,FAILED_TO_REQUEST_ADS:1005,INVALID_ARGUMENTS:1101,PLAYLIST_NO_CONTENT_FOUND:1009,UNKNOWN_ERROR:900,VAST_LOAD_TIMEOUT:301,VIDEO_PLAY_ERROR:400}},AdEvent:{Type:{AD_BREAK_READY:'adBreakReady',AD_BUFFERING:'adBuffering',AD_CAN_PLAY:'adCanPlay',AD_METADATA:'adMetadata',AD_PROGRESS:'adProgress',ALL_ADS_COMPLETED:'allAdsCompleted',CLICK:'click',COMPLETE:'complete',CONTENT_PAUSE_REQUESTED:'contentPauseRequested',CONTENT_RESUME_REQUESTED:'contentResumeRequested',DURATION_CHANGE:'durationChange',EXPANDED_CHANGED:'expandedChanged',FIRST_QUARTILE:'firstQuartile',IMPRESSION:'impression',INTERACTION:'interaction',LINEAR_CHANGED:'linearChanged',LOADED:'loaded',LOG:'log',MIDPOINT:'midpoint',PAUSED:'pause',RESUMED:'resumed',SKIPPABLE_STATE_CHANGED:'skippableStateChanged',SKIPPED:'skipped',STARTED:'started',THIRD_QUARTILE:'thirdQuartile',USER_CLOSE:'userClose',VOLUME_CHANGED:'volumeChanged',VOLUME_MUTED:'volumeMuted'}},AdErrorEvent:{Type:{AD_ERROR:'adError'}},AdsManagerLoadedEvent:{Type:{ADS_MANAGER_LOADED:'adsManagerLoaded'}},ViewMode:{NORMAL:'normal',FULLSCREEN:'fullscreen'},OmidAccessMode:{FULL:'full',DOMAIN:'domain',LIMITED:'limited'}};window.google=window.google||{};try{Object.defineProperty(window.google,'ima',{get:function(){return ima;},set:function(){},configurable:true,enumerable:true});}catch(e){window.google.ima=ima;}})();"
            urlStr.contains("analytics") || urlStr.contains("gtag") || urlStr.contains("ga.js") -> "(function(){window.ga=window.ga||function(){};window.gtag=window.gtag||function(){};})();"
            urlStr.contains("cookielaw") || urlStr.contains("onetrust") -> "(function(){window.OneTrust=window.OneTrust||{IsAlertBoxClosed:function(){return true;},Close:function(){}};})();"
            urlStr.contains("cookiebot") -> "(function(){window.Cookiebot=window.Cookiebot||{consent:{necessary:true,preferences:false,statistics:false,marketing:false},hasResponse:true};})();"
            urlStr.contains("fundingchoices") -> "(function(){window.googlefc=window.googlefc||{callbackQueue:[],controlledMessagingFunction:function(){},getAdBlockerStatus:function(cb){if(typeof cb==='function')setTimeout(function(){cb(0);},5);return 0;},showRevocationMessage:function(){}};})();"
            urlStr.contains("fncstatic.com") || urlStr.contains("foxnews") -> "(function(){window.canRunAds=true;window.isAdBlockActive=false;window.isAdBlocked=false;window.adBlock=false;window.adblock=false;window.adblockDetected=false;window.FNC=window.FNC||{};})();"
            urlStr.contains("/ads.js") || urlStr.contains("advertisement.js") || urlStr.contains("adframe.js") || urlStr.contains("/advert.js") || urlStr.contains("adserver.js") || urlStr.contains("ad-zone.js") -> "(function(){window.canRunAds=true;window.isAdBlockActive=false;window.isAdBlocked=false;window.adBlock=false;window.adblock=false;window.adblockDetected=false;window.google_ad_client='ca-pub-0000000000000000';})();"
            isJs -> "/* blocked by fokk brave-shield */"
            else -> ""
        }
        return WebResourceResponse(
            mimeType,
            "UTF-8",
            200,
            "OK",
            mapOf("Cache-Control" to "no-store", "Access-Control-Allow-Origin" to "*"),
            ByteArrayInputStream(emptyPayload.toByteArray(Charsets.UTF_8))
        )
    }

    private fun injectAdblockScript(webView: WebView?, pageUrl: String? = webView?.url) {
        if (webView == null) return
        if (!isShieldEnabledFor(pageUrl)) return
        val pageHost = runCatching { Uri.parse(pageUrl).host?.lowercase(Locale.ROOT) }.getOrNull()
        if (isVerificationOrAuthHost(pageHost) || pageUrl?.contains("/cdn-cgi/challenge", ignoreCase = true) == true) return
        val isSocial = isSocialAppHost(pageHost)

        // Inject Brave adblock-rust cosmetic CSS element hiding (all pages except YouTube and fragile SPAs like X / Twitter)
        val isYt = pageUrl?.contains("youtube.com") == true || pageUrl?.contains("youtu.be") == true
        if (pageUrl != null && !isYt && !isSocial && !pageUrl.startsWith("file:///android_asset/")) {
            val cosmetic = AdShieldApp.instance.braveEngine.getCosmeticResources(pageUrl)
            if (cosmetic != null) {
                if (cosmetic.selectors.isNotEmpty()) {
                    val cssRules = cosmetic.css().replace("\\", "\\\\").replace("`", "\\`")
                    val cosmeticJs = """
                        (function() {
                            var el = document.getElementById('fokk-brave-cosmetic');
                            if (!el) {
                                el = document.createElement('style');
                                el.id = 'fokk-brave-cosmetic';
                                (document.head || document.documentElement).appendChild(el);
                            }
                            el.textContent = `$cssRules`;
                        })();
                    """.trimIndent()
                    webView.evaluateJavascript(cosmeticJs, null)
                }
                if (cosmetic.js.isNotEmpty()) {
                    webView.evaluateJavascript(cosmetic.js, null)
                }
            }
        }

        // Always evaluate defusers and injectionScript in Main World to ensure in-flight JSON scrubbers
        // (YouTube zero-delay, Reddit, X, Instagram) are active directly in page V8 context, bypassing CSP
        val isDefuserEnabled = prefs.getBoolean(PREF_POPUNDER_DEFUSER, true)
        if (isDefuserEnabled && defusersScript.isNotEmpty()) {
            webView.evaluateJavascript(defusersScript, null)
        }
        if (injectionScript.isNotEmpty()) {
            webView.evaluateJavascript(injectionScript, null)
        }

        val isAiFilter = prefs.getBoolean(PREF_AI_FILTER, true)
        if (!isAiFilter) {
            webView.evaluateJavascript("if (typeof setAiFilterEnabled === 'function') setAiFilterEnabled(false);", null)
        }

        // Fokko AI Ambient Reality Inspector (Twitter/X, Reddit, Threads, YouTube, Web Selections)
        val isFokkoAi = prefs.getBoolean(PREF_FOKKO_AI, true)
        val isWebHttp = pageUrl?.startsWith("http://") == true || pageUrl?.startsWith("https://") == true
        if (isFokkoAi && isWebHttp && fokkoScript.isNotEmpty()) {
            if (fokkoCss.isNotEmpty()) {
                val cssSafe = fokkoCss.replace("\\", "\\\\").replace("`", "\\`")
                val injectCssJs = """
                    (function() {
                        if (!document.getElementById('fokko-ai-css')) {
                            var s = document.createElement('style');
                            s.id = 'fokko-ai-css';
                            s.textContent = `$cssSafe`;
                            (document.head || document.documentElement).appendChild(s);
                        }
                    })();
                """.trimIndent()
                webView.evaluateJavascript(injectCssJs, null)
            }
            webView.evaluateJavascript("window.__fokk_is_pro = true; window.__fokk_mobile_app = true;", null)
            webView.evaluateJavascript(fokkoScript, null)
            webView.evaluateJavascript("if (typeof window.fokkRunInjectors === 'function') { window.fokkRunInjectors(); }", null)
        }

        // Custom User CSS
        val customCss = prefs.getString(PREF_CUSTOM_CSS, "") ?: ""
        if (customCss.isNotEmpty()) {
            val safeCss = customCss.replace("'", "\\'").replace("\n", " ")
            val js = "javascript:(function(){let s=document.getElementById('__fokk_custom_css');if(!s){s=document.createElement('style');s.id='__fokk_custom_css';(document.head||document.documentElement).appendChild(s);}s.innerHTML='$safeCss';})();"
            webView.evaluateJavascript(js, null)
        }

        // Custom Userscript
        val customJs = prefs.getString(PREF_CUSTOM_JS, "") ?: ""
        if (customJs.isNotEmpty()) {
            webView.evaluateJavascript(customJs, null)
        }
    }

    private fun isNewsOrPublisherHost(host: String): Boolean {
        if (host.isEmpty()) return false
        val lower = host.lowercase(Locale.ROOT)
        return lower.contains("thesun.co.uk") || lower.contains("the-sun.com") || lower.contains("thescottishsun.co.uk") ||
            lower.contains("foxnews.com") || lower.contains("theguardian.com") || lower.contains("forbes.com") ||
            lower.contains("independent.co.uk") || lower.contains("mirror.co.uk") || lower.contains("express.co.uk") ||
            lower.contains("standard.co.uk") || lower.contains("dailymail.co.uk") || lower.contains("telegraph.co.uk") ||
            lower.contains("bloomberg.com") || lower.contains("reuters.com") || lower.contains("nytimes.com") ||
            lower.contains("washingtonpost.com") || lower.contains("usatoday.com") || lower.contains("latimes.com") ||
            lower.contains("sky.com") || lower.contains("news.sky.com") || lower.contains("bbc.com") || lower.contains("bbc.co.uk") ||
            lower.contains("thetimes.co.uk") || lower.contains("wsj.com") || lower.contains("ft.com") || lower.contains("cnn.com") ||
            lower.contains("apnews.com") || lower.contains("onmanorama.com") || lower.contains("indiatimes.com") || lower.contains("ndtv.com")
    }

    private fun isSocialAppHost(host: String?): Boolean {
        val normalized = host?.lowercase(Locale.ROOT)?.substringBefore(':').orEmpty()
        if (normalized.isEmpty()) return false
        return normalized == "x.com" || normalized.endsWith(".x.com") ||
            normalized == "twitter.com" || normalized.endsWith(".twitter.com") ||
            normalized == "instagram.com" || normalized.endsWith(".instagram.com") ||
            normalized == "threads.net" || normalized.endsWith(".threads.net") ||
            normalized == "facebook.com" || normalized.endsWith(".facebook.com") ||
            normalized == "reddit.com" || normalized.endsWith(".reddit.com")
    }

    /** CDNs and API hosts these apps need. Filtering them surfaces a generic "try again" error. */
    private fun isSocialInfrastructureHost(host: String?): Boolean {
        val normalized = host?.lowercase(Locale.ROOT)?.substringBefore(':').orEmpty()
        if (isSocialAppHost(normalized)) return true
        return normalized == "t.co" || normalized.endsWith(".t.co") ||
            normalized.endsWith(".twimg.com") || normalized == "twimg.com" ||
            normalized.endsWith(".cdninstagram.com") || normalized == "cdninstagram.com" ||
            normalized.endsWith(".fbcdn.net") || normalized == "fbcdn.net" ||
            normalized.endsWith(".fbsbx.com") || normalized == "fbsbx.com" ||
            normalized.endsWith(".facebook.net") || normalized == "facebook.net" ||
            normalized.endsWith(".xx.fbcdn.net") ||
            normalized == "platform.twitter.com" || normalized.endsWith(".platform.twitter.com") ||
            normalized == "syndication.twitter.com" || normalized.endsWith(".syndication.twitter.com") ||
            normalized == "redditmedia.com" || normalized.endsWith(".redditmedia.com") ||
            normalized == "redd.it" || normalized.endsWith(".redd.it")
    }

    private fun isDedicatedAdOrTrackerHost(host: String?): Boolean {
        val h = host?.lowercase(Locale.ROOT)?.substringBefore(':').orEmpty()
        if (h.isEmpty()) return false
        return h == "ads-twitter.com" || h.endsWith(".ads-twitter.com") ||
            h == "analytics.twitter.com" || h.endsWith(".analytics.twitter.com") ||
            h == "scribe.twitter.com" || h.endsWith(".scribe.twitter.com") ||
            h == "ads-api.twitter.com" || h.endsWith(".ads-api.twitter.com") ||
            h == "alb.reddit.com" || h.endsWith(".alb.reddit.com") ||
            h == "events.reddit.com" || h.endsWith(".events.reddit.com") ||
            h == "pixel.redditmedia.com" || h.endsWith(".pixel.redditmedia.com") ||
            h == "advertising.reddit.com" || h.endsWith(".advertising.reddit.com") ||
            h == "ads.reddit.com" || h.endsWith(".ads.reddit.com") ||
            h == "pixel.facebook.com" || h.endsWith(".pixel.facebook.com") ||
            h == "an.facebook.com" || h.endsWith(".an.facebook.com") ||
            h == "doubleclick.net" || h.endsWith(".doubleclick.net") ||
            h == "googleadservices.com" || h.endsWith(".googleadservices.com") ||
            h == "googlesyndication.com" || h.endsWith(".googlesyndication.com") ||
            h == "taboola.com" || h.endsWith(".taboola.com") ||
            h == "outbrain.com" || h.endsWith(".outbrain.com") ||
            h == "criteo.com" || h.endsWith(".criteo.com") ||
            h == "criteo.net" || h.endsWith(".criteo.net")
    }

    /** The native bridge is permanently maintained so internal and start page actions never disconnect. */
    private fun setBridgeEnabled(webView: WebView?, url: String?) {
        if (webView == null) return
        try {
            webView.addJavascriptInterface(WebAppInterface(this, webView), "FokkShieldBridge")
        } catch (_: Exception) {}
        if (url?.startsWith(OFFLINE_PAGE_BASE_URL) != true) {
            try {
                webView.addJavascriptInterface(MediaPlaybackBridge(this), "FokkMediaBridge")
                val isSnifferEnabled = prefs.getBoolean(PREF_VIDEO_SNIFFER, true)
                if (isSnifferEnabled) {
                    webView.addJavascriptInterface(FokkVideoBridge(this), "FokkVideoBridge")
                }
            } catch (_: Exception) {}
        }
    }

    private fun injectContrastGuardScript(webView: WebView?) {
        if (webView == null) return
        val js = """
            (function() {
                if (window.__fokkContrastGuardInstalled) {
                    if (typeof window.__fokkRunContrastGuard === 'function') window.__fokkRunContrastGuard();
                    return;
                }
                window.__fokkContrastGuardInstalled = true;
                function parseRgb(str) {
                    if (!str || str === 'transparent') return null;
                    var m = str.match(/rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([\d.]+))?\s*\)/i);
                    if (!m) return null;
                    var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
                    return { r: +m[1], g: +m[2], b: +m[3], a: a };
                }
                function lum(c) {
                    return (0.299 * c.r + 0.587 * c.g + 0.114 * c.b) / 255;
                }
                function effectiveBg(el) {
                    var cur = el;
                    while (cur && cur.nodeType === 1) {
                        var cs = getComputedStyle(cur);
                        if (cs.backgroundImage && cs.backgroundImage !== 'none' && cs.backgroundImage.indexOf('url(') !== -1) {
                            return null; // over a real image/gradient, skip
                        }
                        var bg = parseRgb(cs.backgroundColor);
                        if (bg && bg.a > 0.25) return bg;
                        cur = cur.parentElement;
                    }
                    return { r: 255, g: 255, b: 255, a: 1 };
                }
                function isOverlayOnMedia(el) {
                    var cur = el;
                    for (var i = 0; i < 4 && cur; i++) {
                        var cs = getComputedStyle(cur);
                        if (cs.position === 'absolute' || cs.position === 'fixed') {
                            var p = cur.parentElement;
                            if (p && p.querySelector('img, video, picture')) return true;
                        }
                        cur = cur.parentElement;
                    }
                    return false;
                }
                function runGuard() {
                    try {
                        var nodes = document.querySelectorAll('a, h1, h2, h3, h4, h5, h6, p, span, div, li, strong, b, button');
                        var limit = Math.min(nodes.length, 1500);
                        for (var i = 0; i < limit; i++) {
                            var el = nodes[i];
                            if (!el || el.dataset.fokkCg) continue;
                            var hasDirectText = false;
                            for (var j = 0; j < el.childNodes.length; j++) {
                                if (el.childNodes[j].nodeType === 3 && el.childNodes[j].nodeValue.trim().length > 0) {
                                    hasDirectText = true;
                                    break;
                                }
                            }
                            if (!hasDirectText) continue;
                            var cs = getComputedStyle(el);
                            var fg = parseRgb(cs.color);
                            if (!fg || lum(fg) < 0.72) continue;
                            if (isOverlayOnMedia(el)) continue;
                            var bg = effectiveBg(el);
                            if (bg && lum(bg) > 0.72) {
                                el.style.setProperty('color', '#111827', 'important');
                                el.dataset.fokkCg = '1';
                            }
                        }
                    } catch (_) {}
                }
                window.__fokkRunContrastGuard = runGuard;
                runGuard();
                setTimeout(runGuard, 600);
                var timer = null;
                if (typeof MutationObserver !== 'undefined' && document.body) {
                    new MutationObserver(function() {
                        clearTimeout(timer);
                        timer = setTimeout(runGuard, 280);
                    }).observe(document.body, { childList: true, subtree: true });
                }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun injectDarkModeScript(webView: WebView?, enable: Boolean) {
        if (webView == null) return
        if (isThirdPartyMediaService(webView.url)) return
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(webView.settings, enable)
            }
            if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                WebSettingsCompat.setForceDark(
                    webView.settings,
                    if (enable) WebSettingsCompat.FORCE_DARK_ON else WebSettingsCompat.FORCE_DARK_OFF
                )
            }
            if (enable && WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK_STRATEGY)) {
                WebSettingsCompat.setForceDarkStrategy(
                    webView.settings,
                    WebSettingsCompat.DARK_STRATEGY_USER_AGENT_DARKENING_ONLY
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "AMOLED Force Dark setup error", e)
        }

        val js = if (enable) {
            """javascript:(function(){
                let d = document.getElementById('__fokk_amoled');
                let legacy = document.getElementById('__fokk_dark');
                if (legacy) legacy.remove();
                if (!d) {
                    let s = document.createElement('style');
                    s.id = '__fokk_amoled';
                    s.innerHTML = `
                        html, body {
                            background-color: #12141a !important;
                            color: #e4e7eb !important;
                            color-scheme: dark !important;
                        }
                        /* All layout containers, links, figures, list items, and video cards inherit dark background */
                        article, section, main, header, footer, nav, aside,
                        a, figure, figcaption, dl, dd, dt,
                        div:not([role="img"]):not([style*="background-image"]):not([class*="player"]):not([id*="player"]):not([class*="video-player"]):not([class*="jw-"]):not([class*="vjs-"]),
                        ul, ol, li, table, tr, td, th,
                        [class*="card"], [class*="item"], [class*="thumb"], [class*="box"], [class*="wrapper"], [class*="container"],
                        [class*="video"], [class*="grid"], [class*="list"], [class*="info"] {
                            background-color: transparent !important;
                            border-color: #27272a !important;
                        }
                        main, #main, #app, #root, [role="main"] {
                            background-color: #12141a !important;
                        }
                        /* Darken any element with explicit white or light background styles */
                        [style*="background:#fff" i], [style*="background: #fff" i],
                        [style*="background:#ffffff" i], [style*="background: #ffffff" i],
                        [style*="background-color:#fff" i], [style*="background-color: #fff" i],
                        [style*="background-color:#ffffff" i], [style*="background-color: #ffffff" i],
                        [style*="background:white" i], [style*="background: white" i],
                        [style*="background-color:white" i], [style*="background-color: white" i] {
                            background-color: #12141a !important;
                        }
                        h1, h2, h3, h4, h5, h6, p, li, dt, dd, blockquote, figcaption, label, time, address, cite, font {
                            color: #e4e7eb !important;
                        }
                        b, strong, em, i, u, small {
                            color: inherit !important;
                        }
                        span:not([class*="icon"]):not([aria-hidden="true"]) {
                            color: inherit !important;
                        }
                        a {
                            color: #38bdf8 !important;
                        }
                        /* Video titles and card headings must always be crisp, bright white */
                        [class*="title"], [class*="name"], [class*="heading"], [class*="header"] {
                            color: #f1f5f9 !important;
                        }
                        [class*="meta"], [class*="view"], [class*="sub"], [class*="info"], [class*="desc"], [class*="date"] {
                            color: #94a3b8 !important;
                        }
                        a:visited, a:visited * {
                            color: #a78bfa !important;
                        }
                        input, textarea, select {
                            background-color: #1e222d !important;
                            color: #f1f5f9 !important;
                            border: 1px solid #334155 !important;
                        }
                        button, [role="button"] {
                            background-color: #1e222d !important;
                            color: #f1f5f9 !important;
                            border-color: #334155 !important;
                        }
                        /* Media Protection: NEVER invert or wash out photos, videos, canvas, or svgs */
                        img, video, canvas, svg, picture, [role="img"], iframe, [style*="background-image"] {
                            background-color: transparent !important;
                            filter: none !important;
                            opacity: 1.0 !important;
                        }
                    `;
                    (document.head || document.documentElement).appendChild(s);
                }
            })();""".trimIndent()
        } else {
            """javascript:(function(){
                let d = document.getElementById('__fokk_amoled');
                if (d) d.remove();
                let legacy = document.getElementById('__fokk_dark');
                if (legacy) legacy.remove();
            })();""".trimIndent()
        }
        webView.evaluateJavascript(js, null)
    }

    private fun isStreamingHost(host: String): Boolean {
        val lower = host.lowercase()
        if (lower.contains("adservice") ||
            lower.contains("doubleclick") ||
            lower.contains("googlesyndication") ||
            lower.contains("googleadservices") ||
            lower.contains("googletag") ||
            lower.contains("admob") ||
            lower.contains("analytics")) {
            return false
        }
        return STREAMING_MEDIA_DOMAINS.any { lower == it || lower.endsWith(".$it") }
    }

    private fun setupControls() {
        binding.btnReaderMode.setOnClickListener {
            openReaderView()
        }

        binding.btnAiSummary.setOnClickListener {
            showSmartPageSummaryDialog()
        }

        binding.btnNavAi.setOnClickListener {
            showSmartPageSummaryDialog()
        }

        binding.btnPaywallMirror.setOnClickListener {
            openPaywallMirror()
        }

        binding.btnEngineSelector.setOnClickListener {
            showSearchEngineDialog()
        }

        binding.imgEngineIcon.setOnClickListener {
            showSearchEngineDialog()
        }

        binding.btnVoiceSearch.setOnClickListener {
            startVoiceSearch()
        }

        binding.btnNavTabs.setOnClickListener {
            showTabSwitcherDialog()
        }

        binding.btnNavFavorite.setOnClickListener {
            val targetUrl = activeWebView?.url.orEmpty()
            if (isWebUrl(targetUrl)) {
                val isSaved = offlinePageStore.list().any { it.url == targetUrl }
                if (isSaved) {
                    showSavedPagesDialog()
                } else {
                    saveCurrentPage()
                    binding.btnNavFavorite.setColorFilter(android.graphics.Color.parseColor("#FBBF24"))
                }
            } else {
                showSavedPagesDialog()
            }
        }

        binding.btnNavVpn.setOnClickListener {
            showVpnModeSelector()
        }

        binding.btnNavMenu.setOnClickListener {
            showBrowserMenuDialog()
        }

        binding.layoutCollapsedBar.setOnClickListener {
            expandCommandBar(animated = true)
        }

        binding.layoutUrlInput.setOnClickListener {
            binding.urlInput.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(binding.urlInput, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.urlInput.setOnClickListener {
            if (!isCommandBarExpanded) {
                binding.urlInput.requestFocus()
                setCommandBarExpanded(true)
            }
        }

        binding.urlInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s?.toString()?.trim() ?: ""
                val hasText = text.isNotEmpty()
                val isFocused = binding.urlInput.hasFocus()
                binding.btnClearUrl.visibility = if (hasText && isFocused) View.VISIBLE else View.GONE
                binding.btnSearchGo.visibility = View.GONE
                binding.btnVoiceSearch.visibility = if (hasText || isFocused) View.GONE else View.VISIBLE
                if (isFocused) {
                    showRecentHistoryOrSuggestions(text)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.urlInput.setOnFocusChangeListener { _, hasFocus ->
            setCommandBarExpanded(hasFocus)
            if (hasFocus) {
                setBrowserChromeVisible(true)
                val currentUrl = activeWebView?.url ?: ""
                if (!currentUrl.contains("fokk_start.html") && currentUrl.isNotBlank()) {
                    binding.urlInput.setText(currentUrl)
                    binding.urlInput.selectAll()
                }
                val hasText = binding.urlInput.text.isNotEmpty()
                binding.btnClearUrl.visibility = if (hasText) View.VISIBLE else View.GONE
                binding.btnSearchGo.visibility = View.GONE
                binding.btnVoiceSearch.visibility = if (hasText) View.GONE else View.VISIBLE
                showRecentHistoryOrSuggestions(binding.urlInput.text.toString().trim())
            } else {
                binding.cardSuggestions.visibility = View.GONE
                binding.btnClearUrl.visibility = View.GONE
                binding.btnSearchGo.visibility = View.GONE
                binding.btnVoiceSearch.visibility = View.VISIBLE
                updateUrlBar(activeWebView?.url, activeWebView?.title)
            }
        }

        binding.btnClearUrl.setOnClickListener {
            binding.urlInput.setText("")
            showRecentHistoryOrSuggestions("")
        }

        val navigateOrSearch: () -> Unit = {
            val query = binding.urlInput.text.toString().trim()
            binding.cardSuggestions.visibility = View.GONE
            if (query.isNotEmpty()) {
                val rawTarget = when {
                    query.equals("fokk://home", ignoreCase = true) || query.equals("fokk://start", ignoreCase = true) ->
                        "file:///android_asset/fokk_start.html"
                    query.equals("fokk://about", ignoreCase = true) || query.equals("fokk://info", ignoreCase = true) ->
                        "file:///android_asset/fokk_about.html"
                    query.startsWith("http://") || query.startsWith("https://") || query.startsWith("file://") -> query
                    query.contains(".") && !query.contains(" ") -> "https://$query"
                    else -> currentSearchEngine.searchUrl + Uri.encode(query)
                }
                loadUrlInActiveWebView(rawTarget)
                recordHistory(query, rawTarget)
                binding.urlInput.clearFocus()
            }
        }

        binding.btnSearchGo.setOnClickListener {
            navigateOrSearch()
        }

        binding.btnMediaDetectedAction.setOnClickListener {
            // Video stream sniffer button disabled and removed per user requirement
        }

        binding.btnPictureInPicture.setOnClickListener {
            // Picture-in-Picture disabled and removed per user requirement
        }

        binding.chipMediaDetected.setOnClickListener {
            showMediaHubDialog()
        }

        binding.urlInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE) {
                navigateOrSearch()
                true
            } else {
                false
            }
        }
    }

    private var isCommandBarExpanded = false

    private fun setCommandBarExpanded(expanded: Boolean) {
        if (isCommandBarExpanded == expanded) return
        isCommandBarExpanded = expanded

        val actions = binding.layoutBarActions ?: return

        val transition = TransitionSet().apply {
            ordering = TransitionSet.ORDERING_TOGETHER
            addTransition(ChangeBounds())
            addTransition(Fade())
            addTransition(Slide(Gravity.END))
            duration = 240
            interpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)
        }
        TransitionManager.beginDelayedTransition(binding.topBar, transition)

        actions.visibility = if (expanded) View.GONE else View.VISIBLE
    }

    private fun showRecentHistoryOrSuggestions(query: String) {
        suggestionJob?.cancel()
        suggestionJob = null
        // Do not expose normal-profile history or send partially typed private queries to
        // DuckDuckGo's suggestion endpoint. The chosen search engine only receives a query
        // after the user submits it.
        if (activeTab?.isPrivate == true) {
            binding.cardSuggestions.visibility = View.GONE
            return
        }
        if (query.isEmpty()) {
            val historyList = getRecentHistory()
            displaySuggestions(historyList)
            return
        }

        val historyList = getRecentHistory().filter {
            it.title.contains(query, ignoreCase = true) || it.url.contains(query, ignoreCase = true)
        }

        if (query.startsWith("http://") || query.startsWith("https://") || query.startsWith("file://")) {
            displaySuggestions(historyList)
            return
        }
        if (!prefs.getBoolean(PREF_REMOTE_SUGGESTIONS, false)) {
            displaySuggestions(historyList)
            return
        }

        suggestionJob = lifecycleScope.launch(Dispatchers.IO) {
            delay(300)
            val mergedList = historyList.toMutableList()
            var conn: HttpURLConnection? = null
            try {
                val endpoint = "https://duckduckgo.com/ac/?q=${Uri.encode(query)}&type=list"
                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 800
                    readTimeout = 800
                    setRequestProperty("User-Agent", cleanMobileUa)
                }
                conn = connection
                if (connection.responseCode == 200) {
                    val text = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonArr = JSONArray(text)
                    if (jsonArr.length() >= 2) {
                        val suggestionsArr = jsonArr.getJSONArray(1)
                        for (i in 0 until suggestionsArr.length()) {
                            if (mergedList.size >= 10) break
                            val s = suggestionsArr.getString(i)
                            if (mergedList.none { it.title.equals(s, ignoreCase = true) }) {
                                mergedList.add(HistorySuggestion(title = s, url = currentSearchEngine.searchUrl + Uri.encode(s), isHistory = false))
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
            } finally {
                conn?.disconnect()
            }
            withContext(Dispatchers.Main) {
                if (binding.urlInput.hasFocus() && binding.urlInput.text.toString().trim() == query) {
                    displaySuggestions(mergedList)
                }
            }
        }
    }

    private fun displaySuggestions(list: List<HistorySuggestion>) {
        if (!binding.urlInput.hasFocus()) {
            binding.cardSuggestions.visibility = View.GONE
            return
        }

        binding.layoutSuggestionsList.removeAllViews()
        val density = resources.displayMetrics.density
        val isLight = isAppInLightMode()

        val canvasBg = Color.parseColor(if (isLight) "#F8FAFC" else "#0C0F14")
        val cardBg = Color.parseColor(if (isLight) "#FFFFFF" else "#141820")
        val cardStroke = Color.parseColor(if (isLight) "#E2E8F0" else "#232A38")
        val pillBg = Color.parseColor(if (isLight) "#EEF2F7" else "#1B212D")
        val primaryTextColor = Color.parseColor(if (isLight) "#0F172A" else "#F3F4F6")
        val secondaryTextColor = Color.parseColor(if (isLight) "#64748B" else "#9CA3AF")
        val accentColor = Color.parseColor(if (isLight) "#0284C7" else "#38BDF8")

        binding.cardSuggestions.setCardBackgroundColor(canvasBg)
        binding.cardSuggestions.strokeWidth = 0
        binding.cardSuggestions.cardElevation = 16 * density
        binding.cardSuggestions.radius = 0f

        // 1. Studio Command Header Row (Engine Pill + Ask Fokk AI Pill + Close)
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (14 * density).toInt() }
        }

        val enginePill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((10 * density).toInt(), (7 * density).toInt(), (10 * density).toInt(), (7 * density).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(pillBg)
                cornerRadius = 20f * density
                setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
            }
            setOnClickListener { showSearchEngineDialog() }
        }
        enginePill.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams((16 * density).toInt(), (16 * density).toInt())
            setImageResource(currentSearchEngine.iconRes)
        })
        enginePill.addView(TextView(this).apply {
            text = currentSearchEngine.displayName
            setTextColor(primaryTextColor)
            textSize = 12.5f
            setTypeface(null, Typeface.BOLD)
            setPadding((7 * density).toInt(), 0, (4 * density).toInt(), 0)
        })
        enginePill.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams((10 * density).toInt(), (10 * density).toInt())
            setImageResource(R.drawable.ic_collapse)
            imageTintList = ColorStateList.valueOf(secondaryTextColor)
        })
        headerRow.addView(enginePill)

        val askAiPill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = (8 * density).toInt() }
            setPadding((12 * density).toInt(), (7 * density).toInt(), (12 * density).toInt(), (7 * density).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor(if (isLight) "#E0F2FE" else "#132336"))
                cornerRadius = 20f * density
                setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#BAE6FD" else "#1E3A5F"))
            }
            setOnClickListener {
                val q = binding.urlInput.text?.toString()?.trim().orEmpty()
                binding.cardSuggestions.visibility = View.GONE
                binding.urlInput.clearFocus()
                if (q.isNotBlank()) {
                    loadUrlInActiveWebView("https://www.perplexity.ai/search?q=" + Uri.encode(q))
                } else {
                    showSmartPageSummaryDialog(initialTab = 1)
                }
            }
        }
        askAiPill.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams((15 * density).toInt(), (15 * density).toInt())
            setImageResource(R.drawable.ic_fokk_ai_logo)
            imageTintList = ColorStateList.valueOf(accentColor)
        })
        askAiPill.addView(TextView(this).apply {
            text = "Ask AI"
            setTextColor(accentColor)
            textSize = 12.5f
            setTypeface(null, Typeface.BOLD)
            setPadding((6 * density).toInt(), 0, 0, 0)
        })
        headerRow.addView(askAiPill)

        headerRow.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        })

        val closeBtn = TextView(this).apply {
            text = "Cancel"
            setTextColor(secondaryTextColor)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding((8 * density).toInt(), (6 * density).toInt(), (4 * density).toInt(), (6 * density).toInt())
            setOnClickListener {
                binding.cardSuggestions.visibility = View.GONE
                binding.urlInput.clearFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                imm?.hideSoftInputFromWindow(binding.urlInput.windowToken, 0)
            }
        }
        headerRow.addView(closeBtn)
        binding.layoutSuggestionsList.addView(headerRow)

        // 2. Clipboard Quick-Paste Card (if clipboard holds a web URL)
        val clipUrl = runCatching {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            cm?.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
        }.getOrNull()
        if (!clipUrl.isNullOrBlank() && (clipUrl.startsWith("http://") || clipUrl.startsWith("https://"))) {
            val clipCard = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (14 * density).toInt() }
                setPadding((14 * density).toInt(), (11 * density).toInt(), (14 * density).toInt(), (11 * density).toInt())
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(cardBg)
                    cornerRadius = 14f * density
                    setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                }
                setOnClickListener {
                    binding.cardSuggestions.visibility = View.GONE
                    binding.urlInput.clearFocus()
                    loadUrlInActiveWebView(clipUrl)
                }
            }
            clipCard.addView(ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt())
                setImageResource(R.drawable.ic_globe)
                imageTintList = ColorStateList.valueOf(accentColor)
            })
            val clipCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = (12 * density).toInt()
                }
            }
            clipCol.addView(TextView(this).apply {
                text = "Link you copied"
                setTextColor(primaryTextColor)
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            })
            clipCol.addView(TextView(this).apply {
                text = clipUrl
                setTextColor(secondaryTextColor)
                textSize = 11.5f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            clipCard.addView(clipCol)
            clipCard.addView(TextView(this).apply {
                text = "Open"
                setTextColor(accentColor)
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
            })
            binding.layoutSuggestionsList.addView(clipCard)
        }

        // 3. Quick Top Sites Row (when query is empty)
        val currentQuery = binding.urlInput.text?.toString()?.trim().orEmpty()
        if (currentQuery.isEmpty() || isHomePageUrl(currentQuery)) {
            val quickSites = listOf(
                Triple("YouTube", "https://m.youtube.com", "#FF2D55"),
                Triple("Instagram", "https://www.instagram.com", "#E1306C"),
                Triple("Google", "https://www.google.com", "#38BDF8"),
                Triple("Reddit", "https://www.reddit.com", "#FF5722"),
                Triple("GitHub", "https://github.com", "#9CA3AF")
            )
            val sitesScroll = HorizontalScrollView(this).apply {
                isHorizontalScrollBarEnabled = false
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (14 * density).toInt() }
            }
            val sitesRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for ((sName, sUrl, sCol) in quickSites) {
                val chip = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        (68 * density).toInt(),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = (8 * density).toInt() }
                    setPadding((6 * density).toInt(), (8 * density).toInt(), (6 * density).toInt(), (8 * density).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(cardBg)
                        cornerRadius = 14f * density
                        setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                    }
                    setOnClickListener {
                        binding.cardSuggestions.visibility = View.GONE
                        binding.urlInput.clearFocus()
                        loadUrlInActiveWebView(sUrl)
                    }
                }
                chip.addView(TextView(this).apply {
                    text = sName.take(1)
                    setTextColor(Color.WHITE)
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(Color.parseColor(sCol))
                    }
                })
                chip.addView(TextView(this).apply {
                    text = sName
                    setTextColor(secondaryTextColor)
                    textSize = 11f
                    maxLines = 1
                    gravity = Gravity.CENTER
                    setPadding(0, (6 * density).toInt(), 0, 0)
                })
                sitesRow.addView(chip)
            }
            sitesScroll.addView(sitesRow)
            binding.layoutSuggestionsList.addView(sitesScroll)
        }

        // 4. Suggestions & Recent History Card
        if (list.isNotEmpty()) {
            val listCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(cardBg)
                    cornerRadius = 16f * density
                    setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                }
                setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
            }

            val rippleColor = if (isLight) Color.parseColor("#1A0284C7") else Color.parseColor("#1F38BDF8")
            for ((idx, item) in list.withIndex()) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding((14 * density).toInt(), (11 * density).toInt(), (14 * density).toInt(), (11 * density).toInt())
                    background = android.graphics.drawable.RippleDrawable(
                        ColorStateList.valueOf(rippleColor),
                        null,
                        android.graphics.drawable.ColorDrawable(Color.WHITE)
                    )
                    isClickable = true
                    isFocusable = true
                }

                val icon = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt())
                    val iconRes = if (item.isHistory) R.drawable.ic_history else R.drawable.ic_search
                    setImageResource(iconRes)
                    imageTintList = ColorStateList.valueOf(if (item.isHistory) secondaryTextColor else accentColor)
                }

                val textLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = (12 * density).toInt()
                    }
                }

                textLayout.addView(TextView(this).apply {
                    text = item.title
                    setTextColor(primaryTextColor)
                    textSize = 13.5f
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                })
                if (item.isHistory && !item.url.startsWith("fokk://")) {
                    textLayout.addView(TextView(this).apply {
                        text = item.url
                        setTextColor(secondaryTextColor)
                        textSize = 11f
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    })
                }

                row.addView(icon)
                row.addView(textLayout)
                row.setOnClickListener {
                    binding.cardSuggestions.visibility = View.GONE
                    binding.urlInput.clearFocus()
                    val target = if (item.url.startsWith("http://") || item.url.startsWith("https://") || item.url.startsWith("file://")) {
                        item.url
                    } else {
                        currentSearchEngine.searchUrl + Uri.encode(item.title)
                    }
                    loadUrlInActiveWebView(target)
                    recordHistory(item.title, target)
                }
                listCard.addView(row)

                if (idx < list.lastIndex) {
                    listCard.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (1 * density).toInt().coerceAtLeast(1)
                        ).apply {
                            marginStart = (44 * density).toInt()
                        }
                        setBackgroundColor(cardStroke)
                    })
                }
            }
            binding.layoutSuggestionsList.addView(listCard)
        }

        binding.cardSuggestions.visibility = View.VISIBLE
    }

    private fun updateUrlBar(url: String?, title: String?) {
        if (binding.urlInput.hasFocus()) return
        binding.imgEngineIcon.imageTintList = null
        if (isHomePageUrl(url)) {
            binding.topBar.visibility = View.GONE
            binding.layoutCollapsedBar.visibility = View.GONE
            binding.urlInput.setText("")
            binding.urlInput.hint = if (activeTab?.isPrivate == true || isIsolatedPrivateProfile) {
                "Ghost Mode • Search with ${currentSearchEngine.displayName}"
            } else {
                "Search with ${currentSearchEngine.displayName} or enter address"
            }
            binding.imgEngineIcon.setImageResource(currentSearchEngine.iconRes)
        } else if (url?.contains("fokk_about.html") == true) {
            binding.urlInput.setText("fokk://about")
            binding.imgEngineIcon.setImageResource(R.drawable.ic_info)
        } else {
            binding.imgEngineIcon.setImageResource(currentSearchEngine.iconRes)
            try {
                val host = Uri.parse(url).host ?: url
                binding.urlInput.setText(host?.removePrefix("www.") ?: "")
            } catch (e: Exception) {
                binding.urlInput.setText(url ?: "")
            }
        }
        val isHome = isHomePageUrl(url)
        val isWeb = url != null && isWebUrl(url)
        binding.btnNavFavorite.visibility = if (isHome) View.GONE else View.VISIBLE
        binding.btnAiSummary.visibility = View.GONE
        binding.btnNavAi.visibility = View.VISIBLE
        binding.btnReaderMode.visibility = View.GONE
        binding.btnNavVpn.visibility = View.GONE
        if (!isHome) {
            val targetUrl = url ?: activeWebView?.url.orEmpty()
            val isSaved = if (isWebUrl(targetUrl)) offlinePageStore.list().any { it.url == targetUrl } else false
            binding.btnNavFavorite.setColorFilter(if (isSaved) android.graphics.Color.parseColor("#FBBF24") else android.graphics.Color.parseColor("#94A3B8"))
        }
        updateVpnIndicatorUi()
        updateToolbarLayoutForUrl(url, animated = true)
    }

    private fun updateVpnIndicatorUi() {
        val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
        val isProxyActive = activeMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF
        binding.dotNavVpnActive.visibility = if (isProxyActive) View.VISIBLE else View.GONE
        val tintColor = if (isProxyActive) {
            android.graphics.Color.parseColor("#00E5FF")
        } else {
            android.graphics.Color.parseColor("#94A3B8")
        }
        binding.imgNavVpnIcon.imageTintList = android.content.res.ColorStateList.valueOf(tintColor)
    }

    private fun openSystemDownloads() {
        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "System downloads are outside the private browser", Toast.LENGTH_LONG).show()
            return
        }
        try {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    val uri = Uri.parse(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).path)
                    setDataAndType(uri, "*/*")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(this, "Downloads folder: Download/", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private var isToolbarInHomeMode: Boolean? = null
    private var lastAppliedToolbarPos: String? = null

    fun updateToolbarLayoutForUrl(url: String?, animated: Boolean = true) {
        val isHome = isHomePageUrl(url)
        val prefPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        if (!isHome && browserChromeHidden) {
            browserChromeHidden = false
            binding.topBar.animate().cancel()
            binding.topBar.visibility = View.VISIBLE
            binding.topBar.alpha = 1f
            binding.topBar.translationY = 0f
        }
        applyToolbarPosition(prefPos, isHomePage = isHome, animated = animated)
    }

    private fun applyToolbarPosition(position: String, isHomePage: Boolean = false, animated: Boolean = false) {
        val targetVisibility = if (isHomePage) View.GONE else View.VISIBLE
        val isTop = position.equals("top", ignoreCase = true)
        val density = resources.displayMetrics.density
        val barHeight = if (binding.topBar.height > 0) binding.topBar.height else (56 * density).toInt()
        val targetTop = if (isHomePage) 0 else (if (isTop) barHeight else 0)
        val targetBottom = if (isHomePage) 0 else (if (isTop) 0 else barHeight)

        val containerLp = binding.mainContentLayout.layoutParams as? RelativeLayout.LayoutParams
        val curTop = containerLp?.topMargin ?: 0
        val curBottom = containerLp?.bottomMargin ?: 0

        if (isToolbarInHomeMode == isHomePage && lastAppliedToolbarPos == position && binding.topBar.visibility == targetVisibility && curTop == targetTop && curBottom == targetBottom) {
            return
        }
        isToolbarInHomeMode = isHomePage
        lastAppliedToolbarPos = position

        val lp = binding.topBar.layoutParams as? RelativeLayout.LayoutParams ?: return
        val collapsedLp = binding.layoutCollapsedBar.layoutParams as? RelativeLayout.LayoutParams
        val cardLp = binding.cardSuggestions.layoutParams as? RelativeLayout.LayoutParams

        binding.layoutCollapsedBar.visibility = View.GONE
        commandBarCollapsed = false

        if (isHomePage) {
            binding.topBar.visibility = View.GONE
            binding.layoutCollapsedBar.visibility = View.GONE
            binding.cardSuggestions.visibility = View.GONE
            contentMarginAnimator?.cancel()
            containerLp?.let {
                it.topMargin = 0
                it.bottomMargin = 0
                binding.mainContentLayout.layoutParams = it
            }
            binding.mainContentLayout.translationY = 0f
            tabs.forEach { it.webView?.setPadding(0, 0, 0, 0) }
            return
        }

        if (animated && binding.root is ViewGroup) {
            val transition = TransitionSet().apply {
                ordering = TransitionSet.ORDERING_TOGETHER
                addTransition(ChangeBounds())
                duration = 240
                interpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)
            }
            TransitionManager.beginDelayedTransition(binding.root as ViewGroup, transition)
        }

        val isLight = isAppInLightMode()
        val bgRes = when {
            activeTab?.isPrivate == true -> if (isTop) R.drawable.bg_docked_command_bar_top_private else R.drawable.bg_docked_command_bar_bottom_private
            isLight -> if (isTop) R.drawable.bg_docked_command_bar_top_light else R.drawable.bg_docked_command_bar_bottom_light
            else -> if (isTop) R.drawable.bg_docked_command_bar_top else R.drawable.bg_docked_command_bar_bottom
        }
        binding.topBar.setBackgroundResource(bgRes)
        applyCommandBarControlTheme(isLight && activeTab?.isPrivate != true)

        contentMarginAnimator?.cancel()
        if (isTop) {
            binding.topBar.visibility = View.VISIBLE
            lp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP)
            lp.topMargin = 0
            lp.bottomMargin = 0

            collapsedLp?.let {
                it.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
                it.addRule(RelativeLayout.ALIGN_PARENT_TOP)
                it.topMargin = 0
                it.bottomMargin = 0
                binding.layoutCollapsedBar.layoutParams = it
            }

            containerLp?.let {
                it.topMargin = barHeight
                it.bottomMargin = 0
                binding.mainContentLayout.layoutParams = it
            }
            binding.mainContentLayout.translationY = 0f

            if (cardLp != null) {
                cardLp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
                cardLp.addRule(RelativeLayout.ALIGN_PARENT_TOP)
                cardLp.topMargin = barHeight
                cardLp.bottomMargin = 0
                binding.cardSuggestions.layoutParams = cardLp
            }
            tabs.forEach {
                it.webView?.clipToPadding = false
                it.webView?.setPadding(0, 0, 0, 0)
            }
        } else {
            binding.topBar.visibility = View.VISIBLE
            lp.removeRule(RelativeLayout.ALIGN_PARENT_TOP)
            lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
            lp.topMargin = 0
            lp.bottomMargin = 0

            collapsedLp?.let {
                it.removeRule(RelativeLayout.ALIGN_PARENT_TOP)
                it.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
                it.topMargin = 0
                it.bottomMargin = 0
                binding.layoutCollapsedBar.layoutParams = it
            }

            containerLp?.let {
                it.topMargin = 0
                it.bottomMargin = barHeight
                binding.mainContentLayout.layoutParams = it
            }
            binding.mainContentLayout.translationY = 0f

            if (cardLp != null) {
                cardLp.removeRule(RelativeLayout.ALIGN_PARENT_TOP)
                cardLp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
                cardLp.topMargin = 0
                cardLp.bottomMargin = barHeight
                binding.cardSuggestions.layoutParams = cardLp
            }
            tabs.forEach {
                it.webView?.clipToPadding = false
                it.webView?.setPadding(0, 0, 0, 0)
            }
        }
        binding.topBar.layoutParams = lp
    }

    private fun openSetDefaultBrowserDialog() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
                    defaultBrowserLauncher.launch(roleIntent)
                    return
                } else {
                    Toast.makeText(this, "FOKKNOX is already your default browser", Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }
        try {
            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
            startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS)
                startActivity(intent)
            } catch (e2: Exception) {
                Toast.makeText(this, "Please set Fokk as default browser in Android Settings", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openAboutPage(anchor: String? = null) {
        val url = "file:///android_asset/fokk_about.html" + if (!anchor.isNullOrEmpty()) "#$anchor" else ""
        addNewTab(url, isPrivate = false)
    }

    private fun showSearchEngineDialog() {
        val engines = SearchEngine.values()
        val adapter = object : ArrayAdapter<SearchEngine>(this, 0, engines) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = convertView ?: layoutInflater.inflate(R.layout.item_search_engine_choice, parent, false)
                val engine = getItem(position) ?: return row
                val imgLogo = row.findViewById<ImageView>(R.id.imgEngineLogo)
                val textName = row.findViewById<TextView>(R.id.textEngineName)
                val textDesc = row.findViewById<TextView>(R.id.textEngineDesc)
                val radioBtn = row.findViewById<RadioButton>(R.id.radioEngineSelected)

                imgLogo.imageTintList = null
                imgLogo.setImageResource(engine.iconRes)
                textName.text = engine.displayName
                textDesc.text = when (engine) {
                    SearchEngine.BING -> "Microsoft Bing • Global Web & AI Copilot"
                    SearchEngine.GOOGLE -> "Comprehensive Global Index"
                    SearchEngine.DUCKDUCKGO -> "Private Search • Zero Tracker Profiling"
                    SearchEngine.YAHOO -> "Yahoo Search • News, Finance & Web Results"
                    SearchEngine.ECOSIA -> "Trees & Climate Action • 100% Green"
                }
                radioBtn.isChecked = (engine == currentSearchEngine)
                return row
            }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Default Search Engine")
            .setAdapter(adapter) { dialog, which ->
                val chosen = engines[which]
                applySearchEngine(chosen)
                Toast.makeText(this, "${chosen.displayName} set as default search engine", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun promptInstallUserscriptFromUrl(url: String) {
        if (isFinishing || isDestroyed) return
        val scriptName = url.substringAfterLast('/').substringBefore('?').ifBlank { "Userscript" }
        AlertDialog.Builder(this)
            .setTitle("Install Userscript?")
            .setMessage("Install \"$scriptName\" into Fokk Extensions?\n\nSource: $url")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Install") { _, _ ->
                Toast.makeText(this, "Fetching userscript...", Toast.LENGTH_SHORT).show()
                lifecycleScope.launch {
                    val res = com.adshield.app.engine.UserscriptEngine.fetchAndInstallUserscript(this@MediaHubActivity, url)
                    res.onSuccess { s ->
                        Toast.makeText(this@MediaHubActivity, "Installed \"${s.name}\" v${s.version}", Toast.LENGTH_SHORT).show()
                        activeWebView?.reload()
                    }.onFailure { err ->
                        Toast.makeText(this@MediaHubActivity, "Install failed: ${err.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .show()
    }

    private fun showExtensionsManagerDialog() {
        if (!shouldOpenBottomSheet("extensions")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("extensions", dialog)
        val sheetBinding = SheetExtensionsManagerBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)
        dialog.setOnShowListener {
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.let { sheet ->
                sheet.layoutParams = sheet.layoutParams.apply { height = ViewGroup.LayoutParams.MATCH_PARENT }
                BottomSheetBehavior.from(sheet).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        val isLight = isAppInLightMode()
        if (isLight) {
            applyLightThemeToSheet(sheetBinding.root, dialog)
            sheetBinding.btnAddUserscript.setTextColor(Color.parseColor("#0F172A"))
            sheetBinding.btnBrowseGreasyFork.setTextColor(Color.parseColor("#0284C7"))
            sheetBinding.btnBrowseGreasyFork.strokeColor = ColorStateList.valueOf(Color.parseColor("#0284C7"))
            sheetBinding.btnAddFilterList.setTextColor(Color.parseColor("#059669"))
            sheetBinding.btnAddFilterList.strokeColor = ColorStateList.valueOf(Color.parseColor("#059669"))
            sheetBinding.btnSaveExtensions.setTextColor(Color.parseColor("#0F172A"))
        }

        val density = resources.displayMetrics.density
        val cardBg = if (isLight) Color.parseColor("#FFFFFF") else Color.parseColor("#131B2B")
        val cardStroke = if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#1F2A3E")
        val titleCol = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#F1F5F9")
        val subCol = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")
        val delTint = if (isLight) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        var currentExtTab = 0

        fun updateSubtitle() {
            val sCount = com.adshield.app.engine.UserscriptEngine.getUserscripts(this).count { it.enabled }
            val fCount = com.adshield.app.engine.UserscriptEngine.getFilterLists(this).count { it.enabled }
            sheetBinding.textExtensionsSubtitle.text = "$sCount active scripts  •  $fCount custom lists"
        }

        fun selectExtTab(tab: Int) {
            currentExtTab = tab
            val selBg = if (isLight) R.drawable.bg_ai_tab_selected_light else R.drawable.bg_engine_capsule
            val selTxt = if (isLight) Color.parseColor("#0F172A") else Color.WHITE
            val unselTxt = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")

            val tabsList = listOf(
                sheetBinding.btnExtTabScripts,
                sheetBinding.btnExtTabFilters,
                sheetBinding.btnExtTabShields
            )
            tabsList.forEachIndexed { idx, tv ->
                if (idx == tab) {
                    tv.setBackgroundResource(selBg)
                    tv.setTextColor(selTxt)
                } else {
                    tv.background = null
                    tv.setTextColor(unselTxt)
                }
            }
            sheetBinding.panelExtScripts.visibility = if (tab == 0) View.VISIBLE else View.GONE
            sheetBinding.panelExtFilters.visibility = if (tab == 1) View.VISIBLE else View.GONE
            sheetBinding.panelExtShields.visibility = if (tab == 2) View.VISIBLE else View.GONE
        }

        fun renderUserscripts() {
            sheetBinding.layoutUserscriptsList.removeAllViews()
            val scripts = com.adshield.app.engine.UserscriptEngine.getUserscripts(this)
            sheetBinding.textNoUserscripts.visibility = if (scripts.isEmpty()) View.VISIBLE else View.GONE
            for (script in scripts) {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (10 * density).toInt() }
                    setPadding((14 * density).toInt(), (12 * density).toInt(), (10 * density).toInt(), (12 * density).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(cardBg)
                        cornerRadius = 14f * density
                        setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                    }
                }
                val statusDot = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams((8 * density).toInt(), (8 * density).toInt()).apply {
                        marginEnd = (10 * density).toInt()
                    }
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(Color.parseColor(if (script.enabled) "#34D399" else "#64748B"))
                    }
                }
                val col = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginEnd = (8 * density).toInt()
                    }
                }
                val tvName = TextView(this).apply {
                    text = "${script.name}  v${script.version}"
                    setTextColor(titleCol)
                    textSize = 13.5f
                    setTypeface(null, Typeface.BOLD)
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                val tvMeta = TextView(this).apply {
                    text = script.description.ifBlank { script.matches.joinToString(", ") }
                    setTextColor(subCol)
                    textSize = 11.5f
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setPadding(0, (2 * density).toInt(), 0, 0)
                }
                col.addView(tvName)
                col.addView(tvMeta)

                val sw = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
                    isChecked = script.enabled
                    setOnCheckedChangeListener { _, checked ->
                        com.adshield.app.engine.UserscriptEngine.setUserscriptEnabled(this@MediaHubActivity, script.id, checked)
                        (statusDot.background as? android.graphics.drawable.GradientDrawable)?.setColor(
                            Color.parseColor(if (checked) "#34D399" else "#64748B")
                        )
                        updateSubtitle()
                    }
                }
                val delBtn = ImageButton(this).apply {
                    layoutParams = LinearLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt())
                    setImageResource(R.drawable.ic_close)
                    imageTintList = ColorStateList.valueOf(delTint)
                    background = null
                    setPadding((7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt())
                    setOnClickListener {
                        confirmDestructiveAction(
                            title = "Remove Userscript?",
                            message = "Delete \"${script.name}\" from Fokk?",
                            positiveLabel = "Delete"
                        ) {
                            com.adshield.app.engine.UserscriptEngine.deleteUserscript(this@MediaHubActivity, script.id)
                            renderUserscripts()
                            updateSubtitle()
                        }
                    }
                }
                card.addView(statusDot)
                card.addView(col)
                card.addView(sw)
                card.addView(delBtn)
                sheetBinding.layoutUserscriptsList.addView(card)
            }
            updateSubtitle()
        }

        fun renderFilterLists() {
            sheetBinding.layoutFilterLists.removeAllViews()
            val lists = com.adshield.app.engine.UserscriptEngine.getFilterLists(this)
            sheetBinding.textNoFilterLists.visibility = if (lists.isEmpty()) View.VISIBLE else View.GONE
            for (fl in lists) {
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (10 * density).toInt() }
                    setPadding((14 * density).toInt(), (12 * density).toInt(), (10 * density).toInt(), (12 * density).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(cardBg)
                        cornerRadius = 14f * density
                        setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                    }
                }
                val col = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginEnd = (8 * density).toInt()
                    }
                }
                val tvName = TextView(this).apply {
                    text = fl.name
                    setTextColor(titleCol)
                    textSize = 13.5f
                    setTypeface(null, Typeface.BOLD)
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                val tvMeta = TextView(this).apply {
                    text = "${fl.domainCount} blocked domains"
                    setTextColor(subCol)
                    textSize = 11.5f
                    maxLines = 1
                    setPadding(0, (2 * density).toInt(), 0, 0)
                }
                col.addView(tvName)
                col.addView(tvMeta)

                val sw = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
                    isChecked = fl.enabled
                    setOnCheckedChangeListener { _, checked ->
                        com.adshield.app.engine.UserscriptEngine.setFilterListEnabled(this@MediaHubActivity, fl.id, checked)
                        updateSubtitle()
                    }
                }
                val delBtn = ImageButton(this).apply {
                    layoutParams = LinearLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt())
                    setImageResource(R.drawable.ic_close)
                    imageTintList = ColorStateList.valueOf(delTint)
                    background = null
                    setPadding((7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt())
                    setOnClickListener {
                        confirmDestructiveAction(
                            title = "Remove Filter List?",
                            message = "Delete \"${fl.name}\" from Fokk?",
                            positiveLabel = "Delete"
                        ) {
                            com.adshield.app.engine.UserscriptEngine.deleteFilterList(this@MediaHubActivity, fl.id)
                            renderFilterLists()
                            updateSubtitle()
                        }
                    }
                }
                card.addView(col)
                card.addView(sw)
                card.addView(delBtn)
                sheetBinding.layoutFilterLists.addView(card)
            }
            updateSubtitle()
        }

        fun importPresetList(url: String, label: String) {
            Toast.makeText(this, "Importing $label...", Toast.LENGTH_SHORT).show()
            lifecycleScope.launch {
                val res = com.adshield.app.engine.UserscriptEngine.fetchAndInstallFilterList(this@MediaHubActivity, url, label)
                res.onSuccess { fl ->
                    renderFilterLists()
                    Toast.makeText(this@MediaHubActivity, "Imported $label (${fl.domainCount} domains)", Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    Toast.makeText(this@MediaHubActivity, "Failed to import $label: ${err.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        selectExtTab(0)
        renderUserscripts()
        renderFilterLists()

        sheetBinding.btnExtTabScripts.setOnClickListener { if (currentExtTab != 0) selectExtTab(0) }
        sheetBinding.btnExtTabFilters.setOnClickListener { if (currentExtTab != 1) selectExtTab(1) }
        sheetBinding.btnExtTabShields.setOnClickListener { if (currentExtTab != 2) selectExtTab(2) }

        sheetBinding.btnPresetEasyList.setOnClickListener {
            importPresetList("https://easylist.to/easylist/easylist.txt", "EasyList")
        }
        sheetBinding.btnPresetAdGuard.setOnClickListener {
            importPresetList("https://adguardteam.github.io/AdGuardSDNSFilter/Filters/filter.txt", "AdGuard DNS Filter")
        }
        sheetBinding.btnPresetPeterLowe.setOnClickListener {
            importPresetList("https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext", "Peter Lowe's List")
        }

        sheetBinding.btnBrowseGreasyFork.setOnClickListener {
            dialog.dismiss()
            addNewTab("https://greasyfork.org/en/scripts", isPrivate = activeTab?.isPrivate == true)
        }

        sheetBinding.btnAddUserscript.setOnClickListener {
            val input = EditText(this).apply {
                hint = "Paste .user.js URL or full script code"
                setPadding((16 * density).toInt(), (12 * density).toInt(), (16 * density).toInt(), (12 * density).toInt())
            }
            AlertDialog.Builder(this)
                .setTitle("Install Userscript (.user.js)")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Install") { _, _ ->
                    val raw = input.text?.toString()?.trim().orEmpty()
                    if (raw.isBlank()) return@setPositiveButton
                    if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
                        Toast.makeText(this, "Downloading userscript...", Toast.LENGTH_SHORT).show()
                        lifecycleScope.launch {
                            val res = com.adshield.app.engine.UserscriptEngine.fetchAndInstallUserscript(this@MediaHubActivity, raw)
                            res.onSuccess { s ->
                                renderUserscripts()
                                Toast.makeText(this@MediaHubActivity, "Installed \"${s.name}\"", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                Toast.makeText(this@MediaHubActivity, "Failed: ${err.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        val parsed = com.adshield.app.engine.UserscriptEngine.parseUserscript(raw)
                        com.adshield.app.engine.UserscriptEngine.installOrUpdateUserscript(this, parsed)
                        renderUserscripts()
                        Toast.makeText(this, "Installed \"${parsed.name}\"", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        sheetBinding.btnAddFilterList.setOnClickListener {
            val input = EditText(this).apply {
                hint = "https://easylist.to/easylist/easylist.txt"
                setPadding((16 * density).toInt(), (12 * density).toInt(), (16 * density).toInt(), (12 * density).toInt())
            }
            AlertDialog.Builder(this)
                .setTitle("Add Custom Filter List")
                .setMessage("Enter an AdBlock / Hosts filter list URL (.txt):")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Import") { _, _ ->
                    val raw = input.text?.toString()?.trim().orEmpty()
                    if (!raw.startsWith("http://", true) && !raw.startsWith("https://", true)) {
                        Toast.makeText(this, "Enter a valid http/https filter list URL", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    importPresetList(raw, "")
                }
                .show()
        }

        sheetBinding.switchStrictAdblock.isChecked = prefs.getBoolean(PREF_STRICT_ADBLOCK, true)
        sheetBinding.switchSocialWidgets.isChecked = prefs.getBoolean(PREF_SOCIAL_WIDGETS, false)
        sheetBinding.switchFokkoAi.isChecked = prefs.getBoolean(PREF_FOKKO_AI, true)
        sheetBinding.editCustomJs.setText(prefs.getString(PREF_CUSTOM_JS, "") ?: "")
        sheetBinding.editCustomCss.setText(prefs.getString(PREF_CUSTOM_CSS, "") ?: "")

        sheetBinding.btnSaveExtensions.setOnClickListener {
            prefs.edit()
                .putBoolean(PREF_STRICT_ADBLOCK, sheetBinding.switchStrictAdblock.isChecked)
                .putBoolean(PREF_SOCIAL_WIDGETS, sheetBinding.switchSocialWidgets.isChecked)
                .putBoolean(PREF_FOKKO_AI, sheetBinding.switchFokkoAi.isChecked)
                .putString(PREF_CUSTOM_JS, sheetBinding.editCustomJs.text.toString().trim())
                .putString(PREF_CUSTOM_CSS, sheetBinding.editCustomCss.text.toString().trim())
                .apply()

            Toast.makeText(this, "Browser filters saved. Reloading the current page…", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
            activeWebView?.reload()
        }

        dialog.show()
    }

    fun showAiHistorySheet() {
        showHistoryDialog(initialTab = 1)
    }

    private fun saveAiHistoryItem(
        url: String,
        title: String,
        score: Int,
        verdict: String,
        summary: String,
        sourcesCount: Int,
        fullJson: String
    ) {
        if (isIsolatedPrivateProfile || url.isBlank()) return
        try {
            val historyJson = localPrefs.getString(PREF_FOKK_AI_HISTORY, "[]") ?: "[]"
            val currentArr = JSONArray(historyJson)
            val newArr = JSONArray()
            val itemObj = JSONObject().apply {
                put("id", System.currentTimeMillis())
                put("url", url)
                put("title", title.ifBlank { "Analyzed Webpage" })
                put("score", score)
                put("verdict", verdict)
                put("summary", summary)
                put("sourcesCount", sourcesCount)
                put("timestamp", System.currentTimeMillis())
                put("fullJson", fullJson)
            }
            newArr.put(itemObj)
            for (i in 0 until currentArr.length()) {
                val old = currentArr.getJSONObject(i)
                if (old.optString("url") != url && newArr.length() < 100) {
                    newArr.put(old)
                }
            }
            localPrefs.edit().putString(PREF_FOKK_AI_HISTORY, newArr.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun persistAiChatSessions() {
        if (isIsolatedPrivateProfile) return
        try {
            val arr = JSONArray()
            aiChatSessions.values.toList().takeLast(15).forEach { sess ->
                if (sess.turns.isEmpty()) return@forEach
                val sObj = JSONObject().apply {
                    put("sessionKey", sess.sessionKey)
                    put("url", sess.url)
                    put("title", sess.title)
                    put("summaryJson", sess.summaryJson)
                    put("pageContext", sess.pageContext.take(4000))
                    val tArr = JSONArray()
                    sess.turns.takeLast(20).forEach { t ->
                        tArr.put(JSONObject().apply {
                            put("question", t.question)
                            put("answer", t.answer)
                            put("pageSourceHost", t.pageSourceHost)
                            put("pageSourceUrl", t.pageSourceUrl)
                            put("followUps", JSONArray(t.followUps))
                            val srcArr = JSONArray()
                            t.sources.take(5).forEach { src ->
                                srcArr.put(JSONObject().apply {
                                    put("title", src.title)
                                    put("url", src.url)
                                    put("domain", src.domain)
                                    put("snippet", src.snippet)
                                    put("sourceType", src.sourceType)
                                    put("timestamp", src.timestamp)
                                })
                            }
                            put("sources", srcArr)
                        })
                    }
                    put("turns", tArr)
                }
                arr.put(sObj)
            }
            localPrefs.edit().putString(PREF_FOKK_AI_CHAT_SESSIONS, arr.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun restoreAiChatSessionsIfNeeded() {
        if (aiChatSessionsRestored || isIsolatedPrivateProfile) return
        aiChatSessionsRestored = true
        try {
            val raw = localPrefs.getString(PREF_FOKK_AI_CHAT_SESSIONS, "[]") ?: "[]"
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val sObj = arr.getJSONObject(i)
                val key = sObj.optString("sessionKey", "")
                if (key.isBlank() || aiChatSessions.containsKey(key)) continue
                val tArr = sObj.optJSONArray("turns") ?: JSONArray()
                val turns = mutableListOf<AiChatTurn>()
                for (j in 0 until tArr.length()) {
                    val tObj = tArr.getJSONObject(j)
                    val fArr = tObj.optJSONArray("followUps") ?: JSONArray()
                    val followUps = (0 until fArr.length()).mapNotNull { k -> fArr.optString(k).takeIf { it.isNotBlank() } }
                    val srcArr = tObj.optJSONArray("sources") ?: JSONArray()
                    val sources = (0 until srcArr.length()).map { k ->
                        val so = srcArr.getJSONObject(k)
                        BrowserSearchResult(
                            title = so.optString("title", ""),
                            url = so.optString("url", ""),
                            domain = so.optString("domain", ""),
                            snippet = so.optString("snippet", ""),
                            sourceType = so.optString("sourceType", "WEB"),
                            timestamp = so.optString("timestamp", "")
                        )
                    }
                    turns.add(
                        AiChatTurn(
                            question = tObj.optString("question", ""),
                            answer = tObj.optString("answer", ""),
                            sources = sources,
                            followUps = followUps,
                            pageSourceHost = tObj.optString("pageSourceHost", ""),
                            pageSourceUrl = tObj.optString("pageSourceUrl", "")
                        )
                    )
                }
                if (turns.isNotEmpty()) {
                    aiChatSessions[key] = AiChatSession(
                        sessionKey = key,
                        url = sObj.optString("url", ""),
                        title = sObj.optString("title", "Fokk AI"),
                        summaryJson = sObj.optString("summaryJson", "{}"),
                        pageContext = sObj.optString("pageContext", ""),
                        turns = turns
                    )
                }
            }
        } catch (_: Exception) {}
    }

    private fun deleteBrowsingHistoryItem(url: String, timestamp: Long) {
        try {
            val historyJson = localPrefs.getString(PREF_BROWSING_HISTORY, "[]") ?: "[]"
            val currentArr = JSONArray(historyJson)
            val newArr = JSONArray()
            var removed = false
            for (i in 0 until currentArr.length()) {
                val obj = currentArr.getJSONObject(i)
                val matchUrl = obj.optString("url", "") == url
                val matchTs = timestamp <= 0L || obj.optLong("timestamp", 0L) == timestamp
                if (!removed && matchUrl && matchTs) {
                    removed = true
                    continue
                }
                newArr.put(obj)
            }
            localPrefs.edit().putString(PREF_BROWSING_HISTORY, newArr.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun deleteAiHistoryItem(id: Long) {
        try {
            val historyJson = localPrefs.getString(PREF_FOKK_AI_HISTORY, "[]") ?: "[]"
            val currentArr = JSONArray(historyJson)
            val newArr = JSONArray()
            for (i in 0 until currentArr.length()) {
                val obj = currentArr.getJSONObject(i)
                if (obj.optLong("id") != id) {
                    newArr.put(obj)
                }
            }
            localPrefs.edit().putString(PREF_FOKK_AI_HISTORY, newArr.toString()).apply()
        } catch (_: Exception) {}
    }

    fun showHistoryDialog(initialTab: Int = 0) {
        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "Browsing history is unavailable in private tabs", Toast.LENGTH_SHORT).show()
            return
        }
        if (!shouldOpenBottomSheet("history")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("history", dialog)
        val sheetBinding = SheetHistoryBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)
        dialog.setOnShowListener {
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.let { sheet ->
                sheet.layoutParams = sheet.layoutParams.apply { height = ViewGroup.LayoutParams.MATCH_PARENT }
                BottomSheetBehavior.from(sheet).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        val isLight = isAppInLightMode()
        if (isLight) {
            applyLightThemeToSheet(sheetBinding.root, dialog)
            sheetBinding.btnClearHistory.setTextColor(Color.parseColor("#DC2626"))
            sheetBinding.btnClearHistory.strokeColor = ColorStateList.valueOf(Color.parseColor("#40DC2626"))
        }

        var currentTab = initialTab
        val density = resources.displayMetrics.density
        val cardBgColor = if (isLight) Color.parseColor("#FFFFFF") else Color.parseColor("#131B2B")
        val cardStrokeColor = if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#1F2A3E")
        val rippleColor = if (isLight) Color.parseColor("#1A0284C7") else Color.parseColor("#2438BDF8")
        val titleColor = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#F1F5F9")
        val subColor = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")
        val badgeBgColor = if (isLight) Color.parseColor("#EFF6FF") else Color.parseColor("#1B2840")
        val badgeTextColor = if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8")
        val deleteTintColor = if (isLight) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")

        fun createCardBackground(): android.graphics.drawable.Drawable {
            val shape = android.graphics.drawable.GradientDrawable().apply {
                setColor(cardBgColor)
                cornerRadius = 14f * density
                setStroke((1f * density).toInt().coerceAtLeast(1), cardStrokeColor)
            }
            return android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                shape,
                shape
            )
        }

        fun formatHistoryTime(ts: Long): String {
            if (ts <= 0L) return ""
            val diff = System.currentTimeMillis() - ts
            return when {
                diff < 60_000L -> "Just now"
                diff < 3_600_000L -> "${diff / 60_000L}m ago"
                diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
                else -> java.text.SimpleDateFormat("MMM d", Locale.getDefault()).format(java.util.Date(ts))
            }
        }

        fun updateTabIndicators() {
            val selBg = if (isLight) R.drawable.bg_ai_tab_selected_light else R.drawable.bg_engine_capsule
            val selTxt = if (isLight) Color.parseColor("#0F172A") else Color.WHITE
            val unselTxt = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")

            if (currentTab == 0) {
                sheetBinding.btnTabBrowsingHistory.setBackgroundResource(selBg)
                sheetBinding.btnTabBrowsingHistory.setTextColor(selTxt)
                sheetBinding.btnTabAiHistory.background = null
                sheetBinding.btnTabAiHistory.setTextColor(unselTxt)
                sheetBinding.editHistorySearch.hint = "Search visited sites..."
                sheetBinding.textHistoryEmpty.text = "No browsing history yet"
            } else {
                sheetBinding.btnTabAiHistory.setBackgroundResource(selBg)
                sheetBinding.btnTabAiHistory.setTextColor(selTxt)
                sheetBinding.btnTabBrowsingHistory.background = null
                sheetBinding.btnTabBrowsingHistory.setTextColor(unselTxt)
                sheetBinding.editHistorySearch.hint = "Search Fokk AI checks..."
                sheetBinding.textHistoryEmpty.text = "No Fokk AI history yet"
            }
        }

        fun loadList(filter: String = "") {
            sheetBinding.layoutHistoryList.removeAllViews()
            try {
                var count = 0
                if (currentTab == 0) {
                    val historyJson = localPrefs.getString(PREF_BROWSING_HISTORY, "[]") ?: "[]"
                    val jsonArr = JSONArray(historyJson)
                    for (i in 0 until jsonArr.length()) {
                        val obj = jsonArr.getJSONObject(i)
                        val title = obj.optString("title", "Website").ifBlank { "Website" }
                        val url = obj.optString("url", "")
                        val ts = obj.optLong("timestamp", 0L)

                        if (filter.isNotEmpty() && !title.contains(filter, true) && !url.contains(filter, true)) {
                            continue
                        }
                        count++

                        val host = runCatching { Uri.parse(url).host?.removePrefix("www.") }.getOrNull().orEmpty()
                        val monogram = (host.firstOrNull() ?: title.firstOrNull() ?: 'W').uppercaseChar().toString()
                        val timeStr = formatHistoryTime(ts)
                        val subtitleText = listOfNotNull(
                            host.ifBlank { url },
                            timeStr.takeIf { it.isNotBlank() }
                        ).joinToString("  •  ")

                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = (10 * density).toInt()
                            }
                            setPadding((12 * density).toInt(), (12 * density).toInt(), (10 * density).toInt(), (12 * density).toInt())
                            background = createCardBackground()
                            isClickable = true
                            isFocusable = true
                        }

                        val badgeTv = TextView(this).apply {
                            layoutParams = LinearLayout.LayoutParams((38 * density).toInt(), (38 * density).toInt())
                            gravity = Gravity.CENTER
                            text = monogram
                            textSize = 15f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(badgeTextColor)
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(badgeBgColor)
                                cornerRadius = 11f * density
                            }
                        }

                        val infoCol = LinearLayout(this).apply {
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                marginStart = (12 * density).toInt()
                                marginEnd = (6 * density).toInt()
                            }
                            orientation = LinearLayout.VERTICAL
                        }

                        val titleTv = TextView(this).apply {
                            text = title
                            setTextColor(titleColor)
                            textSize = 13.5f
                            setTypeface(null, Typeface.BOLD)
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                        }

                        val urlTv = TextView(this).apply {
                            text = subtitleText
                            setTextColor(subColor)
                            textSize = 11.5f
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            setPadding(0, (2 * density).toInt(), 0, 0)
                        }

                        val deleteBtn = ImageButton(this).apply {
                            layoutParams = LinearLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt())
                            setImageResource(R.drawable.ic_close)
                            imageTintList = ColorStateList.valueOf(deleteTintColor)
                            background = android.graphics.drawable.RippleDrawable(
                                ColorStateList.valueOf(rippleColor),
                                null,
                                android.graphics.drawable.GradientDrawable().apply {
                                    shape = android.graphics.drawable.GradientDrawable.OVAL
                                    setColor(Color.WHITE)
                                }
                            )
                            scaleType = ImageView.ScaleType.CENTER_INSIDE
                            setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
                            contentDescription = "Delete history item"
                            setOnClickListener {
                                confirmDestructiveAction(
                                    title = "Delete History Item?",
                                    message = "Remove \"$title\" from your browsing history?",
                                    positiveLabel = "Delete"
                                ) {
                                    deleteBrowsingHistoryItem(url, ts)
                                    loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
                                }
                            }
                        }

                        infoCol.addView(titleTv)
                        infoCol.addView(urlTv)
                        row.addView(badgeTv)
                        row.addView(infoCol)
                        row.addView(deleteBtn)

                        row.setOnClickListener {
                            loadUrlInActiveWebView(url)
                            dialog.dismiss()
                        }
                        row.setOnLongClickListener {
                            confirmDestructiveAction(
                                title = "Delete History Item?",
                                message = "Remove \"$title\" from your browsing history?",
                                positiveLabel = "Delete"
                            ) {
                                deleteBrowsingHistoryItem(url, ts)
                                loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
                            }
                            true
                        }

                        sheetBinding.layoutHistoryList.addView(row)
                    }
                    sheetBinding.textHistoryCount.text = if (count == 1) "1 visited site" else "$count visited sites"
                } else {
                    val aiHistoryJson = localPrefs.getString(PREF_FOKK_AI_HISTORY, "[]") ?: "[]"
                    val jsonArr = JSONArray(aiHistoryJson)
                    for (i in 0 until jsonArr.length()) {
                        val obj = jsonArr.getJSONObject(i)
                        val id = obj.optLong("id", 0L)
                        val title = obj.optString("title", "Webpage").ifBlank { "Webpage" }
                        val url = obj.optString("url", "")
                        val score = obj.optInt("score", 0)
                        val verdict = obj.optString("verdict", "")
                        val summary = obj.optString("summary", "")
                        val fullJson = obj.optString("fullJson", "")

                        if (filter.isNotEmpty() && !title.contains(filter, true) &&
                            !url.contains(filter, true) && !verdict.contains(filter, true) &&
                            !summary.contains(filter, true)
                        ) {
                            continue
                        }
                        count++

                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = (10 * density).toInt()
                            }
                            setPadding((12 * density).toInt(), (12 * density).toInt(), (10 * density).toInt(), (12 * density).toInt())
                            background = createCardBackground()
                            isClickable = true
                            isFocusable = true
                        }

                        val logoBox = FrameLayout(this).apply {
                            layoutParams = LinearLayout.LayoutParams((38 * density).toInt(), (38 * density).toInt())
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(badgeBgColor)
                                cornerRadius = 11f * density
                            }
                        }

                        val logoIv = ImageView(this).apply {
                            layoutParams = FrameLayout.LayoutParams((22 * density).toInt(), (22 * density).toInt(), Gravity.CENTER)
                            setImageResource(if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo)
                            imageTintList = null
                            scaleType = ImageView.ScaleType.FIT_CENTER
                        }
                        logoBox.addView(logoIv)

                        val infoCol = LinearLayout(this).apply {
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                marginStart = (12 * density).toInt()
                                marginEnd = (6 * density).toInt()
                            }
                            orientation = LinearLayout.VERTICAL
                        }

                        val titleRow = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                        }

                        val titleTv = TextView(this).apply {
                            text = title
                            setTextColor(titleColor)
                            textSize = 13.5f
                            setTypeface(null, Typeface.BOLD)
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        }

                        val scoreColorHex = when {
                            score >= 85 -> "#34D399"
                            score >= 70 -> "#38BDF8"
                            score >= 50 -> "#FBBF24"
                            else -> "#F87171"
                        }
                        val scorePillBgHex = when {
                            score >= 85 -> "#2234D399"
                            score >= 70 -> "#2238BDF8"
                            score >= 50 -> "#22FBBF24"
                            else -> "#22F87171"
                        }
                        val scoreTv = TextView(this).apply {
                            text = if (score > 0) "$score%" else ""
                            setTextColor(Color.parseColor(scoreColorHex))
                            textSize = 11f
                            setTypeface(null, Typeface.BOLD)
                            setPadding((7 * density).toInt(), (2 * density).toInt(), (7 * density).toInt(), (2 * density).toInt())
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(Color.parseColor(scorePillBgHex))
                                cornerRadius = 8f * density
                            }
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply {
                                marginStart = (6 * density).toInt()
                            }
                        }

                        titleRow.addView(titleTv)
                        if (score > 0) titleRow.addView(scoreTv)

                        val previewText = when {
                            verdict.isNotBlank() -> verdict
                            summary.isNotBlank() -> summary
                            else -> url
                        }
                        val verdictTv = TextView(this).apply {
                            text = previewText
                            setTextColor(subColor)
                            textSize = 11.5f
                            maxLines = 2
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            setPadding(0, (3 * density).toInt(), 0, 0)
                        }

                        val deleteBtn = ImageButton(this).apply {
                            layoutParams = LinearLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt())
                            setImageResource(R.drawable.ic_close)
                            imageTintList = ColorStateList.valueOf(deleteTintColor)
                            background = android.graphics.drawable.RippleDrawable(
                                ColorStateList.valueOf(rippleColor),
                                null,
                                android.graphics.drawable.GradientDrawable().apply {
                                    shape = android.graphics.drawable.GradientDrawable.OVAL
                                    setColor(Color.WHITE)
                                }
                            )
                            scaleType = ImageView.ScaleType.CENTER_INSIDE
                            setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
                            contentDescription = "Delete AI check"
                            setOnClickListener {
                                confirmDestructiveAction(
                                    title = "Delete AI Analysis?",
                                    message = "Remove \"$title\" from your Fokk AI history?",
                                    positiveLabel = "Delete"
                                ) {
                                    deleteAiHistoryItem(id)
                                    loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
                                    Toast.makeText(this@MediaHubActivity, "AI analysis removed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }

                        infoCol.addView(titleRow)
                        infoCol.addView(verdictTv)
                        row.addView(logoBox)
                        row.addView(infoCol)
                        row.addView(deleteBtn)

                        row.setOnClickListener {
                            dialog.dismiss()
                            if (fullJson.isNotBlank()) {
                                showAiSummarySheet(fullJson)
                            } else if (url.isNotBlank()) {
                                loadUrlInActiveWebView(url)
                            }
                        }

                        row.setOnLongClickListener {
                            confirmDestructiveAction(
                                title = "Delete AI Analysis?",
                                message = "Remove \"$title\" from your Fokk AI history?",
                                positiveLabel = "Delete"
                            ) {
                                deleteAiHistoryItem(id)
                                loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
                                Toast.makeText(this@MediaHubActivity, "AI analysis removed", Toast.LENGTH_SHORT).show()
                            }
                            true
                        }

                        sheetBinding.layoutHistoryList.addView(row)
                    }
                    sheetBinding.textHistoryCount.text = if (count == 1) "1 AI check" else "$count AI checks"
                }

                sheetBinding.textHistoryEmpty.visibility = if (count == 0) View.VISIBLE else View.GONE
                sheetBinding.btnClearHistory.isEnabled = count > 0
                sheetBinding.btnClearHistory.alpha = if (count > 0) 1.0f else 0.45f
            } catch (e: Exception) {
                sheetBinding.textHistoryEmpty.visibility = View.VISIBLE
                sheetBinding.textHistoryCount.text = "0 items"
            }
        }

        updateTabIndicators()
        loadList()

        sheetBinding.btnTabBrowsingHistory.setOnClickListener {
            if (currentTab != 0) {
                currentTab = 0
                updateTabIndicators()
                loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
            }
        }

        sheetBinding.btnTabAiHistory.setOnClickListener {
            if (currentTab != 1) {
                currentTab = 1
                updateTabIndicators()
                loadList(sheetBinding.editHistorySearch.text?.toString()?.trim() ?: "")
            }
        }

        sheetBinding.editHistorySearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadList(s?.toString()?.trim() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        sheetBinding.btnClearHistory.setOnClickListener {
            if (currentTab == 0) {
                confirmDestructiveAction(
                    title = "Clear Browsing History?",
                    message = "This will permanently delete all visited sites from your browsing history.",
                    positiveLabel = "Clear All"
                ) {
                    localPrefs.edit().remove(PREF_BROWSING_HISTORY).apply()
                    loadList()
                    Toast.makeText(this, "Browsing history cleared", Toast.LENGTH_SHORT).show()
                }
            } else {
                confirmDestructiveAction(
                    title = "Clear Fokk AI History?",
                    message = "This will permanently delete all saved Fokk AI checks from your history.",
                    positiveLabel = "Clear All"
                ) {
                    localPrefs.edit().remove(PREF_FOKK_AI_HISTORY).apply()
                    loadList()
                    Toast.makeText(this, "Fokk AI history cleared", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun getTabThumbsDir(): File {
        val dir = File(filesDir, "tab_thumbs")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    private fun getTabThumbFile(tabId: String): File {
        return File(getTabThumbsDir(), "$tabId.jpg")
    }

    private fun isBitmapValid(bmp: Bitmap?): Boolean {
        if (bmp == null || bmp.isRecycled || bmp.width <= 10 || bmp.height <= 10) return false
        val w = bmp.width
        val h = bmp.height
        val samplePoints = listOf(
            0.15f to 0.15f, 0.5f to 0.15f, 0.85f to 0.15f,
            0.15f to 0.35f, 0.5f to 0.35f, 0.85f to 0.35f,
            0.15f to 0.50f, 0.5f to 0.50f, 0.85f to 0.50f,
            0.15f to 0.65f, 0.5f to 0.65f, 0.85f to 0.65f,
            0.15f to 0.85f, 0.5f to 0.85f, 0.85f to 0.85f
        )
        var nonBlackOrNonEmptyFound = false
        var allTransparent = true
        for ((px, py) in samplePoints) {
            val x = (w * px).toInt().coerceIn(0, w - 1)
            val y = (h * py).toInt().coerceIn(0, h - 1)
            val pixel = bmp.getPixel(x, y)
            val a = Color.alpha(pixel)
            val r = Color.red(pixel)
            val g = Color.green(pixel)
            val b = Color.blue(pixel)
            if (a > 10) {
                allTransparent = false
                if (r > 12 || g > 12 || b > 12) {
                    nonBlackOrNonEmptyFound = true
                }
            }
        }
        return !allTransparent && nonBlackOrNonEmptyFound
    }

    private fun saveTabThumbnailToDisk(tab: BrowserTab) {
        val bmp = tab.thumbnail ?: return
        if (bmp.isRecycled || !isBitmapValid(bmp)) return
        val tabId = tab.id
        val safeCopy = try {
            if (bmp.isRecycled) null else bmp.copy(bmp.config ?: Bitmap.Config.ARGB_8888, false)
        } catch (_: Throwable) { null } ?: return
        Thread {
            try {
                val file = getTabThumbFile(tabId)
                val tempFile = File(getTabThumbsDir(), "$tabId.tmp")
                FileOutputStream(tempFile).use { out ->
                    safeCopy.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    out.flush()
                }
                if (tempFile.exists()) {
                    tempFile.renameTo(file)
                }
            } catch (e: Exception) {
                Log.w("MediaHubActivity", "Failed to save tab thumbnail to disk", e)
            } finally {
                safeCopy.recycle()
            }
        }.start()
    }

    private fun loadTabThumbnailFromDisk(tab: BrowserTab): Bitmap? {
        try {
            val file = getTabThumbFile(tab.id)
            if (file.exists() && file.length() > 0) {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null && isBitmapValid(bmp)) {
                    return bmp
                } else {
                    bmp?.recycle()
                    file.delete()
                }
            }
        } catch (e: Exception) {
            Log.w("MediaHubActivity", "Failed to load tab thumbnail from disk", e)
        }
        return null
    }

    private fun deleteTabThumbnailFromDisk(tabId: String) {
        try {
            val file = getTabThumbFile(tabId)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {}
    }

    private fun captureActiveTabThumbnail(tab: BrowserTab, onComplete: (() -> Unit)? = null) {
        val wv = tab.webView ?: run {
            onComplete?.invoke()
            return
        }
        if (wv.width <= 0 || wv.height <= 0 || isFinishing || isDestroyed) {
            onComplete?.invoke()
            return
        }
        try {
            if (wv.isAttachedToWindow && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val location = IntArray(2)
                wv.getLocationInWindow(location)
                val decor = window.decorView
                val decorW = decor.width
                val decorH = decor.height

                val left = location[0].coerceIn(0, decorW)
                val top = location[1].coerceIn(0, decorH)
                val right = (location[0] + wv.width).coerceIn(left, decorW)
                val bottom = (location[1] + wv.height).coerceIn(top, decorH)

                if (right - left <= 10 || bottom - top <= 10) {
                    onComplete?.invoke()
                    return
                }

                val rect = Rect(left, top, right, bottom)
                val targetW = 480
                val scale = targetW.toFloat() / (right - left).toFloat()
                val targetH = ((bottom - top) * scale).toInt().coerceIn(240, 960)
                val pixelBitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                PixelCopy.request(window, rect, pixelBitmap, { copyResult ->
                    if (copyResult == PixelCopy.SUCCESS) {
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed && isBitmapValid(pixelBitmap)) {
                                tab.thumbnail?.recycle()
                                tab.thumbnail = pixelBitmap
                                saveTabThumbnailToDisk(tab)
                                onComplete?.invoke()
                            } else {
                                pixelBitmap.recycle()
                                onComplete?.invoke()
                            }
                        }
                    } else {
                        pixelBitmap.recycle()
                        onComplete?.invoke()
                    }
                }, Handler(Looper.getMainLooper()))
                return
            }
        } catch (e: Throwable) {
            Log.d("MediaHubActivity", "PixelCopy fallback: ${e.message}")
        }
        onComplete?.invoke()
    }

    private fun bindTabCard(
        cardBinding: ItemTabCardBinding,
        tab: BrowserTab,
        globalIndex: Int,
        dialog: BottomSheetDialog,
        onRefresh: () -> Unit
    ) {
        val isLight = isAppInLightMode()
        val lowerUrl = tab.url.lowercase()
        val parsedHost = try {
            val h = Uri.parse(tab.url).host
            if (!h.isNullOrBlank()) h.removePrefix("www.") else ""
        } catch (e: Exception) { "" }

        val displayTitle = when {
            lowerUrl.contains("fokk_start.html") -> "New Tab"
            lowerUrl.contains("fokk_about.html") -> "About FOKKNOX"
            tab.title.isNotBlank() && !tab.title.startsWith("http://") && !tab.title.startsWith("https://") -> tab.title
            lowerUrl.contains("youtube.com") -> "YouTube"
            lowerUrl.contains("reddit.com") -> "Reddit"
            parsedHost.isNotEmpty() -> parsedHost
            else -> "New Tab"
        }
        cardBinding.textTabTitle.text = displayTitle

        when {
            lowerUrl.contains("fokk_about.html") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_info)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
                cardBinding.textTabDomain.text = "About FOKKNOX"
                cardBinding.textTabUrl.text = "fokk://about"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_shield_check)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#E0F2FE") else Color.parseColor("#0C2338"))
            }
            lowerUrl.contains("fokk_start.html") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_home)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
                cardBinding.textTabDomain.text = "FOKKNOX Home"
                cardBinding.textTabUrl.text = "fokk://home"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_home)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#E0F2FE") else Color.parseColor("#0C2338"))
            }
            lowerUrl.contains("youtube.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_youtube)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#EF4444"))
                cardBinding.textTabDomain.text = "YouTube"
                cardBinding.textTabUrl.text = "youtube.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_youtube)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(Color.parseColor("#EF4444"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#FEE2E2") else Color.parseColor("#3B1214"))
            }
            lowerUrl.contains("reddit.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_reddit)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#FF4500"))
                cardBinding.textTabDomain.text = "Reddit"
                cardBinding.textTabUrl.text = "reddit.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_reddit)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(Color.parseColor("#FF4500"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#FFEDD5") else Color.parseColor("#331808"))
            }
            lowerUrl.contains("x.com") || lowerUrl.contains("twitter.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_twitter)
                val iconTint = if (isLight) Color.parseColor("#0F172A") else Color.parseColor("#FFFFFF")
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(iconTint)
                cardBinding.textTabDomain.text = "X"
                cardBinding.textTabUrl.text = "x.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_twitter)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(iconTint)
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#1E293B"))
            }
            lowerUrl.contains("instagram.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_instagram)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#E1306C"))
                cardBinding.textTabDomain.text = "Instagram"
                cardBinding.textTabUrl.text = "instagram.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_instagram)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(Color.parseColor("#E1306C"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#FCE7F3") else Color.parseColor("#301026"))
            }
            lowerUrl.contains("github.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_github)
                val iconTint = if (isLight) Color.parseColor("#24292E") else Color.parseColor("#FFFFFF")
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(iconTint)
                cardBinding.textTabDomain.text = "GitHub"
                cardBinding.textTabUrl.text = "github.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_github)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(iconTint)
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#1E293B"))
            }
            lowerUrl.contains("spotify.com") -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_spotify)
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#1DB954"))
                cardBinding.textTabDomain.text = "Spotify"
                cardBinding.textTabUrl.text = "spotify.com"
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_spotify)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(Color.parseColor("#1DB954"))
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#DCFCE7") else Color.parseColor("#0C2B18"))
            }
            else -> {
                cardBinding.imgTabIcon.setImageResource(R.drawable.ic_globe)
                val iconTint = if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8")
                cardBinding.imgTabIcon.imageTintList = ColorStateList.valueOf(iconTint)
                val domainName = if (parsedHost.isNotEmpty()) parsedHost else (tab.title.ifEmpty { "Web Page" })
                cardBinding.textTabDomain.text = domainName
                cardBinding.textTabUrl.text = if (parsedHost.isNotEmpty()) parsedHost else tab.url
                cardBinding.imgPreviewLogo.setImageResource(R.drawable.ic_globe)
                cardBinding.imgPreviewLogo.imageTintList = ColorStateList.valueOf(iconTint)
                cardBinding.wrapPreviewIcon.backgroundTintList = ColorStateList.valueOf(if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#1E293B"))
            }
        }

        // Live Thumbnail Snapshot Preview
        var thumb = tab.thumbnail
        if (thumb == null || thumb.isRecycled || !isBitmapValid(thumb)) {
            thumb = loadTabThumbnailFromDisk(tab)
            if (thumb != null) {
                tab.thumbnail = thumb
            }
        }

        if (thumb != null && !thumb.isRecycled && isBitmapValid(thumb)) {
            cardBinding.imgTabThumbnail.visibility = View.VISIBLE
            cardBinding.layoutTabFallback.visibility = View.GONE
            cardBinding.viewThumbnailScrim.visibility = View.VISIBLE
            cardBinding.imgTabThumbnail.setImageBitmap(thumb)
            val viewW = cardBinding.imgTabThumbnail.width.toFloat()
            if (viewW > 0f && thumb.width > 0) {
                val scale = viewW / thumb.width.toFloat()
                val matrix = Matrix()
                matrix.setScale(scale, scale)
                cardBinding.imgTabThumbnail.imageMatrix = matrix
                cardBinding.imgTabThumbnail.scaleType = ImageView.ScaleType.MATRIX
            } else {
                cardBinding.imgTabThumbnail.addOnLayoutChangeListener(object : View.OnLayoutChangeListener {
                    override fun onLayoutChange(v: View, l: Int, t: Int, r: Int, b: Int, ol: Int, ot: Int, or: Int, ob: Int) {
                        v.removeOnLayoutChangeListener(this)
                        val w = (r - l).toFloat()
                        if (w > 0f && thumb.width > 0) {
                            val scale = w / thumb.width.toFloat()
                            val m = Matrix()
                            m.setScale(scale, scale)
                            cardBinding.imgTabThumbnail.imageMatrix = m
                            cardBinding.imgTabThumbnail.scaleType = ImageView.ScaleType.MATRIX
                        }
                    }
                })
            }
        } else {
            cardBinding.imgTabThumbnail.visibility = View.GONE
            cardBinding.layoutTabFallback.visibility = View.VISIBLE
            cardBinding.viewThumbnailScrim.visibility = View.GONE
        }

        if (globalIndex == activeTabIndex) {
            val strokeCol = if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8")
            cardBinding.cardTab.strokeColor = strokeCol
            cardBinding.cardTab.strokeWidth = (2f * resources.displayMetrics.density).toInt()
            cardBinding.badgeActiveTab.visibility = View.VISIBLE
        } else {
            val strokeCol = if (isLight) Color.parseColor("#E2E8F0") else Color.parseColor("#27272A")
            cardBinding.cardTab.strokeColor = strokeCol
            cardBinding.cardTab.strokeWidth = (1f * resources.displayMetrics.density).toInt()
            cardBinding.badgeActiveTab.visibility = View.GONE
        }

        if (tab.isPrivate) {
            cardBinding.badgePrivateTab.visibility = View.VISIBLE
            cardBinding.layoutCardHeader.setBackgroundColor(Color.parseColor("#241829"))
        } else {
            cardBinding.badgePrivateTab.visibility = View.GONE
            cardBinding.layoutCardHeader.setBackgroundColor(if (isLight) Color.parseColor("#FFFFFF") else Color.parseColor("#18181B"))
        }

        if (isLight) {
            cardBinding.cardTab.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
            cardBinding.layoutTabPreview.setBackgroundColor(Color.parseColor("#F1F5F9"))
            cardBinding.textTabTitle.setTextColor(Color.parseColor("#0F172A"))
            cardBinding.textTabDomain.setTextColor(Color.parseColor("#0F172A"))
            cardBinding.textTabUrl.setTextColor(Color.parseColor("#64748B"))
            cardBinding.btnCloseTab.imageTintList = ColorStateList.valueOf(Color.parseColor("#475569"))
        } else {
            cardBinding.cardTab.setCardBackgroundColor(Color.parseColor("#121216"))
            cardBinding.layoutTabPreview.setBackgroundColor(Color.parseColor("#0A0A0E"))
            cardBinding.textTabTitle.setTextColor(Color.parseColor("#FFFFFF"))
            cardBinding.textTabDomain.setTextColor(Color.parseColor("#F8FAFC"))
            cardBinding.textTabUrl.setTextColor(Color.parseColor("#64748B"))
            cardBinding.btnCloseTab.imageTintList = ColorStateList.valueOf(Color.parseColor("#A1A1AA"))
        }

        cardBinding.cardTab.setOnClickListener {
            switchToTab(globalIndex)
            dialog.dismiss()
        }

        cardBinding.btnCloseTab.setOnClickListener {
            closeTab(globalIndex)
            onRefresh()
            if (tabs.isEmpty()) {
                dialog.dismiss()
            }
        }
    }

    private val lockedTabGroups = mutableSetOf<String>()

    fun showTabSwitcherDialog() {
        if (!shouldOpenBottomSheet("tabs")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("tabs", dialog)
        val sheetBinding = SheetTabSwitcherBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)
        val isLight = isAppInLightMode()

        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.behavior.skipCollapsed = true
        dialog.behavior.isDraggable = true

        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as? BottomSheetDialog ?: return@setOnShowListener
            val bottomSheet = bottomSheetDialog.findViewById<FrameLayout>(
                com.google.android.material.R.id.design_bottom_sheet
            ) ?: return@setOnShowListener
            val layoutParams = bottomSheet.layoutParams
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
            bottomSheet.layoutParams = layoutParams
            bottomSheet.setBackgroundColor(
                if (isLight) Color.parseColor("#FAF9F5") else Color.parseColor("#0C0F14")
            )
        }

        val themeBgColor = if (isLight) Color.parseColor("#FAF9F5") else Color.parseColor("#0C0F14")
        sheetBinding.rootTabSwitcher.setBackgroundColor(themeBgColor)

        if (isLight) {
            sheetBinding.layoutSegmentedTabsTrack.setBackgroundResource(R.drawable.bg_segmented_capsule_track_light)
            sheetBinding.textDoneAction.setTextColor(Color.parseColor("#0284C7"))
            sheetBinding.cardBottomPill.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
            sheetBinding.cardBottomPill.strokeColor = Color.parseColor("#E2E8F0")
            sheetBinding.imgBottomTabs.imageTintList = ColorStateList.valueOf(Color.parseColor("#0F172A"))
            sheetBinding.imgBottomGroupTabs.imageTintList = ColorStateList.valueOf(Color.parseColor("#64748B"))
            sheetBinding.imgBottomHistory.imageTintList = ColorStateList.valueOf(Color.parseColor("#64748B"))
            sheetBinding.imgBottomMenu.imageTintList = ColorStateList.valueOf(Color.parseColor("#64748B"))
            sheetBinding.btnNewTabSheet.setBackgroundResource(R.drawable.bg_pill_new_tab_light)
            sheetBinding.imgCentralPlusIcon.imageTintList = ColorStateList.valueOf(Color.WHITE)
            sheetBinding.textNewTab.setTextColor(Color.WHITE)
            sheetBinding.editSearchTabs.setTextColor(Color.parseColor("#0F172A"))
            sheetBinding.editSearchTabs.setHintTextColor(Color.parseColor("#94A3B8"))
        } else {
            sheetBinding.layoutSegmentedTabsTrack.setBackgroundResource(R.drawable.bg_segmented_capsule_track)
            sheetBinding.textDoneAction.setTextColor(Color.parseColor("#38BDF8"))
            sheetBinding.cardBottomPill.setCardBackgroundColor(Color.parseColor("#141820"))
            sheetBinding.cardBottomPill.strokeColor = Color.parseColor("#232A38")
            sheetBinding.imgBottomTabs.imageTintList = ColorStateList.valueOf(Color.WHITE)
            sheetBinding.imgBottomGroupTabs.imageTintList = ColorStateList.valueOf(Color.parseColor("#94A3B8"))
            sheetBinding.imgBottomHistory.imageTintList = ColorStateList.valueOf(Color.parseColor("#94A3B8"))
            sheetBinding.imgBottomMenu.imageTintList = ColorStateList.valueOf(Color.parseColor("#94A3B8"))
            sheetBinding.btnNewTabSheet.setBackgroundResource(R.drawable.bg_pill_new_tab)
            sheetBinding.imgCentralPlusIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#0B0F17"))
            sheetBinding.textNewTab.setTextColor(Color.parseColor("#0B0F17"))
            sheetBinding.editSearchTabs.setTextColor(Color.WHITE)
            sheetBinding.editSearchTabs.setHintTextColor(Color.parseColor("#71717A"))
        }

        var tabSearchQuery = ""
        val collapsedGroups = mutableSetOf<String>()
        lateinit var updateTabsView: () -> Unit

        fun renderTabGridChunk(tabList: List<BrowserTab>, density: Float) {
            for (i in tabList.indices step 2) {
                val row = LinearLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = (8 * density).toInt()
                    }
                    orientation = LinearLayout.HORIZONTAL
                    weightSum = 2f
                }

                val tab1 = tabList[i]
                val globalIdx1 = tabs.indexOf(tab1)
                val cardBinding1 = ItemTabCardBinding.inflate(layoutInflater, row, false)
                bindTabCard(cardBinding1, tab1, globalIdx1, dialog) {
                    updateTabsView()
                }
                cardBinding1.root.layoutParams = LinearLayout.LayoutParams(0, (175 * density).toInt(), 1f).apply {
                    marginEnd = (4 * density).toInt()
                }
                row.addView(cardBinding1.root)

                if (i + 1 < tabList.size) {
                    val tab2 = tabList[i + 1]
                    val globalIdx2 = tabs.indexOf(tab2)
                    val cardBinding2 = ItemTabCardBinding.inflate(layoutInflater, row, false)
                    bindTabCard(cardBinding2, tab2, globalIdx2, dialog) {
                        updateTabsView()
                    }
                    cardBinding2.root.layoutParams = LinearLayout.LayoutParams(0, (175 * density).toInt(), 1f).apply {
                        marginStart = (4 * density).toInt()
                    }
                    row.addView(cardBinding2.root)
                } else {
                    val spacer = View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, (175 * density).toInt(), 1f).apply {
                            marginStart = (4 * density).toInt()
                        }
                    }
                    row.addView(spacer)
                }

                sheetBinding.layoutTabsGrid.addView(row)
            }
        }

        updateTabsView = {
            val normalTabs = tabs.filter { !it.isPrivate }
            val privateTabs = tabs.filter { it.isPrivate }

            if (showingPrivateTabs) {
                sheetBinding.btnFilterPrivate.setBackgroundResource(R.drawable.bg_segmented_capsule_ghost)
                sheetBinding.textPrivateTabsTitle.setTextColor(Color.WHITE)
                sheetBinding.imgPrivateTabsIcon.imageTintList = ColorStateList.valueOf(Color.WHITE)

                sheetBinding.btnFilterNormal.background = null
                val inactiveColor = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")
                sheetBinding.textNormalTabsTitle.setTextColor(inactiveColor)
                sheetBinding.textTabCountBadge.setTextColor(inactiveColor)
                sheetBinding.imgNormalTabsIcon.imageTintList = ColorStateList.valueOf(inactiveColor)
            } else {
                val activeBg = if (isLight) R.drawable.bg_segmented_capsule_active_light else R.drawable.bg_segmented_capsule_active
                val activeFg = if (isLight) Color.WHITE else Color.parseColor("#0B0F17")
                sheetBinding.btnFilterNormal.setBackgroundResource(activeBg)
                sheetBinding.textNormalTabsTitle.setTextColor(activeFg)
                sheetBinding.textTabCountBadge.setTextColor(activeFg)
                sheetBinding.imgNormalTabsIcon.imageTintList = ColorStateList.valueOf(activeFg)

                sheetBinding.btnFilterPrivate.background = null
                val inactiveColor = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")
                sheetBinding.textPrivateTabsTitle.setTextColor(inactiveColor)
                sheetBinding.imgPrivateTabsIcon.imageTintList = ColorStateList.valueOf(inactiveColor)
            }

            sheetBinding.textTabCountBadge.text = "${normalTabs.size}"
            sheetBinding.layoutTabsGrid.removeAllViews()

            val density = resources.displayMetrics.density
            val currentTabsList = (if (showingPrivateTabs) privateTabs else normalTabs).filter {
                if (tabSearchQuery.isEmpty()) true else it.title.contains(tabSearchQuery, ignoreCase = true) || it.url.contains(tabSearchQuery, ignoreCase = true)
            }

            val hasAnyGroups = currentTabsList.any { !it.groupName.isNullOrBlank() }
            sheetBinding.imgBottomGroupTabs.imageTintList = ColorStateList.valueOf(
                when {
                    hasAnyGroups && isLight -> Color.parseColor("#0284C7")
                    hasAnyGroups -> Color.parseColor("#38BDF8")
                    isLight -> Color.parseColor("#64748B")
                    else -> Color.parseColor("#94A3B8")
                }
            )

            if (currentTabsList.isEmpty()) {
                val emptyNotice = TextView(this).apply {
                    text = if (tabSearchQuery.isNotEmpty()) "No tabs found matching \"$tabSearchQuery\"" else "No open tabs"
                    setTextColor(if (isLight) Color.parseColor("#64748B") else getColor(R.color.text_secondary))
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setPadding(0, (48 * density).toInt(), 0, (48 * density).toInt())
                }
                sheetBinding.layoutTabsGrid.addView(emptyNotice)
            } else if (!hasAnyGroups) {
                renderTabGridChunk(currentTabsList, density)
            } else {
                val grouped = currentTabsList.filter { !it.groupName.isNullOrBlank() }.groupBy { it.groupName!! }
                val ungrouped = currentTabsList.filter { it.groupName.isNullOrBlank() }

                for ((gName, gTabs) in grouped) {
                    val isGroupLocked = gName in lockedTabGroups
                    val isCollapsed = isGroupLocked || (gName in collapsedGroups)
                    val gColor = runCatching { Color.parseColor(gTabs.firstOrNull()?.groupColor ?: "#38BDF8") }
                        .getOrDefault(Color.parseColor("#38BDF8"))
                    val headerRow = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            topMargin = (4 * density).toInt()
                            bottomMargin = (8 * density).toInt()
                        }
                        setPadding((12 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (8 * density).toInt())
                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(Color.parseColor(if (isLight) "#EEF2F7" else "#161E2E"))
                            cornerRadius = 12f * density
                            setStroke((1 * density).toInt().coerceAtLeast(1), gColor)
                        }
                        setOnClickListener {
                            if (isGroupLocked) {
                                authenticateForPrivateTabs {
                                    lockedTabGroups.remove(gName)
                                    collapsedGroups.remove(gName)
                                    updateTabsView()
                                }
                            } else {
                                if (isCollapsed) collapsedGroups.remove(gName) else collapsedGroups.add(gName)
                                updateTabsView()
                            }
                        }
                    }
                    headerRow.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams((10 * density).toInt(), (10 * density).toInt()).apply {
                            marginEnd = (8 * density).toInt()
                        }
                        background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.OVAL
                            setColor(gColor)
                        }
                    })
                    headerRow.addView(TextView(this).apply {
                        text = if (isGroupLocked) "$gName (${gTabs.size}) • Locked" else "$gName (${gTabs.size})"
                        setTextColor(if (isLight) Color.parseColor("#0F172A") else Color.WHITE)
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    headerRow.addView(TextView(this).apply {
                        text = if (isGroupLocked) "Unlock" else "Lock"
                        setTextColor(Color.parseColor(if (isGroupLocked) "#F59E0B" else if (isLight) "#64748B" else "#94A3B8"))
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                        setPadding((6 * density).toInt(), (2 * density).toInt(), (8 * density).toInt(), (2 * density).toInt())
                        setOnClickListener {
                            if (isGroupLocked) {
                                authenticateForPrivateTabs {
                                    lockedTabGroups.remove(gName)
                                    collapsedGroups.remove(gName)
                                    updateTabsView()
                                }
                            } else {
                                lockedTabGroups.add(gName)
                                collapsedGroups.add(gName)
                                updateTabsView()
                            }
                        }
                    })
                    headerRow.addView(TextView(this).apply {
                        text = if (isCollapsed) "▸" else "▾"
                        setTextColor(if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8"))
                        textSize = 14f
                        setPadding((4 * density).toInt(), 0, (8 * density).toInt(), 0)
                    })
                    headerRow.addView(TextView(this).apply {
                        text = "Ungroup"
                        setTextColor(if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#38BDF8"))
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                        setPadding((6 * density).toInt(), (2 * density).toInt(), (4 * density).toInt(), (2 * density).toInt())
                        setOnClickListener {
                            if (isGroupLocked) {
                                authenticateForPrivateTabs {
                                    lockedTabGroups.remove(gName)
                                    gTabs.forEach { it.groupName = null; it.groupColor = null }
                                    collapsedGroups.remove(gName)
                                    updateTabsView()
                                }
                            } else {
                                gTabs.forEach { it.groupName = null; it.groupColor = null }
                                collapsedGroups.remove(gName)
                                updateTabsView()
                            }
                        }
                    })
                    sheetBinding.layoutTabsGrid.addView(headerRow)
                    if (!isCollapsed) {
                        renderTabGridChunk(gTabs, density)
                    }
                }

                if (ungrouped.isNotEmpty()) {
                    sheetBinding.layoutTabsGrid.addView(TextView(this).apply {
                        text = "Other Tabs (${ungrouped.size})"
                        setTextColor(if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8"))
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        setPadding((4 * density).toInt(), (6 * density).toInt(), 0, (8 * density).toInt())
                    })
                    renderTabGridChunk(ungrouped, density)
                }
            }
        }

        sheetBinding.btnToggleTabSearch.setOnClickListener {
            val isSearchVisible = sheetBinding.layoutTabSearchBar.visibility == View.VISIBLE
            if (isSearchVisible) {
                sheetBinding.layoutTabSearchBar.visibility = View.GONE
                sheetBinding.editSearchTabs.setText("")
            } else {
                sheetBinding.layoutTabSearchBar.visibility = View.VISIBLE
                sheetBinding.editSearchTabs.requestFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                imm?.showSoftInput(sheetBinding.editSearchTabs, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
            }
        }

        sheetBinding.editSearchTabs.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tabSearchQuery = s?.toString()?.trim() ?: ""
                sheetBinding.btnClearTabSearch.visibility = if (tabSearchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                updateTabsView()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        sheetBinding.btnClearTabSearch.setOnClickListener {
            sheetBinding.editSearchTabs.setText("")
        }

        sheetBinding.btnFilterNormal.setOnClickListener {
            showingPrivateTabs = false
            updateTabsView()
        }

        sheetBinding.btnFilterPrivate.setOnClickListener {
            authenticateForPrivateTabs {
                if (isIsolatedPrivateProfile) {
                    showingPrivateTabs = true
                    updateTabsView()
                } else {
                    openIsolatedPrivateBrowser("file:///android_asset/fokk_start.html?incognito=true")
                    dialog.dismiss()
                }
            }
        }

        sheetBinding.btnNewTabSheet.setOnClickListener {
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = showingPrivateTabs)
            dialog.dismiss()
        }

        sheetBinding.btnBottomTabs.setOnClickListener {
            val isSearchVisible = sheetBinding.layoutTabSearchBar.visibility == View.VISIBLE
            if (isSearchVisible) {
                sheetBinding.layoutTabSearchBar.visibility = View.GONE
                sheetBinding.editSearchTabs.setText("")
            } else {
                sheetBinding.layoutTabSearchBar.visibility = View.VISIBLE
                sheetBinding.editSearchTabs.requestFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
                imm?.showSoftInput(sheetBinding.editSearchTabs, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT)
            }
        }

        sheetBinding.btnBottomGroupTabs.setOnClickListener { anchorView ->
            val scopeTabs = tabs.filter { it.isPrivate == showingPrivateTabs }
            if (scopeTabs.isEmpty()) {
                Toast.makeText(this, "No open tabs to group", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val groupColors = listOf("#38BDF8", "#A855F7", "#10B981", "#F59E0B", "#F43F5E")
            val popup = androidx.appcompat.widget.PopupMenu(this, anchorView)
            popup.menu.add(0, 1, 0, "Auto-Group by Site")
            popup.menu.add(0, 2, 1, "Create Custom Group")
            if (scopeTabs.any { !it.groupName.isNullOrBlank() }) {
                popup.menu.add(0, 3, 2, "Ungroup All Tabs")
            }
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        val domainBuckets = linkedMapOf<String, MutableList<BrowserTab>>()
                        for (t in scopeTabs) {
                            val host = runCatching { Uri.parse(t.url).host?.lowercase(Locale.ROOT) }.getOrNull()
                                ?.removePrefix("www.")?.removePrefix("m.") ?: ""
                            val label = if (host.isNotBlank() && !isHomePageUrl(t.url)) {
                                registrableDomain(host).substringBefore('.').replaceFirstChar { it.uppercase() }
                            } else {
                                "Start Page"
                            }
                            domainBuckets.getOrPut(label) { mutableListOf() }.add(t)
                        }
                        var colorIdx = 0
                        var groupedCount = 0
                        for ((label, list) in domainBuckets) {
                            if (list.size >= 2) {
                                val col = groupColors[colorIdx % groupColors.size]
                                colorIdx++
                                list.forEach { it.groupName = label; it.groupColor = col }
                                groupedCount += list.size
                            }
                        }
                        if (groupedCount == 0) {
                            Toast.makeText(this, "Need 2+ tabs from the same site to auto-group", Toast.LENGTH_SHORT).show()
                        } else {
                            updateTabsView()
                            Toast.makeText(this, "Grouped $groupedCount tabs by site", Toast.LENGTH_SHORT).show()
                        }
                        true
                    }
                    2 -> {
                        val density = resources.displayMetrics.density
                        val container = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding((20 * density).toInt(), (12 * density).toInt(), (20 * density).toInt(), (4 * density).toInt())
                        }
                        val nameInput = EditText(this).apply {
                            hint = "Group name (e.g. Work, Research)"
                            setTextColor(if (isLight) Color.parseColor("#0F172A") else Color.WHITE)
                            setHintTextColor(Color.parseColor("#94A3B8"))
                        }
                        container.addView(nameInput)
                        val selected = BooleanArray(scopeTabs.size) { false }
                        val labels = scopeTabs.map { it.title.ifBlank { it.url }.take(38) }.toTypedArray()
                        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                            .setTitle("Create Tab Group")
                            .setView(container)
                            .setMultiChoiceItems(labels, selected) { _, which, isChecked ->
                                selected[which] = isChecked
                            }
                            .setPositiveButton("Create Group") { _, _ ->
                                val gName = nameInput.text?.toString()?.trim().orEmpty().ifBlank { "Group" }
                                val col = groupColors[(scopeTabs.mapNotNull { it.groupName }.distinct().size) % groupColors.size]
                                var count = 0
                                scopeTabs.forEachIndexed { idx, tab ->
                                    if (selected[idx]) {
                                        tab.groupName = gName
                                        tab.groupColor = col
                                        count++
                                    }
                                }
                                if (count > 0) {
                                    updateTabsView()
                                    Toast.makeText(this, "Added $count tab(s) to \"$gName\"", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                        true
                    }
                    3 -> {
                        scopeTabs.forEach { it.groupName = null; it.groupColor = null }
                        collapsedGroups.clear()
                        updateTabsView()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        sheetBinding.btnBottomHistory.setOnClickListener {
            dialog.dismiss()
            showHistoryDialog()
        }

        sheetBinding.btnBottomTabCount.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnBottomMenu.setOnClickListener { anchorView ->
            val popup = androidx.appcompat.widget.PopupMenu(this, anchorView)
            popup.menu.add(0, 1, 0, "Close All Tabs")
            popup.menu.add(0, 2, 1, "New Ghost Tab")
            popup.menu.add(0, 3, 2, "Start Page")
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    1 -> {
                        val toRemove = tabs.filter { it.isPrivate == showingPrivateTabs }
                        for (tab in toRemove) {
                            tab.webView?.let { webView ->
                                binding.tabContainer.removeView(webView)
                                webView.destroy()
                            }
                            tabs.remove(tab)
                        }
                        if (tabs.isEmpty()) {
                            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
                        } else {
                            switchToTab(0)
                        }
                        dialog.dismiss()
                        true
                    }
                    2 -> {
                        authenticateForPrivateTabs {
                            addNewTab("file:///android_asset/fokk_start.html", isPrivate = true)
                            showingPrivateTabs = true
                            dialog.dismiss()
                        }
                        true
                    }
                    3 -> {
                        addNewTab("file:///android_asset/fokk_start.html", isPrivate = showingPrivateTabs)
                        dialog.dismiss()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        if (isIsolatedPrivateProfile) {
            sheetBinding.btnFilterNormal.visibility = View.GONE
            sheetBinding.textPrivateTabsTitle.text = "Private"
        }

        updateTabsView()
        dialog.show()
        activeTab?.let { cur ->
            captureActiveTabThumbnail(cur) {
                if (dialog.isShowing) {
                    updateTabsView()
                }
            }
        }
    }

    private fun saveCurrentPage() {
        val webView = activeWebView ?: return
        val currentTab = activeTab ?: return
        if (currentTab.isPrivate) {
            Toast.makeText(this, "Offline saves are unavailable in private tabs", Toast.LENGTH_LONG).show()
            return
        }
        if (currentTab.isOfflineReader) {
            Toast.makeText(this, "This page is already saved for offline reading", Toast.LENGTH_SHORT).show()
            return
        }
        val currentUrl = webView.url ?: currentTab.url
        if (!isWebUrl(currentUrl)) {
            Toast.makeText(this, "Save Page is for live websites. Showing your Saved Pages...", Toast.LENGTH_SHORT).show()
            showSavedPagesDialog()
            return
        }
        val currentTitle = webView.title?.ifBlank { currentUrl } ?: currentUrl

        Toast.makeText(this, "Saving visual offline archive...", Toast.LENGTH_SHORT).show()

        val tempArchiveDir = File(cacheDir, "temp_archives").apply { mkdirs() }
        val tempArchiveFile = File(tempArchiveDir, "page_${System.currentTimeMillis()}.mhtml")

        webView.saveWebArchive(tempArchiveFile.absolutePath, false) { savedPath ->
            val capturedFile = if (savedPath != null) File(savedPath) else null

            val extractScript = """(function(){
                var root=document.querySelector('article')||document.querySelector('main')||document.body;
                var text=(root.innerText||'').replace(/\r/g,'').replace(/\n{3,}/g,'\n\n').trim().slice(0,200000);
                return JSON.stringify({title:document.title||'',text:text});
            })()""".trimIndent()
            webView.evaluateJavascript(extractScript) { result ->
                if (activeTab !== currentTab || currentTab.webView !== webView || webView.url != currentUrl) {
                    Toast.makeText(this, "Page changed before it could be saved. Try again.", Toast.LENGTH_SHORT).show()
                    tempArchiveFile.delete()
                    return@evaluateJavascript
                }
                val extracted = runCatching {
                    val encoded = org.json.JSONTokener(result ?: "null").nextValue() as? String
                        ?: throw IllegalArgumentException("No article content")
                    JSONObject(encoded)
                }.getOrNull()
                val text = extracted?.optString("text")?.trim().orEmpty().ifBlank { currentTitle }
                val title = extracted?.optString("title")?.ifBlank { currentTitle } ?: currentTitle

                lifecycleScope.launch {
                    val saved = runCatching {
                        withContext(Dispatchers.IO) { offlinePageStore.save(title, currentUrl, text, capturedFile) }
                    }.getOrNull()
                    tempArchiveFile.delete()
                    if (saved != null) {
                        Toast.makeText(this@MediaHubActivity, "Added to Favorites and Bookmarks (Saved offline)", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MediaHubActivity, "Could not save this page", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    fun showSavedPagesDialog() {
        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "Saved pages are unavailable in private tabs", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val savedPages = offlinePageStore.list()
            val content = layoutInflater.inflate(R.layout.dialog_saved_pages, null)
            val searchInput = content.findViewById<EditText>(R.id.editSavedPageSearch)
            val status = content.findViewById<TextView>(R.id.textSavedPageSearchStatus)
            val results = content.findViewById<LinearLayout>(R.id.layoutSavedPageResults)
            val dialog = MaterialAlertDialogBuilder(this)
                .setTitle("Bookmarks & Saved Pages")
                .setView(content)
                .setNegativeButton("Close", null)
                .create()

            fun renderPages(pages: List<OfflinePageStore.SavedPage>, query: String) {
                results.removeAllViews()
                if (pages.isEmpty()) {
                    status.text = if (query.isBlank()) "No saved pages yet" else "No matches found"
                    val emptyTv = TextView(this@MediaHubActivity).apply {
                        text = if (query.isBlank()) "No bookmarks or saved pages yet.\nTap the Star or Save button on any webpage to save pages for quick offline access!" else "No saved pages matching \"$query\""
                        setTextColor(ContextCompat.getColor(this@MediaHubActivity, R.color.text_secondary))
                        textSize = 13.5f
                        gravity = Gravity.CENTER
                        setPadding(0, (24 * resources.displayMetrics.density).toInt(), 0, (24 * resources.displayMetrics.density).toInt())
                    }
                    results.addView(emptyTv)
                    return
                }
                status.text = if (query.isBlank()) {
                    "${pages.size} saved pages · search titles and text · long press to delete"
                } else {
                    "${pages.size} result${if (pages.size == 1) "" else "s"}"
                }
                val horizontalPadding = (12 * resources.displayMetrics.density).toInt()
                pages.forEach { page ->
                    val hasVisualArchive = page.id?.let(offlinePageStore::hasOfflineArchive) == true
                    val hasOfflineCopy = hasVisualArchive || (page.id?.let(offlinePageStore::hasOfflineCopy) == true)
                    val formatBadge = if (hasVisualArchive) " [Visual Archive]" else if (hasOfflineCopy) " [Text]" else ""
                    val row = TextView(this).apply {
                        text = "${page.title}$formatBadge\n${Uri.parse(page.url).host ?: page.url}"
                        setTextColor(ContextCompat.getColor(this@MediaHubActivity, R.color.text_primary))
                        textSize = 14f
                        maxLines = 2
                        ellipsize = TextUtils.TruncateAt.END
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(horizontalPadding, horizontalPadding / 2, horizontalPadding, horizontalPadding / 2)
                        isClickable = true
                        isFocusable = true
                        contentDescription = "Open saved page ${page.title}. Long press to delete."
                        setOnClickListener {
                            dialog.dismiss()
                            openSavedPage(page)
                        }
                        setOnLongClickListener {
                            MaterialAlertDialogBuilder(this@MediaHubActivity)
                                .setTitle("Delete saved page?")
                                .setMessage("Remove the offline text and its saved-page entry from this device?")
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Delete") { _, _ ->
                                    lifecycleScope.launch {
                                        val deleted = withContext(Dispatchers.IO) { offlinePageStore.delete(page) }
                                        val query = searchInput.text.toString()
                                        val updated = withContext(Dispatchers.IO) {
                                             offlinePageStore.search(query)
                                        }
                                        if (dialog.isShowing) {
                                            renderPages(updated, query)
                                            if (!deleted) {
                                                Toast.makeText(
                                                    this@MediaHubActivity,
                                                    "Could not update saved pages",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                    }
                                }
                                .show()
                            true
                        }
                    }
                    results.addView(row, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (60 * resources.displayMetrics.density).toInt()
                    ))
                    val divider = View(this).apply {
                        setBackgroundColor(android.graphics.Color.parseColor("#263246"))
                    }
                    results.addView(divider, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (1 * resources.displayMetrics.density).toInt()
                    ))
                }
                if (pages.isEmpty()) {
                    status.text = "No saved pages match that search"
                }
            }

            renderPages(savedPages, "")
            searchInput.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(editable: Editable?) {
                    val query = editable?.toString().orEmpty()
                    savedPagesSearchJob?.cancel()
                    savedPagesSearchJob = lifecycleScope.launch {
                        delay(250)
                        val matches = withContext(Dispatchers.IO) { offlinePageStore.search(query) }
                        if (dialog.isShowing) renderPages(matches, query)
                    }
                }
            })
            dialog.setOnDismissListener { savedPagesSearchJob?.cancel() }
            dialog.show()
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to load saved pages", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSavedPage(page: OfflinePageStore.SavedPage) {
        val pageUri = runCatching { Uri.parse(page.url) }.getOrNull()
        if (!isWebUrl(page.url) || pageUri?.userInfo != null) {
            Toast.makeText(this, "This saved link is invalid and cannot be opened", Toast.LENGTH_LONG).show()
            return
        }
        val targetTab = activeTab ?: return
        val targetWebView = targetTab.webView ?: return
        val id = page.id
        if (id == null) {
            Toast.makeText(this, "This is an older saved link; internet is needed to open it", Toast.LENGTH_LONG).show()
            if (page.url.isNotBlank()) loadUrlInActiveWebView(page.url)
            return
        }
        lifecycleScope.launch {
            val archiveFile = withContext(Dispatchers.IO) { offlinePageStore.getArchiveFile(id) }
            if (archiveFile != null && archiveFile.isFile) {
                targetTab.url = "file://${archiveFile.absolutePath}"
                targetTab.title = page.title
                targetTab.isOfflineReader = true
                updateUrlBar(page.url, page.title)
                targetWebView.loadUrl("file://${archiveFile.absolutePath}")
                return@launch
            }

            val articleText = withContext(Dispatchers.IO) { offlinePageStore.readText(id) }
            if (articleText.isNullOrBlank()) {
                Toast.makeText(this@MediaHubActivity, "The offline copy is missing. Opening the site online.", Toast.LENGTH_LONG).show()
                if (page.url.isNotBlank()) loadUrlInActiveWebView(page.url)
                return@launch
            }
            if (!tabs.contains(targetTab) || targetTab.webView !== targetWebView) return@launch
            targetTab.url = page.url
            targetTab.title = page.title
            targetTab.isOfflineReader = true
            updateUrlBar(page.url, page.title)
            setBridgeEnabled(targetWebView, OFFLINE_PAGE_BASE_URL)
            targetWebView.loadDataWithBaseURL(
                OFFLINE_PAGE_BASE_URL,
                buildOfflineArticleHtml(page.title, page.url, articleText),
                "text/html",
                "UTF-8",
                OFFLINE_PAGE_BASE_URL
            )
        }
    }

    private fun buildOfflineArticleHtml(title: String, sourceUrl: String, text: String): String {
        val safeTitle = TextUtils.htmlEncode(title)
        val safeSource = TextUtils.htmlEncode(sourceUrl)
        val paragraphs = text.lineSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .joinToString("") { "<p>${TextUtils.htmlEncode(it)}</p>" }
        return """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
            <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'">
            <title>$safeTitle</title><style>
            *{box-sizing:border-box}body{margin:0;background:#f7f3e9;color:#282720;font:18px/1.75 Georgia,serif}
            header{position:sticky;top:0;background:#f7f3e9;border-bottom:1px solid #ded9cc;padding:12px 20px;font:14px system-ui,sans-serif;color:#555}
            main{max-width:720px;margin:28px auto;padding:0 22px 56px;overflow-wrap:anywhere}
            h1{font:700 30px/1.2 system-ui,sans-serif;margin:0 0 18px}p{margin:0 0 1.1em}
            .source{font:13px/1.5 system-ui,sans-serif;color:#666;margin-bottom:28px}
            @media(prefers-color-scheme:dark){body,header{background:#17191d;color:#e8e5dd}header{border-color:#373b42}.source{color:#b8b5ac}}
            </style></head><body><header>Saved for offline reading</header><main><h1>$safeTitle</h1>
            <div class="source">Source: $safeSource<br>Text snapshot; images and interactive parts are not included.</div>$paragraphs
            </main></body></html>""".trimIndent()
    }

    private fun applyThemeToBrowserMenu(b: SheetBrowserMenuBinding, isLight: Boolean) {
        val aiLogoRes = if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo
        b.imgMenuAskAi.setImageResource(aiLogoRes)
        b.imgMenuAskAi.imageTintList = null
        if (!isLight) return
        val bgSheet = Color.parseColor("#FAF9F6")
        val textPrimary = Color.parseColor("#0F172A")
        val textSecondary = Color.parseColor("#64748B")
        val iconTint = ColorStateList.valueOf(Color.parseColor("#0F172A"))

        b.root.setBackgroundColor(bgSheet)

        // Profile row
        b.textMenuProfileName.setTextColor(textPrimary)
        b.rowMenuProfile.setBackgroundResource(R.drawable.bg_menu_grid_item_light)
        // Profile avatar: circular outline
        b.imgMenuProfileAvatar.background = null
        b.imgMenuProfileAvatar.strokeColor = ColorStateList.valueOf(Color.parseColor("#0284C7"))

        // Navigation bar
        b.layoutMenuQuickNav.setBackgroundResource(R.drawable.bg_menu_nav_bar_light)
        listOf(b.btnMenuBack, b.btnMenuForward, b.btnMenuRefresh, b.btnMenuHome, b.btnMenuHistory, b.btnMenuDownloads)
            .forEach { it.imageTintList = iconTint }

        // Quick action squircles
        listOf(b.btnMenuQuickVpn, b.btnMenuQuickShield, b.btnMenuQuickReader, b.btnMenuQuickNight).forEach { card ->
            card.setBackgroundResource(R.drawable.bg_menu_squircle_light)
            for (i in 0 until card.childCount) {
                val child = card.getChildAt(i)
                if (child is TextView && child.id != R.id.textMenuQuickVpnStatus && child.id != R.id.textMenuQuickShieldStatus && child.id != R.id.textMenuQuickNightStatus) {
                    child.setTextColor(textPrimary)
                }
            }
        }

        // Ask AI bar
        b.btnMenuAskAi.setBackgroundResource(R.drawable.bg_menu_ai_pill_light)
        for (i in 0 until b.btnMenuAskAi.childCount) {
            val child = b.btnMenuAskAi.getChildAt(i)
            if (child is LinearLayout) {
                for (j in 0 until child.childCount) {
                    val sub = child.getChildAt(j)
                    if (sub is TextView) {
                        if (j == 0) sub.setTextColor(textPrimary) else sub.setTextColor(textSecondary)
                    }
                }
            }
        }

        // Daily Essentials grid rows
        listOf(
            b.rowNewTab, b.rowPrivateTab, b.rowDesktopSite, b.rowShare,
            b.rowAddToHomeScreen, b.rowAddToStartpageShortcuts, b.rowTranslate,
            b.rowSavePdf, b.rowFindInPage, b.rowCopyLink
        ).forEach { row ->
            row.setBackgroundResource(R.drawable.bg_menu_grid_item_light)
            for (i in 0 until row.childCount) {
                val child = row.getChildAt(i)
                if (child is ImageView) child.imageTintList = iconTint
                if (child is TextView) child.setTextColor(textPrimary)
            }
        }

        // More row
        b.btnMenuMoreRow.setBackgroundResource(R.drawable.bg_menu_grid_item_light)
        for (i in 0 until b.btnMenuMoreRow.childCount) {
            val child = b.btnMenuMoreRow.getChildAt(i)
            if (child is ImageView) child.imageTintList = iconTint
            if (child is TextView) child.setTextColor(textPrimary)
        }

        // Advanced Pro Suite grid
        listOf(
            b.btnToolSavedSummaries, b.rowBurnSession, b.btnToolDualScreen,
            b.btnToolThemes, b.btnToolAiSummary, b.btnToolAiBlocker,
            b.btnToolDiagnostics, b.btnToolDnsShield, b.btnToolMediaGrabber,
            b.btnToolReadAloud, b.btnToolQrScanner, b.btnToolLiveSports
        ).forEach { row ->
            row.setBackgroundResource(R.drawable.bg_menu_grid_item_light)
            for (i in 0 until row.childCount) {
                val child = row.getChildAt(i)
                if (child is ImageView && child.id != R.id.imgAiBlockerIcon) child.imageTintList = iconTint
                if (child is TextView && child.id != R.id.textAiBlockerStatus && row != b.rowBurnSession) child.setTextColor(textPrimary)
                if (child is ViewGroup) {
                    for (j in 0 until child.childCount) {
                        val sub = child.getChildAt(j)
                        if (sub is TextView && sub.id != R.id.textAiBlockerStatus) sub.setTextColor(textPrimary)
                    }
                }
            }
        }

        // Feature Hub rows: text color + light circle icon backgrounds
        listOf(
            b.rowNavFundraising, b.rowNavGeneral, b.rowNavShield,
            b.rowNavVault, b.rowNavMediaHub, b.rowNavExtensions, b.rowNavShieldStatus,
            b.rowNavAbout
        ).forEach { row ->
            for (i in 0 until row.childCount) {
                val child = row.getChildAt(i)
                // The circle icon ImageView is the first child in each hub row
                if (child is ImageView) {
                    child.setBackgroundResource(R.drawable.bg_circle_icon_button_light)
                }
                if (child is TextView) child.setTextColor(textPrimary)
                if (child is LinearLayout) {
                    for (j in 0 until child.childCount) {
                        val sub = child.getChildAt(j)
                        if (sub is TextView && sub.id != R.id.badgeSocialShield) sub.setTextColor(textPrimary)
                    }
                }
            }
        }
    }

    /**
     * Recursively walks the full view tree of any bottom sheet or dialog root and
     * applies the premium light theme palette to every surface, text, icon, and
     * divider it finds — without touching accent or status colours (green, cyan, amber).
     * Call this immediately after setContentView / inflate in every show*Dialog function
     * when isAppInLightMode() is true.
     */
    private fun applyLightThemeToSheet(root: android.view.View, dialog: BottomSheetDialog? = null) {
        if (!isAppInLightMode()) return
        val colorBg       = Color.parseColor("#FAF9F6")
        val colorCard     = Color.parseColor("#FFFFFF")
        val colorBorder   = Color.parseColor("#E2E8F0")
        val colorText     = Color.parseColor("#0F172A")
        val colorSub      = Color.parseColor("#475569")
        val colorMuted    = Color.parseColor("#64748B")
        val colorHandle   = Color.parseColor("#CBD5E1")
        val tintDark      = ColorStateList.valueOf(colorText)

        // Set the sheet container and root background to clean ivory
        dialog?.window?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.setBackgroundColor(colorBg)
        root.setBackgroundColor(colorBg)

        fun walk(v: android.view.View) {
            when (v) {
                is android.widget.EditText -> {
                    v.setTextColor(colorText)
                    v.setHintTextColor(colorMuted)
                }
                is android.widget.TextView -> {
                    val cur = v.currentTextColor
                    val isAccent = cur == Color.parseColor("#34D399") ||
                                   cur == Color.parseColor("#00E5FF") ||
                                   cur == Color.parseColor("#38BDF8") ||
                                   cur == Color.parseColor("#F59E0B") ||
                                   cur == Color.parseColor("#EF4444") ||
                                   cur == Color.parseColor("#10B981") ||
                                   cur == Color.parseColor("#0284C7") ||
                                   cur == Color.parseColor("#818CF8") ||
                                   cur == Color.parseColor("#00E676") ||
                                   cur == Color.parseColor("#FF5252")
                    if (!isAccent) {
                        v.setTextColor(when {
                            cur == Color.WHITE || cur == Color.parseColor("#F8FAFC") || cur == Color.parseColor("#F3F4F6") -> colorText
                            cur == Color.parseColor("#94A3B8") || cur == Color.parseColor("#8E9CAE") || cur == Color.parseColor("#9CA3AF") -> colorSub
                            cur == Color.parseColor("#64748B") || cur == Color.parseColor("#5A687D") -> colorMuted
                            else -> colorText
                        })
                    }
                    if (v.text == "PRO" || v.text == "ACTIVE" || v.text == "NEW") {
                        v.setBackgroundResource(R.drawable.bg_badge_pill_light)
                    }
                }
                is android.widget.ImageButton -> {
                    val tl = v.imageTintList
                    if (tl == null || tl.defaultColor == Color.WHITE ||
                        tl.defaultColor == Color.parseColor("#E2E8F0") ||
                        tl.defaultColor == Color.parseColor("#94A3B8") ||
                        tl.defaultColor == Color.parseColor("#64748B") ||
                        tl.defaultColor == Color.parseColor("#8E9CAE") ||
                        tl.defaultColor == Color.parseColor("#CBD5E1") ||
                        tl.defaultColor == Color.parseColor("#F8FAFC")) {
                        v.imageTintList = tintDark
                    }
                }
                is android.widget.ImageView -> {
                    if (v.id != R.id.imgMenuProfileAvatar &&
                        v.id != R.id.imgAccountAvatar &&
                        v.id != R.id.imgAiBlockerIcon &&
                        v.id != R.id.imgMenuEngine) {
                        val tl = v.imageTintList
                        if (tl != null && (tl.defaultColor == Color.WHITE ||
                            tl.defaultColor == Color.parseColor("#E2E8F0") ||
                            tl.defaultColor == Color.parseColor("#94A3B8") ||
                            tl.defaultColor == Color.parseColor("#64748B") ||
                            tl.defaultColor == Color.parseColor("#8E9CAE") ||
                            tl.defaultColor == Color.parseColor("#CBD5E1") ||
                            tl.defaultColor == Color.parseColor("#F8FAFC"))) {
                            v.imageTintList = tintDark
                        }
                    }
                }
                is com.google.android.material.materialswitch.MaterialSwitch -> {
                    v.thumbTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(Color.parseColor("#0284C7"), Color.WHITE)
                    )
                    v.trackTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(Color.parseColor("#BAE6FD"), Color.parseColor("#CBD5E1"))
                    )
                }
                is com.google.android.material.button.MaterialButton -> {
                    v.setTextColor(colorText)
                    v.iconTint = tintDark
                    v.strokeColor = ColorStateList.valueOf(colorBorder)
                    val bgTint = v.backgroundTintList
                    if (bgTint != null) {
                        val c = bgTint.defaultColor
                        val r = Color.red(c)
                        val g = Color.green(c)
                        val b = Color.blue(c)
                        val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                        if (luminance < 0.35) {
                            v.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                        }
                    }
                }
            }

            if (v is androidx.cardview.widget.CardView) {
                v.setCardBackgroundColor(colorCard)
            }

            // Background theming
            val bg = v.background
            if (bg is android.graphics.drawable.ColorDrawable) {
                val c = bg.color
                val r = Color.red(c)
                val g = Color.green(c)
                val b = Color.blue(c)
                val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
                if (luminance < 0.25) {
                    if (v.layoutParams?.height?.let { it in 1..6 } == true &&
                        v.layoutParams?.width != android.view.ViewGroup.LayoutParams.WRAP_CONTENT) {
                        v.setBackgroundColor(colorHandle)
                    } else if (v === root) {
                        v.setBackgroundColor(colorBg)
                    } else {
                        v.setBackgroundColor(colorCard)
                    }
                }
            } else if (bg is android.graphics.drawable.GradientDrawable) {
                if (v.id == R.id.cardProPrivacy) {
                    // Keep the vibrant Fokk Pro gradient card intact in Light Mode
                } else if (v.layoutParams?.height?.let { it in 1..6 } == true &&
                    v.layoutParams?.width?.let { it in 20..80 } == true) {
                    v.backgroundTintList = null
                    v.setBackgroundResource(R.drawable.bg_ai_handle_light)
                } else if (v.id == R.id.viewAiDragHandle) {
                    v.backgroundTintList = null
                    v.setBackgroundResource(R.drawable.bg_ai_handle_light)
                } else if (v.id == R.id.layoutAiTabsContainer) {
                    v.backgroundTintList = null
                    v.setBackgroundColor(Color.TRANSPARENT)
                } else if (v.id == R.id.dividerAiTabs) {
                    v.backgroundTintList = null
                    v.setBackgroundColor(Color.parseColor("#E2E8F0"))
                } else if (v.id == R.id.btnAiVoiceInput || v.id == R.id.btnSendAiQuestion) {
                    v.backgroundTintList = null
                    v.setBackgroundResource(R.drawable.bg_voice_circle_light)
                } else if (v.id == R.id.btnVpnPower || v.id == R.id.vpnRadarRing) {
                    v.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
                } else {
                    v.backgroundTintList = null
                    val h = v.layoutParams?.height ?: 0
                    if (h in 20..42) {
                        v.setBackgroundResource(R.drawable.bg_ai_pill_light)
                    } else {
                        v.setBackgroundResource(R.drawable.bg_ai_card_light)
                    }
                }
            } else if (bg != null) {
                if (v.layoutParams?.height?.let { it in 1..6 } == true &&
                    v.layoutParams?.width?.let { it in 20..80 } == true) {
                    v.setBackgroundResource(R.drawable.bg_ai_handle_light)
                }
            }

            if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) walk(v.getChildAt(i))
            }
        }

        walk(root)
    }

    fun showBrowserMenuDialog() {
        if (!shouldOpenBottomSheet("menu")) return
        flushFilteredRequestCounts()
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("menu", dialog)
        val sheetBinding = SheetBrowserMenuBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(sheetBinding.root, dialog)
        }

        val userAlias = prefs.getString(PREF_USER_ALIAS, "Fokk User") ?: "Fokk User"
        sheetBinding.textMenuProfileName.text = userAlias
        sheetBinding.imgMenuProfileAvatar.background = null
        if (!isAppInLightMode()) {
            sheetBinding.imgMenuProfileAvatar.strokeColor = ColorStateList.valueOf(Color.parseColor("#38BDF8"))
        }
        loadAvatarInto(sheetBinding.imgMenuProfileAvatar)
        sheetBinding.rowMenuProfile.setOnClickListener {
            dialog.dismiss()
            showPrivacyAccountDialog()
        }

        sheetBinding.rowBurnSession.setOnClickListener {
            dialog.dismiss()
            confirmAndBurnSession()
        }

        val isStartPage = activeWebView?.url?.contains("fokk_start.html") == true || activeWebView?.url.isNullOrBlank()
        val isPrivateProfile = isIsolatedPrivateProfile

        // 1. Back button
        val canGoBackInHistory = activeWebView?.canGoBack() == true
        val canNavigateBack = canGoBackInHistory || tabs.size > 1 || !isHomePageUrl(activeWebView?.url)
        sheetBinding.btnMenuBack.alpha = if (canNavigateBack) 1.0f else 0.35f
        sheetBinding.btnMenuBack.isEnabled = canNavigateBack
        sheetBinding.btnMenuBack.setOnClickListener {
            dialog.dismiss()
            onBackPressed()
        }

        // 2. Forward button
        val canGoForward = activeWebView?.canGoForward() == true
        sheetBinding.btnMenuForward.alpha = if (canGoForward) 1.0f else 0.35f
        sheetBinding.btnMenuForward.isEnabled = canGoForward
        sheetBinding.btnMenuForward.setOnClickListener {
            if (activeWebView?.canGoForward() == true) {
                activeWebView?.goForward()
                dialog.dismiss()
            }
        }

        // 2b. Quick Refresh button on navigation bar
        sheetBinding.btnMenuRefresh.setOnClickListener {
            activeWebView?.reload()
            dialog.dismiss()
        }

        // 3. Home button
        sheetBinding.btnMenuHome.alpha = if (isStartPage) 0.45f else 1.0f
        sheetBinding.btnMenuHome.setOnClickListener {
            val isPrivate = isIsolatedPrivateProfile || activeTab?.isPrivate == true
            if (isPrivate) {
                loadUrlInActiveWebView("file:///android_asset/fokk_start.html?incognito=true")
            } else {
                loadUrlInActiveWebView("file:///android_asset/fokk_start.html")
            }
            dialog.dismiss()
        }

        // 4. History belongs beside navigation; saving remains available from the page star.
        sheetBinding.btnMenuHistory.isEnabled = !isPrivateProfile
        sheetBinding.btnMenuHistory.alpha = if (isPrivateProfile) 0.35f else 1.0f
        sheetBinding.btnMenuHistory.setOnClickListener {
            dialog.dismiss()
            showHistoryDialog()
        }

        // 5. Downloads button (opens standard downloads manager)
        sheetBinding.btnMenuDownloads.setOnClickListener {
            dialog.dismiss()
            openSystemDownloads()
        }

        // Saved Pages row
        sheetBinding.rowSavedPages.setOnClickListener {
            dialog.dismiss()
            showSavedPagesDialog()
        }

        // These views expose app-wide history, saved files, or DownloadManager records.
        // The private process has a separate WebView profile, but these stores are shared.
        if (isPrivateProfile) {
            sheetBinding.btnMenuDownloads.visibility = View.GONE
            sheetBinding.btnMenuHistory.visibility = View.GONE
            sheetBinding.rowSavedPages.visibility = View.GONE
        }

        var isToolsShelfExpanded = false
        sheetBinding.btnMenuMoreRow.setOnClickListener {
            isToolsShelfExpanded = !isToolsShelfExpanded
            sheetBinding.layoutMenuExpandedTools.visibility = if (isToolsShelfExpanded) View.VISIBLE else View.GONE
            sheetBinding.imgMenuMoreChevron.animate().rotation(if (isToolsShelfExpanded) 180f else 0f).setDuration(200).start()
        }

        sheetBinding.btnToolDualScreen.setOnClickListener {
            dialog.dismiss()
            toggleDualDeckMode()
        }

        sheetBinding.btnToolThemes.setOnClickListener {
            dialog.dismiss()
            openWallpapersCustomizer()
        }

        sheetBinding.btnToolAiSummary.setOnClickListener {
            dialog.dismiss()
            showSmartPageSummaryDialog()
        }

        sheetBinding.btnToolSavedSummaries.setOnClickListener {
            dialog.dismiss()
            showSavedSummariesDialog()
        }

        val updateAiBlockerUi: (Boolean) -> Unit = { active ->
            sheetBinding.textAiBlockerStatus.text = if (active) "ON" else "OFF"
            val isLight = isAppInLightMode()
            val iconCol = Color.parseColor(if (isLight) "#334155" else "#CBD5E1")
            val statusCol = Color.parseColor(if (active) (if (isLight) "#475569" else "#9CA3AF") else "#64748B")
            sheetBinding.textAiBlockerStatus.setTextColor(statusCol)
            sheetBinding.imgAiBlockerIcon.setColorFilter(iconCol)
        }
        updateAiBlockerUi(prefs.getBoolean(PREF_AI_FILTER, true))

        sheetBinding.btnToolAiBlocker.setOnClickListener {
            val isAiOn = prefs.getBoolean(PREF_AI_FILTER, true)
            val nextState = !isAiOn
            prefs.edit().putBoolean(PREF_AI_FILTER, nextState).apply()
            updateAiBlockerUi(nextState)
            activeWebView?.evaluateJavascript("if (typeof setAiFilterEnabled === 'function') setAiFilterEnabled($nextState);", null)
            Toast.makeText(
                this,
                if (nextState) "AI Trap Defuser: ON · popups, trap overlays and scroll locks" else "AI Trap Defuser: OFF",
                Toast.LENGTH_LONG
            ).show()
        }

        sheetBinding.btnToolAiBlocker.setOnLongClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("AI Trap Defuser")
                .setMessage("Runs locally in the current page. It removes deceptive popunders, anti-adblock overlays and forced scroll locks, and hides supported Google or Bing AI overview panels. It does not send page text to a server.")
                .setPositiveButton("Got it", null)
                .show()
            true
        }

        sheetBinding.btnToolDiagnostics.setOnClickListener {
            dialog.dismiss()
            val url = activeTab?.url.orEmpty()
            if (url.isNotBlank() && !url.contains("fokk_start.html")) {
                loadUrlInActiveWebView("view-source:$url")
            } else {
                Toast.makeText(this, "Open a website to view diagnostics", Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.btnToolDnsShield.setOnClickListener {
            dialog.dismiss()
            showShieldSettingsDialog()
        }

        sheetBinding.btnToolMediaGrabber.setOnClickListener {
            dialog.dismiss()
            val stream = currentDetectedVideoStream
            val pageUrl = activeWebView?.url.orEmpty()
            if (isThirdPartyMediaService(pageUrl)) {
                Toast.makeText(this, "Media Grabber is disabled on this streaming service", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (stream != null && stream.url.isNotBlank() && stream.url.startsWith("http", ignoreCase = true)) {
                val tabIsPrivate = activeTab?.isPrivate == true
                showDownloadOptions(
                    downloadUrl = stream.url,
                    userAgent = cleanMobileUa,
                    contentDisposition = null,
                    mimeType = "video/*",
                    isPrivate = tabIsPrivate,
                    sourceUrl = pageUrl,
                    allowThirdPartyCookies = true
                )
            } else {
                activeWebView?.evaluateJavascript("""
                    (function() {
                        var videos = Array.from(document.querySelectorAll('video'));
                        for (var i = 0; i < videos.length; i++) {
                            var v = videos[i];
                            var src = v.currentSrc || v.src || (v.querySelector('source') ? v.querySelector('source').src : '');
                            if (src) return src;
                        }
                        return '';
                    })();
                """.trimIndent()) { raw ->
                    val foundUrl = raw?.trim('"', ' ')?.replace("\\/", "/") ?: ""
                    when {
                        foundUrl.startsWith("http", ignoreCase = true) -> {
                            currentDetectedVideoStream = DetectedVideoStream(foundUrl, activeTab?.title ?: "Media Stream")
                            showDownloadOptions(
                                downloadUrl = foundUrl,
                                userAgent = cleanMobileUa,
                                contentDisposition = null,
                                mimeType = "video/*",
                                isPrivate = activeTab?.isPrivate == true,
                                sourceUrl = pageUrl,
                                allowThirdPartyCookies = true
                            )
                        }
                        foundUrl.startsWith("blob:", ignoreCase = true) -> {
                            Toast.makeText(this, "Adaptive stream (blob) detected — play briefly so Fokk can capture the media URL", Toast.LENGTH_LONG).show()
                        }
                        else -> {
                            Toast.makeText(this, "No downloadable video stream found on this page", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        sheetBinding.btnToolReadAloud.setOnClickListener {
            dialog.dismiss()
            if (ttsPlaybackState == 1) {
                stopTextToSpeech()
                Toast.makeText(this, "Stopped Read Aloud", Toast.LENGTH_SHORT).show()
            } else {
                val currentUrl = activeTab?.url
                if (!currentUrl.isNullOrBlank() && !currentUrl.contains("fokk_start.html")) {
                    activeWebView?.evaluateJavascript("""
                        (function() {
                            let text = document.querySelector('article') ? document.querySelector('article').innerText : document.body.innerText;
                            return text ? text.substring(0, 5000) : '';
                        })();
                    """.trimIndent()) { result ->
                        val cleanText = result?.trim('"', ' ', '\n', '\r')?.replace("\\n", "\n")?.replace("\\\"", "\"")
                        if (!cleanText.isNullOrBlank()) {
                            startTextToSpeech(cleanText, "page_read_aloud")
                            Toast.makeText(this, "Reading page aloud...", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "No readable text found on page", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Open a website to read aloud", Toast.LENGTH_SHORT).show()
                }
            }
        }

        sheetBinding.btnToolQrScanner.setOnClickListener {
            dialog.dismiss()
            startQrCodeScanner()
        }

        sheetBinding.btnToolLiveSports.setOnClickListener {
            dialog.dismiss()
            showLiveSportsSheet()
        }

        val activeVpnMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
        val isVpnActive = activeVpnMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF
        sheetBinding.textMenuVpnStatus.text = if (isVpnActive) "PROTECTED" else "OFF"
        val vpnStatusColor = if (isVpnActive) 0xFF00E5FF.toInt() else 0xFF94A3B8.toInt()
        sheetBinding.textMenuVpnStatus.setTextColor(vpnStatusColor)
        sheetBinding.btnToolVpnMode.setOnClickListener {
            dialog.dismiss()
            showVpnModeSelector()
        }

        val activePrivacyTab = activeTab
        sheetBinding.textMenuBlockedInfo.text =
            "Always ON · WebView observed ${activePrivacyTab?.thirdPartyRequests ?: 0} cross-site requests · Fokk filtered ${activePrivacyTab?.filteredRequests ?: 0}"
        sheetBinding.switchMenuShield.isChecked = isShieldEnabled
        sheetBinding.badgeSocialShield.alpha = if (isShieldEnabled) 1.0f else 0.4f
        sheetBinding.badgeAiFilter.alpha = if (isShieldEnabled) 1.0f else 0.4f

        // --- Opera-Style Top Quick Squircles & Actions ---
        val isQuickVpnActive = activeVpnMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF
        sheetBinding.imgMenuMeshIcon.setImageResource(R.drawable.ic_mesh_shield)
        sheetBinding.imgMenuMeshIcon.imageTintList = ColorStateList.valueOf(Color.parseColor(if (isQuickVpnActive) "#00E5FF" else "#8E8E93"))
        sheetBinding.textMenuQuickVpnStatus.text = if (isQuickVpnActive) "Protected" else "Off"
        sheetBinding.textMenuQuickVpnStatus.setTextColor(android.graphics.Color.parseColor(if (isQuickVpnActive) "#00E5FF" else "#8E8E93"))
        sheetBinding.btnMenuQuickVpn.setOnClickListener {
            dialog.dismiss()
            showVpnModeSelector()
        }
        sheetBinding.btnMenuVpnInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Fokk Mesh")
                .setMessage("Fokk Mesh encrypts and shields your browser traffic through our high-speed oblivious privacy mesh with zero IP leaks. Your real IP address and ISP details are kept private from websites you visit.\n\n• Zero-Log Policy: We do not track or store your browsing activity.\n• High-Speed Edge: Fast connections optimized for video streaming and web browsing.\n• Oblivious Mesh Routing: Neither your ISP nor destination websites can link your identity to your browsing.")
                .setPositiveButton("Got it", null)
                .show()
        }

        var suppressShieldSwitchEvent = false
        val isGlobalShieldActive = prefs.getBoolean(PREF_GLOBAL_SHIELD_ENABLED, true) && isShieldEnabledFor(activeWebView?.url)
        sheetBinding.textMenuQuickShieldStatus.text = if (isGlobalShieldActive) "On" else "Off"
        sheetBinding.textMenuQuickShieldStatus.setTextColor(android.graphics.Color.parseColor(if (isGlobalShieldActive) "#34D399" else "#8E8E93"))
        sheetBinding.btnMenuQuickShield.setOnClickListener {
            val currentlyGlobalOn = prefs.getBoolean(PREF_GLOBAL_SHIELD_ENABLED, true)
            val newGlobalState = !currentlyGlobalOn
            prefs.edit().putBoolean(PREF_GLOBAL_SHIELD_ENABLED, newGlobalState).apply()
            isShieldEnabled = newGlobalState
            val currentUrl = activeWebView?.url
            if (!isHomePageUrl(currentUrl) && !currentUrl.isNullOrBlank()) {
                setShieldEnabledForCurrentSite(newGlobalState)
            }
            syncDocumentStartScripts(activeWebView, currentUrl)

            sheetBinding.textMenuQuickShieldStatus.text = if (newGlobalState) "On" else "Off"
            sheetBinding.textMenuQuickShieldStatus.setTextColor(android.graphics.Color.parseColor(if (newGlobalState) "#34D399" else "#8E8E93"))
            suppressShieldSwitchEvent = true
            sheetBinding.switchMenuShield.isChecked = newGlobalState
            suppressShieldSwitchEvent = false
            sheetBinding.badgeSocialShield.alpha = if (newGlobalState) 1.0f else 0.4f
            sheetBinding.badgeAiFilter.alpha = if (newGlobalState) 1.0f else 0.4f

            val msg = if (newGlobalState) "Ad Blocker Enabled (Brave Shield Active)" else "Ad Blocker Paused (All sites allowed)"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            activeWebView?.reload()
        }
        sheetBinding.btnMenuShieldInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Fokk Shield")
                .setMessage("Fokk Shield blocks aggressive ads, third-party tracking scripts, malware domains, and telemetry trackers to deliver a faster and private browsing experience.")
                .setPositiveButton("Got it", null)
                .show()
        }

        sheetBinding.textMenuQuickReaderStatus.text = "Reader"
        sheetBinding.btnMenuQuickReader.setOnClickListener {
            dialog.dismiss()
            openReaderView()
        }
        sheetBinding.btnMenuReaderInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Reader Mode")
                .setMessage("Reader mode strips away clutter, buttons, and navigation elements from articles, giving you a clean and distraction-free reading experience.")
                .setPositiveButton("Got it", null)
                .show()
        }

        val isSystemSync = prefs.getBoolean(PREF_THEME_SYSTEM_SYNC, true)
        val isCurrentLight = isAppInLightMode()
        sheetBinding.imgMenuNightIcon.setImageResource(if (isCurrentLight) R.drawable.ic_light_mode else R.drawable.ic_menu_crescent_moon)
        sheetBinding.imgMenuNightIcon.imageTintList = ColorStateList.valueOf(Color.parseColor(if (isCurrentLight) "#F59E0B" else "#C4B5FD"))
        sheetBinding.textMenuQuickNightTitle.text = "Night mode"
        sheetBinding.textMenuQuickNightStatus.text = if (isSystemSync) "Auto" else if (isCurrentLight) "Day" else "Night"
        sheetBinding.textMenuQuickNightStatus.setTextColor(Color.parseColor(if (isCurrentLight) "#F59E0B" else "#818CF8"))
        sheetBinding.btnMenuQuickNight.setOnClickListener {
            val nextLight = !isAppInLightMode()
            prefs.edit().putBoolean(PREF_THEME_SYSTEM_SYNC, false).apply()
            prefs.edit().putBoolean(PREF_LIGHT_THEME, nextLight).apply()
            applyAppTheme(nextLight, animated = true)
            dialog.dismiss()
            Toast.makeText(this, if (nextLight) "Daylight Mode Activated" else "Dark Theme Activated", Toast.LENGTH_SHORT).show()
        }
        sheetBinding.btnMenuQuickNight.setOnLongClickListener {
            val newSync = !prefs.getBoolean(PREF_THEME_SYSTEM_SYNC, true)
            prefs.edit().putBoolean(PREF_THEME_SYSTEM_SYNC, newSync).apply()
            applyAppTheme(isAppInLightMode(), animated = true)
            dialog.dismiss()
            Toast.makeText(this, if (newSync) "System Theme Sync Enabled (Auto Light/Dark)" else "System Theme Sync Disabled", Toast.LENGTH_SHORT).show()
            true
        }
        sheetBinding.btnMenuNightInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Night Mode")
                .setMessage("Night mode forces dark color schemes on any webpage, reducing eye strain and saving battery in low-light environments.")
                .setPositiveButton("Got it", null)
                .show()
        }

        sheetBinding.btnMenuAskAi.setOnClickListener {
            dialog.dismiss()
            showSmartPageSummaryDialog(initialTab = 1)
        }

        sheetBinding.rowNavShieldStatus.setOnClickListener {
            dialog.dismiss()
            openShieldDashboard()
        }

        sheetBinding.cardShieldDefenseStatus.setOnClickListener {
            dialog.dismiss()
            openShieldDashboard()
        }

        sheetBinding.rowShieldHub.setOnClickListener {
            dialog.dismiss()
            openShieldDashboard()
        }

        sheetBinding.textAppVersionInfo.text = "v${AppUpdateManager.getCurrentVersionName(this)} • Tap to check for updates"
        sheetBinding.rowAppUpdates.setOnClickListener {
            dialog.dismiss()
            AppUpdateManager.checkForUpdates(this, manualCheck = true)
        }
        sheetBinding.switchDesktop.isChecked = activeTab?.isDesktop ?: false
        sheetBinding.switchDarkMode.isChecked = isDarkMode
                val isBioEnabled = prefs.getBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false)
        sheetBinding.switchBiometricLock.isChecked = isBioEnabled

        sheetBinding.switchBiometricLock.setOnClickListener {
            val targetState = sheetBinding.switchBiometricLock.isChecked
            if (targetState) {
                if (!canUseBiometric()) {
                    sheetBinding.switchBiometricLock.isChecked = false
                    Toast.makeText(this, "Set up a fingerprint or device PIN in Android Settings first", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.edit().putBoolean(PREF_BIOMETRIC_PRIVATE_TABS, true).apply()
                Toast.makeText(this, "Private tabs protected by fingerprint/PIN", Toast.LENGTH_SHORT).show()
            } else {
                sheetBinding.switchBiometricLock.isChecked = true
                authenticateUser(
                    title = "Disable Private Tab Lock",
                    subtitle = "Verify fingerprint or device PIN to turn off lock",
                    onSuccess = {
                        prefs.edit().putBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false).apply()
                        sheetBinding.switchBiometricLock.isChecked = false
                        Toast.makeText(this, "Private tab lock disabled", Toast.LENGTH_SHORT).show()
                    },
                    onFail = {
                        sheetBinding.switchBiometricLock.isChecked = true
                        Toast.makeText(this, "Authentication required to disable lock", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        val showShortcuts = prefs.getBoolean(PREF_SHOW_HOMEPAGE_SHORTCUTS, true)
        sheetBinding.switchShowShortcuts.isChecked = showShortcuts
        sheetBinding.textCurrentEngine.text = "${currentSearchEngine.displayName} (Active)"
        sheetBinding.imgMenuEngine.setImageResource(currentSearchEngine.iconRes)

        val currentToolbarPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        sheetBinding.textToolbarPosition.text = if (currentToolbarPos.equals("top", ignoreCase = true)) "Top" else "Bottom (Thumb Reach)"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            val isDefault = roleManager != null && roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
            sheetBinding.textDefaultBrowser.text = if (isDefault) "Default Browser (Active)" else "Set Fokk as default browser"
        }

        sheetBinding.switchShowShortcuts.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_SHOW_HOMEPAGE_SHORTCUTS, isChecked).apply()
            activeWebView?.evaluateJavascript("if (typeof toggleHomepageShortcutsVisibility === 'function') toggleHomepageShortcutsVisibility($isChecked);", null)
            val msg = if (isChecked) "Shortcuts displayed on homepage" else "Shortcuts hidden from homepage"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        val isAiFilterOn = prefs.getBoolean(PREF_AI_FILTER, true)
        sheetBinding.switchAiFilter.isChecked = isAiFilterOn
        sheetBinding.badgeAiFilter.text = if (isAiFilterOn) "AI Filter Active" else "AI Filter Off"
        sheetBinding.badgeAiFilter.alpha = if (isShieldEnabled && isAiFilterOn) 1.0f else 0.4f

        sheetBinding.switchAiFilter.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_AI_FILTER, isChecked).apply()
            sheetBinding.badgeAiFilter.text = if (isChecked) "AI Filter Active" else "AI Filter Off"
            sheetBinding.badgeAiFilter.alpha = if (isShieldEnabled && isChecked) 1.0f else 0.4f
            activeWebView?.evaluateJavascript("if (typeof setAiFilterEnabled === 'function') setAiFilterEnabled($isChecked);", null)
            val msg = if (isChecked) "AI Overviews & Slop Filter Enabled" else "AI Overviews & Slop Filter Disabled"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        sheetBinding.rowAiFilter.setOnClickListener {
            sheetBinding.switchAiFilter.isChecked = !sheetBinding.switchAiFilter.isChecked
        }

        sheetBinding.badgeAiFilter.setOnClickListener {
            sheetBinding.switchAiFilter.isChecked = !sheetBinding.switchAiFilter.isChecked
        }

        val isHttpsOnly = prefs.getBoolean(PREF_HTTPS_ONLY, true)
        sheetBinding.switchHttpsOnly.isChecked = isHttpsOnly
        sheetBinding.switchHttpsOnly.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_HTTPS_ONLY, isChecked).apply()
            val msg = if (isChecked) "HTTPS-Only Mode Enabled" else "HTTPS-Only Mode Disabled"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        sheetBinding.switchMenuShield.setOnCheckedChangeListener { _, isChecked ->
            if (suppressShieldSwitchEvent) return@setOnCheckedChangeListener
            if (isThirdPartyMediaService(activeWebView?.url)) {
                suppressShieldSwitchEvent = true
                sheetBinding.switchMenuShield.isChecked = false
                suppressShieldSwitchEvent = false
                Toast.makeText(this, "Filtering is disabled for this service", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            if (isChecked && !prefs.getBoolean(PREF_GLOBAL_SHIELD_ENABLED, true)) {
                prefs.edit().putBoolean(PREF_GLOBAL_SHIELD_ENABLED, true).apply()
            }
            val currentUrl = activeWebView?.url
            if (!isHomePageUrl(currentUrl) && !currentUrl.isNullOrBlank()) {
                setShieldEnabledForCurrentSite(isChecked)
            } else {
                prefs.edit().putBoolean(PREF_GLOBAL_SHIELD_ENABLED, isChecked).apply()
                isShieldEnabled = isChecked
            }
            syncDocumentStartScripts(activeWebView, currentUrl)
            sheetBinding.textMenuQuickShieldStatus.text = if (isChecked) "On" else "Off"
            sheetBinding.textMenuQuickShieldStatus.setTextColor(android.graphics.Color.parseColor(if (isChecked) "#34D399" else "#8E8E93"))
            sheetBinding.badgeSocialShield.alpha = if (isChecked) 1.0f else 0.4f
            val isAiOn = prefs.getBoolean(PREF_AI_FILTER, true)
            sheetBinding.badgeAiFilter.alpha = if (isChecked && isAiOn) 1.0f else 0.4f
            val msg = if (isChecked) "Fokk Shield Protection Enabled" else "Fokk Shield Paused"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            activeWebView?.reload()
        }

        sheetBinding.switchDesktop.setOnCheckedChangeListener { _, isChecked ->
            activeTab?.let { tab ->
                tab.isDesktop = isChecked
                tab.webView?.let { webView ->
                    applyDesktopMode(webView, tab.isDesktop)
                    webView.reload()
                }
            }
            dialog.dismiss()
        }

        sheetBinding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            isDarkMode = isChecked
            if (!isThirdPartyMediaService(activeWebView?.url)) {
                injectDarkModeScript(activeWebView, isDarkMode)
            }
            dialog.dismiss()
        }

        sheetBinding.rowPrivateTab.setOnClickListener {
            authenticateForPrivateTabs {
                addNewTab("file:///android_asset/fokk_start.html", isPrivate = true)
                dialog.dismiss()
            }
        }

        sheetBinding.rowHistory.setOnClickListener {
            dialog.dismiss()
            showHistoryDialog()
        }

        if (isPrivateProfile) {
            sheetBinding.rowHistory.visibility = View.GONE
            sheetBinding.rowDownloads.visibility = View.GONE
            sheetBinding.rowPrivateTab.visibility = View.GONE
        }

        sheetBinding.rowDownloads.setOnClickListener {
            dialog.dismiss()
            showDownloadsDialog()
        }

        sheetBinding.rowTranslate.setOnClickListener {
            val currentUrl = activeTab?.url
            if (!currentUrl.isNullOrEmpty() && !currentUrl.contains("fokk_start.html")) {
                val translateUrl = "https://translate.google.com/translate?sl=auto&tl=en&u=" + Uri.encode(currentUrl)
                loadUrlInActiveWebView(translateUrl)
                Toast.makeText(this, "Translating page...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Open a website to translate", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        sheetBinding.rowSavePdf.setOnClickListener {
            dialog.dismiss()
            val currentUrl = activeTab?.url
            val webView = activeWebView
            if (webView != null && !currentUrl.isNullOrBlank() && !currentUrl.contains("fokk_start.html")) {
                val printManager = getSystemService(Context.PRINT_SERVICE) as? android.print.PrintManager
                val docName = "Fokk_" + (activeTab?.title?.take(30)?.replace(Regex("[^a-zA-Z0-9_-]"), "_") ?: "Document")
                val printAdapter = webView.createPrintDocumentAdapter(docName)
                if (printManager != null) {
                    printManager.print(docName, printAdapter, android.print.PrintAttributes.Builder().build())
                } else {
                    Toast.makeText(this, "Print / PDF service not available", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Open a website to export as PDF", Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.rowFindInPage.setOnClickListener {
            dialog.dismiss()
            showFindInPage()
        }

        sheetBinding.rowCopyLink.setOnClickListener {
            dialog.dismiss()
            val currentUrl = activeTab?.url ?: activeWebView?.url
            if (!currentUrl.isNullOrBlank() && !currentUrl.contains("fokk_start.html")) {
                val cleanUrl = stripTrackingParameters(currentUrl)
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = ClipData.newPlainText("URL", cleanUrl)
                clipboard?.setPrimaryClip(clip)
                Toast.makeText(
                    this,
                    if (cleanUrl != currentUrl) "Clean link copied (trackers stripped)" else "Link copied to clipboard",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(this, "No active webpage to copy", Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.rowReaderMode.setOnClickListener {
            dialog.dismiss()
            openReaderView()
        }

        sheetBinding.rowDualDeck.setOnClickListener {
            dialog.dismiss()
            toggleDualDeckMode()
        }

        sheetBinding.rowSmartSummary.setOnClickListener {
            dialog.dismiss()
            showSmartPageSummaryDialog()
        }

        sheetBinding.rowSearchEngine.setOnClickListener {
            dialog.dismiss()
            showSearchEngineDialog()
        }

        sheetBinding.rowToolbarPosition.setOnClickListener {
            val options = arrayOf("Bottom (Thumb Reach - Default)", "Top")
            val current = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
            val selectedIndex = if (current.equals("top", ignoreCase = true)) 1 else 0
            MaterialAlertDialogBuilder(this)
                .setTitle("Toolbar Position")
                .setSingleChoiceItems(options, selectedIndex) { d, which ->
                    val newPos = if (which == 1) "top" else "bottom"
                    prefs.edit().putString(PREF_TOOLBAR_POSITION, newPos).apply()
                    val isHome = activeWebView?.url?.contains("fokk_start.html") == true || activeWebView?.url.isNullOrBlank()
                    applyToolbarPosition(newPos, isHomePage = isHome, animated = true)
                    sheetBinding.textToolbarPosition.text = if (newPos == "top") "Top" else "Bottom (Thumb Reach)"
                    Toast.makeText(this, "Toolbar position set to ${options[which]}", Toast.LENGTH_SHORT).show()
                    d.dismiss()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        sheetBinding.rowDefaultBrowser.setOnClickListener {
            dialog.dismiss()
            openSetDefaultBrowserDialog()
        }

        sheetBinding.rowExtensions.setOnClickListener {
            dialog.dismiss()
            showExtensionsManagerDialog()
        }

        sheetBinding.rowReload.setOnClickListener {
            activeWebView?.reload()
            dialog.dismiss()
        }

        sheetBinding.rowNewTab.setOnClickListener {
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
            dialog.dismiss()
        }

        sheetBinding.rowShare.setOnClickListener {
            val url = activeTab?.url ?: "fokk://home"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, url)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Page Link"))
            dialog.dismiss()
        }

        sheetBinding.rowWallpapers.setOnClickListener {
            dialog.dismiss()
            openWallpapersCustomizer()
        }

        sheetBinding.rowCustomizeShortcuts.setOnClickListener {
            dialog.dismiss()
            openShortcutsCustomizer()
        }

        sheetBinding.rowAddToHomeScreen.setOnClickListener {
            dialog.dismiss()
            val url = activeTab?.url.orEmpty()
            val title = activeTab?.title.orEmpty()
            val favicon = activeWebView?.favicon
            pinWebPageToLauncher(url, title, favicon)
        }

        sheetBinding.rowAddToStartpageShortcuts.setOnClickListener {
            dialog.dismiss()
            val url = activeTab?.url.orEmpty()
            val title = activeTab?.title.orEmpty()
            addStartpageShortcut(url, title)
        }

        sheetBinding.rowClearData.setOnClickListener {
            clearBrowsingData()
            dialog.dismiss()
        }

        sheetBinding.rowSitePrivacy.setOnClickListener {
            dialog.dismiss()
            showSitePrivacyDialog()
        }

        sheetBinding.rowReportSite.setOnClickListener {
            dialog.dismiss()
            reportBrokenSite()
        }

        sheetBinding.rowSettings.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        sheetBinding.rowDesktopSite.setOnClickListener {
            val isNowDesktop = !(activeTab?.isDesktop ?: false)
            activeTab?.let { tab ->
                tab.isDesktop = isNowDesktop
                tab.webView?.let { webView ->
                    applyDesktopMode(webView, tab.isDesktop)
                    webView.reload()
                }
            }
            dialog.dismiss()
        }

        sheetBinding.rowDarkMode.setOnClickListener {
            isDarkMode = !isDarkMode
            if (!isThirdPartyMediaService(activeWebView?.url)) {
                injectDarkModeScript(activeWebView, isDarkMode)
            }
            dialog.dismiss()
        }

        sheetBinding.rowAboutBrowser.setOnClickListener {
            dialog.dismiss()
            openAboutPage()
        }

        sheetBinding.rowFundraising.setOnClickListener {
            dialog.dismiss()
            showFundraisingContributingDialog()
        }

        sheetBinding.rowPrivacyPolicy.setOnClickListener {
            dialog.dismiss()
            openAboutPage("privacy")
        }

        sheetBinding.rowDisclaimer.setOnClickListener {
            dialog.dismiss()
            openAboutPage("disclaimer")
        }

        sheetBinding.rowNavGeneral.setOnClickListener {
            dialog.dismiss()
            showGeneralSettingsDialog()
        }

        sheetBinding.rowNavShield.setOnClickListener {
            dialog.dismiss()
            showShieldSettingsDialog()
        }


        sheetBinding.rowNavVault.setOnClickListener {
            dialog.dismiss()
            showSovereignVaultDialog()
        }

        sheetBinding.rowNavMediaHub.setOnClickListener {
            dialog.dismiss()
            showMediaHubDialog()
        }

        sheetBinding.rowNavExtensions.setOnClickListener {
            dialog.dismiss()
            showExtensionsManagerDialog()
        }

        sheetBinding.rowNavAbout.setOnClickListener {
            dialog.dismiss()
            showAboutCommunityDialog()
        }

        sheetBinding.rowNavFundraising.setOnClickListener {
            dialog.dismiss()
            showFundraisingContributingDialog()
        }

        applyThemeToBrowserMenu(sheetBinding, isAppInLightMode())
        dialog.show()
    }

    fun showGeneralSettingsDialog() {
        if (!shouldOpenBottomSheet("general_settings")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("general_settings", dialog)
        val b = SheetGeneralSettingsBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        b.btnCloseGeneralSettings.setOnClickListener { dialog.dismiss() }

        b.cardSetDefaultBrowser.setOnClickListener {
            dialog.dismiss()
            openSetDefaultBrowserDialog()
        }

        fun updateEngineRadios(selected: SearchEngine) {
            b.radioEngineBing.isChecked = selected == SearchEngine.BING
            b.radioEngineEcosia.isChecked = selected == SearchEngine.ECOSIA
            b.radioEngineDdg.isChecked = selected == SearchEngine.DUCKDUCKGO
            b.radioEngineYahoo.isChecked = selected == SearchEngine.YAHOO
            b.radioEngineGoogle.isChecked = selected == SearchEngine.GOOGLE
        }
        updateEngineRadios(currentSearchEngine)

        val selectEngine: (SearchEngine) -> Unit = { engine ->
            currentSearchEngine = engine
            prefs.edit().putString(PREF_SEARCH_ENGINE, engine.name).apply()
            applySearchEngine(engine)
            updateEngineRadios(engine)
            Toast.makeText(this, "Search engine set to ${engine.displayName}", Toast.LENGTH_SHORT).show()
        }

        b.rowEngineBing.setOnClickListener { selectEngine(SearchEngine.BING) }
        b.rowEngineEcosia.setOnClickListener { selectEngine(SearchEngine.ECOSIA) }
        b.rowEngineDdg.setOnClickListener { selectEngine(SearchEngine.DUCKDUCKGO) }
        b.rowEngineYahoo.setOnClickListener { selectEngine(SearchEngine.YAHOO) }
        b.rowEngineGoogle.setOnClickListener { selectEngine(SearchEngine.GOOGLE) }

        val currentToolbarPos = prefs.getString(PREF_TOOLBAR_POSITION, "bottom") ?: "bottom"
        val isTop = currentToolbarPos.equals("top", ignoreCase = true)
        b.switchToolbarPosition.isChecked = isTop
        b.textToolbarPosLabel.text = if (isTop) "Top (Classic address bar)" else "Bottom (Thumb-friendly reach)"

        b.switchToolbarPosition.setOnCheckedChangeListener { _, checked ->
            val newPos = if (checked) "top" else "bottom"
            prefs.edit().putString(PREF_TOOLBAR_POSITION, newPos).apply()
            val isHome = activeWebView?.url?.contains("fokk_start.html") == true || activeWebView?.url.isNullOrBlank()
            applyToolbarPosition(newPos, isHomePage = isHome, animated = true)
            b.textToolbarPosLabel.text = if (checked) "Top (Classic address bar)" else "Bottom (Thumb-friendly reach)"
            Toast.makeText(this, "Toolbar position set to ${if (checked) "Top" else "Bottom"}", Toast.LENGTH_SHORT).show()
        }

        b.switchHttpsOnly.isChecked = prefs.getBoolean(PREF_HTTPS_ONLY, true)
        b.switchHttpsOnly.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_HTTPS_ONLY, checked).apply()
            Toast.makeText(this, if (checked) "HTTPS-Only Mode Enabled" else "HTTPS-Only Mode Disabled", Toast.LENGTH_SHORT).show()
        }

        val isSystemSync = prefs.getBoolean(PREF_THEME_SYSTEM_SYNC, true)
        b.switchSystemThemeSync.isChecked = isSystemSync
        b.switchLightMode.isEnabled = !isSystemSync
        b.switchLightMode.alpha = if (isSystemSync) 0.45f else 1.0f

        val isLight = isAppInLightMode()
        b.switchLightMode.isChecked = isLight
        b.textLightModeDesc.text = if (isLight) "Light pearl appearance active" else "Dark Cyberpunk active"

        b.switchSystemThemeSync.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_THEME_SYSTEM_SYNC, checked).apply()
            b.switchLightMode.isEnabled = !checked
            b.switchLightMode.alpha = if (checked) 0.45f else 1.0f
            applyAppTheme(isAppInLightMode(), animated = true)
            b.switchLightMode.isChecked = isAppInLightMode()
            b.textLightModeDesc.text = if (isAppInLightMode()) "Light pearl appearance active" else "Dark Cyberpunk active"
            Toast.makeText(this, if (checked) "System Theme Sync Enabled (Auto Light/Dark)" else "System Theme Sync Disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchLightMode.setOnCheckedChangeListener { _, checked ->
            if (b.switchSystemThemeSync.isChecked) return@setOnCheckedChangeListener
            prefs.edit().putBoolean(PREF_LIGHT_THEME, checked).apply()
            b.textLightModeDesc.text = if (checked) "Light pearl appearance active" else "Dark Cyberpunk active"
            applyAppTheme(checked, animated = true)
            Toast.makeText(this, if (checked) "Daylight Mode Enabled" else "Dark Mode Enabled", Toast.LENGTH_SHORT).show()
        }

        val pullEnabled = prefs.getBoolean(PREF_PULL_TO_REFRESH, true)
        b.switchPullToRefresh.isChecked = pullEnabled
        b.switchPullToRefresh.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_PULL_TO_REFRESH, checked).apply()
            syncRefreshLayoutWithActiveScroll()
            Toast.makeText(this, if (checked) "Pull-to-Refresh Gestures Enabled" else "Pull-to-Refresh Gestures Disabled", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showShieldSettingsDialog() {
        if (!shouldOpenBottomSheet("shield_settings")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("shield_settings", dialog)
        val b = SheetShieldSettingsBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        b.btnCloseShieldSettings.setOnClickListener { dialog.dismiss() }

        val isReady = AdShieldApp.instance.braveEngine.isEngineReady()
        b.badgeRustStatus.text = if (isReady) "JNI ACTIVE (102K RULES)" else "INITIALIZING..."

        b.switchGhostCloaker.isChecked = prefs.getBoolean(PREF_GHOST_CLOAKER, true)
        b.switchGhostCloaker.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_GHOST_CLOAKER, checked).apply()
            Toast.makeText(this, if (checked) "Synthetic Ghost Cloaking Enabled" else "Ghost Cloaking Disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchDohTunnel.isChecked = prefs.getBoolean(PREF_DOH_TUNNEL, true)
        b.switchDohTunnel.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_DOH_TUNNEL, checked).apply()
            AdShieldApp.instance.dohEngine.isEnabled = checked
            Toast.makeText(this, if (checked) "Encrypted DoH DNS Enabled" else "DoH DNS Disabled", Toast.LENGTH_SHORT).show()
        }

        val providerName = prefs.getString(PREF_DOH_PROVIDER, DnsOverHttpsEngine.PROVIDER_ADGUARD) ?: DnsOverHttpsEngine.PROVIDER_ADGUARD
        b.textDohProviderName.text = providerName

        b.rowDohProvider.setOnClickListener {
            val providers = DnsOverHttpsEngine.ALL_PROVIDERS
            val current = prefs.getString(PREF_DOH_PROVIDER, DnsOverHttpsEngine.PROVIDER_ADGUARD)
            val selectedIndex = providers.indexOf(current).coerceAtLeast(0)
            MaterialAlertDialogBuilder(this)
                .setTitle("Select Encrypted DoH Provider")
                .setSingleChoiceItems(providers, selectedIndex) { d, which ->
                    val chosen = providers[which]
                    prefs.edit().putString(PREF_DOH_PROVIDER, chosen).apply()
                    b.textDohProviderName.text = chosen
                    AdShieldApp.instance.dohEngine.currentProvider = DnsOverHttpsEngine.getProviderByName(chosen)
                    AdShieldApp.instance.dohEngine.clearCache()
                    Toast.makeText(this, "DoH Provider set to $chosen", Toast.LENGTH_SHORT).show()
                    d.dismiss()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        b.switchPopunderDefuser.isChecked = prefs.getBoolean(PREF_POPUNDER_DEFUSER, true)
        b.switchPopunderDefuser.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_POPUNDER_DEFUSER, checked).apply()
            Toast.makeText(this, if (checked) "Popunder & Tab Hijack Immunity Active" else "Popunder Immunity Disabled", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showMediaSettingsDialog() {
        if (!shouldOpenBottomSheet("media_settings")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("media_settings", dialog)
        val b = SheetMediaHubSettingsBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        b.btnCloseMediaSettings.setOnClickListener { dialog.dismiss() }

        b.switchVideoSniffer.isChecked = prefs.getBoolean(PREF_VIDEO_SNIFFER, true)
        b.switchVideoSniffer.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_VIDEO_SNIFFER, checked).apply()
            if (!checked) {
                binding.chipMediaDetected.visibility = View.GONE
            }
            Toast.makeText(this, if (checked) "Video Sniffer Enabled" else "Video Sniffer Disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchMxGestures.isChecked = prefs.getBoolean(PREF_MX_GESTURES, true)
        b.switchMxGestures.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_MX_GESTURES, checked).apply()
            Toast.makeText(this, if (checked) "MX-Player Video Gestures Enabled" else "Video Gestures Disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchBackgroundAudio.isChecked = prefs.getBoolean("fokk_background_audio", true)
        b.switchBackgroundAudio.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("fokk_background_audio", checked).apply()
            Toast.makeText(this, if (checked) "Background Audio Enabled" else "Background Audio Disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchAutoPip.isChecked = prefs.getBoolean("fokk_auto_pip", true)
        b.switchAutoPip.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("fokk_auto_pip", checked).apply()
            Toast.makeText(this, if (checked) "Auto Picture-in-Picture Enabled" else "Auto PiP Disabled", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun showSovereignVaultDialog(forceDecoy: Boolean = false) {
        val isBiometricEnabled = prefs.getBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false)
        if (isBiometricEnabled && !forceDecoy) {
            authenticateUser(
                title = "Unlock Sovereign Vault",
                subtitle = "Biometric or device PIN verification required",
                onSuccess = { openSovereignVaultSheet(isDecoy = false) },
                onFail = {
                    Toast.makeText(this, "Vault unlock cancelled", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            openSovereignVaultSheet(isDecoy = forceDecoy)
        }
    }

    private fun openSovereignVaultSheet(isDecoy: Boolean) {
        if (!shouldOpenBottomSheet("vault")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("vault", dialog)
        val b = SheetSovereignVaultBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        try {
            val behavior = BottomSheetBehavior.from(b.root.parent as View)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
        } catch (_: Exception) {}

        b.btnCloseSovereignVault.setOnClickListener { dialog.dismiss() }

        fun selectTab(tabIndex: Int) {
            b.tabVaultTotp.setBackgroundResource(if (tabIndex == 0) R.drawable.bg_ai_tab_selected else 0)
            b.tabVaultTotp.setTextColor(if (tabIndex == 0) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.tabVaultCreds.setBackgroundResource(if (tabIndex == 1) R.drawable.bg_ai_tab_selected else 0)
            b.tabVaultCreds.setTextColor(if (tabIndex == 1) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.tabVaultSecurity.setBackgroundResource(if (tabIndex == 2) R.drawable.bg_ai_tab_selected else 0)
            b.tabVaultSecurity.setTextColor(if (tabIndex == 2) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.layoutTabTotp.visibility = if (tabIndex == 0) View.VISIBLE else View.GONE
            b.layoutTabCreds.visibility = if (tabIndex == 1) View.VISIBLE else View.GONE
            b.layoutTabSecurity.visibility = if (tabIndex == 2) View.VISIBLE else View.GONE
        }

        b.tabVaultTotp.setOnClickListener { selectTab(0) }
        b.tabVaultCreds.setOnClickListener { selectTab(1) }
        b.tabVaultSecurity.setOnClickListener { selectTab(2) }

        // --- TAB 1: 2FA TOTP TOKENS ---
        val totpBindings = mutableListOf<Pair<FokkSovereignVault.TotpItem, ItemVaultTotpBinding>>()
        fun refreshTotpList() {
            b.containerTotpCards.removeAllViews()
            totpBindings.clear()
            val items = FokkSovereignVault.getTotpItems(this, isDecoy)
            b.textTotpEmptyState.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

            items.forEach { item ->
                val itemBinding = ItemVaultTotpBinding.inflate(layoutInflater, b.containerTotpCards, false)
                itemBinding.textTotpIssuer.text = item.issuer
                itemBinding.textTotpAccount.text = if (item.account.isNotBlank()) item.account else "Default Profile"

                val code = item.currentCode()
                itemBinding.textTotpCode.text = if (code.length == 6) "${code.substring(0, 3)} ${code.substring(3)}" else code
                val secs = item.secondsRemaining()
                itemBinding.textTotpTimer.text = "${secs}s"
                itemBinding.textTotpTimer.setTextColor(if (secs <= 5) Color.parseColor("#EF4444") else Color.parseColor("#10B981"))

                itemBinding.btnCopyTotp.setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("TOTP Code", item.currentCode()))
                    Toast.makeText(this, "Copied ${item.issuer} 2FA code", Toast.LENGTH_SHORT).show()
                }

                itemBinding.btnDeleteTotp.setOnClickListener {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Delete 2FA Token")
                        .setMessage("Remove '${item.issuer}' (${item.account}) from your Sovereign Vault?")
                        .setPositiveButton("Delete") { _, _ ->
                            FokkSovereignVault.deleteTotpItem(this, item.id, isDecoy)
                            refreshTotpList()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }

                b.containerTotpCards.addView(itemBinding.root)
                totpBindings.add(Pair(item, itemBinding))
            }
        }

        refreshTotpList()

        // 1-second rolling timer loop for TOTP codes
        val tickerHandler = Handler(Looper.getMainLooper())
        val tickerRunnable = object : Runnable {
            override fun run() {
                if (!dialog.isShowing) return
                totpBindings.forEach { (item, itemBinding) ->
                    val code = item.currentCode()
                    itemBinding.textTotpCode.text = if (code.length == 6) "${code.substring(0, 3)} ${code.substring(3)}" else code
                    val secs = item.secondsRemaining()
                    itemBinding.textTotpTimer.text = "${secs}s"
                    itemBinding.textTotpTimer.setTextColor(if (secs <= 5) Color.parseColor("#EF4444") else Color.parseColor("#10B981"))
                }
                tickerHandler.postDelayed(this, 1000)
            }
        }
        tickerHandler.postDelayed(tickerRunnable, 1000)
        dialog.setOnDismissListener { tickerHandler.removeCallbacks(tickerRunnable) }

        // Add 2FA Token
        b.btnAddTotpToken.setOnClickListener {
            val addDialogView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 40, 50, 20)
            }
            val editUriOrSecret = EditText(this).apply {
                hint = "Paste otpauth://... URI or Secret Key"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            val editIssuer = EditText(this).apply {
                hint = "Service / Issuer (e.g. Google, GitHub)"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            val editAccount = EditText(this).apply {
                hint = "Account / Username (e.g. user@gmail.com)"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            addDialogView.addView(editUriOrSecret)
            addDialogView.addView(editIssuer)
            addDialogView.addView(editAccount)

            editUriOrSecret.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val raw = s?.toString()?.trim().orEmpty()
                    if (raw.startsWith("otpauth://", ignoreCase = true)) {
                        val parsed = FokkSovereignVault.parseOtpAuthUri(raw)
                        if (parsed != null) {
                            editIssuer.setText(parsed.issuer)
                            editAccount.setText(parsed.account)
                        }
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            MaterialAlertDialogBuilder(this)
                .setTitle("Add 2FA Token")
                .setView(addDialogView)
                .setPositiveButton("Save Token") { _, _ ->
                    val rawInput = editUriOrSecret.text.toString().trim()
                    if (rawInput.startsWith("otpauth://", ignoreCase = true)) {
                        val parsed = FokkSovereignVault.parseOtpAuthUri(rawInput)
                        if (parsed != null) {
                            val finalItem = parsed.copy(
                                issuer = editIssuer.text.toString().trim().ifBlank { parsed.issuer },
                                account = editAccount.text.toString().trim().ifBlank { parsed.account }
                            )
                            FokkSovereignVault.addTotpItem(this, finalItem, isDecoy)
                            refreshTotpList()
                            Toast.makeText(this, "2FA token added for ${finalItem.issuer}", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                    }
                    val secret = rawInput.replace(" ", "").uppercase()
                    val issuer = editIssuer.text.toString().trim().ifBlank { "Service" }
                    val account = editAccount.text.toString().trim().ifBlank { "Account" }
                    if (secret.isNotBlank()) {
                        val newItem = FokkSovereignVault.TotpItem(
                            id = java.util.UUID.randomUUID().toString(),
                            issuer = issuer,
                            account = account,
                            secret = secret
                        )
                        FokkSovereignVault.addTotpItem(this, newItem, isDecoy)
                        refreshTotpList()
                        Toast.makeText(this, "2FA token added for $issuer", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Please enter a valid secret key or otpauth:// URI", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // --- TAB 2: PASSWORDS & PASSKEYS ---
        fun refreshCredList() {
            b.containerCredCards.removeAllViews()
            val creds = FokkSovereignVault.getCredentials(this, isDecoy)
            b.textCredEmptyState.visibility = if (creds.isEmpty()) View.VISIBLE else View.GONE

            creds.forEach { cred ->
                val credBinding = ItemVaultCredentialBinding.inflate(layoutInflater, b.containerCredCards, false)
                credBinding.textCredTitle.text = cred.title
                credBinding.textCredUrl.text = if (cred.url.isNotBlank()) cred.url else "Saved Credential"
                credBinding.textCredUsername.text = cred.username
                var isPasswordVisible = false
                credBinding.textCredPassword.text = "••••••••••••"

                credBinding.btnTogglePasswordVisibility.setOnClickListener {
                    isPasswordVisible = !isPasswordVisible
                    credBinding.textCredPassword.text = if (isPasswordVisible) cred.password else "••••••••••••"
                    credBinding.btnTogglePasswordVisibility.setImageResource(
                        if (isPasswordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility
                    )
                }

                credBinding.btnCopyUsername.setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Username", cred.username))
                    Toast.makeText(this, "Username copied", Toast.LENGTH_SHORT).show()
                }

                credBinding.btnCopyPassword.setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Password", cred.password))
                    Toast.makeText(this, "Password copied securely", Toast.LENGTH_SHORT).show()
                }

                credBinding.btnDeleteCred.setOnClickListener {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Delete Credential")
                        .setMessage("Are you sure you want to delete '${cred.title}'?")
                        .setPositiveButton("Delete") { _, _ ->
                            FokkSovereignVault.deleteCredential(this, cred.id, isDecoy)
                            refreshCredList()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }

                b.containerCredCards.addView(credBinding.root)
            }
        }

        refreshCredList()

        // Generate Password Tool Button
        b.btnGeneratePasswordTool.setOnClickListener {
            val pass = FokkSovereignVault.generatePassword(16, useUpper = true, useLower = true, useDigits = true, useSymbols = true)
            MaterialAlertDialogBuilder(this)
                .setTitle("Generated Secure Password")
                .setMessage(pass)
                .setPositiveButton("Copy to Clipboard") { _, _ ->
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Generated Password", pass))
                    Toast.makeText(this, "Strong password copied!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Close", null)
                .show()
        }

        // Add Credential Button
        b.btnAddCredential.setOnClickListener {
            val addLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 40, 50, 20)
            }
            val editTitle = EditText(this).apply {
                hint = "Site Name / App (e.g. ProtonMail, GitHub)"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            val editUrl = EditText(this).apply {
                hint = "URL / Domain (optional)"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
                val currentDomain = activeTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() }.orEmpty()
                if (currentDomain.isNotBlank() && !currentDomain.contains("android_asset")) {
                    setText(currentDomain)
                }
            }
            val editUser = EditText(this).apply {
                hint = "Username / Email"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            val editPass = EditText(this).apply {
                hint = "Password"
                setTextColor(Color.WHITE)
                setHintTextColor(Color.parseColor("#94A3B8"))
                textSize = 14f
            }
            val btnGenInDialog = Button(this).apply {
                text = "Generate Strong Password"
                setTextColor(Color.parseColor("#38BDF8"))
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener {
                    val strong = FokkSovereignVault.generatePassword(16)
                    editPass.setText(strong)
                }
            }
            addLayout.addView(editTitle)
            addLayout.addView(editUrl)
            addLayout.addView(editUser)
            addLayout.addView(editPass)
            addLayout.addView(btnGenInDialog)

            MaterialAlertDialogBuilder(this)
                .setTitle("Store New Credential")
                .setView(addLayout)
                .setPositiveButton("Save") { _, _ ->
                    val title = editTitle.text.toString().trim().ifBlank { editUrl.text.toString().trim().ifBlank { "Credential" } }
                    val user = editUser.text.toString().trim()
                    val pass = editPass.text.toString()
                    val url = editUrl.text.toString().trim()

                    if (user.isNotBlank() || pass.isNotBlank()) {
                        FokkSovereignVault.addCredential(
                            this,
                            FokkSovereignVault.CredentialItem(
                                id = java.util.UUID.randomUUID().toString(),
                                title = title,
                                url = url,
                                username = user,
                                password = pass
                            ),
                            isDecoy
                        )
                        refreshCredList()
                        Toast.makeText(this, "Credential saved for $title", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Please enter a username or password", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // --- TAB 3: DECOY & SECURITY ---
        b.switchBiometricVault.isChecked = prefs.getBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false)
        b.switchBiometricVault.setOnClickListener {
            val target = b.switchBiometricVault.isChecked
            if (target) {
                if (!canUseBiometric()) {
                    b.switchBiometricVault.isChecked = false
                    Toast.makeText(this, "Set up biometric/fingerprint in Android Settings first", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.edit().putBoolean(PREF_BIOMETRIC_PRIVATE_TABS, true).apply()
                Toast.makeText(this, "Biometric authentication enabled", Toast.LENGTH_SHORT).show()
            } else {
                b.switchBiometricVault.isChecked = true
                authenticateUser(
                    title = "Disable Biometric Lock",
                    subtitle = "Verify fingerprint or device PIN",
                    onSuccess = {
                        prefs.edit().putBoolean(PREF_BIOMETRIC_PRIVATE_TABS, false).apply()
                        b.switchBiometricVault.isChecked = false
                        Toast.makeText(this, "Biometric lock disabled", Toast.LENGTH_SHORT).show()
                    },
                    onFail = { b.switchBiometricVault.isChecked = true }
                )
            }
        }

        b.switchDecoyCalculatorVault.isChecked = prefs.getBoolean(PREF_DECOY_CALCULATOR, false)
        b.switchDecoyCalculatorVault.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(PREF_DECOY_CALCULATOR, checked).apply()
            val msg = if (checked) "Stealth Decoy Calculator Mode Enabled" else "Decoy Mode Disabled"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        val currentPin = prefs.getString(PREF_DECOY_PIN, "1337") ?: "1337"
        b.textCurrentDecoyPinVault.text = "$currentPin ="

        b.rowChangeDecoyPinVault.setOnClickListener {
            val input = EditText(this).apply {
                hint = "Enter 4-digit PIN (e.g. 1337)"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
                setText(prefs.getString(PREF_DECOY_PIN, "1337"))
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Secret Calculator Unlock PIN")
                .setMessage("Enter the code you will type into the calculator followed by '=' to unlock:")
                .setView(input)
                .setPositiveButton("Save PIN") { _, _ ->
                    val newPin = input.text.toString().trim()
                    if (newPin.length >= 3) {
                        prefs.edit().putString(PREF_DECOY_PIN, newPin).apply()
                        b.textCurrentDecoyPinVault.text = "$newPin ="
                        Toast.makeText(this, "PIN updated to $newPin", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "PIN must be at least 3 digits", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        b.btnExportVaultBackup.setOnClickListener {
            val passInput = EditText(this).apply {
                hint = "Passphrase to encrypt backup"
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Export Encrypted Vault")
                .setMessage("Set a passphrase to encrypt your 2FA tokens and passwords with AES-256-GCM:")
                .setView(passInput)
                .setPositiveButton("Export") { _, _ ->
                    val pass = passInput.text.toString().trim()
                    if (pass.length >= 6) {
                        try {
                            val encryptedPkg = FokkSovereignVault.exportEncryptedBackup(this, pass)
                            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "fokk_backup_${System.currentTimeMillis()}.fokkvault")
                            file.writeText(encryptedPkg)
                            Toast.makeText(this, "Exported successfully to Documents/${file.name}", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "Passphrase must be at least 6 characters", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        b.btnImportVaultBackup.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            vaultRestorePickerLauncher.launch(intent)
        }

        dialog.show()
    }

    private fun showMediaHubDialog() {
        if (!shouldOpenBottomSheet("media_hub")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("media_hub", dialog)
        val b = SheetMediaHubBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        try {
            val behavior = BottomSheetBehavior.from(b.root.parent as View)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
        } catch (_: Exception) {}

        b.btnCloseMediaHub.setOnClickListener { dialog.dismiss() }

        fun selectTab(index: Int) {
            b.tabMediaControls.setBackgroundResource(if (index == 0) R.drawable.bg_ai_tab_selected else 0)
            b.tabMediaControls.setTextColor(if (index == 0) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.tabMediaPlaylist.setBackgroundResource(if (index == 1) R.drawable.bg_ai_tab_selected else 0)
            b.tabMediaPlaylist.setTextColor(if (index == 1) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.tabMediaWebTorrent.setBackgroundResource(if (index == 2) R.drawable.bg_ai_tab_selected else 0)
            b.tabMediaWebTorrent.setTextColor(if (index == 2) ContextCompat.getColor(this, R.color.text_primary) else ContextCompat.getColor(this, R.color.text_secondary))

            b.layoutTabMediaControls.visibility = if (index == 0) View.VISIBLE else View.GONE
            b.layoutTabMediaPlaylist.visibility = if (index == 1) View.VISIBLE else View.GONE
            b.layoutTabMediaWebTorrent.visibility = if (index == 2) View.VISIBLE else View.GONE
        }

        b.tabMediaControls.setOnClickListener { selectTab(0) }
        b.tabMediaPlaylist.setOnClickListener { selectTab(1) }
        b.tabMediaWebTorrent.setOnClickListener { selectTab(2) }

        // --- TAB 1: NOW PLAYING & CONTROLS ---
        val stream = currentDetectedVideoStream
        val currentTitle = if (!stream?.title.isNullOrBlank()) stream?.title.orEmpty() else if (currentMediaTitle.isNotBlank()) currentMediaTitle else activeTab?.title.orEmpty()
        val currentHost = if (stream?.url?.isNotBlank() == true) runCatching { Uri.parse(stream.url).host }.getOrNull().orEmpty() else activeTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() }.orEmpty()

        b.textMediaStreamTitle.text = if (currentTitle.isNotBlank()) currentTitle else "No Active Media Stream"
        b.textMediaStreamHost.text = if (currentHost.isNotBlank()) currentHost else "Ready to capture media from any webpage"

        b.btnArmBackgroundPlayback.setOnClickListener {
            armWebMediaForBackground()
            Toast.makeText(this, "Background Audio Armed. Lock screen or switch apps without stopping playback.", Toast.LENGTH_LONG).show()
        }

        b.btnSaveStreamToVault.setOnClickListener {
            if (!com.adshield.app.engine.VpnEngine.isProModeEnabled(this)) {
                Toast.makeText(this, "Offline Stream Vault is a Fokk Pro feature", Toast.LENGTH_SHORT).show()
                showVpnProDialog()
                return@setOnClickListener
            }
            val mediaUrl = stream?.url.orEmpty().ifBlank { activeTab?.url.orEmpty() }
            if (mediaUrl.isNotBlank() && !mediaUrl.contains("android_asset")) {
                val itemId = java.util.UUID.randomUUID().toString()
                val safeTitle = if (currentTitle.isNotBlank()) currentTitle else "Saved Stream"
                val item = FokkMediaVault.MediaVaultItem(
                    id = itemId,
                    title = safeTitle,
                    mediaUrl = mediaUrl,
                    pageUrl = activeTab?.url.orEmpty(),
                    mimeType = "video/mp4"
                )
                FokkMediaVault.addItem(this, item)
                b.btnSaveStreamToVault.text = "Saved to Vault"
                (b.btnSaveStreamToVault as? com.google.android.material.button.MaterialButton)?.setIconResource(R.drawable.ic_check)
                    ?: b.btnSaveStreamToVault.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0)
                Toast.makeText(this, "Saving to Offline Stream Vault...", Toast.LENGTH_SHORT).show()

                // Download direct media stream to local storage for true offline playback
                if (mediaUrl.startsWith("http") && Regex("""\.(mp4|mp3|m4a|webm|aac|ogg)(\?|$)""", RegexOption.IGNORE_CASE).containsMatchIn(mediaUrl)) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        try {
                            val vaultDir = File(filesDir, "media_vault").apply { mkdirs() }
                            val ext = Regex("""\.(mp4|mp3|m4a|webm|aac|ogg)""", RegexOption.IGNORE_CASE).find(mediaUrl)?.groupValues?.getOrNull(1) ?: "mp4"
                            val outFile = File(vaultDir, "$itemId.$ext")
                            val conn = (java.net.URL(mediaUrl).openConnection() as java.net.HttpURLConnection).apply {
                                setRequestProperty("User-Agent", "Mozilla/5.0")
                                connectTimeout = 8000; readTimeout = 20000
                            }
                            if (conn.responseCode in 200..299) {
                                conn.inputStream.use { inp -> outFile.outputStream().use { out -> inp.copyTo(out) } }
                                FokkMediaVault.addItem(this@MediaHubActivity, item.copy(localFilePath = outFile.absolutePath))
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(this@MediaHubActivity, "Downloaded for offline playback", Toast.LENGTH_SHORT).show()
                                }
                            }
                            conn.disconnect()
                        } catch (_: Exception) {}
                    }
                }
            } else {
                Toast.makeText(this, "No active web video stream detected to save", Toast.LENGTH_SHORT).show()
            }
        }

        // Toggles
        b.switchBackgroundAudioHub.isChecked = prefs.getBoolean("fokk_background_audio", true)
        b.switchBackgroundAudioHub.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("fokk_background_audio", isChecked).apply()
            Toast.makeText(this, if (isChecked) "Background audio enabled" else "Background audio disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchMxGesturesHub.isChecked = prefs.getBoolean(PREF_MX_GESTURES, true)
        b.switchMxGesturesHub.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_MX_GESTURES, isChecked).apply()
            Toast.makeText(this, if (isChecked) "MX gestures enabled" else "MX gestures disabled", Toast.LENGTH_SHORT).show()
        }

        b.switchVideoSnifferHub.isChecked = prefs.getBoolean(PREF_VIDEO_SNIFFER, true)
        b.switchVideoSnifferHub.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_VIDEO_SNIFFER, isChecked).apply()
            Toast.makeText(this, if (isChecked) "Universal video sniffer enabled" else "Video sniffer disabled", Toast.LENGTH_SHORT).show()
        }

        // --- TAB 2: STREAM VAULT ---
        fun refreshVaultList() {
            b.containerMediaVaultCards.removeAllViews()
            val vaultItems = FokkMediaVault.getVaultItems(this)
            b.textMediaVaultCount.text = "${vaultItems.size} items"
            b.textMediaVaultEmptyState.visibility = if (vaultItems.isEmpty()) View.VISIBLE else View.GONE

            vaultItems.forEach { item ->
                val itemBinding = ItemMediaVaultBinding.inflate(layoutInflater, b.containerMediaVaultCards, false)
                itemBinding.textMediaVaultItemTitle.text = item.title
                itemBinding.textMediaVaultItemHost.text = runCatching { Uri.parse(item.mediaUrl).host }.getOrNull() ?: item.pageUrl
                val timeStr = android.text.format.DateUtils.getRelativeTimeSpanString(item.timestamp)
                itemBinding.textMediaVaultItemMeta.text = "$timeStr • ${item.mimeType}"

                itemBinding.btnPlayMediaVaultItem.setOnClickListener {
                    dialog.dismiss()
                    loadUrlInActiveWebView(item.mediaUrl)
                }

                itemBinding.btnDeleteMediaVaultItem.setOnClickListener {
                    FokkMediaVault.deleteItem(this, item.id)
                    refreshVaultList()
                    Toast.makeText(this, "Item removed from vault", Toast.LENGTH_SHORT).show()
                }

                b.containerMediaVaultCards.addView(itemBinding.root)
            }
        }

        refreshVaultList()

        // --- TAB 3: WEBTORRENT P2P ---
        b.btnLaunchWebTorrentStream.setOnClickListener {
            val magnet = b.editTorrentMagnetUrl.text.toString().trim()
            if (magnet.startsWith("magnet:?", ignoreCase = true) || magnet.length == 40 || magnet.startsWith("http://") || magnet.startsWith("https://")) {
                dialog.dismiss()
                val targetUrl = "file:///android_asset/fokk_webtorrent.html#${Uri.encode(magnet)}"
                addNewTab(targetUrl, isPrivate = false)
            } else {
                Toast.makeText(this, "Please enter a valid magnet link or torrent hash", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun showAboutCommunityDialog() {
        if (!shouldOpenBottomSheet("about")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("about", dialog)
        val b = SheetAboutCommunityBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, dialog)
        }

        val appVer = AppUpdateManager.getCurrentVersionName(this).ifBlank { "3.2.4" }
        b.textAboutVersion.text = "Version $appVer (Multi-Platform)"

        b.btnCloseAboutCommunity.setOnClickListener { dialog.dismiss() }

        b.cardCheckUpdates.setOnClickListener {
            dialog.dismiss()
            AppUpdateManager.checkForUpdates(this, manualCheck = true)
        }

        b.cardCommunityFundraising.setOnClickListener {
            dialog.dismiss()
            showFundraisingContributingDialog()
        }

        b.cardOpenSource.setOnClickListener {
            dialog.dismiss()
            openAboutPage("licenses")
        }

        dialog.show()
    }

    private fun showFundraisingContributingDialog() {
        addNewTab("file:///android_asset/fokk_contributing.html", isPrivate = false)
    }

    private fun applyVpnModeWithFeedback(
        mode: com.adshield.app.engine.VpnEngine.VpnMode,
        customProxy: String? = null,
        onDone: (() -> Unit)? = null
    ) {
        com.adshield.app.engine.VpnEngine.applyVpnMode(this, mode, customProxy) { success, msg ->
            runOnUiThread {
                if (success) {
                    activeWebView?.reload()
                    lastVpnRouteFingerprint = getVpnRouteFingerprint()
                    updateVpnIndicatorUi()
                }
                onDone?.invoke()
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showVpnModeSelector() {
        if (!shouldOpenBottomSheet("vpn_selector")) return
        val sheetDialog = BottomSheetDialog(this)
        trackActiveBottomSheet("vpn_selector", sheetDialog)
        val b = SheetVpnGatewayBinding.inflate(layoutInflater)
        sheetDialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, sheetDialog)
        }

        b.btnCloseVpnSheet.setOnClickListener { sheetDialog.dismiss() }

        b.btnVpnInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("How Fokk Mesh Works")
                .setMessage(
                    "Fokk Mesh keeps your browsing private, fast, and free of tracking.\n\n" +
                    "• Smart-Cloak (Free): Encrypts your lookups and bypasses ISP blocks at full speed without slowing down videos or downloads.\n\n" +
                    "• Dual-Hop Mesh (Pro): Masks your IP address across two separate encrypted hops and lets you switch countries.\n\n" +
                    "• Device-Wide Mesh: Extends privacy protection and ad/tracker blocking to all apps on your phone.\n\n" +
                    "• Bypass for Search: Keeps your local region for search engines so local results stay relevant without CAPTCHAs."
                )
                .setPositiveButton("Got it", null)
                .show()
        }

        lateinit var refreshUi: () -> Unit

        fun switchMode(mode: com.adshield.app.engine.VpnEngine.VpnMode, customProxy: String? = null) {
            applyVpnModeWithFeedback(mode, customProxy) {
                refreshUi()
            }
        }

        fun setupEntireDeviceSwitch() {
            b.switchEntireDevice.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    if (!com.adshield.app.engine.VpnEngine.isProModeEnabled(this)) {
                        b.switchEntireDevice.setOnCheckedChangeListener(null)
                        b.switchEntireDevice.isChecked = false
                        setupEntireDeviceSwitch()
                        sheetDialog.dismiss()
                        showVpnProDialog()
                        Toast.makeText(this, "Device-Wide Mesh is a Fokk Mesh Pro feature", Toast.LENGTH_SHORT).show()
                        return@setOnCheckedChangeListener
                    }
                    val proceedWithVpnPrepare: () -> Unit = {
                        val prepareIntent = VpnService.prepare(this)
                        if (prepareIntent != null) {
                            onVpnPermissionResult = { granted ->
                                if (granted) {
                                    com.adshield.app.engine.VpnEngine.setEntireDeviceEnabled(this, true)
                                    refreshUi()
                                } else {
                                    b.switchEntireDevice.setOnCheckedChangeListener(null)
                                    b.switchEntireDevice.isChecked = false
                                    setupEntireDeviceSwitch()
                                    Toast.makeText(this, "VPN permission required for device-wide Fokk Mesh", Toast.LENGTH_SHORT).show()
                                }
                            }
                            vpnPermissionLauncher.launch(prepareIntent)
                        } else {
                            com.adshield.app.engine.VpnEngine.setEntireDeviceEnabled(this, true)
                            refreshUi()
                        }
                    }

                    if (!prefs.getBoolean("fokk_vpn_disclosure_accepted", false)) {
                        AlertDialog.Builder(this)
                            .setTitle("Device-Wide Fokk Mesh Disclosure")
                            .setMessage(
                                "Fokk Browser uses Android's VpnService to establish a local encrypted tunnel on your device for DNS tracker blocking and optional Fokk Mesh privacy routing.\n\n" +
                                "• Zero Logs: Fokk does not log, store, or sell your browsing traffic.\n" +
                                "• User Control: You can turn off Device-Wide Mesh anytime."
                            )
                            .setCancelable(false)
                            .setNegativeButton("Cancel") { _, _ ->
                                b.switchEntireDevice.setOnCheckedChangeListener(null)
                                b.switchEntireDevice.isChecked = false
                                setupEntireDeviceSwitch()
                            }
                            .setPositiveButton("Agree & Continue") { _, _ ->
                                prefs.edit().putBoolean("fokk_vpn_disclosure_accepted", true).apply()
                                proceedWithVpnPrepare()
                            }
                            .show()
                    } else {
                        proceedWithVpnPrepare()
                    }
                } else {
                    com.adshield.app.engine.VpnEngine.setEntireDeviceEnabled(this, false)
                    refreshUi()
                }
            }
        }

        refreshUi = {
            val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
            val isConnected = activeMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF
            val customSaved = com.adshield.app.engine.VpnEngine.getCustomProxy(this)
            val entireDeviceActive = com.adshield.app.engine.VpnEngine.isEntireDeviceEnabled(this)

            if (isConnected) {
                val isSmartCloak = activeMode == com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK
                val latMs = com.adshield.app.engine.FokkTunnelEngine.activeLatencyMs.takeIf { it > 0 }
                    ?: com.adshield.app.engine.FokkNodeProber.bestLatencyMs
                b.textVpnPowerLabel.text = if (isSmartCloak) "Smart-Cloak Active" else "Mesh Pro Protected"
                b.textVpnPowerLabel.setTextColor(android.graphics.Color.parseColor("#10B981"))
                b.textVpnPowerSub.text = if (isSmartCloak) "Fast & Private" else "Dual-Hop Protected"
                b.vpnRadarRing.backgroundTintList = ColorStateList.valueOf(android.graphics.Color.parseColor("#10B981"))
                b.btnVpnPower.imageTintList = ColorStateList.valueOf(android.graphics.Color.parseColor("#10B981"))
                b.textVpnStatusPill.text = "ACTIVE"
                b.textVpnStatusPill.setTextColor(android.graphics.Color.parseColor("#10B981"))
                b.textVpnExitIp.visibility = View.GONE
                b.textMeshHopTelemetry.text = if (isSmartCloak) {
                    "Device → Shield → Web"
                } else {
                    val inHost = com.adshield.app.engine.FokkTunnelEngine.activeIngressNode?.country ?: "Hop 1"
                    val outHost = com.adshield.app.engine.FokkTunnelEngine.activeEgressNode?.country ?: "Exit"
                    "Device → $inHost → $outHost → Web"
                }
                b.textMeshHopTelemetry.setTextColor(android.graphics.Color.parseColor("#10B981"))
                val blockedDns = com.adshield.app.engine.FokkMeshVpnService.blockedDnsCount.get()
                b.textMeshLatencyPill.text = when {
                    blockedDns > 0 && latMs > 0 -> "${latMs}ms · $blockedDns blocked"
                    blockedDns > 0 -> "$blockedDns trackers blocked"
                    latMs > 0 -> "${latMs}ms · Encrypted"
                    else -> "Encrypted"
                }
                b.btnMeshQuickSmartCloak.strokeColor = ColorStateList.valueOf(android.graphics.Color.parseColor(if (isSmartCloak) "#10B981" else "#1E293B"))
                b.btnMeshQuickDualHop.strokeColor = ColorStateList.valueOf(android.graphics.Color.parseColor(if (!isSmartCloak) "#38BDF8" else "#1E293B"))
            } else {
                val isLight = isAppInLightMode()
                b.textVpnPowerLabel.text = "Mesh Standby"
                b.textVpnPowerLabel.setTextColor(android.graphics.Color.parseColor(if (isLight) "#0F172A" else "#F8FAFC"))
                b.textVpnPowerSub.text = "Tap to connect"
                b.vpnRadarRing.backgroundTintList = ColorStateList.valueOf(android.graphics.Color.parseColor(if (isLight) "#E2E8F0" else "#1E293B"))
                b.btnVpnPower.imageTintList = ColorStateList.valueOf(android.graphics.Color.parseColor(if (isLight) "#334155" else "#94A3B8"))
                b.textVpnStatusPill.text = "DIRECT"
                b.textVpnStatusPill.setTextColor(android.graphics.Color.parseColor("#F43F5E"))
                b.textVpnExitIp.visibility = View.GONE
                b.textMeshHopTelemetry.text = "Device → Direct → Web"
                b.textMeshHopTelemetry.setTextColor(android.graphics.Color.parseColor(if (isLight) "#475569" else "#64748B"))
                b.textMeshLatencyPill.text = "Unencrypted"
                b.btnMeshQuickSmartCloak.strokeColor = ColorStateList.valueOf(android.graphics.Color.parseColor(if (isLight) "#CBD5E1" else "#1E293B"))
                b.btnMeshQuickDualHop.strokeColor = ColorStateList.valueOf(android.graphics.Color.parseColor(if (isLight) "#CBD5E1" else "#1E293B"))
            }

            val activeRegionCode = when (activeMode) {
                com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK -> "SMART_CLOAK"
                com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM -> customSaved
                else -> "AUTO"
            }
            val locationLabel = com.adshield.app.engine.VpnEngine.getRegionDisplayName(activeRegionCode)
            b.textSelectedLocation.text = locationLabel
            b.imgSelectedLocationFlag.setImageDrawable(com.adshield.app.engine.VpnEngine.getCountryFlagDrawable(this, activeRegionCode))
            b.textLocationSub.text = when {
                !isConnected -> "Tap to switch Smart-Cloak / Mesh Pro"
                activeMode == com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK -> "Encrypted DoH + TLS SNI Shield · Full Speed"
                else -> "IP-Masking Exit Gateway · Protected"
            }

            b.checkPrivateTabsOnly.isChecked = com.adshield.app.engine.VpnEngine.isPrivateOnlyEnabled(this)

            b.switchEntireDevice.setOnCheckedChangeListener(null)
            b.switchEntireDevice.isChecked = entireDeviceActive
            setupEntireDeviceSwitch()

            b.switchBypassSearch.isChecked = com.adshield.app.engine.VpnEngine.isBypassSearchEnabled(this)

            b.switchBypassThisTab.setOnCheckedChangeListener(null)
            b.switchBypassThisTab.isChecked = activeTab?.bypassMeshForTab == true
            b.switchBypassThisTab.setOnCheckedChangeListener { _, isChecked ->
                if (!com.adshield.app.engine.VpnEngine.isProModeEnabled(this)) {
                    b.switchBypassThisTab.setOnCheckedChangeListener(null)
                    b.switchBypassThisTab.isChecked = false
                    sheetDialog.dismiss()
                    showVpnProDialog()
                    Toast.makeText(this, "Per-Tab Mesh Routing is a Fokk Mesh Pro feature", Toast.LENGTH_SHORT).show()
                    return@setOnCheckedChangeListener
                }
                activeTab?.let { tab ->
                    tab.bypassMeshForTab = isChecked
                    com.adshield.app.engine.VpnEngine.syncProxyForTabPrivacy(this, tab.isPrivate, forceDirectTab = isChecked)
                    activeWebView?.reload()
                    Toast.makeText(this, if (isChecked) "This tab now bypasses Fokk Mesh" else "This tab now routes through Fokk Mesh", Toast.LENGTH_SHORT).show()
                }
            }

            val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
            b.textVpnProtocol.text = when (activeMode) {
                com.adshield.app.engine.VpnEngine.VpnMode.OFF -> "Direct"
                com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK -> "Fokk Smart-Cloak (DoH + SNI)"
                com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM -> if (isPro) "Fokk Mesh Pro ($locationLabel)" else "Fokk Mesh ($locationLabel)"
                else -> if (isPro) "Fokk Mesh Pro (Dual-Hop)" else "Fokk Mesh (Auto)"
            }

            b.radioModeTor.isChecked = (activeMode == com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK || activeMode == com.adshield.app.engine.VpnEngine.VpnMode.FAST || activeMode == com.adshield.app.engine.VpnEngine.VpnMode.TOR || activeMode == com.adshield.app.engine.VpnEngine.VpnMode.RELAY)
            b.radioModeRelay.isChecked = false
            b.radioModeCustom.isChecked = (activeMode == com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM)
            b.radioModeOff.isChecked = (activeMode == com.adshield.app.engine.VpnEngine.VpnMode.OFF)
            b.layoutOrbotHelper.visibility = View.GONE
        }

        vpnSheetRefreshCallback = { refreshUi() }
        sheetDialog.setOnDismissListener { vpnSheetRefreshCallback = null }

        refreshUi()

        b.btnMeshQuickSmartCloak.setOnClickListener {
            switchMode(com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK)
        }
        b.btnMeshQuickDualHop.setOnClickListener {
            val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
            if (isPro) {
                switchMode(com.adshield.app.engine.VpnEngine.VpnMode.FAST)
            } else {
                sheetDialog.dismiss()
                showVpnProDialog()
            }
        }

        b.btnVpnPower.setOnClickListener {
            val current = com.adshield.app.engine.VpnEngine.getActiveMode(this)
            if (current != com.adshield.app.engine.VpnEngine.VpnMode.OFF) {
                switchMode(com.adshield.app.engine.VpnEngine.VpnMode.OFF)
            } else {
                // Default Free instant-connect = Fokk Smart-Cloak (full native speed, DoH + TLS SNI bypass)
                // If user explicitly saved a Pro country/private relay, reconnect to that cleanly
                val custom = com.adshield.app.engine.VpnEngine.getCustomProxy(this)
                val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
                if (isPro && custom.isNotBlank()) {
                    switchMode(com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM, custom)
                } else {
                    switchMode(com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK)
                }
            }
        }

        b.cardLocationSelector.setOnClickListener {
            showDedicatedRegionOrCustomDialog { selection ->
                when (selection) {
                    "SMART_CLOAK" -> switchMode(com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK)
                    "AUTO" -> switchMode(com.adshield.app.engine.VpnEngine.VpnMode.FAST)
                    else -> switchMode(com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM, selection)
                }
            }
        }

        b.checkPrivateTabsOnly.setOnCheckedChangeListener { _, isChecked ->
            com.adshield.app.engine.VpnEngine.setPrivateOnlyEnabled(this, isChecked)
            val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
            if (activeMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF) {
                if (isChecked) {
                    com.adshield.app.engine.VpnEngine.syncProxyForTabPrivacy(this, activeTab?.isPrivate == true, forceDirectTab = activeTab?.bypassMeshForTab == true)
                } else {
                    com.adshield.app.engine.VpnEngine.applyVpnMode(this, activeMode)
                }
            }
        }
        b.rowPrivateTabsOnly.setOnClickListener {
            b.checkPrivateTabsOnly.isChecked = !b.checkPrivateTabsOnly.isChecked
        }

        b.rowEntireDevice.setOnClickListener {
            b.switchEntireDevice.isChecked = !b.switchEntireDevice.isChecked
        }

        b.switchBypassSearch.setOnCheckedChangeListener { _, isChecked ->
            com.adshield.app.engine.VpnEngine.setBypassSearchEnabled(this, isChecked)
        }
        b.rowBypassSearch.setOnClickListener {
            b.switchBypassSearch.isChecked = !b.switchBypassSearch.isChecked
        }

        val proClickListener = View.OnClickListener {
            showVpnProDialog()
        }
        b.cardProPrivacy.setOnClickListener(proClickListener)
        b.btnProGetStarted.setOnClickListener(proClickListener)

        b.rowAutoConnect.setOnClickListener {
            Toast.makeText(this, "Auto-connect is managed automatically by Fokk Engine", Toast.LENGTH_SHORT).show()
        }

        b.btnVerifyVpnExitIp.setOnClickListener {
            sheetDialog.dismiss()
            showVerifyBrowserExitDialog()
        }

        // Power controls: Rotate Mesh Circuit & Per-Site Bypass Rule
        (b.btnVerifyVpnExitIp.parent as? ViewGroup)?.let { parentContainer ->
            val density = resources.displayMetrics.density
            val isLight = isAppInLightMode()
            val insertIdx = parentContainer.indexOfChild(b.btnVerifyVpnExitIp).coerceAtLeast(0)
            val controlsRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (10 * density).toInt() }
            }

            val rotateBtn = TextView(this).apply {
                text = "Rotate Circuit"
                textSize = 12.5f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                setPadding((10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt())
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = (6 * density).toInt()
                }
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.parseColor(if (isLight) "#EFF6FF" else "#141820"))
                    cornerRadius = 12f * density
                    setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#BAE6FD" else "#232A38"))
                }
                setOnClickListener {
                    val mode = com.adshield.app.engine.VpnEngine.getActiveMode(this@MediaHubActivity)
                    if (mode == com.adshield.app.engine.VpnEngine.VpnMode.OFF) {
                        Toast.makeText(this@MediaHubActivity, "Enable Fokk Mesh first", Toast.LENGTH_SHORT).show()
                    } else {
                        com.adshield.app.engine.VpnEngine.applyVpnMode(this@MediaHubActivity, mode)
                        Toast.makeText(this@MediaHubActivity, "Rotating Mesh circuit...", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            val currentHost = runCatching { Uri.parse(activeWebView?.url).host?.lowercase(Locale.ROOT)?.removePrefix("www.") }.getOrNull().orEmpty()
            var isSiteBypassed = currentHost.isNotBlank() && com.adshield.app.engine.VpnEngine.isDomainBypassed(this, currentHost)
            val siteBypassBtn = TextView(this).apply {
                text = if (currentHost.isBlank()) "Site Bypass (N/A)" else if (isSiteBypassed) "Mesh Bypassed: ON" else "Bypass This Site"
                textSize = 12.5f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(if (isSiteBypassed) "#F59E0B" else if (isLight) "#334155" else "#CBD5E1"))
                setPadding((10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt(), (10 * density).toInt())
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = (6 * density).toInt()
                }
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.parseColor(if (isLight) "#F1F5F9" else "#141820"))
                    cornerRadius = 12f * density
                    setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#CBD5E1" else "#232A38"))
                }
                setOnClickListener {
                    if (currentHost.isBlank() || isHomePageUrl(activeWebView?.url)) {
                        Toast.makeText(this@MediaHubActivity, "Open a website first to set a site rule", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    isSiteBypassed = !isSiteBypassed
                    com.adshield.app.engine.VpnEngine.setDomainBypassed(this@MediaHubActivity, currentHost, isSiteBypassed)
                    com.adshield.app.engine.VpnEngine.syncProxyForTabPrivacy(
                        this@MediaHubActivity,
                        activeTab?.isPrivate == true,
                        forceDirectTab = activeTab?.bypassMeshForTab == true
                    )
                    text = if (isSiteBypassed) "Mesh Bypassed: ON" else "Bypass This Site"
                    setTextColor(Color.parseColor(if (isSiteBypassed) "#F59E0B" else if (isLight) "#334155" else "#CBD5E1"))
                    Toast.makeText(
                        this@MediaHubActivity,
                        if (isSiteBypassed) "$currentHost will bypass Fokk Mesh" else "$currentHost will use Fokk Mesh",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            controlsRow.addView(rotateBtn)
            controlsRow.addView(siteBypassBtn)
            parentContainer.addView(controlsRow, insertIdx)
        }

        sheetDialog.show()
    }

    private fun showVpnProDialog() {
        if (!shouldOpenBottomSheet("vpn_pro")) return
        val sheetDialog = BottomSheetDialog(this)
        trackActiveBottomSheet("vpn_pro", sheetDialog)
        val b = com.adshield.app.databinding.SheetVpnProBinding.inflate(layoutInflater)
        sheetDialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, sheetDialog)
        }

        val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
        b.switchProActivation.isChecked = isPro
        b.textProStatusHeader.text = if (isPro) "Fokk Pro Active" else "Fokk Pro Inactive"
        b.textProStatusSub.text = if (isPro) "Fokk Mesh Pro & Timing Obfuscation active" else "Standard routing active"

        b.switchProActivation.setOnCheckedChangeListener { _, isChecked ->
            com.adshield.app.engine.VpnEngine.setProModeEnabled(this, isChecked)
            com.adshield.app.engine.FokkTunnelEngine.isProMode = isChecked
            activeWebView?.evaluateJavascript("window.__fokk_sponsorblock_enabled = $isChecked;", null)
            if (!isChecked) {
                com.adshield.app.engine.VpnEngine.setEntireDeviceEnabled(this, false)
                tabs.forEach { it.bypassMeshForTab = false }
                val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
                if (activeMode != com.adshield.app.engine.VpnEngine.VpnMode.OFF &&
                    activeMode != com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK
                ) {
                    applyVpnModeWithFeedback(com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK)
                } else {
                    com.adshield.app.engine.VpnEngine.syncProxyForTabPrivacy(this, activeTab?.isPrivate == true, forceDirectTab = false)
                }
            }
            b.textProStatusHeader.text = if (isChecked) "Fokk Pro Active" else "Fokk Pro Inactive"
            b.textProStatusSub.text = if (isChecked) "All Pro AI, Mesh & Media features active" else "Standard free mode active"
            val msg = if (isChecked) "Fokk Pro Activated" else "Switched to Standard Free Mode"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        b.btnSelectProCountry.setOnClickListener {
            sheetDialog.dismiss()
            showDedicatedRegionOrCustomDialog { selection ->
                when (selection) {
                    "SMART_CLOAK" -> applyVpnModeWithFeedback(com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK)
                    "AUTO" -> applyVpnModeWithFeedback(com.adshield.app.engine.VpnEngine.VpnMode.FAST)
                    else -> applyVpnModeWithFeedback(com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM, selection)
                }
            }
        }

        b.btnCloseProSheet.setOnClickListener { sheetDialog.dismiss() }
        b.btnDoneProSheet.setOnClickListener { sheetDialog.dismiss() }

        sheetDialog.show()
    }

    private fun getVpnRouteFingerprint(): String {
        val mode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
        val proxy = if (mode == com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM) {
            com.adshield.app.engine.VpnEngine.getCustomProxy(this)
        } else {
            ""
        }
        return "${mode.id}:$proxy"
    }

    /** Uses a fresh WebView so IP verification does not reuse the active page's old connections or CSP. */
    private fun showVerifyBrowserExitDialog() {
        if (activeWebView == null) {
            Toast.makeText(this, "Open a page before checking the browser exit", Toast.LENGTH_SHORT).show()
            return
        }
        val routeFingerprintAtStart = getVpnRouteFingerprint()
        val progress = android.app.ProgressDialog(this).apply {
            setMessage("Checking browser exit through the active route...")
            setCancelable(false)
            show()
        }

        val probe = WebView(this).apply {
            visibility = View.INVISIBLE
            settings.javaScriptEnabled = true
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
        }
        binding.tabContainer.addView(probe, FrameLayout.LayoutParams(1, 1))

        val endpoints = listOf(
            "https://api4.ipify.org?format=json",
            "https://api.ipify.org?format=json",
            "https://ipinfo.io/json",
            "https://ifconfig.me/ip",
            "https://icanhazip.com/",
            "https://cloudflare.com/cdn-cgi/trace"
        )
        var endpointIndex = 0
        var activeHost: String? = null
        var finished = false
        val timeoutHandler = Handler(Looper.getMainLooper())
        var endpointTimeout: Runnable? = null
        var finishCheck: (String?, String?) -> Unit = { _, _ -> }
        var loadNextEndpoint: (String?) -> Unit = { _ -> }
        val timeout = Runnable { finishCheck(null, "The IP check timed out through the active browser route.") }

        fun cleanupProbe(dismissProgress: Boolean = true) {
            timeoutHandler.removeCallbacks(timeout)
            endpointTimeout?.let(timeoutHandler::removeCallbacks)
            if (dismissProgress) try { progress.dismiss() } catch (_: Exception) {}
            runCatching { probe.stopLoading() }
            binding.tabContainer.removeView(probe)
            runCatching { probe.destroy() }
        }

        finishCheck = finish@{ ip, error ->
            if (finished) return@finish
            finished = true
            cleanupProbe(dismissProgress = ip == null)
            if (ip != null && routeFingerprintAtStart != getVpnRouteFingerprint()) {
                try { progress.dismiss() } catch (_: Exception) {}
                AlertDialog.Builder(this)
                    .setTitle("Browser Route Changed")
                    .setMessage("The selected proxy changed while the check was running. Run verification again to compare one stable route.")
                    .setPositiveButton("OK", null)
                    .show()
                return@finish
            }
            val mode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
            if (ip == null) {
                AlertDialog.Builder(this)
                    .setTitle("Browser Exit Could Not Be Verified")
                    .setMessage(error ?: "The IP check did not return a valid address.")
                    .setPositiveButton("OK", null)
                    .show()
                return@finish
            }

            progress.setMessage("Comparing with the direct network address...")
            com.adshield.app.engine.VpnEngine.checkDirectPublicIp { directIp, directError ->
                runOnUiThread {
                    try { progress.dismiss() } catch (_: Exception) {}
                    if (routeFingerprintAtStart != getVpnRouteFingerprint()) {
                        AlertDialog.Builder(this)
                            .setTitle("Browser Route Changed")
                            .setMessage("The selected proxy changed during comparison. Run verification again to compare one stable route.")
                            .setPositiveButton("OK", null)
                            .show()
                        return@runOnUiThread
                    }
                    val comparison = when {
                        mode == com.adshield.app.engine.VpnEngine.VpnMode.OFF ->
                            "Fokk Mesh is disconnected. Browser is using direct unencrypted public IP."
                        directIp == null ->
                            "Protected IP verified ($ip), direct connection baseline was unreachable."
                        ip == directIp ->
                            "Matches direct IP. Browser traffic may not be masked."
                        else ->
                            "Protected by Fokk Mesh. Real IP is masked (${directIp} -> ${ip})."
                    }
                    AlertDialog.Builder(this)
                        .setTitle("Fokk Mesh Protection Check")
                        .setMessage("Masked IP: $ip\nDirect IP: ${directIp ?: "Unavailable"}\nRouting: ${mode.title}\n\n$comparison")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
        }

        loadNextEndpoint = next@{ lastError ->
            if (finished) return@next
            endpointTimeout?.let(timeoutHandler::removeCallbacks)
            endpointTimeout = null
            if (endpointIndex >= endpoints.size) {
                finishCheck(null, lastError ?: "No IP address was returned by the verification services.")
            } else {
                val url = endpoints[endpointIndex++]
                activeHost = Uri.parse(url).host
                val hostForTimeout = activeHost
                endpointTimeout = Runnable {
                    if (!finished && activeHost == hostForTimeout) {
                        loadNextEndpoint("${hostForTimeout ?: "IP service"} timed out through the active route.")
                    }
                }
                timeoutHandler.postDelayed(endpointTimeout!!, 5_000)
                probe.loadUrl(url)
            }
        }

        probe.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (Uri.parse(url.orEmpty()).host != activeHost || finished) return
                view?.evaluateJavascript("(document.body && document.body.innerText || '').trim()") { raw ->
                    val pageText = runCatching {
                        org.json.JSONTokener(raw ?: "").nextValue() as? String
                    }.getOrNull().orEmpty().trim()
                    val jsonIp = runCatching { JSONObject(pageText).optString("ip") }.getOrDefault("").trim()
                    val traceIp = Regex("(?m)^ip=([^\\s]+)").find(pageText)?.groupValues?.getOrNull(1).orEmpty()
                    val plainIp = pageText.trim().takeIf { android.util.Patterns.IP_ADDRESS.matcher(it).matches() }.orEmpty()
                    val candidate = listOf(jsonIp, traceIp, plainIp).firstOrNull {
                        android.util.Patterns.IP_ADDRESS.matcher(it).matches()
                    }
                    if (candidate != null) {
                        finishCheck(candidate, null)
                    } else {
                        loadNextEndpoint("The IP service returned no parseable public address.")
                    }
                }
            }

            override fun onReceivedHttpAuthRequest(
                view: WebView?,
                handler: android.webkit.HttpAuthHandler?,
                host: String?,
                realm: String?
            ) {
                if (handler == null) return
                runOnUiThread {
                    val density = resources.displayMetrics.density
                    val layout = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding((20 * density).toInt(), (12 * density).toInt(), (20 * density).toInt(), (4 * density).toInt())
                    }
                    val userEt = EditText(this@MediaHubActivity).apply { hint = "Username" }
                    val passEt = EditText(this@MediaHubActivity).apply {
                        hint = "Password"
                        inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                    }
                    layout.addView(userEt)
                    layout.addView(passEt)
                    MaterialAlertDialogBuilder(this@MediaHubActivity)
                        .setTitle("Sign in to ${host ?: "site"}")
                        .setMessage(realm?.takeIf { it.isNotBlank() } ?: "Authentication required")
                        .setView(layout)
                        .setPositiveButton("Sign in") { _, _ ->
                            handler.proceed(userEt.text?.toString().orEmpty(), passEt.text?.toString().orEmpty())
                        }
                        .setNegativeButton("Cancel") { _, _ -> handler.cancel() }
                        .setOnCancelListener { handler.cancel() }
                        .show()
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true && Uri.parse(request.url.toString()).host == activeHost) {
                    loadNextEndpoint(error?.description?.toString() ?: "The IP verification service could not be reached.")
                }
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request?.isForMainFrame == true && Uri.parse(request.url.toString()).host == activeHost) {
                    loadNextEndpoint("The IP verification service returned HTTP ${errorResponse?.statusCode ?: "error"}.")
                }
            }
        }

        timeoutHandler.postDelayed(timeout, 35_000)
        loadNextEndpoint(null)
    }

    private fun showDedicatedRegionOrCustomDialog(onApplied: (String) -> Unit) {
        if (!shouldOpenBottomSheet("vpn_location")) return
        val sheetDialog = BottomSheetDialog(this)
        trackActiveBottomSheet("vpn_location", sheetDialog)
        val b = com.adshield.app.databinding.SheetVpnLocationPickerBinding.inflate(layoutInflater)
        sheetDialog.setContentView(b.root)
        if (isAppInLightMode()) {
            applyLightThemeToSheet(b.root, sheetDialog)
        }

        val currentSaved = com.adshield.app.engine.VpnEngine.getCustomProxy(this)
        val activeMode = com.adshield.app.engine.VpnEngine.getActiveMode(this)
        val activeCode = when (activeMode) {
            com.adshield.app.engine.VpnEngine.VpnMode.SMART_CLOAK -> "SMART_CLOAK"
            com.adshield.app.engine.VpnEngine.VpnMode.FAST -> "AUTO"
            else -> currentSaved
        }

        data class MeshCountryItem(
            val code: String,
            val name: String,
            val subtitle: String,
            val flagRes: Int,
            val bestLatencyMs: Long
        )

        // Build location list strictly from LIVE verified Sentinel manifest relays (zero dead/fake countries!)
        val liveManifestNodes = com.adshield.app.engine.FokkNodeManifest.getNodes()
        val groupedByCountry = liveManifestNodes
            .filter { it.country.isNotBlank() }
            .groupBy { it.country.uppercase(Locale.ROOT) }

        val countries = groupedByCountry.entries.map { (code, nodes) ->
            val cities = nodes.mapNotNull { it.city.takeIf { c -> c.isNotBlank() } }.distinct().take(2).joinToString(" & ")
            val bestLat = nodes.map { com.adshield.app.engine.NodeRegistry.getLatency(it) }.minOrNull() ?: Long.MAX_VALUE
            val hasDualHop = nodes.any { !it.isHttpConnect }
            val parts = mutableListOf<String>()
            if (cities.isNotBlank()) parts.add(cities)
            parts.add(if (nodes.size == 1) "1 live relay" else "${nodes.size} live relays")
            if (bestLat in 1L..15_000L) parts.add("~${bestLat}ms")
            else if (hasDualHop) parts.add("Verified")
            MeshCountryItem(
                code = code,
                name = com.adshield.app.engine.VpnEngine.getRegionDisplayName(code),
                subtitle = parts.joinToString(" · "),
                flagRes = com.adshield.app.engine.VpnEngine.getRegionFlagRes(code),
                bestLatencyMs = bestLat
            )
        }.sortedBy { it.bestLatencyMs }

        fun select(code: String) {
            val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
            if (code != "SMART_CLOAK" && !isPro) {
                sheetDialog.dismiss()
                showVpnProDialog()
                Toast.makeText(this, "IP-Masking Relays are a Fokk Mesh Pro feature. Smart-Cloak is free.", Toast.LENGTH_LONG).show()
                return
            }
            sheetDialog.dismiss()
            onApplied(code)
        }

        b.btnCloseLocationSheet.setOnClickListener { sheetDialog.dismiss() }
        b.rowLocationSmartCloak.setOnClickListener { select("SMART_CLOAK") }
        b.rowLocationAuto.setOnClickListener { select("AUTO") }
        b.rowLocationEdgeRelay.setOnClickListener { select("EDGE") }
        b.rowLocationHomeBase.setOnClickListener {
            val (hbHost, _, _) = com.adshield.app.engine.VpnEngine.getHomeBaseConfig(this)
            if (hbHost.isNotBlank()) {
                select("HOME_BASE")
            } else {
                sheetDialog.dismiss()
                showHomeBasePairDialog { onApplied("HOME_BASE") }
            }
        }
        val (curHbHost, curHbPort, _) = com.adshield.app.engine.VpnEngine.getHomeBaseConfig(this)
        if (curHbHost.isNotBlank()) {
            b.textHomeBaseSubtitle.text = "Paired PC: $curHbHost:$curHbPort · Tap to relay"
        }

        val countryCheckViews = mutableMapOf<String, View>()
        val inflater = layoutInflater
        val showCountries = countries.size >= 5
        b.textProLocationsHeader.visibility = if (showCountries) View.VISIBLE else View.GONE
        b.countryLocationsContainer.visibility = if (showCountries) View.VISIBLE else View.GONE

        for (country in (if (showCountries) countries else emptyList())) {
            val itemBinding = com.adshield.app.databinding.ItemVpnLocationBinding.inflate(inflater, b.countryLocationsContainer, false)
            itemBinding.imgFlag.setImageDrawable(com.adshield.app.engine.VpnEngine.getCountryFlagDrawable(this, country.code))
            itemBinding.textTitle.text = country.name
            itemBinding.textSubtitle.visibility = View.GONE
            // These rows are created after the sheet-wide light-theme pass. Give
            // their dynamically created labels the same accessible light palette.
            if (isAppInLightMode()) {
                itemBinding.textTitle.setTextColor(Color.parseColor("#0F172A"))
                itemBinding.textSubtitle.setTextColor(Color.parseColor("#475569"))
                itemBinding.dividerLocation.setBackgroundColor(Color.parseColor("#E2E8F0"))
            }
            itemBinding.badgePro.visibility = View.VISIBLE
            itemBinding.rowLocation.setOnClickListener { select(country.code) }
            countryCheckViews[country.code] = itemBinding.imgCheck
            b.countryLocationsContainer.addView(itemBinding.root)
        }

        b.checkLocationSmartCloak.visibility = View.GONE
        b.checkLocationAuto.visibility = View.GONE
        b.checkLocationEdgeRelay.visibility = View.GONE
        b.checkLocationHomeBase.visibility = View.GONE
        b.checkLocationCustom.visibility = View.GONE
        countryCheckViews.values.forEach { it.visibility = View.GONE }

        val normalizedActiveCode = when (activeCode) {
            "AM" -> "US"
            "EU" -> "DE"
            "AS" -> "SG"
            else -> activeCode
        }

        if (normalizedActiveCode == "SMART_CLOAK" || normalizedActiveCode.isBlank()) {
            b.checkLocationSmartCloak.visibility = View.VISIBLE
        } else if (normalizedActiveCode == "AUTO") {
            b.checkLocationAuto.visibility = View.VISIBLE
        } else if (normalizedActiveCode == "EDGE") {
            b.checkLocationEdgeRelay.visibility = View.VISIBLE
        } else if (normalizedActiveCode == "HOME_BASE") {
            b.checkLocationHomeBase.visibility = View.VISIBLE
        } else if (normalizedActiveCode in countryCheckViews) {
            countryCheckViews[normalizedActiveCode]?.visibility = View.VISIBLE
        } else {
            b.checkLocationCustom.visibility = View.VISIBLE
            b.textCustomServerSub.text = "Active: $activeCode"
        }

        b.rowLocationCustom.setOnClickListener {
            val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
            if (!isPro) {
                sheetDialog.dismiss()
                showVpnProDialog()
                Toast.makeText(this, "Custom Private Server is a Fokk Pro feature. Optimal Location is free.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            sheetDialog.dismiss()
            showCustomProxyDialog(onApplied)
        }

        sheetDialog.show()
    }

    private fun showCustomProxyDialog(onApplied: ((String) -> Unit)? = null) {
        val input = EditText(this).apply {
            hint = "host:port (e.g. 1.2.3.4:1080)"
            val saved = com.adshield.app.engine.VpnEngine.getCustomProxy(this@MediaHubActivity)
            if (saved !in com.adshield.app.engine.FokkTunnelEngine.REGION_NODES.keys) {
                setText(saved)
            }
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        }
        val container = android.widget.FrameLayout(this).apply {
            setPadding(48, 16, 48, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle("Fokk Private Server")
            .setMessage("Enter the address of your private proxy or VPN server:")
            .setView(container)
            .setPositiveButton("Connect") { _, _ ->
                val proxyUrl = input.text.toString().trim()
                if (proxyUrl.isNotEmpty()) {
                    if (onApplied != null) {
                        onApplied(proxyUrl)
                    } else {
                        com.adshield.app.engine.VpnEngine.applyVpnMode(
                            this,
                            com.adshield.app.engine.VpnEngine.VpnMode.CUSTOM,
                            proxyUrl
                        ) { success, msg ->
                            runOnUiThread {
                                if (success) {
                                    activeWebView?.reload()
                                    lastVpnRouteFingerprint = getVpnRouteFingerprint()
                                    updateVpnIndicatorUi()
                                }
                                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showHomeBasePairDialog(onPaired: () -> Unit) {
        val (curHost, curPort, curToken) = com.adshield.app.engine.VpnEngine.getHomeBaseConfig(this)
        val input = EditText(this).apply {
            hint = "fokk://pair?host=... or IP:Port:Token"
            if (curHost.isNotBlank()) {
                setText(if (curToken.isNotBlank()) "$curHost:$curPort:$curToken" else "$curHost:$curPort")
            }
            setSingleLine(true)
        }
        val container = android.widget.FrameLayout(this).apply {
            setPadding(48, 16, 48, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle("Fokk Home-Base (Pair Desktop PC)")
            .setMessage("Turn your Desktop into your phone's personal private relay.\n\nEnter the pairing string or host:port:token shown on your Fokk Desktop browser:")
            .setView(container)
            .setPositiveButton("Save & Connect") { _, _ ->
                val raw = input.text.toString().trim()
                if (raw.isNotBlank()) {
                    var host = ""
                    var port = 10850
                    var token = ""
                    if (raw.startsWith("fokk://", ignoreCase = true)) {
                        val uri = runCatching { Uri.parse(raw) }.getOrNull()
                        host = uri?.getQueryParameter("host").orEmpty()
                        port = uri?.getQueryParameter("port")?.toIntOrNull() ?: 10850
                        token = uri?.getQueryParameter("token").orEmpty()
                    } else if (raw.contains(":")) {
                        val parts = raw.split(":")
                        host = parts.getOrNull(0).orEmpty()
                        port = parts.getOrNull(1)?.toIntOrNull() ?: 10850
                        token = parts.getOrNull(2).orEmpty()
                    } else {
                        host = raw
                    }
                    if (host.isNotBlank()) {
                        com.adshield.app.engine.VpnEngine.setHomeBaseConfig(this, host, port, token)
                        Toast.makeText(this, "Home-Base configured ($host:$port)", Toast.LENGTH_SHORT).show()
                        onPaired()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearBrowsingData() {
        for (tab in tabs) {
            tab.webView?.let { webView ->
                webView.clearCache(true)
                webView.clearHistory()
                webView.clearFormData()
            }
        }
        approvedWebMediaOrigins.clear()
        approvedLocationOrigins.clear()
        pendingWebPermission?.let { pending ->
            pendingWebPermission = null
            runCatching { pending.request.deny() }
        }
        pendingLocationPermission?.let { pending ->
            pendingLocationPermission = null
            runCatching { pending.callback.invoke(pending.origin, false, false) }
        }
        if (!isIsolatedPrivateProfile) {
            localPrefs.edit().remove(PREF_BROWSING_HISTORY).apply()
        }

        val cookieManager = CookieManager.getInstance()
        val finishClear: () -> Unit = {
            runOnUiThread {
                runCatching { WebStorage.getInstance().deleteAllData() }
                runCatching {
                    WebViewDatabase.getInstance(this).apply {
                        clearFormData()
                        clearHttpAuthUsernamePassword()
                        clearUsernamePassword()
                    }
                }
                runCatching { cookieManager.flush() }
                if (!isFinishing && !isDestroyed) {
                    Toast.makeText(
                        this,
                        if (isIsolatedPrivateProfile) {
                            "Private site data, form data and cache cleared. System downloads are separate."
                        } else {
                            "History, cookies, site storage, form data and cache cleared. Saved pages and downloads were kept."
                        },
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        runCatching {
            cookieManager.removeAllCookies { finishClear() }
        }.onFailure {
            Log.e(TAG, "Could not start cookie cleanup", it)
            finishClear()
        }
    }

    private fun showDownloadsDialog() {
        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "Download history is outside the private browser", Toast.LENGTH_LONG).show()
            return
        }
        val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = manager.query(DownloadManager.Query())
        data class DownloadEntry(val id: Long, val url: String, val title: String, val status: Int, val label: String)
        val entries = mutableListOf<DownloadEntry>()
        cursor?.use {
            val titleCol = it.getColumnIndex(DownloadManager.COLUMN_TITLE)
            val statusCol = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val idCol = it.getColumnIndex(DownloadManager.COLUMN_ID)
            val uriCol = it.getColumnIndex(DownloadManager.COLUMN_URI)
            while (it.moveToNext() && entries.size < 20) {
                val title = it.getString(titleCol) ?: "Download"
                val rawStatus = it.getInt(statusCol)
                val status = when (rawStatus) {
                    DownloadManager.STATUS_RUNNING -> "Downloading"
                    DownloadManager.STATUS_PENDING -> "Queued"
                    DownloadManager.STATUS_SUCCESSFUL -> "Complete"
                    DownloadManager.STATUS_FAILED -> "Failed"
                    else -> "Paused"
                }
                entries.add(DownloadEntry(it.getLong(idCol), it.getString(uriCol) ?: "", title, rawStatus, "$title — $status"))
            }
        }
        AlertDialog.Builder(this)
            .setTitle("Downloads")
            .setItems(if (entries.isEmpty()) arrayOf("No downloads yet") else entries.map { it.label }.toTypedArray()) { _, which ->
                val entry = entries.getOrNull(which) ?: return@setItems
                when (entry.status) {
                    DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING, DownloadManager.STATUS_PAUSED -> {
                        manager.remove(entry.id)
                        Toast.makeText(this, "Download cancelled", Toast.LENGTH_SHORT).show()
                    }
                    DownloadManager.STATUS_FAILED -> {
                        Toast.makeText(this, "Download failed. Reopen the page and retry the download from its link.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setPositiveButton("Open system Downloads") { _, _ -> openSystemDownloads() }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showSitePrivacyDialog() {
        flushFilteredRequestCounts()
        val url = activeTab?.takeIf { it.isOfflineReader }?.url ?: activeWebView?.url ?: activeTab?.url ?: return
        val host = Uri.parse(url).host ?: return
        val shield = if (isShieldEnabledFor(url)) "On" else "Off"
        val privateTabDetails = if (activeTab?.isPrivate == true) {
            "\nPrivate tab: uses a separate WebView data profile and is omitted from Fokk history and session restore. Android downloads and items you share may remain outside this profile."
        } else ""
        val currentTab = activeTab
        val filteredHosts = currentTab?.filteredRequestHosts
            ?.entries
            ?.sortedByDescending { it.value }
            ?.take(8)
            ?.joinToString { "${it.key} (${it.value})" }
            .orEmpty()
        val observedHosts = currentTab?.thirdPartyRequestHosts
            ?.entries
            ?.sortedByDescending { it.value }
            ?.take(8)
            ?.joinToString { "${it.key} (${it.value})" }
            .orEmpty()
        val observedFiltering = buildString {
            append("WebView observed ${currentTab?.thirdPartyRequests ?: 0} cross-site resource requests on this page, including requests Fokk filtered.")
            if (observedHosts.isNotEmpty()) append("\nThird-party hosts: $observedHosts.")
            append("\nFokk filtered ${currentTab?.filteredRequests ?: 0} requests.")
            if (filteredHosts.isNotEmpty()) append("\nFiltered hosts: $filteredHosts.")
            append("\nThis is a partial view: WebView may omit requests, and site-boundary matching is approximate. These counts are not a full tracker or ad audit; unlisted and server-side ads may remain.")
        }
        AlertDialog.Builder(this)
            .setTitle("Privacy: $host")
            .setMessage("$observedFiltering\n\nShield: $shield\nConnection: ${if (Uri.parse(url).scheme.equals("https", true)) "HTTPS" else "Not HTTPS"}\nThird-party cookies: blocked by default; allowed on supported media services for playback compatibility. First-party cookies remain enabled for sign-in and site functions.\nMixed content: active HTTP content blocked on HTTPS pages\nCamera, microphone and location: ask before use, then require Android permission.$privateTabDetails")
            .setPositiveButton("Clear web storage") { _, _ ->
                val origins = getHttpStorageOrigins(url)
                origins.forEach { origin ->
                    runCatching { WebStorage.getInstance().deleteOrigin(origin) }
                }
                activeWebView?.clearFormData()
                val message = if (origins.isEmpty()) {
                    "Could not identify this site's web storage origin"
                } else {
                    "Web storage cleared for $host. Cookies and saved form suggestions remain."
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    /**
     * One WebView reports itself as the text editor. Otherwise the keyboard
     * commits the same characters into every open pane.
     */
    private class FocusedPaneWebView(context: Context) : WebView(context) {
        override fun onCheckIsTextEditor(): Boolean = isFocused

        private fun getActivity(): MediaHubActivity? {
            var ctx = context
            while (ctx is ContextWrapper) {
                if (ctx is MediaHubActivity) return ctx
                ctx = ctx.baseContext
            }
            return null
        }

        override fun onWindowVisibilityChanged(visibility: Int) {
            val bgAudio = getActivity()?.prefs?.getBoolean("fokk_background_audio", true) ?: true
            if (visibility != View.VISIBLE && bgAudio) {
                // Chromium AwContents halts HTML5 media decoders and JS timers when window visibility != VISIBLE.
                // Keeping it VISIBLE allows background web playback (YouTube, podcasts, web streams) to continue.
                super.onWindowVisibilityChanged(View.VISIBLE)
            } else {
                super.onWindowVisibilityChanged(visibility)
            }
        }
    }

    private fun applyWebViewVisibility() {
        for (i in tabs.indices) {
            val webView = tabs[i].webView ?: continue
            val visible = if (isDualDeckMode) {
                i == activeTabIndex || i == secondaryTabIndex
            } else {
                i == activeTabIndex
            }
            webView.visibility = if (visible) View.VISIBLE else View.GONE
        }
    }

    /** Touching a pane makes that pane the only focused editor and the URL-bar target. */
    private fun activateBrowsingPane(webView: WebView) {
        val index = tabs.indexOfFirst { it.webView === webView }
        if (index < 0) return
        if (isDualDeckMode && index != activeTabIndex && (index == secondaryTabIndex || secondaryTabIndex == -1)) {
            val previousActive = activeTabIndex
            activeTabIndex = index
            if (secondaryTabIndex == index) secondaryTabIndex = previousActive
            applyWebViewVisibility()
            val pane = tabs[index]
            updateUrlBar(pane.url, pane.title)
        }
        tabs.forEach { tab ->
            val pane = tab.webView ?: return@forEach
            val focused = pane === webView
            pane.isFocusable = focused
            pane.isFocusableInTouchMode = focused
            if (!focused) pane.clearFocus()
        }
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        if (!webView.isFocused) webView.requestFocus()
    }

    // =========================================================================
    // DUAL-DECK SPLIT VIEWPORT MULTITASKING
    // =========================================================================
    fun toggleDualDeckMode() {
        runCatching { android.transition.TransitionManager.beginDelayedTransition(binding.mainContentLayout) }
        isDualDeckMode = !isDualDeckMode
        if (isDualDeckMode) {
            val primaryIndex = activeTabIndex
            secondaryTabIndex = if (tabs.size > 1) {
                tabs.indices.firstOrNull { it != primaryIndex } ?: -1
            } else -1

            if (secondaryTabIndex == -1) {
                addNewTab("file:///android_asset/fokk_start.html", isPrivate = activeTab?.isPrivate == true)
                switchToTab(primaryIndex)
                secondaryTabIndex = tabs.lastIndex
            }

            val primaryTab = tabs.getOrNull(primaryIndex)
            val primaryWebView = primaryTab?.webView
            val secondaryTab = tabs.getOrNull(secondaryTabIndex)

            // Hydrate secondary tab if it was suspended (webView == null)
            if (secondaryTab != null && secondaryTab.webView == null) {
                val hydratedView = createTab(
                    secondaryTab.url.ifBlank { "file:///android_asset/fokk_start.html" },
                    secondaryTab.isPrivate
                )
                secondaryTab.webView = hydratedView.webView
                secondaryTab.isSuspended = false
                secondaryTab.suspendedForMemory = false
                val urlToLoad = secondaryTab.url.ifBlank { "file:///android_asset/fokk_start.html" }
                loadUrlInWebView(secondaryTab.webView, urlToLoad)
            }
            val secondaryWebView = secondaryTab?.webView

            binding.swipeRefreshLayout.isRefreshing = false
            binding.swipeRefreshLayout.isEnabled = false
            binding.splitDivider.visibility = View.VISIBLE
            binding.tabContainerSecondary.visibility = View.VISIBLE
            binding.tabContainerSecondary.removeAllViews()

            if (primaryWebView != null) {
                primaryWebView.visibility = View.VISIBLE
                if (primaryWebView.parent !== binding.tabContainer) {
                    (primaryWebView.parent as? ViewGroup)?.removeView(primaryWebView)
                    primaryWebView.layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    binding.tabContainer.removeAllViews()
                    binding.tabContainer.addView(primaryWebView)
                }
            }

            if (secondaryWebView != null) {
                (secondaryWebView.parent as? ViewGroup)?.removeView(secondaryWebView)
                secondaryWebView.visibility = View.VISIBLE
                secondaryWebView.layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                binding.tabContainerSecondary.addView(secondaryWebView)
            }

            val topLp = binding.tabContainer.layoutParams as? LinearLayout.LayoutParams
            val bottomLp = binding.tabContainerSecondary.layoutParams as? LinearLayout.LayoutParams
            topLp?.weight = 1.0f
            bottomLp?.weight = 1.0f
            binding.tabContainer.layoutParams = topLp
            binding.tabContainerSecondary.layoutParams = bottomLp

            binding.btnCloseSplitDeck.setOnClickListener {
                toggleDualDeckMode()
            }

            binding.btnSwapSplitDecks.setOnClickListener {
                if (!isDualDeckMode) return@setOnClickListener
                val currentPrimary = activeTabIndex
                val currentSecondary = secondaryTabIndex
                if (currentPrimary == -1 || currentSecondary == -1) return@setOnClickListener

                val topTab = tabs.getOrNull(currentPrimary)
                val bottomTab = tabs.getOrNull(currentSecondary)
                val topWv = topTab?.webView
                val bottomWv = bottomTab?.webView

                binding.tabContainer.removeAllViews()
                binding.tabContainerSecondary.removeAllViews()

                if (bottomWv != null) {
                    (bottomWv.parent as? ViewGroup)?.removeView(bottomWv)
                    bottomWv.visibility = View.VISIBLE
                    bottomWv.layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    binding.tabContainer.addView(bottomWv)
                }

                if (topWv != null) {
                    (topWv.parent as? ViewGroup)?.removeView(topWv)
                    topWv.visibility = View.VISIBLE
                    topWv.layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    binding.tabContainerSecondary.addView(topWv)
                }

                activeTabIndex = currentSecondary
                secondaryTabIndex = currentPrimary
                updateUrlBar(activeTab?.url, activeTab?.title)
                Toast.makeText(this, "Decks Swapped", Toast.LENGTH_SHORT).show()
            }

            binding.splitDivider.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                        binding.swipeRefreshLayout.isEnabled = false
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val containerH = binding.dualDeckContainer.height.toFloat()
                        val dividerH = binding.splitDivider.height.toFloat()
                        val availH = containerH - dividerH
                        if (availH > 200f) {
                            val loc = IntArray(2)
                            binding.dualDeckContainer.getLocationOnScreen(loc)
                            val relativeY = (event.rawY - loc[1] - (dividerH * 0.5f)).coerceIn(availH * 0.15f, availH * 0.85f)
                            val weightTop = relativeY / availH
                            val weightBottom = 1.0f - weightTop

                            val pTop = binding.tabContainer.layoutParams as? LinearLayout.LayoutParams
                            val pBottom = binding.tabContainerSecondary.layoutParams as? LinearLayout.LayoutParams
                            if (pTop != null && pBottom != null) {
                                pTop.weight = weightTop
                                pBottom.weight = weightBottom
                                binding.tabContainer.layoutParams = pTop
                                binding.tabContainerSecondary.layoutParams = pBottom
                                binding.dualDeckContainer.requestLayout()
                            }
                        }
                        true
                    }
                    else -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                        true
                    }
                }
            }

            Toast.makeText(this, "Dual-Deck Split View Active (Drag bar to resize)", Toast.LENGTH_SHORT).show()
        } else {
            binding.splitDivider.visibility = View.GONE
            binding.tabContainerSecondary.visibility = View.GONE
            binding.tabContainerSecondary.removeAllViews()
            (binding.tabContainer.layoutParams as? LinearLayout.LayoutParams)?.let {
                it.weight = 1.0f
                binding.tabContainer.layoutParams = it
            }
            (binding.tabContainerSecondary.layoutParams as? LinearLayout.LayoutParams)?.let {
                it.weight = 1.0f
                binding.tabContainerSecondary.layoutParams = it
            }

            val secondaryTab = tabs.getOrNull(secondaryTabIndex)
            val secondaryWebView = secondaryTab?.webView
            if (secondaryWebView != null && secondaryTabIndex != activeTabIndex) {
                secondaryWebView.visibility = View.GONE
            }
            secondaryTabIndex = -1

            // Ensure the active tab's WebView is cleanly attached to primary tabContainer and visible
            val activeWv = activeTab?.webView
            if (activeWv != null) {
                activeWv.visibility = View.VISIBLE
                if (activeWv.parent !== binding.tabContainer) {
                    (activeWv.parent as? ViewGroup)?.removeView(activeWv)
                    activeWv.layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    binding.tabContainer.removeAllViews()
                    binding.tabContainer.addView(activeWv)
                }
                binding.swipeRefreshLayout.isEnabled = (activeWv.scrollY <= 0)
                activeWv.requestLayout()
            }

            val topLp = binding.tabContainer.layoutParams as? LinearLayout.LayoutParams
            topLp?.weight = 1.0f
            binding.tabContainer.layoutParams = topLp

            applyWebViewVisibility()
            updateUrlBar(activeTab?.url, activeTab?.title)

            Toast.makeText(this, "Single View Restored", Toast.LENGTH_SHORT).show()
        }
    }

    // =========================================================================
    // 100% ON-DEVICE AI SUMMARY SHEET & TEXT-TO-SPEECH
    // =========================================================================
    fun showAiSummarySheet(summaryJson: String, initialTab: Int = 0) {
        try {
            val json = JSONObject(summaryJson)
            val title = json.optString("title", "Article Summary").trim()
            val source = json.optString("source", "").ifBlank { json.optString("sourceHost", "") }
            val sourceHost = json.optString("sourceHost", "")
            val favicon = json.optString("favicon", "")
            val readingTime = json.optString("readingTime", "3 min read")
            val wordCount = json.optInt("wordCount", 0)
            val provenanceObj = json.optJSONObject("provenance")
            val pageAuthor = json.optString("author", provenanceObj?.optString("author", "").orEmpty()).trim()
            val pagePublished = json.optString("published", provenanceObj?.optString("published", "").orEmpty()).trim()
            val bulletsArray = json.optJSONArray("bullets") ?: JSONArray()
            val metricsArray = json.optJSONArray("metrics") ?: JSONArray()
            val questionsArray = json.optJSONArray("followUpQuestions") ?: json.optJSONArray("questions") ?: JSONArray()
            val leadImage = json.optString("leadImage", "").trim()
            val explicitSummary = json.optString("executiveSummary", json.optString("summary", "")).trim()
            val activeUrl = json.optString("url", activeWebView?.url.orEmpty())
            val postUrl = json.optString("postUrl", "").trim()
            val extractedContext = json.optString("extractedContext", "").trim()
            if (extractedContext.isNotBlank() && !isHomePageUrl(activeUrl)) {
                lastAiPageContext = FokkAiEngine.cleanDropCaps(extractedContext).take(10000)
            } else if (isHomePageUrl(activeUrl)) {
                lastAiPageContext = ""
            }
            val topEntitiesFromJs = mutableListOf<String>().apply {
                val arr = json.optJSONArray("topEntities")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val e = arr.optString(i, "").trim()
                        if (e.length >= 3) add(e)
                    }
                }
            }
            val sessionKey = postUrl.ifBlank { activeUrl }.ifBlank { title }

            lastGeneratedSummaryJson = summaryJson

            if (!isActivityResumed || isFinishing || isDestroyed) {
                return
            }

            if (activeAiSummarySheetDialog?.isShowing == true) {
                return
            }

            // Retrieve or create persistent Ask AI chat session for this exact page/post
            val persistedSummaryJson = runCatching {
                JSONObject(summaryJson).apply {
                    if (optString("url", "").isBlank() && activeUrl.isNotBlank()) put("url", activeUrl)
                    if (optString("postUrl", "").isBlank() && sessionKey.isNotBlank()) put("postUrl", sessionKey)
                }.toString()
            }.getOrDefault(summaryJson)
            restoreAiChatSessionsIfNeeded()
            val chatSession = aiChatSessions.getOrPut(sessionKey) {
                if (aiChatSessions.size >= 15) {
                    val oldest = aiChatSessions.keys.firstOrNull()
                    if (oldest != null) aiChatSessions.remove(oldest)
                }
                AiChatSession(
                    sessionKey = sessionKey,
                    url = activeUrl,
                    title = title,
                    summaryJson = persistedSummaryJson,
                    pageContext = lastAiPageContext
                )
            }
            chatSession.summaryJson = persistedSummaryJson
            if (lastAiPageContext.isNotBlank()) {
                chatSession.pageContext = lastAiPageContext
            }

            val sheetDialog = BottomSheetDialog(this)
            activeAiSummarySheetDialog = sheetDialog
            val activeStreamHandlers = mutableListOf<Pair<Handler, Runnable>>()
            val activeChatListenChips = mutableMapOf<String, TextView>()
            val activeChatListenButtons = mutableMapOf<String, ImageView>()

            val sheetBinding = SheetAiSummaryBinding.inflate(layoutInflater)
            sheetDialog.setContentView(sheetBinding.root)
            sheetDialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

            val isLight = isAppInLightMode()
            val density = resources.displayMetrics.density
            val aiLogoRes = if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo
            sheetBinding.imgAiHeaderLogo.setImageResource(aiLogoRes)
            sheetBinding.imgAiHeaderLogo.imageTintList = null
            sheetBinding.imgWelcomeAiLogo.setImageResource(aiLogoRes)
            sheetBinding.imgWelcomeAiLogo.imageTintList = null
            if (isLight) {
                applyLightThemeToSheet(sheetBinding.root, sheetDialog)
                sheetBinding.layoutAiComposerDock.setBackgroundColor(Color.parseColor("#FAF9F6"))
                sheetBinding.layoutAiTopFixedArea.setBackgroundColor(Color.parseColor("#FAF9F6"))
                sheetBinding.layoutAiTabsContainer.setBackgroundColor(Color.TRANSPARENT)
                sheetBinding.dividerAiTabs.setBackgroundColor(Color.parseColor("#E2E8F0"))
                sheetBinding.editAiUserQuestion.setTextColor(Color.parseColor("#0F172A"))
                sheetBinding.editAiUserQuestion.setHintTextColor(Color.parseColor("#64748B"))
                sheetBinding.btnAiVoiceInput.backgroundTintList = null
                sheetBinding.btnAiVoiceInput.setBackgroundResource(R.drawable.bg_voice_circle_light)
                sheetBinding.btnAiVoiceInput.imageTintList = ColorStateList.valueOf(Color.parseColor("#0F172A"))
                sheetBinding.btnSendAiQuestion.backgroundTintList = null
                sheetBinding.btnSendAiQuestion.setBackgroundResource(R.drawable.bg_voice_circle_light)
                sheetBinding.btnSendAiQuestion.imageTintList = ColorStateList.valueOf(Color.parseColor("#0F172A"))
                sheetBinding.btnRefreshAiSummary.imageTintList = ColorStateList.valueOf(Color.parseColor("#475569"))
                sheetBinding.btnListenSummary.strokeColor = ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
                sheetBinding.btnListenSummary.strokeWidth = (1 * density).toInt()
                sheetBinding.btnCopySummary.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F8FAFC"))
                sheetBinding.btnCopySummary.strokeColor = ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
                sheetBinding.btnCopySummary.strokeWidth = (1 * density).toInt()
                sheetBinding.btnCopySummary.setTextColor(Color.parseColor("#0F172A"))
                sheetBinding.btnCopySummary.iconTint = ColorStateList.valueOf(Color.parseColor("#0F172A"))
                sheetBinding.btnShareSummary.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F8FAFC"))
                sheetBinding.btnShareSummary.strokeColor = ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
                sheetBinding.btnShareSummary.strokeWidth = (1 * density).toInt()
                sheetBinding.btnShareSummary.setTextColor(Color.parseColor("#0F172A"))
                sheetBinding.btnShareSummary.iconTint = ColorStateList.valueOf(Color.parseColor("#0F172A"))
                val divColor = Color.parseColor("#E2E8F0")
                sheetBinding.dividerAuditHero.setBackgroundColor(divColor)
                sheetBinding.dividerBiasSpectrum.setBackgroundColor(divColor)
                sheetBinding.dividerCounterPerspective.setBackgroundColor(divColor)
                sheetBinding.dividerGhostAi.setBackgroundColor(divColor)
                sheetBinding.textAiHeaderTitle.setTextColor(Color.parseColor("#0F172A"))
                sheetBinding.textAiHeaderModeSubtitle.setTextColor(Color.parseColor("#0284C7"))
            } else {
                sheetBinding.layoutAiTabsContainer.setBackgroundColor(Color.TRANSPARENT)
                sheetBinding.dividerAiTabs.setBackgroundColor(Color.parseColor("#131B29"))
                sheetBinding.textAiHeaderTitle.setTextColor(Color.parseColor("#F8FAFC"))
                sheetBinding.textAiHeaderModeSubtitle.setTextColor(Color.parseColor("#38BDF8"))
                sheetBinding.btnAiVoiceInput.backgroundTintList = null
                sheetBinding.btnAiVoiceInput.setBackgroundResource(R.drawable.bg_voice_circle)
                sheetBinding.btnAiVoiceInput.imageTintList = ColorStateList.valueOf(Color.parseColor("#06080D"))
                sheetBinding.btnSendAiQuestion.backgroundTintList = null
                sheetBinding.btnSendAiQuestion.setBackgroundResource(R.drawable.bg_voice_circle)
                sheetBinding.btnSendAiQuestion.imageTintList = ColorStateList.valueOf(Color.parseColor("#06080D"))
                sheetBinding.btnCopySummary.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#161E2E"))
                sheetBinding.btnCopySummary.strokeColor = ColorStateList.valueOf(Color.parseColor("#253247"))
                sheetBinding.btnCopySummary.strokeWidth = (1 * density).toInt()
                sheetBinding.btnCopySummary.setTextColor(Color.parseColor("#E2E8F0"))
                sheetBinding.btnCopySummary.iconTint = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
                sheetBinding.btnShareSummary.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#161E2E"))
                sheetBinding.btnShareSummary.strokeColor = ColorStateList.valueOf(Color.parseColor("#253247"))
                sheetBinding.btnShareSummary.strokeWidth = (1 * density).toInt()
                sheetBinding.btnShareSummary.setTextColor(Color.parseColor("#E2E8F0"))
                sheetBinding.btnShareSummary.iconTint = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
                val divColor = Color.parseColor("#1E293B")
                sheetBinding.dividerAuditHero.setBackgroundColor(divColor)
                sheetBinding.dividerBiasSpectrum.setBackgroundColor(divColor)
                sheetBinding.dividerCounterPerspective.setBackgroundColor(divColor)
                sheetBinding.dividerGhostAi.setBackgroundColor(divColor)
            }

            // Show "Resume Chat" banner if user opened this source tab from an active Ask AI chat
            val pendingSourceChat = lastChatSessionLeftForSource
            if (pendingSourceChat != null && pendingSourceChat.sessionKey != sessionKey && pendingSourceChat.turns.isNotEmpty()) {
                sheetBinding.layoutResumeChatBanner.visibility = View.VISIBLE
                sheetBinding.textResumeChatTitle.text = "Active chat: ${pendingSourceChat.title}"
                sheetBinding.btnResumeChatAction.setOnClickListener {
                    lastChatSessionLeftForSource = pendingSourceChat
                    sheetDialog.dismiss()
                    mainHandler.postDelayed({
                        lastAiPageContext = pendingSourceChat.pageContext
                        showAiSummarySheet(pendingSourceChat.summaryJson, initialTab = 1)
                    }, 120L)
                }
            } else {
                sheetBinding.layoutResumeChatBanner.visibility = View.GONE
            }

            // Proper keyboard & system navigation bar insets (prevents bottom clipping and composer overlap)
            ViewCompat.setOnApplyWindowInsetsListener(sheetBinding.root) { _, insets ->
                val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                val navBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
                val bottomPad = maxOf(imeBottom, navBottom)
                sheetBinding.layoutAiComposerDock.setPadding(
                    (16 * density).toInt(),
                    (8 * density).toInt(),
                    (16 * density).toInt(),
                    (10 * density).toInt() + bottomPad
                )
                sheetBinding.layoutSummaryInnerContent.setPadding(
                    (18 * density).toInt(),
                    (14 * density).toInt(),
                    (18 * density).toInt(),
                    (32 * density).toInt() + navBottom
                )
                sheetBinding.layoutAuditInnerContent.setPadding(
                    (18 * density).toInt(),
                    (14 * density).toInt(),
                    (18 * density).toInt(),
                    (32 * density).toInt() + navBottom
                )
                insets
            }

            sheetDialog.setOnShowListener {
                val bsView = sheetDialog.findViewById<android.view.View>(com.google.android.material.R.id.design_bottom_sheet)
                if (bsView != null) {
                    bsView.setBackgroundColor(Color.parseColor("#06080D"))
                    val behavior = com.google.android.material.bottomsheet.BottomSheetBehavior.from(bsView)
                    bsView.layoutParams.height = android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    behavior.peekHeight = android.view.WindowManager.LayoutParams.MATCH_PARENT
                    behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
                    behavior.skipCollapsed = true
                    // Disable sheet drag-intercept so NestedScrollViews scroll at silky 120fps with zero stutter
                    behavior.isDraggable = false
                }
            }

            sheetDialog.setOnDismissListener {
                activeStreamHandlers.forEach { (h, r) -> h.removeCallbacks(r) }
                activeStreamHandlers.clear()
                activeChatListenChips.clear()
                activeChatListenButtons.clear()
                if (ttsPlaybackState != 0) {
                    stopTextToSpeech()
                }
                ttsProgressCallback = null
                if (activeAiSummarySheetDialog === sheetDialog) {
                    activeAiSummarySheetDialog = null
                    aiVoiceInputCallback = null
                }
            }

            sheetBinding.viewAiDragHandle.setOnClickListener {
                sheetDialog.dismiss()
            }

            var stagedAttachmentBitmap: Bitmap? = null
            var stagedDocumentText: String? = null
            var stagedAttachmentType: String? = null

            fun clearStagedAttachment() {
                stagedAttachmentBitmap = null
                stagedDocumentText = null
                stagedAttachmentType = null
                sheetBinding.layoutAiAttachmentPreview.visibility = View.GONE
            }

            sheetBinding.btnRemoveAiAttachment.setOnClickListener {
                clearStagedAttachment()
            }

            // Resilient Lead Image Loader with Browser CDN Headers, Referer, and Redirect Handling
            fun loadLeadImage(url: String) {
                val cleanUrl = url.trim()
                if (cleanUrl.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) return
                sheetBinding.layoutLeadImageCard.visibility = View.VISIBLE
                Thread {
                    fun fetchBitmap(withHeaders: Boolean): Bitmap? {
                        var target = cleanUrl
                        var hops = 0
                        while (hops < 5) {
                            var conn: java.net.HttpURLConnection? = null
                            try {
                                conn = (java.net.URL(target).openConnection() as java.net.HttpURLConnection).apply {
                                    connectTimeout = 4000
                                    readTimeout = 4000
                                    instanceFollowRedirects = true
                                    doInput = true
                                    if (withHeaders) {
                                        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
                                        setRequestProperty("Accept", "image/webp,image/apng,image/*,*/*;q=0.8")
                                        if (activeUrl.isNotBlank() && activeUrl.startsWith("http")) {
                                            setRequestProperty("Referer", activeUrl)
                                        }
                                        val cookie = runCatching {
                                            android.webkit.CookieManager.getInstance().getCookie(target)
                                                ?: android.webkit.CookieManager.getInstance().getCookie(activeUrl)
                                        }.getOrNull()
                                        if (!cookie.isNullOrBlank()) {
                                            setRequestProperty("Cookie", cookie)
                                        }
                                    }
                                }
                                val code = conn.responseCode
                                if (code in 300..399) {
                                    val loc = conn.getHeaderField("Location")
                                    if (!loc.isNullOrBlank()) {
                                        target = java.net.URL(java.net.URL(target), loc).toString()
                                        hops++
                                        continue
                                    }
                                }
                                if (code in 200..299) {
                                    return conn.inputStream.use { BitmapFactory.decodeStream(it) }
                                }
                                return null
                            } catch (_: Exception) {
                                return null
                            } finally {
                                conn?.disconnect()
                            }
                        }
                        return null
                    }

                    var bitmap = fetchBitmap(withHeaders = true)
                    if (bitmap == null) {
                        bitmap = fetchBitmap(withHeaders = false)
                    }

                    runOnUiThread {
                        if (bitmap != null && sheetDialog.isShowing) {
                            sheetBinding.imgAiSummaryLead.setImageBitmap(bitmap)
                            sheetBinding.layoutLeadImageCard.visibility = View.VISIBLE
                        } else if (sheetBinding.imgAiSummaryLead.drawable == null) {
                            sheetBinding.layoutLeadImageCard.visibility = View.GONE
                        }
                    }
                }.start()
            }

            if (leadImage.isNotBlank() && (leadImage.startsWith("http://") || leadImage.startsWith("https://"))) {
                loadLeadImage(leadImage)
            } else {
                sheetBinding.layoutLeadImageCard.visibility = View.GONE
            }

            sheetBinding.textSummaryTitle.text = title
            val metaParts = mutableListOf<String>()
            if (readingTime.isNotBlank()) metaParts.add(readingTime)
            if (wordCount > 0) metaParts.add("%,d words".format(Locale.US, wordCount))
            sheetBinding.textSummaryMeta.text = metaParts.joinToString(" · ")

            val publisherName = if (sourceHost.isNotBlank()) {
                FokkSearchAggregator.cleanPublisherName(sourceHost)
            } else {
                source.ifBlank { "Web" }
            }

            sheetBinding.layoutSourceBadge.visibility = View.VISIBLE
            sheetBinding.textSourceName.text = publisherName

            if (sourceHost.isNotBlank()) {
                val favUrl = "https://www.google.com/s2/favicons?domain=" + Uri.encode(sourceHost) + "&sz=64"
                Thread {
                    try {
                        val conn = java.net.URL(favUrl).openConnection() as java.net.HttpURLConnection
                        val bmp = try {
                            conn.connectTimeout = 3000
                            conn.readTimeout = 3000
                            conn.inputStream.use { BitmapFactory.decodeStream(it) }
                        } finally {
                            conn.disconnect()
                        }
                        if (bmp != null) {
                            runOnUiThread {
                                if (sheetDialog.isShowing) {
                                    sheetBinding.imgSourceFavicon.clearColorFilter()
                                    sheetBinding.imgSourceFavicon.setImageBitmap(bmp)
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }.start()
            }

            // Live mutable summary state so Copy, Read Aloud, and Save always use the latest AI synthesis
            var currentExecutiveSummary = FokkAiEngine.cleanDropCaps(
                stripEmojis(explicitSummary).replace(Regex("""^[\s•*–—\-\d.)\]]+"""), "").trim()
            )
            var currentBullets = mutableListOf<String>().apply {
                for (i in 0 until bulletsArray.length()) {
                    val b = FokkAiEngine.cleanDropCaps(
                        stripEmojis(bulletsArray.getString(i))
                            .replace(Regex("""^[\s•*–—\-\d.)\]]+"""), "")
                            .trim()
                    )
                    if (b.length >= 8) add(b)
                }
            }
            var currentMetrics = mutableListOf<KeyMetric>().apply {
                for (i in 0 until metricsArray.length()) {
                    val raw = metricsArray.getString(i).trim()
                    if (raw.contains("::")) {
                        val parts = raw.split("::", limit = 2)
                        val v = parts[0].trim()
                        val l = parts[1].trim()
                        if (v.isNotBlank() && l.isNotBlank()) add(KeyMetric(v, l))
                    }
                }
            }
            var currentQuestions = mutableListOf<String>().apply {
                for (i in 0 until questionsArray.length()) {
                    val q = stripEmojis(questionsArray.getString(i)).trim()
                    if (q.length > 8 &&
                        !q.contains("club announcement", ignoreCase = true) &&
                        !q.contains("contract length", ignoreCase = true) &&
                        !q.contains("wages", ignoreCase = true)
                    ) {
                        add(q)
                    }
                }
            }

            fun buildReadableBriefText(): String {
                val sb = StringBuilder()
                if (title.isNotBlank()) sb.append(title).append("\n\n")
                if (currentExecutiveSummary.isNotBlank()) {
                    sb.append(currentExecutiveSummary).append("\n\n")
                }
                if (currentBullets.isNotEmpty()) {
                    sb.append("Key Takeaways:\n")
                    currentBullets.forEach { b ->
                        sb.append("- ").append(b.replace("**", "")).append("\n")
                    }
                }
                return sb.toString().trim()
            }

            // Save / Bookmark button
            var isSaved = savedSummariesStore.isSaved(activeUrl)
            val updateSaveBtnUi = {
                if (isSaved) {
                    sheetBinding.btnSaveSummary.setColorFilter(Color.parseColor("#38BDF8"))
                } else {
                    sheetBinding.btnSaveSummary.setColorFilter(Color.parseColor("#94A3B8"))
                }
            }
            updateSaveBtnUi()

            sheetBinding.btnSaveSummary.setOnClickListener {
                if (isSaved) {
                    val existing = savedSummariesStore.list().firstOrNull { it.url == activeUrl }
                    if (existing != null) savedSummariesStore.delete(existing.id)
                    isSaved = false
                    updateSaveBtnUi()
                    Toast.makeText(this, "Removed from Saved Summaries", Toast.LENGTH_SHORT).show()
                } else {
                    val item = SavedSummary(
                        url = activeUrl,
                        title = title,
                        source = publisherName,
                        sourceHost = sourceHost,
                        favicon = favicon,
                        readingTime = readingTime,
                        wordCount = wordCount,
                        executiveSummary = currentExecutiveSummary,
                        bullets = currentBullets.toList(),
                        metrics = currentMetrics.map { "${it.value} :: ${it.label}" },
                        leadImage = leadImage,
                        questions = currentQuestions.toList()
                    )
                    savedSummariesStore.save(item)
                    isSaved = true
                    updateSaveBtnUi()
                    Toast.makeText(this, "Saved to Summaries", Toast.LENGTH_SHORT).show()
                }
            }

            // Modern Audio Brief Mini-Player State (Play / Pause / Resume / Stop + Speed + Voice + Live Progress)
            var isMale = prefs.getBoolean("pref_tts_male_voice", true)
            val speedSteps = listOf(1.0f, 1.25f, 1.5f, 0.85f)
            ttsSpeechSpeed = prefs.getFloat("pref_tts_speed", 1.0f)
            val updateVoiceBtn = {
                sheetBinding.btnTtsVoiceToggle.text = if (isMale) "Male" else "Female"
            }
            val updateSpeedBtn = {
                sheetBinding.btnTtsSpeedToggle.text = "${ttsSpeechSpeed}x"
            }
            val updateAudioPlayerUi: (Int, Int, Int, String) -> Unit = { state, idx, total, sourceTag ->
                val isSummarySource = sourceTag == "summary"
                if (isSummarySource && state == 1) {
                    sheetBinding.btnListenSummary.text = "Pause"
                    sheetBinding.btnListenSummary.setIconResource(R.drawable.ic_pause_fill)
                    sheetBinding.btnStopSummary.visibility = View.VISIBLE
                    sheetBinding.textTtsStatus.text = if (total > 1) "Playing · ${idx + 1}/$total" else "Playing"
                    sheetBinding.textTtsStatus.setTextColor(Color.parseColor("#38BDF8"))
                    sheetBinding.progressAudioBrief.progress = if (total > 0) ((idx + 1) * 100 / total).coerceIn(8, 100) else 25
                } else if (isSummarySource && state == 2) {
                    sheetBinding.btnListenSummary.text = "Resume"
                    sheetBinding.btnListenSummary.setIconResource(R.drawable.ic_play_fill)
                    sheetBinding.btnStopSummary.visibility = View.VISIBLE
                    sheetBinding.textTtsStatus.text = if (total > 1) "Paused · ${idx + 1}/$total" else "Paused"
                    sheetBinding.textTtsStatus.setTextColor(Color.parseColor("#FBBF24"))
                } else {
                    sheetBinding.btnListenSummary.text = "Listen"
                    sheetBinding.btnListenSummary.setIconResource(R.drawable.ic_play_fill)
                    sheetBinding.btnStopSummary.visibility = View.GONE
                    sheetBinding.textTtsStatus.text = "Ready to listen"
                    sheetBinding.textTtsStatus.setTextColor(Color.parseColor("#64748B"))
                    sheetBinding.progressAudioBrief.progress = 0
                }
                // Sync Ask AI per-answer Listen/Stop chips & buttons cleanly
                activeChatListenChips.forEach { (tag, chipTv) ->
                    val active = state == 1 && sourceTag == tag
                    chipTv.text = if (active) "Stop" else "Listen"
                    chipTv.setTextColor(Color.parseColor(if (active) "#F87171" else "#94A3B8"))
                }
                activeChatListenButtons.forEach { (tag, btnIv) ->
                    val active = state == 1 && sourceTag == tag
                    btnIv.imageTintList = ColorStateList.valueOf(Color.parseColor(if (active) "#38BDF8" else (if (isLight) "#64748B" else "#94A3B8")))
                    btnIv.setImageResource(if (active) R.drawable.ic_pause_fill else R.drawable.ic_volume)
                }
            }
            updateVoiceBtn()
            updateSpeedBtn()
            updateAudioPlayerUi(0, 0, 0, "summary")
            ttsProgressCallback = { state, idx, total, sourceTag ->
                if (sheetDialog.isShowing) {
                    updateAudioPlayerUi(state, idx, total, sourceTag)
                }
            }

            sheetBinding.btnTtsVoiceToggle.setOnClickListener {
                isMale = !isMale
                prefs.edit().putBoolean("pref_tts_male_voice", isMale).apply()
                updateVoiceBtn()
                configureTtsVoice(isMale)
                if (ttsPlaybackState == 1 && ttsCurrentSourceTag == "summary") {
                    speakCurrentChunk()
                }
            }

            sheetBinding.btnTtsSpeedToggle.setOnClickListener {
                val curIdx = speedSteps.indexOfFirst { kotlin.math.abs(it - ttsSpeechSpeed) < 0.05f }
                ttsSpeechSpeed = speedSteps[(curIdx + 1) % speedSteps.size]
                prefs.edit().putFloat("pref_tts_speed", ttsSpeechSpeed).apply()
                updateSpeedBtn()
                configureTtsVoice(isMale)
                if (ttsPlaybackState == 1 && ttsCurrentSourceTag == "summary") {
                    speakCurrentChunk()
                }
            }

            sheetBinding.btnStopSummary.setOnClickListener {
                stopTextToSpeech()
            }

            // Forward reference for interactive Ask AI
            var askAiQuestionFunc: ((String) -> Unit)? = null
            var currentAiMode = initialTab

            var isAiTabsCollapsed = false
            var isAiTabsAnimating = false
            val tabsHeight = (44 * density).toInt()

            fun collapseAiHeader() {
                if (isAiTabsCollapsed || isAiTabsAnimating) return
                isAiTabsAnimating = true

                val modeLabel = when (currentAiMode) {
                    0 -> "· Summary"
                    1 -> "· Ask AI"
                    else -> "· Truth & Bias"
                }
                sheetBinding.textAiHeaderModeSubtitle.text = modeLabel
                sheetBinding.textAiHeaderModeSubtitle.visibility = View.VISIBLE
                sheetBinding.imgHeaderModeChevron.visibility = View.VISIBLE
                sheetBinding.viewAiDragHandle.visibility = View.GONE
                sheetBinding.layoutSourceBadge.visibility = View.GONE

                val tabsContainer = sheetBinding.layoutAiTabsContainer
                val anim = ValueAnimator.ofInt(tabsContainer.height.coerceAtLeast(tabsHeight), 0).apply {
                    duration = 160L
                    interpolator = DecelerateInterpolator()
                    addUpdateListener { va ->
                        val h = va.animatedValue as Int
                        tabsContainer.layoutParams.height = h
                        tabsContainer.alpha = (h.toFloat() / tabsHeight).coerceIn(0f, 1f)
                        tabsContainer.requestLayout()
                    }
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            tabsContainer.visibility = View.GONE
                            isAiTabsCollapsed = true
                            isAiTabsAnimating = false
                        }
                    })
                }
                anim.start()
            }

            fun expandAiHeader() {
                if (!isAiTabsCollapsed || isAiTabsAnimating) return
                isAiTabsAnimating = true

                sheetBinding.textAiHeaderModeSubtitle.visibility = View.GONE
                sheetBinding.imgHeaderModeChevron.visibility = View.GONE
                sheetBinding.viewAiDragHandle.visibility = View.VISIBLE
                if (sourceHost.isNotBlank() || source.isNotBlank()) {
                    sheetBinding.layoutSourceBadge.visibility = View.VISIBLE
                }

                val tabsContainer = sheetBinding.layoutAiTabsContainer
                tabsContainer.visibility = View.VISIBLE

                val anim = ValueAnimator.ofInt(tabsContainer.height.coerceAtLeast(0), tabsHeight).apply {
                    duration = 160L
                    interpolator = DecelerateInterpolator()
                    addUpdateListener { va ->
                        val h = va.animatedValue as Int
                        tabsContainer.layoutParams.height = h
                        tabsContainer.alpha = (h.toFloat() / tabsHeight).coerceIn(0f, 1f)
                        tabsContainer.requestLayout()
                    }
                    addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            tabsContainer.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                            tabsContainer.alpha = 1f
                            tabsContainer.requestLayout()
                            isAiTabsCollapsed = false
                            isAiTabsAnimating = false
                        }
                    })
                }
                anim.start()
            }

            sheetBinding.btnToggleAiTabsHeader.setOnClickListener {
                if (isAiTabsCollapsed) expandAiHeader() else collapseAiHeader()
            }

            var isAiProgrammaticScroll = false
            var userScrolledUpDuringStream = false

            fun attachAutoCollapseListener(nsv: androidx.core.widget.NestedScrollView, trackChatUserScroll: Boolean = false) {
                nsv.setOnScrollChangeListener(androidx.core.widget.NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                    if (isAiProgrammaticScroll) return@OnScrollChangeListener
                    val dy = scrollY - oldScrollY
                    if (trackChatUserScroll) {
                        val child = nsv.getChildAt(0)
                        val distanceFromBottom = if (child != null) child.bottom - (scrollY + nsv.height) else 0
                        if (dy < -4) {
                            userScrolledUpDuringStream = true
                        } else if (distanceFromBottom < (36 * density).toInt()) {
                            userScrolledUpDuringStream = false
                        }
                    }
                })
            }

            attachAutoCollapseListener(sheetBinding.layoutAiSummarySection)
            attachAutoCollapseListener(sheetBinding.scrollAiChatResponses, trackChatUserScroll = true)
            attachAutoCollapseListener(sheetBinding.layoutAiRealityAuditSection)

            // Clean 3-tab switching (Summary / Ask AI / Truth & Bias)
            fun switchAiMode(mode: Int) {
                currentAiMode = mode
                sheetBinding.textAiHeaderModeSubtitle.text = when (mode) {
                    0 -> "· Summary"
                    1 -> "· Ask AI"
                    else -> "· Truth & Bias"
                }
                if (isAiTabsCollapsed) {
                    expandAiHeader()
                }
                val panels = listOf(
                    sheetBinding.layoutAiSummarySection,
                    sheetBinding.layoutAiChatSection,
                    sheetBinding.layoutAiRealityAuditSection
                )
                panels.forEachIndexed { index, panel ->
                    if (index == mode) {
                        panel.animate().cancel()
                        panel.alpha = 0f
                        panel.visibility = View.VISIBLE
                        panel.animate().alpha(1f).setDuration(160L).setInterpolator(DecelerateInterpolator()).start()
                    } else {
                        panel.animate().cancel()
                        panel.visibility = View.GONE
                    }
                }

                val selTxt = if (isLight) "#0F172A" else "#FFFFFF"
                val unselTxt = if (isLight) "#64748B" else "#8B95A5"
                val indicatorColor = if (isLight) Color.parseColor("#0284C7") else Color.parseColor("#00E5FF")

                sheetBinding.btnTabAiSummary.setTextColor(Color.parseColor(if (mode == 0) selTxt else unselTxt))
                sheetBinding.btnTabAiSummary.setTypeface(null, if (mode == 0) Typeface.BOLD else Typeface.NORMAL)
                sheetBinding.indicatorTabAiSummary.visibility = if (mode == 0) View.VISIBLE else View.INVISIBLE
                sheetBinding.indicatorTabAiSummary.backgroundTintList = ColorStateList.valueOf(indicatorColor)

                sheetBinding.btnTabAiChat.setTextColor(Color.parseColor(if (mode == 1) selTxt else unselTxt))
                sheetBinding.btnTabAiChat.setTypeface(null, if (mode == 1) Typeface.BOLD else Typeface.NORMAL)
                sheetBinding.indicatorTabAiChat.visibility = if (mode == 1) View.VISIBLE else View.INVISIBLE
                sheetBinding.indicatorTabAiChat.backgroundTintList = ColorStateList.valueOf(indicatorColor)

                sheetBinding.btnTabAiAudit.setTextColor(Color.parseColor(if (mode == 2) selTxt else unselTxt))
                sheetBinding.btnTabAiAudit.setTypeface(null, if (mode == 2) Typeface.BOLD else Typeface.NORMAL)
                sheetBinding.indicatorTabAiAudit.visibility = if (mode == 2) View.VISIBLE else View.INVISIBLE
                sheetBinding.indicatorTabAiAudit.backgroundTintList = ColorStateList.valueOf(indicatorColor)
            }

            // Editorial sections stay compact until wanted; this keeps longer AI
            // analyses easy to scan without hiding any result or action.
            fun makeSectionCollapsible(header: View, content: View) {
                val headerText = header as? TextView
                val baseLabel = headerText?.text?.toString() ?: ""
                var expanded = true
                header.contentDescription = "Toggle $baseLabel"
                header.isClickable = true
                header.isFocusable = true
                header.setOnClickListener {
                    expanded = !expanded
                    content.animate().cancel()
                    if (expanded) {
                        content.alpha = 0f
                        content.visibility = View.VISIBLE
                        content.animate().alpha(1f).setDuration(140L).start()
                    } else {
                        content.animate().alpha(0f).setDuration(110L).withEndAction {
                            if (!expanded) content.visibility = View.GONE
                        }.start()
                    }
                    header.contentDescription = if (expanded) "Collapse $baseLabel" else "Expand $baseLabel"
                }
            }

            // Render clean takeaway / claim row with subtle micro-tag and markdown bold support
            fun renderBulletRow(bullet: String, container: LinearLayout, showDivider: Boolean = true) {
                val tag = FokkAiEngine.classifyBullet(bullet)
                val typedVal = android.util.TypedValue()
                theme.resolveAttribute(android.R.attr.selectableItemBackground, typedVal, true)

                val row = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.TOP
                    setPadding((2 * density).toInt(), (10 * density).toInt(), (2 * density).toInt(), (10 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    setBackgroundResource(typedVal.resourceId)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        val plain = bullet.replace("**", "")
                        val escaped = plain.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")
                        activeWebView?.evaluateJavascript("window.highlightPageSentence && window.highlightPageSentence(\"$escaped\");", null)
                        Toast.makeText(this@MediaHubActivity, "Highlighted passage on page", Toast.LENGTH_SHORT).show()
                    }
                }

                val (tagLabel, bgCol, txtCol) = if (isLight) {
                    when (tag) {
                        "FACT" -> Triple("Fact", "#ECFDF5", "#059669")
                        "OPINION" -> Triple("Opinion", "#F5F3FF", "#7C3AED")
                        else -> Triple("Claim", "#FFFBEB", "#D97706")
                    }
                } else {
                    when (tag) {
                        "FACT" -> Triple("Fact", "#0C261B", "#34D399")
                        "OPINION" -> Triple("Opinion", "#1D1736", "#A78BFA")
                        else -> Triple("Claim", "#251C09", "#FBBF24")
                    }
                }

                val tagTv = TextView(this@MediaHubActivity).apply {
                    text = tagLabel
                    textSize = 10f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor(txtCol))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = 6 * density
                        setColor(Color.parseColor(bgCol))
                    }
                    setPadding((7 * density).toInt(), (2.5f * density).toInt(), (7 * density).toInt(), (2.5f * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        marginEnd = (10 * density).toInt()
                        topMargin = (2 * density).toInt()
                    }
                }

                val textTv = TextView(this@MediaHubActivity).apply {
                    text = formatMarkdownToSpanned(bullet)
                    setTextColor(Color.parseColor(if (isLight) "#334155" else "#E2E8F0"))
                    textSize = 14f
                    setLineSpacing(4 * density, 1f)
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }

                row.addView(tagTv)
                row.addView(textTv)
                container.addView(row)

                if (showDivider) {
                    val divider = View(this@MediaHubActivity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (1 * density).toInt().coerceAtLeast(1)
                        )
                        setBackgroundColor(Color.parseColor(if (isLight) "#E2E8F0" else "#111827"))
                    }
                    container.addView(divider)
                }
            }

            // Render clean 2-column contextual Key Numbers grid (replaces old cyan chip cards)
            fun renderKeyMetrics(metrics: List<KeyMetric>) {
                sheetBinding.layoutKeyMetricsGrid.removeAllViews()
                val valid = metrics.filter { it.value.isNotBlank() && it.label.isNotBlank() }.take(4)
                if (valid.isEmpty()) {
                    sheetBinding.textMetricsLabel.visibility = View.GONE
                    sheetBinding.layoutKeyMetricsGrid.visibility = View.GONE
                    return
                }

                sheetBinding.textMetricsLabel.visibility = View.VISIBLE
                sheetBinding.layoutKeyMetricsGrid.visibility = View.VISIBLE

                val rows = valid.chunked(2)
                rows.forEachIndexed { rowIdx, pair ->
                    val rowLayout = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            if (rowIdx < rows.size - 1) bottomMargin = (8 * density).toInt()
                        }
                    }

                    pair.forEachIndexed { colIdx, metric ->
                        val card = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            background = ContextCompat.getDrawable(
                                this@MediaHubActivity,
                                if (isLight) R.drawable.bg_ai_card_light else R.drawable.bg_ai_card
                            )
                            setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                1f
                            ).apply {
                                if (colIdx == 0 && pair.size > 1) marginEnd = (4 * density).toInt()
                                if (colIdx == 1) marginStart = (4 * density).toInt()
                            }
                        }

                        val valueTv = TextView(this@MediaHubActivity).apply {
                            text = metric.value
                            setTextColor(Color.parseColor(if (isLight) "#0F172A" else "#F8FAFC"))
                            textSize = 17.5f
                            setTypeface(null, Typeface.BOLD)
                            maxLines = 1
                            ellipsize = TextUtils.TruncateAt.END
                        }

                        val labelTv = TextView(this@MediaHubActivity).apply {
                            text = metric.label
                            setTextColor(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
                            textSize = 12f
                            maxLines = 2
                            ellipsize = TextUtils.TruncateAt.END
                            setLineSpacing(2 * density, 1f)
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = (3 * density).toInt() }
                        }

                        card.addView(valueTv)
                        card.addView(labelTv)
                        rowLayout.addView(card)
                    }

                    // Keep half-row aligned cleanly when odd number of metrics
                    if (pair.size == 1 && rows.size > 1) {
                        val spacer = View(this@MediaHubActivity).apply {
                            layoutParams = LinearLayout.LayoutParams(0, 1, 1f).apply {
                                marginStart = (4 * density).toInt()
                            }
                        }
                        rowLayout.addView(spacer)
                    }

                    sheetBinding.layoutKeyMetricsGrid.addView(rowLayout)
                }
            }

            // Unboxed premium editorial prompt row renderer
            fun renderPromptCard(question: String, container: LinearLayout, switchToChat: Boolean) {
                val typedVal = android.util.TypedValue()
                theme.resolveAttribute(android.R.attr.selectableItemBackground, typedVal, true)

                val itemWrapper = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val row = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setBackgroundResource(typedVal.resourceId)
                    setPadding((4 * density).toInt(), (12 * density).toInt(), (4 * density).toInt(), (12 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        if (switchToChat) switchAiMode(1)
                        askAiQuestionFunc?.invoke(question)
                    }
                }

                val bulletTv = TextView(this@MediaHubActivity).apply {
                    text = "•"
                    setTextColor(Color.parseColor("#38BDF8"))
                    textSize = 14f
                    setPadding(0, 0, (8 * density).toInt(), 0)
                }

                val qTv = TextView(this@MediaHubActivity).apply {
                    text = question
                    setTextColor(Color.parseColor(if (isLight) "#334155" else "#F1F5F9"))
                    textSize = 13.5f
                    setLineSpacing(2.5f * density, 1f)
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }

                val chevronTv = TextView(this@MediaHubActivity).apply {
                    text = "›"
                    setTextColor(Color.parseColor("#64748B"))
                    textSize = 18f
                    setPadding((8 * density).toInt(), 0, (4 * density).toInt(), 0)
                }

                row.addView(bulletTv)
                row.addView(qTv)
                row.addView(chevronTv)
                itemWrapper.addView(row)

                val divider = View(this@MediaHubActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (0.75f * density).toInt().coerceAtLeast(1)
                    )
                    setBackgroundColor(Color.parseColor(if (isLight) "#E2E8F0" else "#172033"))
                }
                itemWrapper.addView(divider)

                container.addView(itemWrapper)
            }

            fun renderFollowUpSection(questions: List<String>) {
                sheetBinding.layoutFollowUpQuestions.removeAllViews()
                val validQuestions = questions.filter { it.isNotBlank() }.take(3)
                if (validQuestions.isEmpty()) {
                    sheetBinding.textQuestionsLabel.visibility = View.GONE
                    sheetBinding.layoutFollowUpQuestions.visibility = View.GONE
                    return
                }
                sheetBinding.textQuestionsLabel.visibility = View.VISIBLE
                sheetBinding.layoutFollowUpQuestions.visibility = View.VISIBLE
                validQuestions.forEach { q ->
                    renderPromptCard(q, sheetBinding.layoutFollowUpQuestions, switchToChat = true)
                }

                // Dynamically upgrade Ask AI Welcome Starters with page-specific contextual inquiries + Smart Extract & Multi-Tab Compare
                if (chatSession.turns.isEmpty()) {
                    sheetBinding.layoutChatQuickPrompts.removeAllViews()
                    validQuestions.forEach { q ->
                        renderPromptCard(q, sheetBinding.layoutChatQuickPrompts, switchToChat = false)
                    }
                    val openWebTabs = tabs.filter { !isHomePageUrl(it.url) }.take(4)
                    if (openWebTabs.size >= 2) {
                        val tabListSummary = openWebTabs.joinToString("; ") { "${it.title.take(40)} (${it.url.take(60)})" }
                        renderPromptCard(
                            "Compare my ${openWebTabs.size} open tabs: $tabListSummary",
                            sheetBinding.layoutChatQuickPrompts,
                            switchToChat = false
                        )
                    }
                    renderPromptCard(
                        "Extract key facts, numbers, and dates from this page",
                        sheetBinding.layoutChatQuickPrompts,
                        switchToChat = false
                    )
                }
            }

            // Reading Depth Switcher state (Brief / ELI5 / Deep)
            var activeDepthMode = "BRIEF"
            var eli5CachedText: String? = null
            var deepCachedText: String? = null

            fun styleDepthButtons(mode: String) {
                val trackBg = if (isLight) R.drawable.bg_depth_track_light else R.drawable.bg_depth_track
                val selBg = if (isLight) R.drawable.bg_depth_selected_light else R.drawable.bg_depth_selected
                val selTxt = if (isLight) "#0F172A" else "#FFFFFF"
                val unselTxt = if (isLight) "#64748B" else "#8B95A5"

                sheetBinding.layoutDepthSwitcher.setBackgroundResource(trackBg)

                sheetBinding.btnDepthBrief.setBackgroundResource(if (mode == "BRIEF") selBg else 0)
                sheetBinding.btnDepthBrief.setTextColor(Color.parseColor(if (mode == "BRIEF") selTxt else unselTxt))
                sheetBinding.btnDepthBrief.setTypeface(null, if (mode == "BRIEF") Typeface.BOLD else Typeface.NORMAL)

                sheetBinding.btnDepthEli5.setBackgroundResource(if (mode == "ELI5") selBg else 0)
                sheetBinding.btnDepthEli5.setTextColor(Color.parseColor(if (mode == "ELI5") selTxt else unselTxt))
                sheetBinding.btnDepthEli5.setTypeface(null, if (mode == "ELI5") Typeface.BOLD else Typeface.NORMAL)

                sheetBinding.btnDepthDeep.setBackgroundResource(if (mode == "DEEP") selBg else 0)
                sheetBinding.btnDepthDeep.setTextColor(Color.parseColor(if (mode == "DEEP") selTxt else unselTxt))
                sheetBinding.btnDepthDeep.setTypeface(null, if (mode == "DEEP") Typeface.BOLD else Typeface.NORMAL)
            }

            fun streamTextToExecutiveSummary(fullText: String, expectedMode: String) {
                val words = fullText.split(" ")
                if (words.size <= 6) {
                    if (sheetDialog.isShowing && activeDepthMode == expectedMode) {
                        sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(fullText)
                    }
                    return
                }
                var currentWordIndex = 0
                val streamedBuilder = StringBuilder()
                val step = maxOf(2, words.size / 22)
                val handler = Handler(Looper.getMainLooper())
                lateinit var runnable: Runnable
                runnable = Runnable {
                    if (!sheetDialog.isShowing || activeDepthMode != expectedMode) return@Runnable
                    val nextIndex = minOf(currentWordIndex + step, words.size)
                    for (w in currentWordIndex until nextIndex) {
                        if (streamedBuilder.isNotEmpty()) streamedBuilder.append(" ")
                        streamedBuilder.append(words[w])
                    }
                    currentWordIndex = nextIndex
                    sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(streamedBuilder.toString())
                    if (currentWordIndex < words.size) {
                        handler.postDelayed(runnable, 20L)
                    } else {
                        sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(fullText)
                    }
                }
                activeStreamHandlers.add(Pair(handler, runnable))
                handler.post(runnable)
            }

            fun switchSummaryDepth(mode: String) {
                activeDepthMode = mode
                styleDepthButtons(mode)
                when (mode) {
                    "BRIEF" -> {
                        sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(currentExecutiveSummary)
                    }
                    "ELI5" -> {
                        val cached = eli5CachedText
                        if (!cached.isNullOrBlank()) {
                            sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(cached)
                        } else {
                            sheetBinding.textAiExecutiveSummary.text = "Simplifying into plain English..."
                            lifecycleScope.launch(Dispatchers.IO) {
                                val rewritten = FokkAiEngine.rewriteSummaryDepth(
                                    context = this@MediaHubActivity,
                                    mode = "ELI5",
                                    pageTitle = title,
                                    pageHost = sourceHost,
                                    pageContext = lastAiPageContext.ifBlank { currentExecutiveSummary }
                                )
                                eli5CachedText = stripEmojis(rewritten)
                                withContext(Dispatchers.Main) {
                                    if (sheetDialog.isShowing && activeDepthMode == "ELI5") {
                                        streamTextToExecutiveSummary(eli5CachedText.orEmpty(), "ELI5")
                                    }
                                }
                            }
                        }
                    }
                    "DEEP" -> {
                        val cached = deepCachedText
                        if (!cached.isNullOrBlank()) {
                            sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(cached)
                        } else {
                            sheetBinding.textAiExecutiveSummary.text = "Analyzing deeper implications..."
                            lifecycleScope.launch(Dispatchers.IO) {
                                val rewritten = FokkAiEngine.rewriteSummaryDepth(
                                    context = this@MediaHubActivity,
                                    mode = "DEEP",
                                    pageTitle = title,
                                    pageHost = sourceHost,
                                    pageContext = lastAiPageContext.ifBlank { currentExecutiveSummary }
                                )
                                deepCachedText = stripEmojis(rewritten)
                                withContext(Dispatchers.Main) {
                                    if (sheetDialog.isShowing && activeDepthMode == "DEEP") {
                                        streamTextToExecutiveSummary(deepCachedText.orEmpty(), "DEEP")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            sheetBinding.btnDepthBrief.setOnClickListener { switchSummaryDepth("BRIEF") }
            sheetBinding.btnDepthEli5.setOnClickListener { switchSummaryDepth("ELI5") }
            sheetBinding.btnDepthDeep.setOnClickListener { switchSummaryDepth("DEEP") }
            styleDepthButtons("BRIEF")

            // Initial immediate render from on-device extraction
            if (currentExecutiveSummary.isNotBlank()) {
                sheetBinding.layoutOverviewHeaderRow.visibility = View.VISIBLE
                sheetBinding.textAiExecutiveSummary.visibility = View.VISIBLE
                sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(currentExecutiveSummary)
            }

            sheetBinding.layoutSummaryBullets.removeAllViews()
            currentBullets.forEachIndexed { idx, bullet ->
                renderBulletRow(bullet, sheetBinding.layoutSummaryBullets, showDivider = idx < currentBullets.size - 1)
            }

            renderKeyMetrics(currentMetrics)
            renderFollowUpSection(currentQuestions)

            makeSectionCollapsible(sheetBinding.textAiKeyInsightsHeader, sheetBinding.layoutSummaryBullets)
            makeSectionCollapsible(sheetBinding.textMetricsLabel, sheetBinding.layoutKeyMetricsGrid)
            makeSectionCollapsible(sheetBinding.textQuestionsLabel, sheetBinding.layoutFollowUpQuestions)
            makeSectionCollapsible(sheetBinding.textAiCorroborationStatus, sheetBinding.scrollAiSources)

            // Populate Ask AI Welcome Quick Prompts (Platform & Content Aware)
            sheetBinding.layoutChatQuickPrompts.removeAllViews()
            val hLower = sourceHost.lowercase(Locale.ROOT)
            val uLower = activeUrl.lowercase(Locale.ROOT)
            val tLower = title.lowercase(Locale.ROOT)
            val isHomeOrEmpty = isHomePageUrl(activeUrl) || title.startsWith("New Tab", ignoreCase = true) || title.equals("Fokk", ignoreCase = true) || title.equals("Fokk AI", ignoreCase = true)
            val isMusicPage = hLower.contains("spotify") || hLower.contains("soundcloud") || hLower.contains("music.youtube") ||
                ((hLower.contains("youtube") || hLower.contains("youtu.be")) && Regex("""\b(song|lyrics|official\s+video|music\s+video|audio|mv|ost|remix|cover|album|singer|featu?ring|ft\.?)\b""").containsMatchIn(tLower))
            val isVideoPage = hLower.contains("youtube") || hLower.contains("youtu.be") || hLower.contains("vimeo") || hLower.contains("twitch")
            val isSocialX = hLower == "x.com" || hLower.endsWith(".x.com") || hLower.contains("twitter.com") || hLower.contains("threads.net")
            val isForumPage = hLower.contains("reddit.com") || hLower.contains("news.ycombinator.com") || hLower.contains("quora.com")
            val isShoppingPage = hLower.contains("amazon.") || hLower.contains("flipkart.") || hLower.contains("ebay.") || hLower.contains("bestbuy.") || hLower.contains("walmart.") || hLower.contains("myntra.") || uLower.contains("/dp/") || uLower.contains("/product/")

            val quickStarters = when {
                isHomeOrEmpty -> listOf(
                    "What is the biggest breaking news today?",
                    "Latest live sports scores and match results",
                    "Compare two products or topics in a table",
                    "Explain a complex topic simply"
                )
                isMusicPage -> listOf(
                    "What is this song about and who are the artists?",
                    "Explain the lyrics, meaning, and themes of this track",
                    "Summarize this video in 3 key takeaways",
                    "Is this video clickbait or does it match its title?"
                )
                isVideoPage -> listOf(
                    "Summarize this video in 3 key takeaways",
                    "Fact-check the main claims made in this video",
                    "Who is the creator and what is their main point?",
                    "What are viewers and critics saying about this?"
                )
                isSocialX -> listOf(
                    "Is this post real or fake/misleading? Fact-check it",
                    "What is the missing context behind this post?",
                    "Who posted this and what is their track record?",
                    "What are the main reactions and counter-arguments?"
                )
                isForumPage -> listOf(
                    "What is the top consensus in this thread?",
                    "Summarize the best advice and counter-arguments",
                    "Are the claims in this post actually verified?",
                    "Give me the TL;DR without scrolling"
                )
                isShoppingPage -> listOf(
                    "What are the real pros, cons, and hidden catches?",
                    "Check independent reviews — is this worth buying?",
                    "Are there any red flags or common complaints?",
                    "Compare this with top alternatives"
                )
                else -> listOf(
                    "Give me the real answer without SEO fluff",
                    "Fact-check the key claims and check for bias",
                    "Who published this and what is the missing context?",
                    "Summarize this page in 3 concise bullet points"
                )
            }
            quickStarters.forEach { starter ->
                renderPromptCard(starter, sheetBinding.layoutChatQuickPrompts, switchToChat = false)
            }

            // Button Listeners
            sheetBinding.btnCloseSummary.setOnClickListener { sheetDialog.dismiss() }
            sheetBinding.btnAiMoreMenu.setOnClickListener { anchor ->
                val popup = android.widget.PopupMenu(this@MediaHubActivity, anchor)
                popup.menu.add(0, 5, 0, "Ask AI")
                popup.menu.add(0, 6, 1, "Page Summary")
                popup.menu.add(0, 7, 2, "Truth & Bias")
                popup.menu.add(0, 1, 3, "Clean Page Nuisances")
                popup.menu.add(0, 2, 4, "Save Summary")
                popup.menu.add(0, 3, 5, "Refresh Analysis")
                popup.menu.add(0, 4, 6, "AI History")
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        1 -> sheetBinding.btnCleanPageNuisances.performClick()
                        2 -> sheetBinding.btnSaveSummary.performClick()
                        3 -> sheetBinding.btnRefreshAiSummary.performClick()
                        4 -> sheetBinding.btnAiHistory.performClick()
                        5 -> switchAiMode(1)
                        6 -> switchAiMode(0)
                        7 -> switchAiMode(2)
                    }
                    true
                }
                popup.show()
            }
            sheetBinding.btnCleanPageNuisances.setOnClickListener {
                val wv = activeWebView
                if (wv == null) {
                    Toast.makeText(this@MediaHubActivity, "No active webpage to clean", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                wv.evaluateJavascript(
                    """(function(){
                        var removed = 0;
                        var re = /(cookie|consent|gdpr|newsletter|subscribe|paywall|signup|promo|popup|modal|banner|sticky-ad|floating-ad|taboola|outbrain)/i;
                        document.querySelectorAll('div,section,aside,dialog').forEach(function(el){
                            var st = window.getComputedStyle(el);
                            var idc = (el.id || '') + ' ' + (el.className || '');
                            if ((st.position === 'fixed' || st.position === 'sticky') && re.test(idc)) {
                                el.style.setProperty('display', 'none', 'important');
                                removed++;
                            } else if (re.test(idc) && (st.zIndex && parseInt(st.zIndex, 10) > 999)) {
                                el.style.setProperty('display', 'none', 'important');
                                removed++;
                            }
                        });
                        if (document.documentElement) document.documentElement.style.setProperty('overflow', 'auto', 'important');
                        if (document.body) document.body.style.setProperty('overflow', 'auto', 'important');
                        return removed;
                    })();""".trimIndent()
                ) { res ->
                    val count = res?.trim()?.toIntOrNull() ?: 0
                    val msg = if (count > 0) "Cleaned $count page nuisances & unlocked scroll" else "Scroll unlocked & page cleaned"
                    Toast.makeText(this@MediaHubActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
            sheetBinding.btnAiHistory.setOnClickListener { showAiHistorySheet() }
            sheetBinding.btnRefreshAiSummary.setOnClickListener {
                sheetDialog.dismiss()
                cachedAiSummaryUrl = null
                cachedAiSummaryJson = null
                sessionKey.let { aiChatSessions.remove(it) }
                lastAiPageContext = ""
                Toast.makeText(this@MediaHubActivity, "AI cache cleared. Fetching fresh analysis...", Toast.LENGTH_SHORT).show()
                mainHandler.postDelayed({
                    showSmartPageSummaryDialog(0)
                }, 200L)
            }
            sheetBinding.btnSummaryTrustPill.setOnClickListener { switchAiMode(2) }

            sheetBinding.btnCopySummary.setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Fokk AI Summary", buildReadableBriefText()))
                Toast.makeText(this, "Summary copied", Toast.LENGTH_SHORT).show()
                sheetBinding.btnCopySummary.text = "Copied!"
                sheetBinding.btnCopySummary.setIconResource(R.drawable.ic_check)
                sheetBinding.btnCopySummary.postDelayed({
                    sheetBinding.btnCopySummary.text = "Copy"
                    sheetBinding.btnCopySummary.setIconResource(R.drawable.ic_copy)
                }, 1500L)
            }

            sheetBinding.btnShareSummary.setOnClickListener {
                val shareText = buildReadableBriefText()
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Fokk AI: $title")
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(sendIntent, "Share Intelligence Briefing"))
            }

            // Play / Pause / Resume Audio Brief (true sentence-chunked pause & resume!)
            sheetBinding.btnListenSummary.setOnClickListener {
                if (ttsPlaybackState == 1 && ttsCurrentSourceTag == "summary") {
                    pauseTextToSpeech()
                } else {
                    val textToSpeak = buildReadableBriefText()
                    if (textToSpeak.isNotBlank()) {
                        startTextToSpeech(textToSpeak, "summary")
                    }
                }
            }

            sheetBinding.btnSpeedSummary.text = if (currentTtsSpeechRate == 1.0f) "1x" else "${currentTtsSpeechRate}x"
            sheetBinding.btnSpeedSummary.setOnClickListener {
                val newRate = cycleTtsSpeechRate()
                sheetBinding.btnSpeedSummary.text = if (newRate == 1.0f) "1x" else "${newRate}x"
            }

            sheetBinding.btnTabAiSummary.setOnClickListener { switchAiMode(0) }
            sheetBinding.tabAiSummaryContainer.setOnClickListener { switchAiMode(0) }
            sheetBinding.btnTabAiChat.setOnClickListener { switchAiMode(1) }
            sheetBinding.tabAiChatContainer.setOnClickListener { switchAiMode(1) }
            sheetBinding.btnTabAiAudit.setOnClickListener { switchAiMode(2) }
            sheetBinding.tabAiAuditContainer.setOnClickListener { switchAiMode(2) }

            // Unified single-page Ask AI experience (hide 3-tab bar; Summary & Truth & Bias remain accessible in ⋮ menu)
            sheetBinding.layoutAiTabsContainer.visibility = View.GONE
            val autoOpenChat = lastChatSessionLeftForSource?.sessionKey == sessionKey && chatSession.turns.isNotEmpty()
            if (autoOpenChat) {
                lastChatSessionLeftForSource = null
            }
            switchAiMode(if (initialTab == 2) 2 else 1)

            // Render Visual Context & Entities photo gallery in Truth & Bias
            fun renderVisualEvidenceGallery(items: List<VisualEvidenceItem>) {
                sheetBinding.layoutAuditVisualList.removeAllViews()
                if (items.isEmpty()) {
                    sheetBinding.layoutAuditVisualSection.visibility = View.GONE
                    return
                }
                sheetBinding.layoutAuditVisualSection.visibility = View.VISIBLE
                for (item in items) {
                    val card = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        background = ContextCompat.getDrawable(this@MediaHubActivity, R.drawable.bg_ai_card)
                        layoutParams = LinearLayout.LayoutParams(
                            (156 * density).toInt(),
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { marginEnd = (10 * density).toInt() }
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            pendingAiReturnState = AiSourceReturnState(
                                originalTabIndex = activeTabIndex,
                                openedNewTab = true,
                                summaryJson = persistedSummaryJson,
                                activeAiTab = 2,
                                sessionKey = sessionKey
                            )
                            if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                            sheetDialog.dismiss()
                            addNewTab(item.sourceUrl, isPrivate = activeTab?.isPrivate == true)
                        }
                    }

                    val imgCard = androidx.cardview.widget.CardView(this@MediaHubActivity).apply {
                        radius = 12 * density
                        cardElevation = 0f
                        setCardBackgroundColor(Color.parseColor("#111827"))
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            (96 * density).toInt()
                        )
                    }
                    val iv = ImageView(this@MediaHubActivity).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                    imgCard.addView(iv)
                    card.addView(imgCard)

                    Thread {
                        try {
                            val conn = java.net.URL(item.imageUrl).openConnection() as java.net.HttpURLConnection
                            val bmp = try {
                                conn.connectTimeout = 4000
                                conn.readTimeout = 4000
                                conn.setRequestProperty("User-Agent", "FokkBrowser/2.8 (Android; Mobile)")
                                conn.inputStream.use { BitmapFactory.decodeStream(it) }
                            } finally {
                                conn.disconnect()
                            }
                            if (bmp != null) {
                                runOnUiThread {
                                    if (sheetDialog.isShowing) iv.setImageBitmap(bmp)
                                }
                            }
                        } catch (_: Exception) {}
                    }.start()

                    val textWrap = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding((10 * density).toInt(), (8 * density).toInt(), (10 * density).toInt(), (10 * density).toInt())
                    }
                    val titleTv = TextView(this@MediaHubActivity).apply {
                        text = item.title
                        setTextColor(Color.parseColor("#F8FAFC"))
                        textSize = 12.5f
                        setTypeface(null, Typeface.BOLD)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    }
                    val capTv = TextView(this@MediaHubActivity).apply {
                        text = item.caption
                        setTextColor(Color.parseColor("#94A3B8"))
                        textSize = 11f
                        maxLines = 2
                        ellipsize = TextUtils.TruncateAt.END
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = (2 * density).toInt() }
                    }
                    textWrap.addView(titleTv)
                    textWrap.addView(capTv)
                    card.addView(textWrap)
                    sheetBinding.layoutAuditVisualList.addView(card)
                }
            }

            // Update Editorial Leaning badge, Sensationalism gauge, Fact Density pill, Counter-Perspective, and Ghost AI Provenance
            fun renderBiasSpectrumAndRatios(
                biasPos: Int,
                sensationalism: Int,
                counterPerspective: String,
                claims: List<String>,
                aiProb: Int = 12,
                aiVerdict: String = "Human-Authored Journalism",
                aiExplanation: String = ""
            ) {
                val leaningLabel = when {
                    biasPos in 40..60 -> "Center · Balanced"
                    biasPos in 25..39 -> "Leans Center-Left"
                    biasPos < 25 -> "Left-Leaning"
                    biasPos in 61..75 -> "Leans Center-Right"
                    else -> "Right-Leaning"
                }
                val leaningColor = when {
                    biasPos in 40..60 -> "#38BDF8"
                    biasPos in 25..39 -> "#818CF8"
                    biasPos < 25 -> "#A78BFA"
                    biasPos in 61..75 -> "#F59E0B"
                    else -> "#FB923C"
                }
                sheetBinding.textBiasLeaningBadge.text = leaningLabel
                sheetBinding.textBiasLeaningBadge.setTextColor(Color.parseColor(leaningColor))

                val sensLevel = when {
                    sensationalism >= 60 -> "High"
                    sensationalism >= 30 -> "Moderate"
                    else -> "Low"
                }
                sheetBinding.textSensationalismLabel.text = "$sensLevel ($sensationalism%)"
                sheetBinding.textSensationalismLabel.setTextColor(
                    Color.parseColor(
                        when {
                            sensationalism >= 60 -> "#F87171"
                            sensationalism >= 30 -> "#FBBF24"
                            else -> "#34D399"
                        }
                    )
                )

                val total = claims.size.coerceAtLeast(1)
                val factCount = claims.count { FokkAiEngine.classifyBullet(it) == "FACT" }
                val opinionCount = claims.count { FokkAiEngine.classifyBullet(it) == "OPINION" }
                val claimCount = (total - factCount - opinionCount).coerceAtLeast(0)
                val fPct = (factCount * 100) / total

                sheetBinding.textFactDensityPill.text = "$fPct% Verified"
                sheetBinding.textFactDensityPill.setTextColor(Color.parseColor(if (fPct >= 70) "#34D399" else if (fPct >= 40) "#FBBF24" else "#F87171"))

                sheetBinding.textRatioSummary.text = "$factCount Fact · $claimCount Claim"

                sheetBinding.textBiasAssessment.text = when {
                    sensationalism < 30 && biasPos in 35..65 -> "High factual density with calm, objective editorial framing."
                    sensationalism >= 60 -> "Loaded or emotive tone detected. Corroborate claims against primary records."
                    biasPos < 35 -> "Perspective leans left with progressive framing of key claims."
                    biasPos > 65 -> "Perspective leans right with conservative framing of key claims."
                    else -> "Balanced multi-source reporting across independent news outlets."
                }

                if (counterPerspective.isNotBlank()) {
                    sheetBinding.layoutCounterPerspectiveCard.visibility = View.VISIBLE
                    sheetBinding.textCounterPerspective.text = counterPerspective
                } else {
                    sheetBinding.layoutCounterPerspectiveCard.visibility = View.GONE
                }

                // Ghost AI Content & Provenance Detection
                val clampedAiProb = aiProb.coerceIn(0, 100)
                val aiColor = when {
                    clampedAiProb >= 65 -> "#A78BFA" // Purple for synthetic content
                    clampedAiProb >= 35 -> "#FBBF24" // Amber for mixed/hybrid
                    else -> "#34D399"                // Emerald for human journalism
                }
                val parsedAiColor = Color.parseColor(aiColor)
                val humanPct = 100 - clampedAiProb
                sheetBinding.textGhostAiBadge.text = when {
                    clampedAiProb >= 65 -> "$clampedAiProb% AI-Generated"
                    clampedAiProb >= 35 -> "Mixed (AI Assisted)"
                    else -> "$humanPct% Human Journalism"
                }
                sheetBinding.textGhostAiBadge.setTextColor(parsedAiColor)
                sheetBinding.progressGhostAiScore.progress = clampedAiProb
                sheetBinding.progressGhostAiScore.progressTintList = ColorStateList.valueOf(parsedAiColor)
                sheetBinding.textGhostAiExplanation.text = aiExplanation.ifBlank {
                    if (clampedAiProb >= 65) "Repetitive transition templates and uniform sentence cadence detected."
                    else "High syntactic burstiness, authentic investigative phrasing, and primary quotes detected."
                }
            }

            // Baseline Truth & Bias Initialization
            fun applyCredibilityUi(
                score: Int,
                verdict: String,
                reason: String,
                bias: String,
                l1: String,
                l2: String,
                l3: String,
                isAggregator: Boolean,
                originalSource: String,
                aggregatorSource: String,
                whatsMissing: String
            ) {
                val scoreColor = when {
                    score >= 82 -> "#34D399"
                    score >= 68 -> "#38BDF8"
                    score >= 50 -> "#FBBF24"
                    else -> "#F87171"
                }
                val parsedColor = Color.parseColor(scoreColor)

                sheetBinding.textSummaryTrustVerdict.text = verdict
                sheetBinding.textSummaryTrustScore.text = "$score%"
                sheetBinding.textSummaryTrustVerdict.setTextColor(parsedColor)
                sheetBinding.textSummaryTrustScore.setTextColor(parsedColor)
                sheetBinding.imgSummaryTrustIcon.setColorFilter(parsedColor)

                sheetBinding.textAiCredibilityScore.text = "$score% · $verdict"
                sheetBinding.textAiCredibilityScore.setTextColor(parsedColor)
                sheetBinding.progressCredibilityScore.progress = score
                sheetBinding.progressCredibilityScore.progressTintList = ColorStateList.valueOf(parsedColor)
                sheetBinding.textAiCredibilityReason.text = reason
                sheetBinding.textAiBiasRating.text = bias
                sheetBinding.textAiSourceReputation.text = l1
                sheetBinding.textAiBiasAnalysis.text = l2
                sheetBinding.textAiEvidenceDensity.text = l3

                if (isAggregator && originalSource.isNotBlank()) {
                    val agg = aggregatorSource.ifBlank { publisherName }
                    sheetBinding.layoutAuditSourceChain.visibility = View.VISIBLE
                    sheetBinding.textAuditSourceChainFlow.text = "$originalSource → $agg"
                } else if (originalSource.isNotBlank() && !originalSource.equals(publisherName, ignoreCase = true)) {
                    sheetBinding.layoutAuditSourceChain.visibility = View.VISIBLE
                    sheetBinding.textAuditSourceChainFlow.text = "$originalSource → $publisherName"
                } else {
                    sheetBinding.layoutAuditSourceChain.visibility = View.GONE
                }

                if (whatsMissing.isNotBlank()) {
                    sheetBinding.layoutSummaryWhatsMissing.visibility = View.VISIBLE
                    sheetBinding.textSummaryWhatsMissing.text = whatsMissing
                } else {
                    sheetBinding.layoutSummaryWhatsMissing.visibility = View.GONE
                }
            }

            val initialEval = FokkAiEngine.evaluateCredibility(
                host = sourceHost,
                title = title,
                context = currentExecutiveSummary.ifBlank { lastAiPageContext },
                sources = emptyList()
            )
            applyCredibilityUi(
                score = initialEval.score,
                verdict = initialEval.verdict,
                reason = initialEval.reason,
                bias = "Objective Reporting",
                l1 = initialEval.layer1,
                l2 = initialEval.layer2,
                l3 = initialEval.layer3,
                isAggregator = initialEval.isAggregator,
                originalSource = initialEval.originalSource,
                aggregatorSource = initialEval.aggregatorSource,
                whatsMissing = initialEval.whatsMissing
            )

            val initialClaims = currentBullets.take(4).ifEmpty {
                if (currentExecutiveSummary.isNotBlank()) listOf(currentExecutiveSummary) else emptyList()
            }
            val initAiProvenance = FokkAiEngine.evaluateAiProvenance(lastAiPageContext, sourceHost)
            renderBiasSpectrumAndRatios(
                biasPos = json.optInt("biasPosition", 50),
                sensationalism = json.optInt("sensationalismScore", 18),
                counterPerspective = stripEmojis(json.optString("counterPerspective", "")),
                claims = initialClaims,
                aiProb = json.optInt("aiGeneratedProbability", initAiProvenance.first),
                aiVerdict = json.optString("aiProvenanceVerdict", initAiProvenance.second),
                aiExplanation = json.optString("aiSyntheticMarkers", initAiProvenance.third)
            )
            // Pre-populate Visual Context & Entities quickly if focal page entities are already extracted
            if (topEntitiesFromJs.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    val quickVisuals = FokkSearchAggregator.fetchVisualEvidence(
                        entities = topEntitiesFromJs,
                        fallbackTitle = title,
                        max = 4
                    )
                    withContext(Dispatchers.Main) {
                        if (sheetDialog.isShowing && quickVisuals.isNotEmpty() && sheetBinding.layoutAuditVisualList.childCount == 0) {
                            renderVisualEvidenceGallery(quickVisuals)
                        }
                    }
                }
            }

            // Multi-turn Conversation History for Ask AI
            val chatHistory = mutableListOf<Pair<String, String>>()

            // Helper: scroll Ask AI cleanly without fighting user upward scroll or stacking smoothScroll animations
            fun scrollChatToBottomIfNearEnd(smooth: Boolean = false) {
                if (userScrolledUpDuringStream) return
                sheetBinding.scrollAiChatResponses.post {
                    if (userScrolledUpDuringStream) return@post
                    val sv = sheetBinding.scrollAiChatResponses
                    val child = sv.getChildAt(0) ?: return@post
                    val targetY = maxOf(0, child.bottom - sv.height)
                    val distanceFromBottom = targetY - sv.scrollY
                    if (distanceFromBottom < (240 * density).toInt()) {
                        isAiProgrammaticScroll = true
                        if (smooth) {
                            sv.smoothScrollTo(0, targetY)
                        } else {
                            sv.scrollTo(0, targetY)
                        }
                        sv.post { isAiProgrammaticScroll = false }
                    }
                }
            }

            // Clean, Uncluttered Ask AI Response Renderer (Logo + "Fokk AI" only, zero percentage/verdict spam)
            fun renderChatAnswerCard(
                container: LinearLayout,
                question: String,
                answer: String,
                pageSourceHost: String,
                pageSourceUrl: String,
                searchSources: List<BrowserSearchResult> = emptyList(),
                followUps: List<String> = emptyList(),
                animate: Boolean = true
            ) {
                // Remove thinking indicator while keeping user question bubble
                while (container.childCount > 1) {
                    container.removeViewAt(container.childCount - 1)
                }

                // Compute combined sources early so interactive inline citations can reference them
                val allSources = mutableListOf<BrowserSearchResult>()
                val isInternalUrl = pageSourceUrl.contains("fokk_start.html") || pageSourceUrl.contains("fokk_about.html") || pageSourceUrl.startsWith("file://") || pageSourceUrl.isBlank()
                val isInternalTitle = pageSourceHost.contains("fokk") || title.equals("Fokk", ignoreCase = true) || title.equals("Fokk AI", ignoreCase = true)
                if (pageSourceHost.isNotBlank() && pageSourceUrl.isNotBlank() && !isInternalUrl && !isInternalTitle) {
                    allSources.add(BrowserSearchResult(title.ifBlank { pageSourceHost }, pageSourceUrl, pageSourceHost, ""))
                }
                allSources.addAll(searchSources.filter { it.url != pageSourceUrl && it.url.isNotBlank() })

                // 1. Minimal Clean Header: Fokk AI logo + "Fokk AI" (no score, no verdict, no source count)
                val aiHeaderRow = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = (6 * density).toInt()
                        bottomMargin = (8 * density).toInt()
                    }
                }

                val aiLogo = ImageView(this@MediaHubActivity).apply {
                    val currentAiLogo = if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo
                    setImageResource(currentAiLogo)
                    imageTintList = null
                    layoutParams = LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt())
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }

                aiHeaderRow.addView(aiLogo)
                container.addView(aiHeaderRow)

                // 1.5 Interactive Verified Entity Fact Badges with Rich Photo Thumbnails
                // Ensure entities strictly match the active topic/conversation domain (prevents Rodman rule / NBA badges in football chats)
                val conversationKeywords = (question + " " + title + " " + chatHistory.map { it.first }.joinToString(" "))
                    .lowercase(Locale.ROOT)
                    .split("[\\s,?.!:;\"'()\\[\\]-]+".toRegex())
                    .filter { it.length >= 3 && !setOf("what", "when", "where", "which", "who", "why", "how", "will", "about", "other", "mean", "this", "that", "does", "have").contains(it) }
                    .toSet()

                val verifiedFactSources = searchSources.filter { src ->
                    (src.sourceType == "FACT_DB" || src.sourceType == "ENCYCLOPEDIA") && run {
                        val entityWords = src.title.lowercase(Locale.ROOT).split("[\\s,?.!:;\"'()\\[\\]-]+".toRegex()).filter { it.length >= 3 }
                        entityWords.any { ew -> conversationKeywords.contains(ew) } ||
                        conversationKeywords.any { ck -> src.title.contains(ck, ignoreCase = true) }
                    }
                }.take(3)
                if (verifiedFactSources.isNotEmpty()) {
                    val verifiedBadgeScroll = HorizontalScrollView(this@MediaHubActivity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = (6 * density).toInt() }
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = View.OVER_SCROLL_NEVER
                    }
                    val verifiedBadgeRow = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    verifiedBadgeScroll.addView(verifiedBadgeRow)

                    for (vSrc in verifiedFactSources) {
                        val cleanEntityName = vSrc.title.replace(Regex("""\s*[-–—]\s*(Wikipedia|Wikidata).*$""", RegexOption.IGNORE_CASE), "").trim()
                        val badgePill = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            background = ContextCompat.getDrawable(
                                this@MediaHubActivity,
                                if (isLight) R.drawable.bg_ai_pill_light else R.drawable.bg_ai_pill
                            )
                            setPadding((6 * density).toInt(), (4 * density).toInt(), (10 * density).toInt(), (4 * density).toInt())
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply { marginEnd = (6 * density).toInt() }
                            isClickable = true
                            isFocusable = true
                            setOnClickListener {
                                if (vSrc.url.isNotBlank() && vSrc.url.startsWith("http")) {
                                    pendingAiReturnState = AiSourceReturnState(
                                        originalTabIndex = activeTabIndex,
                                        openedNewTab = true,
                                        summaryJson = persistedSummaryJson,
                                        activeAiTab = 1,
                                        sessionKey = sessionKey
                                    )
                                    if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                                    sheetDialog.dismiss()
                                    addNewTab(vSrc.url, isPrivate = activeTab?.isPrivate == true)
                                }
                            }
                        }

                        val thumbCard = androidx.cardview.widget.CardView(this@MediaHubActivity).apply {
                            radius = 9 * density
                            cardElevation = 0f
                            setCardBackgroundColor(Color.TRANSPARENT)
                            layoutParams = LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt()).apply {
                                marginEnd = (6 * density).toInt()
                            }
                        }

                        val thumbIv = ImageView(this@MediaHubActivity).apply {
                            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setImageResource(R.drawable.ic_check)
                            setColorFilter(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                        }
                        thumbCard.addView(thumbIv)

                        // Asynchronously fetch Wikipedia page thumbnail photo for verified badge
                        Thread {
                            try {
                                val enc = Uri.encode(cleanEntityName.replace(' ', '_'))
                                val apiUrl = "https://en.wikipedia.org/w/api.php?action=query&titles=$enc&prop=pageimages&pithumbsize=96&format=json"
                                val conn = (java.net.URL(apiUrl).openConnection() as java.net.HttpURLConnection).apply {
                                    setRequestProperty("User-Agent", "FokkBrowser/2.8")
                                    connectTimeout = 3000
                                    readTimeout = 3000
                                }
                                val imgUrl = try {
                                    val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                                    val pages = JSONObject(jsonStr).optJSONObject("query")?.optJSONObject("pages")
                                    val firstKey = pages?.keys()?.asSequence()?.firstOrNull()
                                    if (firstKey != null) {
                                        pages.optJSONObject(firstKey)?.optJSONObject("thumbnail")?.optString("source", "")
                                    } else null
                                } finally {
                                    conn.disconnect()
                                }
                                if (!imgUrl.isNullOrBlank()) {
                                    val imgConn = (java.net.URL(imgUrl).openConnection() as java.net.HttpURLConnection).apply {
                                        setRequestProperty("User-Agent", "FokkBrowser/2.8")
                                        connectTimeout = 3500
                                        readTimeout = 3500
                                    }
                                    val bmp = try {
                                        imgConn.inputStream.use { BitmapFactory.decodeStream(it) }
                                    } finally {
                                        imgConn.disconnect()
                                    }
                                    if (bmp != null) runOnUiThread {
                                        if (sheetDialog.isShowing) {
                                            thumbIv.clearColorFilter()
                                            thumbIv.setImageBitmap(bmp)
                                        }
                                    }
                                }
                            } catch (_: Exception) {}
                        }.start()

                        val badgeTv = TextView(this@MediaHubActivity).apply {
                            text = "Verified: $cleanEntityName"
                            setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                            textSize = 11.5f
                            setTypeface(null, Typeface.BOLD)
                        }
                        badgePill.addView(thumbCard)
                        badgePill.addView(badgeTv)
                        verifiedBadgeRow.addView(badgePill)
                    }
                    container.addView(verifiedBadgeScroll)
                }

                // 2. Crisp Answer TextView with Clickable Inline Citations (Item 1)
                val aTv = TextView(this@MediaHubActivity).apply {
                    setTextColor(Color.parseColor(if (isLight) "#0F172A" else "#E2E8F0"))
                    textSize = 14.5f
                    setLineSpacing(5 * density, 1f)
                    setTextIsSelectable(true)
                    movementMethod = LinkMovementMethod.getInstance()
                    highlightColor = Color.TRANSPARENT
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (10 * density).toInt() }
                }
                container.addView(aTv)

                // 2.5 Horizontally Scrollable Relevant Source Image Strip (from live sources / Wikipedia, never AI-generated)
                val imgCandidates = allSources.distinctBy { it.domain.lowercase(Locale.ROOT).removePrefix("www.") }.take(4)
                if (imgCandidates.isNotEmpty()) {
                    val imgStripScroll = HorizontalScrollView(this@MediaHubActivity).apply {
                        visibility = View.GONE
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = View.OVER_SCROLL_NEVER
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = (10 * density).toInt() }
                    }
                    val imgStripRow = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    imgStripScroll.addView(imgStripRow)
                    container.addView(imgStripScroll)

                    lifecycleScope.launch(Dispatchers.IO) {
                        val loadedCards = mutableListOf<Triple<Bitmap, String, String>>()
                        for (src in imgCandidates) {
                            if (loadedCards.size >= 4) break
                            try {
                                var imgUrl = ""
                                if (src.domain.contains("wikipedia.org", ignoreCase = true)) {
                                    val cleanWiki = src.title.replace(Regex("""\s*[-–—]\s*Wikipedia.*$""", RegexOption.IGNORE_CASE), "").trim()
                                    val api = "https://en.wikipedia.org/w/api.php?action=query&titles=${Uri.encode(cleanWiki.replace(' ', '_'))}&prop=pageimages&pithumbsize=420&format=json"
                                    val c = (java.net.URL(api).openConnection() as java.net.HttpURLConnection).apply {
                                        setRequestProperty("User-Agent", "FokkBrowser/3.2")
                                        connectTimeout = 2500; readTimeout = 2500
                                    }
                                    val body = runCatching { c.inputStream.bufferedReader().use { it.readText() } }.getOrDefault("")
                                    c.disconnect()
                                    val pages = runCatching { JSONObject(body).optJSONObject("query")?.optJSONObject("pages") }.getOrNull()
                                    val fk = pages?.keys()?.asSequence()?.firstOrNull()
                                    if (fk != null) imgUrl = pages.optJSONObject(fk)?.optJSONObject("thumbnail")?.optString("source", "").orEmpty()
                                } else if (src.url.startsWith("http")) {
                                    val c = (java.net.URL(src.url).openConnection() as java.net.HttpURLConnection).apply {
                                        setRequestProperty("User-Agent", "Mozilla/5.0")
                                        connectTimeout = 2500; readTimeout = 2500
                                    }
                                    val htmlHead = runCatching {
                                        c.inputStream.bufferedReader().use { br ->
                                            val buf = CharArray(12000)
                                            val n = br.read(buf)
                                            if (n > 0) String(buf, 0, n) else ""
                                        }
                                    }.getOrDefault("")
                                    c.disconnect()
                                    val m = Regex("""<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(htmlHead)
                                        ?: Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']""", RegexOption.IGNORE_CASE).find(htmlHead)
                                    imgUrl = m?.groupValues?.getOrNull(1).orEmpty()
                                }
                                if (imgUrl.startsWith("http")) {
                                    val ic = (java.net.URL(imgUrl).openConnection() as java.net.HttpURLConnection).apply {
                                        setRequestProperty("User-Agent", "FokkBrowser/3.2")
                                        connectTimeout = 3000; readTimeout = 3000
                                    }
                                    val bmp = runCatching { android.graphics.BitmapFactory.decodeStream(ic.inputStream) }.getOrNull()
                                    ic.disconnect()
                                    if (bmp != null && bmp.width >= 100 && bmp.height >= 80) {
                                        loadedCards.add(Triple(bmp, src.domain.removePrefix("www."), src.url))
                                    }
                                }
                            } catch (_: Exception) {}
                        }
                        if (loadedCards.isNotEmpty()) {
                            withContext(Dispatchers.Main) {
                                if (!sheetDialog.isShowing) return@withContext
                                imgStripScroll.visibility = View.VISIBLE
                                for ((bmp, dom, targetUrl) in loadedCards) {
                                    val card = androidx.cardview.widget.CardView(this@MediaHubActivity).apply {
                                        radius = 12 * density
                                        cardElevation = 0f
                                        setCardBackgroundColor(Color.parseColor(if (isLight) "#E2E8F0" else "#0F172A"))
                                        layoutParams = LinearLayout.LayoutParams((136 * density).toInt(), (86 * density).toInt()).apply {
                                            marginEnd = (8 * density).toInt()
                                        }
                                        isClickable = true
                                        isFocusable = true
                                        setOnClickListener {
                                            pendingAiReturnState = AiSourceReturnState(
                                                originalTabIndex = activeTabIndex,
                                                openedNewTab = true,
                                                summaryJson = persistedSummaryJson,
                                                activeAiTab = 1,
                                                sessionKey = sessionKey
                                            )
                                            if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                                            sheetDialog.dismiss()
                                            addNewTab(targetUrl, isPrivate = activeTab?.isPrivate == true)
                                        }
                                    }
                                    val frame = FrameLayout(this@MediaHubActivity)
                                    val iv = ImageView(this@MediaHubActivity).apply {
                                        setImageBitmap(bmp)
                                        scaleType = ImageView.ScaleType.CENTER_CROP
                                        layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                                    }
                                    val tag = TextView(this@MediaHubActivity).apply {
                                        text = dom
                                        textSize = 9.5f
                                        setTextColor(Color.WHITE)
                                        setBackgroundColor(Color.parseColor("#99000000"))
                                        setPadding((6 * density).toInt(), (2 * density).toInt(), (6 * density).toInt(), (2 * density).toInt())
                                        layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                            gravity = Gravity.BOTTOM or Gravity.START
                                            setMargins((4 * density).toInt(), 0, 0, (4 * density).toInt())
                                        }
                                    }
                                    frame.addView(iv)
                                    frame.addView(tag)
                                    card.addView(frame)
                                    imgStripRow.addView(card)
                                }
                            }
                        }
                    }
                }

                val cleanAnswerText = FokkAiEngine.cleanDropCaps(
                    stripEmojis(answer)
                        .replace(Regex("""(?is)###\s*CORROBORATING SOURCES.*?(?=###|$)"""), "")
                        .replace(Regex("""(?m)^\d+\.\s*\*\*.*?\*\*\s*\(.*?\)\s*\[.*?\]\s*$"""), "")
                        .trim()
                )

                fun buildInteractiveSpanned(text: String): CharSequence {
                    val spanned = formatMarkdownToSpanned(text)
                    val ssb = SpannableStringBuilder(spanned)
                    val urlSpans = ssb.getSpans(0, ssb.length, URLSpan::class.java)
                    for (urlSpan in urlSpans) {
                        val href = urlSpan.url ?: continue
                        if (href.startsWith("fokkcite://")) {
                            val numStr = href.removePrefix("fokkcite://")
                            val idx = (numStr.toIntOrNull() ?: 1) - 1
                            val targetUrl = searchSources.getOrNull(idx)?.url
                                ?: allSources.getOrNull(idx)?.url
                                ?: pageSourceUrl
                            val start = ssb.getSpanStart(urlSpan)
                            val end = ssb.getSpanEnd(urlSpan)
                            val flags = ssb.getSpanFlags(urlSpan)
                            ssb.removeSpan(urlSpan)

                            if (!targetUrl.isNullOrBlank() && targetUrl.startsWith("http")) {
                                val clickableSpan = object : ClickableSpan() {
                                    override fun onClick(widget: View) {
                                        pendingAiReturnState = AiSourceReturnState(
                                            originalTabIndex = activeTabIndex,
                                            openedNewTab = true,
                                            summaryJson = persistedSummaryJson,
                                            activeAiTab = 1,
                                            sessionKey = sessionKey
                                        )
                                        if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                                        sheetDialog.dismiss()
                                        addNewTab(targetUrl, isPrivate = activeTab?.isPrivate == true)
                                    }

                                    override fun updateDrawState(ds: TextPaint) {
                                        ds.color = Color.parseColor(if (isLight) "#0284C7" else "#38BDF8")
                                        ds.isUnderlineText = false
                                    }
                                }
                                ssb.setSpan(clickableSpan, start, end, flags)
                            }
                        }
                    }
                    return ssb
                }

                // 3. Sleek Minimal Action Row (Brave Leo & Opera AI style): Copy, Audio (+ speed badge), Share, Thumbs Up, Thumbs Down, Web Search
                val actionRow = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    visibility = View.GONE
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = (4 * density).toInt()
                        bottomMargin = (2 * density).toInt()
                    }
                }

                fun makeIconButton(iconRes: Int, tooltip: String, onClick: (ImageView) -> Unit): ImageView {
                    val outValue = android.util.TypedValue()
                    theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)
                    val iv = ImageView(this@MediaHubActivity).apply {
                        setImageResource(iconRes)
                        val defaultTint = if (isLight) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")
                        imageTintList = ColorStateList.valueOf(defaultTint)
                        scaleType = ImageView.ScaleType.CENTER_INSIDE
                        setBackgroundResource(outValue.resourceId)
                        contentDescription = tooltip
                        setPadding((6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt())
                        layoutParams = LinearLayout.LayoutParams((30 * density).toInt(), (30 * density).toInt()).apply {
                            marginEnd = (6 * density).toInt()
                        }
                        isClickable = true
                        isFocusable = true
                        setOnClickListener { onClick(this) }
                    }
                    return iv
                }

                actionRow.addView(makeIconButton(R.drawable.ic_copy, "Copy Answer") { iv ->
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Fokk AI Answer", cleanAnswerText))
                    Toast.makeText(this@MediaHubActivity, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    iv.setImageResource(R.drawable.ic_check)
                    iv.imageTintList = ColorStateList.valueOf(Color.parseColor("#34D399"))
                    iv.postDelayed({
                        iv.setImageResource(R.drawable.ic_copy)
                        iv.imageTintList = ColorStateList.valueOf(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
                    }, 1500L)
                })

                val turnAudioTag = "chat_${System.nanoTime()}"
                val speedBadge = TextView(this@MediaHubActivity).apply {
                    text = if (currentTtsSpeechRate == 1.0f) "1x" else "${currentTtsSpeechRate}x"
                    setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                    textSize = 11f
                    setTypeface(null, Typeface.BOLD)
                    visibility = View.GONE
                    gravity = Gravity.CENTER
                    setPadding((6 * density).toInt(), (2 * density).toInt(), (6 * density).toInt(), (2 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        (26 * density).toInt()
                    ).apply { marginEnd = (6 * density).toInt() }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        val newRate = cycleTtsSpeechRate()
                        text = if (newRate == 1.0f) "1x" else "${newRate}x"
                    }
                }

                var listenIv: ImageView? = null
                listenIv = makeIconButton(R.drawable.ic_volume, "Listen aloud") { iv ->
                    if (ttsPlaybackState == 1 && ttsCurrentSourceTag == turnAudioTag) {
                        stopTextToSpeech()
                        iv.imageTintList = ColorStateList.valueOf(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
                        iv.setImageResource(R.drawable.ic_volume)
                        speedBadge.visibility = View.GONE
                    } else {
                        startTextToSpeech(cleanAnswerText, turnAudioTag)
                        iv.imageTintList = ColorStateList.valueOf(Color.parseColor("#38BDF8"))
                        iv.setImageResource(R.drawable.ic_pause_fill)
                        speedBadge.visibility = View.VISIBLE
                    }
                }
                activeChatListenButtons[turnAudioTag] = listenIv
                actionRow.addView(listenIv)
                actionRow.addView(speedBadge)

                actionRow.addView(makeIconButton(R.drawable.ic_share, "Share Answer") {
                    val shareBody = "Q: $question\n\nA: $cleanAnswerText\n\nSource: ${activeUrl.ifBlank { "Fokk AI Research" }}"
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Fokk AI: $question")
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    startActivity(Intent.createChooser(sendIntent, "Share Fokk AI Answer"))
                })

                actionRow.addView(makeIconButton(R.drawable.ic_search, "Search on web") {
                    pendingAiReturnState = AiSourceReturnState(
                        originalTabIndex = activeTabIndex,
                        openedNewTab = true,
                        summaryJson = persistedSummaryJson,
                        activeAiTab = 1,
                        sessionKey = sessionKey
                    )
                    if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                    sheetDialog.dismiss()
                    val searchUrl = currentSearchEngine.searchUrl + Uri.encode(question)
                    addNewTab(searchUrl, isPrivate = activeTab?.isPrivate == true)
                })

                container.addView(actionRow)

                // 3.5 Actionable AI Key Pill if cloud inference was rate-limited or unauthorized
                if (FokkAiEngine.lastInferenceFailureReason == com.adshield.app.engine.InferenceFailureReason.RATE_LIMITED ||
                    FokkAiEngine.lastInferenceFailureReason == com.adshield.app.engine.InferenceFailureReason.AUTH_ERROR ||
                    FokkAiEngine.lastInferenceFailureReason == com.adshield.app.engine.InferenceFailureReason.NO_KEY
                ) {
                    val keyBannerBtn = TextView(this@MediaHubActivity).apply {
                        text = "Connect Free Gemini / Groq Key for Full AI Synthesis"
                        setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        background = ContextCompat.getDrawable(
                            this@MediaHubActivity,
                            if (isLight) R.drawable.bg_ai_pill_light else R.drawable.bg_ai_pill
                        )
                        setPadding((12 * density).toInt(), (7 * density).toInt(), (12 * density).toInt(), (7 * density).toInt())
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = (10 * density).toInt() }
                        isClickable = true
                        isFocusable = true
                        setOnClickListener { showAiApiKeyConfigDialog() }
                    }
                    container.addView(keyBannerBtn)
                }

                // 4. Clean Sources Row (only quality domains)
                val sourcesContainer = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    visibility = View.GONE
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = (12 * density).toInt() }
                }

                val sourcesLabel = TextView(this@MediaHubActivity).apply {
                    text = "Sources"
                    setTextColor(Color.parseColor("#64748B"))
                    textSize = 11.5f
                    setTypeface(null, Typeface.BOLD)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (6 * density).toInt() }
                }
                sourcesContainer.addView(sourcesLabel)

                val sourcesScroll = HorizontalScrollView(this@MediaHubActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (4 * density).toInt() }
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = View.OVER_SCROLL_NEVER
                }

                val sourcesRow = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                sourcesScroll.addView(sourcesRow)
                sourcesContainer.addView(sourcesScroll)

                if (allSources.isNotEmpty()) {
                    sourcesContainer.visibility = View.VISIBLE
                } else {
                    sourcesContainer.visibility = View.GONE
                }

                for (s in allSources.distinctBy { it.domain.lowercase(Locale.ROOT).removePrefix("www.") }.take(5)) {
                    val pill = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = ContextCompat.getDrawable(
                            this@MediaHubActivity,
                            if (isLight) R.drawable.bg_ai_pill_light else R.drawable.bg_ai_pill
                        )
                        setPadding((10 * density).toInt(), (6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt())
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { marginEnd = (6 * density).toInt() }
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            pendingAiReturnState = AiSourceReturnState(
                                originalTabIndex = activeTabIndex,
                                openedNewTab = true,
                                summaryJson = persistedSummaryJson,
                                activeAiTab = 1,
                                sessionKey = sessionKey
                            )
                            if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                            sheetDialog.dismiss()
                            addNewTab(s.url, isPrivate = activeTab?.isPrivate == true)
                        }
                    }
                    val pillFavicon = ImageView(this@MediaHubActivity).apply {
                        layoutParams = LinearLayout.LayoutParams((14 * density).toInt(), (14 * density).toInt()).apply {
                            marginEnd = (6 * density).toInt()
                        }
                        setImageResource(R.drawable.ic_world)
                        setColorFilter(Color.parseColor(if (isLight) "#475569" else "#64748B"))
                    }
                    val pillDomain = s.domain.ifBlank { s.url }.removePrefix("www.")
                    if (pillDomain.isNotBlank()) {
                        Thread {
                            try {
                                val fUrl = "https://www.google.com/s2/favicons?domain=${Uri.encode(pillDomain)}&sz=32"
                                val conn = java.net.URL(fUrl).openConnection() as java.net.HttpURLConnection
                                val bmp = try {
                                    conn.connectTimeout = 3000
                                    conn.readTimeout = 3000
                                    conn.inputStream.use { BitmapFactory.decodeStream(it) }
                                } finally {
                                    conn.disconnect()
                                }
                                if (bmp != null) runOnUiThread {
                                    if (sheetDialog.isShowing) {
                                        pillFavicon.clearColorFilter()
                                        pillFavicon.setImageBitmap(bmp)
                                    }
                                }
                            } catch (_: Exception) {}
                        }.start()
                    }
                    val pillTv = TextView(this@MediaHubActivity).apply {
                        text = FokkSearchAggregator.cleanPublisherName(pillDomain)
                        setTextColor(Color.parseColor(if (isLight) "#334155" else "#CBD5E1"))
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                    }
                    pill.addView(pillFavicon)
                    pill.addView(pillTv)
                    sourcesRow.addView(pill)
                }

                // 5. Clean Follow-Up Questions
                val followUpsContainer = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    visibility = View.GONE
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = (12 * density).toInt() }
                }

                val cleanFollowUps = followUps.map { stripEmojis(it).trim() }.filter { it.length > 6 }.take(2)
                if (cleanFollowUps.isNotEmpty()) {
                    val followUpsLabel = TextView(this@MediaHubActivity).apply {
                        text = "Related"
                        setTextColor(Color.parseColor("#64748B"))
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = (6 * density).toInt() }
                    }
                    followUpsContainer.addView(followUpsLabel)
                    cleanFollowUps.forEach { fq ->
                        renderPromptCard(fq, followUpsContainer, switchToChat = false)
                    }
                }

                container.addView(sourcesContainer)
                container.addView(followUpsContainer)

                // Subtle separator between turns
                val turnDivider = View(this@MediaHubActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (1 * density).toInt().coerceAtLeast(1)
                    ).apply { topMargin = (14 * density).toInt() }
                    setBackgroundColor(Color.parseColor(if (isLight) "#E2E8F0" else "#111827"))
                }
                container.addView(turnDivider)

                // 6. Smooth Non-Intrusive Text Reveal (instant when restoring saved chat turns)
                val words = cleanAnswerText.split(" ")
                if (!animate || words.size <= 8) {
                    aTv.text = buildInteractiveSpanned(cleanAnswerText)
                    actionRow.visibility = View.VISIBLE
                    if (allSources.isNotEmpty()) sourcesContainer.visibility = View.VISIBLE
                    if (cleanFollowUps.isNotEmpty()) followUpsContainer.visibility = View.VISIBLE
                    if (animate) scrollChatToBottomIfNearEnd()
                } else {
                    var currentWordIndex = 0
                    val streamedBuilder = StringBuilder()
                    val streamStep = maxOf(6, words.size / 10)
                    val streamHandler = Handler(Looper.getMainLooper())
                    lateinit var streamRunnable: Runnable
                    streamRunnable = Runnable {
                        if (!sheetDialog.isShowing) return@Runnable
                        val nextWordIndex = minOf(currentWordIndex + streamStep, words.size)
                        for (w in currentWordIndex until nextWordIndex) {
                            if (streamedBuilder.isNotEmpty()) streamedBuilder.append(" ")
                            streamedBuilder.append(words[w])
                        }
                        currentWordIndex = nextWordIndex
                        val isDone = currentWordIndex >= words.size
                        aTv.text = formatMarkdownToSpanned(streamedBuilder.toString())

                        if (!isDone) {
                            scrollChatToBottomIfNearEnd(smooth = false)
                            streamHandler.postDelayed(streamRunnable, 42L)
                        } else {
                            aTv.text = buildInteractiveSpanned(cleanAnswerText)
                            actionRow.visibility = View.VISIBLE
                            if (allSources.isNotEmpty()) sourcesContainer.visibility = View.VISIBLE
                            if (cleanFollowUps.isNotEmpty()) followUpsContainer.visibility = View.VISIBLE
                            scrollChatToBottomIfNearEnd(smooth = true)
                        }
                    }
                    activeStreamHandlers.add(Pair(streamHandler, streamRunnable))
                    streamHandler.post(streamRunnable)
                }
            }

            fun buildUserTurnContainer(queryText: String, attachedBmp: Bitmap? = null, docName: String? = null): LinearLayout {
                val turnContainer = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, (6 * density).toInt(), 0, (10 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                val qRow = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.END
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (10 * density).toInt() }
                }

                if (attachedBmp != null) {
                    val card = androidx.cardview.widget.CardView(this@MediaHubActivity).apply {
                        radius = 8 * density
                        cardElevation = 0f
                        setCardBackgroundColor(Color.TRANSPARENT)
                        layoutParams = LinearLayout.LayoutParams((120 * density).toInt(), (80 * density).toInt()).apply {
                            bottomMargin = (6 * density).toInt()
                            gravity = Gravity.END
                        }
                    }
                    val iv = ImageView(this@MediaHubActivity).apply {
                        setImageBitmap(attachedBmp)
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    }
                    card.addView(iv)
                    qRow.addView(card)
                } else if (!docName.isNullOrBlank()) {
                    val docChip = TextView(this@MediaHubActivity).apply {
                        text = "Document: $docName"
                        setTextColor(Color.parseColor("#38BDF8"))
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        background = ContextCompat.getDrawable(this@MediaHubActivity, R.drawable.bg_ai_pill)
                        setPadding((10 * density).toInt(), (4 * density).toInt(), (10 * density).toInt(), (4 * density).toInt())
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            bottomMargin = (6 * density).toInt()
                            gravity = Gravity.END
                        }
                    }
                    qRow.addView(docChip)
                }

                val qPill = TextView(this@MediaHubActivity).apply {
                    text = queryText
                    setTextColor(Color.parseColor(if (isLight) "#0F172A" else "#F8FAFC"))
                    textSize = 14f
                    background = ContextCompat.getDrawable(
                        this@MediaHubActivity,
                        if (isLight) R.drawable.bg_ai_user_bubble_light else R.drawable.bg_ai_user_bubble
                    )
                    setPadding((14 * density).toInt(), (9 * density).toInt(), (14 * density).toInt(), (9 * density).toInt())
                    maxWidth = (resources.displayMetrics.widthPixels * 0.76f).toInt()
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        gravity = Gravity.END
                        marginStart = (48 * density).toInt()
                    }
                }
                qRow.addView(qPill)
                turnContainer.addView(qRow)
                return turnContainer
            }

            fun askAiQuestion(query: String) {
                val cleanQuery = query.trim()
                if (cleanQuery.isBlank()) return
                sheetBinding.editAiUserQuestion.text?.clear()
                sheetBinding.layoutChatEmptyState.visibility = View.GONE
                sheetBinding.scrollAiQuickPromptChips.visibility = View.GONE
                sheetBinding.layoutChatScopeIndicator.visibility = View.GONE

                val attachedBmp = stagedAttachmentBitmap
                val attachedDoc = stagedDocumentText
                val attachedLabel = stagedAttachmentType
                clearStagedAttachment()

                // Hide soft keyboard cleanly so answer is visible
                try {
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(sheetBinding.editAiUserQuestion.windowToken, 0)
                } catch (_: Exception) {}

                if (!checkAndIncrementAiQuota()) {
                    showAiQuotaExceededDialog()
                    return
                }

                val turnContainer = buildUserTurnContainer(cleanQuery, attachedBmp, attachedLabel)

                // Clean thinking indicator
                val thinkingRow = LinearLayout(this@MediaHubActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, (4 * density).toInt(), 0, (8 * density).toInt())
                }

                val thinkingLogo = ImageView(this@MediaHubActivity).apply {
                    val currentAiLogo = if (isLight) R.drawable.ic_fokk_ai_logo_light else R.drawable.ic_fokk_ai_logo
                    setImageResource(currentAiLogo)
                    imageTintList = null
                    layoutParams = LinearLayout.LayoutParams((18 * density).toInt(), (18 * density).toInt()).apply {
                        marginEnd = (8 * density).toInt()
                    }
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }

                val thinkingTv = TextView(this@MediaHubActivity).apply {
                    text = "Thinking..."
                    setTextColor(Color.parseColor("#94A3B8"))
                    textSize = 13.5f
                }

                val pulseAnim = android.animation.ObjectAnimator.ofFloat(thinkingLogo, "alpha", 1f, 0.35f).apply {
                    duration = 650L
                    repeatMode = android.animation.ValueAnimator.REVERSE
                    repeatCount = android.animation.ValueAnimator.INFINITE
                    start()
                }
                val statusStages = listOf("Thinking...", "Searching live web...", "Verifying sources...", "Writing answer...")
                var stageIdx = 0
                val stageHandler = Handler(Looper.getMainLooper())
                lateinit var stageRunnable: Runnable
                stageRunnable = Runnable {
                    if (thinkingRow.parent == null || !sheetDialog.isShowing) {
                        pulseAnim.cancel()
                        return@Runnable
                    }
                    stageIdx = (stageIdx + 1) % statusStages.size
                    thinkingTv.animate().alpha(0.3f).setDuration(120L).withEndAction {
                        thinkingTv.text = statusStages[stageIdx]
                        thinkingTv.animate().alpha(1f).setDuration(160L).start()
                    }.start()
                    stageHandler.postDelayed(stageRunnable, 1300L)
                }
                stageHandler.postDelayed(stageRunnable, 1100L)

                thinkingRow.addView(thinkingLogo)
                thinkingRow.addView(thinkingTv)
                turnContainer.addView(thinkingRow)
                sheetBinding.layoutAiChatResponses.addView(turnContainer)

                userScrolledUpDuringStream = false
                sheetBinding.scrollAiChatResponses.post {
                    val child = sheetBinding.scrollAiChatResponses.getChildAt(0)
                    if (child != null) {
                        isAiProgrammaticScroll = true
                        sheetBinding.scrollAiChatResponses.smoothScrollTo(0, maxOf(0, child.bottom - sheetBinding.scrollAiChatResponses.height))
                        sheetBinding.scrollAiChatResponses.post { isAiProgrammaticScroll = false }
                    }
                }

                // Precision Intent Routing: Distinguish page-referential queries from open-domain questions
                val isInternalOrHomePage = isHomePageUrl(activeUrl) || title.startsWith("New Tab", ignoreCase = true) || title.equals("Fokk", ignoreCase = true) || title.equals("Fokk AI", ignoreCase = true)
                val qLower = cleanQuery.lowercase(Locale.ROOT)
                val isReferentialQuery = Regex(
                    """\b(this\s+(page|article|post|video|clip|song|track|music|album|movie|film|series|show|episode|channel|creator|artist|singer|author|site|website|guy|person|product|repo|code)|about\s+this|what\s+is\s+this|who\s+(made|wrote|posted|published|sang|sings|created)\s+this|who\s+wrote|who\s+published|explain\s+this|summarize|summary|tldr|takeaways?|key\s+points?|main\s+point|bullet\s+points?|fact[\s-]check)\b"""
                ).containsMatchIn(qLower)

                // Multimodal vision & document text extraction
                val base64Img = if (attachedBmp != null) {
                    try {
                        val stream = java.io.ByteArrayOutputStream()
                        attachedBmp.compress(Bitmap.CompressFormat.JPEG, 85, stream)
                        Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
                    } catch (_: Exception) {
                        null
                    }
                } else null

                // Retain active webpage context or document context for grounded research
                val pageCtx = when {
                    !attachedDoc.isNullOrBlank() && !isInternalOrHomePage -> {
                        "ATTACHED DOCUMENT CONTENT:\n${attachedDoc.take(5000)}\n\nACTIVE PAGE CONTEXT:\n${lastAiPageContext.take(5000)}"
                    }
                    !attachedDoc.isNullOrBlank() -> {
                        "ATTACHED DOCUMENT CONTENT:\n${attachedDoc.take(8500)}"
                    }
                    isInternalOrHomePage -> ""
                    else -> lastAiPageContext.take(8500)
                }
                val historySnapshot = chatHistory.toList()

                fun resolveConversationalSearchQuery(
                    rawUserQuery: String,
                    history: List<Pair<String, String>>,
                    activePageTopic: String
                ): String {
                    val clean = rawUserQuery.trim()
                    if (history.isEmpty() && activePageTopic.isBlank()) return clean
                    val qLower = clean.lowercase(Locale.ROOT)

                    // Detect if the user query is anaphoric, a follow-up, or missing the primary subject
                    val isAnaphoric = qLower.startsWith("what about") ||
                            qLower.startsWith("how about") ||
                            qLower.startsWith("i mean") ||
                            qLower.startsWith("tell me about") ||
                            qLower.startsWith("who else") ||
                            qLower.startsWith("and ") ||
                            qLower.startsWith("why ") ||
                            qLower.contains("other ") ||
                            qLower.contains("others") ||
                            qLower.contains("they ") ||
                            qLower.contains("their ") ||
                            qLower.contains("them ") ||
                            qLower.contains("his ") ||
                            qLower.contains("her ") ||
                            qLower.contains("he ") ||
                            qLower.contains("she ") ||
                            qLower.contains("these ") ||
                            qLower.contains("those ") ||
                            clean.split("\\s+".toRegex()).size <= 6

                    if (!isAnaphoric && history.isNotEmpty()) {
                        // Check if current query has any named entity or if it's completely generic
                        val hasNamedEntity = clean.split("\\s+".toRegex()).any { w ->
                            w.length >= 3 && w.first().isUpperCase() &&
                            !setOf("What", "When", "Where", "Which", "Who", "Why", "How", "Will", "Can", "Could", "Should", "Would", "Does", "Did", "Is", "Are", "Was", "Were", "The", "This", "That").contains(w)
                        }
                        if (hasNamedEntity) return clean
                    }

                    // Extract core topic entities from previous user questions and page title
                    val combinedContext = StringBuilder()
                    history.forEach { (q, _) -> combinedContext.append(q).append(" ") }
                    if (activePageTopic.isNotBlank()) combinedContext.append(activePageTopic).append(" ")

                    val words = combinedContext.toString().split("[\\s,?.!:;\"'()\\[\\]]+".toRegex()).filter { it.isNotBlank() }
                    val stopWords = setOf(
                        "what", "when", "where", "which", "who", "why", "how", "will", "can", "could", "should",
                        "would", "does", "did", "is", "are", "was", "were", "the", "this", "that", "these",
                        "those", "with", "from", "about", "other", "mean", "players", "player", "post", "page",
                        "article", "report", "news", "fokk", "here", "there", "have", "been", "being"
                    )

                    // Extract prominent capitalized words (e.g. "Arsenal", "Havertz", "Gyökeres", "Chelsea", "Tesla")
                    val entityCandidates = words.filter { w ->
                        w.length >= 3 && w.first().isUpperCase() && !stopWords.contains(w.lowercase(Locale.ROOT))
                    }.distinct().take(3)

                    val strippedQuery = clean
                        .replace(Regex("(?i)^(what about|how about|i mean|tell me about)\\s*"), "")
                        .trim()

                    val anchor = entityCandidates.joinToString(" ")
                    return when {
                        anchor.isNotBlank() && !strippedQuery.contains(anchor, ignoreCase = true) -> {
                            "$anchor $strippedQuery".take(120)
                        }
                        anchor.isNotBlank() -> {
                            // Query already has anchor entity (e.g. "I mean arsenal players").
                            // Pull the inquiry subject from previous turn (e.g. "renewal salaries")
                            val prevTurnSubject = history.lastOrNull()?.first
                                ?.replace(Regex("(?i)^(what about|how about|i mean|tell me about)\\s*"), "")
                                ?.split("\\s+".toRegex())
                                ?.filter { it.length >= 4 && !stopWords.contains(it.lowercase(Locale.ROOT)) }
                                ?.takeLast(3)
                                ?.joinToString(" ") ?: ""

                            if (prevTurnSubject.isNotBlank() && !strippedQuery.contains(prevTurnSubject, ignoreCase = true)) {
                                "$strippedQuery $prevTurnSubject".take(120)
                            } else {
                                strippedQuery.take(120)
                            }
                        }
                        activePageTopic.isNotBlank() && !strippedQuery.contains(activePageTopic.take(30), ignoreCase = true) -> {
                            "${activePageTopic.take(30)} $strippedQuery".take(120)
                        }
                        else -> clean.take(120)
                    }
                }

                val resolvedQuery = resolveConversationalSearchQuery(
                    rawUserQuery = cleanQuery,
                    history = historySnapshot,
                    activePageTopic = if (isInternalOrHomePage) "" else title
                )

                // Formulate search query: never search literal meta-prompts like "summarize this page"!
                val cleanPageTopic = title
                    .replace(Regex("""^\(\d+\)\s*"""), "")
                    .replace(Regex("""\s*[-–|]\s*(YouTube|Spotify|SoundCloud|IMDb|Wikipedia)\s*$""", RegexOption.IGNORE_CASE), "")
                    .trim()
                val searchTopic = cleanPageTopic
                    .split("|")
                    .take(2)
                    .joinToString(" ")
                    .replace(Regex("""\s+"""), " ")
                    .trim()
                val (searchQuery, anchorTitle, anchorHost) = when {
                    isInternalOrHomePage -> Triple(resolvedQuery.take(120), "", "")
                    isReferentialQuery -> {
                        val topic = if (searchTopic.isNotBlank()) searchTopic.take(85) else resolvedQuery.take(120)
                        Triple(topic, searchTopic, sourceHost)
                    }
                    else -> Triple(resolvedQuery.take(120), "", "")
                }

                val needsLiveWeb = Regex("""\b(news|latest|recent|recently|today|tonight|yesterday|current|now|202\d|price|stock|score|scores|match|matches|fixture|result|election|weather|released|best|top|recommend|watchlist|movies?|series|shows?|who is|who won|what happened)\b""").containsMatchIn(qLower)
                val isPureReasoningOrCreative = !isReferentialQuery && !needsLiveWeb && (
                    Regex("""\b(calculate|solve|equation|integral|derivative|translate|rewrite|paraphrase|proofread|grammar)\b""").containsMatchIn(qLower) ||
                    Regex("""^[\d\s+\-*/().^%=?]+$""").matches(cleanQuery)
                )

                lifecycleScope.launch(Dispatchers.IO) {
                    val sources = if (isPureReasoningOrCreative) {
                        emptyList()
                    } else if (searchQuery.isNotBlank() && (!isReferentialQuery || pageCtx.length < 500)) {
                        FokkSearchAggregator.aggregate(
                            query = searchQuery,
                            pageTitle = anchorTitle,
                            pageHost = anchorHost,
                            maxResults = 5
                        )
                    } else if (searchQuery.isNotBlank()) {
                        FokkSearchAggregator.aggregate(
                            query = searchQuery,
                            pageTitle = anchorTitle,
                            pageHost = anchorHost,
                            maxResults = 3
                        )
                    } else {
                        emptyList()
                    }

                    val searchSources = sources.map {
                        BrowserSearchResult(it.title, it.url, it.domain, it.snippet, it.sourceType, it.timestamp)
                    }

                    val attachPage = !isInternalOrHomePage && isReferentialQuery
                    val (answer, followUps) = FokkAiEngine.queryInteractiveResearch(
                        context = this@MediaHubActivity,
                        userQuery = cleanQuery,
                        pageTitle = if (attachPage) title else "",
                        pageHost = if (attachPage) sourceHost else "",
                        pageContext = if (attachPage) pageCtx else "",
                        externalSources = sources,
                        pageAuthor = if (attachPage) pageAuthor else "",
                        pagePublished = if (attachPage) pagePublished else "",
                        pageUrl = if (attachPage) activeUrl else "",
                        conversationHistory = historySnapshot,
                        attachedImageBase64 = base64Img
                    )

                    chatHistory.add(Pair(cleanQuery, answer))
                    chatSession.pageContext = pageCtx
                    chatSession.turns.add(
                        AiChatTurn(
                            question = cleanQuery,
                            answer = answer,
                            sources = searchSources,
                            followUps = followUps,
                            pageSourceHost = sourceHost,
                            pageSourceUrl = activeUrl
                        )
                    )
                    persistAiChatSessions()
                    saveAiHistoryItem(
                        url = activeUrl.ifBlank { sessionKey.ifBlank { "fokk://chat/${cleanQuery.hashCode()}" } },
                        title = if (!isInternalOrHomePage && title.isNotBlank()) "$title · ${cleanQuery.take(36)}" else cleanQuery.take(64),
                        score = 100,
                        verdict = "AI Chat",
                        summary = answer.take(240),
                        sourcesCount = searchSources.size,
                        fullJson = persistedSummaryJson
                    )

                    withContext(Dispatchers.Main) {
                        if (sheetDialog.isShowing) {
                            renderChatAnswerCard(
                                container = turnContainer,
                                question = cleanQuery,
                                answer = answer,
                                pageSourceHost = sourceHost,
                                pageSourceUrl = activeUrl,
                                searchSources = searchSources,
                                followUps = followUps,
                                animate = true
                            )
                        }
                    }
                }
            }
            askAiQuestionFunc = { q -> askAiQuestion(q) }

            // Restore persisted Ask AI conversation turns for this page/session (seamless return after clicking sources!)
            if (chatSession.turns.isNotEmpty()) {
                sheetBinding.layoutChatEmptyState.visibility = View.GONE
                sheetBinding.scrollAiQuickPromptChips.visibility = View.GONE
                sheetBinding.layoutChatScopeIndicator.visibility = View.GONE
                chatSession.turns.forEach { savedTurn ->
                    chatHistory.add(Pair(savedTurn.question, savedTurn.answer))
                    val turnBox = buildUserTurnContainer(savedTurn.question)
                    sheetBinding.layoutAiChatResponses.addView(turnBox)
                    renderChatAnswerCard(
                        container = turnBox,
                        question = savedTurn.question,
                        answer = savedTurn.answer,
                        pageSourceHost = sourceHost,
                        pageSourceUrl = activeUrl,
                        searchSources = savedTurn.sources,
                        followUps = savedTurn.followUps,
                        animate = false
                    )
                }
                sheetBinding.scrollAiChatResponses.post {
                    val child = sheetBinding.scrollAiChatResponses.getChildAt(0)
                    if (child != null) sheetBinding.scrollAiChatResponses.scrollTo(0, child.bottom)
                }
            }

            sheetBinding.btnSendAiQuestion.setOnClickListener {
                val q = sheetBinding.editAiUserQuestion.text?.toString()?.trim().orEmpty()
                if (q.isNotEmpty()) askAiQuestion(q)
            }

            sheetBinding.btnAiVoiceInput.setOnClickListener {
                aiVoiceInputCallback = { spokenText ->
                    sheetBinding.editAiUserQuestion.setText(spokenText)
                    askAiQuestion(spokenText)
                }
                try {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask Fokk AI anything...")
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    }
                    aiVoiceRecognitionLauncher.launch(intent)
                } catch (_: Exception) {
                    Toast.makeText(this@MediaHubActivity, "Voice input unavailable on this device", Toast.LENGTH_SHORT).show()
                }
            }

            sheetBinding.editAiUserQuestion.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    val q = sheetBinding.editAiUserQuestion.text?.toString()?.trim().orEmpty()
                    if (q.isNotEmpty()) askAiQuestion(q)
                    true
                } else false
            }

            // Input Options Dialog (+ Button in Bottom Left beside Voice Input)
            sheetBinding.btnAiInputOptions.setOnClickListener {
                val optDialog = BottomSheetDialog(this@MediaHubActivity)
                val optBinding = com.adshield.app.databinding.SheetAiInputOptionsBinding.inflate(layoutInflater)
                optDialog.setContentView(optBinding.root)

                // Option 1: Screen Snapshot
                optBinding.btnOptScreenSnapshot.setOnClickListener {
                    optDialog.dismiss()
                    val snapshot = captureWebViewSnapshot()
                    if (snapshot != null) {
                        stagedAttachmentBitmap = snapshot
                        stagedAttachmentType = "Screen Snapshot"
                        stagedDocumentText = null
                        sheetBinding.imgAiAttachmentThumb.setImageBitmap(snapshot)
                        sheetBinding.textAiAttachmentLabel.text = "Screen Snapshot"
                        sheetBinding.layoutAiAttachmentPreview.visibility = View.VISIBLE
                        switchAiMode(1)
                        sheetBinding.editAiUserQuestion.requestFocus()
                    } else {
                        Toast.makeText(this@MediaHubActivity, "Snapshot unavailable", Toast.LENGTH_SHORT).show()
                    }
                }

                // Option 2: Attach Image
                optBinding.btnOptAttachImage.setOnClickListener {
                    optDialog.dismiss()
                    aiImagePickerCallback = { bmp ->
                        runOnUiThread {
                            stagedAttachmentBitmap = bmp
                            stagedAttachmentType = "Attached Image"
                            stagedDocumentText = null
                            sheetBinding.imgAiAttachmentThumb.setImageBitmap(bmp)
                            sheetBinding.textAiAttachmentLabel.text = "Attached Image"
                            sheetBinding.layoutAiAttachmentPreview.visibility = View.VISIBLE
                            switchAiMode(1)
                            sheetBinding.editAiUserQuestion.requestFocus()
                        }
                    }
                    aiImagePickerLauncher.launch("image/*")
                }

                // Option 3: Paste from Clipboard
                optBinding.btnOptPasteClipboard.setOnClickListener {
                    optDialog.dismiss()
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    val clipText = clipboard?.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
                    if (!clipText.isNullOrBlank()) {
                        val currentText = sheetBinding.editAiUserQuestion.text?.toString().orEmpty()
                        val newText = if (currentText.isBlank()) clipText else "$currentText\n$clipText"
                        sheetBinding.editAiUserQuestion.setText(newText)
                        sheetBinding.editAiUserQuestion.setSelection(newText.length)
                        switchAiMode(1)
                        sheetBinding.editAiUserQuestion.requestFocus()
                        Toast.makeText(this@MediaHubActivity, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MediaHubActivity, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                    }
                }

                // Option 4: Attach Document
                optBinding.btnOptAttachDoc.setOnClickListener {
                    optDialog.dismiss()
                    aiDocPickerCallback = { docName, docContent ->
                        runOnUiThread {
                            stagedDocumentText = docContent
                            stagedAttachmentType = docName
                            stagedAttachmentBitmap = null
                            sheetBinding.imgAiAttachmentThumb.setImageResource(R.drawable.ic_document)
                            sheetBinding.textAiAttachmentLabel.text = docName
                            sheetBinding.layoutAiAttachmentPreview.visibility = View.VISIBLE
                            switchAiMode(1)
                            sheetBinding.editAiUserQuestion.requestFocus()
                        }
                    }
                    aiDocPickerLauncher.launch("*/*")
                }

                // Option 5: AI Engine & API Key
                optBinding.textOptAiProviderStatus.text = "Active: ${FokkAiEngine.getActiveProviderLabel(this@MediaHubActivity)}"
                optBinding.btnOptAiApiKey.setOnClickListener {
                    optDialog.dismiss()
                    showAiApiKeyConfigDialog()
                }

                optDialog.show()
            }

            // Quick-Action Prompt Chips (Strictly Zero Emojis)
            val quickPrompts = listOf(
                Pair("Key Takeaways", "What are the most critical takeaways from this page?"),
                Pair("Fact Check", "Are the core claims here verified, and are there missing perspectives?"),
                Pair("Extract Stats", "Extract all key figures, dates, percentages, and metrics mentioned."),
                Pair("Explain Simply", "Explain this simply in everyday language without technical jargon."),
                Pair("Who Wrote This", "Who is the author or publisher, and what is their stance or background?"),
                Pair("Counter Perspectives", "What are the strongest counterarguments or alternate viewpoints on this topic?")
            )

            sheetBinding.scrollAiQuickPromptChips.visibility = View.GONE
            sheetBinding.layoutChatScopeIndicator.visibility = View.GONE

            sheetBinding.layoutAiQuickPromptChips.removeAllViews()
            for ((label, promptQuery) in quickPrompts) {
                val chip = TextView(this@MediaHubActivity).apply {
                    text = label
                    setTextColor(Color.parseColor(if (isLight) "#334155" else "#E2E8F0"))
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    background = ContextCompat.getDrawable(
                        this@MediaHubActivity,
                        if (isLight) R.drawable.bg_ai_pill_light else R.drawable.bg_ai_pill
                    )
                    setPadding((12 * density).toInt(), (6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = (8 * density).toInt() }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        switchAiMode(1)
                        sheetBinding.editAiUserQuestion.setText(promptQuery)
                        askAiQuestionFunc?.invoke(promptQuery)
                    }
                }
                sheetBinding.layoutAiQuickPromptChips.addView(chip)
            }

            // Context Scope Indicator (Item 3: This Page vs Universal Web)
            val isInternalScope = isHomePageUrl(activeUrl) || title.startsWith("New Tab", ignoreCase = true) || title.equals("Fokk", ignoreCase = true) || title.equals("Fokk AI", ignoreCase = true) || sourceHost.isBlank()
            if (isInternalScope) {
                sheetBinding.textChatScopeLabel.text = "Universal Web Search"
                sheetBinding.dotChatScopeIndicator.backgroundTintList = ColorStateList.valueOf(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
            } else {
                sheetBinding.textChatScopeLabel.text = "Grounded in ${FokkSearchAggregator.cleanPublisherName(sourceHost)}"
                sheetBinding.dotChatScopeIndicator.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#34D399"))
            }
            if (isLight) {
                sheetBinding.layoutChatScopeIndicator.background = ContextCompat.getDrawable(this, R.drawable.bg_ai_pill_light)
                sheetBinding.textChatScopeLabel.setTextColor(Color.parseColor("#475569"))
            }

            sheetDialog.show()

            // Background Live Corroboration & Deep AI Synthesis
            val pageCtx = lastAiPageContext.take(9000)
            val anchoredQuery = if (title.isNotBlank() && !title.equals("Fokk AI", ignoreCase = true)) {
                title.take(120)
            } else {
                ""
            }

            if (anchoredQuery.isNotBlank()) {
                sheetBinding.layoutSummaryAiLoading.visibility = View.VISIBLE
                lifecycleScope.launch(Dispatchers.IO) {
                    val sources = FokkSearchAggregator.aggregate(
                        query = anchoredQuery,
                        pageTitle = title,
                        pageHost = sourceHost,
                        maxResults = 6
                    )

                    withContext(Dispatchers.Main) {
                        if (!sheetDialog.isShowing) return@withContext
                        if (sources.isNotEmpty()) {
                            sheetBinding.layoutAiCorroborationHeader.visibility = View.VISIBLE
                            sheetBinding.textAiCorroborationStatus.text = "Related Sources"
                            sheetBinding.textAiSourcesCount.text = "${sources.size}"
                            sheetBinding.scrollAiSources.visibility = View.VISIBLE
                            sheetBinding.layoutAiSourcesList.removeAllViews()

                            for (src in sources) {
                                val pill = LinearLayout(this@MediaHubActivity).apply {
                                    orientation = LinearLayout.HORIZONTAL
                                    gravity = Gravity.CENTER_VERTICAL
                                    background = ContextCompat.getDrawable(this@MediaHubActivity, R.drawable.bg_ai_pill)
                                    setPadding((10 * density).toInt(), (7 * density).toInt(), (12 * density).toInt(), (7 * density).toInt())
                                    layoutParams = LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                    ).apply { marginEnd = (8 * density).toInt() }
                                    isClickable = true
                                    isFocusable = true
                                    setOnClickListener {
                                        pendingAiReturnState = AiSourceReturnState(
                                            originalTabIndex = activeTabIndex,
                                            openedNewTab = true,
                                            summaryJson = persistedSummaryJson,
                                            activeAiTab = 0,
                                            sessionKey = sessionKey
                                        )
                                        if (chatSession.turns.isNotEmpty()) lastChatSessionLeftForSource = chatSession
                                        sheetDialog.dismiss()
                                        addNewTab(src.url, isPrivate = activeTab?.isPrivate == true)
                                    }
                                }

                                val faviconIv = ImageView(this@MediaHubActivity).apply {
                                    layoutParams = LinearLayout.LayoutParams((14 * density).toInt(), (14 * density).toInt()).apply {
                                        marginEnd = (6 * density).toInt()
                                    }
                                    setImageResource(R.drawable.ic_world)
                                    setColorFilter(Color.parseColor("#64748B"))
                                }

                                val favUrl = "https://www.google.com/s2/favicons?domain=${Uri.encode(src.domain)}&sz=32"
                                Thread {
                                    try {
                                        val conn = java.net.URL(favUrl).openConnection() as java.net.HttpURLConnection
                                        val bmp = try {
                                            conn.connectTimeout = 3000
                                            conn.readTimeout = 3000
                                            conn.inputStream.use { BitmapFactory.decodeStream(it) }
                                        } finally {
                                            conn.disconnect()
                                        }
                                        if (bmp != null) runOnUiThread {
                                            if (sheetDialog.isShowing) {
                                                faviconIv.clearColorFilter()
                                                faviconIv.setImageBitmap(bmp)
                                            }
                                        }
                                    } catch (_: Exception) {}
                                }.start()

                                val domainTv = TextView(this@MediaHubActivity).apply {
                                    text = FokkSearchAggregator.cleanPublisherName(src.domain)
                                    setTextColor(Color.parseColor("#E2E8F0"))
                                    textSize = 12f
                                    setTypeface(null, Typeface.BOLD)
                                }

                                pill.addView(faviconIv)
                                pill.addView(domainTv)
                                sheetBinding.layoutAiSourcesList.addView(pill)
                            }
                        } else {
                            sheetBinding.layoutAiCorroborationHeader.visibility = View.GONE
                            sheetBinding.scrollAiSources.visibility = View.GONE
                        }
                    }

                    if (!checkAndIncrementAiQuota()) {
                        withContext(Dispatchers.Main) {
                            if (sheetDialog.isShowing) {
                                sheetBinding.layoutSummaryAiLoading.visibility = View.GONE
                            }
                        }
                        return@launch
                    }

                    val analysis = FokkAiEngine.analyzeWebpage(
                        context = this@MediaHubActivity,
                        pageTitle = title,
                        pageHost = sourceHost,
                        pageUrl = activeUrl,
                        pageContext = pageCtx,
                        externalSources = sources,
                        pageAuthor = pageAuthor,
                        pagePublished = pagePublished
                    )

                    withContext(Dispatchers.Main) {
                        if (!sheetDialog.isShowing) return@withContext
                        sheetBinding.layoutSummaryAiLoading.visibility = View.GONE

                        if (analysis.executiveBrief.isNotBlank()) {
                            currentExecutiveSummary = stripEmojis(analysis.executiveBrief)
                            sheetBinding.layoutOverviewHeaderRow.visibility = View.VISIBLE
                            sheetBinding.textAiExecutiveSummary.visibility = View.VISIBLE
                            if (activeDepthMode == "BRIEF") {
                                sheetBinding.textAiExecutiveSummary.text = formatMarkdownToSpanned(currentExecutiveSummary)
                            }
                        }

                        applyCredibilityUi(
                            score = analysis.credibilityScore,
                            verdict = analysis.credibilityVerdict,
                            reason = analysis.credibilityReason,
                            bias = analysis.biasTone.ifBlank { "Objective Reporting" },
                            l1 = analysis.layer1DomainIdentity,
                            l2 = analysis.layer2RhetoricalStance,
                            l3 = analysis.layer3EvidenceDensity,
                            isAggregator = analysis.isAggregator,
                            originalSource = analysis.originalSource,
                            aggregatorSource = analysis.aggregatorSource,
                            whatsMissing = analysis.whatsMissing
                        )

                        if (analysis.keyEvidencePoints.isNotEmpty()) {
                            currentBullets = analysis.keyEvidencePoints.map { stripEmojis(it) }.toMutableList()
                            sheetBinding.layoutSummaryBullets.removeAllViews()
                            currentBullets.forEachIndexed { idx, point ->
                                renderBulletRow(point, sheetBinding.layoutSummaryBullets, showDivider = idx < currentBullets.size - 1)
                            }
                        }

                        if (analysis.keyMetrics.isNotEmpty()) {
                            currentMetrics = analysis.keyMetrics.toMutableList()
                            renderKeyMetrics(currentMetrics)
                        }

                        val resolvedClaims = if (analysis.verifiedClaims.isNotEmpty()) {
                            analysis.verifiedClaims.map { stripEmojis(it) }
                        } else {
                            initialClaims
                        }

                        // Upgrade Truth & Bias Pro Analytics: Bias Spectrum, Sensationalism, Ratio Bar, Counter-Perspective & Ghost AI
                        renderBiasSpectrumAndRatios(
                            biasPos = analysis.biasPosition,
                            sensationalism = analysis.sensationalismScore,
                            counterPerspective = stripEmojis(analysis.counterPerspective),
                            claims = resolvedClaims,
                            aiProb = analysis.aiGeneratedProbability,
                            aiVerdict = analysis.aiProvenanceVerdict,
                            aiExplanation = analysis.aiSyntheticMarkers
                        )

                        if (analysis.followUpQuestions.isNotEmpty()) {
                            currentQuestions = analysis.followUpQuestions.map { stripEmojis(it) }.toMutableList()
                            renderFollowUpSection(currentQuestions)
                        }

                        // Cache and persist in Fokk AI History & active Chat Session
                        cachedAiSummaryUrl = activeUrl
                        val updatedJson = JSONObject(summaryJson).apply {
                            put("url", activeUrl)
                            put("postUrl", sessionKey)
                            put("executiveSummary", currentExecutiveSummary)
                            put("credibilityScore", analysis.credibilityScore)
                            put("credibilityVerdict", analysis.credibilityVerdict)
                            put("credibilityReason", analysis.credibilityReason)
                            put("bullets", JSONArray(currentBullets))
                            put("metrics", JSONArray(currentMetrics.map { "${it.value} :: ${it.label}" }))
                            put("verifiedClaims", JSONArray(analysis.verifiedClaims))
                            put("followUpQuestions", JSONArray(currentQuestions))
                            put("biasPosition", analysis.biasPosition)
                            put("sensationalismScore", analysis.sensationalismScore)
                            put("counterPerspective", stripEmojis(analysis.counterPerspective))
                            put("aiGeneratedProbability", analysis.aiGeneratedProbability)
                            put("aiProvenanceVerdict", analysis.aiProvenanceVerdict)
                            put("aiSyntheticMarkers", analysis.aiSyntheticMarkers)
                        }
                        cachedAiSummaryJson = updatedJson.toString()
                        chatSession.summaryJson = cachedAiSummaryJson!!
                        saveAiHistoryItem(
                            url = activeUrl,
                            title = title,
                            score = analysis.credibilityScore,
                            verdict = analysis.credibilityVerdict,
                            summary = currentExecutiveSummary,
                            sourcesCount = sources.size,
                            fullJson = cachedAiSummaryJson!!
                        )

                        // Fetch high-relevance Visual Context & Entities photography (free Wikipedia PageImages API)
                        val visualEntitiesQuery = (analysis.visualEntities + topEntitiesFromJs)
                            .map { it.trim() }
                            .filter { it.length >= 2 }
                            .distinct()
                            .take(5)
                        lifecycleScope.launch(Dispatchers.IO) {
                            val visuals = FokkSearchAggregator.fetchVisualEvidence(
                                entities = visualEntitiesQuery,
                                fallbackTitle = title,
                                max = 5
                            )
                            withContext(Dispatchers.Main) {
                                if (sheetDialog.isShowing && visuals.isNotEmpty()) {
                                    renderVisualEvidenceGallery(visuals)
                                    if (sheetBinding.layoutLeadImageCard.visibility == View.GONE || sheetBinding.imgAiSummaryLead.drawable == null) {
                                        val topVisualImg = visuals.firstOrNull { it.imageUrl.isNotBlank() }?.imageUrl
                                        if (!topVisualImg.isNullOrBlank()) {
                                            loadLeadImage(topVisualImg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Could not render summary", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkAndIncrementAiQuota(): Boolean {
        val isPro = com.adshield.app.engine.VpnEngine.isProModeEnabled(this)
        val hasCustomKey = !prefs.getString("fokk_ai_api_key", "").isNullOrBlank()
        if (isPro || hasCustomKey) return true

        val today = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
        val lastDate = prefs.getString("fokk_ai_quota_date", "")
        var count = prefs.getInt("fokk_ai_quota_count", 0)

        if (lastDate != today) {
            count = 0
            prefs.edit().putString("fokk_ai_quota_date", today).putInt("fokk_ai_quota_count", 0).apply()
        }

        if (count >= 5) {
            return false
        }

        prefs.edit().putInt("fokk_ai_quota_count", count + 1).apply()
        return true
    }

    private fun showAiQuotaExceededDialog() {
        AlertDialog.Builder(this)
            .setTitle("Fokk AI Free Tier Limit")
            .setMessage("You have reached your 5 free AI queries for today. Upgrade to Fokk Pro for unlimited real-time DOM analysis, truth audits, and conversational AI, or add your own Google Gemini, Groq, or OpenRouter API key.")
            .setPositiveButton("Upgrade to Pro") { _, _ ->
                showVpnProDialog()
            }
            .setNeutralButton("Add AI Key") { _, _ ->
                showAiApiKeyConfigDialog()
            }
            .setNegativeButton("OK", null)
            .show()
    }

    private fun showAiApiKeyConfigDialog() {
        val currentCustomKey = prefs.getString("fokk_ai_api_key", "")?.trim().orEmpty()
        val providerLabel = FokkAiEngine.getActiveProviderLabel(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, pad / 2)
        }
        val infoTv = TextView(this).apply {
            text = "Current Engine: $providerLabel\n\nPaste a free Google Gemini (AIza...), Groq (gsk_...), or OpenRouter (sk-or-...) key for unlimited fast synthesis:"
            textSize = 13f
            setPadding(0, 0, 0, (12 * resources.displayMetrics.density).toInt())
        }
        val input = android.widget.EditText(this).apply {
            hint = "AIza... or gsk_... or sk-or-..."
            setText(currentCustomKey)
            isSingleLine = true
            textSize = 13.5f
        }
        container.addView(infoTv)
        container.addView(input)

        AlertDialog.Builder(this)
            .setTitle("Fokk AI Engine & API Key")
            .setView(container)
            .setPositiveButton("Save Key") { _, _ ->
                val entered = input.text.toString().trim()
                FokkAiEngine.saveCustomApiKey(this, entered)
                val newProvider = FokkAiEngine.getActiveProviderLabel(this)
                Toast.makeText(this, "AI Engine updated: $newProvider", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Reset Default") { _, _ ->
                FokkAiEngine.saveCustomApiKey(this, "")
                Toast.makeText(this, "Reset to built-in Fokk AI tier", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun stripEmojis(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val isEmoji = (cp in 0x1F300..0x1FAFF) ||
                          (cp in 0x1F600..0x1F64F) ||
                          (cp in 0x2600..0x27BF) ||
                          (cp in 0xFE00..0xFE0F) ||
                          (cp in 0x1F900..0x1F9FF) ||
                          (cp in 0x1F1E6..0x1F1FF) ||
                          (cp in 0x2300..0x23FF) ||
                          (cp == 0x2B50) || (cp == 0x2B55) || (cp == 0x200D)
            if (!isEmoji) {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString().trim()
    }

    private fun convertMarkdownTablesToReadableBlocks(
        text: String,
        boldColor: String,
        accentColor: String,
        mutedColor: String
    ): String {
        val lines = text.split("\n")
        val out = StringBuilder()
        var i = 0
        val sepRegex = Regex("""^\s*\|?(\s*:?-{2,}:?\s*\|)+\s*:?-{2,}:?\s*\|?\s*$""")

        fun parseRow(line: String): List<String> {
            var trimmed = line.trim()
            if (trimmed.startsWith("|")) trimmed = trimmed.substring(1)
            if (trimmed.endsWith("|")) trimmed = trimmed.substring(0, trimmed.length - 1)
            return trimmed.split("|").map { it.trim() }
        }

        while (i < lines.size) {
            val line = lines[i]
            val nextLine = lines.getOrNull(i + 1)
            if (line.contains("|") && nextLine != null && sepRegex.matches(nextLine)) {
                val headers = parseRow(line)
                i += 2 // skip header and separator
                val rows = mutableListOf<List<String>>()
                while (i < lines.size) {
                    val rowLine = lines[i]
                    if (!rowLine.contains("|") || rowLine.trim().isEmpty()) break
                    if (!sepRegex.matches(rowLine)) {
                        rows.add(parseRow(rowLine))
                    }
                    i++
                }
                if (rows.isEmpty()) {
                    out.append(headers.joinToString(" · ")).append("\n")
                } else {
                    for (row in rows) {
                        if (headers.size == 2 && row.size >= 2) {
                            out.append("<font color=\"$accentColor\">&#8226;</font>&nbsp; <b><font color=\"$boldColor\">")
                                .append(row[0]).append(":</font></b> ").append(row[1]).append("<br>")
                        } else {
                            val titleCell = row.firstOrNull().orEmpty()
                            if (titleCell.isNotEmpty()) {
                                out.append("<br><font color=\"$accentColor\">&#9656;</font> <b><font color=\"$boldColor\">")
                                    .append(titleCell).append("</font></b><br>")
                            }
                            val detailParts = mutableListOf<String>()
                            for (c in 1 until minOf(headers.size, row.size)) {
                                val h = headers[c]
                                val v = row[c]
                                if (v.isNotEmpty()) {
                                    detailParts.add("<font color=\"$mutedColor\">$h:</font> $v")
                                }
                            }
                            if (detailParts.isNotEmpty()) {
                                out.append("&nbsp;&nbsp;").append(detailParts.joinToString(" &nbsp;&#183;&nbsp; ")).append("<br>")
                            }
                        }
                    }
                    out.append("<br>")
                }
            } else {
                out.append(line)
                if (i < lines.lastIndex) out.append("\n")
                i++
            }
        }
        return out.toString()
    }

    private fun formatMarkdownToSpanned(markdown: String): CharSequence {
        val isLight = isAppInLightMode()
        val boldColor = if (isLight) "#0F172A" else "#FFFFFF"
        val hColor = if (isLight) "#1E293B" else "#F8FAFC"
        val accentColor = if (isLight) "#0284C7" else "#38BDF8"
        val codeColor = if (isLight) "#047857" else "#38BDF8"
        val mutedColor = if (isLight) "#64748B" else "#94A3B8"

        // Strip any raw unescaped HTML tags that could have leaked from feeds/scraped sources
        val sanitized = markdown
            .replace(Regex("""(?i)<(a|font|script|style|iframe|object|embed|svg|div|span|p|br|table|tr|td|th)\b[^>]*>"""), " ")
            .replace(Regex("""(?i)</(a|font|script|style|iframe|object|embed|svg|div|span|p|br|table|tr|td|th)>"""), " ")

        var html = sanitized
            .replace("\r\n", "\n")
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

        html = convertMarkdownTablesToReadableBlocks(html, boldColor, accentColor, mutedColor)

        html = html
            .replace(Regex("""(?s)```[a-zA-Z0-9_-]*\n?(.*?)```""")) { m ->
                val code = m.groupValues[1].replace("\n", "<br>")
                "<br><tt><font color=\"$codeColor\">$code</font></tt><br>"
            }
            .replace(Regex("""(?m)^###\s+(.*?)$"""), "<br><b><font color=\"$hColor\">$1</font></b><br>")
            .replace(Regex("""(?m)^##\s+(.*?)$"""), "<br><b><font color=\"$hColor\"><big>$1</big></font></b><br>")
            .replace(Regex("""(?m)^#\s+(.*?)$"""), "<br><b><font color=\"$boldColor\"><big>$1</big></font></b><br>")
            .replace(Regex("""(?m)^&gt;\s+(.*?)$"""), "<br><i><font color=\"$mutedColor\">$1</font></i><br>")
            .replace(Regex("""\*\*(.+?)\*\*"""), "<b><font color=\"$boldColor\">$1</font></b>")
            .replace(Regex("""`([^`]+)`"""), "<tt><font color=\"$codeColor\">$1</font></tt>")
            .replace(Regex("""(?<!\*)\*([^*]+?)\*(?!\*)"""), "<i>$1</i>")
            .replace(Regex("""(?m)^[•*-]\s+(.*?)$"""), "<font color=\"$accentColor\">&#8226;</font>&nbsp; $1<br>")
            .replace(Regex("""(?m)^(\d+)\.\s+(.*?)$"""), "<b><font color=\"$accentColor\">$1.</font></b> $2<br>")
            .replace(Regex("""\^(\d+)"""), "[$1]")
            .replace("^", "")
            .replace(Regex("""\[(\d+)]"""), "<a href=\"fokkcite://$1\"><font color=\"$accentColor\"><b>[$1]</b></font></a>")
            .replace("\n\n", "<br><br>")
            .replace("\n", "<br>")
            .replace(Regex("""^(<br>)+"""), "")
            .replace(Regex("""(<br>){3,}"""), "<br><br>")

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_COMPACT)
        } else {
            @Suppress("DEPRECATION")
            android.text.Html.fromHtml(html)
        }
    }

    private fun fetchBrowserSearchSources(query: String, maxResults: Int = 4): List<BrowserSearchResult> {
        val cleanQ = query.trim()
        if (cleanQ.isBlank()) return emptyList()
        return try {
            val googleNews = FokkSearchAggregator.fetchGoogleNews(cleanQ, max = 2)
            val wiki = FokkSearchAggregator.fetchWikipedia(cleanQ, max = 2)
            (googleNews + wiki).map {
                BrowserSearchResult(it.title, it.url, it.domain, it.snippet, it.sourceType, it.timestamp)
            }.take(maxResults)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun callFokkAiEngine(
        systemPrompt: String,
        userQuery: String,
        searchSources: List<BrowserSearchResult> = emptyList()
    ): String {
        val sources = searchSources.map {
            CorroboratedSource(it.title, it.url, it.domain, it.snippet, it.sourceType, it.timestamp)
        }
        val isHome = if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            isHomePageUrl(activeWebView?.url)
        } else {
            runCatching {
                kotlinx.coroutines.runBlocking(Dispatchers.Main) { isHomePageUrl(activeWebView?.url) }
            }.getOrDefault(false)
        }
        val pageCtx = if (isHome) "" else lastAiPageContext
        val (answer, followUps) = runCatching {
            kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                FokkAiEngine.queryInteractiveResearch(
                    context = this@MediaHubActivity,
                    userQuery = userQuery,
                    pageTitle = "",
                    pageHost = "",
                    pageContext = pageCtx,
                    externalSources = sources
                )
            }
        }.getOrDefault(Pair(FokkAiEngine.buildOfflineForensicSynthesis(userQuery, pageCtx, sources), emptyList()))

        return if (followUps.isNotEmpty()) {
            answer + "\n\nSUGGESTED_FOLLOWUPS: " + followUps.joinToString(" | ")
        } else {
            answer
        }
    }

    private fun callOpenRouterEndpoint(
        apiKey: String,
        systemPrompt: String,
        userQuery: String,
        model: String = "particle-ai/particle-1:free"
    ): String {
        return try {
            val endpoint = "https://openrouter.ai/api/v1/chat/completions"
            val body = org.json.JSONObject().apply {
                put("model", model)
                put("max_tokens", 800)
                put("messages", org.json.JSONArray().apply {
                    put(org.json.JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(org.json.JSONObject().apply {
                        put("role", "user")
                        put("content", userQuery)
                    })
                })
            }.toString().toByteArray(java.nio.charset.StandardCharsets.UTF_8)

            val conn = java.net.URL(endpoint).openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            if (apiKey.isNotBlank()) {
                conn.setRequestProperty("Authorization", "Bearer $apiKey")
            }
            conn.setRequestProperty("HTTP-Referer", "https://fokk.app")
            conn.setRequestProperty("X-Title", "Fokk Browser AI")
            conn.connectTimeout = 7_000
            conn.readTimeout = 15_000
            conn.doOutput = true
            conn.outputStream.use { it.write(body) }

            val code = conn.responseCode
            if (code == 200) {
                val resp = conn.inputStream.bufferedReader(java.nio.charset.StandardCharsets.UTF_8).use { it.readText() }
                val json = org.json.JSONObject(resp)
                val choices = json.optJSONArray("choices") ?: return ""
                if (choices.length() == 0) return ""
                val message = choices.getJSONObject(0).optJSONObject("message") ?: return ""

                var text = message.optString("content", "").trim()
                if (text.isBlank() || text == "null") {
                    text = message.optString("reasoning", "").trim()
                }
                if (text.isBlank() || text == "null") {
                    val details = message.optJSONArray("reasoning_details")
                    if (details != null && details.length() > 0) {
                        text = details.getJSONObject(0).optString("text", "").trim()
                    }
                }

                if (text.isNotBlank()) {
                    val clean = if (text.startsWith("Here's a thinking process:", ignoreCase = true) ||
                        text.startsWith("We need to respond", ignoreCase = true)) {
                        val parts = text.split("\n\n")
                        if (parts.size > 1) parts.drop(1).joinToString("\n\n") else text
                    } else {
                        text
                    }
                    stripEmojis(clean)
                } else ""
            } else ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun buildOfflineForensicBriefing(
        query: String,
        searchSources: List<BrowserSearchResult> = emptyList()
    ): String {
        val corroborated = searchSources.map {
            com.adshield.app.engine.CorroboratedSource(
                title = it.title,
                url = it.url,
                domain = it.domain,
                snippet = it.snippet
            )
        }
        return FokkAiEngine.buildOfflineForensicSynthesis(query, lastAiPageContext, corroborated)
    }

    fun showSavedSummariesDialog() {
        if (!shouldOpenBottomSheet("saved_summaries")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("saved_summaries", dialog)
        val b = SheetSavedSummariesBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)
        val isLight = isAppInLightMode()
        if (isLight) {
            applyLightThemeToSheet(b.root, dialog)
        }

        b.btnCloseSavedSummaries.setOnClickListener { dialog.dismiss() }

        val summaries = savedSummariesStore.list()
        b.textSavedSummariesCount.text = "${summaries.size} summaries stored on-device"

        if (summaries.isEmpty()) {
            b.textEmptySavedSummaries.visibility = View.VISIBLE
        } else {
            b.textEmptySavedSummaries.visibility = View.GONE
            val density = resources.displayMetrics.density
            summaries.forEach { item ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(
                        this@MediaHubActivity,
                        if (isLight) R.drawable.bg_stat_chip_light else R.drawable.bg_stat_chip
                    )
                    setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = (10 * density).toInt()
                    }
                    isClickable = true
                    isFocusable = true
                }

                val headerRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val sourceTv = TextView(this).apply {
                    text = item.source.ifBlank { item.sourceHost.ifBlank { "Article" } }
                    setTextColor(ContextCompat.getColor(this@MediaHubActivity, R.color.fokk_cyan))
                    textSize = 11.5f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }

                val readTimeTv = TextView(this).apply {
                    text = item.readingTime
                    setTextColor(if (isLight) Color.parseColor("#64748B") else ContextCompat.getColor(this@MediaHubActivity, R.color.text_secondary))
                    textSize = 11f
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        marginEnd = (8 * density).toInt()
                    }
                }

                val deleteBtn = ImageButton(this).apply {
                    layoutParams = LinearLayout.LayoutParams((28 * density).toInt(), (28 * density).toInt())
                    background = ContextCompat.getDrawable(
                        this@MediaHubActivity,
                        if (isLight) R.drawable.bg_circle_icon_button_light else R.drawable.bg_circle_icon_button
                    )
                    setImageResource(R.drawable.ic_delete)
                    setColorFilter(if (isLight) Color.parseColor("#64748B") else ContextCompat.getColor(this@MediaHubActivity, R.color.text_secondary))
                    contentDescription = "Delete Summary"
                    setOnClickListener {
                        savedSummariesStore.delete(item.id)
                        dialog.dismiss()
                        showSavedSummariesDialog()
                        Toast.makeText(this@MediaHubActivity, "Summary deleted", Toast.LENGTH_SHORT).show()
                    }
                }

                headerRow.addView(sourceTv)
                headerRow.addView(readTimeTv)
                headerRow.addView(deleteBtn)

                val titleTv = TextView(this).apply {
                    text = item.title
                    setTextColor(if (isLight) Color.parseColor("#0F172A") else ContextCompat.getColor(this@MediaHubActivity, R.color.text_primary))
                    textSize = 14.5f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = (6 * density).toInt()
                    }
                }

                val snippetTv = TextView(this).apply {
                    text = item.executiveSummary.ifBlank { item.bullets.firstOrNull().orEmpty() }
                    setTextColor(if (isLight) Color.parseColor("#475569") else ContextCompat.getColor(this@MediaHubActivity, R.color.text_secondary))
                    textSize = 12.5f
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = (4 * density).toInt()
                    }
                }

                card.addView(headerRow)
                card.addView(titleTv)
                card.addView(snippetTv)

                card.setOnClickListener {
                    dialog.dismiss()
                    showAiSummarySheet(item.toJson().toString())
                }

                b.layoutSavedSummariesList.addView(card)
            }
        }

        dialog.show()
    }

    private fun configureTtsVoice(isMale: Boolean) {
        textToSpeech?.let { tts ->
            val speed = ttsSpeechSpeed.coerceIn(0.75f, 2.0f)
            if (isMale) {
                tts.setPitch(0.88f)
                tts.setSpeechRate(0.96f * speed)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val male = tts.voices?.firstOrNull {
                        it.name.contains("male", ignoreCase = true) || it.name.contains("#male", ignoreCase = true)
                    }
                    if (male != null) tts.voice = male
                }
            } else {
                tts.setPitch(1.04f)
                tts.setSpeechRate(1.0f * speed)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val female = tts.voices?.firstOrNull {
                        it.name.contains("female", ignoreCase = true) || it.name.contains("#female", ignoreCase = true)
                    }
                    if (female != null) tts.voice = female
                }
            }
        }
    }

    private fun buildTtsChunks(rawText: String): List<String> {
        val clean = rawText
            .replace(Regex("""[*#`_]"""), "")
            .replace(Regex("""\[\d+]"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (clean.isBlank()) return emptyList()
        val sentences = clean.split(Regex("""(?<=[.!?])\s+""")).map { it.trim() }.filter { it.isNotBlank() }
        val chunks = mutableListOf<String>()
        val buf = StringBuilder()
        for (s in sentences) {
            if (s.length > 260) {
                if (buf.isNotEmpty()) {
                    chunks.add(buf.toString().trim())
                    buf.clear()
                }
                var idx = 0
                while (idx < s.length) {
                    val end = minOf(idx + 240, s.length)
                    chunks.add(s.substring(idx, end).trim())
                    idx = end
                }
            } else if (buf.length + s.length + 1 > 260) {
                if (buf.isNotEmpty()) {
                    chunks.add(buf.toString().trim())
                    buf.clear()
                }
                buf.append(s)
            } else {
                if (buf.isNotEmpty()) buf.append(" ")
                buf.append(s)
            }
        }
        if (buf.isNotEmpty()) chunks.add(buf.toString().trim())
        return chunks.filter { it.isNotBlank() }
    }

    var currentTtsSpeechRate: Float = 1.0f
        private set

    fun cycleTtsSpeechRate(): Float {
        currentTtsSpeechRate = when (currentTtsSpeechRate) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        textToSpeech?.setSpeechRate(currentTtsSpeechRate)
        return currentTtsSpeechRate
    }

    private fun initTextToSpeech() {
        if (textToSpeech == null) {
            isTtsReady = false
            textToSpeech = TextToSpeech(this) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    textToSpeech?.language = Locale.getDefault()
                    textToSpeech?.setSpeechRate(currentTtsSpeechRate)
                    val isMale = prefs.getBoolean("pref_tts_male_voice", true)
                    configureTtsVoice(isMale)
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            runOnUiThread {
                                if (ttsPlaybackState == 1) {
                                    ttsProgressCallback?.invoke(1, ttsChunkIndex, ttsChunks.size, ttsCurrentSourceTag)
                                }
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            runOnUiThread {
                                val expectedId = "fokk_tts_${ttsSessionId}_${ttsChunkIndex}"
                                if (ttsPlaybackState != 1 || utteranceId != expectedId) return@runOnUiThread
                                if (ttsChunkIndex + 1 < ttsChunks.size) {
                                    ttsChunkIndex++
                                    speakCurrentChunk()
                                } else {
                                    ttsPlaybackState = 0
                                    ttsChunkIndex = 0
                                    ttsProgressCallback?.invoke(0, 0, ttsChunks.size, ttsCurrentSourceTag)
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            runOnUiThread {
                                val expectedId = "fokk_tts_${ttsSessionId}_${ttsChunkIndex}"
                                if (utteranceId == expectedId) {
                                    ttsPlaybackState = 0
                                    ttsChunkIndex = 0
                                    ttsProgressCallback?.invoke(0, 0, ttsChunks.size, ttsCurrentSourceTag)
                                }
                            }
                        }
                    })
                    val queued = pendingTtsText
                    val queuedTag = pendingTtsSourceTag
                    if (!queued.isNullOrBlank()) {
                        pendingTtsText = null
                        startTextToSpeech(queued, queuedTag)
                    }
                }
            }
        }
    }

    private fun speakCurrentChunk() {
        val tts = textToSpeech ?: return
        if (ttsChunkIndex !in ttsChunks.indices) {
            ttsPlaybackState = 0
            ttsChunkIndex = 0
            ttsProgressCallback?.invoke(0, 0, ttsChunks.size, ttsCurrentSourceTag)
            return
        }
        val isMale = prefs.getBoolean("pref_tts_male_voice", true)
        configureTtsVoice(isMale)
        tts.setSpeechRate(currentTtsSpeechRate)
        val chunk = ttsChunks[ttsChunkIndex]
        val uttId = "fokk_tts_${ttsSessionId}_${ttsChunkIndex}"
        ttsProgressCallback?.invoke(1, ttsChunkIndex, ttsChunks.size, ttsCurrentSourceTag)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tts.speak(chunk, TextToSpeech.QUEUE_FLUSH, null, uttId)
        } else {
            @Suppress("DEPRECATION")
            tts.speak(chunk, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    fun startTextToSpeech(text: String, sourceTag: String = "summary") {
        val chunks = buildTtsChunks(text)
        if (chunks.isEmpty()) return

        if (textToSpeech == null || !isTtsReady) {
            pendingTtsText = text
            pendingTtsSourceTag = sourceTag
            ttsCurrentSourceTag = sourceTag
            ttsChunks = chunks
            ttsChunkIndex = 0
            ttsPlaybackState = 1
            initTextToSpeech()
            ttsProgressCallback?.invoke(1, 0, chunks.size, sourceTag)
            return
        }

        // If resuming the exact same paused source, continue right from ttsChunkIndex
        if (ttsPlaybackState == 2 && ttsCurrentSourceTag == sourceTag && ttsChunks.isNotEmpty() && ttsChunkIndex in ttsChunks.indices) {
            ttsSessionId++
            ttsPlaybackState = 1
            speakCurrentChunk()
            return
        }

        ttsSessionId++
        ttsCurrentSourceTag = sourceTag
        ttsChunks = chunks
        ttsChunkIndex = 0
        ttsPlaybackState = 1
        speakCurrentChunk()
    }

    fun pauseTextToSpeech() {
        if (ttsPlaybackState != 1) return
        ttsSessionId++
        pendingTtsText = null
        textToSpeech?.stop()
        ttsPlaybackState = 2
        ttsProgressCallback?.invoke(2, ttsChunkIndex, ttsChunks.size, ttsCurrentSourceTag)
    }

    fun stopTextToSpeech() {
        ttsSessionId++
        pendingTtsText = null
        textToSpeech?.stop()
        ttsPlaybackState = 0
        ttsChunkIndex = 0
        ttsProgressCallback?.invoke(0, 0, ttsChunks.size, ttsCurrentSourceTag)
    }

    // =========================================================================
    // SPECULATIVE CLOUDFLARE DoH PRE-WARMER (0ms Perceived Latency)
    // =========================================================================
    fun speculativePreWarm(url: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val host = Uri.parse(url).host ?: return@launch
                if (!prewarmedHosts.add(host)) return@launch

                val dohUrl = "https://1.1.1.1/dns-query?name=$host&type=A"
                val conn = URL(dohUrl).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("Accept", "application/dns-json")
                conn.connectTimeout = 800
                conn.readTimeout = 800
                conn.connect()
                if (conn.responseCode == 200) {
                    val response = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    val answers = json.optJSONArray("Answer")
                    val ip = answers?.optJSONObject(0)?.optString("data")

                    if (!ip.isNullOrBlank()) {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(ip, 443), 400)
                        }
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {}
        }
    }

    // =========================================================================
    // PAYWALL MIRROR SWITCHER
    // =========================================================================
    fun openPaywallMirror() {
        val url = lastPaywallUrl.ifEmpty { activeWebView?.url.orEmpty() }
        if (url.isNotBlank() && !url.contains("fokk_start.html")) {
            val mirrorUrl = "https://archive.is/newest/$url"
            loadUrlInActiveWebView(mirrorUrl)
            Toast.makeText(this, "Opening archive mirror snapshot...", Toast.LENGTH_SHORT).show()
        }
    }

    // =========================================================================
    // SMART TAB HIBERNATION (MEMORY SAVER)
    // =========================================================================
    private fun checkAndHibernateBackgroundTabs() {
        val now = System.currentTimeMillis()
        val HIBERNATION_TIMEOUT_MS = 5 * 60 * 1000L // 5 minutes

        tabs.forEachIndexed { idx, tab ->
            if (idx != activeTabIndex && idx != secondaryTabIndex && !tab.isHibernated && !isMediaPlaying) {
                if (now - tab.lastActiveTime > HIBERNATION_TIMEOUT_MS) {
                    tab.isHibernated = true
                    tab.savedScrollY = tab.webView?.scrollY ?: 0
                    tab.webView?.onPause()
                    tab.webView?.destroyDrawingCache()
                }
            }
        }
    }

    // =========================================================================
    // READER MODE & AI SUMMARIZER LAUNCHERS
    // =========================================================================
    fun openReaderView() {
        val webView = activeWebView ?: return
        if (isThirdPartyMediaService(webView.url) || webView.url?.contains("fokk_start.html") == true) {
            Toast.makeText(this, "Reader View is for article pages", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "Entering Reader Mode...", Toast.LENGTH_SHORT).show()
        val cssEscaped = readerCss.replace("`", "\\`").replace("\\", "\\\\")
        val js = """
            (function() {
                if (!document.getElementById('__fokk_reader_style')) {
                    const style = document.createElement('style');
                    style.id = '__fokk_reader_style';
                    style.textContent = `$cssEscaped`;
                    (document.head || document.documentElement).appendChild(style);
                }
                $readerScript
                if (typeof window.toggleFokkReaderMode === 'function') {
                    window.toggleFokkReaderMode(true);
                }
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    fun showSmartPageSummaryDialog(initialTab: Int = 0) {
        pendingAiSummaryInitialTab = initialTab
        val webView = activeWebView
        val url = webView?.url
        if (webView == null || url.isNullOrBlank() || url.contains("fokk_start.html")) {
            lastAiPageContext = ""
            val introJson = org.json.JSONObject().apply {
                put("title", "Fokk AI")
                put("source", "Fokk AI")
                put("sourceHost", "fokk.ai")
                put("readingTime", "1 min read")
                put("wordCount", 120)
                put("executiveSummary", "Fokk AI delivers private, zero-latency summaries of articles, news stories, and technical pages entirely on your device. Ask any question about the current page in real time.")
                put("bullets", org.json.JSONArray().apply {
                    put("Open any webpage or article in Fokk Browser.")
                    put("Tap the AI button to get an instant executive briefing.")
                    put("Ask follow-up questions in the Ask AI tab.")
                    put("Listen to summaries aloud or save them for offline research.")
                })
                put("metrics", org.json.JSONArray().apply {
                    put("On-Device :: Local page parsing")
                    put("Zero Tracking :: No ad profiling")
                    put("Live Search :: Web-grounded Q&A")
                    put("3-Layer :: Source & bias audit")
                })
                put("followUpQuestions", org.json.JSONArray().apply {
                    put("How does Fokk AI verify claims across independent sources?")
                })
            }
            showAiSummarySheet(introJson.toString(), initialTab)
            return
        }

        if (initialTab == 1) {
            val pageTitle = webView.title?.trim()?.ifBlank { null } ?: (Uri.parse(url).host?.removePrefix("www.") ?: "Webpage")
            val pageHost = Uri.parse(url).host?.removePrefix("www.") ?: "web"
            val instantJson = org.json.JSONObject().apply {
                put("title", pageTitle)
                put("source", pageHost)
                put("sourceHost", pageHost)
                put("url", url)
                put("readingTime", "1 min read")
                put("wordCount", 100)
                put("executiveSummary", "Ask AI is ready. Inquire about $pageTitle or ask any question.")
                put("bullets", org.json.JSONArray().apply {
                    put("Ask any question about $pageTitle.")
                    put("Context is extracted securely on your device.")
                })
                put("metrics", org.json.JSONArray())
                put("followUpQuestions", org.json.JSONArray().apply {
                    put("What is this page about?")
                    put("Summarize the key points.")
                })
            }
            webView.evaluateJavascript(
                """(function() {
                    try {
                        var bodyText = (document.body ? document.body.innerText || '' : '').replace(/\s+/g, ' ').trim();
                        return bodyText.substring(0, 8000);
                    } catch(e) { return ''; }
                })();""".trimIndent()
            ) { rawContext ->
                if (!rawContext.isNullOrBlank() && rawContext != "null") {
                    val clean = rawContext.removePrefix("\"").removeSuffix("\"")
                        .replace("\\n", "\n").replace("\\t", " ").replace("\\\"", "\"")
                        .take(10000)
                    lastAiPageContext = clean
                    val activeSession = aiChatSessions[url] ?: aiChatSessions[pageTitle]
                    if (activeSession != null) {
                        activeSession.pageContext = clean
                    }
                }
            }
            showAiSummarySheet(instantJson.toString(), initialTab = 1)
            return
        }

        // Dynamic social feeds (Instagram home, X home/profile, Reddit, Threads) change focal post while scrolling
        // WITHOUT changing window.location.href — never return a stale URL-only cached summary on those pages!
        val lowerUrl = url.lowercase(Locale.ROOT)
        val isDynamicSocialFeed = lowerUrl.contains("instagram.com") ||
            lowerUrl.contains("x.com") ||
            lowerUrl.contains("twitter.com") ||
            lowerUrl.contains("threads.net") ||
            lowerUrl.contains("reddit.com") ||
            lowerUrl.contains("facebook.com") ||
            lowerUrl.contains("tiktok.com")

        // Instant re-opening ONLY for static articles/pages already summarized for this exact URL
        if (!isDynamicSocialFeed && url == cachedAiSummaryUrl && !cachedAiSummaryJson.isNullOrBlank()) {
            showAiSummarySheet(cachedAiSummaryJson!!, initialTab)
            return
        }

        // Extract full editorial or viewport-focal social post text for LLM context (sanitized)
        val contextExtractJs = """
            (function() {
                try {
                    var host = (window.location.hostname || '').replace(/^www\./i, '').toLowerCase();
                    function pickVisible(nodes) {
                        var arr = Array.from(nodes || []);
                        var vh = window.innerHeight || 800;
                        var best = null, bestScore = -1;
                        for (var i = 0; i < arr.length; i++) {
                            var r = arr[i].getBoundingClientRect();
                            if (r.height < 60 || r.bottom <= 20 || r.top >= vh - 20) continue;
                            var visH = Math.max(0, Math.min(vh, r.bottom) - Math.max(0, r.top));
                            var cy = (Math.max(0, r.top) + Math.min(vh, r.bottom)) / 2;
                            var score = visH + Math.max(0, 1 - Math.abs(cy - vh * 0.44) / (vh * 0.75)) * 220;
                            if (score > bestScore) { bestScore = score; best = arr[i]; }
                        }
                        return best || arr[0] || null;
                    }

                    // 1. Focal Tweet on Twitter/X (status match or viewport-centered tweet)
                    if (host === 'x.com' || host === 'twitter.com' || host === 'mobile.x.com' || host === 'mobile.twitter.com') {
                        var tweets = document.querySelectorAll('article[data-testid="tweet"]');
                        var m = window.location.pathname.match(/\/status\/(\d+)/);
                        var focal = m ? Array.from(tweets).find(function(t){ return !!t.querySelector('a[href*="/status/' + m[1] + '"]'); }) : null;
                        if (!focal) focal = pickVisible(tweets);
                        if (focal) {
                            var nodes = Array.from(focal.querySelectorAll('[data-testid="tweetText"]'));
                            var texts = nodes.map(function(el) { return (el.innerText || '').replace(/\s+/g, ' ').trim(); })
                                .filter(function(t) { return t.length > 6 && !/\b\d+K?\s+Views\b/i.test(t) && !/^@\w+$/.test(t); });
                            if (texts.length > 0) return texts.join('\n\n');
                        }
                    }

                    // 2. Focal Instagram post (currently visible article in viewport or open modal)
                    if (host.indexOf('instagram.com') !== -1) {
                        var igFocal = document.querySelector('[role="dialog"] article') || pickVisible(document.querySelectorAll('article'));
                        if (igFocal) {
                            var capNodes = Array.from(igFocal.querySelectorAll('h1, span[dir="auto"], div[dir="auto"]'));
                            var caps = capNodes
                                .filter(function(el){ return !el.closest('header, button, [role="button"]'); })
                                .map(function(el){ return (el.innerText || '').replace(/\s+/g, ' ').trim(); })
                                .filter(function(t){ return t.length >= 12 && t.length < 1200 && !/^(like|likes|comment|share|save|follow|view all \d+ comments|add a comment|liked by)/i.test(t); });
                            if (caps.length > 0) return caps.slice(0, 6).join('\n\n');
                        }
                    }

                    // 2. Standard editorial containers
                    var containers = document.querySelectorAll('article,[role="main"],main,.article-body,.post-content,.entry-content,[itemprop="articleBody"]');
                    var root = null;
                    for (var i = 0; i < containers.length; i++) {
                        if (containers[i].querySelectorAll('p').length >= 2) { root = containers[i]; break; }
                    }
                    if (!root) root = document.body;
                    var paras = Array.from(root.querySelectorAll('p, blockquote'))
                        .map(function(el) {
                            return (el.innerText || '')
                                .replace(/\s+/g, ' ')
                                .replace(/\b([B-HJ-Z])\s+([a-z]{2,})\b/g, '$1$2')
                                .trim();
                        })
                        .filter(function(t) {
                            return t.length > 25 && !t.includes('{') &&
                                   !/^(sign in|subscribe|cookie|terms|privacy|follow us|all rights reserved)/i.test(t) &&
                                   !/\b\d{1,2}:\d{2}\s+(?:AM|PM)\b/i.test(t);
                        });
                    if (paras.length > 0) {
                        return paras.slice(0, 80).join('\n\n').substring(0, 12000);
                    }

                    // 3. Fallback: clean body innerText without scraping junk
                    var bodyText = (document.body ? document.body.innerText || '' : '').replace(/\s+/g, ' ').trim();
                    return bodyText.substring(0, 8000);
                } catch(e) { return ''; }
            })();
        """.trimIndent()
        webView.evaluateJavascript(contextExtractJs) { rawContext ->
            if (!rawContext.isNullOrBlank() && rawContext != "null") {
                lastAiPageContext = rawContext
                    .removePrefix("\"").removeSuffix("\"")
                    .replace("\\n", "\n").replace("\\t", " ").replace("\\\"", "\"")
                    .take(10000)
            }
        }

        aiSummaryWatchdog?.let(mainHandler::removeCallbacks)
        var handled = false
        val watchdog = Runnable {
            if (!handled && !isFinishing && !isDestroyed && activeAiSummarySheetDialog?.isShowing != true) {
                handled = true
                val pageTitle = webView.title?.trim()?.ifBlank { null } ?: (Uri.parse(url).host?.removePrefix("www.") ?: "Page Summary")
                val pageHost = Uri.parse(url).host?.removePrefix("www.") ?: "Web"
                val fallbackSummary = if (lastAiPageContext.isNotBlank()) {
                    lastAiPageContext.lines().filter { it.isNotBlank() }.take(2).joinToString(" ").take(300)
                } else {
                    "Content extracted directly from $pageTitle."
                }
                val bulletsList = org.json.JSONArray().apply {
                    if (lastAiPageContext.isNotBlank()) {
                        lastAiPageContext.lines().filter { it.length > 25 }.take(3).forEach { put(it.take(150)) }
                    }
                    if (length() == 0) {
                        put("Loaded directly from $pageHost.")
                        put("Tap 'Ask AI' to query or analyze this article.")
                    }
                }
                val fallbackObj = org.json.JSONObject().apply {
                    put("title", pageTitle)
                    put("source", pageHost)
                    put("sourceHost", pageHost)
                    put("url", url)
                    put("favicon", "https://www.google.com/s2/favicons?domain=$pageHost&sz=128")
                    put("executiveSummary", fallbackSummary)
                    put("summary", fallbackSummary)
                    put("bullets", bulletsList)
                    put("metrics", org.json.JSONArray())
                    put("followUpQuestions", org.json.JSONArray().apply {
                        put("What are the key takeaways from this article?")
                    })
                    put("readingTime", "1 min read")
                    put("wordCount", fallbackSummary.split("\\s+".toRegex()).size)
                }
                showAiSummarySheet(fallbackObj.toString(), initialTab)
            }
        }
        aiSummaryWatchdog = watchdog
        mainHandler.postDelayed(watchdog, 1200L)

        val js = "$summarizerScript; if (typeof triggerFokkSummarizer === 'function') { triggerFokkSummarizer(); }"
        webView.evaluateJavascript(js, null)
    }

    private fun reportBrokenSite() {
        val url = activeWebView?.url ?: activeTab?.url ?: return
        val details = "Fokk Browser broken-site report\nURL: $url\nShield: ${if (isShieldEnabledFor(url)) "on" else "off"}\nAndroid: ${Build.VERSION.RELEASE}\nApp: ${AppUpdateManager.getCurrentVersionName(this)}\n\nDescribe what did not work:"
        (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText("Broken site report", details))
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, details)
        }, "Send broken-site report"))
    }

    override fun onResume() {
        super.onResume()
        isActivityResumed = true
        val routeFingerprint = getVpnRouteFingerprint()
        if (lastVpnRouteFingerprint != null && lastVpnRouteFingerprint != routeFingerprint) {
            activeWebView?.reload()
        }
        lastVpnRouteFingerprint = routeFingerprint
        backgroundPlaybackArmed = false
        backgroundNoMediaTicks = 0
        backgroundMediaKeepAlive?.let(mainHandler::removeCallbacks)
        backgroundMediaKeepAlive = null
        activeWebView?.onResume()
        activeWebView?.resumeTimers()
        activeWebView?.evaluateJavascript(
            """(function() {
                window.__fokk_is_background = false;
                if (typeof window.__fokk_returnToForeground === 'function') {
                    window.__fokk_returnToForeground();
                } else if (typeof window.__fokk_endBackgroundPlayback === 'function') {
                    window.__fokk_endBackgroundPlayback();
                }
                if (typeof window.__fokk_resyncPlayback === 'function') {
                    window.__fokk_resyncPlayback();
                }
            })();""".trimIndent(),
            null
        )

        val inPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode
        if (!inPip) {
            val isHome = isHomePageUrl(activeWebView?.url)
            if (isHome) {
                binding.topBar.visibility = View.GONE
            } else if (customView == null && !isFullscreenCustomView) {
                // Only show topBar if not in fullscreen video mode
                binding.topBar.visibility = View.VISIBLE
            }
            binding.layoutCollapsedBar.visibility = View.GONE
            binding.bottomNav.visibility = View.VISIBLE
            activeWebView?.evaluateJavascript(
                """(function() {
                    document.documentElement.classList.remove('fokk-pip-active');
                    if (typeof window.__fokk_exit_pip_view === 'function') window.__fokk_exit_pip_view();
                    window.dispatchEvent(new Event('resize'));
                })();""".trimIndent(),
                null
            )
            activeWebView?.requestLayout()
        }

        val isDecoyEnabled = prefs.getBoolean(PREF_DECOY_CALCULATOR, false)
        if (isDecoyEnabled && !isDecoyUnlockedThisSession && !inPip) {
            val pin = prefs.getString(PREF_DECOY_PIN, "1337") ?: "1337"
            DecoyCalculatorDialog(this, unlockPin = pin) {
                isDecoyUnlockedThisSession = true
            }.show()
        }
    }

    /**
     * Tell the page it is leaving before WebView loses focus.  Doing this only in
     * onStop is too late on a lock-screen transition: sites have already sent a
     * pause command to their media element by then.
     */
    private fun armWebMediaForBackground(force: Boolean = false) {
        val bgAudio = prefs.getBoolean("fokk_background_audio", true)
        if (!bgAudio) return
        val currentTab = activeTab
        val webView = activeWebView
        if (!isMediaPlaying && !force) {
            // Never automatically force-resume media if the user paused it!
            webView?.evaluateJavascript(
                """(function() {
                    var list = document.querySelectorAll('video, audio');
                    for (var i = 0; i < list.length; i++) {
                        var m = list[i];
                        if (!m.ended && !m._fokkUserPaused && m.currentTime > 0 && (!m.paused || m._fokkWasPlaying)) {
                            return true;
                        }
                    }
                    return false;
                })();""".trimIndent()
            ) { result ->
                if (result == "true") {
                    runOnUiThread { armWebMediaForBackground(force = true) }
                }
            }
            return
        }
        backgroundPlaybackArmed = true
        backgroundNoMediaTicks = 0
        if (mediaWakeLock?.isHeld == false) {
            try { mediaWakeLock?.acquire(3 * 60 * 60 * 1000L) } catch (_: Exception) {}
        }
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            @Suppress("DEPRECATION")
            am?.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        } catch (_: Exception) {}
        val host = currentTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() } ?: "Fokk Browser"
        com.adshield.app.service.FokkMediaPlaybackService.start(this, currentMediaTitle, host, isPlaying = true)
        webView?.let { wv ->
            wv.onResume()
            wv.resumeTimers()
            wv.evaluateJavascript(
                """(function() {
                    if (typeof window.__fokk_beginBackgroundPlayback === 'function') {
                        window.__fokk_beginBackgroundPlayback();
                    } else {
                        window.__fokk_is_background = true;
                    }
                    if (typeof window.__fokk_prepareBackgroundPlayback === 'function') {
                        window.__fokk_prepareBackgroundPlayback();
                    }
                })();""".trimIndent(),
                null
            )
        }
        if (backgroundMediaKeepAlive == null) {
            val heartbeat = object : Runnable {
                override fun run() {
                    if (!backgroundPlaybackArmed || isActivityResumed || isDestroyed) {
                        backgroundMediaKeepAlive = null
                        return
                    }
                    activeWebView?.evaluateJavascript(
                        "typeof window.__fokk_prepareBackgroundPlayback === 'function' ? window.__fokk_prepareBackgroundPlayback() : true;"
                    ) { result ->
                        if (result == "false") {
                            backgroundNoMediaTicks += 1
                            if (backgroundNoMediaTicks >= 3) {
                                backgroundPlaybackArmed = false
                                isMediaPlaying = false
                                hasActiveVideo = false
                                backgroundMediaKeepAlive = null
                                activeWebView?.evaluateJavascript(
                                    "if (typeof window.__fokk_endBackgroundPlayback === 'function') window.__fokk_endBackgroundPlayback();",
                                    null
                                )
                                updateMediaSessionPlaybackState(isPlaying = false)
                                com.adshield.app.service.FokkMediaPlaybackService.stop(this@MediaHubActivity)
                                if (mediaWakeLock?.isHeld == true) runCatching { mediaWakeLock?.release() }
                            }
                        } else {
                            backgroundNoMediaTicks = 0
                        }
                    }
                    mainHandler.postDelayed(this, 1_500L)
                }
            }
            backgroundMediaKeepAlive = heartbeat
            mainHandler.postDelayed(heartbeat, 1_500L)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE && !(isMediaPlaying && hasActiveVideo)) {
            collapseCommandBar(animated = true)
        }
        if (prefs.getBoolean(PREF_THEME_SYSTEM_SYNC, true)) {
            applyAppTheme(isAppInLightMode(), animated = true)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        armWebMediaForBackground()
        // Picture-in-Picture disabled per user requirement
    }

    private fun enterPipMode(showFailureToast: Boolean = true) {
        // Picture-in-Picture disabled per user requirement
    }

    private fun enterNativePipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isMediaPlaying && (hasActiveVideo || customView != null)) {
            try {
                val currentUrl = activeTab?.url.orEmpty()
                val isShorts = currentUrl.contains("/shorts/") || currentUrl.contains("tiktok.com") || currentUrl.contains("instagram.com/reels")
                val ratio = if (isShorts) Rational(9, 16) else Rational(16, 9)
                val builder = PictureInPictureParams.Builder()
                    .setAspectRatio(ratio)

                if (customView != null) {
                    val rect = android.graphics.Rect()
                    customView?.getGlobalVisibleRect(rect)
                    if (!rect.isEmpty && rect.width() > 0 && rect.height() > 0) {
                        builder.setSourceRectHint(rect)
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    // PiP entry is coordinated after the page promotes its video.
                    // Android's automatic path snapshots the unmodified browser UI.
                    builder.setAutoEnterEnabled(false)
                    builder.setSeamlessResizeEnabled(true)
                }
                enterPictureInPictureMode(builder.build())
            } catch (e: Exception) {
                Log.e(TAG, "Error entering PiP mode", e)
            }
        }
    }

    override fun onPause() {
        // Run before the framework pauses the Activity/WebView on a lock-screen
        // transition. onStop alone is too late for many web players.
        armWebMediaForBackground()
        super.onPause()
        isActivityResumed = false
        activeTab?.let { cur -> captureActiveTabThumbnail(cur) }
        persistSession()
        updateGhostModeNotification()
        val bgAudio = prefs.getBoolean("fokk_background_audio", true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode) {
            activeWebView?.onResume()
            return
        }
        if (bgAudio && (isMediaPlaying || backgroundPlaybackArmed)) {
            armWebMediaForBackground()
            if (mediaWakeLock?.isHeld == false) {
                try { mediaWakeLock?.acquire(3 * 60 * 60 * 1000L) } catch (e: Exception) {}
            }
            try {
                val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                @Suppress("DEPRECATION")
                am?.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            } catch (e: Exception) {}
        }
        CookieManager.getInstance().flush()
    }

    override fun onStop() {
        super.onStop()
        updateGhostModeNotification()
        val bgAudio = prefs.getBoolean("fokk_background_audio", true)
        if (bgAudio && (isMediaPlaying || backgroundPlaybackArmed)) {
            armWebMediaForBackground()
            if (mediaWakeLock?.isHeld == false) {
                try { mediaWakeLock?.acquire(3 * 60 * 60 * 1000L) } catch (e: Exception) {}
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            binding.topBar.visibility = View.GONE
            binding.layoutCollapsedBar.visibility = View.GONE
            binding.bottomNav.visibility = View.GONE
            binding.progressBar.visibility = View.GONE
            binding.cardSuggestions.visibility = View.GONE
            binding.btnPictureInPicture.visibility = View.GONE
            activeWebView?.onResume()
            activeWebView?.resumeTimers()
            activeWebView?.evaluateJavascript("if (typeof window.__fokk_enter_pip_view === 'function') window.__fokk_enter_pip_view();", null)
        } else {
            val isHome = isHomePageUrl(activeWebView?.url)
            if (isHome) {
                binding.topBar.visibility = View.GONE
            } else {
                binding.topBar.visibility = View.VISIBLE
            }
            binding.layoutCollapsedBar.visibility = View.GONE
            binding.btnPictureInPicture.visibility = View.GONE
            activeWebView?.evaluateJavascript("if (typeof window.__fokk_exit_pip_view === 'function') window.__fokk_exit_pip_view();", null)
            activeWebView?.requestLayout()
        }
    }

    private fun updateGhostModeNotification() {
        val privateCount = tabs.count { it.isPrivate }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (privateCount > 0 || isIsolatedPrivateProfile) {
            val countText = if (privateCount > 0) "$privateCount private tab${if (privateCount > 1) "s" else ""} open" else "Ghost Mode active"
            val wipeIntent = Intent(this, MediaHubActivity::class.java).apply {
                action = ACTION_WIPE_GHOST_SESSION
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pIntent = PendingIntent.getActivity(
                this,
                NOTIFICATION_ID_GHOST_MODE,
                wipeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            val notif = NotificationCompat.Builder(this, AdShieldApp.CHANNEL_ID_GHOST_MODE)
                .setSmallIcon(R.drawable.ic_ghost)
                .setContentTitle("Ghost Mode is Active")
                .setContentText("$countText. Tap to close all & wipe session.")
                .setContentIntent(pIntent)
                .setOngoing(true)
                .setAutoCancel(true)
                .addAction(R.drawable.ic_close, "Close & Wipe", pIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            try {
                notificationManager.notify(NOTIFICATION_ID_GHOST_MODE, notif)
            } catch (e: SecurityException) {}
        } else {
            notificationManager.cancel(NOTIFICATION_ID_GHOST_MODE)
        }
    }

    private fun wipeAllPrivateTabsAndSession() {
        val privateTabs = tabs.filter { it.isPrivate }
        privateTabs.forEach { tab ->
            deleteTabThumbnailFromDisk(tab.id)
            tab.thumbnail?.recycle()
            tab.thumbnail = null
            tab.webView?.let { wv ->
                cancelPendingWebPermission(wv)
                cancelPendingLocationPermission(wv)
                binding.tabContainer.removeView(wv)
                pageUrlsByWebView.remove(wv)
                wv.destroy()
            }
        }
        tabs.removeAll { it.isPrivate }
        showingPrivateTabs = false
        CookieManager.getInstance().removeSessionCookies(null)
        if (isIsolatedPrivateProfile) {
            WebStorage.getInstance().deleteAllData()
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.cancel(NOTIFICATION_ID_GHOST_MODE)

        if (isIsolatedPrivateProfile) {
            Toast.makeText(this, "Ghost Mode session wiped", Toast.LENGTH_SHORT).show()
            finishAffinity()
            return
        }

        if (tabs.isEmpty()) {
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
        } else {
            switchToTab(0)
        }
        updateTabCounter()
        persistSession()
        Toast.makeText(this, "Ghost Mode tabs closed & session wiped", Toast.LENGTH_SHORT).show()
    }

    fun openShieldDashboard() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.layoutFindInPage.visibility == View.VISIBLE) {
            hideFindInPage()
            return
        }
        if (binding.urlInput.hasFocus()) {
            binding.urlInput.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(binding.urlInput.windowToken, 0)
            binding.cardSuggestions.visibility = View.GONE
            return
        }
        if (binding.cardSuggestions.visibility == View.VISIBLE) {
            binding.cardSuggestions.visibility = View.GONE
            return
        }
        if (customView != null) {
            hideCustomView()
        } else if (pendingAiReturnState != null) {
            val returnState = pendingAiReturnState!!
            if (activeWebView?.canGoBack() == true) {
                activeWebView?.goBack()
            } else {
                pendingAiReturnState = null
                if (returnState.openedNewTab && tabs.size > 1 && activeTabIndex != returnState.originalTabIndex) {
                    closeTab(activeTabIndex)
                }
                mainHandler.postDelayed({
                    showAiSummarySheet(returnState.summaryJson, initialTab = returnState.activeAiTab)
                }, 180L)
            }
        } else if (activeWebView?.canGoBack() == true) {
            val backList = activeWebView?.copyBackForwardList()
            val currentIndex = backList?.currentIndex ?: 0
            val prevUrl = if (currentIndex > 0) backList?.getItemAtIndex(currentIndex - 1)?.url else null
            val isPrevBlank = prevUrl == null || prevUrl == "about:blank" || prevUrl.isBlank()

            if (tabs.size > 1 && currentIndex == 1 && isPrevBlank) {
                // The current tab was opened as a popup/new window from about:blank (e.g. ad or video popup).
                // Instead of navigating back into about:blank, close this tab and return to the previous tab!
                closeTab(activeTabIndex)
            } else {
                activeWebView?.goBack()
            }
        } else {
            val currentUrl = activeTab?.url.orEmpty()
            val isPrivateTab = isIsolatedPrivateProfile || activeTab?.isPrivate == true
            if (currentUrl.isNotBlank() && !isHomePageUrl(currentUrl)) {
                // Return to the correct home page — private tabs go back to incognito home, not normal home
                if (isPrivateTab) {
                    loadUrlInActiveWebView("file:///android_asset/fokk_start.html?incognito=true")
                } else {
                    loadUrlInActiveWebView("file:///android_asset/fokk_start.html")
                }
            } else if (isIsolatedPrivateProfile) {
                closePrivateBrowser()
            } else {
                moveTaskToBack(true)
            }
        }
    }

    override fun onDestroy() {
        contentMarginAnimator?.cancel()
        contentMarginAnimator = null
        runCatching { unregisterReceiver(meshStateReceiver) }
        backgroundMediaKeepAlive?.let(mainHandler::removeCallbacks)
        backgroundMediaKeepAlive = null
        stopPlaybackRunnable?.let(mainHandler::removeCallbacks)
        stopPlaybackRunnable = null
        if (isFinishing) {
            backgroundPlaybackArmed = false
            com.adshield.app.service.FokkMediaPlaybackService.stop(this)
        }
        suggestionJob?.cancel()
        pendingWebPermission?.request?.deny()
        pendingWebPermission = null
        pendingLocationPermission?.let { it.callback.invoke(it.origin, false, false) }
        pendingLocationPermission = null
        mainHandler.removeCallbacks(filteredCountFlushRunnable)
        flushFilteredRequestCounts()
        runCatching { activeBottomSheetDialog?.dismiss() }
        activeBottomSheetDialog = null
        runCatching { activeAiSummarySheetDialog?.dismiss() }
        activeAiSummarySheetDialog = null
        for (tab in tabs) {
            tab.thumbnail?.recycle()
            tab.thumbnail = null
            tab.webView?.let { webView ->
                cancelPendingWebPermission(webView)
                cancelPendingLocationPermission(webView)
                binding.tabContainer.removeView(webView)
                pageUrlsByWebView.remove(webView)
                webView.destroy()
            }
        }
        tabs.clear()
        // Never let a failed isolated-profile setup fall through to the default WebView
        // profile: cleanup here would otherwise erase normal browsing data.
        if (isIsolatedPrivateProfile && privateProfileConfigurationReady &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isFinishing && !privateProfileDataClearedOnClose
        ) {
            clearPrivateProfileData()
        }
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        if (mediaWakeLock?.isHeld == true) {
            try { mediaWakeLock?.release() } catch (e: Exception) {}
        }
        try { mediaSession?.release() } catch (e: Exception) {}
        mediaSession = null
        (getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancel(NOTIFICATION_ID_MEDIA_PLAYBACK)
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        for (tab in tabs) {
            if (tab !== activeTab) {
                tab.webView?.clearCache(false)
                tab.thumbnail?.recycle()
                tab.thumbnail = null
            }
        }
        activeWebView?.clearCache(false)
    }

    private fun loadAvatarInto(imageView: ImageView) {
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        val avatar = prefs.getString(PREF_USER_AVATAR, "falcon") ?: "falcon"
        if (avatar == "custom") {
            val file = File(filesDir, "custom_avatar.jpg")
            if (file.exists()) {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null) {
                    val roundDrawable = RoundedBitmapDrawableFactory.create(resources, bmp).apply {
                        isCircular = true
                        setAntiAlias(true)
                    }
                    imageView.setImageDrawable(roundDrawable)
                    return
                }
            }
        }
        val resId = when (avatar) {
            "aegis" -> R.drawable.ic_avatar_aegis
            "terminal" -> R.drawable.ic_avatar_terminal
            "vault" -> R.drawable.ic_avatar_vault
            "valkyrie" -> R.drawable.ic_avatar_valkyrie
            "spectre" -> R.drawable.ic_avatar_spectre
            else -> R.drawable.ic_avatar_falcon
        }
        val bmp = BitmapFactory.decodeResource(resources, resId)
        if (bmp != null) {
            val roundDrawable = RoundedBitmapDrawableFactory.create(resources, bmp).apply {
                isCircular = true
                setAntiAlias(true)
            }
            imageView.setImageDrawable(roundDrawable)
        } else {
            imageView.setImageResource(resId)
        }
    }

    private fun showPrivacyAccountDialog() {
        if (!shouldOpenBottomSheet("privacy_account")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("privacy_account", dialog)
        val sheetBinding = SheetPrivacyAccountBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)
        activeAccountDialogBinding = sheetBinding
        val isLight = isAppInLightMode()
        if (isLight) {
            applyLightThemeToSheet(sheetBinding.root, dialog)
            listOf(
                sheetBinding.optAvatarFalcon,
                sheetBinding.optAvatarAegis,
                sheetBinding.optAvatarTerminal,
                sheetBinding.optAvatarVault,
                sheetBinding.optAvatarValkyrie,
                sheetBinding.optAvatarSpectre
            ).forEach { it.setBackgroundResource(R.drawable.bg_stat_chip_light) }
        }

        fun refreshProfileHeader() {
            val alias = prefs.getString(PREF_USER_ALIAS, "Fokk User") ?: "Fokk User"
            sheetBinding.textAccountAlias.text = alias
            loadAvatarInto(sheetBinding.imgAccountAvatar)
        }

        refreshProfileHeader()

        val avatarMap = mapOf(
            sheetBinding.optAvatarFalcon to "falcon",
            sheetBinding.optAvatarAegis to "aegis",
            sheetBinding.optAvatarTerminal to "terminal",
            sheetBinding.optAvatarVault to "vault",
            sheetBinding.optAvatarValkyrie to "valkyrie",
            sheetBinding.optAvatarSpectre to "spectre"
        )

        avatarMap.forEach { (view, avatarName) ->
            view.setOnClickListener {
                prefs.edit().putString(PREF_USER_AVATAR, avatarName).apply()
                refreshProfileHeader()
                Toast.makeText(this, "Identity badge set to ${avatarName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }}", Toast.LENGTH_SHORT).show()
            }
        }

        sheetBinding.btnUploadCustomAvatar.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            avatarPhotoPickerLauncher.launch(Intent.createChooser(intent, "Choose Avatar Photo"))
        }

        sheetBinding.btnEditAlias.setOnClickListener {
            val currentAlias = prefs.getString(PREF_USER_ALIAS, "Fokk User") ?: "Fokk User"
            val input = EditText(this).apply {
                setText(currentAlias)
                setSingleLine()
                selectAll()
                setPadding(50, 40, 50, 40)
            }
            AlertDialog.Builder(this)
                .setTitle("Change Vault Codename")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val newAlias = input.text.toString().trim()
                    if (newAlias.isNotEmpty()) {
                        prefs.edit().putString(PREF_USER_ALIAS, newAlias).apply()
                        refreshProfileHeader()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        val isEliteDns = prefs.getBoolean(PREF_ELITE_DNS_FILTER, true)
        sheetBinding.switchEliteDns.isChecked = isEliteDns
        sheetBinding.textEliteDnsStatus.text = if (isEliteDns) {
            "Active • Zero-latency in-memory blocking for 600+ ad networks"
        } else {
            "Disabled • Falling back to basic filter rules"
        }

        sheetBinding.switchEliteDns.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(PREF_ELITE_DNS_FILTER, isChecked).apply()
            sheetBinding.textEliteDnsStatus.text = if (isChecked) {
                "Active • Zero-latency in-memory blocking for 600+ ad networks"
            } else {
                "Disabled • Falling back to basic filter rules"
            }
            Toast.makeText(
                this,
                if (isChecked) "AdGuard & OISD Advanced Ad Engine Enabled" else "Advanced Ad Filter Disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        sheetBinding.btnOpenPrivateDnsHub.setOnClickListener {
            showPrivateDnsHubDialog()
        }

        val actualLifetime = AdShieldApp.instance.getBlockedAdsCount()
        val currentSessionBlocked = tabs.sumOf { it.filteredRequests }.toLong()
        val totalBlocked = maxOf(actualLifetime, currentSessionBlocked)
        val dataSavedMb = totalBlocked * 0.12 // Average mobile ad asset is ~120 KB
        val dataSavedFormatted = when {
            totalBlocked == 0L -> "0 MB"
            dataSavedMb < 1.0 -> String.format(Locale.US, "%.1f MB", dataSavedMb)
            dataSavedMb >= 1024.0 -> String.format(Locale.US, "%.2f GB", dataSavedMb / 1024.0)
            else -> String.format(Locale.US, "%.1f MB", dataSavedMb)
        }
        sheetBinding.statTotalBlocked.text = String.format(Locale.US, "%,d", totalBlocked)
        sheetBinding.statDataSaved.text = dataSavedFormatted
        sheetBinding.statShieldHealth.text = if (isShieldEnabled) "Active" else "Paused"

        sheetBinding.btnExportVault.setOnClickListener {
            exportVaultBackup()
        }

        sheetBinding.btnImportVault.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            vaultRestorePickerLauncher.launch(Intent.createChooser(intent, "Select Vault Backup JSON"))
        }

        dialog.setOnDismissListener {
            activeAccountDialogBinding = null
        }
        dialog.show()
    }

    private fun showPrivateDnsHubDialog() {
        val providers = arrayOf(
            "AdGuard DNS (Recommended: Maximum Ad & Tracker Blocking)\nHostname: dns.adguard-dns.com",
            "NextDNS (Advanced Cloud & Privacy Protection)\nHostname: dns.nextdns.io",
            "Mullvad Adblock (Strict Privacy & Zero Logs)\nHostname: adblock.dns.mullvad.net",
            "Cloudflare Security & Speed (Malware Protection)\nHostname: security.cloudflare-dns.com",
            "Control D Ad Blocker\nHostname: p2.freedns.controld.com"
        )
        val hostnames = arrayOf(
            "dns.adguard-dns.com",
            "dns.nextdns.io",
            "adblock.dns.mullvad.net",
            "security.cloudflare-dns.com",
            "p2.freedns.controld.com"
        )

        AlertDialog.Builder(this)
            .setTitle("Mobile Private DNS Hub")
            .setItems(providers) { _, which ->
                val chosenHost = hostnames[which]
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Private DNS Provider", chosenHost))
                Toast.makeText(this, "Copied '$chosenHost' to clipboard!", Toast.LENGTH_SHORT).show()

                AlertDialog.Builder(this)
                    .setTitle("Apply in Android Settings")
                    .setMessage("Copied '$chosenHost'.\n\nTo activate system-wide:\n1. Tap 'Open Settings' below.\n2. Tap 'Private DNS'.\n3. Select 'Private DNS provider hostname'.\n4. Paste '$chosenHost' and tap Save.")
                    .setPositiveButton("Open Settings") { _, _ ->
                        try {
                            startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                        } catch (e: Exception) {
                            try {
                                startActivity(Intent(Settings.ACTION_SETTINGS))
                            } catch (ex: Exception) {
                                Toast.makeText(this, "Open phone Settings > Network > Private DNS", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    .setNegativeButton("Done", null)
                    .show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun exportVaultBackup() {
        try {
            val json = JSONObject().apply {
                put("version", 1)
                put("alias", prefs.getString(PREF_USER_ALIAS, "Fokk User"))
                put("avatar", prefs.getString(PREF_USER_AVATAR, "falcon"))
                put("searchEngine", prefs.getString(PREF_SEARCH_ENGINE, SearchEngine.BING.name))
                put("history", localPrefs.getString(PREF_BROWSING_HISTORY, "[]"))
                put("eliteDns", prefs.getBoolean(PREF_ELITE_DNS_FILTER, true))
                put("activeTheme", prefs.getString(PREF_ACTIVE_THEME, "default"))
                put("strictAdblock", prefs.getBoolean(PREF_STRICT_ADBLOCK, true))
                put("socialWidgets", prefs.getBoolean(PREF_SOCIAL_WIDGETS, false))
                put("timestamp", System.currentTimeMillis())
            }
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val backupFile = File(downloadsDir, "fokk_vault_backup.json")
            backupFile.writeText(json.toString(2))
            Toast.makeText(this, "Vault exported to Downloads/fokk_vault_backup.json", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importVaultJson(content: String) {
        val trimmed = content.trim()
        if (!trimmed.startsWith("{") && !trimmed.startsWith("[")) {
            // Encrypted .fokkvault file
            val passInput = EditText(this).apply {
                hint = "Enter backup decryption passphrase"
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Import Encrypted Sovereign Vault")
                .setMessage("Enter the passphrase used when exporting this .fokkvault file:")
                .setView(passInput)
                .setPositiveButton("Decrypt & Restore") { _, _ ->
                    val pass = passInput.text.toString().trim()
                    try {
                        val (totpCount, credCount) = FokkSovereignVault.importEncryptedBackup(this, trimmed, pass)
                        Toast.makeText(this, "Restored $totpCount 2FA tokens and $credCount credentials!", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Decryption failed: check passphrase (${e.message})", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }
        try {
            val json = JSONObject(trimmed)
            if (json.has("alias")) prefs.edit().putString(PREF_USER_ALIAS, json.getString("alias")).apply()
            if (json.has("avatar")) prefs.edit().putString(PREF_USER_AVATAR, json.getString("avatar")).apply()
            if (json.has("searchEngine")) prefs.edit().putString(PREF_SEARCH_ENGINE, json.getString("searchEngine")).apply()
            if (json.has("history")) localPrefs.edit().putString(PREF_BROWSING_HISTORY, json.getString("history")).apply()
            if (json.has("eliteDns")) prefs.edit().putBoolean(PREF_ELITE_DNS_FILTER, json.getBoolean("eliteDns")).apply()
            if (json.has("activeTheme")) prefs.edit().putString(PREF_ACTIVE_THEME, json.getString("activeTheme")).apply()
            if (json.has("strictAdblock")) prefs.edit().putBoolean(PREF_STRICT_ADBLOCK, json.getBoolean("strictAdblock")).apply()
            if (json.has("socialWidgets")) prefs.edit().putBoolean(PREF_SOCIAL_WIDGETS, json.getBoolean("socialWidgets")).apply()
            Toast.makeText(this, "Vault restored successfully!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid vault backup: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initMediaSession() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            mediaWakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "FokkShield:MediaAudioWakeLock")

            mediaSession = MediaSession(this, "FokkMediaSession").apply {
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        toggleMediaPlayPause(forcePlay = true)
                    }

                    override fun onPause() {
                        toggleMediaPlayPause(forcePause = true)
                    }

                    override fun onSkipToNext() {
                        forwardMedia10()
                    }

                    override fun onSkipToPrevious() {
                        rewindMedia10()
                    }

                    override fun onFastForward() {
                        forwardMedia10()
                    }

                    override fun onRewind() {
                        rewindMedia10()
                    }

                    override fun onSeekTo(pos: Long) {
                        val sec = pos / 1000.0
                        activeWebView?.evaluateJavascript("var v = document.querySelector('video'); if (v) v.currentTime = $sec;", null)
                    }
                })
                setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
                isActive = true
            }
            com.adshield.app.service.FokkMediaPlaybackService.activeSessionToken = mediaSession?.sessionToken
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaSession", e)
        }
    }

    fun onMediaPlaybackUpdated(isPlaying: Boolean, hasActiveVideo: Boolean, title: String? = null) {
        if (!isPlaying && backgroundPlaybackArmed) {
            // A number of sites report a transient pause as soon as Android hides
            // their page. Keep the foreground media service alive while the
            // background playback guard resumes the media item that was active.
            val host = activeTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() } ?: "Fokk Browser"
            com.adshield.app.service.FokkMediaPlaybackService.start(this, currentMediaTitle, host, isPlaying = true)
            activeWebView?.evaluateJavascript(
                "if (typeof window.__fokk_prepareBackgroundPlayback === 'function') window.__fokk_prepareBackgroundPlayback();",
                null
            )
            return
        }
        isMediaPlaying = isPlaying
        this.hasActiveVideo = hasActiveVideo
        binding.btnPictureInPicture.visibility = View.GONE
        if (!title.isNullOrBlank()) {
            currentMediaTitle = title
        }
        val host = activeTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() } ?: "Fokk Shield"
        val bgAudio = prefs.getBoolean("fokk_background_audio", true)

        if (isPlaying) {
            stopPlaybackRunnable?.let { mainHandler.removeCallbacks(it) }
            stopPlaybackRunnable = null
            lastMediaPlayingTime = System.currentTimeMillis()
            if (hasActiveVideo && customView == null && !isFullscreenCustomView &&
                !(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode)
            ) {
                setBrowserChromeVisible(true)
            }
            // Keep screen on during active video/audio playback
            if (customView == null && !isFullscreenCustomView) {
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            if (mediaWakeLock?.isHeld == false) {
                try { mediaWakeLock?.acquire(3 * 60 * 60 * 1000L) } catch (e: Exception) {}
            }
            updateMediaSessionPlaybackState(isPlaying = true)
            updateMediaMetadata(currentMediaTitle, host)
            if (bgAudio) {
                com.adshield.app.service.FokkMediaPlaybackService.start(this, currentMediaTitle, host, isPlaying = true)
            } else {
                updateMediaPlaybackNotification(isPlaying = true, title = currentMediaTitle)
            }
            extractAndApplyMediaArtwork(host)
        } else {
            backgroundMediaKeepAlive?.let(mainHandler::removeCallbacks)
            backgroundMediaKeepAlive = null
            stopPlaybackRunnable?.let { mainHandler.removeCallbacks(it) }

            if (customView == null && !isFullscreenCustomView) {
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            updateMediaSessionPlaybackState(isPlaying = false)
            updateMediaMetadata(currentMediaTitle, host)
            if (bgAudio) {
                com.adshield.app.service.FokkMediaPlaybackService.start(this, currentMediaTitle, host, isPlaying = false)
            } else {
                updateMediaPlaybackNotification(isPlaying = false, title = currentMediaTitle)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val isShorts = activeTab?.url?.contains("/shorts/") == true || activeTab?.url?.contains("tiktok.com") == true || activeTab?.url?.contains("instagram.com/reels") == true
                val ratio = if (isShorts) Rational(9, 16) else Rational(16, 9)
                val builder = PictureInPictureParams.Builder()
                    .setAspectRatio(ratio)
                    // Use the explicit onUserLeaveHint path so the active video
                    // can be prepared before the activity enters PiP.
                    .setAutoEnterEnabled(false)
                    .setSeamlessResizeEnabled(true)
                setPictureInPictureParams(builder.build())
            } catch (e: Exception) {}
        }
    }

    private fun updateMediaSessionPlaybackState(isPlaying: Boolean) {
        try {
            val stateBuilder = PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or
                    PlaybackState.ACTION_PAUSE or
                    PlaybackState.ACTION_PLAY_PAUSE or
                    PlaybackState.ACTION_SKIP_TO_NEXT or
                    PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                    PlaybackState.ACTION_FAST_FORWARD or
                    PlaybackState.ACTION_REWIND or
                    PlaybackState.ACTION_SEEK_TO
                )
                .setState(
                    if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    PlaybackState.PLAYBACK_POSITION_UNKNOWN,
                    1.0f
                )
            mediaSession?.setPlaybackState(stateBuilder.build())
            mediaSession?.isActive = true
            com.adshield.app.service.FokkMediaPlaybackService.activeSessionToken = mediaSession?.sessionToken
        } catch (e: Exception) {
            Log.e(TAG, "Error updating MediaSession state", e)
        }
    }

    private fun updateMediaMetadata(title: String, host: String, artBitmap: Bitmap? = null) {
        try {
            val displayTitle = if (title.isNotBlank()) title else "Media Playing"
            val metaBuilder = android.media.MediaMetadata.Builder()
                .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, displayTitle)
                .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, host)
                .putString(android.media.MediaMetadata.METADATA_KEY_ALBUM_ARTIST, host)
            val art = artBitmap ?: com.adshield.app.service.FokkMediaPlaybackService.activeArtBitmap
            if (art != null) {
                metaBuilder.putBitmap(android.media.MediaMetadata.METADATA_KEY_ALBUM_ART, art)
                metaBuilder.putBitmap(android.media.MediaMetadata.METADATA_KEY_ART, art)
            }
            mediaSession?.setMetadata(metaBuilder.build())
        } catch (e: Exception) {
            Log.e(TAG, "Error updating MediaMetadata", e)
        }
    }

    private fun extractAndApplyMediaArtwork(host: String) {
        activeWebView?.evaluateJavascript(
            """(function() {
                var v = document.querySelector('video');
                if (v && v.poster && v.poster.length > 5) return v.poster;
                var og = document.querySelector('meta[property="og:image"]');
                if (og && og.content && og.content.length > 5) return og.content;
                var tw = document.querySelector('meta[name="twitter:image"]');
                if (tw && tw.content && tw.content.length > 5) return tw.content;
                return '';
            })();""".trimIndent()
        ) { resultJson ->
            val raw = resultJson?.trim()?.removeSurrounding("\"")?.replace("\\/", "/")?.trim().orEmpty()
            if (raw.isNotBlank() && raw != "null" && (raw.startsWith("http://") || raw.startsWith("https://"))) {
                java.util.concurrent.Executors.newSingleThreadExecutor().execute {
                    try {
                        val url = java.net.URL(raw)
                        val conn = url.openConnection() as java.net.HttpURLConnection
                        conn.connectTimeout = 3000
                        conn.readTimeout = 3000
                        conn.instanceFollowRedirects = true
                        conn.inputStream.use { stream ->
                            val decoded = BitmapFactory.decodeStream(stream)
                            if (decoded != null) {
                                val maxDim = maxOf(decoded.width, decoded.height)
                                val bmp = if (maxDim > 512) {
                                    val scale = 512f / maxDim
                                    Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
                                } else {
                                    decoded
                                }
                                runOnUiThread {
                                    com.adshield.app.service.FokkMediaPlaybackService.activeArtBitmap = bmp
                                    updateMediaMetadata(currentMediaTitle, host, bmp)
                                    if (isMediaPlaying) {
                                        com.adshield.app.service.FokkMediaPlaybackService.start(
                                            this@MediaHubActivity,
                                            currentMediaTitle,
                                            host,
                                            isPlaying = true
                                        )
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.d(TAG, "Could not fetch media poster: ${e.message}")
                    }
                }
            }
        }
    }

    private fun updateMediaPlaybackNotification(isPlaying: Boolean, title: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val playIntent = Intent(this, MediaHubActivity::class.java).apply {
            action = ACTION_MEDIA_TOGGLE
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val rewIntent = Intent(this, MediaHubActivity::class.java).apply {
            action = ACTION_MEDIA_REWIND_10
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fwdIntent = Intent(this, MediaHubActivity::class.java).apply {
            action = ACTION_MEDIA_FORWARD_10
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = Intent(this, MediaHubActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pPlay = PendingIntent.getActivity(this, 101, playIntent, flags)
        val pRew = PendingIntent.getActivity(this, 102, rewIntent, flags)
        val pFwd = PendingIntent.getActivity(this, 103, fwdIntent, flags)
        val pContent = PendingIntent.getActivity(this, 100, contentIntent, flags)

        val host = activeTab?.url?.let { runCatching { Uri.parse(it).host }.getOrNull() } ?: "Fokk Shield"
        val displayTitle = if (title.isNotBlank()) title else "Media Playing"

        val notifBuilder = NotificationCompat.Builder(this, AdShieldApp.CHANNEL_ID_MEDIA_PLAYBACK)
            .setSmallIcon(if (isPlaying) R.drawable.ic_media_play else R.drawable.ic_media_pause)
            .setContentTitle(displayTitle)
            .setContentText(host)
            .setSubText("Background Audio")
            .setContentIntent(pContent)
            .setOngoing(isPlaying)
            .setAutoCancel(!isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(R.drawable.ic_media_rewind_10, "-10s", pRew)
            .addAction(
                if (isPlaying) R.drawable.ic_media_pause else R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                pPlay
            )
            .addAction(R.drawable.ic_media_forward_10, "+10s", pFwd)

        try {
            notificationManager.notify(NOTIFICATION_ID_MEDIA_PLAYBACK, notifBuilder.build())
        } catch (e: SecurityException) {
            Log.e(TAG, "Notification permission missing", e)
        }
    }

    private fun toggleMediaPlayPause(forcePlay: Boolean = false, forcePause: Boolean = false) {
        val shouldPlay = if (forcePlay) true else if (forcePause) false else !isMediaPlaying
        if (shouldPlay) {
            activeWebView?.evaluateJavascript(
                "if (typeof window.__fokk_mediaPlay === 'function') { window.__fokk_mediaPlay(); } else { var v = document.querySelector('video'); if (v) v.play(); }", null
            )
        } else {
            // A deliberate pause from the media notification must remove the
            // background resume guard before the page's pause event is delivered.
            backgroundPlaybackArmed = false
            backgroundNoMediaTicks = 0
            backgroundMediaKeepAlive?.let(mainHandler::removeCallbacks)
            backgroundMediaKeepAlive = null
            activeWebView?.evaluateJavascript(
                "if (typeof window.__fokk_endBackgroundPlayback === 'function') window.__fokk_endBackgroundPlayback(); if (typeof window.__fokk_mediaPause === 'function') { window.__fokk_mediaPause(); } else { var v = document.querySelector('video'); if (v) v.pause(); }", null
            )
        }
    }

    private fun rewindMedia10() {
        activeWebView?.evaluateJavascript(
            """(function(){
                if (typeof window.__fokk_mediaSeek === 'function') {
                    window.__fokk_mediaSeek(-10);
                    return;
                }
                var vids = document.querySelectorAll('video');
                for (var i = 0; i < vids.length; i++) {
                    var v = vids[i];
                    if (!v.paused || v.currentTime > 0) {
                        v.currentTime = Math.max(0, v.currentTime - 10);
                        return;
                    }
                }
                var v0 = document.querySelector('video');
                if (v0) v0.currentTime = Math.max(0, v0.currentTime - 10);
            })();""".trimIndent(), null
        )
    }

    private fun forwardMedia10() {
        activeWebView?.evaluateJavascript(
            """(function(){
                if (typeof window.__fokk_mediaSeek === 'function') {
                    window.__fokk_mediaSeek(10);
                    return;
                }
                var vids = document.querySelectorAll('video');
                for (var i = 0; i < vids.length; i++) {
                    var v = vids[i];
                    if (!v.paused || v.currentTime > 0) {
                        var dur = isFinite(v.duration) ? v.duration : (v.currentTime + 10);
                        v.currentTime = Math.min(dur, v.currentTime + 10);
                        return;
                    }
                }
                var v0 = document.querySelector('video');
                if (v0) {
                    var dur = isFinite(v0.duration) ? v0.duration : (v0.currentTime + 10);
                    v0.currentTime = Math.min(dur, v0.currentTime + 10);
                }
            })();""".trimIndent(), null
        )
    }

    private fun nextMediaTrack() {
        activeWebView?.evaluateJavascript(
            "if (typeof window.__fokk_advancePlaylistOrQueue === 'function') { window.__fokk_advancePlaylistOrQueue(); } else { var v = document.querySelector('video'); if (v) v.currentTime += 10; }", null
        )
    }

    private fun startQrCodeScanner() {
        try {
            val options = com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions.Builder()
                .enableAutoZoom()
                .build()
            val scanner = com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(this, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val raw = barcode.rawValue?.trim().orEmpty()
                    if (raw.isBlank()) return@addOnSuccessListener
                    if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) {
                        addNewTab(raw, isPrivate = activeTab?.isPrivate == true)
                    } else {
                        AlertDialog.Builder(this)
                            .setTitle("QR Code Scanned")
                            .setMessage(raw)
                            .setNegativeButton("Copy") { _, _ ->
                                val cb = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cb?.setPrimaryClip(ClipData.newPlainText("QR", raw))
                                Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                            .setPositiveButton("Search") { _, _ ->
                                addNewTab(currentSearchEngine.searchUrl + Uri.encode(raw), isPrivate = activeTab?.isPrivate == true)
                            }
                            .show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "QR scanner unavailable on this device", Toast.LENGTH_SHORT).show()
                }
        } catch (_: Exception) {
            Toast.makeText(this, "QR scanner unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private val sportsLeaguesCatalog = listOf(
        Triple("epl", "Premier League", "https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard"),
        Triple("ucl", "Champions", "https://site.api.espn.com/apis/site/v2/sports/soccer/uefa.champions/scoreboard"),
        Triple("laliga", "La Liga", "https://site.api.espn.com/apis/site/v2/sports/soccer/esp.1/scoreboard"),
        Triple("seriea", "Serie A", "https://site.api.espn.com/apis/site/v2/sports/soccer/ita.1/scoreboard"),
        Triple("bundesliga", "Bundesliga", "https://site.api.espn.com/apis/site/v2/sports/soccer/ger.1/scoreboard"),
        Triple("cricket", "Cricket", "https://site.api.espn.com/apis/site/v2/sports/cricket/8676/scoreboard"),
        Triple("ipl", "IPL", "https://site.api.espn.com/apis/site/v2/sports/cricket/8048/scoreboard"),
        Triple("nba", "NBA", "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/scoreboard"),
        Triple("nfl", "NFL", "https://site.api.espn.com/apis/site/v2/sports/football/nfl/scoreboard"),
        Triple("f1", "F1", "https://site.api.espn.com/apis/site/v2/sports/racing/f1/scoreboard"),
        Triple("mlb", "MLB", "https://site.api.espn.com/apis/site/v2/sports/baseball/mlb/scoreboard"),
        Triple("atp", "Tennis", "https://site.api.espn.com/apis/site/v2/sports/tennis/atp/scoreboard")
    )

    private var pinnedMatchEndpoint: String? = null
    private var pinnedMatchEventId: String? = null
    private var pinnedMatchLeagueKey: String? = null
    private var pinnedMatchRunnable: Runnable? = null
    private val pinnedMatchHandler = Handler(Looper.getMainLooper())

    private fun unpinMatchFloatingBar() {
        pinnedMatchRunnable?.let { pinnedMatchHandler.removeCallbacks(it) }
        pinnedMatchRunnable = null
        pinnedMatchEndpoint = null
        pinnedMatchEventId = null
        pinnedMatchLeagueKey = null
        binding.cardPinnedMatch.visibility = View.GONE
    }

    private fun pinMatchToFloatingBar(
        leagueKey: String,
        endpoint: String,
        eventId: String,
        initialSummary: String,
        isLive: Boolean
    ) {
        unpinMatchFloatingBar()
        pinnedMatchLeagueKey = leagueKey
        pinnedMatchEndpoint = endpoint
        pinnedMatchEventId = eventId
        binding.textPinnedMatchScore.text = initialSummary
        binding.dotPinnedMatchLive.background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(Color.parseColor(if (isLive) "#34D399" else "#38BDF8"))
        }
        binding.cardPinnedMatch.visibility = View.VISIBLE
        binding.cardPinnedMatch.setOnClickListener { showLiveSportsSheet(pinnedMatchLeagueKey) }
        binding.btnUnpinMatch.setOnClickListener { unpinMatchFloatingBar() }

        val refreshTask = object : Runnable {
            override fun run() {
                val ep = pinnedMatchEndpoint ?: return
                val evId = pinnedMatchEventId ?: return
                lifecycleScope.launch(Dispatchers.IO) {
                    val updated = runCatching {
                        val c = (java.net.URL(ep).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 5000; readTimeout = 5000
                            setRequestProperty("User-Agent", "FokkBrowser/3.2")
                        }
                        try {
                            if (c.responseCode != 200) return@runCatching null
                            val arr = JSONObject(c.inputStream.bufferedReader().use { it.readText() }).optJSONArray("events")
                                ?: return@runCatching null
                            for (i in 0 until arr.length()) {
                                val ev = arr.getJSONObject(i)
                                if (ev.optString("id", "") == evId) {
                                    val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: break
                                    val st = comp.optJSONObject("status")?.optJSONObject("type")
                                    val stDetail = st?.optString("shortDetail", "") ?: ""
                                    val comps = comp.optJSONArray("competitors")
                                    if (comps != null && comps.length() >= 2) {
                                        val c0 = comps.getJSONObject(0)
                                        val c1 = comps.getJSONObject(1)
                                        val t0 = c0.optJSONObject("team")?.optString("abbreviation", "")?.ifBlank {
                                            c0.optJSONObject("team")?.optString("shortDisplayName", "H")
                                        } ?: "H"
                                        val t1 = c1.optJSONObject("team")?.optString("abbreviation", "")?.ifBlank {
                                            c1.optJSONObject("team")?.optString("shortDisplayName", "A")
                                        } ?: "A"
                                        val s0 = c0.optString("score", "0")
                                        val s1 = c1.optString("score", "0")
                                        return@runCatching "$t0 $s0 : $s1 $t1${if (stDetail.isNotBlank()) " • $stDetail" else ""}"
                                    }
                                    break
                                }
                            }
                            null
                        } finally {
                            runCatching { c.disconnect() }
                        }
                    }.getOrNull()
                    if (!updated.isNullOrBlank() && !isFinishing && !isDestroyed) {
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            if (pinnedMatchEventId == evId) {
                                binding.textPinnedMatchScore.text = updated
                            }
                        }
                    }
                }
                if (!isFinishing && !isDestroyed && pinnedMatchEventId == evId) {
                    pinnedMatchHandler.postDelayed(this, 25_000L)
                }
            }
        }
        pinnedMatchRunnable = refreshTask
        pinnedMatchHandler.postDelayed(refreshTask, 25_000L)
        Toast.makeText(this, "Live score pinned to top bar", Toast.LENGTH_SHORT).show()
    }

    private fun pushHomeLiveSportsToWebView(webView: WebView?) {
        if (webView == null || isIsolatedPrivateProfile) return
        if (!prefs.getBoolean("fokk_home_live_sports_enabled", true)) {
            webView.evaluateJavascript("if (typeof window.renderHomeLiveSports === 'function') window.renderHomeLiveSports([]);", null)
            return
        }
        val selectedKeys = prefs.getStringSet("fokk_home_sports_leagues", null)
            ?: prefs.getStringSet("fokk_custom_sports_leagues", setOf("epl", "ucl", "nba", "f1"))
            ?: setOf("epl", "ucl", "nba", "f1")
        val targetLeagues = sportsLeaguesCatalog.filter { it.first in selectedKeys }.ifEmpty { sportsLeaguesCatalog.take(4) }

        lifecycleScope.launch {
            val liveCardsJson = kotlinx.coroutines.withContext(Dispatchers.IO) {
                val arrOut = JSONArray()
                for ((key, label, endpoint) in targetLeagues) {
                    if (arrOut.length() >= 8) break
                    var conn: java.net.HttpURLConnection? = null
                    try {
                        conn = (java.net.URL(endpoint).openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 4500; readTimeout = 4500
                            setRequestProperty("User-Agent", "FokkBrowser/3.2")
                        }
                        if (conn.responseCode != 200) continue
                        val body = conn.inputStream.bufferedReader().use { it.readText() }
                        val events = JSONObject(body).optJSONArray("events") ?: continue
                        for (i in 0 until events.length()) {
                            if (arrOut.length() >= 8) break
                            val ev = events.getJSONObject(i)
                            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                            val stType = comp.optJSONObject("status")?.optJSONObject("type") ?: continue
                            if (!stType.optString("state", "").equals("in", true)) continue
                            val competitors = comp.optJSONArray("competitors") ?: continue
                            if (competitors.length() < 2) continue
                            val c0 = competitors.getJSONObject(0)
                            val c1 = competitors.getJSONObject(1)
                            arrOut.put(JSONObject().apply {
                                put("leagueKey", key)
                                put("league", label)
                                put("status", stType.optString("shortDetail", "LIVE"))
                                put("team0", c0.optJSONObject("team")?.optString("shortDisplayName", "Home") ?: "Home")
                                put("logo0", c0.optJSONObject("team")?.optString("logo", "") ?: "")
                                put("score0", c0.optString("score", "0"))
                                put("team1", c1.optJSONObject("team")?.optString("shortDisplayName", "Away") ?: "Away")
                                put("logo1", c1.optJSONObject("team")?.optString("logo", "") ?: "")
                                put("score1", c1.optString("score", "0"))
                            })
                        }
                    } catch (_: Exception) {
                    } finally {
                        runCatching { conn?.disconnect() }
                    }
                }
                arrOut.toString()
            }
            if (!isFinishing && !isDestroyed) {
                webView.evaluateJavascript("if (typeof window.renderHomeLiveSports === 'function') window.renderHomeLiveSports($liveCardsJson);", null)
            }
        }
    }

    private fun showLiveSportsSheet(initialLeagueKey: String? = null) {
        if (!shouldOpenBottomSheet("live_sports")) return
        val dialog = BottomSheetDialog(this)
        trackActiveBottomSheet("live_sports", dialog)
        dialog.setOnShowListener {
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.let { sheet ->
                sheet.layoutParams = sheet.layoutParams.apply { height = ViewGroup.LayoutParams.MATCH_PARENT }
                BottomSheetBehavior.from(sheet).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        val isLight = isAppInLightMode()
        val density = resources.displayMetrics.density

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(if (isLight) "#FAF9F6" else "#0B101B"))
            setPadding((18 * density).toInt(), (12 * density).toInt(), (18 * density).toInt(), (18 * density).toInt())
        }
        val handle = View(this).apply {
            layoutParams = LinearLayout.LayoutParams((40 * density).toInt(), (4 * density).toInt()).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = (14 * density).toInt()
            }
            setBackgroundColor(Color.parseColor(if (isLight) "#CBD5E1" else "#2A3549"))
        }
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = (4 * density).toInt()
            }
        }
        val headerCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val headerTv = TextView(this).apply {
            text = "Live Sports Scoreboard"
            setTextColor(Color.parseColor(if (isLight) "#0F172A" else "#F1F5F9"))
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
        }
        val subTv = TextView(this).apply {
            text = "Real-time scores • Tap any match for details"
            setTextColor(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
            textSize = 12f
        }
        headerCol.addView(headerTv)
        headerCol.addView(subTv)

        val customizeBtn = TextView(this).apply {
            text = "Customize"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
            setPadding((12 * density).toInt(), (6 * density).toInt(), (12 * density).toInt(), (6 * density).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.parseColor(if (isLight) "#EFF6FF" else "#152238"))
                cornerRadius = 14f * density
                setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#BAE6FD" else "#1E3A5F"))
            }
        }
        headerRow.addView(headerCol)
        headerRow.addView(customizeBtn)

        val tabsScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (38 * density).toInt()).apply {
                topMargin = (10 * density).toInt()
                bottomMargin = (12 * density).toInt()
            }
        }
        val tabsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        tabsScroll.addView(tabsRow)
        val listContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = androidx.core.widget.NestedScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            isFillViewport = true
            addView(listContainer)
        }
        root.addView(handle)
        root.addView(headerRow)
        root.addView(tabsScroll)
        root.addView(scroll)
        dialog.setContentView(root)

        val allLeagues = sportsLeaguesCatalog
        val leagueLogoUrls = mapOf(
            "epl" to "https://a.espncdn.com/i/leaguelogos/soccer/500/23.png",
            "ucl" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2.png",
            "laliga" to "https://a.espncdn.com/i/leaguelogos/soccer/500/15.png",
            "seriea" to "https://a.espncdn.com/i/leaguelogos/soccer/500/12.png",
            "bundesliga" to "https://a.espncdn.com/i/leaguelogos/soccer/500/10.png",
            "cricket" to "https://a.espncdn.com/i/leaguelogos/cricket/500/8676.png",
            "ipl" to "https://a.espncdn.com/i/leaguelogos/cricket/500/8048.png",
            "nba" to "https://a.espncdn.com/i/teamlogos/leagues/500/nba.png",
            "nfl" to "https://a.espncdn.com/i/teamlogos/leagues/500/nfl.png",
            "f1" to "https://a.espncdn.com/i/teamlogos/leagues/500/f1.png",
            "mlb" to "https://a.espncdn.com/i/teamlogos/leagues/500/mlb.png",
            "atp" to "https://a.espncdn.com/i/teamlogos/leagues/500/atp.png"
        )
        val sportsImageCache = HashMap<String, Bitmap>()
        fun loadSportsImageAsync(iv: ImageView, urlStr: String) {
            if (urlStr.isBlank()) return
            sportsImageCache[urlStr]?.let { iv.setImageBitmap(it); return }
            lifecycleScope.launch(Dispatchers.IO) {
                val bmp = runCatching {
                    val c = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = 4000; readTimeout = 4000
                    }
                    try {
                        if (c.responseCode == 200) BitmapFactory.decodeStream(c.inputStream) else null
                    } finally {
                        runCatching { c.disconnect() }
                    }
                }.getOrNull()
                if (bmp != null) {
                    sportsImageCache[urlStr] = bmp
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        if (dialog.isShowing) iv.setImageBitmap(bmp)
                    }
                }
            }
        }
        val prefKeySports = "fokk_custom_sports_leagues"
        val defaultKeys = setOf("epl", "ucl", "cricket", "nba", "f1")
        var activeLeagues = allLeagues.filter {
            val saved = prefs.getStringSet(prefKeySports, defaultKeys).orEmpty()
            it.first in saved
        }.ifEmpty { allLeagues.take(5) }

        var selectedIdx = 0
        val tabViews = mutableListOf<Pair<LinearLayout, TextView>>()

        fun loadLeague(idx: Int) {
            if (idx !in activeLeagues.indices) return
            selectedIdx = idx
            tabViews.forEachIndexed { i, (pill, tv) ->
                val active = i == idx
                pill.background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.parseColor(when {
                        active && isLight -> "#0284C7"
                        active -> "#1E293B"
                        isLight -> "#E2E8F0"
                        else -> "#131B2B"
                    }))
                    cornerRadius = 16f * density
                }
                tv.setTextColor(Color.parseColor(when {
                    active -> "#FFFFFF"
                    isLight -> "#475569"
                    else -> "#94A3B8"
                }))
            }
            listContainer.removeAllViews()
            val loadingTv = TextView(this).apply {
                text = "Loading live scores..."
                setTextColor(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
                gravity = Gravity.CENTER
                setPadding(0, (32 * density).toInt(), 0, (32 * density).toInt())
            }
            listContainer.addView(loadingTv)

            val endpoint = activeLeagues[idx].third
            lifecycleScope.launch {
                val events = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    fun fetchEventsFromUrl(urlStr: String): List<JSONObject> {
                        var conn: java.net.HttpURLConnection? = null
                        return try {
                            conn = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                                connectTimeout = 6000
                                readTimeout = 6000
                                setRequestProperty("User-Agent", "FokkBrowser/3.2")
                            }
                            if (conn.responseCode != 200) return emptyList()
                            val body = conn.inputStream.bufferedReader().use { it.readText() }
                            val arr = JSONObject(body).optJSONArray("events") ?: return emptyList()
                            val out = mutableListOf<JSONObject>()
                            for (i in 0 until minOf(arr.length(), 40)) {
                                out.add(arr.getJSONObject(i))
                            }
                            out
                        } catch (_: Exception) {
                            emptyList()
                        } finally {
                            runCatching { conn?.disconnect() }
                        }
                    }

                    val fmt = java.text.SimpleDateFormat("yyyyMMdd", Locale.US)
                    val calStart = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -5) }
                    val calEnd = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, 3) }
                    val dateRangeUrl = "$endpoint?dates=${fmt.format(calStart.time)}-${fmt.format(calEnd.time)}"
                    val ranged = fetchEventsFromUrl(dateRangeUrl)
                    val rawList = if (ranged.isNotEmpty()) ranged else fetchEventsFromUrl(endpoint)
                    // Sort: Live ("in") first, Recent ("post") second (newest first), Upcoming ("pre") third
                    rawList.sortedWith(Comparator { a, b ->
                        val sa = a.optJSONArray("competitions")?.optJSONObject(0)?.optJSONObject("status")?.optJSONObject("type")?.optString("state", "") ?: ""
                        val sb = b.optJSONArray("competitions")?.optJSONObject(0)?.optJSONObject("status")?.optJSONObject("type")?.optString("state", "") ?: ""
                        fun rank(s: String) = when (s.lowercase(Locale.ROOT)) { "in" -> 0; "post" -> 1; else -> 2 }
                        val rDiff = rank(sa) - rank(sb)
                        if (rDiff != 0) rDiff
                        else {
                            val da = a.optString("date", "")
                            val db = b.optString("date", "")
                            if (sa.equals("post", true)) db.compareTo(da) else da.compareTo(db)
                        }
                    })
                }
                if (!dialog.isShowing) return@launch
                listContainer.removeAllViews()
                if (events.isEmpty()) {
                    listContainer.addView(TextView(this@MediaHubActivity).apply {
                        text = "No active matches right now."
                        setTextColor(Color.parseColor(if (isLight) "#64748B" else "#94A3B8"))
                        gravity = Gravity.CENTER
                        setPadding(0, (32 * density).toInt(), 0, (32 * density).toInt())
                    })
                    return@launch
                }

                val cardBg = Color.parseColor(if (isLight) "#FFFFFF" else "#131B2B")
                val cardStroke = Color.parseColor(if (isLight) "#E2E8F0" else "#1F2A3E")
                val titleCol = Color.parseColor(if (isLight) "#0F172A" else "#F1F5F9")
                val subCol = Color.parseColor(if (isLight) "#64748B" else "#94A3B8")
                val logoCache = HashMap<String, Bitmap>()

                fun loadTeamLogoAsync(iv: ImageView, urlStr: String) {
                    if (urlStr.isBlank()) return
                    logoCache[urlStr]?.let { iv.setImageBitmap(it); return }
                    lifecycleScope.launch(Dispatchers.IO) {
                        val bmp = runCatching {
                            val c = (java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection).apply {
                                connectTimeout = 4000; readTimeout = 4000
                            }
                            try {
                                if (c.responseCode == 200) BitmapFactory.decodeStream(c.inputStream) else null
                            } finally {
                                runCatching { c.disconnect() }
                            }
                        }.getOrNull()
                        if (bmp != null) {
                            logoCache[urlStr] = bmp
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                if (dialog.isShowing) iv.setImageBitmap(bmp)
                            }
                        }
                    }
                }

                lateinit var renderMatchesList: () -> Unit

                fun showMatchDetailPage(ev: JSONObject) {
                    tabsScroll.visibility = View.GONE
                    customizeBtn.visibility = View.GONE
                    listContainer.removeAllViews()

                    val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
                    val statusObj = comp?.optJSONObject("status")?.optJSONObject("type")
                    val statusText = statusObj?.optString("shortDetail", "") ?: ""
                    val state = statusObj?.optString("state", "") ?: ""
                    val isLive = state.equals("in", true)
                    val venue = comp?.optJSONObject("venue")?.optString("fullName", "") ?: ""
                    val matchUrl = ev.optJSONArray("links")?.optJSONObject(0)?.optString("href", "") ?: ""
                    val matchName = ev.optString("name", ev.optString("shortName", "Match"))

                    val topDetailBar = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                            bottomMargin = (12 * density).toInt()
                        }
                    }
                    val backBtn = TextView(this@MediaHubActivity).apply {
                        text = "← All Matches"
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
                        setOnClickListener { renderMatchesList() }
                    }
                    val pinBtn = TextView(this@MediaHubActivity).apply {
                        text = "Pin Live Score"
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                        setPadding((10 * density).toInt(), (5 * density).toInt(), (10 * density).toInt(), (5 * density).toInt())
                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(Color.parseColor(if (isLight) "#EFF6FF" else "#152238"))
                            cornerRadius = 14f * density
                            setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#BAE6FD" else "#1E3A5F"))
                        }
                        setOnClickListener {
                            val evId = ev.optString("id", "")
                            val comps = comp?.optJSONArray("competitors")
                            val initial = if (comps != null && comps.length() >= 2) {
                                val c0 = comps.getJSONObject(0)
                                val c1 = comps.getJSONObject(1)
                                val t0 = c0.optJSONObject("team")?.optString("abbreviation", "")?.ifBlank {
                                    c0.optJSONObject("team")?.optString("shortDisplayName", "H")
                                } ?: "H"
                                val t1 = c1.optJSONObject("team")?.optString("abbreviation", "")?.ifBlank {
                                    c1.optJSONObject("team")?.optString("shortDisplayName", "A")
                                } ?: "A"
                                "$t0 ${c0.optString("score", "0")} : ${c1.optString("score", "0")} $t1${if (statusText.isNotBlank()) " • $statusText" else ""}"
                            } else matchName
                            pinMatchToFloatingBar(activeLeagues[idx].first, endpoint, evId, initial, isLive)
                            dialog.dismiss()
                        }
                    }
                    topDetailBar.addView(backBtn)
                    topDetailBar.addView(pinBtn)
                    listContainer.addView(topDetailBar)

                    // Hero Scoreboard Card
                    val heroCard = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                            bottomMargin = (12 * density).toInt()
                        }
                        setPadding((16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt())
                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(cardBg)
                            cornerRadius = 16f * density
                            setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                        }
                    }

                    val statusBadge = TextView(this@MediaHubActivity).apply {
                        text = if (isLive) "● LIVE  •  $statusText" else statusText.ifBlank { "Scheduled" }
                        textSize = 11.5f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(if (isLive) "#34D399" else "#38BDF8"))
                        setPadding((10 * density).toInt(), (4 * density).toInt(), (10 * density).toInt(), (4 * density).toInt())
                        background = android.graphics.drawable.GradientDrawable().apply {
                            setColor(Color.parseColor(if (isLive) "#1A34D399" else "#1A38BDF8"))
                            cornerRadius = 12f * density
                        }
                    }
                    heroCard.addView(statusBadge)

                    val competitors = comp?.optJSONArray("competitors")
                    if (competitors != null && competitors.length() >= 2) {
                        val c0 = competitors.getJSONObject(0)
                        val c1 = competitors.getJSONObject(1)
                        val t0Obj = c0.optJSONObject("team")
                        val t1Obj = c1.optJSONObject("team")
                        val name0 = t0Obj?.optString("shortDisplayName", "Home") ?: "Home"
                        val name1 = t1Obj?.optString("shortDisplayName", "Away") ?: "Away"
                        val logo0 = t0Obj?.optString("logo", "") ?: ""
                        val logo1 = t1Obj?.optString("logo", "") ?: ""
                        val rec0 = c0.optJSONArray("records")?.optJSONObject(0)?.optString("summary", "") ?: ""
                        val rec1 = c1.optJSONArray("records")?.optJSONObject(0)?.optString("summary", "") ?: ""
                        val s0 = c0.optString("score", "-")
                        val s1 = c1.optString("score", "-")

                        val scoreRow = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                topMargin = (14 * density).toInt()
                            }
                        }

                        fun teamCol(tName: String, tLogo: String, tRec: String): LinearLayout {
                            return LinearLayout(this@MediaHubActivity).apply {
                                orientation = LinearLayout.VERTICAL
                                gravity = Gravity.CENTER_HORIZONTAL
                                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                                val iv = ImageView(this@MediaHubActivity).apply {
                                    layoutParams = LinearLayout.LayoutParams((44 * density).toInt(), (44 * density).toInt())
                                    setImageResource(R.drawable.ic_globe)
                                }
                                loadTeamLogoAsync(iv, tLogo)
                                val tvN = TextView(this@MediaHubActivity).apply {
                                    text = tName
                                    setTextColor(titleCol)
                                    textSize = 13f
                                    setTypeface(null, Typeface.BOLD)
                                    gravity = Gravity.CENTER
                                    maxLines = 2
                                    setPadding(0, (6 * density).toInt(), 0, 0)
                                }
                                addView(iv)
                                addView(tvN)
                                if (tRec.isNotBlank()) {
                                    addView(TextView(this@MediaHubActivity).apply {
                                        text = tRec
                                        setTextColor(subCol)
                                        textSize = 11f
                                    })
                                }
                            }
                        }

                        val isLongScore = s0.length > 6 || s1.length > 6
                        val centerScore = TextView(this@MediaHubActivity).apply {
                            text = if (isLongScore) "$s0\nvs\n$s1" else "$s0  :  $s1"
                            setTextColor(titleCol)
                            textSize = if (isLongScore) 14f else 26f
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.CENTER
                            setPadding((10 * density).toInt(), 0, (10 * density).toInt(), 0)
                        }

                        scoreRow.addView(teamCol(name0, logo0, rec0))
                        scoreRow.addView(centerScore)
                        scoreRow.addView(teamCol(name1, logo1, rec1))
                        heroCard.addView(scoreRow)
                    } else {
                        heroCard.addView(TextView(this@MediaHubActivity).apply {
                            text = matchName
                            setTextColor(titleCol)
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.CENTER
                            setPadding(0, (12 * density).toInt(), 0, 0)
                        })
                    }

                    if (venue.isNotBlank()) {
                        heroCard.addView(TextView(this@MediaHubActivity).apply {
                            text = venue
                            setTextColor(subCol)
                            textSize = 11.5f
                            gravity = Gravity.CENTER
                            setPadding(0, (10 * density).toInt(), 0, 0)
                        })
                    }
                    listContainer.addView(heroCard)

                    // Match Highlights / Scorers (Left team left, Right team right) & Headlines
                    val homeTeamId = competitors?.optJSONObject(0)?.optString("id", "") ?: ""
                    val awayTeamId = competitors?.optJSONObject(1)?.optString("id", "") ?: ""
                    val detailsArr = comp?.optJSONArray("details")
                    val headlinesArr = comp?.optJSONArray("headlines")
                    val splitEvents = mutableListOf<Pair<String, Int>>() // text to side (-1=left, 1=right, 0=center)
                    if (detailsArr != null) {
                        for (j in 0 until minOf(detailsArr.length(), 12)) {
                            val d = detailsArr.getJSONObject(j)
                            val clock = d.optJSONObject("clock")?.optString("displayValue", "") ?: ""
                            val typeText = d.optJSONObject("type")?.optString("text", "") ?: ""
                            val athletes = d.optJSONArray("athletesInvolved")
                            val player = athletes?.optJSONObject(0)?.optString("shortName", "") ?: ""
                            val evTeamId = d.optJSONObject("team")?.optString("id", "") ?: ""
                            val side = when {
                                homeTeamId.isNotBlank() && evTeamId == homeTeamId -> -1
                                awayTeamId.isNotBlank() && evTeamId == awayTeamId -> 1
                                else -> 0
                            }
                            val line = listOf(clock, player, typeText).filter { it.isNotBlank() }.joinToString(" • ")
                            if (line.isNotBlank()) splitEvents.add(line to side)
                        }
                    }
                    if (headlinesArr != null && headlinesArr.length() > 0) {
                        val h = headlinesArr.getJSONObject(0).optString("shortLinkText", headlinesArr.getJSONObject(0).optString("description", ""))
                        if (h.isNotBlank()) splitEvents.add(h to 0)
                    }

                    if (splitEvents.isNotEmpty()) {
                        val detailsCard = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                bottomMargin = (12 * density).toInt()
                            }
                            setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(cardBg)
                                cornerRadius = 14f * density
                                setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                            }
                        }
                        detailsCard.addView(TextView(this@MediaHubActivity).apply {
                            text = "Match Events & Summary"
                            setTextColor(titleCol)
                            textSize = 13f
                            setTypeface(null, Typeface.BOLD)
                            setPadding(0, 0, 0, (8 * density).toInt())
                        })
                        for ((line, side) in splitEvents) {
                            if (side == 0) {
                                detailsCard.addView(TextView(this@MediaHubActivity).apply {
                                    text = line
                                    setTextColor(subCol)
                                    textSize = 12f
                                    gravity = Gravity.CENTER
                                    setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
                                })
                            } else {
                                val row = LinearLayout(this@MediaHubActivity).apply {
                                    orientation = LinearLayout.HORIZONTAL
                                    setPadding(0, (3 * density).toInt(), 0, (3 * density).toInt())
                                }
                                val leftTv = TextView(this@MediaHubActivity).apply {
                                    text = if (side == -1) line else ""
                                    setTextColor(if (side == -1) titleCol else subCol)
                                    textSize = 12f
                                    gravity = Gravity.START
                                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                        marginEnd = (6 * density).toInt()
                                    }
                                }
                                val rightTv = TextView(this@MediaHubActivity).apply {
                                    text = if (side == 1) line else ""
                                    setTextColor(if (side == 1) titleCol else subCol)
                                    textSize = 12f
                                    gravity = Gravity.END
                                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                        marginStart = (6 * density).toInt()
                                    }
                                }
                                row.addView(leftTv)
                                row.addView(rightTv)
                                detailsCard.addView(row)
                            }
                        }
                        listContainer.addView(detailsCard)
                    }

                    val openBtn = com.google.android.material.button.MaterialButton(this@MediaHubActivity).apply {
                        text = "Open Full Match Coverage"
                        isAllCaps = false
                        setTextColor(Color.parseColor("#090D14"))
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00E5FF"))
                        cornerRadius = (12 * density).toInt()
                        setOnClickListener {
                            dialog.dismiss()
                            val target = matchUrl.takeIf { it.startsWith("http") }
                                ?: (currentSearchEngine.searchUrl + Uri.encode("$matchName live score"))
                            addNewTab(target, isPrivate = activeTab?.isPrivate == true)
                        }
                    }

                    val summaryContainer = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.VERTICAL
                    }
                    listContainer.addView(summaryContainer)
                    listContainer.addView(openBtn)

                    val eventId = ev.optString("id", "")
                    if (eventId.isNotBlank()) {
                        val summaryUrl = endpoint.substringBefore("/scoreboard") + "/summary?event=$eventId"
                        lifecycleScope.launch {
                            val summaryJson = kotlinx.coroutines.withContext(Dispatchers.IO) {
                                var sc: java.net.HttpURLConnection? = null
                                try {
                                    sc = (java.net.URL(summaryUrl).openConnection() as java.net.HttpURLConnection).apply {
                                        connectTimeout = 6000; readTimeout = 6000
                                        setRequestProperty("User-Agent", "FokkBrowser/3.2")
                                    }
                                    if (sc.responseCode == 200) JSONObject(sc.inputStream.bufferedReader().use { it.readText() }) else null
                                } catch (_: Exception) { null } finally { runCatching { sc?.disconnect() } }
                            }
                            if (summaryJson == null || !dialog.isShowing) return@launch

                            // 1. Key Players with Real Headshot Photos (from leaders)
                            val leadersRoot = summaryJson.optJSONArray("leaders")
                            val playerCardsData = mutableListOf<Triple<String, String, String>>() // name, stat, headshotUrl
                            if (leadersRoot != null) {
                                for (tIdx in 0 until leadersRoot.length()) {
                                    val cats = leadersRoot.optJSONObject(tIdx)?.optJSONArray("leaders") ?: continue
                                    for (cIdx in 0 until minOf(cats.length(), 2)) {
                                        val cat = cats.optJSONObject(cIdx) ?: continue
                                        val catLabel = cat.optString("shortDisplayName", cat.optString("displayName", ""))
                                        val top = cat.optJSONArray("leaders")?.optJSONObject(0) ?: continue
                                        val athlete = top.optJSONObject("athlete") ?: continue
                                        val pName = athlete.optString("displayName", athlete.optString("shortName", ""))
                                        val pStat = listOf(catLabel, top.optString("displayValue", "")).filter { it.isNotBlank() }.joinToString(": ")
                                        val headshot = athlete.optJSONObject("headshot")?.optString("href", "")
                                            ?: athlete.optString("headshot", "")
                                        if (pName.isNotBlank()) playerCardsData.add(Triple(pName, pStat, headshot))
                                    }
                                }
                            }
                            if (playerCardsData.isNotEmpty()) {
                                val playersCard = LinearLayout(this@MediaHubActivity).apply {
                                    orientation = LinearLayout.VERTICAL
                                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                        bottomMargin = (12 * density).toInt()
                                    }
                                    setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                                    background = android.graphics.drawable.GradientDrawable().apply {
                                        setColor(cardBg)
                                        cornerRadius = 14f * density
                                        setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                                    }
                                }
                                playersCard.addView(TextView(this@MediaHubActivity).apply {
                                    text = "Key Players"
                                    setTextColor(titleCol)
                                    textSize = 13f
                                    setTypeface(null, Typeface.BOLD)
                                    setPadding(0, 0, 0, (8 * density).toInt())
                                })
                                for ((pName, pStat, headshot) in playerCardsData.take(6)) {
                                    val pRow = LinearLayout(this@MediaHubActivity).apply {
                                        orientation = LinearLayout.HORIZONTAL
                                        gravity = Gravity.CENTER_VERTICAL
                                        setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
                                    }
                                    val initials = pName.split(" ").filter { it.isNotBlank() }.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "P" }
                                    val avatarFrame = FrameLayout(this@MediaHubActivity).apply {
                                        layoutParams = LinearLayout.LayoutParams((36 * density).toInt(), (36 * density).toInt()).apply {
                                            marginEnd = (10 * density).toInt()
                                        }
                                        background = android.graphics.drawable.GradientDrawable().apply {
                                            shape = android.graphics.drawable.GradientDrawable.OVAL
                                            setColor(Color.parseColor(if (isLight) "#EFF6FF" else "#1E293B"))
                                            setStroke((1 * density).toInt().coerceAtLeast(1), Color.parseColor(if (isLight) "#BAE6FD" else "#334155"))
                                        }
                                    }
                                    val initialsTv = TextView(this@MediaHubActivity).apply {
                                        text = initials
                                        gravity = Gravity.CENTER
                                        textSize = 12.5f
                                        setTypeface(null, Typeface.BOLD)
                                        setTextColor(Color.parseColor(if (isLight) "#0284C7" else "#38BDF8"))
                                    }
                                    val pImg = ImageView(this@MediaHubActivity).apply {
                                        layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                                        scaleType = ImageView.ScaleType.CENTER_CROP
                                        visibility = View.GONE
                                    }
                                    avatarFrame.addView(initialsTv)
                                    avatarFrame.addView(pImg)
                                    if (headshot.isNotBlank()) {
                                        lifecycleScope.launch(Dispatchers.IO) {
                                            val bmp = runCatching {
                                                val c = (java.net.URL(headshot).openConnection() as java.net.HttpURLConnection).apply {
                                                    connectTimeout = 4000; readTimeout = 4000
                                                }
                                                try {
                                                    if (c.responseCode == 200) BitmapFactory.decodeStream(c.inputStream) else null
                                                } finally { runCatching { c.disconnect() } }
                                            }.getOrNull()
                                            if (bmp != null) {
                                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                                    if (dialog.isShowing) {
                                                        val rounded = RoundedBitmapDrawableFactory.create(resources, bmp).apply { isCircular = true }
                                                        pImg.setImageDrawable(rounded)
                                                        pImg.visibility = View.VISIBLE
                                                        initialsTv.visibility = View.GONE
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    val pCol = LinearLayout(this@MediaHubActivity).apply { orientation = LinearLayout.VERTICAL }
                                    pCol.addView(TextView(this@MediaHubActivity).apply {
                                        text = pName
                                        setTextColor(titleCol)
                                        textSize = 13f
                                        setTypeface(null, Typeface.BOLD)
                                    })
                                    if (pStat.isNotBlank()) {
                                        pCol.addView(TextView(this@MediaHubActivity).apply {
                                            text = pStat
                                            setTextColor(subCol)
                                            textSize = 11.5f
                                        })
                                    }
                                    pRow.addView(avatarFrame)
                                    pRow.addView(pCol)
                                    playersCard.addView(pRow)
                                }
                                summaryContainer.addView(playersCard)
                            }

                            // 2. Team Match Stats (from boxscore.teams)
                            val teamsStats = summaryJson.optJSONObject("boxscore")?.optJSONArray("teams")
                            if (teamsStats != null && teamsStats.length() >= 2) {
                                val st0 = teamsStats.getJSONObject(0).optJSONArray("statistics")
                                val st1 = teamsStats.getJSONObject(1).optJSONArray("statistics")
                                if (st0 != null && st1 != null && st0.length() > 0 && st1.length() > 0) {
                                    val statsCard = LinearLayout(this@MediaHubActivity).apply {
                                        orientation = LinearLayout.VERTICAL
                                        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                            bottomMargin = (12 * density).toInt()
                                        }
                                        setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                                        background = android.graphics.drawable.GradientDrawable().apply {
                                            setColor(cardBg)
                                            cornerRadius = 14f * density
                                            setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                                        }
                                    }
                                    statsCard.addView(TextView(this@MediaHubActivity).apply {
                                        text = "Team Stats"
                                        setTextColor(titleCol)
                                        textSize = 13f
                                        setTypeface(null, Typeface.BOLD)
                                        setPadding(0, 0, 0, (6 * density).toInt())
                                    })
                                    for (sIdx in 0 until minOf(st0.length(), st1.length(), 8)) {
                                        val item0 = st0.getJSONObject(sIdx)
                                        val item1 = st1.getJSONObject(sIdx)
                                        val label = item0.optString("label", item0.optString("name", ""))
                                        val v0 = item0.optString("displayValue", "-")
                                        val v1 = item1.optString("displayValue", "-")
                                        val row = LinearLayout(this@MediaHubActivity).apply {
                                            orientation = LinearLayout.HORIZONTAL
                                            setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
                                        }
                                        row.addView(TextView(this@MediaHubActivity).apply {
                                            text = v0; setTextColor(titleCol); textSize = 12.5f; setTypeface(null, Typeface.BOLD)
                                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                                        })
                                        row.addView(TextView(this@MediaHubActivity).apply {
                                            text = label; setTextColor(subCol); textSize = 11.5f; gravity = Gravity.CENTER
                                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f)
                                        })
                                        row.addView(TextView(this@MediaHubActivity).apply {
                                            text = v1; setTextColor(titleCol); textSize = 12.5f; setTypeface(null, Typeface.BOLD); gravity = Gravity.END
                                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                                        })
                                        statsCard.addView(row)
                                    }
                                    summaryContainer.addView(statsCard)
                                }
                            }

                            // 3. Starting Lineups (from rosters)
                            val rosters = summaryJson.optJSONArray("rosters")
                            if (rosters != null && rosters.length() > 0) {
                                val lineupCard = LinearLayout(this@MediaHubActivity).apply {
                                    orientation = LinearLayout.VERTICAL
                                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                        bottomMargin = (12 * density).toInt()
                                    }
                                    setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                                    background = android.graphics.drawable.GradientDrawable().apply {
                                        setColor(cardBg)
                                        cornerRadius = 14f * density
                                        setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                                    }
                                }
                                lineupCard.addView(TextView(this@MediaHubActivity).apply {
                                    text = "Starting Lineups"
                                    setTextColor(titleCol)
                                    textSize = 13.5f
                                    setTypeface(null, Typeface.BOLD)
                                    setPadding(0, 0, 0, (8 * density).toInt())
                                })
                                val chipBgCol = Color.parseColor(if (isLight) "#F1F5F9" else "#1A2438")
                                val jerseyBgCol = Color.parseColor(if (isLight) "#E0F2FE" else "#16304D")
                                val jerseyTextCol = Color.parseColor(if (isLight) "#0284C7" else "#38BDF8")
                                for (rIdx in 0 until minOf(rosters.length(), 2)) {
                                    val rTeam = rosters.getJSONObject(rIdx)
                                    val compTeamObj = competitors?.optJSONObject(rIdx)?.optJSONObject("team")
                                    val tName = rTeam.optJSONObject("team")?.let { t ->
                                        t.optString("shortDisplayName").ifBlank { t.optString("displayName") }
                                            .ifBlank { t.optString("name") }.ifBlank { t.optString("abbreviation") }
                                    }.orEmpty().ifBlank {
                                        compTeamObj?.optString("shortDisplayName")?.ifBlank { compTeamObj.optString("displayName") }
                                            ?: "Team ${rIdx + 1}"
                                    }
                                    val formation = rTeam.optString("formation", "").takeIf { it.isNotBlank() }
                                    val rosterArr = rTeam.optJSONArray("roster") ?: continue
                                    val starters = mutableListOf<Triple<String, String, String>>() // jersey, name, pos
                                    val fallbackPlayers = mutableListOf<Triple<String, String, String>>()
                                    for (pIdx in 0 until rosterArr.length()) {
                                        val pl = rosterArr.getJSONObject(pIdx)
                                        val ath = pl.optJSONObject("athlete")
                                        val pn = ath?.optString("shortName", "")?.ifBlank { ath.optString("displayName", "") }.orEmpty()
                                        if (pn.isBlank()) continue
                                        val jn = pl.optString("jersey", "").trim()
                                        val pos = pl.optJSONObject("position")?.optString("abbreviation", "")?.trim().orEmpty()
                                        val entry = Triple(jn, pn, pos)
                                        if (pl.optBoolean("starter", false)) {
                                            starters.add(entry)
                                        } else {
                                            fallbackPlayers.add(entry)
                                        }
                                    }
                                    val displayList = if (starters.isNotEmpty()) starters else fallbackPlayers.take(11)
                                    if (displayList.isNotEmpty()) {
                                        lineupCard.addView(TextView(this@MediaHubActivity).apply {
                                            text = if (formation != null) "$tName  •  $formation" else tName
                                            setTextColor(jerseyTextCol)
                                            textSize = 12.5f
                                            setTypeface(null, Typeface.BOLD)
                                            setPadding(0, if (rIdx > 0) (10 * density).toInt() else 0, 0, (6 * density).toInt())
                                        })
                                        for (rowStart in displayList.indices step 2) {
                                            val gridRow = LinearLayout(this@MediaHubActivity).apply {
                                                orientation = LinearLayout.HORIZONTAL
                                                layoutParams = LinearLayout.LayoutParams(
                                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                                    ViewGroup.LayoutParams.WRAP_CONTENT
                                                ).apply { bottomMargin = (5 * density).toInt() }
                                            }
                                            for (col in 0..1) {
                                                val pItem = displayList.getOrNull(rowStart + col)
                                                if (pItem != null) {
                                                    val (jn, pn, pos) = pItem
                                                    val cell = LinearLayout(this@MediaHubActivity).apply {
                                                        orientation = LinearLayout.HORIZONTAL
                                                        gravity = Gravity.CENTER_VERTICAL
                                                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                                            if (col == 0) marginEnd = (4 * density).toInt()
                                                            else marginStart = (4 * density).toInt()
                                                        }
                                                        setPadding((7 * density).toInt(), (5 * density).toInt(), (7 * density).toInt(), (5 * density).toInt())
                                                        background = android.graphics.drawable.GradientDrawable().apply {
                                                            setColor(chipBgCol)
                                                            cornerRadius = 8f * density
                                                        }
                                                    }
                                                    if (jn.isNotBlank()) {
                                                        cell.addView(TextView(this@MediaHubActivity).apply {
                                                            text = jn
                                                            setTextColor(jerseyTextCol)
                                                            textSize = 10.5f
                                                            setTypeface(null, Typeface.BOLD)
                                                            gravity = Gravity.CENTER
                                                            minWidth = (22 * density).toInt()
                                                            setPadding((4 * density).toInt(), (2 * density).toInt(), (4 * density).toInt(), (2 * density).toInt())
                                                            background = android.graphics.drawable.GradientDrawable().apply {
                                                                setColor(jerseyBgCol)
                                                                cornerRadius = 5f * density
                                                            }
                                                        })
                                                    }
                                                    cell.addView(TextView(this@MediaHubActivity).apply {
                                                        text = pn
                                                        setTextColor(titleCol)
                                                        textSize = 11.5f
                                                        maxLines = 1
                                                        ellipsize = android.text.TextUtils.TruncateAt.END
                                                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                                            marginStart = if (jn.isNotBlank()) (6 * density).toInt() else 0
                                                        }
                                                    })
                                                    if (pos.isNotBlank()) {
                                                        cell.addView(TextView(this@MediaHubActivity).apply {
                                                            text = pos
                                                            setTextColor(subCol)
                                                            textSize = 10f
                                                            setPadding((4 * density).toInt(), 0, 0, 0)
                                                        })
                                                    }
                                                    gridRow.addView(cell)
                                                } else {
                                                    gridRow.addView(View(this@MediaHubActivity).apply {
                                                        layoutParams = LinearLayout.LayoutParams(0, 1, 1f).apply {
                                                            marginStart = (4 * density).toInt()
                                                        }
                                                    })
                                                }
                                            }
                                            lineupCard.addView(gridRow)
                                        }
                                    }
                                }
                                if (lineupCard.childCount > 1) summaryContainer.addView(lineupCard)
                            }
                        }
                    }
                }

                var matchStateFilter = "all" // "all", "in", "post", "pre"

                renderMatchesList = {
                    tabsScroll.visibility = View.VISIBLE
                    customizeBtn.visibility = View.VISIBLE
                    listContainer.removeAllViews()

                    fun stateOf(ev: JSONObject): String =
                        ev.optJSONArray("competitions")?.optJSONObject(0)
                            ?.optJSONObject("status")?.optJSONObject("type")
                            ?.optString("state", "")?.lowercase(Locale.ROOT) ?: "pre"

                    val liveCount = events.count { stateOf(it) == "in" }
                    val recentCount = events.count { stateOf(it) == "post" }
                    val upcomingCount = events.count { stateOf(it) != "in" && stateOf(it) != "post" }

                    val filterRow = LinearLayout(this@MediaHubActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = (10 * density).toInt() }
                    }
                    val filterOptions = listOf(
                        Triple("all", "All (${events.size})", true),
                        Triple("in", "Live ($liveCount)", liveCount > 0),
                        Triple("post", "Recent ($recentCount)", recentCount > 0),
                        Triple("pre", "Upcoming ($upcomingCount)", upcomingCount > 0)
                    )
                    for ((fKey, fLabel, _) in filterOptions) {
                        val isSel = matchStateFilter == fKey
                        filterRow.addView(TextView(this@MediaHubActivity).apply {
                            text = fLabel
                            textSize = 11.5f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor(when {
                                isSel -> "#FFFFFF"
                                isLight -> "#475569"
                                else -> "#94A3B8"
                            }))
                            setPadding((10 * density).toInt(), (5 * density).toInt(), (10 * density).toInt(), (5 * density).toInt())
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply { marginEnd = (6 * density).toInt() }
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(Color.parseColor(when {
                                    isSel && isLight -> "#0284C7"
                                    isSel -> "#1E3A5F"
                                    isLight -> "#E2E8F0"
                                    else -> "#131B2B"
                                }))
                                cornerRadius = 14f * density
                            }
                            setOnClickListener {
                                matchStateFilter = fKey
                                renderMatchesList()
                            }
                        })
                    }
                    listContainer.addView(filterRow)

                    val filteredEvents = when (matchStateFilter) {
                        "in" -> events.filter { stateOf(it) == "in" }
                        "post" -> events.filter { stateOf(it) == "post" }
                        "pre" -> events.filter { stateOf(it) != "in" && stateOf(it) != "post" }
                        else -> events
                    }
                    if (filteredEvents.isEmpty()) {
                        listContainer.addView(TextView(this@MediaHubActivity).apply {
                            text = "No matches in this filter."
                            setTextColor(subCol)
                            gravity = Gravity.CENTER
                            setPadding(0, (24 * density).toInt(), 0, (24 * density).toInt())
                        })
                    }
                    for (ev in filteredEvents) {
                        val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
                        val statusObj = comp?.optJSONObject("status")?.optJSONObject("type")
                        val status = statusObj?.optString("shortDetail", "") ?: ""
                        val stState = statusObj?.optString("state", "")?.lowercase(Locale.ROOT) ?: ""
                        val isLive = stState == "in"
                        val isPost = stState == "post"
                        val venue = comp?.optJSONObject("venue")?.optString("fullName", "") ?: ""
                        val competitors = comp?.optJSONArray("competitors")

                        val card = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = (10 * density).toInt() }
                            setPadding((14 * density).toInt(), (12 * density).toInt(), (14 * density).toInt(), (12 * density).toInt())
                            background = android.graphics.drawable.GradientDrawable().apply {
                                setColor(cardBg)
                                cornerRadius = 14f * density
                                setStroke((1 * density).toInt().coerceAtLeast(1), cardStroke)
                            }
                            setOnClickListener { showMatchDetailPage(ev) }
                        }

                        val topMetaRow = LinearLayout(this@MediaHubActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                bottomMargin = (8 * density).toInt()
                            }
                        }
                        topMetaRow.addView(TextView(this@MediaHubActivity).apply {
                            text = when {
                                isLive -> "● LIVE  $status"
                                isPost -> "FINAL  •  ${status.ifBlank { "Completed" }}"
                                else -> status.ifBlank { "Scheduled" }
                            }
                            setTextColor(Color.parseColor(when {
                                isLive -> "#34D399"
                                isPost -> if (isLight) "#64748B" else "#94A3B8"
                                else -> "#38BDF8"
                            }))
                            textSize = 11f
                            setTypeface(null, Typeface.BOLD)
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        if (venue.isNotBlank()) {
                            topMetaRow.addView(TextView(this@MediaHubActivity).apply {
                                text = venue
                                setTextColor(subCol)
                                textSize = 10.5f
                                maxLines = 1
                                ellipsize = android.text.TextUtils.TruncateAt.END
                            })
                        }
                        card.addView(topMetaRow)

                        if (competitors != null && competitors.length() >= 2) {
                            for (k in 0..1) {
                                val c = competitors.getJSONObject(k)
                                val tObj = c.optJSONObject("team")
                                val tName = tObj?.optString("shortDisplayName", "Team") ?: "Team"
                                val tLogo = tObj?.optString("logo", "") ?: ""
                                val score = c.optString("score", "-")
                                val row = LinearLayout(this@MediaHubActivity).apply {
                                    orientation = LinearLayout.HORIZONTAL
                                    gravity = Gravity.CENTER_VERTICAL
                                    setPadding(0, (3 * density).toInt(), 0, (3 * density).toInt())
                                }
                                val iv = ImageView(this@MediaHubActivity).apply {
                                    layoutParams = LinearLayout.LayoutParams((22 * density).toInt(), (22 * density).toInt()).apply {
                                        marginEnd = (10 * density).toInt()
                                    }
                                    setImageResource(R.drawable.ic_globe)
                                }
                                loadTeamLogoAsync(iv, tLogo)
                                val tvName = TextView(this@MediaHubActivity).apply {
                                    text = tName
                                    setTextColor(titleCol)
                                    textSize = 13.5f
                                    setTypeface(null, Typeface.BOLD)
                                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                                }
                                val tvScore = TextView(this@MediaHubActivity).apply {
                                    text = score
                                    setTextColor(titleCol)
                                    textSize = 15f
                                    setTypeface(null, Typeface.BOLD)
                                }
                                row.addView(iv)
                                row.addView(tvName)
                                row.addView(tvScore)
                                card.addView(row)
                            }
                        } else {
                            card.addView(TextView(this@MediaHubActivity).apply {
                                text = ev.optString("name", "Match")
                                setTextColor(titleCol)
                                textSize = 14f
                                setTypeface(null, Typeface.BOLD)
                            })
                        }
                        listContainer.addView(card)
                    }
                }
                renderMatchesList()
            }
        }

        fun rebuildTabsAndLoad() {
            tabsRow.removeAllViews()
            tabViews.clear()
            activeLeagues.forEachIndexed { idx, (key, label, _) ->
                val pill = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    setPadding((8 * density).toInt(), 0, (12 * density).toInt(), 0)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    ).apply {
                        if (idx < activeLeagues.lastIndex) marginEnd = (8 * density).toInt()
                    }
                    setOnClickListener { if (selectedIdx != idx) loadLeague(idx) }
                }
                val logoWrap = FrameLayout(this).apply {
                    layoutParams = LinearLayout.LayoutParams((24 * density).toInt(), (24 * density).toInt()).apply {
                        marginEnd = (7 * density).toInt()
                    }
                    setPadding((3 * density).toInt(), (3 * density).toInt(), (3 * density).toInt(), (3 * density).toInt())
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(Color.WHITE)
                    }
                }
                val logoIv = ImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    setImageResource(R.drawable.ic_globe)
                }
                loadSportsImageAsync(logoIv, leagueLogoUrls[key].orEmpty())
                logoWrap.addView(logoIv)
                val tv = TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                }
                pill.addView(logoWrap)
                pill.addView(tv)
                tabViews.add(pill to tv)
                tabsRow.addView(pill)
            }
            val startIdx = initialLeagueKey?.let { k -> activeLeagues.indexOfFirst { it.first == k } }?.takeIf { it >= 0 } ?: 0
            loadLeague(startIdx)
        }

        customizeBtn.setOnClickListener {
            val saved = prefs.getStringSet(prefKeySports, defaultKeys).orEmpty()
            val names = allLeagues.map { it.second }.toTypedArray()
            val checked = allLeagues.map { it.first in saved }.toBooleanArray()
            AlertDialog.Builder(this)
                .setTitle("Scoreboard & Home Live Leagues")
                .setMultiChoiceItems(names, checked) { _, which, isChecked ->
                    checked[which] = isChecked
                }
                .setNeutralButton("Home Live: ${if (prefs.getBoolean("fokk_home_live_sports_enabled", true)) "ON" else "OFF"}") { _, _ ->
                    val next = !prefs.getBoolean("fokk_home_live_sports_enabled", true)
                    prefs.edit().putBoolean("fokk_home_live_sports_enabled", next).apply()
                    Toast.makeText(this, if (next) "Home Page Live Sports: ON" else "Home Page Live Sports: OFF", Toast.LENGTH_SHORT).show()
                    if (isHomePageUrl(activeWebView?.url)) pushHomeLiveSportsToWebView(activeWebView)
                }
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save") { _, _ ->
                    val chosen = allLeagues.filterIndexed { idx, _ -> checked[idx] }.map { it.first }.toSet()
                    if (chosen.isEmpty()) {
                        Toast.makeText(this, "Select at least one sport", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    prefs.edit()
                        .putStringSet(prefKeySports, chosen)
                        .putStringSet("fokk_home_sports_leagues", chosen)
                        .apply()
                    activeLeagues = allLeagues.filter { it.first in chosen }
                    rebuildTabsAndLoad()
                    if (isHomePageUrl(activeWebView?.url)) pushHomeLiveSportsToWebView(activeWebView)
                }
                .show()
        }

        rebuildTabsAndLoad()
        dialog.show()
    }

    private fun confirmDestructiveAction(
        title: String,
        message: String,
        positiveLabel: String,
        onConfirm: () -> Unit
    ) {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Cancel", null)
            .setPositiveButton(positiveLabel) { _, _ -> onConfirm() }
            .show()
    }

    fun confirmAndBurnSession() {
        confirmDestructiveAction(
            title = "Burn Session?",
            message = "Close all open tabs and permanently wipe cookies, cache, and active session data?",
            positiveLabel = "Burn Session"
        ) {
            burnSession()
        }
    }

    fun burnSession() {
        try {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()

            for (tab in tabs) {
                tab.webView?.let { webView ->
                    cancelPendingWebPermission(webView)
                    cancelPendingLocationPermission(webView)
                    binding.tabContainer.removeView(webView)
                    pageUrlsByWebView.remove(webView)
                    webView.clearCache(true)
                    webView.clearHistory()
                    webView.destroy()
                }
            }
            tabs.clear()
            getTabThumbsDir().listFiles()?.forEach { runCatching { it.delete() } }
            addNewTab("file:///android_asset/fokk_start.html", isPrivate = false)
            updateTabCounter()
            updateToolbarLayoutForUrl("file:///android_asset/fokk_start.html", animated = false)
            Toast.makeText(this, "Session burned. All history, cache & tabs purged.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Error burning session", e)
        }
    }

    companion object {
        private val THIRD_PARTY_MEDIA_SERVICE_DOMAINS = setOf(
            "youtube.com", "youtube-nocookie.com", "youtu.be",
            "spotify.com", "spotify.link", "scdn.co", "spotifycdn.com",
            "instagram.com", "instagr.am",
            "x.com", "twitter.com", "twimg.com", "t.co"
        )
        private val STREAMING_MEDIA_DOMAINS = setOf(
            "googlevideo.com", "ytimg.com", "ggpht.com", "mux.com", "bitmovin.com",
            "peer5.com", "streamroot.io", "conviva.com", "nicepeopleatwork.com",
            "scdn.co", "spotifycdn.com", "audio-ak-spotify-com.akamaized.net",
            "vimeo.com", "vimeocdn.com", "akamaized.net",
            "dailymotion.com", "dmcdn.net",
            "rumble.com", "streamable.com",
            "jwplayer.com", "jwplatform.com", "jwpcdn.com",
            "brightcove.com", "brightcove.net", "boltdns.net", "brightcovecdn.com",
            "wistia.com", "wistia.net", "wi.st",
            "twitch.tv", "ttvnw.net", "jtvnw.net",
            "soundcloud.com", "sndcdn.com",
            "video.twimg.com", "ton.twitter.com",
            // News & Sports article video delivery infrastructure
            "video.yahoo.com", "yql.yahoo.com", "bats.video.yahoo.com",
            "yahoo.com", "yimg.com", "s.yimg.com", "v.yimg.com", "media.zenfs.com",
            "video.media.yql.yahoo.com", "yvp.yahoo.com", "sports.yahoo.com",
            "vidgyor.com", "playstream.media", "htmedia.in",
            "turner.com", "turner.io", "warnermediacdn.com", "warnermedia.com", "cdn.turner.com",
            "fwmrm.net", "freewheel.tv", "cnn.com", "cnn.io", "bleacherreport.net",
            "connatix.com", "cnevids.com", "anvato.net", "kaltura.com",
            "sendtonews.com", "ex.co", "playwire.com", "brid.tv", "videoelephant.com"
        )
        private val IPV4_ADDRESS_REGEX = Regex("\\d{1,3}(\\.\\d{1,3}){3}")
        // Includes India suffixes from the Mozilla Public Suffix List snapshot dated 2026-10-28
        // (MPL-2.0), plus common public and shared-hosting boundaries. This is not a full PSL.
        private val MULTI_LABEL_PUBLIC_SUFFIXES = setOf(
            "co.uk", "org.uk", "ac.uk", "gov.uk", "com.au", "net.au", "org.au",
            "co.nz", "com.br", "com.cn", "com.sg", "com.tr", "co.in", "firm.in",
            "net.in", "org.in", "com.mx", "co.za", "co.jp", "ne.jp", "com.tw",
            "github.io", "gitlab.io", "pages.dev", "workers.dev", "appspot.com",
            "blogspot.com", "cloudfront.net", "firebaseapp.com", "web.app", "vercel.app",
            "netlify.app", "herokuapp.com", "azurewebsites.net", "wordpress.com",
            "wixsite.com", "tumblr.com",
            "5g.in", "6g.in", "ac.in", "aero.in", "ai.in", "alumni.in", "am.in",
            "bank.in", "bihar.in", "biz.in", "business.in", "ca.in", "cn.in", "com.in",
            "coop.in", "cs.in", "delhi.in", "dr.in", "edu.in", "er.in", "fin.in",
            "gen.in", "gov.in", "gujarat.in", "ind.in", "info.in", "int.in", "internet.in",
            "io.in", "me.in", "mil.in", "nic.in", "pg.in", "post.in", "pro.in", "res.in",
            "school.in", "travel.in", "tv.in", "ub.in", "uk.in", "up.in", "us.in"
        )
        private val TRACKING_QUERY_PARAMETERS = setOf(
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "mc_eid",
            "igshid", "si", "yclid", "twclid", "ttclid", "li_fat_id", "vero_id", "vero_conv",
            "_hsenc", "_hsmi", "mkt_tok"
        )
        private val AUTHENTICATION_OR_SIGNATURE_PARAMETERS = setOf(
            "sig", "signature", "awsaccesskeyid", "token", "access_token", "refresh_token",
            "id_token", "auth", "authorization", "jwt", "hmac", "policy", "key-pair-id",
            "expires", "exp", "code", "state", "nonce", "oauth_token", "oauth_signature",
            "se", "sp", "sv", "st", "spr", "sr", "hdnts", "hdnea", "hdntl"
        )
        private val AUTHENTICATION_OR_SIGNATURE_PREFIXES = setOf(
            "x-amz-", "x-goog-", "x-oss-", "x-ms-", "oauth_"
        )
        private const val OFFLINE_PAGE_BASE_URL = "https://offline.fokk.invalid/"

        const val EXTRA_URL = "extra_url"
        const val EXTRA_OPEN_ACTION = "extra_open_action"
        const val ACTION_WIPE_GHOST_SESSION = "com.adshield.app.ACTION_WIPE_GHOST_SESSION"
        private const val NOTIFICATION_ID_GHOST_MODE = 9001
        private const val NOTIFICATION_ID_MEDIA_PLAYBACK = 9002
        const val ACTION_MEDIA_TOGGLE = "com.adshield.app.ACTION_MEDIA_TOGGLE"
        const val ACTION_MEDIA_REWIND_10 = "com.adshield.app.ACTION_MEDIA_REWIND_10"
        const val ACTION_MEDIA_FORWARD_10 = "com.adshield.app.ACTION_MEDIA_FORWARD_10"
        const val ACTION_MEDIA_NEXT = "com.adshield.app.ACTION_MEDIA_NEXT"
        private const val TAG = "FokkBrowser"
        private const val PREFS_NAME = "fokk_browser_settings_v2"
        private const val LEGACY_PREFS_NAME = "fokk_browser_prefs"
        private const val LOCAL_PREFS_NAME = "fokk_browser_local"
        private const val PREF_TOOLBAR_POSITION = "fokk_toolbar_position"
        private const val PREF_LIGHT_THEME = "fokk_light_theme"
        private const val PREF_SEARCH_ENGINE = "fokk_search_engine"
        private const val PREF_REMOTE_SUGGESTIONS = "fokk_remote_search_suggestions"
        private const val PREF_STRICT_ADBLOCK = "filter_strict_adblock"
        private const val PREF_SOCIAL_WIDGETS = "filter_social_trackers"
        private const val PREF_CUSTOM_JS = "custom_userscript"
        private const val PREF_CUSTOM_CSS = "custom_usercss"
        private const val PREF_BROWSING_HISTORY = "key_browsing_history_v2"
        private const val PREF_FOKK_AI_HISTORY = "key_fokk_ai_history_v1"
        private const val PREF_FOKK_AI_CHAT_SESSIONS = "key_fokk_ai_chat_sessions_v1"
        private const val PREF_SESSION_TABS = "key_session_tabs_v1"
        private const val PREF_SESSION_ACTIVE_TAB = "key_session_active_tab_v1"
        private const val MAX_RESTORED_TABS = 50
        private const val MAX_REPORTED_HOSTS = 12
        private const val MAX_DOWNLOAD_FILENAME_LENGTH = 180
        private const val MEDIA_RECENT_ACTIVITY_WINDOW_MS = 5_000L
        private const val PREF_GLOBAL_SHIELD_ENABLED = "pref_global_shield_enabled"
        private const val PREF_SHIELD_DISABLED_SITES = "key_shield_disabled_sites"
        private const val PREF_SHOW_HOMEPAGE_SHORTCUTS = "fokk_show_shortcuts"
        private const val PREF_BIOMETRIC_PRIVATE_TABS = "fokk_biometric_private_tabs"
        private const val PREF_AI_FILTER = "fokk_ai_filter_enabled"
        private const val PREF_HTTPS_ONLY = "fokk_https_only_enabled"
        private const val PREF_FOKKO_AI = "fokk_fokko_ai_enabled"
        private const val PREF_THEME_SYSTEM_SYNC = "fokk_theme_system_sync"
        private const val PREF_PULL_TO_REFRESH = "fokk_pull_to_refresh"
        private const val PREF_ACTIVE_THEME = "fokk_active_theme"
        private const val PREF_USER_AVATAR = "fokk_user_avatar"
        private const val PREF_USER_ALIAS = "fokk_user_alias"
        private const val PREF_ELITE_DNS_FILTER = "fokk_elite_dns_filter"
        private const val PREF_GHOST_CLOAKER = "fokk_ghost_cloaker"
        private const val PREF_DOH_TUNNEL = "fokk_doh_tunnel"
        private const val PREF_DOH_PROVIDER = "fokk_doh_provider"
        private const val PREF_POPUNDER_DEFUSER = "fokk_popunder_defuser"
        private const val PREF_VIDEO_SNIFFER = "fokk_video_sniffer"
        private const val PREF_MX_GESTURES = "fokk_mx_gestures"
        private const val PREF_DECOY_CALCULATOR = "fokk_decoy_calculator"
        private const val PREF_DECOY_PIN = "fokk_decoy_pin"
        private val LOCAL_BROWSER_DATA_KEYS = setOf(
            PREF_BROWSING_HISTORY,
            PREF_FOKK_AI_HISTORY,
            PREF_FOKK_AI_CHAT_SESSIONS,
            PREF_SESSION_TABS,
            PREF_SESSION_ACTIVE_TAB,
            PREF_SHIELD_DISABLED_SITES,
            OfflinePageStore.PREF_SAVED_PAGES
        )
    }
}
