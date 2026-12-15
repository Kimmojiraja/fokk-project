const { app, BrowserWindow, ipcMain, session, nativeImage, webContents, dialog, shell, nativeTheme, desktopCapturer } = require('electron');
const path = require('path');
const fs = require('fs');
const https = require('https');
const { spawn } = require('child_process');
const AdBlockEngine = require('./adblock');
const newsService = require('./news');
const { VpnEngine } = require('./vpn_engine');
const { FokkAiService } = require('./fokk_ai');
const { cleanTrackingUrl } = require('./clean_url');

// Universal Stealth & Anti-Automation Flags (matching Brave / Un-automated Chromium)
app.commandLine.appendSwitch('disable-blink-features', 'AutomationControlled');
app.commandLine.appendSwitch('disable-features', 'ThirdPartyStoragePartitioning');
app.commandLine.appendSwitch('no-sandbox');

// Zero-Leak Network & IP Protection (Blocks QUIC & WebRTC from bypassing SOCKS proxy)
app.commandLine.appendSwitch('disable-quic');
app.commandLine.appendSwitch('disable-webrtc-multiple-routes');
app.commandLine.appendSwitch('enforce-webrtc-ip-permission-check');

// Anti-White-Flash & Resilient Windows Compositing
app.commandLine.appendSwitch('disable-backgrounding-occluded-windows');
app.commandLine.appendSwitch('disable-renderer-backgrounding');

// Native Passkey & WebAuthn / FIDO2 Authenticator Support (Google 2FA, Passkeys, Windows Hello)
app.commandLine.appendSwitch('enable-features', 'WebAuthentication,WebAuthenticationWindows');

// Paths
const devAssetsDir = path.resolve(__dirname, '..', '..', 'app', 'src', 'main', 'assets');
const packagedAssetsDir = path.join(process.resourcesPath || '', 'assets');
const ASSETS_DIR = fs.existsSync(packagedAssetsDir) ? packagedAssetsDir : devAssetsDir;
const START_PAGE_URL = `file://${path.join(__dirname, 'ui', 'start.html')}`;
const PRELOAD_PATH = path.join(__dirname, 'preload.js');
const ICON_PATH = fs.existsSync(path.join(__dirname, 'ui', 'icon.png'))
    ? path.join(__dirname, 'ui', 'icon.png')
    : path.join(__dirname, '..', 'assets', 'icon.png');

let mainWindow = null;
let haloOverlayWindow = null;
let haloOverlayWant = false;
let haloOverlayFrame = null;

function haloOverlaySyncBounds() {
    if (!haloOverlayWindow || haloOverlayWindow.isDestroyed() || !mainWindow || mainWindow.isDestroyed()) return;
    try {
        const b = mainWindow.getBounds();
        haloOverlayWindow.setBounds({ x: b.x, y: b.y, width: b.width, height: b.height });
    } catch (_) {}
}
function haloOverlayPush() {
    if (!haloOverlayWindow || haloOverlayWindow.isDestroyed()) return;
    try {
        haloOverlayWindow.webContents.executeJavaScript('window.__haloPushFrame && window.__haloPushFrame(' + JSON.stringify(haloOverlayFrame || { show: false }) + ');').catch(() => {});
    } catch (_) {}
}
function haloOverlayEnsure() {
    if (haloOverlayWindow && !haloOverlayWindow.isDestroyed()) return haloOverlayWindow;
    haloOverlayWindow = new BrowserWindow({
        width: 1280, height: 850, frame: false, transparent: true, resizable: false, movable: false,
        skipTaskbar: true, focusable: false, show: false, hasShadow: false,
        backgroundColor: '#00000000',
        webPreferences: { nodeIntegration: false, contextIsolation: true, sandbox: true }
    });
    try { haloOverlayWindow.setAlwaysOnTop(true, 'screen-saver'); } catch (_) {}
    try { haloOverlayWindow.setVisibleOnAllWorkspaces(true, { visibleOnFullScreen: true }); } catch (_) {}
    haloOverlayWindow.setIgnoreMouseEvents(true);
    haloOverlayWindow.loadFile(path.join(__dirname, 'ui', 'halo_overlay.html'));
    haloOverlayWindow.webContents.on('did-finish-load', () => { haloOverlaySyncBounds(); haloOverlayPush(); if (haloOverlayWant) { try { haloOverlayWindow.showInactive(); } catch (_) {} try { haloOverlayWindow.setAlwaysOnTop(true, 'screen-saver'); } catch (_) {} } });
    haloOverlayWindow.on('closed', () => { haloOverlayWindow = null; });
    return haloOverlayWindow;
}
function haloOverlaySetVisible(want) {
    haloOverlayWant = !!want;
    if (!want) {
        haloOverlayFrame = { show: false };
        if (haloOverlayWindow && !haloOverlayWindow.isDestroyed()) { haloOverlayPush(); haloOverlayWindow.hide(); }
        return;
    }
    const win = haloOverlayEnsure();
    haloOverlaySyncBounds();
    if (win.isDestroyed()) return;
    if (!win.isVisible()) { try { win.showInactive(); } catch (_) {} }
    try { win.setAlwaysOnTop(true, 'screen-saver'); } catch (_) {}
    try { win.setVisibleOnAllWorkspaces(true, { visibleOnFullScreen: true }); } catch (_) {}
    haloOverlayPush();
}

let shieldEnabled = true;
const adblock = new AdBlockEngine(ASSETS_DIR);

function isDisposedFrameAccessError(error) {
    const message = error && error.message ? String(error.message) : String(error || '');
    return message.includes('Render frame was disposed before WebFrameMain could be accessed');
}

// Electron can deliver a final WebContents event after Chromium has already
// disposed the frame during navigation or window teardown. That specific race
// is recoverable; keep it from opening Electron's fatal main-process dialog.
function handleMainProcessException(error) {
    if (isDisposedFrameAccessError(error)) {
        console.warn('[Fokk] Ignored an Electron frame-disposal race during teardown.');
        return;
    }

    // Preserve Node/Electron's normal fatal handling for every other exception.
    process.removeListener('uncaughtException', handleMainProcessException);
    throw error;
}
process.prependListener('uncaughtException', handleMainProcessException);

function executeInMainWindow(script) {
    const target = mainWindow;
    try {
        if (!target || target.isDestroyed()) return;
        const contents = target.webContents;
        if (!contents || contents.isDestroyed()) return;
        contents.executeJavaScript(script).catch((error) => {
            if (!isDisposedFrameAccessError(error)) {
                console.warn('[Fokk] Could not run a browser UI command:', error && error.message ? error.message : error);
            }
        });
    } catch (error) {
        if (!isDisposedFrameAccessError(error)) {
            console.warn('[Fokk] Could not run a browser UI command:', error && error.message ? error.message : error);
        }
    }
}

let stealthPoisonerScript = '';
try {
    stealthPoisonerScript = fs.readFileSync(path.join(__dirname, 'stealth_poisoner.js'), 'utf8');
} catch (_) {}
let fokkAiService = null;
try {
    fokkAiService = new FokkAiService(app.getPath('userData'));
} catch (_) {}
let vpnEngine = null;
let homeBaseService = null;
try {
    vpnEngine = new VpnEngine(app.getPath('userData'));
    vpnEngine.on('status-changed', (status) => {
        webContents.getAllWebContents().forEach(wc => {
            try { wc.send('fokk-vpn-status-changed', status); } catch (_) {}
        });
    });
} catch (_) {}
try {
    const { HomeBaseService } = require('./home_base');
    homeBaseService = new HomeBaseService(app.getPath('userData'));
} catch (_) {}

// Authentic DNS-over-HTTPS providers matching com.adshield.app.model.DnsOverHttpsEngine
const DOH_PROVIDERS = {
    adguard: 'https://dns.adguard-dns.com/dns-query',
    nextdns: 'https://dns.nextdns.io/dns-query',
    controld: 'https://freedns.controld.com/p0',
    mullvad: 'https://adblock.doh.mullvad.net/dns-query',
    cloudflare: 'https://cloudflare-dns.com/dns-query',
    quad9: 'https://dns.quad9.net/dns-query',
    google: 'https://dns.google/dns-query'
};

function getPlatformUserAgent() {
    if (process.platform === 'win32') {
        return 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
    } else if (process.platform === 'darwin') {
        return 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
    } else {
        return 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
    }
}

function getPlatformClientHint() {
    if (process.platform === 'win32') return '"Windows"';
    if (process.platform === 'darwin') return '"macOS"';
    return '"Linux"';
}

const CHROME_USER_AGENT = getPlatformUserAgent();

let statsUpdateTimer = null;
function broadcastStatsThrottled() {
    if (statsUpdateTimer) return;
    statsUpdateTimer = setTimeout(() => {
        statsUpdateTimer = null;
        const stats = adblock.getStats();
        webContents.getAllWebContents().forEach(wc => {
            try { wc.send('fokk-stats-updated', stats); } catch (_) {}
        });
    }, 250);
}

const downloadItems = [];

function broadcastDownloadUpdate(dl) {
    webContents.getAllWebContents().forEach(wc => {
        try { wc.send('fokk-download-update', dl); } catch (_) {}
    });
}

// ondwave Halo (desktop): share system audio loopback with the browser UI.
// The screen video track is stopped right away by the renderer and never read.
function setupHaloAudioCapture(sess) {
    if (!sess || sess.__fokkHaloAudio || typeof sess.setDisplayMediaRequestHandler !== 'function') return;
    sess.__fokkHaloAudio = true;
    sess.setDisplayMediaRequestHandler((request, callback) => {
        desktopCapturer.getSources({ types: ['screen'], thumbnailSize: { width: 1, height: 1 } })
            .then((sources) => {
                if (sources && sources.length > 0) {
                    callback({ video: sources[0], audio: 'loopback' });
                } else {
                    callback({});
                }
            })
            .catch(() => callback({}));
    });
}

function setupAdblockingForSession(sess) {
    if (!sess || sess.__fokk_configured) return;
    sess.__fokk_configured = true;
    setupHaloAudioCapture(sess);

    if (vpnEngine) {
        vpnEngine.registerSession(sess);
    }

    try {
        sess.setUserAgent(CHROME_USER_AGENT);
    } catch (_) {}

    sess.webRequest.onBeforeSendHeaders((details, callback) => {
        const headers = { ...details.requestHeaders };
        // Ensure clean Google Chrome User-Agent & Client Hints are presented (fixes Akamai / Sky News / WhatsApp)
        headers['User-Agent'] = CHROME_USER_AGENT;
        headers['sec-ch-ua'] = '"Chromium";v="124", "Google Chrome";v="124", "Not-A.Brand";v="99"';
        headers['sec-ch-ua-mobile'] = '?0';
        headers['sec-ch-ua-platform'] = getPlatformClientHint();
        if (headers['sec-ch-ua-full-version-list']) {
            headers['sec-ch-ua-full-version-list'] = '"Chromium";v="124.0.6367.243", "Google Chrome";v="124.0.6367.243", "Not-A.Brand";v="99.0.0.0"';
        }

        // Strip any Electron-identifying headers
        for (const k of Object.keys(headers)) {
            const lk = k.toLowerCase();
            if (lk === 'x-requested-with' || (typeof headers[k] === 'string' && headers[k].toLowerCase().includes('electron'))) {
                delete headers[k];
            }
        }

        // Ensure realistic browser headers that CDNs (Akamai, Sky News, Guardian) require
        if (!headers['Accept-Language']) {
            headers['Accept-Language'] = 'en-GB,en;q=0.9,en-US;q=0.8';
        }
        // Upgrade-Insecure-Requests is standard ONLY for top-level/subframe navigations (never for XHR/fetch polling in 2FA/OAuth)
        if ((details.resourceType === 'mainFrame' || details.resourceType === 'subFrame') && !headers['Upgrade-Insecure-Requests']) {
            headers['Upgrade-Insecure-Requests'] = '1';
        }
        callback({ requestHeaders: headers });
    });

    // Relax CSP for in-page forensic audits & on-device neural model loading
    sess.webRequest.onHeadersReceived((details, callback) => {
        let host = '';
        try {
            host = new URL(details.url).hostname.toLowerCase();
        } catch (_) {}

        // Never modify CSP headers for Twitter/X, Twimg, Arkose, or OAuth hosts (preserves strict nonces and avoids hydration failures)
        const isStrictCspHost = host === 'x.com' || host.endsWith('.x.com') ||
            host === 'twitter.com' || host.endsWith('.twitter.com') ||
            host === 'twimg.com' || host.endsWith('.twimg.com') ||
            host === 't.co' || host.endsWith('.t.co') ||
            host === 'arkoselabs.com' || host.endsWith('.arkoselabs.com') ||
            host === 'accounts.google.com';

        if (isStrictCspHost) {
            callback({ responseHeaders: details.responseHeaders });
            return;
        }

        const responseHeaders = Object.assign({}, details.responseHeaders);
        for (const k of Object.keys(responseHeaders)) {
            if (k.toLowerCase() === 'content-security-policy') {
                let csp = (responseHeaders[k] || []).join('; ');
                if (csp.includes('connect-src')) {
                    csp = csp.replace(/connect-src\s+([^;]+)/i, "connect-src $1 https://*.wikipedia.org https://wikidata.org https://*.wikidata.org https://api.gdeltproject.org https://html.duckduckgo.com https://api.duckduckgo.com https://upload.wikimedia.org https://news.google.com https://cdn.jsdelivr.net https://huggingface.co https://*.huggingface.co https://hf.co https://*.hf.space blob: data:");
                }
                if (csp.includes('script-src')) {
                    csp = csp.replace(/script-src\s+([^;]+)/i, "script-src $1 https://cdn.jsdelivr.net 'unsafe-eval' blob:");
                }
                if (csp.includes('worker-src')) {
                    csp = csp.replace(/worker-src\s+([^;]+)/i, "worker-src $1 blob: https://cdn.jsdelivr.net");
                }
                responseHeaders[k] = [csp];
            }
        }
        callback({ responseHeaders });
    });

    sess.webRequest.onBeforeRequest((details, callback) => {
        // Enforce HTTPS upgrade for all external web requests
        if (details.url.startsWith('http://') && !details.url.includes('localhost') && !details.url.includes('127.0.0.1')) {
            const secureUrl = details.url.replace(/^http:\/\//i, 'https://');
            callback({ redirectURL: secureUrl });
            return;
        }

        // Top-level document navigation must always succeed without being blocked by client
        if (details.resourceType === 'mainFrame') {
            if (shieldEnabled) {
                const cleaned = cleanTrackingUrl(details.url);
                if (cleaned && cleaned !== details.url) {
                    callback({ redirectURL: cleaned });
                    return;
                }
            }
            callback({ cancel: false });
            return;
        }

        if (shieldEnabled && adblock.shouldBlock(details.url, details.resourceType, details.initiator || details.referrer || '')) {
            if (mainWindow && !mainWindow.isDestroyed()) {
                try {
                    mainWindow.webContents.send('fokk-blocked-item', {
                        webContentsId: details.webContentsId,
                        url: details.url
                    });
                } catch (_) {}
            }
            broadcastStatsThrottled();
            callback({ cancel: true });
            return;
        }

        // Clean tracking parameters & trampolines from sub frame navigations
        if (shieldEnabled && details.resourceType === 'subFrame') {
            const cleaned = cleanTrackingUrl(details.url);
            if (cleaned && cleaned !== details.url) {
                callback({ redirectURL: cleaned });
                return;
            }
        }

        callback({ cancel: false });
    });

    sess.on('will-download', (event, item) => {
        const id = 'dl_' + Date.now() + '_' + Math.random().toString(36).substr(2, 5);
        const fileName = item.getFilename();
        const totalBytes = item.getTotalBytes();
        const record = {
            id,
            fileName,
            totalBytes,
            receivedBytes: 0,
            savePath: item.getSavePath(),
            state: 'progressing',
            startTime: Date.now()
        };
        downloadItems.unshift(record);
        if (downloadItems.length > 50) downloadItems.pop();
        broadcastDownloadUpdate(record);

        item.on('updated', (e, state) => {
            record.receivedBytes = item.getReceivedBytes();
            record.totalBytes = item.getTotalBytes();
            record.savePath = item.getSavePath();
            record.state = state;
            broadcastDownloadUpdate(record);
        });

        item.on('done', (e, state) => {
            record.receivedBytes = item.getReceivedBytes();
            record.savePath = item.getSavePath();
            record.state = state;
            record.endTime = Date.now();
            broadcastDownloadUpdate(record);
        });
    });
}

function broadcastLiveNews(category, region, items) {
    const jsonStr = JSON.stringify(items);
    webContents.getAllWebContents().forEach(wc => {
        try {
            wc.send('fokk-live-news-pushed', { category, region, jsonStr });
        } catch (_) {}
    });
}

function createWindow() {
    const appIcon = nativeImage.createFromPath(ICON_PATH);
    mainWindow = new BrowserWindow({
        width: 1280,
        height: 850,
        minWidth: 800,
        minHeight: 600,
        frame: false,
        title: 'ondwave',
        backgroundColor: '#090A0C',
        icon: appIcon,
        webPreferences: {
            nodeIntegration: true,
            contextIsolation: false,
            webviewTag: true,
            backgroundThrottling: false
        }
    });

    mainWindow.loadFile(path.join(__dirname, 'ui', 'browser.html'));
    mainWindow.maximize();
    // Keep the shell title stable and let Halo resize in fullscreen.
    mainWindow.on('page-title-updated', (e) => { try { e.preventDefault(); } catch (_) {} if (mainWindow && !mainWindow.isDestroyed()) mainWindow.setTitle('ondwave'); });
    const syncHaloFullscreen = () => { try { executeInMainWindow('document.body.classList.toggle("halo-fullscreen", !!document.fullscreenElement); window.dispatchEvent(new Event("resize")); setTimeout(() => { document.body.classList.toggle("halo-fullscreen", !!document.fullscreenElement); }, 120);'); } catch (_) {} };
    mainWindow.on('enter-full-screen', syncHaloFullscreen);
    mainWindow.on('resize', () => haloOverlaySyncBounds());
    mainWindow.on('move', () => haloOverlaySyncBounds());
    mainWindow.on('maximize', () => haloOverlaySyncBounds());
    mainWindow.on('unmaximize', () => haloOverlaySyncBounds());
    mainWindow.on('restore', () => haloOverlaySyncBounds());
    mainWindow.on('enter-full-screen', () => haloOverlaySyncBounds());
    mainWindow.on('leave-full-screen', () => haloOverlaySyncBounds());
    mainWindow.on('leave-full-screen', syncHaloFullscreen);
    mainWindow.webContents.on('enter-html-full-screen', syncHaloFullscreen);
    mainWindow.webContents.on('leave-html-full-screen', syncHaloFullscreen);

    if (process.argv.includes('--open-vpn')) {
        mainWindow.webContents.once('did-finish-load', () => {
            setTimeout(() => {
                executeInMainWindow(`
                    const b = document.getElementById('btnVpnToggle');
                    if (b) b.click();
                `);
            }, 700);
        });
    }

    // Setup network adblocker and VPN engine on default and persistent sessions
    setupAdblockingForSession(session.defaultSession);
    try {
        const persistSess = session.fromPartition('persist:fokk_default_session');
        setupAdblockingForSession(persistSess);
        // Guarantee immediate disk flush when auth/session cookies change (fixes YouTube & Google sign-in persistence)
        if (persistSess && persistSess.cookies) {
            persistSess.cookies.on('changed', (event, cookie, cause, removed) => {
                if (!removed && (cookie.domain.includes('google.') || cookie.domain.includes('youtube.') || cookie.domain.includes('github.') || cookie.domain.includes('twitter.') || cookie.domain.includes('x.com') || cookie.domain.includes('reddit.'))) {
                    persistSess.cookies.flushStore().catch(() => {});
                }
            });
        }
    } catch (_) {}

    // Inject cosmetic ad defusers and configure universal popup/OAuth handling
    app.on('web-contents-created', (event, contents) => {
        const type = contents.getType();

        if (type === 'webview') {
            setupAdblockingForSession(contents.session);
            const runCosmeticFilters = () => {
                if (!shieldEnabled) return;
                const u = (contents.getURL ? contents.getURL() : '').toLowerCase();
                if (!u || u.startsWith('file:') || u.startsWith('fokk:') || u === 'about:blank') return;
                adblock.injectCosmeticFilters(contents);
            };
            contents.on('did-navigate', runCosmeticFilters);
            contents.on('dom-ready', () => {
                runCosmeticFilters();
            });
            contents.on('did-navigate-in-page', runCosmeticFilters);

            // Universal Window Open & OAuth Popup Handler matching Brave / Firefox
            contents.setWindowOpenHandler((details) => {
                const hasDimensions = details.features && (details.features.includes('width=') || details.features.includes('height='));
                const isPopup = details.disposition === 'new-window' || hasDimensions;

                if (isPopup) {
                    return {
                        action: 'allow',
                        overrideBrowserWindowOptions: {
                            width: 600,
                            height: 720,
                            autoHideMenuBar: true,
                            backgroundColor: '#090A0C',
                            webPreferences: {
                                partition: (contents.session && contents.session.partition) ? contents.session.partition : 'persist:fokk_default_session',
                                contextIsolation: true,
                                nodeIntegration: false,
                                sandbox: true
                            }
                        }
                    };
                }

                // Standard link navigations (target="_blank") open as a new tab
                if (mainWindow && !mainWindow.isDestroyed()) {
                    executeInMainWindow(`if (typeof createTab === 'function') createTab(${JSON.stringify(details.url)});`);
                }
                return { action: 'deny' };
            });
        }

        // Child popup windows (OAuth dialogs, payment gateways, popups)
        if (type === 'window' && mainWindow && contents !== mainWindow.webContents) {
            setupAdblockingForSession(contents.session);
            try { contents.session.setUserAgent(CHROME_USER_AGENT); } catch (_) {}
            contents.on('did-navigate', () => {
                if (shieldEnabled) {
                    adblock.injectCosmeticFilters(contents);
                }
            });
            contents.on('dom-ready', () => {
                if (shieldEnabled) {
                    adblock.injectCosmeticFilters(contents);
                }
            });
            contents.on('did-navigate-in-page', () => {
                if (shieldEnabled) {
                    adblock.injectCosmeticFilters(contents);
                }
            });
            contents.setWindowOpenHandler(() => {
                return {
                    action: 'allow',
                    overrideBrowserWindowOptions: {
                        width: 600,
                        height: 720,
                        autoHideMenuBar: true,
                        backgroundColor: '#090A0C',
                        webPreferences: {
                            partition: (contents.session && contents.session.partition) ? contents.session.partition : 'persist:fokk_default_session',
                            contextIsolation: true,
                            nodeIntegration: false
                        }
                    }
                };
            });
        }
    });

    mainWindow.on('closed', () => {
        mainWindow = null;
    });
}

// 1. IPC Handlers for Shell & Navigation
ipcMain.on('fokk-get-start-page-url', (event) => {
    event.returnValue = START_PAGE_URL;
});

ipcMain.on('fokk-get-preload-path', (event) => {
    event.returnValue = PRELOAD_PATH;
});

ipcMain.on('fokk-get-user-agent', (event) => {
    event.returnValue = CHROME_USER_AGENT;
});

ipcMain.on('fokk-get-app-version', (event) => {
    event.returnValue = app.getVersion() || '3.2.25';
});

// AI Defuser: Stealth-fetch a URL server-side (bypasses browser-level CDN fingerprinting)
const { net } = require('electron');
ipcMain.handle('fokk-ai-defuser-fetch', async (event, targetUrl) => {
    return new Promise((resolve) => {
        try {
            const request = net.request({
                method: 'GET',
                url: targetUrl,
                redirect: 'follow'
            });
            request.setHeader('User-Agent', CHROME_USER_AGENT);
            request.setHeader('Accept', 'text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8');
            request.setHeader('Accept-Language', 'en-GB,en;q=0.9,en-US;q=0.8');
            request.setHeader('Accept-Encoding', 'gzip, deflate, br');
            request.setHeader('Cache-Control', 'no-cache');
            request.setHeader('Pragma', 'no-cache');
            request.setHeader('Upgrade-Insecure-Requests', '1');
            request.setHeader('Sec-Fetch-Site', 'none');
            request.setHeader('Sec-Fetch-Mode', 'navigate');
            request.setHeader('Sec-Fetch-User', '?1');
            request.setHeader('Sec-Fetch-Dest', 'document');
            request.setHeader('sec-ch-ua', '"Chromium";v="124", "Google Chrome";v="124", "Not-A.Brand";v="99"');
            request.setHeader('sec-ch-ua-mobile', '?0');
            request.setHeader('sec-ch-ua-platform', getPlatformClientHint());
            const chunks = [];
            request.on('response', (response) => {
                const statusCode = response.statusCode;
                response.on('data', (chunk) => chunks.push(chunk));
                response.on('end', () => {
                    const body = Buffer.concat(chunks).toString('utf8');
                    resolve({ ok: statusCode >= 200 && statusCode < 400, status: statusCode, body });
                });
                response.on('error', () => resolve({ ok: false, status: 0, body: '' }));
            });
            request.on('error', () => resolve({ ok: false, status: 0, body: '' }));
            request.end();
        } catch (e) {
            resolve({ ok: false, status: 0, body: '' });
        }
    });
});

ipcMain.on('fokk-win-min', () => {
    if (mainWindow) mainWindow.minimize();
});

ipcMain.on('fokk-win-max', () => {
    if (mainWindow) {
        if (mainWindow.isMaximized()) mainWindow.unmaximize();
        else mainWindow.maximize();
    }
});

ipcMain.on('fokk-win-close', () => {
    if (mainWindow) mainWindow.close();
});

// 2. Tab Navigation & Bridge Handlers
ipcMain.on('fokk-open-url', (event, url) => {
    let cleanUrl = url;
    if (typeof cleanUrl === 'string' && cleanUrl.startsWith('http://') && !cleanUrl.includes('localhost') && !cleanUrl.includes('127.0.0.1')) {
        cleanUrl = cleanUrl.replace(/^http:\/\//i, 'https://');
    }
    // If sent from a guest webview (e.g. start page or internal UI inside a tab/pane), load URL directly in that webview
    if (event.sender && mainWindow && event.sender !== mainWindow.webContents && !event.sender.isDestroyed()) {
        try {
            event.sender.loadURL(cleanUrl);
            return;
        } catch (_) {}
    }
    if (mainWindow) {
        executeInMainWindow(`
            if (typeof loadUrlInActiveTab === 'function') {
                loadUrlInActiveTab(${JSON.stringify(cleanUrl)});
            } else if (typeof createTab === 'function') {
                createTab(${JSON.stringify(cleanUrl)});
            }
        `);
    }
});

ipcMain.on('fokk-pane-focus', (event) => {
    if (mainWindow && event.sender && event.sender !== mainWindow.webContents && !event.sender.isDestroyed()) {
        const guestId = event.sender.id;
        executeInMainWindow(`
            if (typeof handleGuestFocus === 'function') {
                handleGuestFocus(${guestId});
            }
        `);
    }
});

ipcMain.on('fokk-toggle-reader', () => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof toggleReaderMode === 'function') toggleReaderMode();`);
    }
});

ipcMain.on('fokk-open-engine-dialog', () => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof openFeatureHub === 'function') openFeatureHub('general');`);
    }
});

ipcMain.on('fokk-open-tabs', () => {
    if (mainWindow) {
        executeInMainWindow(`
            if (typeof desktopBrowserMenu !== 'undefined' && desktopBrowserMenu) {
                desktopBrowserMenu.classList.toggle('hidden');
            }
        `);
    }
});

ipcMain.handle('fokk-save-pdf-bytes', async (event, data) => {
    try {
        const { dialog } = require('electron');
        const res = await dialog.showSaveDialog(mainWindow, { defaultPath: (data && data.filename) || 'page.pdf', filters: [{ name: 'PDF', extensions: ['pdf'] }] });
        if (res.canceled || !res.filePath) return { ok: false, canceled: true };
        const buf = Buffer.from(data.bytes);
        require('fs').writeFileSync(res.filePath, buf);
        return { ok: true, path: res.filePath };
    } catch (e) { return { ok: false, error: String(e && e.message || e) }; }
});

ipcMain.on('fokk-halo-overlay-set', (event, want) => { try { haloOverlaySetVisible(!!want); } catch (_) {} });
ipcMain.on('fokk-halo-overlay-frame', (event, frame) => { haloOverlayFrame = frame || { show: false }; if (haloOverlayWant && haloOverlayWindow && !haloOverlayWindow.isDestroyed()) haloOverlayPush(); });
ipcMain.on('fokk-save-offline-page', () => {
    if (mainWindow) {
        executeInMainWindow(`
            if (typeof btnBookmarkOmni !== 'undefined' && btnBookmarkOmni) {
                btnBookmarkOmni.click();
            }
        `);
    }
});

/**
 * Fetches real-time search auto-suggestions from OpenSearch providers (Google with Bing fallback).
 * @param {string} query
 * @returns {Promise<string[]>}
 */
function fetchSearchSuggestions(query) {
    return new Promise((resolve) => {
        if (!query || typeof query !== 'string' || !query.trim()) {
            return resolve([]);
        }
        const clean = query.trim();
        // Do not query for URL addresses or single-word domain names
        if (/^https?:\/\//i.test(clean) || (clean.includes('.') && !clean.includes(' '))) {
            return resolve([]);
        }

        const requestSuggestions = (url) => {
            return new Promise((resInner) => {
                const req = https.get(url, {
                    headers: {
                        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36'
                    }
                }, (resp) => {
                    if (resp.statusCode < 200 || resp.statusCode >= 300) {
                        return resInner([]);
                    }
                    let data = '';
                    resp.setEncoding('utf8');
                    resp.on('data', chunk => { data += chunk; });
                    resp.on('end', () => {
                        try {
                            const parsed = JSON.parse(data);
                            if (Array.isArray(parsed) && Array.isArray(parsed[1])) {
                                return resInner(parsed[1].filter(s => typeof s === 'string').slice(0, 8));
                            }
                            resInner([]);
                        } catch (_) {
                            resInner([]);
                        }
                    });
                });
                req.on('error', () => resInner([]));
                req.setTimeout(1800, () => {
                    req.destroy();
                    resInner([]);
                });
            });
        };

        const googleUrl = 'https://suggestqueries.google.com/complete/search?client=chrome&q=' + encodeURIComponent(clean);
        requestSuggestions(googleUrl).then((results) => {
            if (results && results.length > 0) {
                return resolve(results);
            }
            // Fallback to Bing OpenSearch
            const bingUrl = 'https://api.bing.com/osjson.aspx?query=' + encodeURIComponent(clean);
            return requestSuggestions(bingUrl).then((bingResults) => {
                resolve(bingResults || []);
            });
        }).catch(() => resolve([]));
    });
}

ipcMain.handle('fokk-get-search-suggestions', async (event, query) => {
    return await fetchSearchSuggestions(query);
});

ipcMain.on('fokk-get-search-suggestions', async (event, query) => {
    try {
        const list = await fetchSearchSuggestions(query);
        event.returnValue = JSON.stringify(list);
    } catch (_) {
        event.returnValue = '[]';
    }
});

ipcMain.on('fokk-open-new-tab', () => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof createTab === 'function') createTab(START_PAGE_URL);`);
    }
});

ipcMain.on('fokk-new-private-tab', () => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof createTab === 'function') createTab(START_PAGE_URL, { isPrivate: true });`);
    }
});

ipcMain.on('fokk-open-private-tabs', () => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof createTab === 'function') createTab(START_PAGE_URL, { isPrivate: true });`);
    }
});

ipcMain.on('fokk-open-menu', () => {
    if (mainWindow) {
        executeInMainWindow(`
            if (desktopBrowserMenu) {
                desktopBrowserMenu.classList.toggle('hidden');
            }
        `);
    }
});

ipcMain.on('fokk-open-hub', (event, hubId) => {
    if (mainWindow) {
        executeInMainWindow(`if (typeof openFeatureHub === 'function') openFeatureHub(${JSON.stringify(hubId)});`);
    }
});

ipcMain.on('fokk-get-tab-count', (event) => {
    event.returnValue = mainWindow ? 1 : 0;
});

// 2b. Native Theme Synchronization (Controls prefers-color-scheme across all websites)
ipcMain.on('fokk-set-theme', (event, theme) => {
    const themeSource = (theme === 'light') ? 'light' : 'dark';
    nativeTheme.themeSource = themeSource;
    webContents.getAllWebContents().forEach(wc => {
        try { wc.send('fokk-theme-changed', themeSource); } catch (_) {}
    });
});

ipcMain.on('fokk-get-theme', (event) => {
    event.returnValue = nativeTheme.themeSource;
});

// 2c. Global Search Engine Synchronization & Persistence
let activeSearchEngine = 'bing';
function getEngineConfigFile() {
    try {
        return path.join(app.getPath('userData'), 'fokk_engine.json');
    } catch (_) {
        return null;
    }
}

function loadSavedSearchEngine() {
    try {
        const file = getEngineConfigFile();
        if (file && fs.existsSync(file)) {
            const saved = JSON.parse(fs.readFileSync(file, 'utf8'));
            if (saved && saved.engine && typeof saved.engine === 'string') {
                const eng = saved.engine.toLowerCase();
                activeSearchEngine = (eng === 'fokk') ? 'bing' : eng;
            }
        }
    } catch (_) {}
}

ipcMain.on('fokk-set-search-engine', (event, engineId) => {
    if (engineId && typeof engineId === 'string') {
        activeSearchEngine = engineId.toLowerCase();
        try {
            const file = getEngineConfigFile();
            if (file) {
                fs.writeFileSync(file, JSON.stringify({ engine: activeSearchEngine }), 'utf8');
            }
        } catch (_) {}
        webContents.getAllWebContents().forEach(wc => {
            try { wc.send('fokk-search-engine-updated', activeSearchEngine); } catch (_) {}
        });
    }
});

ipcMain.on('fokk-get-search-engine', (event) => {
    loadSavedSearchEngine();
    event.returnValue = activeSearchEngine;
});

// 3. Live News Feeds
ipcMain.on('fokk-get-news-sync', (event, category, region) => {
    const cat = category || 'all';
    const reg = region || 'global';
    const cached = newsService.cache.get(`${reg.toLowerCase()}_${cat.toLowerCase()}`);
    if (cached) {
        event.returnValue = JSON.stringify(cached.data);
    } else {
        newsService.getLiveNews(cat, reg).then(items => {
            broadcastLiveNews(cat, reg, items);
        }).catch(() => {});
        event.returnValue = JSON.stringify([]);
    }
});

ipcMain.on('fokk-refresh-news-sync', (event, category, region) => {
    const cat = category || 'all';
    const reg = region || 'global';
    newsService.getLiveNews(cat, reg, true).then(items => {
        broadcastLiveNews(cat, reg, items);
    }).catch(() => {});
    event.returnValue = JSON.stringify([]);
});

// 4. Adblock Defense & Stats
ipcMain.on('fokk-get-stats', (event) => {
    event.returnValue = JSON.stringify(adblock.getStats());
});

ipcMain.on('fokk-toggle-shield', (event, val) => {
    if (typeof val === 'boolean') {
        shieldEnabled = val;
    } else {
        shieldEnabled = !shieldEnabled;
    }
    event.returnValue = shieldEnabled;
});

ipcMain.on('fokk-get-shield-status', (event) => {
    event.returnValue = shieldEnabled;
});

ipcMain.on('fokk-sync-whitelist', (event, domains) => {
    adblock.setWhitelist(domains);
});

ipcMain.on('fokk-sync-blacklist', (event, domains) => {
    adblock.setCustomBlocked(domains);
});

// 5. DoH Resolver Configuration
ipcMain.on('fokk-set-doh', (event, providerKey) => {
    try {
        const endpoint = DOH_PROVIDERS[providerKey];
        if (endpoint && app.configureHostResolver) {
            app.configureHostResolver({
                secureDnsMode: 'secure',
                secureDnsServers: [endpoint]
            });
            console.log(`[DoH] Configured DoH Resolver: ${providerKey} (${endpoint})`);
        } else if (app.configureHostResolver) {
            app.configureHostResolver({
                secureDnsMode: 'off'
            });
            console.log('[DoH] DoH disabled, using system default resolver');
        }
    } catch (e) {
        console.error('[DoH] Failed to configure host resolver:', e);
    }
});

// 5b. Fokk Shield Tunnel (Privacy VPN & Relay)
ipcMain.on('fokk-vpn-get-status', (event) => {
    event.returnValue = vpnEngine ? vpnEngine.getStatus() : { state: 'disconnected' };
});

ipcMain.on('fokk-vpn-get-locations', (event) => {
    event.returnValue = vpnEngine ? vpnEngine.getLocations() : [];
});

ipcMain.handle('fokk-vpn-check-direct-ip', async () => {
    if (!vpnEngine) return { ip: null, error: 'Browser route service is unavailable.' };
    return await vpnEngine.checkDirectPublicIp();
});

ipcMain.handle('fokk-vpn-toggle', async () => {
    if (!vpnEngine) return { success: false, error: 'VPN Engine not initialized' };
    return await vpnEngine.toggle();
});

ipcMain.handle('fokk-vpn-set-mode', async (event, modeId) => {
    if (!vpnEngine) return false;
    return await vpnEngine.setMode(modeId);
});

ipcMain.handle('fokk-vpn-set-killswitch', (event, enabled) => {
    if (vpnEngine) vpnEngine.setKillSwitch(enabled);
    return true;
});

ipcMain.handle('fokk-vpn-set-custom', (event, config) => {
    if (vpnEngine) vpnEngine.setCustomConfig(config);
    return true;
});

// 5c. Fokk Home-Base (Personal PC Relay Server)
ipcMain.handle('fokk-homebase-status', async () => {
    return homeBaseService ? homeBaseService.getStatus() : { isRunning: false };
});

ipcMain.handle('fokk-homebase-toggle', async () => {
    if (!homeBaseService) return { isRunning: false };
    if (!vpnEngine?.getStatus().veilProActive) {
        return { isRunning: false, error: 'Fokk Veil Pro is required to run a Home-Base relay.' };
    }
    if (homeBaseService.isRunning) {
        return await homeBaseService.stop();
    } else {
        return await homeBaseService.start();
    }
});

// 6. Scripts Serving (Reader Mode & Smart AI Summarizer from APK assets)
ipcMain.handle('fokk-get-reader-script', () => {
    return adblock.readerJs || '';
});

ipcMain.handle('fokk-get-summarizer-script', () => {
    return adblock.summarizerJs || '';
});

ipcMain.handle('fokk-ai-analyze', async (event, params) => {
    if (!fokkAiService) return null;
    try {
        return await fokkAiService.analyzeWebpage(params || {});
    } catch (_) {
        return null;
    }
});

ipcMain.handle('fokk-ai-ask', async (event, params) => {
    if (!fokkAiService) return { answer: 'Fokk AI service is unavailable.', followUps: [], sources: [] };
    try {
        return await fokkAiService.queryInteractiveResearch(params || {});
    } catch (_) {
        return { answer: 'Unable to reach Fokk AI right now. Please try again.', followUps: [], sources: [] };
    }
});

ipcMain.handle('fokk-ai-set-key', (event, key) => {
    if (!fokkAiService) return false;
    return fokkAiService.setApiKey(key);
});

ipcMain.handle('fokk-ai-get-key', () => {
    if (!fokkAiService) return '';
    return fokkAiService.getApiKey();
});

const fokkAuditPageGrants = new Map();

function isPublicAuditPageUrl(value) {
    try {
        const target = new URL(String(value || ''));
        const host = target.hostname.toLowerCase().replace(/\.$/, '');
        if (target.protocol !== 'https:' || target.username || target.password || target.port ||
            !host.includes('.') || host.includes(':') || /^\d+(?:\.\d+){3}$/.test(host)) return false;
        if (['localhost', 'metadata.google.internal'].includes(host) ||
            ['.localhost', '.local', '.internal', '.test', '.invalid'].some(suffix => host.endsWith(suffix))) return false;
        return host.split('.').every(label => label.length > 0 && label.length <= 63 && /^[a-z0-9](?:[a-z0-9-]*[a-z0-9])?$/.test(label));
    } catch (_) {
        return false;
    }
}

function rememberAuditPageUrl(senderId, value) {
    if (!isPublicAuditPageUrl(value)) return;
    try {
        const url = new URL(String(value));
        url.hash = '';
        if (url.hostname === 'news.google.com') return;
        const now = Date.now();
        const granted = fokkAuditPageGrants.get(senderId) || new Map();
        for (const [key, expiresAt] of granted) if (expiresAt <= now) granted.delete(key);
        granted.set(url.href, now + 10 * 60 * 1000);
        while (granted.size > 100) granted.delete(granted.keys().next().value);
        fokkAuditPageGrants.set(senderId, granted);
    } catch (_) {}
}

function rememberAuditPageUrlsFromIndex(senderId, indexUrl, body) {
    try {
        const source = new URL(indexUrl);
        if (source.hostname === 'api.gdeltproject.org') {
            const articles = JSON.parse(body).articles || [];
            for (const article of articles) rememberAuditPageUrl(senderId, article.url);
        } else if (source.hostname === 'html.duckduckgo.com') {
            const anchors = String(body || '').match(/<a\b[^>]*>/gi) || [];
            for (const anchor of anchors) {
                if (!/class\s*=\s*(["'])[^"']*\bresult__a\b[^"']*\1/i.test(anchor)) continue;
                const href = anchor.match(/href\s*=\s*(["'])(.*?)\1/i)?.[2];
                if (!href) continue;
                const link = new URL(href.replace(/&amp;/g, '&'), 'https://html.duckduckgo.com');
                rememberAuditPageUrl(senderId, link.searchParams.get('uddg') || link.href);
            }
        }
    } catch (_) {}
}

ipcMain.handle('fokk-audit-fetch', async (event, url) => {
    try {
        const target = new URL(String(url || ''));
        target.hash = '';
        const allowedTarget = target.protocol === 'https:' && !target.username && !target.password &&
            !target.port && (
                (target.hostname === 'news.google.com' && target.pathname === '/rss/search') ||
                (target.hostname === 'html.duckduckgo.com' && target.pathname === '/html/') ||
                (target.hostname === 'en.wikipedia.org' && target.pathname === '/w/api.php') ||
                ((target.hostname === 'wikidata.org' || target.hostname === 'www.wikidata.org') && target.pathname === '/w/api.php') ||
                (target.hostname === 'api.gdeltproject.org' && target.pathname === '/api/v2/doc/doc')
            );
        const ses = event.sender?.session;
        if (!allowedTarget || !ses || typeof ses.fetch !== 'function') return null;

        // Use the calling browser page's session so evidence queries follow the
        // same proxy/killswitch state as the tab and never fall back to Node's
        // direct HTTP stack.
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), 10_000);
        try {
            const response = await ses.fetch(target.toString(), {
                headers: { Accept: 'application/json, application/xml, text/xml' },
                credentials: 'omit',
                cache: 'no-store',
                redirect: 'follow',
                signal: controller.signal
            });
            if (!response.ok) return null;
            const contentLength = Number(response.headers.get('content-length') || 0);
            if (contentLength > 1_000_000) return null;
            const body = await response.text();
            if (body.length > 1_000_000) return null;
            rememberAuditPageUrlsFromIndex(event.sender.id, target.toString(), body);
            if ((response.headers.get('content-type') || '').toLowerCase().includes('json')) {
                try { return JSON.parse(body); } catch (_) { return null; }
            }
            return body;
        } finally {
            clearTimeout(timer);
        }
    } catch (_) {
        return null;
    }
});

ipcMain.handle('fokk-audit-fetch-page', async (event, url) => {
    try {
        const target = new URL(String(url || ''));
        target.hash = '';
        if (target.protocol !== 'https:' || target.username || target.password || target.port ||
            target.href.length > 4_096 || !isPublicAuditPageUrl(target.href)) return null;
        const granted = fokkAuditPageGrants.get(event.sender.id);
        const expiresAt = granted?.get(target.href) || 0;
        if (!expiresAt || expiresAt <= Date.now()) return null;
        granted.delete(target.href);
        const ses = event.sender?.session;
        if (!ses || typeof ses.fetch !== 'function') return null;

        let currentTarget = target;
        let redirects = 0;
        while (redirects <= 2) {
            const controller = new AbortController();
            const timer = setTimeout(() => controller.abort(), 8_000);
            let response = null;
            try {
                response = await ses.fetch(currentTarget.toString(), {
                    headers: { Accept: 'text/html, application/xhtml+xml, text/plain;q=0.8' },
                    credentials: 'omit',
                    cache: 'no-store',
                    redirect: 'manual',
                    signal: controller.signal
                });
            } finally {
                clearTimeout(timer);
            }
            if (!response) return null;
            if (response.status >= 300 && response.status < 400) {
                const location = response.headers.get('location');
                if (!location) return null;
                const nextUrl = new URL(location, currentTarget);
                nextUrl.hash = '';
                const origHost = target.hostname.toLowerCase();
                const nextHost = nextUrl.hostname.toLowerCase();
                const isSameDomain = nextHost === origHost || nextHost.endsWith(`.${origHost}`) || origHost.endsWith(`.${nextHost}`);
                if (!isPublicAuditPageUrl(nextUrl.href) || !isSameDomain) return null;
                currentTarget = nextUrl;
                redirects++;
                continue;
            }
            const contentType = (response.headers.get('content-type') || '').toLowerCase();
            if (!response.ok || !(contentType.includes('text/html') || contentType.includes('application/xhtml+xml') || contentType.includes('text/plain'))) return null;
            const contentLength = Number(response.headers.get('content-length') || 0);
            if (contentLength > 1_000_000) return null;
            const body = await response.text();
            return body.length <= 1_000_000 ? body : null;
        }
        return null;
    } catch (_) {
        return null;
    }
});

ipcMain.handle('fokk-get-fokko-script', () => {
    try {
        const fokkoJsPath = path.join(ASSETS_DIR, 'fokko_content.js');
        if (fs.existsSync(fokkoJsPath)) return fs.readFileSync(fokkoJsPath, 'utf8');
    } catch (_) {}
    return adblock.fokkoJs || '';
});

ipcMain.handle('fokk-get-fokko-css', () => {
    try {
        const fokkoCssPath = path.join(ASSETS_DIR, 'fokko_content.css');
        if (fs.existsSync(fokkoCssPath)) return fs.readFileSync(fokkoCssPath, 'utf8');
    } catch (_) {}
    return adblock.fokkoCss || '';
});

ipcMain.handle('fokk-get-torrent-url', () => {
    const torrentPath = path.join(ASSETS_DIR, 'fokk_webtorrent.html');
    if (fs.existsSync(torrentPath)) return `file://${torrentPath}`;
    return null;
});

// 7. Session Burn & Clear Browsing Data
ipcMain.handle('fokk-burn-session', async () => {
    try {
        const defaultSess = session.defaultSession;
        const persistSess = session.fromPartition('persist:fokk_default_session');
        const clearOpts = {
            storages: ['cookies', 'localstorage', 'cache', 'shadercache', 'websql', 'indexdb', 'serviceworkers', 'cachestorage']
        };
        await Promise.all([
            defaultSess.clearStorageData(clearOpts).catch(() => {}),
            defaultSess.clearCache().catch(() => {}),
            persistSess.clearStorageData(clearOpts).catch(() => {}),
            persistSess.clearCache().catch(() => {})
        ]);
        downloadItems.length = 0;
        return { success: true };
    } catch (e) {
        return { success: false, error: e.message };
    }
});

ipcMain.handle('fokk-clear-data', async (event, options) => {
    try {
        await session.defaultSession.clearStorageData(options || {});
        try {
            await session.fromPartition('persist:fokk_default_session').clearStorageData(options || {});
        } catch (_) {}
        return { success: true };
    } catch (e) {
        return { success: false, error: e.message };
    }
});

// 7a. Google & YouTube Session Security Guard (prevents foreign cookie jar corruption)
ipcMain.handle('fokk-sync-google-session', async () => {
    return { success: false, error: 'Foreign session import disabled to maintain cookie integrity' };
});

// 7b. Downloads Manager Handlers
ipcMain.handle('fokk-get-downloads', () => {
    return downloadItems;
});

ipcMain.handle('fokk-open-download-file', async (event, filePath) => {
    if (!filePath || !fs.existsSync(filePath)) return { success: false, error: 'File not found on disk' };
    const err = await shell.openPath(filePath);
    return { success: !err, error: err };
});

ipcMain.handle('fokk-show-in-folder', async (event, filePath) => {
    if (filePath && fs.existsSync(filePath)) {
        shell.showItemInFolder(filePath);
        return { success: true };
    }
    const dlFolder = app.getPath('downloads');
    shell.openPath(dlFolder);
    return { success: true };
});

ipcMain.handle('fokk-open-downloads-folder', async () => {
    const dlFolder = app.getPath('downloads');
    await shell.openPath(dlFolder);
    return { success: true };
});

ipcMain.handle('fokk-clear-downloads', () => {
    downloadItems.length = 0;
    return { success: true };
});


// 8. Custom Wallpaper & Avatar Pickers
let customWallpaperBase64 = '';
ipcMain.on('fokk-get-wallpaper-data', (event) => {
    event.returnValue = customWallpaperBase64;
});

ipcMain.handle('fokk-pick-avatar', async () => {
    if (!mainWindow) return null;
    const result = await dialog.showOpenDialog(mainWindow, {
        title: 'Choose Profile Avatar',
        filters: [{ name: 'Images', extensions: ['jpg', 'jpeg', 'png', 'webp', 'gif', 'svg'] }],
        properties: ['openFile']
    });

    if (!result.canceled && result.filePaths.length > 0) {
        try {
            const filePath = result.filePaths[0];
            const ext = path.extname(filePath).replace('.', '') || 'png';
            const data = fs.readFileSync(filePath).toString('base64');
            return `data:image/${ext === 'svg' ? 'svg+xml' : ext};base64,${data}`;
        } catch (e) {
            console.error('[Avatar] Error reading file:', e);
        }
    }
    return null;
});

ipcMain.handle('fokk-pick-wallpaper', async () => {
    if (!mainWindow) return null;
    const { dialog } = require('electron');
    const result = await dialog.showOpenDialog(mainWindow, {
        title: 'Select Custom Wallpaper',
        filters: [{ name: 'Images', extensions: ['jpg', 'jpeg', 'png', 'webp', 'avif'] }],
        properties: ['openFile']
    });

    if (!result.canceled && result.filePaths.length > 0) {
        try {
            const filePath = result.filePaths[0];
            const ext = path.extname(filePath) || '.jpg';
            const userDataDir = app.getPath('userData');
            const destPath = path.join(userDataDir, 'fokk_custom_wallpaper' + ext);
            fs.copyFileSync(filePath, destPath);
            // Return safe local file URL that webviews and browser can load without exceeding localStorage quotas
            const fileUrl = 'file:///' + destPath.replace(/\\/g, '/');
            return fileUrl;
        } catch (e) {
            console.error('[Wallpaper] Error saving wallpaper file, falling back to base64:', e);
            try {
                const filePath = result.filePaths[0];
                const ext = path.extname(filePath).replace('.', '') || 'jpeg';
                const data = fs.readFileSync(filePath).toString('base64');
                return `data:image/${ext};base64,${data}`;
            } catch (err) {
                console.error('[Wallpaper] Base64 fallback error:', err);
            }
        }
    }
    return null;
});

// 9. In-App Single-Click Auto-Updater (electron-updater + GitHub Releases API)
let autoUpdater = null;
try {
    const eu = require('electron-updater');
    autoUpdater = eu.autoUpdater;
    autoUpdater.autoDownload = false;
    autoUpdater.autoInstallOnAppQuit = true;
    autoUpdater.on('download-progress', (p) => {
        webContents.getAllWebContents().forEach(wc => {
            try { wc.send('fokk-update-progress', { percent: Math.round(p.percent), transferred: p.transferred, total: p.total }); } catch(_) {}
        });
    });
    autoUpdater.on('update-downloaded', () => {
        webContents.getAllWebContents().forEach(wc => {
            try { wc.send('fokk-update-downloaded'); } catch(_) {}
        });
    });
} catch (_) {}

function compareVersions(v1, v2) {
    const p1 = (v1 || '0').replace(/^v/i, '').split('.').map(x => parseInt(x, 10) || 0);
    const p2 = (v2 || '0').replace(/^v/i, '').split('.').map(x => parseInt(x, 10) || 0);
    for (let i = 0; i < Math.max(p1.length, p2.length); i++) {
        const a = p1[i] || 0;
        const b = p2[i] || 0;
        if (a > b) return 1;
        if (a < b) return -1;
    }
    return 0;
}

function fetchJson(url) {
    return new Promise((resolve, reject) => {
        const req = https.get(url, { headers: { 'User-Agent': 'FokkBrowser-Updater', 'Accept': 'application/vnd.github.v3+json' } }, (res) => {
            if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
                return fetchJson(res.headers.location).then(resolve).catch(reject);
            }
            if (res.statusCode !== 200) {
                return reject(new Error(`HTTP ${res.statusCode}`));
            }
            let data = '';
            res.on('data', chunk => data += chunk);
            res.on('end', () => {
                try { resolve(JSON.parse(data)); } catch(e) { reject(e); }
            });
        });
        req.on('error', reject);
        req.setTimeout(10000, () => { req.destroy(); reject(new Error('Timeout')); });
    });
}

ipcMain.handle('fokk-check-update', async () => {
    const currentVersion = app.getVersion() || '1.0.0';
    try {
        let releases = [];
        try {
            const list = await fetchJson('https://api.github.com/repos/fokk-labs/fokknox/releases?per_page=15');
            if (Array.isArray(list)) releases = list;
        } catch (_) {}

        // Fallback to latest single release if list fails
        if (releases.length === 0) {
            try {
                const single = await fetchJson('https://api.github.com/repos/fokk-labs/fokknox/releases/latest');
                if (single && single.tag_name) releases = [single];
            } catch (_) {}
        }

        if (releases.length === 0) {
            return { available: false, currentVersion, error: 'No releases found' };
        }

        // Helper to check if asset matches current platform
        const findPlatformAsset = (assets) => {
            if (!Array.isArray(assets)) return null;
            if (process.platform === 'linux') {
                return assets.find(a => a.name.endsWith('.AppImage')) || assets.find(a => a.name.endsWith('.deb'));
            } else if (process.platform === 'win32') {
                return assets.find(a => a.name.endsWith('-win.zip') || a.name.endsWith('.zip') || a.name.endsWith('.exe'));
            } else if (process.platform === 'darwin') {
                return assets.find(a => a.name.endsWith('-mac.zip') || a.name.endsWith('.dmg') || a.name.endsWith('.zip'));
            }
            return null;
        };

        // Filter releases: specifically prioritize desktop releases or releases with desktop assets
        let targetRelease = null;
        let matchedAsset = null;

        for (const rel of releases) {
            const tag = (rel.tag_name || '').toLowerCase();
            const asset = findPlatformAsset(rel.assets || []);
            // Matches if tag indicates desktop or it contains desktop assets
            if (tag.startsWith('desktop-') || asset) {
                targetRelease = rel;
                matchedAsset = asset;
                break;
            }
        }

        // If no specifically desktop-tagged release found, fall back to first release
        if (!targetRelease) {
            targetRelease = releases[0];
            matchedAsset = findPlatformAsset(targetRelease.assets || []);
        }

        const rawTag = targetRelease.tag_name || '';
        // Extract clean semantic version, removing 'desktop-v', 'desktop-', 'v'
        const latestVersion = rawTag.replace(/^desktop-v?/i, '').replace(/^v/i, '') || '1.0.0';
        const isNewer = compareVersions(latestVersion, currentVersion) > 0;

        return {
            available: isNewer,
            currentVersion,
            latestVersion,
            releaseName: targetRelease.name || rawTag,
            releaseNotes: targetRelease.body || '',
            publishedAt: targetRelease.published_at || '',
            downloadUrl: matchedAsset ? matchedAsset.browser_download_url : (targetRelease.html_url || 'https://github.com/fokk-labs/fokknox/releases'),
            fileName: matchedAsset ? matchedAsset.name : `fokk-browser-${latestVersion}`,
            fileSize: matchedAsset ? matchedAsset.size : 0
        };
    } catch (err) {
        return {
            available: false,
            currentVersion,
            error: err.message
        };
    }
});

ipcMain.handle('fokk-download-update', async (event, args) => {
    // Alias to ensure 100% compatibility with any caller invoking fokk-download-update
    return startUpdateDownloadInternal(event, args || {});
});

async function startUpdateDownloadInternal(event, { downloadUrl, fileName }) {
    return new Promise((resolve, reject) => {
        try {
            const updatesDir = path.join(app.getPath('userData'), 'updates');
            if (!fs.existsSync(updatesDir)) fs.mkdirSync(updatesDir, { recursive: true });
            const targetPath = path.join(updatesDir, fileName || 'FokkBrowser-Update');

            function download(url) {
                https.get(url, { headers: { 'User-Agent': 'FokkBrowser-Updater' } }, (res) => {
                    if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
                        return download(res.headers.location);
                    }
                    if (res.statusCode !== 200) {
                        return reject(new Error(`Download failed with HTTP ${res.statusCode}`));
                    }
                    const total = parseInt(res.headers['content-length'] || '0', 10);
                    let transferred = 0;
                    const fileStream = fs.createWriteStream(targetPath);

                    res.on('data', (chunk) => {
                        transferred += chunk.length;
                        const percent = total > 0 ? Math.round((transferred / total) * 100) : 0;
                        try {
                            event.sender.send('fokk-update-progress', { percent, transferred, total });
                        } catch (_) {}
                    });

                    fileStream.on('finish', () => {
                        fileStream.close(() => {
                            if (process.platform === 'linux') {
                                try { fs.chmodSync(targetPath, 0o755); } catch (_) {}
                            }
                            resolve({ success: true, filePath: targetPath });
                        });
                    });

                    res.pipe(fileStream);
                }).on('error', (err) => {
                    reject(err);
                });
            }

            download(downloadUrl);
        } catch (e) {
            reject(e);
        }
    });
}

ipcMain.handle('fokk-start-update', async (event, args) => {
    return startUpdateDownloadInternal(event, args || {});
});

ipcMain.handle('fokk-install-update', async (event, { filePath }) => {
    if (autoUpdater && autoUpdater.quitAndInstall) {
        try {
            autoUpdater.quitAndInstall();
            return { success: true };
        } catch (_) {}
    }

    if (filePath && fs.existsSync(filePath)) {
        if (process.platform === 'linux' && filePath.endsWith('.AppImage')) {
            const child = spawn(filePath, [], { detached: true, stdio: 'ignore' });
            child.unref();
            app.quit();
            return { success: true };
        } else {
            shell.openPath(filePath);
            return { success: true };
        }
    }
    return { success: false };
});

// Application Lifecycle
app.whenReady().then(() => {
    app.setName('ondwave');
    if (process.platform === 'win32' && app.setAppUserModelId) app.setAppUserModelId('com.adshield.fokk');
    nativeTheme.themeSource = 'dark';
    app.userAgentFallback = CHROME_USER_AGENT;
    createWindow();

    // Configure high-speed DoH with automatic fallback so CDN geo-routing (Cloudflare/Akamai/Spotify) functions with 0ms stall
    try {
        if (app.configureHostResolver) {
            app.configureHostResolver({
                secureDnsMode: 'automatic',
                secureDnsServers: [DOH_PROVIDERS.cloudflare, DOH_PROVIDERS.google]
            });
        }
    } catch (_) {}

    // Pre-warm real live RSS news in background for immediate render
    ['global', 'in', 'uk', 'ca', 'de', 'au'].forEach(reg => {
        newsService.getLiveNews('all', reg).catch(() => {});
    });

    app.on('activate', () => {
        if (BrowserWindow.getAllWindows().length === 0) createWindow();
    });
});

app.on('before-quit', async () => {
    try {
        const persistSess = session.fromPartition('persist:fokk_default_session');
        if (persistSess && persistSess.cookies) {
            await persistSess.cookies.flushStore();
        }
    } catch (_) {}
});

app.on('window-all-closed', () => {
    if (process.platform !== 'darwin') {
        app.quit();
    }
});
