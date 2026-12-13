(function() {
    'use strict';

    function installYtAdConfigPruner() {
        if (window.__fokkYtConfigPrunerInstalled) return;
        window.__fokkYtConfigPrunerInstalled = true;

        var host = '';
        try { host = (window.location && window.location.hostname || '').toLowerCase(); } catch (_) {}
        if (!host || (host !== 'youtube.com' && !host.endsWith('.youtube.com') && host !== 'youtu.be')) return;

        function pruneAdConfig(obj, depth) {
            if (!obj || typeof obj !== 'object' || (depth || 0) > 2) return;
            try {
                if (Array.isArray(obj)) {
                    for (var i = 0; i < obj.length && i < 16; i++) {
                        pruneAdConfig(obj[i], (depth || 0) + 1);
                    }
                    return;
                }
                delete obj.adPlacements;
                delete obj.playerAds;
                delete obj.adSlots;
                delete obj.adBreakHeartbeatParams;
                if (obj.playerResponse && typeof obj.playerResponse === 'object') {
                    pruneAdConfig(obj.playerResponse, (depth || 0) + 1);
                }
            } catch (_) {}
        }

        try {
            if (window.ytInitialPlayerResponse) pruneAdConfig(window.ytInitialPlayerResponse, 0);
            var _ytInitialPr = window.ytInitialPlayerResponse;
            Object.defineProperty(window, 'ytInitialPlayerResponse', {
                configurable: true,
                get: function() { return _ytInitialPr; },
                set: function(val) {
                    pruneAdConfig(val, 0);
                    _ytInitialPr = val;
                }
            });
        } catch (_) {}

        try {
            if (window.Response && Response.prototype && Response.prototype.json) {
                var origJson = Response.prototype.json;
                Response.prototype.json = function() {
                    var p = origJson.apply(this, arguments);
                    var reqUrl = (this && this.url) || '';
                    if (!reqUrl || reqUrl.indexOf('/youtubei/v1/player') !== -1 || reqUrl.indexOf('/youtubei/v1/next') !== -1) {
                        return p.then(function(data) {
                            pruneAdConfig(data, 0);
                            return data;
                        });
                    }
                    return p;
                };
            }
        } catch (_) {}

        try {
            if (window.JSON && typeof JSON.parse === 'function') {
                var origParse = JSON.parse;
                JSON.parse = function(text) {
                    var res = origParse.apply(this, arguments);
                    if (typeof text === 'string' && text.length < 3500000 &&
                        (text.indexOf('"adPlacements"') !== -1 ||
                         text.indexOf('"playerAds"') !== -1 ||
                         text.indexOf('"adSlots"') !== -1)) {
                        pruneAdConfig(res, 0);
                    }
                    return res;
                };
            }
        } catch (_) {}
    }

    try { installYtAdConfigPruner(); } catch (_) {}

    try {
        var bridge = document.createElement('script');
        bridge.textContent = '(' + installYtAdConfigPruner.toString() + ')();';
        var mount = function() {
            var root = document.head || document.documentElement;
            if (!root) return false;
            root.appendChild(bridge);
            bridge.remove();
            return true;
        };
        if (!mount()) {
            var obs = new MutationObserver(function() {
                if (mount()) obs.disconnect();
            });
            obs.observe(document, { childList: true, subtree: true });
        }
    } catch (_) {}
})();
