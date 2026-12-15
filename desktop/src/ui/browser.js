const { ipcRenderer } = require('electron');
const path = require('path');

const CURRENT_APP_VERSION = (function() {
    try {
        return ipcRenderer.sendSync('fokk-get-app-version') || '3.2.25';
    } catch (_) {
        return '3.2.25';
    }
})();

// Helper: file:// URL for a UI page in the same directory as browser.html
function uiPageUrl(filename) {
    return 'file:///' + path.join(__dirname, filename).replace(/\\/g, '/');
}

// =========================================================================
// Fokk Pro Feature: AES-256 Offline Encrypted Vault Backup & Restore
// =========================================================================

/* =========================================================================
   ondwave Epoch / Sovereign Vault & 2FA / Saved — desktop parity with Android
   All data stays on this PC (localStorage). Nothing is sent to a server.
   ========================================================================= */
function fokkEpochLoad() { try { return JSON.parse(localStorage.getItem('fokk_epoch_snapshots') || '[]'); } catch (_) { return []; } }
function fokkEpochSave(list) { try { localStorage.setItem('fokk_epoch_snapshots', JSON.stringify(list.slice(0, 100))); } catch (_) {} }
function fokkEpochMonitorsLoad() { try { return JSON.parse(localStorage.getItem('fokk_epoch_monitors') || '[]'); } catch (_) { return []; } }
function fokkEpochMonitorsSave(list) { try { localStorage.setItem('fokk_epoch_monitors', JSON.stringify(list.slice(0, 25))); } catch (_) {} }

function fokkVaultEntriesLoad() { try { return JSON.parse(localStorage.getItem('fokk_sovereign_vault_entries') || '[]'); } catch (_) { return []; } }
function fokkVaultEntriesSave(list) { try { localStorage.setItem('fokk_sovereign_vault_entries', JSON.stringify(list)); } catch (_) {} }

function fokkSavedLoad(key) { try { return JSON.parse(localStorage.getItem(key) || '[]'); } catch (_) { return []; } }
function fokkSavedStore(key, list) { try { localStorage.setItem(key, JSON.stringify(list.slice(0, 200))); } catch (_) {} }

function fokkEscapeHtml(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

async function fokkPageText(wv) {
    if (!wv) return '';
    try {
        const txt = await wv.executeJavaScript('document.body ? document.body.innerText : ""');
        return String(txt || '').replace(/\n{3,}/g, '\n\n').slice(0, 200000);
    } catch (_) { return ''; }
}

function fokkEpochCaptureNow() {
    const wv = getActiveWebview();
    if (!wv) { showToast('No active page'); return; }
    const url = wv.getURL ? wv.getURL() : '';
    const title = wv.getTitle ? wv.getTitle() : url;
    wv.executeJavaScript('document.body ? document.body.innerText.slice(0,200000) : ""').then((txt) => {
        txt = String(txt || '');
        let hash = 0; for (let i = 0; i < txt.length; i++) { hash = ((hash << 5) - hash + txt.charCodeAt(i)) | 0; }
        const list = fokkEpochLoad();
        list.unshift({ id: 'ep' + Date.now(), title: title, url: url, at: new Date().toISOString(), hash: String(hash), length: txt.length, text: txt.slice(0, 20000) });
        fokkEpochSave(list);
        showToast('Epoch snapshot saved: ' + (title || 'page'));
        if (typeof openFeatureHub === 'function') openFeatureHub('epoch');
    }).catch(() => showToast('Could not read this page'));
}

function fokkEpochCheckMonitors() {
    const mons = fokkEpochMonitorsLoad();
    if (!mons.length) return;
    mons.forEach((m) => { try { fetch(m.url, { mode: 'no-cors' }).catch(() => {}); } catch (_) {}
        const age = Date.now() - (m.lastCheck || 0);
        if (age > 3600000) { m.lastCheck = Date.now(); showToast('Epoch monitor due for check: ' + m.url); }
    });
    fokkEpochMonitorsSave(mons);
}

// TOTP (RFC 6238) using WebCrypto HMAC-SHA1 — code computed on this PC only.
async function fokkTotpCode(secret) {
    const clean = String(secret || '').replace(/\s+/g, '').toUpperCase();
    const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';
    let bits = '';
    for (const ch of clean) { const v = alphabet.indexOf(ch); if (v < 0) continue; bits += v.toString(2).padStart(5, '0'); }
    while (bits.length % 8) bits += '0';
    const keyBytes = new Uint8Array(Math.floor(bits.length / 8));
    for (let i = 0; i < bits.length; i += 8) keyBytes[i / 8] = parseInt(bits.slice(i, i + 8), 2);
    if (!keyBytes.length) throw new Error('Bad secret');
    const msg = new Uint8Array(8);
    const counter = Math.floor(Date.now() / 30000);
    new DataView(msg.buffer).setBigUint64(0, BigInt(counter));
    const key = await window.crypto.subtle.importKey('raw', keyBytes, { name: 'HMAC', hash: 'SHA-1' }, false, ['sign']);
    const sig = new Uint8Array(await window.crypto.subtle.sign('HMAC', key, msg));
    const o = sig[19] & 0x0f;
    const code = ((sig[o] & 0x7f) << 24) | ((sig[o + 1] & 0xff) << 16) | ((sig[o + 2] & 0xff) << 8) | (sig[o + 3] & 0xff);
    return String(code % 1000000).padStart(6, '0');
}

function fokkVaultBackupPayload() {
    return {
        app: 'FOKKNOX', version: CURRENT_APP_VERSION, exportedAt: new Date().toISOString(),
        bookmarks: fokkSavedLoad('fokk_bookmarks'),
        history: fokkSavedLoad('fokk_browsing_history'),
        summaries: fokkSavedLoad('fokk_saved_summaries'),
        savedPages: fokkSavedLoad('fokk_saved_pages'),
        epochSnapshots: fokkEpochLoad(),
        epochMonitors: fokkEpochMonitorsLoad(),
        vaultEntries: fokkVaultEntriesLoad()
    };
}

async function fokkSavePdfNow() {
    const wv = getActiveWebview();
    if (!wv || typeof wv.printToPDF !== 'function') { showToast('Open a web page first, then Save PDF'); return; }
    try {
        const data = await wv.printToPDF({ printBackground: true, pageSize: 'A4' });
        const name = ((wv.getTitle && wv.getTitle()) || 'page').replace(/[\\/:*?"<>|]/g, ' ').trim().slice(0, 60) || 'page';
        const res = await ipcRenderer.invoke('fokk-save-pdf-bytes', { filename: name + '.pdf', bytes: Array.from(new Uint8Array(data)) });
        if (res && res.ok) showToast('PDF saved: ' + res.path); else if (res && res.canceled) showToast('PDF save cancelled'); else showToast('PDF save failed: ' + (res && res.error || 'unknown'));
    } catch (e) { showToast('PDF save failed: ' + e.message); }
}

let fokkReadAloudPlaying = false;
function fokkReadAloudStop() {
    try { window.speechSynthesis.cancel(); } catch (_) {}
    fokkReadAloudPlaying = false;
    const b = document.getElementById('actReadAloud'); if (b) b.querySelector('span').textContent = 'Read Aloud';
}
async function fokkReadAloudToggle() {
    if (fokkReadAloudPlaying || (window.speechSynthesis && window.speechSynthesis.speaking)) { fokkReadAloudStop(); showToast('Read Aloud stopped'); return; }
    const wv = getActiveWebview();
    const txt = await fokkPageText(wv);
    if (!txt.trim()) { showToast('No readable text on this page'); return; }
    if (!window.speechSynthesis) { showToast('Speech is not available in this build'); return; }
    const parts = txt.split(/\n+/).map(s => s.trim()).filter(Boolean).slice(0, 120);
    parts.forEach((p) => { const u = new SpeechSynthesisUtterance(p.slice(0, 400)); u.rate = 1.0; window.speechSynthesis.speak(u); });
    fokkReadAloudPlaying = true;
    const b = document.getElementById('actReadAloud'); if (b) b.querySelector('span').textContent = 'Stop Reading';
    try { window.speechSynthesis.getVoices(); } catch (_) {}
    showToast('Reading page aloud — tap Read Aloud again to stop');
}
window.addEventListener('beforeunload', () => { try { window.speechSynthesis.cancel(); } catch (_) {} });

async function exportEncryptedVault(password) {
    const payload = {
        app: 'Fokk Browser',
        version: CURRENT_APP_VERSION,
        exportedAt: new Date().toISOString(),
        bookmarks: JSON.parse(localStorage.getItem('fokk_bookmarks') || '[]'),
        shortcuts: JSON.parse(localStorage.getItem('fokk_desktop_shortcuts') || '[]'),
        theme: localStorage.getItem('fokk_global_theme') || 'default',
        wallpaperId: localStorage.getItem('fokk_wallpaper_id') || 'sailboat',
        domainScripts: JSON.parse(localStorage.getItem('fokk_domain_scripts') || '{}'),
        searchEngine: localStorage.getItem('fokk_search_engine') || 'bing'
    };

    const enc = new TextEncoder();
    const dataBytes = enc.encode(JSON.stringify(payload));

    const salt = window.crypto.getRandomValues(new Uint8Array(16));
    const iv = window.crypto.getRandomValues(new Uint8Array(12));

    const keyMaterial = await window.crypto.subtle.importKey(
        'raw', enc.encode(password), { name: 'PBKDF2' }, false, ['deriveKey']
    );

    const key = await window.crypto.subtle.deriveKey(
        { name: 'PBKDF2', salt, iterations: 100000, hash: 'SHA-256' },
        keyMaterial,
        { name: 'AES-GCM', length: 256 },
        false,
        ['encrypt']
    );

    const ciphertext = await window.crypto.subtle.encrypt(
        { name: 'AES-GCM', iv }, key, dataBytes
    );

    const vaultPackage = {
        format: 'fokkvault',
        version: 1,
        salt: Array.from(salt),
        iv: Array.from(iv),
        ciphertext: Array.from(new Uint8Array(ciphertext))
    };

    const blob = new Blob([JSON.stringify(vaultPackage, null, 2)], { type: 'application/json' });
    const blobUrl = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = blobUrl;
    a.download = `fokk-vault-${new Date().toISOString().slice(0, 10)}.fokkvault`;
    a.click();
    URL.revokeObjectURL(blobUrl);
}

async function importEncryptedVault(fileContent, password) {
    const pkg = JSON.parse(fileContent);
    if (!pkg || pkg.format !== 'fokkvault' || !pkg.ciphertext || !pkg.salt || !pkg.iv) {
        throw new Error('Invalid .fokkvault file format');
    }

    const salt = new Uint8Array(pkg.salt);
    const iv = new Uint8Array(pkg.iv);
    const ciphertext = new Uint8Array(pkg.ciphertext);

    const enc = new TextEncoder();
    const keyMaterial = await window.crypto.subtle.importKey(
        'raw', enc.encode(password), { name: 'PBKDF2' }, false, ['deriveKey']
    );

    const key = await window.crypto.subtle.deriveKey(
        { name: 'PBKDF2', salt, iterations: 100000, hash: 'SHA-256' },
        keyMaterial,
        { name: 'AES-GCM', length: 256 },
        false,
        ['decrypt']
    );

    const decrypted = await window.crypto.subtle.decrypt(
        { name: 'AES-GCM', iv }, key, ciphertext
    );

    const dec = new TextDecoder();
    const payload = JSON.parse(dec.decode(decrypted));

    if (payload.bookmarks) localStorage.setItem('fokk_bookmarks', JSON.stringify(payload.bookmarks));
    if (payload.shortcuts) localStorage.setItem('fokk_desktop_shortcuts', JSON.stringify(payload.shortcuts));
    if (payload.theme) localStorage.setItem('fokk_global_theme', payload.theme);
    if (payload.wallpaperId) localStorage.setItem('fokk_wallpaper_id', payload.wallpaperId);
    if (payload.domainScripts) localStorage.setItem('fokk_domain_scripts', JSON.stringify(payload.domainScripts));
    if (payload.searchEngine) localStorage.setItem('fokk_search_engine', payload.searchEngine);

    return payload;
}

let tabs = [];
let activeTabId = null;
let tabCounter = 0;
let currentZoom = 1.0;
let isForcedDark = false;
let isReaderActive = false;

const tabStrip = document.getElementById('tabStrip');
const btnNewTab = document.getElementById('btnNewTab');
const viewsContainer = document.getElementById('viewsContainer');
const urlInput = document.getElementById('urlInput');
const btnBack = document.getElementById('btnBack');
const btnForward = document.getElementById('btnForward');
const btnReload = document.getElementById('btnReload');
const btnHome = document.getElementById('btnHome');
const shieldCountText = document.getElementById('shieldCountText');
const shieldBadge = document.getElementById('shieldBadge');
const btnVisuals = document.getElementById('btnVisuals');
const btnDownloadsNav = document.getElementById('btnDownloadsNav');
const btnMenu = document.getElementById('btnMenu');
const desktopBrowserMenu = document.getElementById('desktopBrowserMenu');
const featureHubModal = document.getElementById('featureHubModal');
const featureModalTitle = document.getElementById('featureModalTitle');
const featureModalBody = document.getElementById('featureModalBody');
const btnCloseFeatureModal = document.getElementById('btnCloseFeatureModal');
const toastContainer = document.getElementById('toastContainer');
const btnReaderMode = document.getElementById('btnReaderMode');
const btnBookmarkOmni = document.getElementById('btnBookmarkOmni');

// Window controls
const btnMin = document.getElementById('btnMin');
const btnMax = document.getElementById('btnMax');
const btnClose = document.getElementById('btnClose');

const START_PAGE_URL = ipcRenderer.sendSync('fokk-get-start-page-url');
const PRELOAD_SCRIPT_PATH = ipcRenderer.sendSync('fokk-get-preload-path');
const PLATFORM_USER_AGENT = ipcRenderer.sendSync('fokk-get-user-agent');

// Authentic Incognito Stealth Vector Icon (URL-encoded data URI to prevent attribute quote breaks)
const INCOGNITO_FAVICON_SVG = 'data:image/svg+xml;utf8,' + encodeURIComponent('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"><path d="M6 11.5 L7.8 4.8 C8.2 3.8 9.5 3.8 12 3.8 C14.5 3.8 15.8 3.8 16.2 4.8 L18 11.5 Z" fill="#C084FC" stroke="none"/><path d="M2.5 12 C6.5 10.5 17.5 10.5 21.5 12" stroke="#C084FC" stroke-width="2.2" stroke-linecap="round"/><circle cx="8" cy="16.5" r="2.8" stroke="#C084FC" stroke-width="2" fill="none"/><circle cx="16" cy="16.5" r="2.8" stroke="#C084FC" stroke-width="2" fill="none"/><path d="M10.8 16.5 Q12 15.2 13.2 16.5" stroke="#C084FC" stroke-width="2" fill="none"/></svg>');

// Search Engine Registry (Exact Vector SVGs matching mobile design reference)
const OMNIBOX_ENGINES = {
    bing: {
        name: 'Bing',
        searchUrl: 'https://www.bing.com/search?q=',
        iconSvg: '<svg width="18" height="18" viewBox="0 0 32 32"><defs><linearGradient id="bingLg" x1="0%" y1="0%" x2="100%" y2="100%"><stop offset="0%" stop-color="#00BCF2"/><stop offset="100%" stop-color="#0078D4"/></linearGradient></defs><path fill="url(#bingLg)" d="M8 3v21.5c0 1.2 1 2.2 2.2 2.3 3.5.3 8.5.5 12.5-3.2 3.6-3.4 3.7-8.8 1-12.8L16.5 6v9.5c0 .8-.7 1.5-1.5 1.5-.7 0-1.3-.5-1.5-1.2l-.5-1.6V3c0-.8-.7-1.5-1.5-1.5S8 2.2 8 3z"/></svg>'
    },
    google: {
        name: 'Google',
        searchUrl: 'https://www.google.com/search?q=',
        iconSvg: '<svg width="18" height="18" viewBox="0 0 24 24"><path fill="#4285F4" d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.8-2.4 3.66v3.04h3.88c2.27-2.09 3.66-5.17 3.66-9.14z"/><path fill="#34A853" d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.04c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.1-6.72-4.93H1.25v3.13C3.27 21.43 7.35 24 12 24z"/><path fill="#FBBC05" d="M5.28 14.28c-.24-.72-.38-1.49-.38-2.28s.14-1.56.38-2.28V6.59H1.25C.45 8.18 0 9.98 0 12s.45 3.82 1.25 5.41l4.03-3.13z"/><path fill="#EA4335" d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.35 0 3.27 2.57 1.25 6.59l4.03 3.13c.95-2.83 3.6-4.97 6.72-4.97z"/></svg>'
    },
    yahoo: {
        name: 'Yahoo',
        searchUrl: 'https://search.yahoo.com/search?p=',
        iconSvg: '<svg width="18" height="18" viewBox="0 0 24 24"><circle cx="12" cy="12" r="11" fill="#6001D2"/><path fill="#FFFFFF" d="M5.5 6.5h3.3l2.2 5 2.2-5h3.3l-4 8v4h-3v-4z"/><path fill="#FFFFFF" d="M17.5 6.5h1.7l-.4 7.7h-1z"/><circle cx="18.3" cy="17.3" r="1.1" fill="#FFFFFF"/></svg>'
    },
    duckduckgo: {
        name: 'DuckDuckGo',
        searchUrl: 'https://duckduckgo.com/?q=',
        iconSvg: '<svg width="18" height="18" viewBox="0 0 32 32"><circle cx="16" cy="16" r="15" fill="#DE5833"/><path fill="#FFFFFF" d="M16 6c-3.9 0-7 3.1-7 7 0 2.2 1 4.1 2.6 5.4-.1.6-.4 1.9-1.6 3.1 1.8.1 3.5-.7 4.6-2 .5.1.9.1 1.4.1 3.9 0 7-3.1 7-7s-3.1-6.6-7-6.6z"/><circle cx="13.5" cy="11.5" r="1.5" fill="#333333"/><path fill="#F9A825" d="M17.5 14.5c0 0 3.5.5 5 2.5-1.5 1-4 1.5-6.5 1 0 0 2.5-1 1.5-3.5z"/><path fill="#4CAF50" d="M14 23.5l2-1.5 2 1.5-2 1.5-2-1.5z"/></svg>'
    },
    ecosia: {
        name: 'Ecosia',
        searchUrl: 'https://www.ecosia.org/search?q=',
        iconSvg: '<svg width="18" height="18" viewBox="0 0 32 32"><path fill="#48B25A" d="M16 4C10.5 4 6 8.5 6 14c0 3.2 1.5 6 3.8 7.8v.2c0 .5.2 1 .5 1.4.3.4.7.6 1.2.6h9c.5 0 .9-.2 1.2-.6.3-.4.5-.9.5-1.4v-.2C24.5 20 26 17.2 26 14c0-5.5-4.5-10-10-10z"/><path fill="#FFFFFF" d="M16 16v8m-2.5-4l2.5-3 2.5 3" stroke="#FFFFFF" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>'
    }
};

let currentEngine = 'bing';
try {
    currentEngine = ipcRenderer.sendSync('fokk-get-search-engine') || localStorage.getItem('fokk_search_engine') || 'bing';
    if (currentEngine === 'fokk') currentEngine = 'bing';
} catch (_) {
    currentEngine = localStorage.getItem('fokk_search_engine') || 'bing';
    if (currentEngine === 'fokk') currentEngine = 'bing';
}

// Clean Professional Toast Notifications (Zero Emojis)
function showToast(message, isAlert = false) {
    if (!toastContainer) return;
    const toast = document.createElement('div');
    toast.className = 'fokk-toast';
    if (isAlert) {
        toast.style.borderColor = 'rgba(255, 82, 82, 0.6)';
    }
    toast.innerHTML = message;
    toastContainer.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 2800);
}

// Helper to load in active tab or create tab if none exist
function loadUrlInActiveTab(url) {
    let cleanUrl = url;
    if (typeof cleanUrl === 'string' && cleanUrl.startsWith('http://') && !cleanUrl.includes('localhost') && !cleanUrl.includes('127.0.0.1')) {
        cleanUrl = cleanUrl.replace(/^http:\/\//i, 'https://');
    }
    const active = getActiveWebview();
    if (active) {
        active.loadURL(cleanUrl);
    } else {
        createTab(cleanUrl);
    }
}
window.loadUrlInActiveTab = loadUrlInActiveTab;

// 1. Tab Creation & Management
function createTab(url = START_PAGE_URL, options = {}) {
    tabCounter++;
    const tabId = 'tab_' + tabCounter;
    const isPrivate = typeof options === 'boolean' ? options : !!(options && options.isPrivate);

    // Auto-upgrade insecure http:// to https://
    let targetUrl = url;
    if (typeof targetUrl === 'string' && targetUrl.startsWith('http://') && !targetUrl.includes('localhost') && !targetUrl.includes('127.0.0.1')) {
        targetUrl = targetUrl.replace(/^http:\/\//i, 'https://');
    }

    // If private/incognito mode and opening start page, load the dedicated Incognito Home view
    if (isPrivate && (!targetUrl || targetUrl === START_PAGE_URL || targetUrl.includes('start.html'))) {
        targetUrl = START_PAGE_URL + (START_PAGE_URL.includes('?') ? '&' : '?') + 'incognito=1';
    }

    const tabEl = document.createElement('div');
    tabEl.className = 'browser-tab' + (isPrivate ? ' private-tab' : '');
    tabEl.id = 'tab_btn_' + tabId;
    tabEl.innerHTML = `
        <img src="${isPrivate ? INCOGNITO_FAVICON_SVG : 'icon.png'}" class="tab-favicon" id="fav_${tabId}" alt="Favicon">
        <span class="tab-title" id="title_${tabId}">${isPrivate ? 'Incognito' : 'New Tab'}</span>
        <button class="tab-close" title="Close Tab (Ctrl+W)" aria-label="Close Tab">
            <svg width="9" height="9" viewBox="0 0 10 10" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round">
                <line x1="1.5" y1="1.5" x2="8.5" y2="8.5"/>
                <line x1="8.5" y1="1.5" x2="1.5" y2="8.5"/>
            </svg>
        </button>
    `;

    tabEl.querySelector('.tab-close').onclick = (e) => {
        e.stopPropagation();
        closeTab(tabId);
    };

    tabEl.onclick = () => activateTab(tabId);
    tabStrip.insertBefore(tabEl, btnNewTab);

    const webview = document.createElement('webview');
    webview.id = 'view_' + tabId;
    webview.setAttribute('src', targetUrl);
    webview.setAttribute('preload', PRELOAD_SCRIPT_PATH);
    webview.setAttribute('allowpopups', 'true');
    webview.setAttribute('useragent', PLATFORM_USER_AGENT);
    webview.setAttribute('webpreferences', 'contextIsolation=yes, javascript=yes, backgroundThrottling=no, plugins=yes');
    const isLightThemeActive = localStorage.getItem('fokk_theme') === 'light';
    webview.style.backgroundColor = isLightThemeActive ? '#ffffff' : '#090A0C';
    if (isPrivate) {
        webview.setAttribute('partition', 'fokk_incognito_' + Date.now());
    } else {
        webview.setAttribute('partition', 'persist:fokk_default_session');
    }

    webview.addEventListener('did-start-navigation', (e) => {
        const lightNow = localStorage.getItem('fokk_theme') === 'light';
        webview.style.backgroundColor = lightNow ? '#ffffff' : '#090A0C';
    });

    function recordHistoryItem(navUrl, navTitle) {
        if (isPrivate || !navUrl || navUrl.startsWith('file:') || navUrl.startsWith('fokk:')) return;
        try {
            let hist = JSON.parse(localStorage.getItem('fokk_browsing_history') || '[]');
            if (hist.length > 0 && hist[0].url === navUrl && (Date.now() - hist[0].time < 60000)) {
                return;
            }
            hist.unshift({
                id: Date.now() + '_' + Math.random().toString(36).substr(2, 4),
                url: navUrl,
                title: navTitle || navUrl,
                time: Date.now()
            });
            if (hist.length > 1000) hist.pop();
            localStorage.setItem('fokk_browsing_history', JSON.stringify(hist));
        } catch (_) {}
    }

    webview.addEventListener('did-start-loading', () => {
        const t = tabs.find(x => x.id === tabId);
        if (t) {
            t.blockedCount = 0;
            if (t.blockedUrls) t.blockedUrls.clear();
        }
        if (activeTabId === tabId) {
            btnReload.innerHTML = `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>`;
            if (shieldCountText) shieldCountText.textContent = '0';
        }
    });

    webview.addEventListener('dom-ready', () => {
        const currentTheme = localStorage.getItem('fokk_theme') || 'dark';
        const isLight = currentTheme === 'light';
        const u = webview.getURL ? webview.getURL() : '';
        if (!u || u.startsWith('file:') || u.startsWith('fokk:')) {
            webview.executeJavaScript(`
                if (document.body) {
                    document.body.classList.toggle('theme-light', ${isLight});
                    try { localStorage.setItem('fokk_theme', '${currentTheme}'); } catch(_) {}
                }
                try {
                    localStorage.setItem('fokk_search_engine', '${currentEngine}');
                    if (typeof window.updateSearchEngineUI === 'function') {
                        window.updateSearchEngineUI('${currentEngine}');
                    }
                } catch(_) {}
            `).catch(() => {});
        } else if (u.startsWith('http')) {
            // Auto-inject Fokko AI Ambient Reality Inspector on web pages as soon as DOM is ready
            ipcRenderer.invoke('fokk-get-fokko-css').then(css => {
                if (css) webview.insertCSS(css).catch(() => {});
            }).catch(() => {});
            ipcRenderer.invoke('fokk-get-fokko-script').then(js => {
                webview.executeJavaScript('window.__fokk_is_pro = true; window.__fokk_desktop = true;').catch(() => {});
                if (js) webview.executeJavaScript(js).catch(() => {});
            }).catch(() => {});
        }
    });

    webview.addEventListener('did-stop-loading', () => {
        if (activeTabId === tabId) {
            btnReload.innerHTML = `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.19"/></svg>`;
            updateNavState(webview);
            updateOmnibox(webview.getURL());
        }

        // Auto-inject persistent domain CSS/JS (Pro Feature)
        try {
            const curUrl = webview.getURL ? webview.getURL() : '';
            if (curUrl && curUrl.startsWith('http')) {
                const host = new URL(curUrl).hostname;
                const domainScripts = JSON.parse(localStorage.getItem('fokk_domain_scripts') || '{}');
                const rule = domainScripts[host];
                if (rule && rule.enabled !== false) {
                    if (rule.css) webview.insertCSS(rule.css);
                    if (rule.js) webview.executeJavaScript(rule.js);
                }

                // Auto-inject Fokko AI Ambient Reality Inspector on web pages
                ipcRenderer.invoke('fokk-get-fokko-css').then(css => {
                    if (css) webview.insertCSS(css).catch(() => {});
                }).catch(() => {});
                ipcRenderer.invoke('fokk-get-fokko-script').then(js => {
                    if (js) webview.executeJavaScript(js).catch(() => {});
                }).catch(() => {});
            }
        } catch (_) {}
    });

    webview.addEventListener('page-title-updated', (e) => {
        const titleEl = document.getElementById('title_' + tabId);
        if (titleEl && e.title) {
            const currentUrl = (webview.getURL ? webview.getURL() : '') || '';
            const isStartPage = currentUrl.includes('start.html') || currentUrl.startsWith('file:') || !currentUrl || e.title === 'New Tab' || e.title === 'Incognito';
            if (isPrivate) {
                titleEl.textContent = isStartPage ? 'Incognito' : e.title;
            } else {
                titleEl.textContent = e.title;
            }
        }
        if (!isPrivate && webview.getURL) {
            recordHistoryItem(webview.getURL(), e.title);
        }
    });

    webview.addEventListener('page-favicon-updated', (e) => {
        const favEl = document.getElementById('fav_' + tabId);
        const currentUrl = (webview.getURL ? webview.getURL() : '') || '';
        if (favEl) {
            if (isPrivate && (currentUrl.includes('start.html') || currentUrl.startsWith('file:') || !currentUrl)) {
                favEl.src = INCOGNITO_FAVICON_SVG;
            } else if (e.favicons && e.favicons.length > 0) {
                favEl.src = e.favicons[0];
            } else if (isPrivate) {
                favEl.src = INCOGNITO_FAVICON_SVG;
            }
        }
    });

    webview.addEventListener('did-navigate', (e) => {
        if (isSplitViewActive && (tabId === splitLeftTabId || tabId === splitRightTabId)) {
            selectDualPane(tabId);
        } else if (isQuadViewActive && quadSlotTabIds.includes(tabId)) {
            selectQuadPane(tabId);
        }
        if (activeTabId === tabId) {
            updateOmnibox(e.url);
            updateNavState(webview);
        }
        if (!isPrivate) {
            const currentTitle = (webview.getTitle ? webview.getTitle() : '') || e.url;
            recordHistoryItem(e.url, currentTitle);
        }
    });

    webview.addEventListener('did-navigate-in-page', (e) => {
        if (isSplitViewActive && (tabId === splitLeftTabId || tabId === splitRightTabId)) {
            selectDualPane(tabId);
        } else if (isQuadViewActive && quadSlotTabIds.includes(tabId)) {
            selectQuadPane(tabId);
        }
        if (activeTabId === tabId) {
            updateOmnibox(e.url);
            updateNavState(webview);
        }
        if (!isPrivate) {
            const currentTitle = (webview.getTitle ? webview.getTitle() : '') || e.url;
            recordHistoryItem(e.url, currentTitle);
        }
    });

    webview.addEventListener('focus', () => {
        if (isSplitViewActive && (tabId === splitLeftTabId || tabId === splitRightTabId)) {
            selectDualPane(tabId);
        } else if (isQuadViewActive && quadSlotTabIds.includes(tabId)) {
            selectQuadPane(tabId);
        }
    });

    webview.addEventListener('focusin', () => {
        if (isSplitViewActive && (tabId === splitLeftTabId || tabId === splitRightTabId)) {
            selectDualPane(tabId);
        } else if (isQuadViewActive && quadSlotTabIds.includes(tabId)) {
            selectQuadPane(tabId);
        }
    });

    webview.addEventListener('mousedown', () => {
        if (isSplitViewActive && (tabId === splitLeftTabId || tabId === splitRightTabId)) {
            selectDualPane(tabId);
        } else if (isQuadViewActive && quadSlotTabIds.includes(tabId)) {
            selectQuadPane(tabId);
        }
    });

    webview.addEventListener('new-window', (e) => {
        if (e.url) {
            createTab(e.url, { isPrivate });
        }
    });

    viewsContainer.appendChild(webview);

    tabs.push({ id: tabId, el: tabEl, webview: webview, isPrivate: isPrivate, blockedCount: 0, blockedUrls: new Set() });
    activateTab(tabId);
}

function activateTab(tabId) {
    activeTabId = tabId;
    if (typeof window.closeAiDefuserPanel === 'function') window.closeAiDefuserPanel();
    const targetTab = tabs.find(t => t.id === tabId);
    if (targetTab) {
        targetTab.lastActiveTime = Date.now();
        if (targetTab.isSleeping && typeof wakeTab === 'function') {
            wakeTab(targetTab);
        }
    }

    tabs.forEach(t => {
        let currentTabUrl = '';
        try { currentTabUrl = (typeof t.webview.getURL === 'function') ? t.webview.getURL() : ''; } catch (_) {}

        if (t.id === tabId) {
            t.el.classList.add('active');
            t.webview.classList.add('active');
            updateOmnibox(currentTabUrl);
            updateNavState(t.webview);
            if (shieldCountText) {
                shieldCountText.textContent = (currentTabUrl.startsWith('http') && t.blockedCount) ? t.blockedCount : '0';
            }
        } else {
            t.el.classList.remove('active');
            t.webview.classList.remove('active');
        }
    });

    if (isSplitViewActive && typeof updateSplitLayout === 'function') {
        if (tabId === splitLeftTabId) {
            selectDualPane(splitLeftTabId);
        } else if (tabId === splitRightTabId) {
            selectDualPane(splitRightTabId);
        } else {
            // Replace whichever pane was previously active
            if (lastActiveDualPaneSide === 'right') {
                splitRightTabId = tabId;
            } else {
                splitLeftTabId = tabId;
            }
            splitSecondaryTabId = splitRightTabId;
            updateSplitLayout();
            selectDualPane(tabId);
        }
    } else if (isQuadViewActive && typeof updateQuadLayout === 'function') {
        updateQuadLayout();
        selectQuadPane(tabId);
    }
}

function closeTab(tabId) {
    const idx = tabs.findIndex(t => t.id === tabId);
    if (idx === -1) return;

    const t = tabs[idx];
    t.el.remove();
    t.webview.remove();
    tabs.splice(idx, 1);

    if (tabs.length === 0) {
        createTab(START_PAGE_URL);
        return;
    }

    if (isSplitViewActive && typeof updateSplitLayout === 'function') {
        if (tabs.length < 2) {
            toggleSplitView();
            if (activeTabId === tabId) {
                const nextTab = tabs[Math.max(0, idx - 1)];
                activateTab(nextTab.id);
            }
        } else {
            if (splitLeftTabId === tabId) {
                const available = tabs.find(x => x.id !== splitRightTabId);
                splitLeftTabId = available ? available.id : null;
            }
            if (splitRightTabId === tabId) {
                const available = tabs.find(x => x.id !== splitLeftTabId);
                splitRightTabId = available ? available.id : null;
            }
            splitSecondaryTabId = splitRightTabId;
            if (activeTabId === tabId) {
                activeTabId = splitLeftTabId || splitRightTabId;
            }
            updateSplitLayout();
            selectDualPane(activeTabId);
        }
        return;
    }

    if (isQuadViewActive && typeof updateQuadLayout === 'function') {
        if (tabs.length < 4) {
            toggleQuadMode();
            if (activeTabId === tabId) {
                const nextTab = tabs[Math.max(0, idx - 1)];
                activateTab(nextTab.id);
            }
        } else {
            quadSlotTabIds = quadSlotTabIds.map(id => id === tabId ? null : id);
            if (activeTabId === tabId) {
                const fallback = quadSlotTabIds.find(id => id && tabs.some(x => x.id === id));
                activeTabId = fallback || tabs[0].id;
            }
            updateQuadLayout();
            selectQuadPane(activeTabId);
        }
        return;
    }

    if (activeTabId === tabId) {
        const nextTab = tabs[Math.max(0, idx - 1)];
        activateTab(nextTab.id);
    }
}

function updateNavState(webview) {
    if (!webview || typeof webview.canGoBack !== 'function') return;
    try {
        btnBack.disabled = !webview.canGoBack();
        btnForward.disabled = !webview.canGoForward();
    } catch (_) {
        btnBack.disabled = true;
        btnForward.disabled = true;
    }
}

function updateOmnibox(rawUrl) {
    const isStart = !rawUrl || rawUrl.includes('start.html') || rawUrl.includes('fokk_start.html') || rawUrl.startsWith('file://');
    const btnAiDefuser = document.getElementById('btnAiDefuser');
    const aiDefuserPanel = document.getElementById('aiDefuserPanel');

    if (isStart) {
        urlInput.value = '';
        const engine = OMNIBOX_ENGINES[currentEngine] || OMNIBOX_ENGINES.fokk;
        urlInput.placeholder = `Search with ${engine.name} or enter address`;
        if (btnBookmarkOmni) btnBookmarkOmni.classList.remove('active');
        if (btnAiDefuser) {
            btnAiDefuser.style.display = 'none';
            btnAiDefuser.classList.remove('active', 'needs-defuse');
        }
        if (aiDefuserPanel) aiDefuserPanel.classList.add('hidden');
    } else {
        urlInput.value = rawUrl;
        const bookmarks = JSON.parse(localStorage.getItem('fokk_bookmarks') || '[]');
        if (btnBookmarkOmni) {
            btnBookmarkOmni.classList.toggle('active', bookmarks.some(b => b.url === rawUrl));
        }
        if (btnAiDefuser) {
            btnAiDefuser.style.display = 'inline-flex';
        }
    }
}

// 2. Navigation Actions
btnBack.onclick = () => {
    const active = getActiveWebview();
    if (active && active.canGoBack()) active.goBack();
};

btnForward.onclick = () => {
    const active = getActiveWebview();
    if (active && active.canGoForward()) active.goForward();
};

btnReload.onclick = () => {
    const active = getActiveWebview();
    if (active) {
        if (active.isLoading()) active.stop();
        else active.reload();
    }
};

btnHome.onclick = () => {
    const active = getActiveWebview();
    if (active) {
        const activeTab = tabs.find(t => t.id === activeTabId);
        const isPrivate = activeTab ? activeTab.isPrivate : false;
        if (isPrivate) {
            active.loadURL(START_PAGE_URL + (START_PAGE_URL.includes('?') ? '&' : '?') + 'incognito=1');
        } else {
            active.loadURL(START_PAGE_URL);
        }
    }
};

btnNewTab.onclick = () => createTab(START_PAGE_URL);

// Window controls
if (btnMin) btnMin.onclick = () => ipcRenderer.send('fokk-win-min');
if (btnMax) btnMax.onclick = () => ipcRenderer.send('fokk-win-max');
if (btnClose) btnClose.onclick = () => ipcRenderer.send('fokk-win-close');

function getActiveWebview() {
    const t = tabs.find(x => x.id === activeTabId);
    return t ? t.webview : null;
}

// 3. Omnibox Engine Selector & Submission
const omniboxEngineSelector = document.getElementById('omniboxEngineSelector');
const omniboxEngineIcon = document.getElementById('omniboxEngineIcon');
const omniboxEngineDropdown = document.getElementById('omniboxEngineDropdown');

function setOmniboxEngine(engineId) {
    if (!OMNIBOX_ENGINES[engineId]) return;
    currentEngine = engineId;
    try { localStorage.setItem('fokk_search_engine', engineId); } catch (_) {}
    try { ipcRenderer.send('fokk-set-search-engine', engineId); } catch (_) {}

    if (omniboxEngineIcon) {
        omniboxEngineIcon.innerHTML = OMNIBOX_ENGINES[engineId].iconSvg;
    }
    updateOmnibox(getActiveWebview()?.getURL?.() || '');

    if (omniboxEngineDropdown) {
        omniboxEngineDropdown.querySelectorAll('.engine-item').forEach(item => {
            item.classList.toggle('selected', item.getAttribute('data-engine') === engineId);
        });
    }

    // Also notify active start pages to update their search placeholder
    tabs.forEach(t => {
        if (t.webview) {
            t.webview.executeJavaScript(`
                try {
                    localStorage.setItem('fokk_search_engine', '${engineId}');
                    if (typeof window.updateSearchEngineUI === 'function') {
                        window.updateSearchEngineUI('${engineId}');
                    }
                } catch (_) {}
            `).catch(() => {});
        }
    });
}

ipcRenderer.on('fokk-search-engine-updated', (event, engineId) => {
    if (engineId && OMNIBOX_ENGINES[engineId] && engineId !== currentEngine) {
        currentEngine = engineId;
        try { localStorage.setItem('fokk_search_engine', engineId); } catch (_) {}
        if (omniboxEngineIcon) {
            omniboxEngineIcon.innerHTML = OMNIBOX_ENGINES[engineId].iconSvg;
        }
        updateOmnibox(getActiveWebview()?.getURL?.() || '');
        if (omniboxEngineDropdown) {
            omniboxEngineDropdown.querySelectorAll('.engine-item').forEach(item => {
                item.classList.toggle('selected', item.getAttribute('data-engine') === engineId);
            });
        }
    }
});

if (omniboxEngineSelector && omniboxEngineDropdown) {
    omniboxEngineSelector.addEventListener('click', (e) => {
        e.stopPropagation();
        omniboxEngineDropdown.classList.toggle('hidden');
    });

    omniboxEngineDropdown.querySelectorAll('.engine-item').forEach(item => {
        item.addEventListener('click', (e) => {
            e.stopPropagation();
            setOmniboxEngine(item.getAttribute('data-engine'));
            omniboxEngineDropdown.classList.add('hidden');
        });
    });
}

setOmniboxEngine(currentEngine);

urlInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        const query = urlInput.value.trim();
        if (!query) return;

        let targetUrl = '';
        if (/^https?:\/\//i.test(query)) {
            targetUrl = query;
            if (targetUrl.startsWith('http://') && !targetUrl.includes('localhost') && !targetUrl.includes('127.0.0.1')) {
                targetUrl = targetUrl.replace(/^http:\/\//i, 'https://');
            }
        } else if (/^localhost(:\d+)?(\/.*)?$/i.test(query) || /^127\.0\.0\.1(:\d+)?(\/.*)?$/i.test(query)) {
            targetUrl = 'http://' + query;
        } else if (query.includes('.') && !query.includes(' ') && !query.endsWith('.')) {
            targetUrl = 'https://' + query;
        } else {
            const engine = OMNIBOX_ENGINES[currentEngine] || OMNIBOX_ENGINES.fokk;
            targetUrl = engine.searchUrl + encodeURIComponent(query);
        }

        const active = getActiveWebview();
        if (active) active.loadURL(targetUrl);
    }
});

async function toggleReaderMode() {
    const active = getActiveWebview();
    if (!active) return;
    try {
        const script = await ipcRenderer.invoke('fokk-get-reader-script');
        if (script) {
            await active.executeJavaScript(`
                (function() {
                    if (typeof window.toggleFokkReaderMode !== 'function') {
                        ${script}
                    }
                    if (typeof window.toggleFokkReaderMode === 'function') {
                        window.toggleFokkReaderMode();
                    }
                })();
            `);
            isReaderActive = !isReaderActive;
            if (btnReaderMode) btnReaderMode.classList.toggle('active', isReaderActive);
            showToast(isReaderActive ? 'Reader Mode Enabled' : 'Reader Mode Disabled');
        }
    } catch (e) {
        showToast('Reader mode unavailable on this page');
    }
}

if (btnReaderMode) {
    btnReaderMode.addEventListener('click', toggleReaderMode);
}

if (btnBookmarkOmni) {
    btnBookmarkOmni.addEventListener('click', () => {
        const active = getActiveWebview();
        if (!active) return;
        const url = active.getURL();
        const title = active.getTitle() || url;
        if (!url || url.startsWith('file://')) return;

        let bookmarks = JSON.parse(localStorage.getItem('fokk_bookmarks') || '[]');
        const exists = bookmarks.some(b => b.url === url);

        if (exists) {
            bookmarks = bookmarks.filter(b => b.url !== url);
            btnBookmarkOmni.classList.remove('active');
            showToast('Removed from Bookmarks');
        } else {
            bookmarks.push({ title, url, time: Date.now() });
            btnBookmarkOmni.classList.add('active');
            showToast('Saved to Bookmarks');
        }
        localStorage.setItem('fokk_bookmarks', JSON.stringify(bookmarks));
    });
}

// =========================================================================
// AI Defuser — Smart Access-Denied / Paywall / Consent Wall Bypass
// =========================================================================
(function initAiDefuser() {
    const btnAiDefuser = document.getElementById('btnAiDefuser');
    const aiDefuserPanel = document.getElementById('aiDefuserPanel');
    const aiDefuserStatus = document.getElementById('aiDefuserStatus');
    const aiDefuserActions = document.getElementById('aiDefuserActions');
    if (!btnAiDefuser || !aiDefuserPanel) return;

    // Signatures for access-denied / paywall / consent wall detection
    const ACCESS_BLOCKED_SIGS = [
        /access denied/i, /you don't have permission/i, /403 forbidden/i,
        /reference #\d+\.\w+/, /edgesuite\.net/i, /blocked by/i,
        /this content is not available/i, /country.*not.*available/i,
        /geo.*blocked/i, /region.*restricted/i
    ];
    const PAYWALL_SIGS = [
        /subscribe to (read|continue|access)/i, /this article is for subscribers/i,
        /create a free account/i, /sign in to read/i, /premium content/i,
        /you've used your free articles/i, /register to continue/i,
        /paywall/i, /metered content/i
    ];

    let panelOpen = false;
    let currentUrl = '';
    let currentPageText = '';
    let defuserState = 'idle'; // idle | scanning | blocked | paywall | clear

    function openPanel() {
        panelOpen = true;
        btnAiDefuser.classList.add('active');
        aiDefuserPanel.classList.remove('hidden');
        scanPage();
    }

    function closePanel() {
        panelOpen = false;
        btnAiDefuser.classList.remove('active');
        aiDefuserPanel.classList.add('hidden');
    }
    window.closeAiDefuserPanel = closePanel;

    btnAiDefuser.addEventListener('click', (e) => {
        e.stopPropagation();
        if (panelOpen) { closePanel(); return; }
        openPanel();
    });

    document.addEventListener('click', (e) => {
        if (panelOpen && !aiDefuserPanel.contains(e.target) && e.target !== btnAiDefuser) {
            closePanel();
        }
    });

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && panelOpen) {
            closePanel();
        }
    });

    // Auto-scan on navigation
    function hookWebviewForDefuser(webview) {
        webview.addEventListener('focus', closePanel);
        webview.addEventListener('did-start-loading', () => {
            if (panelOpen) closePanel();
            btnAiDefuser.classList.remove('needs-defuse');
        });
        webview.addEventListener('did-navigate', () => {
            if (panelOpen) scanPage();
            // Auto-detect and show pulsing indicator on blocked pages
            setTimeout(() => autoDetect(webview), 1500);
        });
        webview.addEventListener('did-fail-load', () => {
            if (panelOpen) {
                setStatus('blocked', 'Page failed to load — network block or access denied.');
                renderActions('blocked');
            }
        });
    }

    // Hook into tab creation by watching viewsContainer
    const viewsContainer = document.getElementById('viewsContainer');
    if (viewsContainer) {
        const observer = new MutationObserver((mutations) => {
            mutations.forEach(m => {
                m.addedNodes.forEach(node => {
                    if (node.tagName === 'WEBVIEW') hookWebviewForDefuser(node);
                });
            });
        });
        observer.observe(viewsContainer, { childList: true, subtree: true });
        // Hook already-existing webviews
        viewsContainer.querySelectorAll('webview').forEach(hookWebviewForDefuser);
    }

    function autoDetect(webview) {
        try {
            const u = (typeof webview.getURL === 'function') ? webview.getURL() : '';
            if (!u || u.startsWith('file://') || u.includes('start.html')) {
                btnAiDefuser.classList.remove('needs-defuse', 'active');
                return;
            }
            webview.executeJavaScript(`
                (function() {
                    var txt = (document.title + ' ' + (document.body ? document.body.innerText.substring(0, 1500) : '')).toLowerCase();
                    var isBlocked = /access denied|you don.t have permission|403 forbidden|reference #\\d|edgesuite/.test(txt);
                    var isPaywall = /subscribe to|this article is for subscribers|sign in to read|you.ve used your free|register to continue/.test(txt);
                    return { isBlocked: isBlocked, isPaywall: isPaywall, title: document.title };
                })();
            `).then((result) => {
                if (result && (result.isBlocked || result.isPaywall)) {
                    btnAiDefuser.classList.add('needs-defuse');
                    btnAiDefuser.setAttribute('title', result.isBlocked
                        ? 'AI Defuser — Access blocked detected! Click to bypass'
                        : 'AI Defuser — Paywall detected! Click to bypass');
                } else {
                    btnAiDefuser.classList.remove('needs-defuse');
                    btnAiDefuser.setAttribute('title', 'AI Defuser — Bypass access blocks, paywalls & consent walls');
                }
            }).catch(() => {});
        } catch (_) {}
    }

    function setStatus(type, msg) {
        defuserState = type;
        const colors = { scanning: '#8A9BC1', blocked: '#F43F5E', paywall: '#F59E0B', clear: '#22C55E', idle: '#8A9BC1' };
        aiDefuserStatus.textContent = msg;
        aiDefuserStatus.style.color = colors[type] || '#8A9BC1';
        // Pulse the button on blocked/paywall
        if (type === 'blocked' || type === 'paywall') {
            btnAiDefuser.classList.add('needs-defuse');
        } else if (type === 'clear') {
            btnAiDefuser.classList.remove('needs-defuse');
        }
    }

    function renderActions(type) {
        aiDefuserActions.innerHTML = '';
        if (type === 'blocked') {
            const actions = [
                { label: 'Bypass via Archive.org', fn: bypassArchive, color: '#00E5FF' },
                { label: 'Stealth Reload (new headers)', fn: stealthReload, color: '#00E5FF' },
                { label: 'Open in Reader Mode', fn: openReader, color: '#A78BFA' }
            ];
            actions.forEach(a => {
                const btn = document.createElement('button');
                btn.className = 'ai-defuser-action-btn';
                btn.textContent = a.label;
                btn.style.borderColor = a.color;
                btn.style.color = a.color;
                btn.onclick = a.fn;
                aiDefuserActions.appendChild(btn);
            });
        } else if (type === 'paywall') {
            const actions = [
                { label: 'Bypass Paywall via Archive', fn: bypassArchive, color: '#F59E0B' },
                { label: 'Extract Article (Reader)', fn: openReader, color: '#A78BFA' },
                { label: 'Google Cache Version', fn: openGoogleCache, color: '#00E5FF' }
            ];
            actions.forEach(a => {
                const btn = document.createElement('button');
                btn.className = 'ai-defuser-action-btn';
                btn.textContent = a.label;
                btn.style.borderColor = a.color;
                btn.style.color = a.color;
                btn.onclick = a.fn;
                aiDefuserActions.appendChild(btn);
            });
        }
    }

    function scanPage() {
        const active = getActiveWebview();
        if (!active) { setStatus('idle', 'No active page to scan.'); return; }
        currentUrl = active.getURL();
        if (!currentUrl || currentUrl.startsWith('file://')) {
            setStatus('idle', 'No external page loaded.');
            aiDefuserActions.innerHTML = '';
            return;
        }
        setStatus('scanning', 'Scanning page for blocks and paywalls...');
        aiDefuserActions.innerHTML = '';
        active.executeJavaScript(`
            (function() {
                var title = document.title || '';
                var txt = (title + ' ' + (document.body ? document.body.innerText.substring(0, 3000) : '')).toLowerCase();
                var metaRobots = '';
                var m = document.querySelector('meta[name="robots"]');
                if (m) metaRobots = m.content;
                return { title: title, text: txt, metaRobots: metaRobots };
            })();
        `).then((result) => {
            if (!result) { setStatus('idle', 'Could not read page content.'); return; }
            currentPageText = result.text || '';
            const isBlocked = ACCESS_BLOCKED_SIGS.some(r => r.test(currentPageText));
            const isPaywall = PAYWALL_SIGS.some(r => r.test(currentPageText));
            if (isBlocked) {
                setStatus('blocked', 'Access Denied detected — CDN block or geo-restriction.');
                renderActions('blocked');
            } else if (isPaywall) {
                setStatus('paywall', 'Paywall or login wall detected on this page.');
                renderActions('paywall');
            } else {
                setStatus('clear', 'Page is clean — no blocks or paywalls detected.');
                aiDefuserActions.innerHTML = '';
            }
        }).catch(() => {
            setStatus('idle', 'Could not inspect page. Try a manual bypass below.');
        });
    }

    // --- Bypass Methods ---

    function bypassArchive() {
        const active = getActiveWebview();
        if (!active) return;
        const url = active.getURL() || currentUrl;
        if (!url || url.startsWith('file://')) return;
        const archiveUrl = 'https://web.archive.org/web/' + encodeURIComponent(url);
        active.loadURL(archiveUrl);
        closePanel();
        showToast('Loading Wayback Machine archive...');
    }

    function stealthReload() {
        const active = getActiveWebview();
        if (!active) return;
        const url = active.getURL() || currentUrl;
        if (!url || url.startsWith('file://')) return;
        // Reload with fresh session context — clears cookies for this domain and reloads
        active.executeJavaScript(`
            (function() {
                // Clear consent/block cookies
                var domain = window.location.hostname;
                document.cookie.split(';').forEach(function(c) {
                    var name = c.split('=')[0].trim();
                    document.cookie = name + '=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/; domain=' + domain;
                    document.cookie = name + '=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/; domain=.' + domain;
                });
            })();
        `).then(() => {
            active.reloadIgnoringCache();
            closePanel();
            showToast('Stealth reload — cache cleared & cookies reset.');
        }).catch(() => {
            active.reloadIgnoringCache();
            closePanel();
            showToast('Reloading with stealth headers...');
        });
    }

    function openReader() {
        closePanel();
        if (typeof toggleReaderMode === 'function') toggleReaderMode();
        else showToast('Reader Mode activated.');
    }

    function openGoogleCache() {
        const active = getActiveWebview();
        if (!active) return;
        const url = active.getURL() || currentUrl;
        if (!url || url.startsWith('file://')) return;
        const cacheUrl = 'https://webcache.googleusercontent.com/search?q=cache:' + encodeURIComponent(url);
        active.loadURL(cacheUrl);
        closePanel();
        showToast('Loading Google Cache version...');
    }

    // Quick action buttons in panel
    const adfArchive = document.getElementById('adfArchive');
    const adfReader = document.getElementById('adfReader');
    const adfGoogle = document.getElementById('adfGoogle');
    const adfReload = document.getElementById('adfReload');
    if (adfArchive) adfArchive.onclick = bypassArchive;
    if (adfReader) adfReader.onclick = openReader;
    if (adfGoogle) adfGoogle.onclick = openGoogleCache;
    if (adfReload) adfReload.onclick = stealthReload;
})();

// =========================================================================
// Media Vault Pro — Universal 1-Click Video / Audio Stream Downloader
// =========================================================================


// 4. Desktop Browser Menu & Daily Essentials
if (btnMenu && desktopBrowserMenu) {
    btnMenu.addEventListener('click', (e) => {
        e.stopPropagation();
        if (typeof updateProUI === 'function') updateProUI();
        desktopBrowserMenu.classList.toggle('hidden');
        if (vpnPopover) {
            vpnPopover.classList.add('hidden');
            if (btnVpnToggle) btnVpnToggle.classList.remove('active');
        }
    });

    document.addEventListener('click', (e) => {
        if (!desktopBrowserMenu.contains(e.target) && e.target !== btnMenu) {
            desktopBrowserMenu.classList.add('hidden');
        }
        if (omniboxEngineDropdown && !omniboxEngineSelector.contains(e.target)) {
            omniboxEngineDropdown.classList.add('hidden');
        }
        if (vpnPopover && !vpnPopover.contains(e.target) && btnVpnToggle && !btnVpnToggle.contains(e.target)) {
            vpnPopover.classList.add('hidden');
            if (btnVpnToggle) btnVpnToggle.classList.remove('active');
        }
    });
}

// Quick Nav in Menu
const menuNavBack = document.getElementById('menuNavBack');
const menuNavForward = document.getElementById('menuNavForward');
const menuNavReload = document.getElementById('menuNavReload');
const menuNavHome = document.getElementById('menuNavHome');
const menuNavHistory = document.getElementById('menuNavHistory');
const menuNavDownloads = document.getElementById('menuNavDownloads');

if (menuNavBack) menuNavBack.onclick = () => btnBack.click();
if (menuNavForward) menuNavForward.onclick = () => btnForward.click();
if (menuNavReload) menuNavReload.onclick = () => btnReload.click();
if (menuNavHome) menuNavHome.onclick = () => btnHome.click();
if (menuNavHistory) menuNavHistory.onclick = () => openFeatureHub('history');
if (menuNavDownloads) menuNavDownloads.onclick = () => openFeatureHub('downloads');

// User Profile (Shadow Falcon & Custom Avatar)
const menuAvatarWrap = document.getElementById('menuAvatarWrap');
const menuAvatarImg = document.getElementById('menuAvatarImg');
const menuUsernameText = document.getElementById('menuUsernameText');
const btnEditUsername = document.getElementById('btnEditUsername');

function loadUserProfile() {
    const savedName = localStorage.getItem('fokk_user_name') || 'Shadow Falcon';
    const savedAvatar = localStorage.getItem('fokk_user_avatar');

    if (menuUsernameText) menuUsernameText.textContent = savedName;
    if (menuAvatarImg && savedAvatar) {
        menuAvatarImg.src = savedAvatar;
    }
}
loadUserProfile();

if (menuAvatarWrap) {
    menuAvatarWrap.onclick = async () => {
        desktopBrowserMenu.classList.add('hidden');
        try {
            const avatarData = await ipcRenderer.invoke('fokk-pick-avatar');
            if (avatarData) {
                localStorage.setItem('fokk_user_avatar', avatarData);
                if (menuAvatarImg) menuAvatarImg.src = avatarData;
                showToast('Profile avatar updated');
            }
        } catch (e) {
            showToast('Unable to update avatar: ' + e.message);
        }
    };
}

if (btnEditUsername) {
    btnEditUsername.onclick = (e) => {
        e.stopPropagation();
        desktopBrowserMenu.classList.add('hidden');
        openFeatureHub('edit-profile');
    };
}

// Pro Status Sync in Three-Dot Menu
const btnMenuGetPro = document.getElementById('btnMenuGetPro');
const btnMenuGetProText = document.getElementById('btnMenuGetProText');

function updateProUI() {
    const isPro = localStorage.getItem('fokk_pro_status') === 'active';
    if (btnMenuGetPro && btnMenuGetProText) {
        if (isPro) {
            btnMenuGetPro.classList.add('is-pro-active');
            btnMenuGetProText.textContent = 'Pro Active';
            btnMenuGetPro.title = 'Fokk Pro Active · Click to manage license';
        } else {
            btnMenuGetPro.classList.remove('is-pro-active');
            btnMenuGetProText.textContent = 'Get Pro';
            btnMenuGetPro.title = 'Upgrade to Fokk Pro ($4.99/mo)';
        }
    }
}
updateProUI();

if (btnMenuGetPro) {
    btnMenuGetPro.onclick = (e) => {
        e.stopPropagation();
        desktopBrowserMenu.classList.add('hidden');
        createTab(uiPageUrl('fokk_contributing.html'));
    };
}

window.addEventListener('storage', (e) => {
    if (e.key === 'fokk_pro_status') {
        updateProUI();
    }
});

// Shield Toggle in Menu
const menuShieldToggle = document.getElementById('menuShieldToggle');
const menuShieldBadge = document.getElementById('menuShieldBadge');

if (menuShieldToggle) {
    menuShieldToggle.addEventListener('click', () => {
        const isEnabled = ipcRenderer.sendSync('fokk-toggle-shield');
        if (menuShieldBadge) {
            menuShieldBadge.textContent = isEnabled ? 'SHIELD ACTIVE' : 'SHIELD DISABLED';
            menuShieldBadge.className = 'shield-status-badge ' + (isEnabled ? 'active' : 'disabled');
        }
        showToast(isEnabled ? 'Fokk Shield: Active' : 'Fokk Shield: Disabled');
    });
}

// Burn Session (Purge all history & cache)
const btnBurnSession = document.getElementById('btnBurnSession');
if (btnBurnSession) {
    btnBurnSession.addEventListener('click', async () => {
        desktopBrowserMenu.classList.add('hidden');
        showToast('Burning browsing session and cookies...', true);

        try {
            await ipcRenderer.invoke('fokk-burn-session');
            localStorage.removeItem('fokk_bookmarks');
            localStorage.removeItem('fokk_search_history');

            while (tabs.length > 1) {
                closeTab(tabs[tabs.length - 1].id);
            }
            const active = getActiveWebview();
            if (active) active.loadURL(START_PAGE_URL);

            showToast('All cookies, cache and session history purged', true);
        } catch (e) {
            showToast('Failed to burn session: ' + e.message, true);
        }
    });
}

// Daily Essentials Actions
const actNewTab = document.getElementById('actNewTab');
const actPrivateTab = document.getElementById('actPrivateTab');
const actReaderMode = document.getElementById('actReaderMode');
const actSmartSummary = document.getElementById('actSmartSummary');
const actTorrent = document.getElementById('actTorrent');
const actForceDark = document.getElementById('actForceDark');
const actDesktopUA = document.getElementById('actDesktopUA');
const actShare = document.getElementById('actShare');
const actAddShortcut = document.getElementById('actAddShortcut');
const actBookmarks = document.getElementById('actBookmarks');

// =========================================================================
// FOKK AI SIDE DRAWER (Full Parity with Mobile v2.8.6 — Zero Emojis)
// =========================================================================
const fokkAiDrawer = document.getElementById('fokkAiDrawer');
const btnFokkAiToolbar = document.getElementById('btnFokkAiToolbar');
const btnFokkAiClose = document.getElementById('btnFokkAiClose');
const btnFokkAiCleanPage = document.getElementById('btnFokkAiCleanPage');
const btnFokkAiRefresh = document.getElementById('btnFokkAiRefresh');
const btnFokkAiTabSummary = document.getElementById('btnFokkAiTabSummary');
const btnFokkAiTabChat = document.getElementById('btnFokkAiTabChat');
const btnFokkAiTabAudit = document.getElementById('btnFokkAiTabAudit');
const fokkAiPanelSummary = document.getElementById('fokkAiPanelSummary');
const fokkAiPanelChat = document.getElementById('fokkAiPanelChat');
const fokkAiPanelAudit = document.getElementById('fokkAiPanelAudit');
const fokkAiChatInput = document.getElementById('fokkAiChatInput');
const btnFokkAiSend = document.getElementById('btnFokkAiSend');

const FOKK_AI_LOGO_SVG = `<svg width="17" height="17" viewBox="0 0 100 100" fill="#F8FAFC"><path d="M25.6,78.0L13.2,78.0L14.4,75.8L27.6,50.6L39.9,30.6L52.0,14.1L55.7,10.0L55.8,41.5L55.0,43.3L53.4,44.2L41.6,44.3L37.9,51.5L55.2,51.6L55.3,57.7L54.0,60.9L51.9,62.5L50.3,62.9L33.3,62.9L25.8,77.7Z"/><path d="M89.0,74.8L58.8,74.8L58.3,10.0Z"/><path d="M49.9,90.0L20.9,90.0L19.0,89.7L16.2,88.6L14.4,87.4L11.1,83.9L8.0,80.2L38.9,80.2L41.7,79.7L46.3,77.9L48.9,77.4L92.0,77.4L86.4,83.2L82.0,86.9L77.3,89.4L74.8,89.9L50.0,89.9Z"/></svg>`;

const fokkAiState = {
    url: '',
    title: '',
    host: '',
    publisher: 'Web',
    author: '',
    published: '',
    pageContext: '',
    executiveSummary: '',
    bullets: [],
    metrics: [],
    followUps: [],
    chatHistory: [],
    ttsMale: localStorage.getItem('fokk_ai_tts_male') !== 'false',
    ttsPlaying: false,
    analysisToken: 0
};

function fokkAiEscapeHtml(str) {
    return String(str || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function fokkAiRenderMarkdown(md, sources = []) {
    const formatInline = (text) => {
        let t = fokkAiEscapeHtml(text);
        // Markdown links [Label](https://...)
        t = t.replace(/\[([^\]\n]+)\]\((https?:\/\/[^)\s]+)\)/g, (_, label, url) => {
            return `<a href="#" class="fokk-ai-link" data-url="${url}">${label}</a>`;
        });
        t = t.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
        t = t.replace(/`([^`]+)`/g, '<code>$1</code>');
        t = t.replace(/(?<!\*)\*([^*]+?)\*(?!\*)/g, '<em>$1</em>');
        // Clickable inline citations [1], [2]
        t = t.replace(/\[(\d+)\]/g, (_, numStr) => {
            const idx = parseInt(numStr, 10) - 1;
            const srcUrl = (Array.isArray(sources) && sources[idx] && sources[idx].url) ? fokkAiEscapeHtml(sources[idx].url) : '';
            if (srcUrl) {
                return `<a href="#" class="fokk-ai-cite" data-url="${srcUrl}" title="Open source [${numStr}]">[${numStr}]</a>`;
            }
            return `<sup class="fokk-ai-cite-static">[${numStr}]</sup>`;
        });
        return t;
    };

    const lines = String(md || '').replace(/\r\n/g, '\n').split('\n');
    const out = [];
    let inUl = false;
    let inOl = false;
    let tableRows = [];

    const closeLists = () => {
        if (inUl) { out.push('</ul>'); inUl = false; }
        if (inOl) { out.push('</ol>'); inOl = false; }
    };

    const flushTable = () => {
        if (tableRows.length === 0) return;
        const parseCells = (row) => row.replace(/^\|/, '').replace(/\|$/, '').split('|').map(c => c.trim());
        const isSep = (row) => /^\|?(\s*:?-{2,}:?\s*\|)+\s*:?-{2,}:?\s*\|?$/.test(row.trim());
        let html = '<div class="fokk-ai-table-wrap"><table class="fokk-ai-table">';
        let bodyStart = 0;
        if (tableRows.length >= 2 && isSep(tableRows[1])) {
            const headers = parseCells(tableRows[0]);
            html += '<thead><tr>' + headers.map(h => `<th>${formatInline(h)}</th>`).join('') + '</tr></thead>';
            bodyStart = 2;
        }
        html += '<tbody>';
        for (let r = bodyStart; r < tableRows.length; r++) {
            if (isSep(tableRows[r])) continue;
            const cells = parseCells(tableRows[r]);
            html += '<tr>' + cells.map(c => `<td>${formatInline(c)}</td>`).join('') + '</tr>';
        }
        html += '</tbody></table></div>';
        out.push(html);
        tableRows = [];
    };

    for (const rawLine of lines) {
        const line = rawLine.trim();
        if (/^\|.+\|$/.test(line)) {
            closeLists();
            tableRows.push(line);
            continue;
        }
        flushTable();

        if (!line) { closeLists(); continue; }
        if (/^---+$|^\*\*\*+$/.test(line)) {
            closeLists();
            out.push('<hr class="fokk-ai-hr">');
        } else if (/^####\s+/.test(line)) {
            closeLists();
            out.push(`<div class="fokk-ai-h4">${formatInline(line.replace(/^####\s+/, ''))}</div>`);
        } else if (/^###\s+/.test(line)) {
            closeLists();
            out.push(`<div class="fokk-ai-h3">${formatInline(line.replace(/^###\s+/, ''))}</div>`);
        } else if (/^##\s+/.test(line)) {
            closeLists();
            out.push(`<div class="fokk-ai-h2">${formatInline(line.replace(/^##\s+/, ''))}</div>`);
        } else if (/^#\s+/.test(line)) {
            closeLists();
            out.push(`<div class="fokk-ai-h1">${formatInline(line.replace(/^#\s+/, ''))}</div>`);
        } else if (/^>\s+/.test(line)) {
            closeLists();
            out.push(`<blockquote class="fokk-ai-quote">${formatInline(line.replace(/^>\s+/, ''))}</blockquote>`);
        } else if (/^[-*•]\s+/.test(line)) {
            if (inOl) { out.push('</ol>'); inOl = false; }
            if (!inUl) { out.push('<ul>'); inUl = true; }
            out.push(`<li>${formatInline(line.replace(/^[-*•]\s+/, ''))}</li>`);
        } else if (/^\d+\.\s+/.test(line)) {
            if (inUl) { out.push('</ul>'); inUl = false; }
            if (!inOl) { out.push('<ol>'); inOl = true; }
            out.push(`<li>${formatInline(line.replace(/^\d+\.\s+/, ''))}</li>`);
        } else {
            closeLists();
            out.push(`<p>${formatInline(line)}</p>`);
        }
    }
    flushTable();
    closeLists();
    return out.join('');
}

function fokkAiClassifyTag(text) {
    const t = String(text || '').toLowerCase();
    const hasFact = /\b(?:jailed|sentenced|arrested|convicted|announced|confirmed|published|founded|ruled|voted|signed|acquired|found|showed|data|research|budget|[£$€]\d+|\d+%|\d+\s*(?:million|billion|thousand|years?|months?|days?))\b/.test(t);
    const hasOpinion = /\b(?:impressive|masterclass|disaster|amazing|incredible|appalling|shocking|arguably|perhaps|believe|opinion|feels|seems|criticised|criticized)\b/.test(t);
    const hasClaim = /\b(?:claims?|claimed|alleged|promised|rumored|sources say|according to|disputed|unconfirmed|proposed)\b/.test(t);
    if (hasOpinion && !hasFact) return { label: 'Opinion', cls: 'opinion' };
    if (hasFact && !hasClaim) return { label: 'Fact', cls: 'fact' };
    if (hasClaim) return { label: 'Claim', cls: 'claim' };
    if (hasFact) return { label: 'Fact', cls: 'fact' };
    return { label: 'Claim', cls: 'claim' };
}

function fokkAiCleanPublisher(domain) {
    const d = String(domain || '').toLowerCase().replace(/^www\./, '');
    if (!d) return 'Web';
    if (d.includes('theguardian.com')) return 'The Guardian';
    if (d.includes('bbc.com') || d.includes('bbc.co.uk')) return 'BBC News';
    if (d.includes('reuters.com')) return 'Reuters';
    if (d.includes('nytimes.com')) return 'NY Times';
    if (d.includes('washingtonpost.com')) return 'Washington Post';
    if (d.includes('thetimes.')) return 'The Times';
    if (d.includes('independent.co.uk')) return 'The Independent';
    if (d.includes('telegraph.co.uk')) return 'The Telegraph';
    if (d.includes('sky.com')) return 'Sky News';
    if (d.includes('bloomberg.com')) return 'Bloomberg';
    if (d.includes('theverge.com')) return 'The Verge';
    if (d.includes('techcrunch.com')) return 'TechCrunch';
    if (d.includes('wikipedia.org')) return 'Wikipedia';
    const parts = d.split('.');
    const root = parts.length >= 2 ? parts[parts.length - 2] : d;
    return root ? root.charAt(0).toUpperCase() + root.slice(1) : d;
}

function fokkAiSwitchTab(tabName) {
    const isSummary = tabName === 'summary';
    const isChat = tabName === 'chat';
    const isAudit = tabName === 'audit';
    if (fokkAiPanelSummary) fokkAiPanelSummary.classList.toggle('hidden', !isSummary);
    if (fokkAiPanelChat) fokkAiPanelChat.classList.toggle('hidden', !isChat);
    if (fokkAiPanelAudit) fokkAiPanelAudit.classList.toggle('hidden', !isAudit);
    if (btnFokkAiTabSummary) btnFokkAiTabSummary.classList.toggle('active', isSummary);
    if (btnFokkAiTabChat) btnFokkAiTabChat.classList.toggle('active', isChat);
    if (btnFokkAiTabAudit) btnFokkAiTabAudit.classList.toggle('active', isAudit);
    if (isChat && fokkAiChatInput) setTimeout(() => fokkAiChatInput.focus(), 40);
}

function fokkAiStopTts() {
    try { window.speechSynthesis.cancel(); } catch (_) {}
    fokkAiState.ttsPlaying = false;
    const btn = document.getElementById('btnFokkAiListen');
    const st = document.getElementById('fokkAiTtsStatus');
    if (btn) btn.textContent = 'Listen';
    if (st) { st.textContent = 'Ready'; st.style.color = '#64748B'; }
}

function fokkAiSpeak(text) {
    if (!text || !window.speechSynthesis) return;
    fokkAiStopTts();
    const clean = String(text).replace(/[*#`_]/g, '').replace(/\[\d+\]/g, '').trim();
    if (!clean) return;
    const utter = new SpeechSynthesisUtterance(clean);
    utter.rate = fokkAiState.ttsMale ? 0.98 : 1.02;
    utter.pitch = fokkAiState.ttsMale ? 0.88 : 1.06;
    const voices = window.speechSynthesis.getVoices() || [];
    const targetVoice = voices.find(v => /en/i.test(v.lang) && (fokkAiState.ttsMale ? /male|david|mark|daniel|google uk english male/i.test(v.name) : /female|zira|samantha|aria|google us english/i.test(v.name)));
    if (targetVoice) utter.voice = targetVoice;
    const btn = document.getElementById('btnFokkAiListen');
    const st = document.getElementById('fokkAiTtsStatus');
    utter.onstart = () => {
        fokkAiState.ttsPlaying = true;
        if (btn) btn.textContent = 'Stop';
        if (st) { st.textContent = 'Playing...'; st.style.color = '#38BDF8'; }
    };
    utter.onend = () => fokkAiStopTts();
    utter.onerror = () => fokkAiStopTts();
    window.speechSynthesis.speak(utter);
}

function fokkAiHighlightInActiveTab(sentence) {
    const active = getActiveWebview();
    if (!active || !sentence) return;
    const plain = String(sentence).replace(/\*\*/g, '').replace(/\\/g, '\\\\').replace(/"/g, '\\"').replace(/'/g, "\\'");
    active.executeJavaScript(`window.highlightPageSentence && window.highlightPageSentence("${plain}");`).catch(() => {});
    showToast('Highlighted passage on page');
}

function fokkAiRenderBullets(containerEl, items) {
    if (!containerEl) return;
    containerEl.innerHTML = '';
    (items || []).forEach(bullet => {
        const tag = fokkAiClassifyTag(bullet);
        const row = document.createElement('div');
        row.className = 'fokk-ai-bullet-row';
        row.innerHTML = `<span class="fokk-ai-tag ${tag.cls}">${tag.label}</span><div class="fokk-ai-bullet-text">${fokkAiRenderMarkdown(bullet)}</div>`;
        row.onclick = () => fokkAiHighlightInActiveTab(bullet);
        containerEl.appendChild(row);
    });
}

function fokkAiRenderMetrics(metrics) {
    const sec = document.getElementById('fokkAiMetricsSection');
    const grid = document.getElementById('fokkAiMetricsGrid');
    if (!sec || !grid) return;
    const parsed = [];
    (metrics || []).forEach(m => {
        if (m && typeof m === 'object' && m.value && m.label) {
            parsed.push({ value: String(m.value), label: String(m.label) });
        } else if (typeof m === 'string' && m.includes('::')) {
            const idx = m.indexOf('::');
            const v = m.slice(0, idx).trim();
            const l = m.slice(idx + 2).trim();
            if (v && l) parsed.push({ value: v, label: l });
        }
    });
    if (parsed.length === 0) {
        sec.classList.add('hidden');
        grid.innerHTML = '';
        return;
    }
    sec.classList.remove('hidden');
    grid.innerHTML = parsed.slice(0, 4).map(m => `
        <div class="fokk-ai-metric-card">
            <div class="fokk-ai-metric-val">${fokkAiEscapeHtml(m.value)}</div>
            <div class="fokk-ai-metric-label">${fokkAiEscapeHtml(m.label)}</div>
        </div>
    `).join('');
}

function fokkAiRenderPrompts(containerEl, questions, switchToChat) {
    if (!containerEl) return;
    containerEl.innerHTML = '';
    (questions || []).forEach(q => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'fokk-ai-prompt-card';
        btn.innerHTML = `<span>${fokkAiEscapeHtml(q)}</span><span class="fokk-ai-prompt-chevron">›</span>`;
        btn.onclick = () => {
            if (switchToChat) fokkAiSwitchTab('chat');
            fokkAiAskQuestion(q);
        };
        containerEl.appendChild(btn);
    });
}

function fokkAiApplyCredibility(data) {
    const score = Number(data.credibilityScore || 75);
    const verdict = data.credibilityVerdict || 'Established Source';
    const reason = data.credibilityReason || '';
    const bias = data.biasTone || 'Objective Reporting';
    const color = score >= 82 ? '#34D399' : score >= 68 ? '#38BDF8' : score >= 50 ? '#FBBF24' : '#F87171';

    const pill = document.getElementById('btnFokkAiTrustPill');
    const vEl = document.getElementById('fokkAiTrustVerdict');
    const sEl = document.getElementById('fokkAiTrustScore');
    if (pill) pill.style.color = color;
    if (vEl) vEl.textContent = verdict;
    if (sEl) sEl.textContent = `${score}%`;

    const aScore = document.getElementById('fokkAiAuditScore');
    const aBias = document.getElementById('fokkAiAuditBias');
    const aBar = document.getElementById('fokkAiAuditBar');
    const aReason = document.getElementById('fokkAiAuditReason');
    if (aScore) { aScore.textContent = `${score}% · ${verdict}`; aScore.style.color = color; }
    if (aBias) aBias.textContent = bias;
    if (aBar) { aBar.style.width = `${score}%`; aBar.style.background = color; }
    if (aReason) aReason.textContent = reason;

    const l1 = document.getElementById('fokkAiLayer1');
    const l2 = document.getElementById('fokkAiLayer2');
    const l3 = document.getElementById('fokkAiLayer3');
    if (l1 && data.layer1DomainIdentity) l1.textContent = data.layer1DomainIdentity;
    if (l2 && data.layer2RhetoricalStance) l2.textContent = data.layer2RhetoricalStance;
    if (l3 && data.layer3EvidenceDensity) l3.textContent = data.layer3EvidenceDensity;

    const provWrap = document.getElementById('fokkAiAuditProvenance');
    const provFlow = document.getElementById('fokkAiAuditProvFlow');
    if (provWrap && provFlow) {
        if (data.originalSource && data.originalSource.toLowerCase() !== fokkAiState.publisher.toLowerCase()) {
            provWrap.classList.remove('hidden');
            provFlow.textContent = `${data.originalSource} → ${data.aggregatorSource || fokkAiState.publisher}`;
        } else {
            provWrap.classList.add('hidden');
        }
    }

    const missCard = document.getElementById('fokkAiMissingCard');
    const missText = document.getElementById('fokkAiMissingText');
    if (missCard && missText) {
        if (data.whatsMissing) {
            missCard.classList.remove('hidden');
            missText.textContent = data.whatsMissing;
        } else {
            missCard.classList.add('hidden');
        }
    }
}

function fokkAiRenderSourcesRow(containerEl, sources) {
    if (!containerEl) return;
    containerEl.innerHTML = '';
    (sources || []).slice(0, 6).forEach(src => {
        const a = document.createElement('a');
        a.className = 'fokk-ai-source-pill';
        a.href = '#';
        const domain = (src.domain || '').replace(/^www\./, '');
        const label = fokkAiCleanPublisher(domain);
        const fav = domain ? `https://www.google.com/s2/favicons?domain=${encodeURIComponent(domain)}&sz=32` : '';
        a.innerHTML = `${fav ? `<img src="${fav}" onerror="this.style.display='none'" alt="">` : ''}<span>${fokkAiEscapeHtml(label)}</span>`;
        a.onclick = (e) => {
            e.preventDefault();
            if (src.url) createTab(src.url);
        };
        containerEl.appendChild(a);
    });
}

async function fokkAiExtractLivePageContext(webview) {
    if (!webview) return null;
    try {
        const script = await ipcRenderer.invoke('fokk-get-summarizer-script');
        return await webview.executeJavaScript(`
            (function() {
                try {
                    if (typeof window.generatePageSummary !== 'function') {
                        ${script}
                    }
                    var sum = typeof window.generatePageSummary === 'function' ? window.generatePageSummary() : null;
                    var host = window.location.hostname.replace(/^www\\./i, '');
                    var href = window.location.href || '';
                    var isYt = /(^|\\.)youtube\\.com$|(^|\\.)youtu\\.be$/i.test(host);
                    var ctx = '';
                    var liveTitle = '';
                    var liveAuthor = '';

                    if (isYt) {
                        var h1El = document.querySelector('h1.ytd-watch-metadata yt-formatted-string, #title h1 yt-formatted-string, h1.ytd-video-primary-info-renderer, #title h1');
                        liveTitle = (h1El && h1El.innerText ? h1El.innerText : (document.title || '')).replace(/^\\(\\d+\\)\\s*/, '').replace(/\\s*[-–|]\\s*YouTube\\s*$/i, '').trim();
                        var chEl = document.querySelector('#owner #channel-name a, ytd-channel-name a, #upload-info #channel-name');
                        liveAuthor = (chEl && chEl.innerText ? chEl.innerText : '').trim();
                        var descEl = document.querySelector('#description-inline-expander, ytd-text-inline-expander, #description');
                        var descText = (descEl && descEl.innerText ? descEl.innerText : '').replace(/\\s+/g, ' ').trim().slice(0, 2500);
                        var plEl = document.querySelector('ytd-playlist-panel-renderer #header-description h3, ytd-playlist-panel-renderer .title');
                        var plText = (plEl && plEl.innerText ? plEl.innerText : '').trim();
                        var parts = [];
                        if (liveTitle) parts.push('Video Title: ' + liveTitle);
                        if (liveAuthor) parts.push('Channel: ' + liveAuthor);
                        if (plText) parts.push('Playlist: ' + plText);
                        if (descText) parts.push('Description: ' + descText);
                        ctx = parts.join('\\n');
                    } else {
                        var containers = document.querySelectorAll('article,[role="main"],main,.article-body,.post-content,.entry-content,[itemprop="articleBody"]');
                        var root = null;
                        for (var i = 0; i < containers.length; i++) {
                            if (containers[i].querySelectorAll('p').length >= 2) { root = containers[i]; break; }
                        }
                        if (!root) root = document.body;
                        var paras = Array.from(root.querySelectorAll('p, blockquote, h1, h2, [data-testid="tweetText"]'))
                            .map(function(el) {
                                return (el.innerText || '').replace(/\\s+/g, ' ').replace(/\\b([B-HJ-Z])\\s+([a-z]{2,})\\b/g, '$1$2').trim();
                            })
                            .filter(function(t) { return t.length > 20 && !t.includes('{'); });
                        ctx = paras.slice(0, 80).join('\\n\\n').slice(0, 10000);
                    }
                    return { summary: sum, context: ctx, url: href, host: host, liveTitle: liveTitle, liveAuthor: liveAuthor };
                } catch (e) {
                    return { summary: null, context: '', url: window.location.href, host: window.location.hostname, liveTitle: '', liveAuthor: '' };
                }
            })();
        `);
    } catch (_) {
        return null;
    }
}

async function fokkAiAskQuestion(queryText) {
    const q = String(queryText || '').trim();
    if (!q) return;
    if (fokkAiChatInput) { fokkAiChatInput.value = ''; fokkAiChatInput.style.height = 'auto'; }
    const emptyEl = document.getElementById('fokkAiChatEmpty');
    const msgsEl = document.getElementById('fokkAiChatMessages');
    const scrollEl = document.getElementById('fokkAiChatScroll');
    if (emptyEl) emptyEl.classList.add('hidden');
    if (!msgsEl) return;

    const turn = document.createElement('div');
    turn.className = 'fokk-ai-turn';
    turn.innerHTML = `
        <div class="fokk-ai-user-row"><div class="fokk-ai-user-bubble">${fokkAiEscapeHtml(q)}</div></div>
        <div class="fokk-ai-reply-header">${FOKK_AI_LOGO_SVG}<span class="fokk-ai-reply-brand">Fokk AI</span></div>
        <div class="fokk-ai-reply-body" style="color:#94A3B8;">Thinking...</div>
    `;
    msgsEl.appendChild(turn);
    if (scrollEl) scrollEl.scrollTop = scrollEl.scrollHeight;

    // Sync live webview URL/title/DOM if user navigated (e.g. YouTube SPA playlist switch) or context is empty
    const active = typeof getActiveWebview === 'function' ? getActiveWebview() : null;
    if (active) {
        const liveUrl = active.getURL() || '';
        const isHome = !liveUrl || liveUrl.includes('start.html') || liveUrl.startsWith('file://');
        if (!isHome && (liveUrl !== fokkAiState.url || !fokkAiState.pageContext || /youtube\.com|youtu\.be/i.test(liveUrl))) {
            const fresh = await fokkAiExtractLivePageContext(active);
            if (fresh) {
                fokkAiState.url = fresh.url || liveUrl;
                fokkAiState.host = fresh.host || fokkAiState.host;
                fokkAiState.title = fresh.liveTitle || active.getTitle() || (fresh.summary && fresh.summary.title) || fokkAiState.title;
                if (fresh.liveAuthor) fokkAiState.author = fresh.liveAuthor;
                if (fresh.context) fokkAiState.pageContext = fresh.context;
            }
        }
    }

    const historySnapshot = fokkAiState.chatHistory.slice(-6);
    const res = await ipcRenderer.invoke('fokk-ai-ask', {
        userQuery: q,
        pageTitle: fokkAiState.title,
        pageHost: fokkAiState.host,
        pageContext: fokkAiState.pageContext,
        pageAuthor: fokkAiState.author,
        pagePublished: fokkAiState.published,
        pageUrl: fokkAiState.url,
        conversationHistory: historySnapshot
    });

    const answer = (res && res.answer) ? res.answer : 'Unable to answer right now. Please try again.';
    const followUps = (res && Array.isArray(res.followUps)) ? res.followUps : [];
    const extSources = (res && Array.isArray(res.sources)) ? res.sources : [];
    const evidenceClaims = (res && Array.isArray(res.evidence)) ? res.evidence : [];
    fokkAiState.chatHistory.push([q, answer]);

    const bodyEl = turn.querySelector('.fokk-ai-reply-body');
    if (bodyEl) {
        bodyEl.style.color = '';
        bodyEl.innerHTML = fokkAiRenderMarkdown(answer, extSources);
        bodyEl.querySelectorAll('a.fokk-ai-cite, a.fokk-ai-link').forEach(a => {
            a.addEventListener('click', (e) => {
                e.preventDefault();
                const targetUrl = a.getAttribute('data-url');
                if (targetUrl && targetUrl.startsWith('http')) createTab(targetUrl);
            });
        });
    }

    const actionsRow = document.createElement('div');
    actionsRow.className = 'fokk-ai-reply-actions';
    const btnCopy = document.createElement('button');
    btnCopy.className = 'fokk-ai-pill-btn';
    btnCopy.textContent = 'Copy';
    btnCopy.onclick = () => { navigator.clipboard.writeText(answer); showToast('Copied'); };
    const btnSpeak = document.createElement('button');
    btnSpeak.className = 'fokk-ai-pill-btn';
    btnSpeak.textContent = 'Listen';
    btnSpeak.onclick = () => fokkAiSpeak(answer);
    const btnWeb = document.createElement('button');
    btnWeb.className = 'fokk-ai-pill-btn';
    btnWeb.textContent = 'Web Search';
    btnWeb.onclick = () => createTab(`https://www.google.com/search?q=${encodeURIComponent(q)}`);
    actionsRow.append(btnCopy, btnSpeak, btnWeb);
    turn.appendChild(actionsRow);

    const allSources = [];
    if (fokkAiState.host && fokkAiState.url && !fokkAiState.url.startsWith('file://')) {
        allSources.push({ domain: fokkAiState.host, url: fokkAiState.url, title: fokkAiState.title });
    }
    extSources.forEach(s => { if (s.url !== fokkAiState.url) allSources.push(s); });

    if (allSources.length > 0) {
        const lbl = document.createElement('div');
        lbl.className = 'fokk-ai-sub-label';
        lbl.textContent = 'Sources';
        const row = document.createElement('div');
        row.className = 'fokk-ai-sources-row';
        fokkAiRenderSourcesRow(row, allSources);
        turn.append(lbl, row);
    }

    if (evidenceClaims.length > 0) {
        turn.appendChild(fokkAiRenderEvidenceContract(evidenceClaims));
    }

    if (followUps.length > 0) {
        const lbl = document.createElement('div');
        lbl.className = 'fokk-ai-sub-label';
        lbl.textContent = 'Related';
        const list = document.createElement('div');
        list.className = 'fokk-ai-prompts-list';
        fokkAiRenderPrompts(list, followUps.slice(0, 2), false);
        turn.append(lbl, list);
    }

    if (scrollEl) {
        const dist = scrollEl.scrollHeight - (scrollEl.scrollTop + scrollEl.clientHeight);
        if (dist < 280) scrollEl.scrollTop = scrollEl.scrollHeight;
    }
}

function fokkAiRenderEvidenceContract(claims) {
    const section = document.createElement('section');
    section.className = 'fokk-ai-evidence-contract';
    const label = document.createElement('div');
    label.className = 'fokk-ai-sub-label';
    label.textContent = 'Evidence check';
    section.appendChild(label);

    claims.forEach(claim => {
        const card = document.createElement('details');
        card.className = 'fokk-ai-evidence-card';
        const summary = document.createElement('summary');
        const badge = document.createElement('span');
        const status = ['SUPPORTED', 'PARTIAL', 'UNVERIFIED', 'CONTRADICTED'].includes(claim.status) ? claim.status : 'UNVERIFIED';
        badge.className = `fokk-ai-evidence-status ${status.toLowerCase()}`;
        badge.textContent = status === 'SUPPORTED' ? 'Supported' : status === 'PARTIAL' ? 'Limited support' : status === 'CONTRADICTED' ? 'Conflicting evidence' : 'Unverified';
        const text = document.createElement('span');
        text.className = 'fokk-ai-evidence-claim';
        text.textContent = claim.text;
        summary.append(badge, text);
        card.appendChild(summary);

        const detail = document.createElement('div');
        detail.className = 'fokk-ai-evidence-detail';
        const evidence = Array.isArray(claim.evidence) ? claim.evidence : [];
        if (evidence.length === 0) {
            detail.textContent = 'No retrieved source excerpt directly supports this claim.';
        } else {
            evidence.slice(0, 2).forEach(item => {
                const quote = document.createElement('div');
                quote.className = 'fokk-ai-evidence-quote';
                quote.textContent = item.excerpt || 'No excerpt available.';
                detail.appendChild(quote);
                if (item.url && /^https?:\/\//i.test(item.url)) {
                    const link = document.createElement('button');
                    link.className = 'fokk-ai-evidence-link';
                    link.textContent = `Open ${item.publisher || 'source'}`;
                    link.onclick = () => createTab(item.url);
                    detail.appendChild(link);
                }
            });
        }
        card.appendChild(detail);
        section.appendChild(card);
    });
    return section;
}

async function openFokkAiDrawer(initialTab = 'summary', forceRefresh = false) {
    if (!fokkAiDrawer) return;
    if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
    if (vpnPopover) vpnPopover.classList.add('hidden');
    fokkAiDrawer.classList.remove('hidden');
    if (btnFokkAiToolbar) btnFokkAiToolbar.classList.add('active');
    fokkAiSwitchTab(initialTab);

    const active = getActiveWebview();
    let activeUrl = '';
    try { activeUrl = active ? active.getURL() : ''; } catch (_) {}

    if (!forceRefresh && activeUrl && activeUrl === fokkAiState.url && fokkAiState.executiveSummary) {
        return;
    }

    const token = ++fokkAiState.analysisToken;
    fokkAiStopTts();
    fokkAiState.chatHistory = [];
    const msgsEl = document.getElementById('fokkAiChatMessages');
    const emptyEl = document.getElementById('fokkAiChatEmpty');
    if (msgsEl) msgsEl.innerHTML = '';
    if (emptyEl) emptyEl.classList.remove('hidden');

    const isHomePage = !active || !activeUrl || activeUrl.includes('start.html') || activeUrl.startsWith('file://');
    let quickHost = '';
    try { quickHost = new URL(activeUrl || '').hostname.replace(/^www\./i, '').toLowerCase(); } catch (_) {}
    const quickTitle = String((active && active.getTitle && active.getTitle()) || '').toLowerCase();
    const isMusic = quickHost.includes('spotify') || quickHost.includes('soundcloud') || quickHost.includes('music.youtube') ||
        ((quickHost.includes('youtube') || quickHost.includes('youtu.be')) && /\b(song|lyrics|official\s+video|music\s+video|audio|mv|ost|remix|cover|album|singer|ft\.?)\b/i.test(quickTitle));
    const isVideo = quickHost.includes('youtube') || quickHost.includes('youtu.be') || quickHost.includes('vimeo') || quickHost.includes('twitch');
    const isSocialX = quickHost === 'x.com' || quickHost.endsWith('.x.com') || quickHost.includes('twitter.com') || quickHost.includes('threads.net');
    const isForum = quickHost.includes('reddit.com') || quickHost.includes('news.ycombinator.com') || quickHost.includes('quora.com');
    const isShopping = /amazon\.|flipkart\.|ebay\.|bestbuy\.|walmart\.|myntra\./i.test(quickHost) || /\/dp\/|\/product\//i.test(activeUrl || '');

    const contextStarters = isHomePage ? [
        'What is the biggest breaking news today?',
        'Latest live sports scores and match results',
        'Compare two products or topics in a table',
        'Explain a complex topic simply'
    ] : isMusic ? [
        'What is this song about and who are the artists?',
        'Explain the lyrics, meaning, and themes of this track',
        'Summarize this video in 3 key takeaways',
        'Is this video clickbait or does it match its title?'
    ] : isVideo ? [
        'Summarize this video in 3 key takeaways',
        'Fact-check the main claims made in this video',
        'Who is the creator and what is their main point?',
        'What are viewers and critics saying about this?'
    ] : isSocialX ? [
        'Is this post real or fake/misleading? Fact-check it',
        'What is the missing context behind this post?',
        'Who posted this and what is their track record?',
        'What are the main reactions and counter-arguments?'
    ] : isForum ? [
        'What is the top consensus in this thread?',
        'Summarize the best advice and counter-arguments',
        'Are the claims in this post actually verified?',
        'Give me the TL;DR without scrolling'
    ] : isShopping ? [
        'What are the real pros, cons, and hidden catches?',
        'Check independent reviews — is this worth buying?',
        'Are there any red flags or common complaints?',
        'Compare this with top alternatives'
    ] : [
        'Give me the real answer without SEO fluff',
        'Fact-check the key claims and check for bias',
        'Who published this and what is the missing context?',
        'Summarize this page in 3 concise bullet points'
    ];
    fokkAiRenderPrompts(document.getElementById('fokkAiQuickStarters'), contextStarters, false);

    // Handle start page gracefully
    if (!active || !activeUrl || activeUrl.includes('start.html') || activeUrl.startsWith('file://')) {
        fokkAiState.url = activeUrl || 'fokk://home';
        fokkAiState.title = 'Fokk AI';
        fokkAiState.host = 'fokk.ai';
        fokkAiState.publisher = 'Fokk AI';
        fokkAiState.pageContext = '';
        fokkAiState.executiveSummary = 'Open any article or webpage in Fokk Browser and launch Fokk AI for a synthesized overview, contextual key numbers, interactive Ask AI chat, and a 3-layer Truth & Bias audit.';
        fokkAiState.bullets = [
            'Instant AI-synthesized Summary with contextual Key Numbers.',
            'Conversational Ask AI with multi-turn memory and live web search.',
            'Three-layer Truth & Bias Audit with clickable passage highlighting.'
        ];
        document.getElementById('fokkAiSourceName').textContent = 'Home';
        document.getElementById('fokkAiSourceFavicon').classList.add('hidden');
        document.getElementById('fokkAiLeadWrap').classList.add('hidden');
        document.getElementById('fokkAiTitle').textContent = 'Fokk AI';
        document.getElementById('fokkAiMetaText').textContent = 'Ready';
        document.getElementById('fokkAiLoadingPill').classList.add('hidden');
        document.getElementById('fokkAiOverviewSection').classList.remove('hidden');
        document.getElementById('fokkAiOverviewText').textContent = fokkAiState.executiveSummary;
        fokkAiRenderBullets(document.getElementById('fokkAiTakeawaysList'), fokkAiState.bullets);
        fokkAiRenderMetrics([
            { value: 'Live AI', label: 'Fast multi-model synthesis' },
            { value: 'Zero Ads', label: 'Clean extraction & search' },
            { value: '3-Layer', label: 'Source & bias verification' },
            { value: 'Audio', label: 'Built-in voice briefing' }
        ]);
        document.getElementById('fokkAiMissingCard').classList.add('hidden');
        document.getElementById('fokkAiExploreSection').classList.add('hidden');
        document.getElementById('fokkAiSourcesSection').classList.add('hidden');
        fokkAiSwitchTab('chat');
        return;
    }

    // Extract page summary + clean editorial context from active webview
    let summary = null;
    let pageContext = '';
    let extracted = null;
    try {
        extracted = await fokkAiExtractLivePageContext(active);
        summary = extracted && extracted.summary ? extracted.summary : null;
        pageContext = (extracted && extracted.context) || '';
    } catch (_) {}

    if (token !== fokkAiState.analysisToken) return;

    let host = '';
    try { host = new URL(activeUrl).hostname.replace(/^www\./i, ''); } catch (_) {}
    const title = (extracted && extracted.liveTitle) || active.getTitle() || (summary && summary.title) || 'Article Summary';
    const publisher = fokkAiCleanPublisher(host);

    fokkAiState.url = activeUrl;
    fokkAiState.title = title;
    fokkAiState.host = host;
    fokkAiState.publisher = publisher;
    fokkAiState.author = (extracted && extracted.liveAuthor) || (summary && (summary.author || (summary.provenance && summary.provenance.author))) || '';
    fokkAiState.published = (summary && (summary.published || (summary.provenance && summary.provenance.published))) || '';
    fokkAiState.pageContext = pageContext;
    fokkAiState.executiveSummary = (summary && (summary.executiveSummary || summary.summary)) || '';
    fokkAiState.bullets = (summary && Array.isArray(summary.bullets)) ? summary.bullets : [];
    fokkAiState.metrics = (summary && Array.isArray(summary.metrics)) ? summary.metrics : [];
    fokkAiState.followUps = (summary && Array.isArray(summary.followUpQuestions)) ? summary.followUpQuestions : [];

    // Instant baseline UI render
    document.getElementById('fokkAiSourceName').textContent = publisher;
    const favEl = document.getElementById('fokkAiSourceFavicon');
    if (favEl && host) {
        favEl.src = `https://www.google.com/s2/favicons?domain=${encodeURIComponent(host)}&sz=32`;
        favEl.classList.remove('hidden');
    }

    const leadWrap = document.getElementById('fokkAiLeadWrap');
    const leadImg = document.getElementById('fokkAiLeadImg');
    if (leadWrap && leadImg && summary && summary.leadImage && /^https?:\/\//.test(summary.leadImage)) {
        leadImg.src = summary.leadImage;
        leadImg.onerror = () => leadWrap.classList.add('hidden');
        leadWrap.classList.remove('hidden');
    } else if (leadWrap) {
        leadWrap.classList.add('hidden');
    }

    document.getElementById('fokkAiTitle').textContent = title;
    const metaBits = [];
    if (summary && summary.readingTime) metaBits.push(summary.readingTime);
    if (summary && summary.wordCount > 0) metaBits.push(`${Number(summary.wordCount).toLocaleString()} words`);
    document.getElementById('fokkAiMetaText').textContent = metaBits.join(' · ') || 'Web page';

    if (fokkAiState.executiveSummary) {
        document.getElementById('fokkAiOverviewSection').classList.remove('hidden');
        document.getElementById('fokkAiOverviewText').innerHTML = fokkAiRenderMarkdown(fokkAiState.executiveSummary);
    }
    fokkAiRenderBullets(document.getElementById('fokkAiTakeawaysList'), fokkAiState.bullets);
    fokkAiRenderBullets(document.getElementById('fokkAiClaimsList'), fokkAiState.bullets.slice(0, 4));
    fokkAiRenderMetrics(fokkAiState.metrics);

    if (fokkAiState.followUps.length > 0) {
        document.getElementById('fokkAiExploreSection').classList.remove('hidden');
        fokkAiRenderPrompts(document.getElementById('fokkAiExploreList'), fokkAiState.followUps.slice(0, 3), true);
    } else {
        document.getElementById('fokkAiExploreSection').classList.add('hidden');
    }

    const loadingPill = document.getElementById('fokkAiLoadingPill');
    if (loadingPill) loadingPill.classList.remove('hidden');

    // Run live AI synthesis & multi-source corroboration in main process
    const analysis = await ipcRenderer.invoke('fokk-ai-analyze', {
        pageTitle: title,
        pageHost: host,
        pageUrl: activeUrl,
        pageContext,
        pageAuthor: fokkAiState.author,
        pagePublished: fokkAiState.published
    });

    if (token !== fokkAiState.analysisToken) return;
    if (loadingPill) loadingPill.classList.add('hidden');
    if (!analysis) return;

    if (analysis.executiveBrief) {
        fokkAiState.executiveSummary = analysis.executiveBrief;
        document.getElementById('fokkAiOverviewSection').classList.remove('hidden');
        document.getElementById('fokkAiOverviewText').innerHTML = fokkAiRenderMarkdown(analysis.executiveBrief);
    }
    if (Array.isArray(analysis.keyEvidencePoints) && analysis.keyEvidencePoints.length > 0) {
        fokkAiState.bullets = analysis.keyEvidencePoints;
        fokkAiRenderBullets(document.getElementById('fokkAiTakeawaysList'), analysis.keyEvidencePoints);
    }
    if (Array.isArray(analysis.verifiedClaims) && analysis.verifiedClaims.length > 0) {
        fokkAiRenderBullets(document.getElementById('fokkAiClaimsList'), analysis.verifiedClaims);
    }
    if (Array.isArray(analysis.keyMetrics) && analysis.keyMetrics.length > 0) {
        fokkAiState.metrics = analysis.keyMetrics;
        fokkAiRenderMetrics(analysis.keyMetrics);
    }
    if (Array.isArray(analysis.followUpQuestions) && analysis.followUpQuestions.length > 0) {
        fokkAiState.followUps = analysis.followUpQuestions;
        document.getElementById('fokkAiExploreSection').classList.remove('hidden');
        fokkAiRenderPrompts(document.getElementById('fokkAiExploreList'), analysis.followUpQuestions.slice(0, 3), true);
    }

    const srcSec = document.getElementById('fokkAiSourcesSection');
    const srcCount = document.getElementById('fokkAiSourcesCount');
    const srcRow = document.getElementById('fokkAiSourcesRow');
    if (Array.isArray(analysis.corroboratedSources) && analysis.corroboratedSources.length > 0) {
        if (srcSec) srcSec.classList.remove('hidden');
        if (srcCount) srcCount.textContent = String(analysis.corroboratedSources.length);
        fokkAiRenderSourcesRow(srcRow, analysis.corroboratedSources);
    } else if (srcSec) {
        srcSec.classList.add('hidden');
    }

    fokkAiApplyCredibility(analysis);
}

// Wire Fokk AI Drawer Controls
if (btnFokkAiToolbar) {
    btnFokkAiToolbar.onclick = () => {
        if (fokkAiDrawer && !fokkAiDrawer.classList.contains('hidden')) {
            fokkAiDrawer.classList.add('hidden');
            btnFokkAiToolbar.classList.remove('active');
            fokkAiStopTts();
        } else {
            openFokkAiDrawer('summary');
        }
    };
}
if (btnFokkAiClose) {
    btnFokkAiClose.onclick = () => {
        if (fokkAiDrawer) fokkAiDrawer.classList.add('hidden');
        if (btnFokkAiToolbar) btnFokkAiToolbar.classList.remove('active');
        fokkAiStopTts();
    };
}
if (btnFokkAiCleanPage) {
    btnFokkAiCleanPage.onclick = async () => {
        const active = typeof getActiveWebview === 'function' ? getActiveWebview() : null;
        if (!active) return;
        try {
            const removed = await active.executeJavaScript(`
                (function() {
                    var removed = 0;
                    var re = /(cookie|consent|gdpr|newsletter|subscribe|paywall|signup|promo|popup|modal|banner|sticky-ad|floating-ad|taboola|outbrain)/i;
                    document.querySelectorAll('div,section,aside,dialog').forEach(function(el) {
                        var st = window.getComputedStyle(el);
                        var idc = (el.id || '') + ' ' + (el.className || '');
                        if ((st.position === 'fixed' || st.position === 'sticky') && re.test(idc)) {
                            el.style.setProperty('display', 'none', 'important');
                            removed++;
                        } else if (re.test(idc) && st.zIndex && parseInt(st.zIndex, 10) > 999) {
                            el.style.setProperty('display', 'none', 'important');
                            removed++;
                        }
                    });
                    if (document.documentElement) document.documentElement.style.setProperty('overflow', 'auto', 'important');
                    if (document.body) document.body.style.setProperty('overflow', 'auto', 'important');
                    return removed;
                })();
            `);
            if (typeof showToast === 'function') {
                showToast(removed > 0 ? `Cleaned ${removed} page nuisances & unlocked scroll` : 'Scroll unlocked & page cleaned');
            }
        } catch (_) {}
    };
}
if (btnFokkAiRefresh) {
    btnFokkAiRefresh.onclick = () => openFokkAiDrawer('summary', true);
}
const btnFokkAiNewChat = document.getElementById('btnFokkAiNewChat');
if (btnFokkAiNewChat) {
    btnFokkAiNewChat.onclick = () => {
        fokkAiState.chatHistory = [];
        const msgsEl = document.getElementById('fokkAiChatMessages');
        const emptyEl = document.getElementById('fokkAiChatEmpty');
        if (msgsEl) msgsEl.innerHTML = '';
        if (emptyEl) emptyEl.classList.remove('hidden');
        fokkAiSwitchTab('chat');
    };
}
const menuBtnAskAi = document.getElementById('menuBtnAskAi');
if (menuBtnAskAi) {
    menuBtnAskAi.onclick = () => {
        if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
        openFokkAiDrawer('chat');
    };
}
const menuBtnFokkMesh = document.getElementById('menuBtnFokkMesh');
if (menuBtnFokkMesh) {
    menuBtnFokkMesh.onclick = () => {
        if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
        if (vpnPopover) {
            vpnPopover.classList.remove('hidden');
            if (btnVpnToggle) btnVpnToggle.classList.add('active');
        }
    };
}
const actFindInPage = document.getElementById('actFindInPage');
if (actFindInPage) {
    actFindInPage.onclick = () => {
        if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
        if (typeof toggleFindBar === 'function') toggleFindBar(true);
        else if (typeof openFindBar === 'function') openFindBar();
        else document.dispatchEvent(new KeyboardEvent('keydown', { key: 'f', ctrlKey: true, bubbles: true }));
    };
}
const actHistory = document.getElementById('actHistory');
if (actHistory) {
    actHistory.onclick = () => {
        if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
        openFeatureHub('history');
    };
}
if (btnFokkAiTabSummary) btnFokkAiTabSummary.onclick = () => fokkAiSwitchTab('summary');
if (btnFokkAiTabChat) btnFokkAiTabChat.onclick = () => fokkAiSwitchTab('chat');
if (btnFokkAiTabAudit) btnFokkAiTabAudit.onclick = () => fokkAiSwitchTab('audit');

const btnFokkAiTrustPill = document.getElementById('btnFokkAiTrustPill');
if (btnFokkAiTrustPill) btnFokkAiTrustPill.onclick = () => fokkAiSwitchTab('audit');

const btnFokkAiVoiceToggle = document.getElementById('btnFokkAiVoiceToggle');
if (btnFokkAiVoiceToggle) {
    btnFokkAiVoiceToggle.textContent = fokkAiState.ttsMale ? 'Voice: Male' : 'Voice: Female';
    btnFokkAiVoiceToggle.onclick = () => {
        fokkAiState.ttsMale = !fokkAiState.ttsMale;
        localStorage.setItem('fokk_ai_tts_male', String(fokkAiState.ttsMale));
        btnFokkAiVoiceToggle.textContent = fokkAiState.ttsMale ? 'Voice: Male' : 'Voice: Female';
        if (fokkAiState.ttsPlaying) {
            fokkAiSpeak(`${fokkAiState.title}. ${fokkAiState.executiveSummary}. ${(fokkAiState.bullets || []).join('. ')}`);
        }
    };
}

const btnFokkAiListen = document.getElementById('btnFokkAiListen');
if (btnFokkAiListen) {
    btnFokkAiListen.onclick = () => {
        if (fokkAiState.ttsPlaying) {
            fokkAiStopTts();
        } else {
            const text = [fokkAiState.title, fokkAiState.executiveSummary, ...(fokkAiState.bullets || [])].filter(Boolean).join('. ');
            fokkAiSpeak(text);
        }
    };
}

const btnFokkAiCopy = document.getElementById('btnFokkAiCopy');
if (btnFokkAiCopy) {
    btnFokkAiCopy.onclick = () => {
        const text = `${fokkAiState.title}\n\n${fokkAiState.executiveSummary}\n\nKey Takeaways:\n${(fokkAiState.bullets || []).map(b => '- ' + b.replace(/\*\*/g, '')).join('\n')}`.trim();
        navigator.clipboard.writeText(text);
        showToast('Summary copied');
    };
}

if (btnFokkAiSend) {
    btnFokkAiSend.onclick = () => {
        if (fokkAiChatInput && fokkAiChatInput.value.trim()) {
            fokkAiAskQuestion(fokkAiChatInput.value);
        }
    };
}
if (fokkAiChatInput) {
    fokkAiChatInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            if (fokkAiChatInput.value.trim()) fokkAiAskQuestion(fokkAiChatInput.value);
        }
    });
    fokkAiChatInput.addEventListener('input', () => {
        fokkAiChatInput.style.height = 'auto';
        fokkAiChatInput.style.height = Math.min(100, fokkAiChatInput.scrollHeight) + 'px';
    });
}

document.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.shiftKey && e.key.toLowerCase() === 'a') {
        e.preventDefault();
        openFokkAiDrawer('summary');
    }
});

if (actNewTab) actNewTab.onclick = () => { createTab(START_PAGE_URL); desktopBrowserMenu.classList.add('hidden'); };
if (actPrivateTab) actPrivateTab.onclick = () => { createTab(START_PAGE_URL, { isPrivate: true }); desktopBrowserMenu.classList.add('hidden'); };
if (actReaderMode) actReaderMode.onclick = () => { desktopBrowserMenu.classList.add('hidden'); toggleReaderMode(); };

if (actSmartSummary) {
    actSmartSummary.onclick = () => {
        desktopBrowserMenu.classList.add('hidden');
        openFokkAiDrawer('summary');
    };
}

if (actTorrent) {
    actTorrent.onclick = async () => {
        desktopBrowserMenu.classList.add('hidden');
        try {
            const torrentUrl = await ipcRenderer.invoke('fokk-get-torrent-url');
            if (torrentUrl) {
                createTab(torrentUrl);
            }
        } catch (e) {
            showToast('Unable to launch Torrent Streamer');
        }
    };
}

// Theme Switcher (Dark & Light)
const actThemeToggle = document.getElementById('actThemeToggle');
const actThemeToggleText = document.getElementById('actThemeToggleText');

function applyTheme(themeName) {
    const isLight = themeName === 'light';
    document.body.classList.toggle('theme-light', isLight);
    document.querySelectorAll('webview').forEach(wv => {
        wv.style.backgroundColor = isLight ? '#ffffff' : '#090A0C';
    });
    if (actThemeToggleText) {
        actThemeToggleText.textContent = isLight ? 'Dark Mode' : 'Light Mode';
    }
    const themeIconSvg = actThemeToggle ? actThemeToggle.querySelector('svg') : null;
    if (themeIconSvg) {
        if (isLight) {
            // Moon icon to switch to dark mode
            themeIconSvg.innerHTML = '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>';
        } else {
            // Sun icon to switch to light mode
            themeIconSvg.innerHTML = '<circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>';
        }
    }
    localStorage.setItem('fokk_theme', themeName);

    // Notify Electron main process to update nativeTheme (prefers-color-scheme across all websites)
    try {
        ipcRenderer.send('fokk-set-theme', themeName);
    } catch (_) {}

    // Sync theme class strictly to internal pages (start.html, etc.)
    tabs.forEach(t => {
        if (t.webview) {
            const u = t.webview.getURL ? t.webview.getURL() : '';
            if (!u || u.startsWith('file:') || u.startsWith('fokk:')) {
                t.webview.executeJavaScript(`
                    if (document.body) {
                        document.body.classList.toggle('theme-light', ${isLight});
                        try { localStorage.setItem('fokk_theme', '${themeName}'); } catch(_) {}
                    }
                `).catch(() => {});
            }
        }
    });
}

const currentGlobalTheme = localStorage.getItem('fokk_theme') || 'dark';
applyTheme(currentGlobalTheme);

if (actThemeToggle) {
    actThemeToggle.onclick = () => {
        desktopBrowserMenu.classList.add('hidden');
        const cur = localStorage.getItem('fokk_theme') || 'dark';
        const next = cur === 'light' ? 'dark' : 'light';
        applyTheme(next);
        showToast(next === 'light' ? 'Light Theme Applied' : 'Dark Mode Restored');
    };
}

let isMobileUA = false;
if (actDesktopUA) {
    actDesktopUA.onclick = () => {
        const active = getActiveWebview();
        if (!active) return;
        desktopBrowserMenu.classList.add('hidden');
        isMobileUA = !isMobileUA;
        const mobileUA = 'Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36';
        active.setUserAgent(isMobileUA ? mobileUA : PLATFORM_USER_AGENT);
        active.reload();
        showToast(isMobileUA ? 'Switched to Mobile User-Agent' : 'Switched to Desktop User-Agent');
    };
}

if (actShare) {
    actShare.onclick = () => {
        const active = getActiveWebview();
        if (active) {
            const url = active.getURL();
            navigator.clipboard.writeText(url).then(() => {
                showToast('Link copied to clipboard');
            });
        }
        desktopBrowserMenu.classList.add('hidden');
    };
}

if (actAddShortcut) {
    actAddShortcut.onclick = () => {
        const active = getActiveWebview();
        if (active) {
            const url = active.getURL();
            const name = active.getTitle() || 'Shortcut';
            if (url && !url.startsWith('file://')) {
                let shortcuts = JSON.parse(localStorage.getItem('fokk_desktop_shortcuts') || '[]');
                shortcuts.push({ name, url, sub: new URL(url).hostname });
                localStorage.setItem('fokk_desktop_shortcuts', JSON.stringify(shortcuts));
                showToast(`Added \"${name}\" to Home Shortcuts`);
            }
        }
        desktopBrowserMenu.classList.add('hidden');
    };
}

if (actBookmarks) actBookmarks.onclick = () => { openFeatureHub('bookmarks'); desktopBrowserMenu.classList.add('hidden'); };
const actTranslatePageEl = document.getElementById('actTranslatePage');
if (actTranslatePageEl) {
    actTranslatePageEl.onclick = () => {
        desktopBrowserMenu.classList.add('hidden');
        const wv = getActiveWebview();
        const url = wv && wv.getURL ? wv.getURL() : '';
        if (!url || url.startsWith('file://')) { showToast('Open a web page first, then Translate'); return; }
        createTab('https://translate.google.com/translate?sl=auto&tl=en&u=' + encodeURIComponent(url));
    };
}
const actSavePdfEl = document.getElementById('actSavePdf');
if (actSavePdfEl) { actSavePdfEl.onclick = () => { desktopBrowserMenu.classList.add('hidden'); fokkSavePdfNow(); }; }
const actReadAloudEl = document.getElementById('actReadAloud');
if (actReadAloudEl) { actReadAloudEl.onclick = () => { desktopBrowserMenu.classList.add('hidden'); fokkReadAloudToggle(); }; }
const actCopyLinkEl = document.getElementById('actCopyLink');
if (actCopyLinkEl) {
    actCopyLinkEl.onclick = () => {
        desktopBrowserMenu.classList.add('hidden');
        const wv = getActiveWebview();
        const url = wv && wv.getURL ? wv.getURL() : (urlInput ? urlInput.value : '');
        if (url) { navigator.clipboard.writeText(url); showToast('Link copied'); } else showToast('No link to copy');
    };
}
const actSavedSummariesEl = document.getElementById('actSavedSummaries');
if (actSavedSummariesEl) { actSavedSummariesEl.onclick = () => { desktopBrowserMenu.classList.add('hidden'); openFeatureHub('saved'); }; }
const menuBtnEpochEl = document.getElementById('menuBtnEpoch');
if (menuBtnEpochEl) { menuBtnEpochEl.onclick = () => { desktopBrowserMenu.classList.add('hidden'); openFeatureHub('epoch'); }; }


// Zoom Controls
const btnZoomIn = document.getElementById('btnZoomIn');
const btnZoomOut = document.getElementById('btnZoomOut');
const zoomLevelText = document.getElementById('zoomLevelText');

if (btnZoomIn) {
    btnZoomIn.onclick = () => {
        const active = getActiveWebview();
        if (active) {
            currentZoom = Math.min(2.5, currentZoom + 0.1);
            active.setZoomFactor(currentZoom);
            if (zoomLevelText) zoomLevelText.textContent = Math.round(currentZoom * 100) + '%';
        }
    };
}

if (btnZoomOut) {
    btnZoomOut.onclick = () => {
        const active = getActiveWebview();
        if (active) {
            currentZoom = Math.max(0.5, currentZoom - 0.1);
            active.setZoomFactor(currentZoom);
            if (zoomLevelText) zoomLevelText.textContent = Math.round(currentZoom * 100) + '%';
        }
    };
}

// 5. Feature Hubs Modal
const PREINSTALLED_SAILBOATS = [
    { id: 'sailboat', name: 'Sunset Coastal Sailboat (Default)', file: 'wallpaper_sailboat.jpg' },
    { id: 'sailboat_2', name: 'Azure Ocean Yacht', file: 'wallpaper_sailboat_2.jpg' },
    { id: 'sailboat_3', name: 'Golden Hour Sloop', file: 'wallpaper_sailboat_3.jpg' },
    { id: 'sailboat_4', name: 'Open Sea Regatta', file: 'wallpaper_sailboat_4.jpg' },
    { id: 'sailboat_5', name: 'Tropical Lagoon Sailboat', file: 'wallpaper_sailboat_5.jpg' },
    { id: 'sailboat_6', name: 'Dramatic Horizon Sailing', file: 'wallpaper_sailboat_6.jpg' }
];

document.querySelectorAll('.menu-hub-item').forEach(item => {
    item.addEventListener('click', () => {
        const hubId = item.getAttribute('data-hub');
        openFeatureHub(hubId);
        desktopBrowserMenu.classList.add('hidden');
    });
});

if (btnVisuals) {
    btnVisuals.addEventListener('click', () => openFeatureHub('visuals'));
}
if (btnDownloadsNav) {
    btnDownloadsNav.addEventListener('click', () => openFeatureHub('downloads'));
}

function openFeatureHub(hubId) {
    if (hubId === 'news') {
        const newsPath = new URL('fokk_news.html', window.location.href).href;
        createTab(newsPath);
        return;
    }
    if (hubId === 'vpn') {
        if (vpnPopover) {
            vpnPopover.classList.toggle('hidden');
            if (btnVpnToggle) btnVpnToggle.classList.toggle('active', !vpnPopover.classList.contains('hidden'));
        }
        return;
    }

    if (!featureHubModal || !featureModalBody) return;

    if (hubId === 'halo' && window.DesktopHalo) {
        window.DesktopHalo.openPanel();
        return;
    }

    if (hubId === 'bookmarks') {
        featureModalTitle.textContent = 'Bookmarks Manager';
        let bookmarkList = [];
        try {
            bookmarkList = JSON.parse(localStorage.getItem('fokk_bookmarks') || '[]');
        } catch (_) {}

        function renderBookmarkList(filterQuery = '') {
            const filtered = filterQuery
                ? bookmarkList.filter(b => (b.title && b.title.toLowerCase().includes(filterQuery.toLowerCase())) || (b.url && b.url.toLowerCase().includes(filterQuery.toLowerCase())))
                : bookmarkList;

            let itemsHtml = '';
            if (filtered.length === 0) {
                itemsHtml = `
                    <div style="text-align: center; padding: 40px 10px; color: var(--text-secondary);">
                        <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" style="opacity: 0.4; margin-bottom: 10px;"><path d="m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z"/></svg>
                        <p style="font-size: 13px;">${filterQuery ? 'No bookmarks match your search' : 'No bookmarks saved yet'}</p>
                        <p style="font-size: 11.5px; opacity: 0.7; margin-top: 4px;">Use the bookmark icon or Ctrl+D on any web page to save it</p>
                    </div>
                `;
            } else {
                itemsHtml = filtered.map(b => {
                    let domain = '';
                    try { domain = new URL(b.url).hostname; } catch (_) {}
                    const dateStr = b.time ? new Date(b.time).toLocaleDateString() : '';
                    return `
                        <div class="history-item-row" data-url="${b.url}">
                            <div class="history-item-left">
                                <img src="https://www.google.com/s2/favicons?domain=${domain}&sz=32" class="history-favicon" onerror="this.src='icon.png'">
                                <div class="history-item-meta">
                                    <span class="history-item-title" title="${b.title || b.url}">${b.title || b.url}</span>
                                    <span class="history-item-url">${b.url}</span>
                                </div>
                            </div>
                            <div class="history-item-right">
                                <span class="history-item-time">${dateStr}</span>
                                <button class="btn-del-bookmark" data-url="${b.url}" title="Remove Bookmark">&times;</button>
                            </div>
                        </div>
                    `;
                }).join('');
            }

            featureModalBody.innerHTML = `
                <div class="history-toolbar">
                    <input type="text" id="inputSearchBookmarks" class="history-search-input" placeholder="Search bookmarks..." value="${filterQuery}">
                    <button class="modal-btn secondary" id="btnClearAllBookmarks" style="font-size: 11.5px; padding: 4px 10px;">Clear All</button>
                </div>
                <div class="history-list-wrap">
                    ${itemsHtml}
                </div>
            `;

            const searchInput = document.getElementById('inputSearchBookmarks');
            if (searchInput) {
                searchInput.oninput = (e) => renderBookmarkList(e.target.value);
                if (filterQuery) {
                    searchInput.focus();
                    searchInput.setSelectionRange(filterQuery.length, filterQuery.length);
                }
            }

            const clearBtn = document.getElementById('btnClearAllBookmarks');
            if (clearBtn) {
                clearBtn.onclick = () => {
                    bookmarkList = [];
                    localStorage.setItem('fokk_bookmarks', '[]');
                    renderBookmarkList();
                    if (btnBookmarkOmni) btnBookmarkOmni.classList.remove('active');
                    showToast('All bookmarks cleared');
                };
            }

            featureModalBody.querySelectorAll('.history-item-row').forEach(row => {
                row.onclick = (e) => {
                    if (e.target.closest('.btn-del-bookmark')) return;
                    const u = row.getAttribute('data-url');
                    if (u) {
                        createTab(u);
                        featureHubModal.classList.add('hidden');
                    }
                };
            });

            featureModalBody.querySelectorAll('.btn-del-bookmark').forEach(btn => {
                btn.onclick = (e) => {
                    e.stopPropagation();
                    const u = btn.getAttribute('data-url');
                    bookmarkList = bookmarkList.filter(x => x.url !== u);
                    localStorage.setItem('fokk_bookmarks', JSON.stringify(bookmarkList));
                    const curSearch = document.getElementById('inputSearchBookmarks') ? document.getElementById('inputSearchBookmarks').value : '';
                    renderBookmarkList(curSearch);
                    const activeW = getActiveWebview();
                    if (activeW && activeW.getURL() === u && btnBookmarkOmni) {
                        btnBookmarkOmni.classList.remove('active');
                    }
                    showToast('Bookmark removed');
                };
            });
        }

        renderBookmarkList();
    } else if (hubId === 'epoch') {
        featureModalTitle.textContent = 'ondwave Epoch — Snapshots & Live Monitors';
        function renderEpoch() {
            const snaps = fokkEpochLoad();
            const mons = fokkEpochMonitorsLoad();
            featureModalBody.innerHTML =
                '<div class="modal-form-group">' +
                    '<label class="modal-form-label">Page Snapshots (' + snaps.length + ')</label>' +
                    '<span class="modal-form-sub">Epoch records page text + a content hash on this PC only. Nothing leaves the device.</span>' +
                    '<div style="display: flex; gap: 8px; margin-top: 10px;">' +
                        '<button class="modal-btn" id="btnEpochSnap">Snapshot Current Page</button>' +
                        '<button class="modal-btn secondary" id="btnEpochCheck">Check Monitors Now</button>' +
                    '</div>' +
                    '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 12px; max-height: 260px; overflow-y: auto;">' +
                        (snaps.length ? snaps.map(function(s){
                            return '<div class="history-item-row" style="display: flex; justify-content: space-between; gap: 10px; align-items: center;">' +
                                '<div style="min-width: 0;">' +
                                    '<div style="font-size: 13px; color: #FFF; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">' + fokkEscapeHtml(s.title || s.url) + '</div>' +
                                    '<div style="font-size: 11px; color: #94A3B8;">' + fokkEscapeHtml(new Date(s.at).toLocaleString()) + ' · ' + fokkEscapeHtml(s.url || '') + ' · hash ' + fokkEscapeHtml(s.hash || '') + '</div>' +
                                '</div>' +
                                '<button class="modal-btn secondary btn-epoch-open" data-id="' + s.id + '" style="padding: 4px 10px;">Open</button>' +
                                '<button class="modal-btn secondary btn-epoch-del" data-id="' + s.id + '" style="padding: 4px 10px;">Delete</button>' +
                            '</div>';
                        }).join('') : '<div style="color:#94A3B8; font-size:13px;">No snapshots yet. Open a page and tap Snapshot Current Page.</div>') +
                    '</div>' +
                '</div>' +
                '<div class="modal-form-group" style="margin-top: 18px;">' +
                    '<label class="modal-form-label">Live Monitors (max 25)</label>' +
                    '<span class="modal-form-sub">Epoch checks a URL and tells you if the page changed.</span>' +
                    '<div style="display: flex; gap: 8px; margin-top: 8px;">' +
                        '<input type="text" id="inputEpochMonitor" class="modal-input" placeholder="https://example.com/page" style="flex: 1;">' +
                        '<button class="modal-btn secondary" id="btnEpochAddMonitor" style="padding: 0 14px;">Add</button>' +
                    '</div>' +
                    '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 10px;">' +
                        (mons.map(function(m){ return '<div style="display:flex;justify-content:space-between;gap:10px;">' + fokkEscapeHtml(m.url) + ' <button class="modal-btn secondary btn-epoch-mondel" data-id="' + m.id + '" style="padding: 2px 10px;">Remove</button></div>'; }).join('') || '<div style="color:#94A3B8; font-size:13px;">No monitors yet.</div>') +
                    '</div>' +
                '</div>';
            document.getElementById('btnEpochSnap').onclick = function(){ fokkEpochCaptureNow(); };
            document.getElementById('btnEpochCheck').onclick = function(){ fokkEpochCheckMonitors(); renderEpoch(); showToast('Epoch monitors checked'); };
            document.getElementById('btnEpochAddMonitor').onclick = function(){
                const v = document.getElementById('inputEpochMonitor').value.trim(); if (!v) return;
                const list = fokkEpochMonitorsLoad(); list.push({ id: 'em' + Date.now(), url: v, lastCheck: 0 });
                fokkEpochMonitorsSave(list); renderEpoch(); showToast('Monitor added');
            };
            featureModalBody.querySelectorAll('.btn-epoch-del').forEach(function(b){ b.onclick = function(){ fokkEpochSave(fokkEpochLoad().filter(function(x){ return x.id !== b.getAttribute('data-id'); })); renderEpoch(); }; });
            featureModalBody.querySelectorAll('.btn-epoch-open').forEach(function(b){ b.onclick = function(){ const s = fokkEpochLoad().find(function(x){ return x.id === b.getAttribute('data-id'); }); if (s && s.url) createTab(s.url); }; });
            featureModalBody.querySelectorAll('.btn-epoch-mondel').forEach(function(b){ b.onclick = function(){ fokkEpochMonitorsSave(fokkEpochMonitorsLoad().filter(function(x){ return x.id !== b.getAttribute('data-id'); })); renderEpoch(); }; });
        }
        renderEpoch();

    } else if (hubId === 'vault') {
        featureModalTitle.textContent = 'Sovereign Vault & 2FA';
        function renderVault() {
            const entries = fokkVaultEntriesLoad();
            featureModalBody.innerHTML =
                '<div class="modal-form-group">' +
                    '<label class="modal-form-label">Vault Entries (' + entries.length + ')</label>' +
                    '<span class="modal-form-sub">Stored only on this PC, in this browser profile. 2FA codes are computed here and never sent anywhere.</span>' +
                '</div>' +
                '<div class="modal-form-group" style="margin-top: 12px;">' +
                    '<label class="modal-form-label">Add Entry</label>' +
                    '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 8px;">' +
                        '<input type="text" id="vaultName" class="modal-input" placeholder="Name (e.g. Gmail)">' +
                        '<input type="text" id="vaultUser" class="modal-input" placeholder="Username / email">' +
                        '<input type="password" id="vaultPass" class="modal-input" placeholder="Password">' +
                        '<input type="text" id="vaultTotp" class="modal-input" placeholder="2FA secret (TOTP seed, optional)">' +
                        '<button class="modal-btn" id="btnVaultAdd">Save to Vault</button>' +
                    '</div>' +
                '</div>' +
                '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 14px;">' +
                    (entries.length ? entries.map(function(e){
                        return '<div class="history-item-row" style="display: flex; justify-content: space-between; gap: 8px; align-items: center;">' +
                            '<div style="min-width: 0;">' +
                                '<div style="font-size: 13px; color: #FFF;">' + fokkEscapeHtml(e.name || '') + '</div>' +
                                '<div style="font-size: 11px; color: #94A3B8;">' + fokkEscapeHtml(e.username || '') + ' <span class="vault-code" data-secret="' + fokkEscapeHtml(e.totpSecret || '') + '"></span></div>' +
                            '</div>' +
                            '<button class="modal-btn secondary btn-vault-copy" data-id="' + e.id + '" style="padding: 4px 10px;">Copy PW</button>' +
                            '<button class="modal-btn secondary btn-vault-del" data-id="' + e.id + '" style="padding: 4px 10px;">Delete</button>' +
                        '</div>';
                    }).join('') : '<div style="color:#94A3B8; font-size:13px;">No vault entries yet.</div>') +
                '</div>' +
                '<div class="modal-form-group" style="margin-top: 16px;">' +
                    '<button class="modal-btn secondary" id="btnVaultBackup">Export AES-256 Encrypted Backup</button>' +
                '</div>';
            document.getElementById('btnVaultAdd').onclick = function(){
                const list = fokkVaultEntriesLoad();
                list.push({ id: 'vv' + Date.now(), name: document.getElementById('vaultName').value.trim(), username: document.getElementById('vaultUser').value.trim(), password: document.getElementById('vaultPass').value, totpSecret: document.getElementById('vaultTotp').value.trim() });
                fokkVaultEntriesSave(list); renderVault(); showToast('Saved to Sovereign Vault on this PC');
            };
            document.getElementById('btnVaultBackup').onclick = async function(){
                const pass = prompt('Enter a password to encrypt your .fokkvault backup (includes vault entries, summaries, saved pages, Epoch):');
                if (!pass) return;
                try {
                    const enc = new TextEncoder(); const dataBytes = enc.encode(JSON.stringify(fokkVaultBackupPayload()));
                    const salt = window.crypto.getRandomValues(new Uint8Array(16)); const iv = window.crypto.getRandomValues(new Uint8Array(12));
                    const km = await window.crypto.subtle.importKey('raw', enc.encode(pass), { name: 'PBKDF2' }, false, ['deriveKey']);
                    const key = await window.crypto.subtle.deriveKey({ name: 'PBKDF2', salt: salt, iterations: 100000, hash: 'SHA-256' }, km, { name: 'AES-GCM', length: 256 }, false, ['encrypt']);
                    const ct = await window.crypto.subtle.encrypt({ name: 'AES-GCM', iv: iv }, key, dataBytes);
                    const blob = new Blob([JSON.stringify({ format: 'fokkvault', version: 2, salt: Array.from(salt), iv: Array.from(iv), ciphertext: Array.from(new Uint8Array(ct)) }, null, 2)], { type: 'application/json' });
                    const a = document.createElement('a'); a.href = URL.createObjectURL(blob); a.download = 'fokk-vault-' + new Date().toISOString().slice(0, 10) + '.fokkvault'; a.click(); setTimeout(function(){ URL.revokeObjectURL(a.href); }, 2000);
                    showToast('Encrypted vault backup saved');
                } catch (e) { showToast('Vault backup failed: ' + e.message); }
            };
            featureModalBody.querySelectorAll('.btn-vault-copy').forEach(function(b){ b.onclick = function(){ const e = fokkVaultEntriesLoad().find(function(x){ return x.id === b.getAttribute('data-id'); }); if (e) { navigator.clipboard.writeText(e.password || ''); showToast('Password copied'); } }; });
            featureModalBody.querySelectorAll('.btn-vault-del').forEach(function(b){ b.onclick = function(){ fokkVaultEntriesSave(fokkVaultEntriesLoad().filter(function(x){ return x.id !== b.getAttribute('data-id'); })); renderVault(); }; });
            featureModalBody.querySelectorAll('.vault-code').forEach(async function(el){ const s = el.getAttribute('data-secret'); if (s) { try { el.textContent = '· 2FA ' + await fokkTotpCode(s); } catch (_) { el.textContent = '· 2FA error'; } } });
        }
        renderVault();

    } else if (hubId === 'saved') {
        featureModalTitle.textContent = 'Saved Summaries & Pages';
        function renderSaved() {
            const sums = fokkSavedLoad('fokk_saved_summaries');
            const pages = fokkSavedLoad('fokk_saved_pages');
            featureModalBody.innerHTML =
                '<div class="modal-form-group">' +
                    '<label class="modal-form-label">Save Current Page</label>' +
                    '<span class="modal-form-sub">Saves this page for offline reading on this PC.</span>' +
                    '<button class="modal-btn" id="btnSaveCurrentPage" style="margin-top: 8px;">Save Page &amp; Summary</button>' +
                '</div>' +
                '<div class="modal-form-group" style="margin-top: 16px;">' +
                    '<label class="modal-form-label">Saved Pages (' + pages.length + ')</label>' +
                    '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 8px;">' +
                        (pages.map(function(p){ return '<div style="display:flex;justify-content:space-between;gap:10px;"><span>' + fokkEscapeHtml(p.title || p.url) + '</span><button class="modal-btn secondary btn-savedpage-open" data-id="' + p.id + '" style="padding:2px 10px;">Open</button></div>'; }).join('') || '<div style="color:#94A3B8; font-size:13px;">No saved pages yet.</div>') +
                    '</div>' +
                '</div>' +
                '<div class="modal-form-group" style="margin-top: 16px;">' +
                    '<label class="modal-form-label">Saved Summaries (' + sums.length + ')</label>' +
                    '<div style="display: flex; flex-direction: column; gap: 8px; margin-top: 8px; max-height: 260px; overflow-y: auto;">' +
                        (sums.map(function(s){ return '<div style="border:1px solid rgba(255,255,255,0.08); border-radius:8px; padding:8px;"><div style="font-size:12px; color:#38BDF8;">' + fokkEscapeHtml(s.title || s.url || '') + '</div><div style="font-size:12px; color:#CBD5E1; white-space: pre-wrap;">' + fokkEscapeHtml((s.text || '').slice(0, 600)) + '</div></div>'; }).join('') || '<div style="color:#94A3B8; font-size:13px;">No saved summaries yet.</div>') +
                    '</div>' +
                '</div>';
            document.getElementById('btnSaveCurrentPage').onclick = async function(){
                const wv = getActiveWebview(); if (!wv) { showToast('No active page'); return; }
                const url = wv.getURL ? wv.getURL() : ''; const title = wv.getTitle ? wv.getTitle() : url;
                const txt = await fokkPageText(wv);
                const pages2 = fokkSavedLoad('fokk_saved_pages'); pages2.unshift({ id: 'sp' + Date.now(), title: title, url: url, at: new Date().toISOString(), text: txt.slice(0, 100000) }); fokkSavedStore('fokk_saved_pages', pages2);
                const sums2 = fokkSavedLoad('fokk_saved_summaries'); sums2.unshift({ id: 'ss' + Date.now(), title: title, url: url, at: new Date().toISOString(), text: txt.slice(0, 4000) }); fokkSavedStore('fokk_saved_summaries', sums2);
                showToast('Page saved on this PC'); renderSaved();
            };
            featureModalBody.querySelectorAll('.btn-savedpage-open').forEach(function(b){ b.onclick = function(){ const p = fokkSavedLoad('fokk_saved_pages').find(function(x){ return x.id === b.getAttribute('data-id'); }); if (p && p.url) createTab(p.url); }; });
        }
        renderSaved();

    } else if (hubId === 'history') {
        featureModalTitle.textContent = 'Browsing History';
        let historyList = [];
        try {
            historyList = JSON.parse(localStorage.getItem('fokk_browsing_history') || '[]');
        } catch (_) {}

        function renderHistoryList(filterQuery = '') {
            const filtered = filterQuery
                ? historyList.filter(h => (h.title && h.title.toLowerCase().includes(filterQuery)) || (h.url && h.url.toLowerCase().includes(filterQuery)))
                : historyList;

            let itemsHtml = '';
            if (filtered.length === 0) {
                itemsHtml = `
                    <div style="text-align: center; padding: 36px 16px; color: var(--text-secondary); font-size: 13px;">
                        ${filterQuery ? 'No history matching "' + filterQuery + '"' : 'Zero browsing history recorded yet. Visited sites will appear here.'}
                    </div>
                `;
            } else {
                itemsHtml = filtered.map(h => {
                    const timeStr = new Date(h.time).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) + ' · ' + new Date(h.time).toLocaleDateString();
                    let domain = '';
                    try { domain = new URL(h.url).hostname; } catch(_) { domain = h.url; }
                    const faviconUrl = `https://www.google.com/s2/favicons?domain=${domain}&sz=32`;

                    return `
                        <div class="history-item-row" data-id="${h.id}" data-url="${h.url}" style="display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 10px 12px; background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.07); border-radius: 8px; margin-bottom: 8px; cursor: pointer; transition: background 0.15s ease;">
                            <div style="display: flex; align-items: center; gap: 12px; flex: 1; min-width: 0;">
                                <img src="${faviconUrl}" style="width: 18px; height: 18px; border-radius: 4px; flex-shrink: 0;" onerror="this.style.display='none'">
                                <div style="flex: 1; min-width: 0;">
                                    <div style="font-size: 13px; font-weight: 600; color: inherit; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${h.title || domain}</div>
                                    <div style="font-size: 11px; color: var(--fokk-cyan); white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${h.url}</div>
                                </div>
                            </div>
                            <div style="display: flex; align-items: center; gap: 10px; flex-shrink: 0;">
                                <span style="font-size: 11px; color: var(--text-secondary);">${timeStr}</span>
                                <button class="btn-delete-history-item" data-id="${h.id}" title="Remove from History" style="background: none; border: none; color: #FF5252; cursor: pointer; font-size: 16px; padding: 0 4px; line-height: 1;">&times;</button>
                            </div>
                        </div>
                    `;
                }).join('');
            }

            const container = document.getElementById('historyListContainer');
            if (container) {
                container.innerHTML = itemsHtml;
                container.querySelectorAll('.history-item-row').forEach(row => {
                    row.onclick = (e) => {
                        if (e.target.classList.contains('btn-delete-history-item')) return;
                        const u = row.getAttribute('data-url');
                        if (u) {
                            createTab(u);
                            featureHubModal.classList.add('hidden');
                        }
                    };
                });
                container.querySelectorAll('.btn-delete-history-item').forEach(btn => {
                    btn.onclick = (e) => {
                        e.stopPropagation();
                        const id = btn.getAttribute('data-id');
                        historyList = historyList.filter(x => x.id !== id);
                        localStorage.setItem('fokk_browsing_history', JSON.stringify(historyList));
                        renderHistoryList(document.getElementById('inputSearchHistory') ? document.getElementById('inputSearchHistory').value.trim().toLowerCase() : '');
                    };
                });
            }
        }

        featureModalBody.innerHTML = `
            <div style="display: flex; gap: 10px; margin-bottom: 14px;">
                <input type="text" id="inputSearchHistory" class="modal-input" placeholder="Search history by title or URL..." style="flex: 1;">
                <button class="modal-btn secondary" id="btnClearAllHistory" style="padding: 0 16px; white-space: nowrap;">Clear All</button>
            </div>
            <div id="historyListContainer" style="max-height: 400px; overflow-y: auto; padding-right: 4px;"></div>
        `;

        renderHistoryList('');

        const searchInput = document.getElementById('inputSearchHistory');
        if (searchInput) {
            searchInput.oninput = (e) => renderHistoryList(e.target.value.trim().toLowerCase());
        }

        const btnClear = document.getElementById('btnClearAllHistory');
        if (btnClear) {
            btnClear.onclick = () => {
                historyList = [];
                localStorage.removeItem('fokk_browsing_history');
                renderHistoryList('');
                showToast('Browsing history cleared');
            };
        }

    } else if (hubId === 'downloads') {
        featureModalTitle.textContent = 'Downloads Manager';

        async function renderDownloadsList() {
            let list = [];
            try {
                list = await ipcRenderer.invoke('fokk-get-downloads');
            } catch (_) {}

            let html = '';
            if (!list || list.length === 0) {
                html = `
                    <div style="text-align: center; padding: 40px 16px; color: var(--text-secondary); font-size: 13px;">
                        <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" style="margin-bottom: 10px; opacity: 0.6;"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                        <div>No recent downloads found in this session.</div>
                        <div style="font-size: 11.5px; margin-top: 8px; color: var(--fokk-cyan); cursor: pointer; text-decoration: underline;" id="linkOpenDlDir">Open ~/Downloads Folder</div>
                    </div>
                `;
            } else {
                html = list.map(d => {
                    const mbTotal = (d.totalBytes / (1024 * 1024)).toFixed(1);
                    const mbReceived = (d.receivedBytes / (1024 * 1024)).toFixed(1);
                    const isDone = d.state === 'completed';
                    const isProgress = d.state === 'progressing';

                    return `
                        <div class="download-item-card" style="background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.08); border-radius: 8px; padding: 12px 14px; margin-bottom: 10px;">
                            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                                <div style="display: flex; align-items: center; gap: 10px; flex: 1; min-width: 0;">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="var(--fokk-cyan)" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
                                    <div style="font-size: 13px; font-weight: 600; color: inherit; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${d.fileName}</div>
                                </div>
                                <span style="font-size: 11px; padding: 2px 8px; border-radius: 4px; font-weight: 700; ${isDone ? 'background: rgba(16,185,129,0.15); color: #10B981;' : (isProgress ? 'background: rgba(0,229,255,0.15); color: var(--fokk-cyan);' : 'background: rgba(239,68,68,0.15); color: #EF4444;')}">${d.state.toUpperCase()}</span>
                            </div>
                            <div style="display: flex; align-items: center; justify-content: space-between; font-size: 11.5px; color: var(--text-secondary); margin-top: 4px;">
                                <span>${isProgress ? `${mbReceived} MB / ${mbTotal} MB` : `${mbTotal} MB`}</span>
                                <div style="display: flex; gap: 8px;">
                                    ${isDone ? `<button class="modal-btn secondary btn-open-dl" data-path="${d.savePath}" style="padding: 3px 10px; font-size: 11px;">Open File</button>` : ''}
                                    <button class="modal-btn secondary btn-folder-dl" data-path="${d.savePath}" style="padding: 3px 10px; font-size: 11px;">Show in Folder</button>
                                </div>
                            </div>
                        </div>
                    `;
                }).join('');
            }

            const container = document.getElementById('downloadsListContainer');
            if (container) {
                container.innerHTML = html;
                const linkDir = document.getElementById('linkOpenDlDir');
                if (linkDir) {
                    linkDir.onclick = () => ipcRenderer.invoke('fokk-open-downloads-folder');
                }
                container.querySelectorAll('.btn-open-dl').forEach(btn => {
                    btn.onclick = () => {
                        const p = btn.getAttribute('data-path');
                        if (p) ipcRenderer.invoke('fokk-open-download-file', p);
                    };
                });
                container.querySelectorAll('.btn-folder-dl').forEach(btn => {
                    btn.onclick = () => {
                        const p = btn.getAttribute('data-path');
                        ipcRenderer.invoke('fokk-show-in-folder', p);
                    };
                });
            }
        }

        featureModalBody.innerHTML = `
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; padding-bottom: 10px; border-bottom: 1px solid rgba(255,255,255,0.08);">
                <button class="modal-btn secondary" id="btnOpenDownloadsFolder" style="display: flex; align-items: center; gap: 6px;">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/></svg>
                    <span>Open Downloads Folder</span>
                </button>
                <button class="modal-btn secondary" id="btnClearDownloadsList" style="color: #FF5252;">Clear List</button>
            </div>
            <div id="downloadsListContainer" style="max-height: 400px; overflow-y: auto; padding-right: 4px;"></div>
        `;

        renderDownloadsList();

        document.getElementById('btnOpenDownloadsFolder').onclick = () => {
            ipcRenderer.invoke('fokk-open-downloads-folder');
        };
        document.getElementById('btnClearDownloadsList').onclick = async () => {
            await ipcRenderer.invoke('fokk-clear-downloads');
            renderDownloadsList();
            showToast('Downloads list cleared');
        };

    } else if (hubId === 'edit-profile') {
        featureModalTitle.textContent = 'Edit Profile';
        const curName = localStorage.getItem('fokk_user_name') || 'Shadow Falcon';
        const curAvatar = localStorage.getItem('fokk_user_avatar') || 'icon.png';

        featureModalBody.innerHTML = `
            <div style="display: flex; flex-direction: column; align-items: center; gap: 14px; margin-bottom: 20px;">
                <div style="position: relative; width: 72px; height: 72px; border-radius: 50%; overflow: hidden; border: 2px solid var(--fokk-cyan); box-shadow: 0 4px 20px rgba(0,229,255,0.35); cursor: pointer;" id="modalAvatarPreviewWrap" title="Click to choose new photo">
                    <img id="modalAvatarPreview" src="${curAvatar}" style="width: 100%; height: 100%; object-fit: cover;">
                </div>
                <button class="modal-btn secondary" id="btnModalPickAvatar" style="font-size: 11.5px; padding: 4px 14px;">Change Avatar Picture</button>
            </div>
            <div class="modal-form-group">
                <label class="modal-form-label">Username</label>
                <input type="text" id="inputEditUsername" class="modal-input" value="${curName}" placeholder="Enter display username">
            </div>
            <button class="modal-btn" id="btnSaveUserProfile" style="margin-top: 16px;">Save Profile</button>
        `;

        let pendingAvatar = curAvatar;

        async function pickAvatar() {
            const res = await ipcRenderer.invoke('fokk-pick-avatar');
            if (res) {
                pendingAvatar = res;
                document.getElementById('modalAvatarPreview').src = res;
            }
        }

        document.getElementById('btnModalPickAvatar').onclick = pickAvatar;
        document.getElementById('modalAvatarPreviewWrap').onclick = pickAvatar;

        document.getElementById('btnSaveUserProfile').onclick = () => {
            const newName = (document.getElementById('inputEditUsername').value || '').trim() || 'Shadow Falcon';
            localStorage.setItem('fokk_user_name', newName);
            if (pendingAvatar) localStorage.setItem('fokk_user_avatar', pendingAvatar);
            loadUserProfile();
            featureHubModal.classList.add('hidden');
            showToast('Profile updated successfully');
        };

    } else if (hubId === 'general') {
        featureModalTitle.textContent = 'General & Search Engines';
        featureModalBody.innerHTML = `
            <div class="modal-form-group">
                <label class="modal-form-label">Default Search Engine</label>
                <span class="modal-form-sub">Active search engine for omnibox and home page search</span>
                <select id="selDefaultEngine" class="modal-select">
                    <option value="google" ${currentEngine==='google'?'selected':''}>Google</option>
                    <option value="bing" ${currentEngine==='bing'?'selected':''}>Bing</option>
                    <option value="yahoo" ${currentEngine==='yahoo'?'selected':''}>Yahoo</option>
                    <option value="duckduckgo" ${currentEngine==='duckduckgo'?'selected':''}>DuckDuckGo</option>
                    <option value="ecosia" ${currentEngine==='ecosia'?'selected':''}>Ecosia</option>
                </select>
            </div>
            <div class="modal-form-group">
                <label class="modal-form-label">Home Page Address</label>
                <input type="text" id="inputHomeUrl" class="modal-input" value="${localStorage.getItem('fokk_custom_home') || 'fokk://newtab'}">
            </div>
            <div class="modal-toggle-row">
                <div class="modal-toggle-text">
                    <div class="modal-toggle-title">Hardware Acceleration</div>
                    <div class="modal-toggle-desc">GPU compositor rendering for smooth 60fps animations</div>
                </div>
                <input type="checkbox" checked disabled>
            </div>
            <button class="modal-btn" id="btnSaveGeneral" style="margin-top: 14px;">Save Settings</button>
        `;

        document.getElementById('btnSaveGeneral').onclick = () => {
            const chosen = document.getElementById('selDefaultEngine').value;
            setOmniboxEngine(chosen);
            const homeUrl = document.getElementById('inputHomeUrl').value;
            localStorage.setItem('fokk_custom_home', homeUrl);
            featureHubModal.classList.add('hidden');
            showToast('Search Settings Saved');
        };

    } else if (hubId === 'shield') {
        featureModalTitle.textContent = 'Fokk Shield & Ghost Stealth';
        let currentDoh = localStorage.getItem('fokk_doh_provider') || 'adguard';
        let whitelist = JSON.parse(localStorage.getItem('fokk_shield_whitelist') || '[]');
        let blacklist = JSON.parse(localStorage.getItem('fokk_shield_blacklist') || '[]');

        function renderShieldBody() {
            featureModalBody.innerHTML = `
                <div class="modal-toggle-row">
                    <div class="modal-toggle-text">
                        <div class="modal-toggle-title">Fokk Network Shield</div>
                        <div class="modal-toggle-desc">40,000+ active curated network block rules and cosmetic defusers</div>
                    </div>
                    <input type="checkbox" id="chkShieldEngine" checked>
                </div>
                <div class="modal-toggle-row">
                    <div class="modal-toggle-text">
                        <div class="modal-toggle-title">Canvas Cloaking & Stealth</div>
                        <div class="modal-toggle-desc">Injects noise on HTML5 canvas readouts to prevent cross-site fingerprinting</div>
                    </div>
                    <input type="checkbox" id="chkCanvasCloak" checked>
                </div>
                <div class="modal-form-group" style="margin-top: 16px;">
                    <label class="modal-form-label">DNS-over-HTTPS (DoH)</label>
                    <span class="modal-form-sub">Encrypted DNS resolution bypassing ISP tracking</span>
                    <select id="selDoH" class="modal-select">
                        <option value="adguard" ${currentDoh==='adguard'?'selected':''}>AdGuard (Default — 94.140.14.14 Zero Ads & Trackers)</option>
                        <option value="nextdns" ${currentDoh==='nextdns'?'selected':''}>NextDNS (Ultra-Fast Threat Intelligence)</option>
                        <option value="controld" ${currentDoh==='controld'?'selected':''}>Control D (Malware & Ad Blocker)</option>
                        <option value="mullvad" ${currentDoh==='mullvad'?'selected':''}>Mullvad (Strict No-Logs WireGuard Privacy)</option>
                        <option value="cloudflare" ${currentDoh==='cloudflare'?'selected':''}>Cloudflare (1.1.1.1 — Fast & Private)</option>
                        <option value="quad9" ${currentDoh==='quad9'?'selected':''}>Quad9 (9.9.9.9 — Threat Protection)</option>
                        <option value="google" ${currentDoh==='google'?'selected':''}>Google Public DNS (8.8.8.8)</option>
                        <option value="off" ${currentDoh==='off'?'selected':''}>System Default DNS</option>
                    </select>
                </div>
                <div class="modal-form-group" style="margin-top: 16px;">
                    <label class="modal-form-label">Whitelisted Domains (${whitelist.length})</label>
                    <span class="modal-form-sub">Domains where adblocking and defusers are disabled</span>
                    <div style="display: flex; gap: 8px; margin-top: 6px;">
                        <input type="text" id="inputWhitelist" class="modal-input" placeholder="e.g. news.ycombinator.com" style="flex: 1;">
                        <button class="modal-btn secondary" id="btnAddWhitelist" style="padding: 0 14px;">Add</button>
                    </div>
                    <div id="whitelistTags" style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; max-height: 80px; overflow-y: auto;">
                        ${whitelist.map(d => `<span class="domain-tag" style="background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12); padding: 3px 8px; border-radius: 4px; font-size: 11px; color: #FFF; display: flex; align-items: center; gap: 6px;">${d} <button class="btn-remove-wl" data-domain="${d}" style="background: none; border: none; color: #FF5252; cursor: pointer; font-size: 13px; padding: 0;">&times;</button></span>`).join('')}
                    </div>
                </div>
                <div class="modal-form-group" style="margin-top: 16px;">
                    <label class="modal-form-label">Custom Blocked Domains (${blacklist.length})</label>
                    <span class="modal-form-sub">Custom tracking or ad hostnames to reject</span>
                    <div style="display: flex; gap: 8px; margin-top: 6px;">
                        <input type="text" id="inputBlacklist" class="modal-input" placeholder="e.g. telemetry.example.com" style="flex: 1;">
                        <button class="modal-btn secondary" id="btnAddBlacklist" style="padding: 0 14px;">Block</button>
                    </div>
                    <div id="blacklistTags" style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; max-height: 80px; overflow-y: auto;">
                        ${blacklist.map(d => `<span class="domain-tag" style="background: rgba(255,82,82,0.1); border: 1px solid rgba(255,82,82,0.25); padding: 3px 8px; border-radius: 4px; font-size: 11px; color: #FF8A80; display: flex; align-items: center; gap: 6px;">${d} <button class="btn-remove-bl" data-domain="${d}" style="background: none; border: none; color: #FF5252; cursor: pointer; font-size: 13px; padding: 0;">&times;</button></span>`).join('')}
                    </div>
                </div>
                <button class="modal-btn" id="btnSaveShield" style="margin-top: 16px;">Apply Shield Settings</button>
            `;

            document.getElementById('btnSaveShield').onclick = () => {
                const doh = document.getElementById('selDoH').value;
                currentDoh = doh;
                localStorage.setItem('fokk_doh_provider', doh);
                ipcRenderer.send('fokk-set-doh', doh);
                ipcRenderer.send('fokk-sync-whitelist', whitelist);
                ipcRenderer.send('fokk-sync-blacklist', blacklist);
                featureHubModal.classList.add('hidden');
                showToast('Shield Settings Applied');
            };

            document.getElementById('btnAddWhitelist').onclick = () => {
                const dom = document.getElementById('inputWhitelist').value.trim().toLowerCase();
                if (dom && !whitelist.includes(dom)) {
                    whitelist.push(dom);
                    localStorage.setItem('fokk_shield_whitelist', JSON.stringify(whitelist));
                    ipcRenderer.send('fokk-sync-whitelist', whitelist);
                    renderShieldBody();
                    showToast(`Whitelisted: ${dom}`);
                }
            };

            document.getElementById('btnAddBlacklist').onclick = () => {
                const dom = document.getElementById('inputBlacklist').value.trim().toLowerCase();
                if (dom && !blacklist.includes(dom)) {
                    blacklist.push(dom);
                    localStorage.setItem('fokk_shield_blacklist', JSON.stringify(blacklist));
                    ipcRenderer.send('fokk-sync-blacklist', blacklist);
                    renderShieldBody();
                    showToast(`Blocked domain: ${dom}`);
                }
            };

            featureModalBody.querySelectorAll('.btn-remove-wl').forEach(btn => {
                btn.onclick = (e) => {
                    e.stopPropagation();
                    const d = btn.getAttribute('data-domain');
                    whitelist = whitelist.filter(x => x !== d);
                    localStorage.setItem('fokk_shield_whitelist', JSON.stringify(whitelist));
                    ipcRenderer.send('fokk-sync-whitelist', whitelist);
                    renderShieldBody();
                    showToast(`Removed from whitelist: ${d}`);
                };
            });

            featureModalBody.querySelectorAll('.btn-remove-bl').forEach(btn => {
                btn.onclick = (e) => {
                    e.stopPropagation();
                    const d = btn.getAttribute('data-domain');
                    blacklist = blacklist.filter(x => x !== d);
                    localStorage.setItem('fokk_shield_blacklist', JSON.stringify(blacklist));
                    ipcRenderer.send('fokk-sync-blacklist', blacklist);
                    renderShieldBody();
                    showToast(`Removed from blacklist: ${d}`);
                };
            });
        }

        renderShieldBody();

    } else if (hubId === 'media') {
        featureModalTitle.textContent = 'Fokk Media Engine & Stream Vault';
        featureModalBody.innerHTML = `
            <div class="modal-form-group">
                <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                    <label class="modal-form-label" style="margin:0;">Offline Stream Vault &amp; PiP</label>
                    <span style="background: rgba(245,158,11,0.15); color: #F59E0B; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px;">MEDIA ENGINE</span>
                </div>
                <span class="modal-form-sub">Detach video on active tab into floating window or save to stream vault</span>
                <div style="display: flex; gap: 8px; margin-top: 8px;">
                    <button class="modal-btn" id="btnPopPiP" style="flex: 1;">Pop Active Video to PiP</button>
                    <button class="modal-btn secondary" id="btnSniffMedia" style="flex: 1;">Sniff &amp; Save Stream</button>
                </div>
            </div>

            <!-- In-Browser WebTorrent Streamer -->
            <div class="modal-form-group" style="margin-top: 16px; padding-top: 14px; border-top: 1px solid rgba(255,255,255,0.08);">
                <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                    <label class="modal-form-label" style="margin:0;">WebTorrent P2P Streamer</label>
                    <span style="background: rgba(124,58,237,0.15); color: #A78BFA; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px;">P2P WEBRTC</span>
                </div>
                <p style="font-size: 11.5px; line-height: 1.45; color: var(--text-secondary); margin-bottom: 10px;">Stream full HD/4K video directly in-browser via WebRTC peers without waiting for file download.</p>
                <div style="display: flex; gap: 8px;">
                    <input type="text" id="inputDesktopMagnet" placeholder="Paste magnet:?xt=urn:btih:... or torrent URL" style="flex: 1; background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12); border-radius: 6px; padding: 6px 10px; color: #FFF; font-size: 12px;">
                    <button class="modal-btn" id="btnLaunchWebTorrent" style="font-size: 11.5px; padding: 6px 12px; background: #7C3AED;">Stream</button>
                </div>
            </div>

            <div class="modal-toggle-row" style="margin-top: 12px;">
                <div class="modal-toggle-text">
                    <div class="modal-toggle-title">Background Audio Decoupler</div>
                    <div class="modal-toggle-desc">Continue playing media when navigating between tabs or minimizing</div>
                </div>
                <input type="checkbox" checked disabled>
            </div>
            <div class="modal-toggle-row">
                <div class="modal-toggle-text">
                    <div class="modal-toggle-title">Block Video Autoplay</div>
                    <div class="modal-toggle-desc">Prevent websites from playing audio-enabled videos automatically</div>
                </div>
                <input type="checkbox" checked>
            </div>
        `;

        document.getElementById('btnPopPiP').onclick = () => {
            const active = getActiveWebview();
            if (active) {
                active.executeJavaScript(`
                    const v = document.querySelector('video');
                    if (v && document.pictureInPictureEnabled) {
                        v.requestPictureInPicture().catch(e => console.log(e));
                    }
                `);
                showToast('Picture-in-Picture Triggered');
            }
            featureHubModal.classList.add('hidden');
        };

        const btnSniff = document.getElementById('btnSniffMedia');
        if (btnSniff) {
            btnSniff.onclick = async () => {
                const active = getActiveWebview();
                if (active) {
                    try {
                        const mediaSrc = await active.executeJavaScript(`
                            (function() {
                                const v = document.querySelector('video, audio');
                                return v ? (v.currentSrc || v.src || '') : '';
                            })()
                        `);
                        if (mediaSrc) {
                            const vault = JSON.parse(localStorage.getItem('fokk_media_vault') || '[]');
                            vault.unshift({
                                url: mediaSrc,
                                title: document.title || 'Saved Stream',
                                timestamp: Date.now()
                            });
                            localStorage.setItem('fokk_media_vault', JSON.stringify(vault));
                            showToast('Stream saved to Offline Media Vault!');
                        } else {
                            showToast('No active video or audio element detected on this tab');
                        }
                    } catch (e) {
                        showToast('Unable to inspect media: ' + e.message);
                    }
                }
                featureHubModal.classList.add('hidden');
            };
        }

        const btnTorrent = document.getElementById('btnLaunchWebTorrent');
        if (btnTorrent) {
            btnTorrent.onclick = () => {
                const magnet = (document.getElementById('inputDesktopMagnet')?.value || '').trim();
                if (magnet) {
                    featureHubModal.classList.add('hidden');
                    createTab(uiPageUrl('fokk_webtorrent.html') + '#' + encodeURIComponent(magnet));
                } else {
                    showToast('Please paste a magnet:? URL first');
                }
            };
        }

    } else if (hubId === 'privacy-policy') {
        featureHubModal.classList.add('hidden');
        createTab(uiPageUrl('fokk_privacy.html'));
        return;

    } else if (hubId === 'privacy') {
        featureModalTitle.textContent = 'Fokk Sovereign Vault & Privacy';
        featureModalBody.innerHTML = `
            <!-- Sovereign Vault Password Generator Tool -->
            <div class="modal-form-group" style="margin-bottom: 18px;">
                <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                    <label class="modal-form-label" style="margin:0;">Sovereign Password Generator</label>
                    <span style="background: rgba(16,185,129,0.15); color: #10B981; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px;">HIGH ENTROPY</span>
                </div>
                <div style="display: flex; gap: 8px;">
                    <input type="text" id="generatedPasswordBox" readonly value="" placeholder="Tap Generate for secure password" style="flex: 1; background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12); border-radius: 6px; padding: 6px 10px; color: #34D399; font-family: monospace; font-size: 13px; font-weight: bold;">
                    <button class="modal-btn" id="btnGenPassword" style="font-size: 11.5px; padding: 6px 10px; background: #0E7490;">Generate</button>
                    <button class="modal-btn secondary" id="btnCopyGenPassword" style="font-size: 11.5px; padding: 6px 10px;">Copy</button>
                </div>
            </div>

            <div class="modal-form-group">
                <label class="modal-form-label">Selective Data Purge</label>
                <div style="display: flex; flex-direction: column; gap: 8px; margin-top: 10px;">
                    <label style="display: flex; gap: 8px; font-size: 13px; color: #FFF;"><input type="checkbox" id="cHistory" checked> Browsing History & Favicons</label>
                    <label style="display: flex; gap: 8px; font-size: 13px; color: #FFF;"><input type="checkbox" id="cCookies" checked> Cookies & Site Permissions</label>
                    <label style="display: flex; gap: 8px; font-size: 13px; color: #FFF;"><input type="checkbox" id="cCache" checked> Cached Images & Files</label>
                    <label style="display: flex; gap: 8px; font-size: 13px; color: #FFF;"><input type="checkbox" id="cStorage" checked> LocalStorage & IndexedDB</label>
                </div>
            </div>
            <button class="modal-btn danger" id="btnPurgeNow" style="margin-top: 16px;">Purge Selected Data Now</button>

            <!-- AES-256 Encrypted Offline Vault Backup (Pro Feature) -->
            <div class="modal-form-group" style="margin-top: 22px; padding-top: 16px; border-top: 1px solid rgba(255,255,255,0.08);">
                <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px;">
                    <label class="modal-form-label" style="margin:0;">AES-256 Sovereign Vault Backup</label>
                    <span style="background: rgba(0,229,255,0.15); color: #00E5FF; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px;">ZERO-KNOWLEDGE</span>
                </div>
                <p style="font-size: 11.5px; line-height: 1.45; color: var(--text-secondary); margin-bottom: 12px;">Export or restore an encrypted (.fokkvault) package of your credentials, 2FA tokens, bookmarks, and settings with zero cloud dependency.</p>
                <div style="display: flex; gap: 8px;">
                    <button class="modal-btn" id="btnExportVault" style="flex: 1; font-size: 11.5px; padding: 6px 10px;">Export .fokkvault</button>
                    <button class="modal-btn secondary" id="btnImportVaultTrigger" style="flex: 1; font-size: 11.5px; padding: 6px 10px;">Import .fokkvault</button>
                    <input type="file" id="vaultFileInput" accept=".fokkvault,.json" style="display: none;">
                </div>
            </div>

            <div style="margin-top: 16px; padding-top: 14px; border-top: 1px solid rgba(255,255,255,0.08); display: flex; justify-content: space-between; align-items: center;">
                <span style="font-size: 11.5px; color: var(--text-secondary);">Looking for our legal policy &amp; cautions?</span>
                <button class="modal-btn secondary" id="btnOpenPrivacyPolicyPage" style="font-size: 11px; padding: 4px 10px;">Read Privacy Policy</button>
            </div>
        `;

        function genPassword(len = 16) {
            const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*()-_=+';
            const arr = new Uint8Array(len);
            window.crypto.getRandomValues(arr);
            return Array.from(arr).map(x => chars[x % chars.length]).join('');
        }

        const btnGen = document.getElementById('btnGenPassword');
        const passBox = document.getElementById('generatedPasswordBox');
        const btnCopyGen = document.getElementById('btnCopyGenPassword');
        if (btnGen && passBox) {
            passBox.value = genPassword(16);
            btnGen.onclick = () => {
                passBox.value = genPassword(16);
            };
        }
        if (btnCopyGen && passBox) {
            btnCopyGen.onclick = () => {
                if (passBox.value) {
                    navigator.clipboard.writeText(passBox.value);
                    showToast('Strong password copied to clipboard!');
                }
            };
        }

        const btnPrivacyDoc = document.getElementById('btnOpenPrivacyPolicyPage');
        if (btnPrivacyDoc) {
            btnPrivacyDoc.onclick = () => {
                featureHubModal.classList.add('hidden');
                createTab(uiPageUrl('fokk_privacy.html'));
            };
        }

        const btnExport = document.getElementById('btnExportVault');
        if (btnExport) {
            btnExport.onclick = async () => {
                const pass = prompt('Enter a password to encrypt your .fokkvault backup:');
                if (!pass) return;
                try {
                    await exportEncryptedVault(pass);
                    showToast('Encrypted vault exported successfully!');
                } catch (e) {
                    showToast('Vault export failed: ' + e.message);
                }
            };
        }

        const btnImportTrigger = document.getElementById('btnImportVaultTrigger');
        const vaultFileInput = document.getElementById('vaultFileInput');
        if (btnImportTrigger && vaultFileInput) {
            btnImportTrigger.onclick = () => vaultFileInput.click();
            vaultFileInput.onchange = async (e) => {
                const file = e.target.files[0];
                if (!file) return;
                const pass = prompt('Enter password to decrypt ' + file.name + ':');
                if (!pass) return;
                try {
                    const text = await file.text();
                    await importEncryptedVault(text, pass);
                    showToast('Encrypted vault restored successfully!');
                    featureHubModal.classList.add('hidden');
                } catch (err) {
                    alert('Decryption failed: incorrect password or corrupted file.');
                }
            };
        }

        document.getElementById('btnPurgeNow').onclick = async () => {
            const storages = [];
            if (document.getElementById('cCookies').checked) storages.push('cookies');
            if (document.getElementById('cCache').checked) storages.push('cache');
            if (document.getElementById('cStorage').checked) storages.push('localstorage', 'indexdb');

            if (document.getElementById('cHistory').checked) {
                localStorage.removeItem('fokk_browsing_history');
            }

            await ipcRenderer.invoke('fokk-clear-data', { storages });
            featureHubModal.classList.add('hidden');
            showToast('Browsing data cleared successfully');
        };

    } else if (hubId === 'scripts') {
        featureModalTitle.textContent = 'Script & Style Studio (Per-Site)';
        const activeWebview = getActiveWebview();
        let currentDomain = 'example.com';
        try {
            if (activeWebview && activeWebview.getURL) {
                const u = new URL(activeWebview.getURL());
                if (u.hostname) currentDomain = u.hostname;
            }
        } catch (_) {}

        let domainScripts = {};
        try { domainScripts = JSON.parse(localStorage.getItem('fokk_domain_scripts') || '{}'); } catch (_) {}
        const existing = domainScripts[currentDomain] || { css: '', js: '', enabled: true };

        featureModalBody.innerHTML = `
            <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px;">
                <span style="font-size: 12px; color: var(--text-secondary);">Target Site: <strong style="color: #00E5FF;">${currentDomain}</strong></span>
                <span style="background: rgba(0,229,255,0.12); color: #00E5FF; font-size: 10px; font-weight: 800; padding: 2px 7px; border-radius: 4px;">PRO STUDIO</span>
            </div>
            <div class="modal-form-group">
                <label class="modal-form-label">Custom CSS (Auto-injected on ${currentDomain})</label>
                <textarea id="txtCustomCSS" class="modal-textarea" rows="3" placeholder="/* Custom CSS rules */">${existing.css || ''}</textarea>
            </div>
            <div class="modal-form-group" style="margin-top: 10px;">
                <label class="modal-form-label">Custom JavaScript (Evaluated on ${currentDomain})</label>
                <textarea id="txtCustomJS" class="modal-textarea" rows="3" placeholder="// Custom JavaScript logic">${existing.js || ''}</textarea>
            </div>
            <div style="display: flex; align-items: center; justify-content: space-between; margin-top: 14px;">
                <label style="display: flex; align-items: center; gap: 6px; font-size: 12px; color: #FFF; cursor: pointer;">
                    <input type="checkbox" id="chkAutoInject" ${existing.enabled !== false ? 'checked' : ''}> Persistent auto-inject
                </label>
                <div style="display: flex; gap: 8px;">
                    <button class="modal-btn secondary" id="btnTestInject">Run Once</button>
                    <button class="modal-btn" id="btnSaveScript">Save for ${currentDomain}</button>
                </div>
            </div>
        `;

        document.getElementById('btnTestInject').onclick = () => {
            const css = document.getElementById('txtCustomCSS').value;
            const js = document.getElementById('txtCustomJS').value;
            const active = getActiveWebview();
            if (active) {
                if (css) active.insertCSS(css);
                if (js) active.executeJavaScript(js);
                showToast('Styles & Scripts executed on active page');
            }
        };

        document.getElementById('btnSaveScript').onclick = () => {
            const css = document.getElementById('txtCustomCSS').value;
            const js = document.getElementById('txtCustomJS').value;
            const enabled = document.getElementById('chkAutoInject').checked;
            domainScripts[currentDomain] = { css, js, enabled };
            localStorage.setItem('fokk_domain_scripts', JSON.stringify(domainScripts));
            const active = getActiveWebview();
            if (active) {
                if (css) active.insertCSS(css);
                if (js) active.executeJavaScript(js);
            }
            featureHubModal.classList.add('hidden');
            showToast(`Persistent scripts saved for ${currentDomain}`);
        };

    } else if (hubId === 'visuals') {
        featureModalTitle.textContent = 'Visuals & 4K Sailboat Studio';
        const currentWp = localStorage.getItem('fokk_wallpaper_id') || 'sailboat';

        let html = `
            <div class="modal-form-group">
                <label class="modal-form-label">Pre-installed 4K Sailboat Wallpapers</label>
                <span class="modal-form-sub">Instant offline nautical backgrounds with zero network delay</span>
                <div style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; margin-top: 10px;">
        `;

        PREINSTALLED_SAILBOATS.forEach(boat => {
            const isSel = boat.id === currentWp;
            html += `
                <div class="wp-thumb-card" data-id="${boat.id}" data-file="${boat.file}" style="background-image: url('${boat.file}'); height: 96px; border-radius: 8px; background-size: cover; background-position: center; border: 2px solid ${isSel ? 'var(--fokk-cyan)' : 'transparent'}; cursor: pointer; position: relative; display: flex; align-items: flex-end; padding: 6px;">
                    <span style="background: rgba(0,0,0,0.65); padding: 2px 6px; border-radius: 4px; font-size: 10.5px; color: #FFF; font-weight: 600;">${boat.name}</span>
                </div>
            `;
        });

        html += `
                </div>
            </div>
            <button class="modal-btn secondary" id="btnUploadCustomWp" style="width: 100%; margin-top: 12px;">Upload Custom Image from Computer</button>
        `;

        featureModalBody.innerHTML = html;

        featureModalBody.querySelectorAll('.wp-thumb-card').forEach(card => {
            card.onclick = () => {
                const id = card.getAttribute('data-id');
                const file = card.getAttribute('data-file');
                try {
                    localStorage.setItem('fokk_wallpaper_id', id);
                    localStorage.removeItem('fokk_custom_wallpaper');
                } catch (_) {}

                // Notify all active start pages to update instantly and persist in webview session
                tabs.forEach(t => {
                    t.webview.executeJavaScript(`
                        try {
                            localStorage.setItem('fokk_wallpaper_id', '${id}');
                            localStorage.removeItem('fokk_custom_wallpaper');
                        } catch (_) {}
                        if (typeof window.setWallpaper === 'function') {
                            window.setWallpaper({ id: '${id}', url: '${file}' });
                        } else {
                            const bg = document.getElementById('wallpaperBg');
                            if (bg) bg.style.backgroundImage = 'url("${file}")';
                        }
                    `).catch(() => {});
                });

                featureHubModal.classList.add('hidden');
                showToast(`Wallpaper applied: ${card.querySelector('span').textContent}`);
            };
        });

        document.getElementById('btnUploadCustomWp').onclick = async () => {
            const dataUrl = await ipcRenderer.invoke('fokk-pick-wallpaper');
            if (dataUrl) {
                try {
                    localStorage.setItem('fokk_custom_wallpaper', dataUrl);
                    localStorage.removeItem('fokk_wallpaper_id');
                } catch (_) {}

                tabs.forEach(t => {
                    t.webview.executeJavaScript(`
                        try {
                            localStorage.setItem('fokk_custom_wallpaper', ${JSON.stringify(dataUrl)});
                            localStorage.removeItem('fokk_wallpaper_id');
                        } catch (_) {}
                        if (typeof window.setWallpaper === 'function') {
                            window.setWallpaper(${JSON.stringify(dataUrl)});
                        } else {
                            const bg = document.getElementById('wallpaperBg');
                            if (bg) bg.style.backgroundImage = 'url("' + ${JSON.stringify(dataUrl)} + '")';
                        }
                    `).catch(() => {});
                });
                featureHubModal.classList.add('hidden');
                showToast('Custom Wallpaper uploaded and applied');
            }
        };

    } else if (hubId === 'fundraising') {
        featureHubModal.classList.add('hidden');
        createTab(uiPageUrl('fokk_contributing.html'));
        return;

    } else if (hubId === 'license') {
        featureHubModal.classList.add('hidden');
        createTab(uiPageUrl('fokk_license.html'));
        return;

    } else if (hubId === 'about') {
        featureHubModal.classList.add('hidden');
        createTab(uiPageUrl('fokk_about.html'));
        return;
    }

    featureHubModal.classList.remove('hidden');
}

if (btnCloseFeatureModal) {
    btnCloseFeatureModal.onclick = () => featureHubModal.classList.add('hidden');
}
if (featureHubModal) {
    featureHubModal.onclick = (e) => {
        if (e.target === featureHubModal) featureHubModal.classList.add('hidden');
    };
}

// 6. Keyboard Shortcuts
window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        if (commandHudModal && !commandHudModal.classList.contains('hidden')) {
            closeCommandHud();
            return;
        }
    }

    if (e.ctrlKey || e.metaKey) {
        if (e.key === 'k' || e.key === 'K') {
            e.preventDefault();
            if (commandHudModal && !commandHudModal.classList.contains('hidden')) {
                closeCommandHud();
            } else {
                openCommandHud();
            }
        } else if ((e.shiftKey && (e.key === 'd' || e.key === 'D')) || e.key === '\\') {
            e.preventDefault();
            toggleSplitView();
        } else if (e.shiftKey && (e.key === 'p' || e.key === 'P')) {
            e.preventDefault();
            createTab(START_PAGE_URL, { isPrivate: true });
        } else if (e.key === 'm' || e.key === 'M') {
            e.preventDefault();
            const active = getActiveWebview();
            if (active && typeof active.isAudioMuted === 'function') {
                const muted = active.isAudioMuted();
                active.setAudioMuted(!muted);
                showToast(!muted ? 'Audio Muted' : 'Audio Unmuted');
            }
        } else if (e.key === 't' || e.key === 'T') {
            e.preventDefault();
            createTab(START_PAGE_URL);
        } else if (e.key === 'w' || e.key === 'W') {
            e.preventDefault();
            if (activeTabId) closeTab(activeTabId);
        } else if (e.key === 'r' || e.key === 'R') {
            e.preventDefault();
            btnReload.click();
        } else if (e.key === 'l' || e.key === 'L') {
            e.preventDefault();
            urlInput.focus();
            urlInput.select();
        } else if (e.key === 'd' || e.key === 'D') {
            e.preventDefault();
            if (btnBookmarkOmni) btnBookmarkOmni.click();
        } else if (e.key === '=' || e.key === '+') {
            e.preventDefault();
            if (btnZoomIn) btnZoomIn.click();
        } else if (e.key === '-') {
            e.preventDefault();
            if (btnZoomOut) btnZoomOut.click();
        }
    }
});

// Real-time Targeted Block Event Handler (deduplicated per tab)
ipcRenderer.on('fokk-blocked-item', (event, data) => {
    if (!data || !data.url) return;
    let targetTab = null;
    if (data.webContentsId) {
        targetTab = tabs.find(t => {
            try {
                return t.webview && typeof t.webview.getWebContentsId === 'function' && t.webview.getWebContentsId() === data.webContentsId;
            } catch (_) { return false; }
        });
    }
    if (!targetTab) {
        targetTab = tabs.find(t => t.id === activeTabId);
    }
    if (!targetTab) return;

    if (!targetTab.blockedUrls) targetTab.blockedUrls = new Set();

    let key = data.url;
    try {
        const u = new URL(data.url);
        key = u.origin + u.pathname;
    } catch (_) {}

    if (!targetTab.blockedUrls.has(key)) {
        targetTab.blockedUrls.add(key);
        targetTab.blockedCount = targetTab.blockedUrls.size;
        if (targetTab.id === activeTabId && shieldCountText) {
            const currentUrl = (typeof targetTab.webview.getURL === 'function' ? targetTab.webview.getURL() : '') || '';
            shieldCountText.textContent = currentUrl.startsWith('http') ? String(targetTab.blockedCount) : '0';
        }
    }
});

// Real-time Global AdBlock Stats from Electron Main Process
ipcRenderer.on('fokk-stats-updated', (event, stats) => {
    const active = tabs.find(t => t.id === activeTabId);
    if (active && active.webview) {
        const u = (typeof active.webview.getURL === 'function' ? active.webview.getURL() : '') || '';
        if (!u.startsWith('http')) {
            active.blockedCount = 0;
            if (shieldCountText) shieldCountText.textContent = '0';
        }
    }
});

// ==========================================================================
// Browser-session privacy routing UI controller
// ==========================================================================
const btnVpnToggle = document.getElementById('btnVpnToggle');
const vpnStatusDot = document.getElementById('vpnStatusDot');
const vpnPopover = document.getElementById('vpnPopover');
const vpnStatusPill = document.getElementById('vpnStatusPill');
const vpnRadarRing = document.getElementById('vpnRadarRing');
const btnVpnPower = document.getElementById('btnVpnPower');
const vpnPowerLabel = document.getElementById('vpnPowerLabel');
const vpnPowerSub = document.getElementById('vpnPowerSub');
const vpnMetricIp = document.getElementById('vpnMetricIp');
const vpnMetricLocation = document.getElementById('vpnMetricLocation');
const vpnMetricProtocol = document.getElementById('vpnMetricProtocol');
const vpnMetricPing = document.getElementById('vpnMetricPing');
const vpnProtocolPicker = document.getElementById('vpnProtocolPicker');
const vpnCustomConfigWrap = document.getElementById('vpnCustomConfigWrap');
const vpnCustomInput = document.getElementById('vpnCustomInput');
const btnSaveCustomVpn = document.getElementById('btnSaveCustomVpn');
const vpnKillSwitchCheck = document.getElementById('vpnKillSwitchCheck');
const btnVpnVerifyExit = document.getElementById('btnVpnVerifyExit');
let verifiedExitIp = null;
let browserExitDiffersFromDirect = false;
let verifiedExitRouteKey = null;

function getVpnRouteKey(status) {
    if (!status) return '';
    return `${status.state || ''}|${status.activeMode || ''}|${status.customConfig || ''}|${status.connectedAt || ''}|${Boolean(status.killSwitch)}`;
}

const meshMainView = document.getElementById('meshMainView');
const meshLocationView = document.getElementById('meshLocationView');
const btnMeshClose = document.getElementById('btnMeshClose');
const btnMeshLocationBack = document.getElementById('btnMeshLocationBack');
const cardMeshLocationSelector = document.getElementById('cardMeshLocationSelector');
const meshSelectedLocBadge = document.getElementById('meshSelectedLocBadge');
const textMeshSelectedLocation = document.getElementById('textMeshSelectedLocation');
const textMeshLocationSub = document.getElementById('textMeshLocationSub');
const textMeshProtocolValue = document.getElementById('textMeshProtocolValue');
const btnMeshProStart = document.getElementById('btnMeshProStart');

const MESH_CHECK_SVG = `<svg class="mesh-loc-check" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>`;
const MESH_GLOBE_SVG = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#38BDF8" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/><path d="M2 12h20"/></svg>`;

function showMeshView(view) {
    const isLoc = view === 'locations';
    if (meshMainView) meshMainView.classList.toggle('hidden', isLoc);
    if (meshLocationView) meshLocationView.classList.toggle('hidden', !isLoc);
}

function renderProtocolPicker(locations, activeMode) {
    if (!vpnProtocolPicker || !Array.isArray(locations)) return;

    const cloak = locations.find(l => l.id === 'smart_cloak');
    const veilRoutes = locations.filter(l => ['veil_auto', 'veil_route_1', 'veil_route_2', 'veil_route_3'].includes(l.id));
    const sovereignRoutes = locations.filter(l => l.id === 'custom');

    const makeRow = (loc, pillText, isFree) => {
        const isActive = loc.id === activeMode;
        const iconContent = loc.countryCode
            ? `<span>${loc.countryCode}</span>`
            : (loc.iconSvg || MESH_GLOBE_SVG);
        return `
            <button type="button" class="mesh-loc-row ${isActive ? 'active' : ''}" data-mode="${loc.id}">
                <div class="mesh-loc-row-icon">${iconContent}</div>
                <div class="mesh-loc-row-body">
                    <div class="mesh-loc-row-title-line">
                        <span class="mesh-loc-row-title">${loc.name}</span>
                        ${pillText ? `<span class="mesh-loc-row-pill ${isFree ? 'free' : ''}">${pillText}</span>` : ''}
                    </div>
                    <div class="mesh-loc-row-sub">${loc.description || loc.protocol || ''}</div>
                </div>
                ${MESH_CHECK_SVG}
            </button>
        `;
    };

    let html = '';
    if (cloak) {
        html += `<div class="mesh-loc-section-label">Free protection</div>`;
        html += makeRow(cloak, 'FREE', true);
    }

    if (veilRoutes.length > 0) {
        html += `<div class="mesh-loc-section-label">Fokk Veil Pro routes</div>`;
        html += veilRoutes.map(route => makeRow(route, 'PRO', false)).join('');
    }

    if (sovereignRoutes.length > 0) {
        html += `<div class="mesh-loc-section-label">Your private infrastructure</div>`;
        html += sovereignRoutes.map(route => makeRow(route, 'PRO', false)).join('');
    }

    vpnProtocolPicker.innerHTML = html;

    vpnProtocolPicker.querySelectorAll('.mesh-loc-row').forEach(row => {
        row.addEventListener('click', async () => {
            const modeId = row.getAttribute('data-mode');
            if (!modeId) return;

            vpnProtocolPicker.querySelectorAll('.mesh-loc-row').forEach(r => r.classList.remove('active'));
            row.classList.add('active');

            const isCustom = modeId === 'custom';
            if (vpnCustomConfigWrap) {
                vpnCustomConfigWrap.classList.toggle('hidden', !isCustom);
                if (isCustom && vpnCustomInput) {
                    setTimeout(() => vpnCustomInput.focus(), 60);
                }
            }

            try {
                await ipcRenderer.invoke('fokk-vpn-set-mode', modeId);
                const updated = ipcRenderer.sendSync('fokk-vpn-get-status');
                if (updated) updateVpnUI(updated);
                if (!isCustom) {
                    showMeshView('main');
                }
            } catch (err) {
                row.classList.remove('active');
                const current = ipcRenderer.sendSync('fokk-vpn-get-status');
                if (current) updateVpnUI(current);
                if (vpnCustomConfigWrap) vpnCustomConfigWrap.classList.add('hidden');
                showToast(err?.message || 'That Veil route is unavailable.');
            }
        });
    });
}

function updateVpnUI(status) {
    if (!status) return;

    const state = status.state || 'disconnected';
    const isConn = state === 'connected';
    const isConnecting = state === 'connecting';
    const isErr = state === 'error';
    const masksIp = /^veil_/.test(status.activeMode || '') || status.activeMode === 'custom' || status.activeMode === 'home_base';
    const ipMaskVerified = masksIp && browserExitDiffersFromDirect && verifiedExitRouteKey === getVpnRouteKey(status);
    if (!isConn || (verifiedExitRouteKey && verifiedExitRouteKey !== getVpnRouteKey(status))) {
        verifiedExitIp = null;
        browserExitDiffersFromDirect = false;
        verifiedExitRouteKey = null;
    }

    // 1. Toolbar Status Dot & Active State
    if (vpnStatusDot) {
        vpnStatusDot.className = 'vpn-status-dot ' + state;
    }
    if (btnVpnToggle) {
        btnVpnToggle.classList.toggle('active', isConn || (vpnPopover && !vpnPopover.classList.contains('hidden')));
        btnVpnToggle.title = isConn
            ? `Fokk Veil: Protected (${status.virtualCountry || 'Optimal'}${status.ping ? ` · ${status.ping} ms` : ''})`
            : isConnecting ? 'Fokk Veil: Connecting...' : 'Fokk Veil — Private browser routing';
    }

    // 2. Popover Status Pill
    if (vpnStatusPill) {
        vpnStatusPill.className = 'vpn-status-pill ' + state;
        vpnStatusPill.textContent = isConn ? (masksIp ? (ipMaskVerified ? 'IP protected' : 'Verifying IP') : 'Privacy active') : isConnecting ? 'Connecting...' : isErr ? 'Unavailable' : 'Disconnected';
    }

    // 3. Power Button & Radar Ring (Keep mesh-* classes intact!)
    if (btnVpnPower) {
        btnVpnPower.className = 'vpn-power-btn mesh-power-btn ' + state;
    }
    if (vpnRadarRing) {
        vpnRadarRing.className = 'vpn-radar-ring mesh-radar-ring ' + state;
    }
    if (vpnPowerLabel) {
        if (isErr && status.errorMessage) {
            vpnPowerLabel.innerHTML = `<span style="color:#F87171;font-size:12px;display:block;line-height:1.35;">${status.errorMessage}</span>`;
        } else {
            vpnPowerLabel.textContent = isConn ? (masksIp ? (ipMaskVerified ? 'IP protected' : 'Verifying route...') : 'Privacy active') : isConnecting ? 'Connecting...' : 'Disconnected';
        }
    }
    if (vpnPowerSub) {
        vpnPowerSub.textContent = isConn
            ? (status.activeMeshNode ? `Your browsing is secured · ${status.virtualCountry}` : 'Your browsing is secured')
            : isConnecting
            ? 'Checking the healthiest private route...'
            : 'Your real IP is visible';
    }

    // 4. Opera-style Location Selector Card
    const loc = status.location || {};
    if (textMeshSelectedLocation) {
        textMeshSelectedLocation.textContent = loc.name || 'Optimal location';
    }
    if (textMeshLocationSub) {
        if (isConn && status.virtualCountry && status.virtualCountry !== 'Local Direct') {
            textMeshLocationSub.textContent = `${status.virtualCountry}${status.ping ? ` · ${status.ping} ms` : ''}`;
        } else {
            textMeshLocationSub.textContent = loc.description || 'Virtual location · Automatic';
        }
    }
    if (meshSelectedLocBadge) {
        if (loc.countryCode) {
            meshSelectedLocBadge.innerHTML = `<span>${loc.countryCode}</span>`;
        } else {
            meshSelectedLocBadge.innerHTML = loc.iconSvg || MESH_GLOBE_SVG;
        }
    }
    if (textMeshProtocolValue) {
        textMeshProtocolValue.textContent = loc.protocol || 'Auto (High-Speed Edge SOCKS5)';
    }

    const meshBadge = document.getElementById('vpnMeshNodeBadge');
    if (meshBadge && status.meshNodeCount) {
        meshBadge.textContent = `${status.meshNodeCount} Nodes`;
    }

    // 5. Telemetry Strip
    if (vpnMetricIp) {
        vpnMetricIp.textContent = verifiedExitIp || (isConn ? (status.virtualIp || 'Protected') : 'Direct');
        vpnMetricIp.className = 'metric-val mesh-tele-val ' + ((verifiedExitIp && browserExitDiffersFromDirect) || (isConn && status.activeMeshNode) ? 'masked' : isConn || isConnecting ? 'connecting' : 'unmasked');
    }
    if (vpnMetricLocation) vpnMetricLocation.textContent = status.virtualCountry || loc.region || 'Local Direct';
    if (vpnMetricProtocol) vpnMetricProtocol.textContent = loc.protocol || 'Fokk Veil';
    if (vpnMetricPing) vpnMetricPing.textContent = status.ping ? status.ping + ' ms' : '—';

    // 6. Active Location Selection in Picker
    if (vpnProtocolPicker && status.activeMode) {
        vpnProtocolPicker.querySelectorAll('.mesh-loc-row').forEach(row => {
            row.classList.toggle('active', row.getAttribute('data-mode') === status.activeMode);
        });
    }

    if (vpnCustomConfigWrap) {
        vpnCustomConfigWrap.classList.toggle('hidden', status.activeMode !== 'custom');
    }
    if (vpnCustomInput && status.customConfig && !vpnCustomInput.value) {
        vpnCustomInput.value = status.customConfig;
    }

    // 7. Kill Switch
    if (vpnKillSwitchCheck && typeof status.killSwitch === 'boolean') {
        vpnKillSwitchCheck.checked = status.killSwitch;
    }
}

function initVpnUI() {
    let initialStatus = null;
    let locations = [];
    try {
        initialStatus = ipcRenderer.sendSync('fokk-vpn-get-status');
        locations = ipcRenderer.sendSync('fokk-vpn-get-locations');
    } catch (_) {}

    if (Array.isArray(locations) && locations.length > 0) {
        renderProtocolPicker(locations, initialStatus ? initialStatus.activeMode : 'veil_auto');
    }

    if (initialStatus) {
        updateVpnUI(initialStatus);
    }

    if (cardMeshLocationSelector) {
        cardMeshLocationSelector.addEventListener('click', (e) => {
            e.stopPropagation();
            showMeshView('locations');
        });
    }
    if (btnMeshLocationBack) {
        btnMeshLocationBack.addEventListener('click', (e) => {
            e.stopPropagation();
            showMeshView('main');
        });
    }
    if (btnMeshClose) {
        btnMeshClose.addEventListener('click', () => {
            if (vpnPopover) vpnPopover.classList.add('hidden');
            if (btnVpnToggle) btnVpnToggle.classList.remove('active');
        });
    }
    if (btnMeshProStart) {
        btnMeshProStart.addEventListener('click', () => {
            if (vpnPopover) vpnPopover.classList.add('hidden');
            if (typeof openFeatureHub === 'function') openFeatureHub('fundraising');
        });
    }

    // Toggle Popover Visibility
    if (btnVpnToggle && vpnPopover) {
        btnVpnToggle.addEventListener('click', (e) => {
            e.stopPropagation();
            const willOpen = vpnPopover.classList.contains('hidden');
            vpnPopover.classList.toggle('hidden');
            btnVpnToggle.classList.toggle('active', willOpen);
            if (willOpen) showMeshView('main');
            if (desktopBrowserMenu) desktopBrowserMenu.classList.add('hidden');
            if (omniboxEngineDropdown) omniboxEngineDropdown.classList.add('hidden');
            if (fokkAiDrawer) fokkAiDrawer.classList.add('hidden');
            if (btnFokkAiToolbar) btnFokkAiToolbar.classList.remove('active');
        });
    }

    if (window.process && window.process.argv && window.process.argv.includes('--open-vpn-popover')) {
        setTimeout(() => {
            if (vpnPopover && btnVpnToggle) {
                vpnPopover.classList.remove('hidden');
                btnVpnToggle.classList.add('active');
            }
        }, 350);
    }

    // Connect / Disconnect Power Button
    if (btnVpnPower) {
        btnVpnPower.addEventListener('click', async () => {
            // Auto-save custom proxy if typed in textarea
            if (vpnCustomConfigWrap && !vpnCustomConfigWrap.classList.contains('hidden') && vpnCustomInput) {
                const text = vpnCustomInput.value.trim();
                if (text) {
                    try {
                        await ipcRenderer.invoke('fokk-vpn-set-custom', text);
                    } catch (err) {
                        showToast(err?.message || 'Unable to save trusted route.');
                        return;
                    }
                }
            }

            if (vpnPowerLabel) vpnPowerLabel.textContent = 'Connecting...';
            if (vpnRadarRing) vpnRadarRing.className = 'vpn-radar-ring mesh-radar-ring connecting';
            try {
                const res = await ipcRenderer.invoke('fokk-vpn-toggle');
                const newStatus = (res && res.status) ? res.status : ipcRenderer.sendSync('fokk-vpn-get-status');
                if (newStatus) {
                    updateVpnUI(newStatus);
                    if (newStatus.state === 'connected') {
                        const needsVerification = /^veil_/.test(newStatus.activeMode || '') || newStatus.activeMode === 'custom' || newStatus.activeMode === 'home_base';
                        if (needsVerification && btnVpnVerifyExit && tabs.find(tab => tab.id === activeTabId)?.webview) {
                            setTimeout(() => btnVpnVerifyExit.click(), 500);
                        }
                        showToast(needsVerification
                            ? 'Route connected. Checking IP protection...'
                            : 'Smart-Cloak privacy protection is active; it does not change your public IP.');
                    } else if (newStatus.state === 'error' && newStatus.errorMessage) {
                        showToast(newStatus.errorMessage);
                    } else {
                        showToast('Fokk Veil disconnected.');
                    }
                }
            } catch (err) {
                try {
                    const cur = ipcRenderer.sendSync('fokk-vpn-get-status');
                    if (cur) updateVpnUI(cur);
                } catch (_) {}
                showToast('Browser route error: ' + err.message);
            }
        });
    }

    // Save Custom Config
    if (btnSaveCustomVpn && vpnCustomInput) {
        btnSaveCustomVpn.addEventListener('click', async () => {
            const cfg = vpnCustomInput.value.trim();
            if (!cfg) {
                showToast('Enter the address of a running SOCKS5 or HTTP proxy');
                return;
            }
            try {
                await ipcRenderer.invoke('fokk-vpn-set-custom', cfg);
                showToast('Custom proxy saved');
            } catch (err) {
                showToast(err?.message || 'Unable to save trusted route.');
            }
        });
    }

    // Kill Switch Toggle
    if (vpnKillSwitchCheck) {
        vpnKillSwitchCheck.addEventListener('change', async (e) => {
            try {
                await ipcRenderer.invoke('fokk-vpn-set-killswitch', e.target.checked);
                showToast(e.target.checked ? 'Kill-Switch Enabled' : 'Kill-Switch Disabled');
            } catch (_) {}
        });
    }

    // Home-Base Server Toggle
    const checkHomeBase = document.getElementById('checkHomeBaseServer');
    const homeBaseCard = document.getElementById('homeBasePairingCard');
    const homeBaseUriDisplay = document.getElementById('textHomeBaseUriDisplay');
    const btnCopyHomeBase = document.getElementById('btnCopyHomeBaseUri');
    const textHomeBaseStatus = document.getElementById('textHomeBaseStatus');

    async function syncHomeBaseUI() {
        if (!checkHomeBase) return;
        try {
            const hb = await ipcRenderer.invoke('fokk-homebase-status');
            checkHomeBase.checked = hb.isRunning;
            if (hb.isRunning) {
                homeBaseCard?.classList.remove('hidden');
                if (homeBaseUriDisplay) homeBaseUriDisplay.textContent = hb.pairingUrl;
                if (textHomeBaseStatus) textHomeBaseStatus.textContent = `Active (${hb.lanIp}:${hb.port})`;
            } else {
                homeBaseCard?.classList.add('hidden');
                if (textHomeBaseStatus) textHomeBaseStatus.textContent = "Trusted home Wi-Fi beta relay for your paired phone";
            }
        } catch (_) {}
    }
    syncHomeBaseUI();

    if (checkHomeBase) {
        checkHomeBase.addEventListener('change', async () => {
            try {
                const res = await ipcRenderer.invoke('fokk-homebase-toggle');
                if (res?.error) {
                    await syncHomeBaseUI();
                    showToast(res.error);
                    return;
                }
                syncHomeBaseUI();
                showToast(res.isRunning ? 'Home-Base Relay Active' : 'Home-Base Stopped');
            } catch (_) {
                showToast('Failed to toggle Home-Base');
            }
        });
    }

    if (btnCopyHomeBase) {
        btnCopyHomeBase.addEventListener('click', () => {
            const uri = homeBaseUriDisplay?.textContent || '';
            if (uri) {
                navigator.clipboard.writeText(uri).then(() => showToast('Pairing string copied!'));
            }
        });
    }

    // Listen to real-time status broadcasts from Main process
    ipcRenderer.on('fokk-vpn-status-changed', (event, status) => {
        updateVpnUI(status);
    });
}
initVpnUI();

function parseIpCheckResponse(raw) {
    const text = String(raw || '').trim();
    let jsonIp = '';
    try { jsonIp = JSON.parse(text)?.ip || ''; } catch (_) {}
    const traceIp = text.match(/(?:^|\n)ip=([^\s]+)/)?.[1] || '';
    const candidate = String(jsonIp || traceIp || text).trim();
    const ipv4 = candidate.match(/^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$/);
    if (ipv4 && ipv4.slice(1).every(part => Number(part) >= 0 && Number(part) <= 255)) return candidate;
    if (candidate.includes(':')) {
        try {
            const parsed = new URL(`http://[${candidate}]/`);
            if (parsed.hostname) return candidate;
        } catch (_) {}
    }
    return '';
}

function fetchIpThroughBrowserRoute(activeWebview) {
    return new Promise((resolve, reject) => {
        const endpoints = [
            'https://api.ipify.org?format=json',
            'https://api4.ipify.org?format=json',
            'https://ipinfo.io/json',
            'https://ifconfig.me/ip',
            'https://icanhazip.com/',
            'https://www.cloudflare.com/cdn-cgi/trace'
        ];
        const probe = document.createElement('webview');
        const partition = activeWebview.getAttribute('partition') || 'persist:fokk_default_session';
        probe.setAttribute('partition', partition);
        probe.setAttribute('webpreferences', 'contextIsolation=yes, javascript=yes, backgroundThrottling=no');
        probe.setAttribute('aria-hidden', 'true');
        probe.tabIndex = -1;
        probe.style.cssText = 'position:fixed!important;left:-20px!important;top:0!important;width:1px!important;height:1px!important;opacity:0!important;pointer-events:none!important;z-index:-1!important;';

        let endpointIndex = 0;
        let settled = false;
        let endpointTimer = null;
        let activeEndpointHost = '';
        let endpointGeneration = 0;
        const finish = (ip, error) => {
            if (settled) return;
            settled = true;
            clearTimeout(endpointTimer);
            clearTimeout(totalTimer);
            try { probe.stop(); } catch (_) {}
            probe.remove();
            if (ip) resolve(ip);
            else reject(new Error(error || 'No IP check service returned a valid address.'));
        };
        const totalTimer = setTimeout(() => finish('', 'Browser route IP checks timed out.'), 35_000);
        const nextEndpoint = (lastError) => {
            if (settled) return;
            clearTimeout(endpointTimer);
            if (endpointIndex >= endpoints.length) {
                finish('', lastError || 'All browser route IP check services failed.');
                return;
            }
            const url = endpoints[endpointIndex++];
            activeEndpointHost = new URL(url).hostname;
            endpointGeneration += 1;
            endpointTimer = setTimeout(() => nextEndpoint('An IP check service timed out through the browser route.'), 5_000);
            probe.src = url;
        };

        probe.addEventListener('did-finish-load', () => {
            if (settled) return;
            const pageHost = (() => { try { return new URL(probe.getURL()).hostname; } catch (_) { return ''; } })();
            if (pageHost !== activeEndpointHost) return;
            const generation = endpointGeneration;
            probe.executeJavaScript('(document.body && document.body.innerText || "").trim()')
                .then(raw => {
                    if (settled || generation !== endpointGeneration) return;
                    const ip = parseIpCheckResponse(raw);
                    if (ip) finish(ip, '');
                    else nextEndpoint('An IP check service returned no parseable address.');
                })
                .catch(() => {
                    if (generation === endpointGeneration) nextEndpoint('An IP check service could not be read.');
                });
        });
        probe.addEventListener('did-fail-load', event => {
            if (event && event.errorCode === -3) return;
            if (event && event.isMainFrame) nextEndpoint(event.errorDescription || 'An IP check service was unreachable.');
        });
        document.body.appendChild(probe);
        nextEndpoint('No IP check service returned an address.');
    });
}

if (btnVpnVerifyExit) {
    btnVpnVerifyExit.addEventListener('click', async () => {
        const active = tabs.find(tab => tab.id === activeTabId);
        if (!active || !active.webview) {
            showToast('Open a browser tab before verifying its route.');
            return;
        }
        btnVpnVerifyExit.disabled = true;
        btnVpnVerifyExit.textContent = 'Checking browser route...';
        try {
            const routeAtStart = ipcRenderer.sendSync('fokk-vpn-get-status');
            // A dedicated probe shares the active tab's session and proxy, but
            // is not restricted by the open site's CSP or CORS policy.
            const ip = await fetchIpThroughBrowserRoute(active.webview);
            const routeAfterProbe = ipcRenderer.sendSync('fokk-vpn-get-status');
            if (getVpnRouteKey(routeAtStart) !== getVpnRouteKey(routeAfterProbe)) {
                throw new Error('The browser route changed while verification was running. Run the check again.');
            }
            const direct = await ipcRenderer.invoke('fokk-vpn-check-direct-ip');
            if (!direct || !direct.ip) throw new Error(direct?.error || 'Could not read the direct public IP for comparison.');
            const status = ipcRenderer.sendSync('fokk-vpn-get-status');
            if (getVpnRouteKey(routeAtStart) !== getVpnRouteKey(status)) {
                throw new Error('The browser route changed during the comparison. Run the check again.');
            }
            browserExitDiffersFromDirect = ip.trim() !== direct.ip.trim();
            verifiedExitIp = browserExitDiffersFromDirect
                ? `${ip.trim()} (differs from direct)`
                : `${ip.trim()} (same as direct)`;
            verifiedExitRouteKey = getVpnRouteKey(status);
            if (status) updateVpnUI(status);
            showToast(browserExitDiffersFromDirect
                ? `Browser IP ${ip.trim()} differs from direct IP ${direct.ip}.`
                : `Browser IP ${ip.trim()} matches the direct IP; this route is not masking it.`);
        } catch (error) {
            showToast('Browser IP verification failed: ' + (error.message || 'request blocked'));
        } finally {
            btnVpnVerifyExit.disabled = false;
            btnVpnVerifyExit.textContent = 'Verify IP from active browser tab';
        }
    });
}

// ==========================================================================
// 7. Universal Command HUD (Ctrl+K Spotlight Launcher)
// ==========================================================================
const btnCommandHud = document.getElementById('btnCommandHud');
const commandHudModal = document.getElementById('commandHudModal');
const commandHudInput = document.getElementById('commandHudInput');
const commandHudList = document.getElementById('commandHudList');

let activeHudIndex = 0;
let currentHudItems = [];

const COMMAND_HUD_REGISTRY = [
    {
        id: 'cmd-vpn',
        category: 'Privacy & Security',
        title: 'Toggle Browser Privacy Route',
        sub: 'Connect or disconnect the selected browser route',
        shortcut: 'Shift+V',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2.2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><circle cx="12" cy="12" r="3"/></svg>',
        action: () => { if (btnVpnToggle) btnVpnToggle.click(); }
    },
    {
        id: 'cmd-split',
        category: 'Productivity',
        title: 'Split View / Dual Browsing',
        sub: 'Browse two tabs side-by-side with resizable divider',
        shortcut: 'Ctrl+Shift+D',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2.2"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="12" y1="3" x2="12" y2="21"/></svg>',
        action: () => { toggleSplitView(); }
    },
    {
        id: 'cmd-quad',
        category: 'Productivity',
        title: 'Quad Multi-Split (2x2 Power Grid)',
        sub: 'Browse 4 active screens simultaneously in a 2x2 grid (Pro)',
        shortcut: 'Shift+Q',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2.2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>',
        action: () => { toggleQuadMode(); }
    },
    {
        id: 'cmd-burn',
        category: 'Privacy & Security',
        title: 'Burn Session',
        sub: 'Immediately purge all cookies, cache, and browsing traces',
        shortcut: 'Ctrl+Shift+Del',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#FF5252" stroke-width="2.2"><path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"/></svg>',
        action: () => { if (btnBurnSession) btnBurnSession.click(); }
    },
    {
        id: 'cmd-incognito',
        category: 'Privacy & Security',
        title: 'Open Incognito Stealth Tab',
        sub: 'Private browsing with zero history, cache, or persistent cookies',
        shortcut: 'Ctrl+Shift+P',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none"><path d="M6 11.5 L7.8 4.8 C8.2 3.8 9.5 3.8 12 3.8 C14.5 3.8 15.8 3.8 16.2 4.8 L18 11.5 Z" fill="#C084FC"/><path d="M2.5 12 C6.5 10.5 17.5 10.5 21.5 12" stroke="#C084FC" stroke-width="2.2"/><circle cx="8" cy="16.5" r="2.8" stroke="#C084FC" stroke-width="2"/><circle cx="16" cy="16.5" r="2.8" stroke="#C084FC" stroke-width="2"/></svg>',
        action: () => { createTab(START_PAGE_URL, { isPrivate: true }); }
    },
    {
        id: 'cmd-sleep',
        category: 'Performance',
        title: 'Hibernate Inactive Tabs',
        sub: 'Free up to 80% RAM by putting idle tabs into sleep mode',
        shortcut: 'Eco Mode',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#A78BFA" stroke-width="2.2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>',
        action: () => { hibernateAllInactiveTabs(); }
    },
    {
        id: 'cmd-reader',
        category: 'Productivity',
        title: 'Toggle Reader Mode',
        sub: 'Distraction-free article reading with clean typography',
        shortcut: 'Ctrl+Alt+R',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>',
        action: () => { if (btnReaderMode) btnReaderMode.click(); }
    },
    {
        id: 'cmd-wallpapers',
        category: 'Customization',
        title: 'Visual Studio & 4K Wallpapers',
        sub: 'Customize coastal sailboat background or upload personal wallpapers',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><rect width="18" height="18" x="3" y="3" rx="2"/><circle cx="9" cy="9" r="2"/><path d="m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"/></svg>',
        action: () => { if (btnVisuals) btnVisuals.click(); }
    },
    {
        id: 'cmd-downloads',
        category: 'Feature Hubs',
        title: 'Downloads Manager',
        sub: 'Inspect download progress and open finished files',
        shortcut: 'Ctrl+J',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>',
        action: () => { openFeatureHub('downloads'); }
    },
    {
        id: 'cmd-bookmarks',
        category: 'Feature Hubs',
        title: 'Bookmarks Library',
        sub: 'View and manage all saved bookmarks and folders',
        shortcut: 'Ctrl+B',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z"/></svg>',
        action: () => { openFeatureHub('bookmarks'); }
    },
    {
        id: 'cmd-history',
        category: 'Feature Hubs',
        title: 'Browsing History',
        sub: 'Search visited pages or clear timeline records',
        shortcut: 'Ctrl+H',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>',
        action: () => { openFeatureHub('history'); }
    },
    {
        id: 'cmd-shield',
        category: 'Feature Hubs',
        title: 'AdShield & Tracker Telemetry',
        sub: 'View live blocked ad trackers, scripts, and DoH status',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="m9 12 2 2 4-4"/></svg>',
        action: () => { openFeatureHub('shield'); }
    },
    {
        id: 'cmd-mute',
        category: 'Quick Commands',
        title: 'Mute / Unmute Current Audio',
        sub: 'Silence background audio playback instantly',
        shortcut: 'Ctrl+M',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><line x1="23" y1="9" x2="17" y2="15"/><line x1="17" y1="9" x2="23" y2="15"/></svg>',
        action: () => {
            const active = getActiveWebview();
            if (active && typeof active.isAudioMuted === 'function') {
                const isMuted = active.isAudioMuted();
                active.setAudioMuted(!isMuted);
                showToast(!isMuted ? 'Audio Muted' : 'Audio Unmuted');
            }
        }
    },
    {
        id: 'cmd-about',
        category: 'Information & Legal',
        title: 'About Fokk Browser',
        sub: 'App specifications, mission, architecture & team',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>',
        action: () => { createTab(uiPageUrl('fokk_about.html')); }
    },
    {
        id: 'cmd-contributing',
        category: 'Information & Legal',
        title: 'Fokk Pro ($4.99/mo) & Contributing',
        sub: 'Sustainable zero-ad model, offline license & support',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#F43F5E" stroke-width="2"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>',
        action: () => { createTab(uiPageUrl('fokk_contributing.html')); }
    },
    {
        id: 'cmd-license',
        category: 'Information & Legal',
        title: 'License & Open Source Notice',
        sub: 'MIT license, third-party component licenses & rights',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>',
        action: () => { createTab(uiPageUrl('fokk_license.html')); }
    },
    {
        id: 'cmd-privacy-doc',
        category: 'Information & Legal',
        title: 'Privacy Policy & Cautions',
        sub: 'Zero-data policy, disclaimers, cautions & user rights',
        shortcut: '',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#00E5FF" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>',
        action: () => { createTab(uiPageUrl('fokk_privacy.html')); }
    }
];

function openCommandHud() {
    if (!commandHudModal) return;
    commandHudModal.classList.remove('hidden');
    if (commandHudInput) {
        commandHudInput.value = '';
        setTimeout(() => commandHudInput.focus(), 30);
    }
    activeHudIndex = 0;
    renderCommandHudItems('');
}

function closeCommandHud() {
    if (!commandHudModal) return;
    commandHudModal.classList.add('hidden');
}

function renderCommandHudItems(queryText) {
    if (!commandHudList) return;
    const query = (queryText || '').toLowerCase().trim();

    // 1. Filter Built-in Commands
    const matchedCommands = COMMAND_HUD_REGISTRY.filter(c => 
        !query || c.title.toLowerCase().includes(query) || c.sub.toLowerCase().includes(query) || c.category.toLowerCase().includes(query)
    ).map(c => ({
        type: 'command',
        title: c.title,
        sub: c.sub,
        category: c.category,
        shortcut: c.shortcut,
        iconSvg: c.iconSvg,
        action: c.action
    }));

    // 2. Filter Open Tabs
    const matchedTabs = tabs.filter(t => {
        const title = (t.el.querySelector('.tab-title') ? t.el.querySelector('.tab-title').textContent : '').toLowerCase();
        const url = (t.webview.getURL ? t.webview.getURL() : '').toLowerCase();
        return query && (title.includes(query) || url.includes(query));
    }).map(t => ({
        type: 'tab',
        title: t.el.querySelector('.tab-title') ? t.el.querySelector('.tab-title').textContent : 'Tab',
        sub: t.webview.getURL ? t.webview.getURL() : '',
        category: 'Open Tabs',
        shortcut: 'Switch Tab',
        iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#38BDF8" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="3" y1="9" x2="21" y2="9"/></svg>',
        action: () => { activateTab(t.id); }
    }));

    // 3. Filter Bookmarks
    let matchedBookmarks = [];
    if (query) {
        try {
            const bms = JSON.parse(localStorage.getItem('fokk_bookmarks') || '[]');
            matchedBookmarks = bms.filter(b => 
                (b.title || '').toLowerCase().includes(query) || (b.url || '').toLowerCase().includes(query)
            ).slice(0, 5).map(b => ({
                type: 'bookmark',
                title: b.title || b.url,
                sub: b.url,
                category: 'Bookmarks',
                shortcut: 'Open Bookmark',
                iconSvg: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="#F59E0B" stroke-width="2"><path d="m19 21-7-4-7 4V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v16z"/></svg>',
                action: () => { loadUrlInActiveTab(b.url); }
            }));
        } catch (_) {}
    }

    currentHudItems = [...matchedTabs, ...matchedCommands, ...matchedBookmarks];

    if (currentHudItems.length === 0) {
        commandHudList.innerHTML = `
            <div style="padding: 24px; text-align: center; color: #64748B; font-size: 13.5px;">
                No commands, tabs, or bookmarks found matching "${queryText}"
            </div>
        `;
        return;
    }

    activeHudIndex = Math.max(0, Math.min(activeHudIndex, currentHudItems.length - 1));

    let html = '';
    let lastCategory = '';
    currentHudItems.forEach((item, idx) => {
        if (item.category !== lastCategory) {
            html += `<div class="command-hud-category-label">${item.category}</div>`;
            lastCategory = item.category;
        }
        const isActive = idx === activeHudIndex;
        html += `
            <div class="command-hud-item ${isActive ? 'active' : ''}" data-index="${idx}">
                <div class="hud-item-left">
                    <div class="hud-item-icon">${item.iconSvg}</div>
                    <div>
                        <span class="hud-item-title">${item.title}</span>
                        ${item.sub ? `<span class="hud-item-sub">${item.sub}</span>` : ''}
                    </div>
                </div>
                ${item.shortcut ? `<span class="hud-item-shortcut">${item.shortcut}</span>` : ''}
            </div>
        `;
    });

    commandHudList.innerHTML = html;

    commandHudList.querySelectorAll('.command-hud-item').forEach(el => {
        el.addEventListener('click', () => {
            const idx = parseInt(el.getAttribute('data-index'), 10);
            if (currentHudItems[idx]) {
                closeCommandHud();
                currentHudItems[idx].action();
            }
        });
    });
}

function updateHudSelection() {
    const items = commandHudList ? commandHudList.querySelectorAll('.command-hud-item') : [];
    items.forEach((it, idx) => {
        if (idx === activeHudIndex) {
            it.classList.add('active');
            try { it.scrollIntoView({ block: 'nearest' }); } catch (_) {}
        } else {
            it.classList.remove('active');
        }
    });
}

if (btnCommandHud) {
    btnCommandHud.addEventListener('click', (e) => {
        e.preventDefault();
        openCommandHud();
    });
}

if (commandHudModal) {
    commandHudModal.addEventListener('click', (e) => {
        if (e.target === commandHudModal) closeCommandHud();
    });
}

if (commandHudInput) {
    commandHudInput.addEventListener('input', (e) => {
        activeHudIndex = 0;
        renderCommandHudItems(e.target.value);
    });

    commandHudInput.addEventListener('keydown', (e) => {
        if (e.key === 'ArrowDown') {
            e.preventDefault();
            if (currentHudItems.length > 0) {
                activeHudIndex = (activeHudIndex + 1) % currentHudItems.length;
                updateHudSelection();
            }
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            if (currentHudItems.length > 0) {
                activeHudIndex = (activeHudIndex - 1 + currentHudItems.length) % currentHudItems.length;
                updateHudSelection();
            }
        } else if (e.key === 'Enter') {
            e.preventDefault();
            if (currentHudItems[activeHudIndex]) {
                const item = currentHudItems[activeHudIndex];
                closeCommandHud();
                item.action();
            }
        }
    });
}

// ==========================================================================
// 8. Dual Split View Browsing
// ==========================================================================
const btnSplitView = document.getElementById('btnSplitView');
const splitDivider = document.getElementById('splitDivider');
let isSplitViewActive = false;
let splitLeftTabId = null;
let splitRightTabId = null;
let splitSecondaryTabId = null;
let lastActiveDualPaneSide = 'left';
let splitRatio = 0.5;

function selectDualPane(tabId) {
    if (!isSplitViewActive || !tabId) return;
    if (tabId !== splitLeftTabId && tabId !== splitRightTabId) return;

    activeTabId = tabId;
    lastActiveDualPaneSide = (tabId === splitRightTabId) ? 'right' : 'left';

    tabs.forEach(t => {
        const isTarget = t.id === tabId;
        t.el.classList.toggle('active', isTarget);
        t.webview.classList.toggle('active', isTarget);
        t.webview.classList.toggle('is-active-split-pane', isTarget);
    });

    const targetTab = tabs.find(t => t.id === tabId);
    if (targetTab) {
        let u = '';
        try { u = targetTab.webview.getURL ? targetTab.webview.getURL() : ''; } catch (_) {}
        updateOmnibox(u);
        updateNavState(targetTab.webview);
        if (shieldCountText) {
            shieldCountText.textContent = (u.startsWith('http') && targetTab.blockedCount) ? targetTab.blockedCount : '0';
        }
    }

    document.querySelectorAll('.split-pane-header.dual-header').forEach(h => {
        const isHActive = h.dataset.tabId === tabId;
        h.classList.toggle('is-active-header', isHActive);
        const badge = h.querySelector('.split-pane-badge');
        if (badge && h.dataset.baseLabel) {
            badge.textContent = isHActive ? `${h.dataset.baseLabel} • Active` : h.dataset.baseLabel;
        }
    });
}

function handleGuestFocus(guestWebContentsId) {
    const matchingTab = tabs.find(t => {
        try {
            return t.webview && typeof t.webview.getWebContentsId === 'function' && t.webview.getWebContentsId() === guestWebContentsId;
        } catch (_) {
            return false;
        }
    });
    if (matchingTab) {
        if (isSplitViewActive && (matchingTab.id === splitLeftTabId || matchingTab.id === splitRightTabId)) {
            if (activeTabId !== matchingTab.id) {
                selectDualPane(matchingTab.id);
            }
        } else if (isQuadViewActive && quadSlotTabIds.includes(matchingTab.id)) {
            if (activeTabId !== matchingTab.id) {
                selectQuadPane(matchingTab.id);
            }
        }
    }
}
window.handleGuestFocus = handleGuestFocus;

function toggleSplitView() {
    if (isQuadViewActive) {
        toggleQuadMode();
    }
    isSplitViewActive = !isSplitViewActive;
    if (btnSplitView) btnSplitView.classList.toggle('active', isSplitViewActive);

    if (!isSplitViewActive) {
        viewsContainer.classList.remove('split-view-active');
        if (splitDivider) splitDivider.classList.add('hidden');
        splitLeftTabId = null;
        splitRightTabId = null;
        splitSecondaryTabId = null;
        document.querySelectorAll('.split-pane-header.dual-header').forEach(h => h.remove());
        tabs.forEach(t => {
            t.webview.style.width = '';
            t.webview.classList.remove('split-primary', 'split-secondary', 'is-active-split-pane');
            t.webview.style.display = t.id === activeTabId ? 'flex' : 'none';
        });
        showToast('Split View Disabled');
        return;
    }

    viewsContainer.classList.add('split-view-active');
    if (splitDivider) splitDivider.classList.remove('hidden');

    if (tabs.length < 2) {
        const curActive = activeTabId;
        createTab(START_PAGE_URL);
        activeTabId = curActive;
    }

    splitLeftTabId = activeTabId;
    const other = tabs.find(t => t.id !== splitLeftTabId);
    splitRightTabId = other ? other.id : null;
    splitSecondaryTabId = splitRightTabId;
    lastActiveDualPaneSide = 'left';

    updateSplitLayout();
    selectDualPane(splitLeftTabId);
    showToast('Split View Active (Side-by-Side Dual Browsing)');
}

function updateSplitLayout() {
    if (!isSplitViewActive) return;

    let leftTab = tabs.find(t => t.id === splitLeftTabId);
    let rightTab = tabs.find(t => t.id === splitRightTabId);

    if (!leftTab && !rightTab) {
        leftTab = tabs[0];
        rightTab = tabs.length > 1 ? tabs[1] : null;
        if (leftTab) splitLeftTabId = leftTab.id;
        if (rightTab) splitRightTabId = rightTab.id;
    } else if (!leftTab && rightTab) {
        leftTab = tabs.find(t => t.id !== rightTab.id);
        if (leftTab) splitLeftTabId = leftTab.id;
    } else if (leftTab && !rightTab) {
        rightTab = tabs.find(t => t.id !== leftTab.id);
        if (rightTab) splitRightTabId = rightTab.id;
    } else if (leftTab && rightTab && leftTab.id === rightTab.id) {
        rightTab = tabs.find(t => t.id !== leftTab.id);
        if (rightTab) splitRightTabId = rightTab.id;
    }
    splitSecondaryTabId = splitRightTabId;

    if (!activeTabId || (activeTabId !== splitLeftTabId && activeTabId !== splitRightTabId)) {
        activeTabId = splitLeftTabId || (leftTab ? leftTab.id : null);
    }

    tabs.forEach(t => {
        if (t === leftTab) {
            t.webview.style.display = 'flex';
            t.webview.style.width = `calc(${splitRatio * 100}% - 3px)`;
            t.webview.classList.add('split-primary');
            t.webview.classList.remove('split-secondary');
            t.webview.classList.toggle('is-active-split-pane', t.id === activeTabId);
        } else if (t === rightTab) {
            t.webview.style.display = 'flex';
            t.webview.style.width = `calc(${(1 - splitRatio) * 100}% - 3px)`;
            t.webview.classList.add('split-secondary');
            t.webview.classList.remove('split-primary');
            t.webview.classList.toggle('is-active-split-pane', t.id === activeTabId);
        } else {
            t.webview.style.display = 'none';
            t.webview.style.width = '';
            t.webview.classList.remove('split-primary', 'split-secondary', 'is-active-split-pane');
        }
    });

    renderSplitPaneHeaders(leftTab, rightTab);
}

function renderSplitPaneHeaders(leftTab, rightTab) {
    document.querySelectorAll('.split-pane-header.dual-header').forEach(h => h.remove());

    function makePaneHeader(tab, isPrimary) {
        if (!tab || !tab.webview) return;

        let currentUrl = '';
        try { currentUrl = tab.webview.getURL ? tab.webview.getURL() : ''; } catch (_) {}
        let displayUrl = currentUrl || 'New Tab';
        try { displayUrl = new URL(currentUrl).hostname || 'New Tab'; } catch (_) {}

        const isActive = tab.id === activeTabId;
        const header = document.createElement('div');
        header.className = 'split-pane-header dual-header' + (isActive ? ' is-active-header' : '');
        header.dataset.pane = isPrimary ? 'primary' : 'secondary';
        header.dataset.tabId = tab.id;
        const baseLabel = isPrimary ? 'Left Pane' : 'Right Pane';
        header.dataset.baseLabel = baseLabel;

        if (isPrimary) {
            header.style.left = '0';
            header.style.width = `calc(${splitRatio * 100}% - 3px)`;
            header.style.right = 'auto';
        } else {
            header.style.left = `calc(${splitRatio * 100}% + 3px)`;
            header.style.width = `calc(${(1 - splitRatio) * 100}% - 3px)`;
            header.style.right = '0';
        }

        header.innerHTML = `
            <div class="split-pane-info">
                <span class="split-pane-badge">${isActive ? `${baseLabel} • Active` : baseLabel}</span>
                <input type="text" class="split-pane-nav-input" value="${currentUrl}" placeholder="Enter address or search...">
            </div>
            <div class="split-pane-actions">
                <button class="split-pane-btn btn-toggle-quad" title="Switch to Quad 4-Pane Grid (Pro)">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
                </button>
                <button class="split-pane-btn btn-swap-panes" title="Swap Left and Right Sides">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M7 16V4m0 0L3 8m4-4 4 4"/><path d="M17 8v12m0 0 4-4m-4 4-4-4"/></svg>
                </button>
                <button class="split-pane-btn btn-focus-pane" title="Keep Only This Pane (Exit Split View)">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M15 3h6v6M9 21H3v-6M21 3l-7 7M3 21l7-7"/></svg>
                </button>
                <button class="split-pane-btn btn-close-pane" title="Close This Tab &amp; Keep Other">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                </button>
            </div>
        `;

        viewsContainer.insertBefore(header, tab.webview);

        // Clicking anywhere on the header selects this pane
        header.addEventListener('mousedown', () => {
            selectDualPane(tab.id);
        });

        // Interactive address bar inside each dual split header
        const navInput = header.querySelector('.split-pane-nav-input');
        if (navInput) {
            navInput.addEventListener('focus', () => {
                selectDualPane(tab.id);
                navInput.select();
            });

            navInput.addEventListener('keydown', (e) => {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    let dest = navInput.value.trim();
                    if (dest) {
                        selectDualPane(tab.id);
                        if (!dest.startsWith('http://') && !dest.startsWith('https://') && !dest.startsWith('file:') && !dest.startsWith('fokk:')) {
                            if (dest.includes('.') && !dest.includes(' ')) {
                                dest = 'https://' + dest;
                            } else {
                                dest = 'https://www.bing.com/search?q=' + encodeURIComponent(dest);
                            }
                        }
                        tab.webview.loadURL(dest);
                        updateOmnibox(dest);
                        navInput.blur();
                    }
                }
            });
        }

        // Keep input updated on navigation
        if (!tab.webview.__dualSplitBound) {
            tab.webview.__dualSplitBound = true;
            tab.webview.addEventListener('did-navigate', (e) => {
                const curH = document.querySelector(`.split-pane-header.dual-header[data-tab-id="${tab.id}"]`);
                if (curH) {
                    const inp = curH.querySelector('.split-pane-nav-input');
                    if (inp && document.activeElement !== inp) inp.value = e.url;
                }
                if (isSplitViewActive && tab.id === activeTabId) {
                    updateOmnibox(e.url);
                }
            });

            tab.webview.addEventListener('focus', () => {
                if (isSplitViewActive) selectDualPane(tab.id);
            });
        }

        // 0. Toggle Quad Mode (Pro)
        const btnQuad = header.querySelector('.btn-toggle-quad');
        if (btnQuad) {
            btnQuad.onclick = (e) => {
                e.stopPropagation();
                toggleQuadMode();
            };
        }

        // 1. Swap Panes
        header.querySelector('.btn-swap-panes').onclick = (e) => {
            e.stopPropagation();
            if (!isSplitViewActive) return;
            const tmp = splitLeftTabId;
            splitLeftTabId = splitRightTabId;
            splitRightTabId = tmp;
            splitSecondaryTabId = splitRightTabId;
            updateSplitLayout();
            selectDualPane(activeTabId);
            showToast('Panes swapped');
        };

        // 2. Keep Only This Pane (Full Window, exit split without closing other tab)
        header.querySelector('.btn-focus-pane').onclick = (e) => {
            e.stopPropagation();
            activeTabId = tab.id;
            isSplitViewActive = false;
            if (btnSplitView) btnSplitView.classList.remove('active');
            viewsContainer.classList.remove('split-view-active');
            if (splitDivider) splitDivider.classList.add('hidden');
            document.querySelectorAll('.split-pane-header.dual-header').forEach(h => h.remove());
            tabs.forEach(t => {
                t.webview.style.width = '';
                t.webview.classList.remove('split-primary', 'split-secondary', 'is-active-split-pane');
                t.webview.style.display = t.id === activeTabId ? 'flex' : 'none';
            });
            showToast(`Focused on ${displayUrl}`);
        };

        // 3. Close This Tab completely (other tab takes over full window)
        header.querySelector('.btn-close-pane').onclick = (e) => {
            e.stopPropagation();
            const closingId = tab.id;
            const otherTab = isPrimary ? rightTab : leftTab;
            if (otherTab) {
                activeTabId = otherTab.id;
            }
            isSplitViewActive = false;
            if (btnSplitView) btnSplitView.classList.remove('active');
            viewsContainer.classList.remove('split-view-active');
            if (splitDivider) splitDivider.classList.add('hidden');
            document.querySelectorAll('.split-pane-header.dual-header').forEach(h => h.remove());
            tabs.forEach(t => {
                t.webview.style.width = '';
                t.webview.classList.remove('split-primary', 'split-secondary', 'is-active-split-pane');
                t.webview.style.display = t.id === activeTabId ? 'flex' : 'none';
            });
            closeTab(closingId);
            showToast('Closed split pane');
        };
    }

    if (leftTab) makePaneHeader(leftTab, true);
    if (rightTab) makePaneHeader(rightTab, false);
}

// ==========================================================================
// 8.1 Quad Multi-Split (2x2 Power Grid - Pro Feature)
// ==========================================================================
let isQuadViewActive = false;
let quadSlotTabIds = [null, null, null, null];

function selectQuadPane(tabId) {
    if (!isQuadViewActive || !tabId) return;
    activeTabId = tabId;

    tabs.forEach(t => {
        const isTarget = t.id === tabId;
        t.el.classList.toggle('active', isTarget);
        t.webview.classList.toggle('active', isTarget);
        t.webview.classList.toggle('is-active-quad-pane', isTarget);
    });

    const targetTab = tabs.find(t => t.id === tabId);
    if (targetTab) {
        let u = '';
        try { u = targetTab.webview.getURL ? targetTab.webview.getURL() : ''; } catch (_) {}
        updateOmnibox(u);
        updateNavState(targetTab.webview);
    }

    document.querySelectorAll('.split-pane-header.quad-header').forEach(h => {
        const isHActive = h.dataset.tabId === tabId;
        h.classList.toggle('is-active-header', isHActive);
        const badge = h.querySelector('.split-pane-badge');
        if (badge && h.dataset.baseLabel) {
            badge.textContent = isHActive ? `${h.dataset.baseLabel} • Active` : h.dataset.baseLabel;
        }
    });
}

function toggleQuadMode() {
    isQuadViewActive = !isQuadViewActive;

    if (!isQuadViewActive) {
        viewsContainer.classList.remove('quad-view-active');
        document.querySelectorAll('.split-pane-header').forEach(h => h.remove());
        tabs.forEach(t => {
            t.webview.style.width = '';
            t.webview.classList.remove('split-quad', 'is-active-quad-pane', 'split-primary', 'split-secondary');
            t.webview.style.display = t.id === activeTabId ? 'flex' : 'none';
        });
        quadSlotTabIds = [null, null, null, null];
        showToast('Quad Multi-Split Disabled');
        return;
    }

    // Disable dual split if active
    if (isSplitViewActive) {
        isSplitViewActive = false;
        if (btnSplitView) btnSplitView.classList.remove('active');
        if (splitDivider) splitDivider.classList.add('hidden');
        viewsContainer.classList.remove('split-view-active');
        document.querySelectorAll('.split-pane-header').forEach(h => h.remove());
    }

    // Ensure we have at least 4 tabs
    const initialActive = activeTabId;
    while (tabs.length < 4) {
        createTab(START_PAGE_URL);
    }
    activeTabId = initialActive;

    // Stable 4 slots: current active tab in slot 0, other tabs in slots 1, 2, 3
    const activeTab = tabs.find(t => t.id === activeTabId) || tabs[0];
    const otherTabs = tabs.filter(t => t.id !== activeTab.id);
    quadSlotTabIds = [activeTab.id, otherTabs[0].id, otherTabs[1].id, otherTabs[2].id];

    viewsContainer.classList.add('quad-view-active');
    if (splitDivider) splitDivider.classList.add('hidden');

    updateQuadLayout();
    showToast('Quad Multi-Split Active (2x2 Power Grid)');
}

function updateQuadLayout() {
    if (!isQuadViewActive) return;

    // Ensure all 4 slots have valid open tabs
    for (let i = 0; i < 4; i++) {
        if (!quadSlotTabIds[i] || !tabs.find(t => t.id === quadSlotTabIds[i])) {
            const unused = tabs.find(t => !quadSlotTabIds.includes(t.id));
            if (unused) {
                quadSlotTabIds[i] = unused.id;
            } else {
                const cur = activeTabId;
                createTab(START_PAGE_URL);
                activeTabId = cur;
                quadSlotTabIds[i] = tabs[tabs.length - 1].id;
            }
        }
    }

    const quadTabs = quadSlotTabIds.map(id => tabs.find(t => t.id === id)).filter(Boolean);

    tabs.forEach(t => {
        const slotIdx = quadTabs.indexOf(t);
        if (slotIdx !== -1) {
            t.webview.style.display = 'flex';
            t.webview.style.width = '100%';
            t.webview.classList.add('split-quad');
            t.webview.dataset.quadIndex = slotIdx.toString();
            t.webview.classList.toggle('is-active-quad-pane', t.id === activeTabId);
            t.webview.classList.remove('split-primary', 'split-secondary');
        } else {
            t.webview.style.display = 'none';
            t.webview.style.width = '';
            delete t.webview.dataset.quadIndex;
            t.webview.classList.remove('split-quad', 'is-active-quad-pane', 'split-primary', 'split-secondary');
        }
    });

    renderQuadPaneHeaders(quadTabs);
}

function renderQuadPaneHeaders(quadTabs) {
    document.querySelectorAll('.split-pane-header').forEach(h => h.remove());

    const paneLabels = ['Top Left', 'Top Right', 'Bottom Left', 'Bottom Right'];

    quadTabs.forEach((tab, index) => {
        if (!tab || !tab.webview) return;

        let currentUrl = '';
        try { currentUrl = tab.webview.getURL ? tab.webview.getURL() : ''; } catch (_) {}
        let displayUrl = currentUrl || 'New Tab';
        try { displayUrl = new URL(currentUrl).hostname || 'New Tab'; } catch (_) {}

        const isActive = tab.id === activeTabId;
        const header = document.createElement('div');
        header.className = 'split-pane-header quad-header' + (isActive ? ' is-active-header' : '');
        header.dataset.quadIndex = index.toString();
        header.dataset.tabId = tab.id;
        header.dataset.baseLabel = paneLabels[index] || `Pane ${index + 1}`;

        header.innerHTML = `
            <div class="split-pane-info">
                <span class="split-pane-badge">${isActive ? `${header.dataset.baseLabel} • Active` : header.dataset.baseLabel}</span>
                <input type="text" class="quad-pane-nav-input" value="${currentUrl}" placeholder="Enter address or search...">
            </div>
            <div class="split-pane-actions">
                <button class="split-pane-btn btn-switch-dual" title="Switch to Dual Split View">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="12" y1="3" x2="12" y2="21"/></svg>
                </button>
                <button class="split-pane-btn btn-focus-pane" title="Keep Only This Pane (Exit Quad)">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M15 3h6v6M9 21H3v-6M21 3l-7 7M3 21l7-7"/></svg>
                </button>
                <button class="split-pane-btn btn-close-pane" title="Close This Tab">
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                </button>
            </div>
        `;

        viewsContainer.insertBefore(header, tab.webview);

        // Clicking anywhere on the header selects this pane
        header.addEventListener('mousedown', () => {
            selectQuadPane(tab.id);
        });

        // Interactive address bar inside each quad header
        const navInput = header.querySelector('.quad-pane-nav-input');
        if (navInput) {
            navInput.addEventListener('focus', () => {
                selectQuadPane(tab.id);
                navInput.select();
            });

            navInput.addEventListener('keydown', (e) => {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    let dest = navInput.value.trim();
                    if (dest) {
                        selectQuadPane(tab.id);
                        if (!dest.startsWith('http://') && !dest.startsWith('https://') && !dest.startsWith('file:') && !dest.startsWith('fokk:')) {
                            if (dest.includes('.') && !dest.includes(' ')) {
                                dest = 'https://' + dest;
                            } else {
                                dest = 'https://www.bing.com/search?q=' + encodeURIComponent(dest);
                            }
                        }
                        tab.webview.loadURL(dest);
                        updateOmnibox(dest);
                        navInput.blur();
                    }
                }
            });
        }

        // Keep input updated on navigation
        if (!tab.webview.__quadNavBound) {
            tab.webview.__quadNavBound = true;
            tab.webview.addEventListener('did-navigate', (e) => {
                const curH = document.querySelector(`.split-pane-header.quad-header[data-tab-id="${tab.id}"]`);
                if (curH) {
                    const inp = curH.querySelector('.quad-pane-nav-input');
                    if (inp && document.activeElement !== inp) inp.value = e.url;
                }
                if (isQuadViewActive && tab.id === activeTabId) {
                    updateOmnibox(e.url);
                }
            });

            // Focus on webview focuses this quad slot
            tab.webview.addEventListener('focus', () => {
                if (isQuadViewActive) selectQuadPane(tab.id);
            });
        }

        const btnDual = header.querySelector('.btn-switch-dual');
        if (btnDual) {
            btnDual.onclick = (e) => {
                e.stopPropagation();
                toggleQuadMode();
                if (!isSplitViewActive) toggleSplitView();
            };
        }

        const btnFocus = header.querySelector('.btn-focus-pane');
        if (btnFocus) {
            btnFocus.onclick = (e) => {
                e.stopPropagation();
                activeTabId = tab.id;
                toggleQuadMode();
                activateTab(tab.id);
                showToast(`Focused on ${displayUrl}`);
            };
        }

        const btnClose = header.querySelector('.btn-close-pane');
        if (btnClose) {
            btnClose.onclick = (e) => {
                e.stopPropagation();
                const closingId = tab.id;
                quadSlotTabIds = quadSlotTabIds.map(id => id === closingId ? null : id);
                closeTab(closingId);
            };
        }
    });
}

if (btnSplitView) {
    btnSplitView.addEventListener('click', (e) => {
        e.preventDefault();
        toggleSplitView();
    });
}

if (splitDivider) {
    let isDragging = false;
    let rafId = null;
    let pendingRatio = 0.5;

    splitDivider.addEventListener('mousedown', (e) => {
        e.preventDefault();
        isDragging = true;
        splitDivider.classList.add('dragging');
        document.body.style.cursor = 'col-resize';
        document.body.style.userSelect = 'none';
        // Disable pointer-events on webviews to prevent mouse swallowing
        document.querySelectorAll('webview').forEach(wv => { wv.style.pointerEvents = 'none'; });
    });

    window.addEventListener('mousemove', (e) => {
        if (!isDragging || !isSplitViewActive) return;
        const rect = viewsContainer.getBoundingClientRect();
        const rawX = e.clientX - rect.left;
        let ratio = rawX / rect.width;
        ratio = Math.max(0.2, Math.min(0.8, ratio));
        pendingRatio = ratio;
        if (!rafId) {
            rafId = requestAnimationFrame(() => {
                splitRatio = pendingRatio;
                updateSplitLayout();
                rafId = null;
            });
        }
    });

    window.addEventListener('mouseup', () => {
        if (isDragging) {
            isDragging = false;
            if (rafId) { cancelAnimationFrame(rafId); rafId = null; }
            if (splitDivider) splitDivider.classList.remove('dragging');
            document.body.style.cursor = '';
            document.body.style.userSelect = '';
            // Re-enable pointer events on webviews
            document.querySelectorAll('webview').forEach(wv => { wv.style.pointerEvents = ''; });
        }
    });
}

// ==========================================================================
// 9. Tab Memory Hibernation & Eco Mode
// ==========================================================================
const TAB_HIBERNATE_IDLE_MS = 15 * 60 * 1000;

function hibernateTab(tab) {
    if (!tab || tab.isSleeping || tab.id === activeTabId) return;
    if (tab.isPrivate) return;

    const currentUrl = (typeof tab.webview.getURL === 'function' ? tab.webview.getURL() : '') || '';
    if (!currentUrl || currentUrl.startsWith('file:') || currentUrl === 'about:blank') return;

    tab.isSleeping = true;
    tab.savedUrl = currentUrl;
    tab.savedTitle = tab.el.querySelector('.tab-title') ? tab.el.querySelector('.tab-title').textContent : '';

    tab.el.classList.add('sleeping-tab');
    let ind = tab.el.querySelector('.sleep-indicator');
    if (!ind) {
        ind = document.createElement('span');
        ind.className = 'sleep-indicator';
        ind.title = 'Sleeping to save RAM — Click to wake';
        ind.innerHTML = '<svg width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>';
        const titleEl = tab.el.querySelector('.tab-title');
        if (titleEl) tab.el.insertBefore(ind, titleEl);
    }

    try {
        tab.webview.stop();
        tab.webview.loadURL('about:blank');
    } catch (_) {}
}

function wakeTab(tab) {
    if (!tab || !tab.isSleeping) return;
    tab.isSleeping = false;
    tab.el.classList.remove('sleeping-tab');
    const ind = tab.el.querySelector('.sleep-indicator');
    if (ind) ind.remove();

    if (tab.savedUrl) {
        try {
            tab.webview.loadURL(tab.savedUrl);
            showToast(`Woke up "${tab.savedTitle || 'Tab'}" from memory sleep`);
        } catch (_) {}
    }
}

function hibernateAllInactiveTabs() {
    let hibernatedCount = 0;
    tabs.forEach(t => {
        if (t.id !== activeTabId && !t.isSleeping) {
            hibernateTab(t);
            if (t.isSleeping) hibernatedCount++;
        }
    });
    showToast(hibernatedCount > 0 ? `Hibernated ${hibernatedCount} background tab(s) to save RAM` : 'All background tabs are already in sleep mode');
}

setInterval(() => {
    const now = Date.now();
    tabs.forEach(t => {
        if (t.id !== activeTabId && !t.isSleeping && t.lastActiveTime && (now - t.lastActiveTime > TAB_HIBERNATE_IDLE_MS)) {
            hibernateTab(t);
        }
    });
}, 60000);

// Sync Version Badges Across UI
(function syncVersionUI() {
    try {
        const verBadge = document.getElementById('appVersionBadge');
        if (verBadge) verBadge.textContent = 'v' + CURRENT_APP_VERSION;
        const aboutHubSub = document.getElementById('aboutHubSub');
        if (aboutHubSub) aboutHubSub.textContent = `Manifesto, GitHub, Version ${CURRENT_APP_VERSION}`;
    } catch (_) {}
})();

// Initialize Initial Tab
createTab(START_PAGE_URL);
