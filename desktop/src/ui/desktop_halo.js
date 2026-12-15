/* ondwave Halo (Desktop) — ambient edge glow that pulses with the real beat.
 * Beat sources: system audio loopback (Windows), tap tempo, or the default tempo.
 * Audio is analysed on this PC in real time. Nothing is recorded, stored or sent.
 */
(function () {
    'use strict';

    const STORAGE_KEY = 'fokk_halo_desktop_v1';
    const DEFAULT_STATE = {
        enabled: false,
        preset: 'cinema',
        intensity: 0.78,
        thickness: 0.95,
        speed: 1.0,
        customIdx: 0,
        tapBpm: 0,
        mediaOnly: true,
        autoSound: true
    };

    const PRESETS = [
        { id: 'cinema', label: 'Cinema Sync', baseBpm: 96, angular: 0.9 },
        { id: 'music', label: 'Music Pulse', baseBpm: 104, angular: 2.4 },
        { id: 'spectrum', label: 'Spectrum Drift', baseBpm: 88, angular: 1.3 },
        { id: 'warm', label: 'Theater Warm', baseBpm: 88, angular: 0.45 },
        { id: 'custom', label: 'Custom Glow', baseBpm: 88, angular: 1.1 }
    ];

    const CUSTOM_THEMES = [
        { name: 'Emerald Mist', primary: '#10B981', secondary: '#06B6D4' },
        { name: 'Royal Indigo', primary: '#6366F1', secondary: '#A855F7' },
        { name: 'Electric Cyan', primary: '#0EA5E9', secondary: '#2DD4BF' },
        { name: 'Sunset Ember', primary: '#EF4444', secondary: '#F59E0B' },
        { name: 'Velvet Rose', primary: '#EC4899', secondary: '#8B5CF6' },
        { name: 'Arctic Silver', primary: '#94A3B8', secondary: '#38BDF8' }
    ];

    function hexToRgb(hex) {
        const h = String(hex || '').replace('#', '');
        return [parseInt(h.slice(0, 2), 16) || 0, parseInt(h.slice(2, 4), 16) || 0, parseInt(h.slice(4, 6), 16) || 0];
    }

    function mixRgb(a, b, t) {
        return [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t];
    }

    function rgba(c, a) {
        const alpha = Math.max(0, Math.min(1, a));
        return 'rgba(' + Math.round(c[0]) + ',' + Math.round(c[1]) + ',' + Math.round(c[2]) + ',' + alpha.toFixed(3) + ')';
    }

    const PALETTES = {
        cinema: {
            top: hexToRgb('#14B8A6'), right: hexToRgb('#38BDF8'), bottom: hexToRgb('#818CF8'),
            left: hexToRgb('#34D399'), accent: hexToRgb('#2DD4BF')
        },
        music: {
            top: hexToRgb('#EC4899'), right: hexToRgb('#F59E0B'), bottom: hexToRgb('#8B5CF6'),
            left: hexToRgb('#38BDF8'), accent: hexToRgb('#F472B6')
        },
        warm: {
            top: hexToRgb('#FF9E44'), right: hexToRgb('#E8792E'), bottom: hexToRgb('#D96426'),
            left: hexToRgb('#F58E3C'), accent: hexToRgb('#FFAE5C')
        }
    };

    const SPECTRUM = {
        a1: hexToRgb('#14B8A6'), a2: hexToRgb('#818CF8'),
        b1: hexToRgb('#38BDF8'), b2: hexToRgb('#EC4899'),
        c1: hexToRgb('#6366F1'), c2: hexToRgb('#F59E0B'),
        d1: hexToRgb('#34D399'), d2: hexToRgb('#0EA5E9'),
        e1: hexToRgb('#2DD4BF'), e2: hexToRgb('#A855F7')
    };

    let state = Object.assign({}, DEFAULT_STATE);
    let canvas = null;
    let ctx = null;
    let hud = null;
    let cssW = 0;
    let cssH = 0;
    let dpr = 1;
    let rafId = 0;
    let running = false;
    let lastFrameMs = 0;
    let lastDrawMs = 0;
    let lastHudMs = 0;
    let lastPushMs = 0;
    let overlayWanted = false;
    let overlayReady = false;

    const sim = {
        phase: 0,
        beatPhase: 0,
        transientEnergy: 0,
        hitPulse: 0,
        bpm: 96,
        source: 'tempo',
        tapBpm: 0,
        tapLocked: false,
        tapTimes: [],
        bassAvg: 0,
        bassLevel: 0,
        energyLevel: 0,
        soundPresent: false,
        soundOffSince: 0,
        lastOnsetAt: 0,
        onsetTimes: [],
        detectedBpm: 0,
        mediaPlaying: false,
        mediaProbeAt: 0
    };

    let audioCtx = null;
    let analyser = null;
    let freqData = null;
    let audioSource = null;
    let audioSink = null;
    let audioStreamRef = null;
    let audioListening = false;
    let audioStarting = false;
    let audioError = '';

    function loadState() {
        let saved = null;
        try {
            saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null');
        } catch (_) {}
        state = Object.assign({}, DEFAULT_STATE, saved && typeof saved === 'object' ? saved : {});
        if (!PRESETS.some(p => p.id === state.preset)) state.preset = 'cinema';
        state.intensity = Math.max(0.2, Math.min(1, Number(state.intensity) || 0.78));
        state.thickness = Math.max(0.45, Math.min(1.5, Number(state.thickness) || 0.95));
        state.speed = Math.max(0.4, Math.min(1.8, Number(state.speed) || 1.0));
        state.customIdx = Math.max(0, Math.min(CUSTOM_THEMES.length - 1, Number(state.customIdx) || 0));
        state.tapBpm = Math.max(0, Math.min(180, Number(state.tapBpm) || 0));
        state.mediaOnly = state.mediaOnly !== false;
        state.autoSound = state.autoSound !== false;
        state.enabled = !!state.enabled;
    }

    function saveState() {
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
        } catch (_) {}
    }

    function ensureDom() {
        if (!canvas) {
            canvas = document.getElementById('haloOverlay');
            if (!canvas) {
                canvas = document.createElement('canvas');
                canvas.id = 'haloOverlay';
                document.body.appendChild(canvas);
            }
            ctx = canvas.getContext('2d');
        }
        if (!hud) {
            hud = document.getElementById('haloHud');
            if (!hud) {
                hud = document.createElement('div');
                hud.id = 'haloHud';
                document.body.appendChild(hud);
            }
        }
    }

    function resizeCanvas() {
        if (!canvas) return;
        dpr = Math.min(window.devicePixelRatio || 1, 2);
        cssW = window.innerWidth;
        cssH = window.innerHeight;
        canvas.width = Math.max(1, Math.round(cssW * dpr));
        canvas.height = Math.max(1, Math.round(cssH * dpr));
        if (ctx) ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    }

    function currentPalette() {
        if (state.preset === 'spectrum') {
            const w1 = Math.sin(sim.phase) * 0.5 + 0.5;
            const w2 = Math.cos(sim.phase * 0.75) * 0.5 + 0.5;
            return {
                top: mixRgb(SPECTRUM.a1, SPECTRUM.a2, w1),
                right: mixRgb(SPECTRUM.b1, SPECTRUM.b2, w2),
                bottom: mixRgb(SPECTRUM.c1, SPECTRUM.c2, 1 - w1),
                left: mixRgb(SPECTRUM.d1, SPECTRUM.d2, 1 - w2),
                accent: mixRgb(SPECTRUM.e1, SPECTRUM.e2, w1)
            };
        }
        if (state.preset === 'custom') {
            const theme = CUSTOM_THEMES[state.customIdx] || CUSTOM_THEMES[0];
            const primary = hexToRgb(theme.primary);
            const secondary = hexToRgb(theme.secondary);
            return {
                top: primary,
                right: mixRgb(primary, secondary, 0.5),
                bottom: secondary,
                left: mixRgb(secondary, primary, 0.5),
                accent: primary
            };
        }
        return PALETTES[state.preset] || PALETTES.cinema;
    }

    function getActiveWebviewSafe() {
        try { if (typeof getActiveWebview === 'function') return getActiveWebview(); } catch (_) {}
        return null;
    }

    async function probePageMedia() {
        const wv = getActiveWebviewSafe();
        if (!wv || typeof wv.executeJavaScript !== 'function') return false;
        try {
            const playing = await wv.executeJavaScript('(()=>{try{const els=document.querySelectorAll("video,audio");for(let i=0;i<els.length;i++){const e=els[i];if(!e.paused&&!e.ended&&e.readyState>=2&&e.currentTime>0)return true;}return false;}catch(e){return false;}})()');
            return !!playing;
        } catch (_) { return false; }
    }

    function isInFullscreen() {
        return !!(document.fullscreenElement || document.webkitFullscreenElement);
    }

    function haloShouldShow() {
        if (!state.enabled) return false;
        if (state.mediaOnly) return !!sim.mediaPlaying;
        return true;
    }

    function stepSimulation(dt, now) {
        const preset = PRESETS.find(p => p.id === state.preset) || PRESETS[0];

        if (audioListening && analyser && freqData) {
            analyser.getByteFrequencyData(freqData);
            let bass = 0;
            for (let i = 1; i <= 4 && i < freqData.length; i++) bass += freqData[i];
            bass /= 4;
            let total = 0;
            const topBin = Math.min(freqData.length, 96);
            for (let i = 1; i < topBin; i++) total += freqData[i];
            total /= Math.max(1, topBin - 1);

            sim.bassLevel = bass;
            sim.energyLevel = total;
            sim.bassAvg = sim.bassAvg * 0.90 + bass * 0.10;
            const flux = bass - sim.bassAvg;
            const present = sim.bassAvg > 4 || total > 3;

            if (present) {
                sim.soundOffSince = 0;
                sim.soundPresent = true;
            } else {
                if (!sim.soundOffSince) sim.soundOffSince = now;
                if (now - sim.soundOffSince > 1500) {
                    sim.soundPresent = false;
                    sim.detectedBpm = 0;
                    sim.onsetTimes.length = 0;
                }
            }

            if (present) {
                const threshold = Math.max(7, sim.bassAvg * 0.18);
                if (flux > threshold && bass > 14 && now - sim.lastOnsetAt > 120) {
                    sim.lastOnsetAt = now;
                    sim.hitPulse = Math.max(sim.hitPulse, 1);
                    sim.beatPhase = 0;
                    sim.onsetTimes.push(now);
                    while (sim.onsetTimes.length > 8) sim.onsetTimes.shift();
                    while (sim.onsetTimes.length > 2 && now - sim.onsetTimes[0] > 3500) sim.onsetTimes.shift();
                    const n = sim.onsetTimes.length;
                    if (n >= 4) {
                        const gaps = [];
                        for (let i = 1; i < n; i++) gaps.push(sim.onsetTimes[i] - sim.onsetTimes[i - 1]);
                        gaps.sort((a, b) => a - b);
                        const median = gaps[Math.floor(gaps.length / 2)];
                        let bpm = 60000 / median;
                        while (bpm > 180) bpm /= 2;
                        while (bpm < 60) bpm *= 2;
                        let err = 0;
                        for (let i = 0; i < gaps.length; i++) err += Math.abs(gaps[i] - median) / median;
                        err /= gaps.length;
                        if (err < 0.25 && bpm >= 60 && bpm <= 180) {
                            sim.detectedBpm = sim.detectedBpm > 0 ? sim.detectedBpm * 0.6 + bpm * 0.4 : bpm;
                        }
                    }
                }
                const live = Math.min(1, Math.max(0, (bass - 10) / 70));
                sim.transientEnergy = Math.max(sim.transientEnergy, live * 0.55);
            }
        }

        sim.transientEnergy *= Math.exp(-dt / 0.20);
        sim.hitPulse *= Math.exp(-dt / 0.13);
        if (sim.transientEnergy < 0.002) sim.transientEnergy = 0;
        if (sim.hitPulse < 0.002) sim.hitPulse = 0;

        const useTap = sim.tapLocked && sim.tapBpm >= 60 && sim.tapBpm <= 180;
        const useAudioTempo = !useTap && audioListening && sim.soundPresent && sim.detectedBpm >= 60 && sim.detectedBpm <= 180;
        const bpm = useTap ? sim.tapBpm : (useAudioTempo ? sim.detectedBpm : preset.baseBpm);
        if (useTap) sim.source = 'tap';
        else if (audioListening && sim.soundPresent) sim.source = 'sound';
        else sim.source = 'tempo';
        sim.bpm = bpm;

        sim.beatPhase = (sim.beatPhase + (bpm / 60) * dt) % 1;
        sim.phase = (sim.phase + preset.angular * state.speed * dt) % (Math.PI * 2);
    }

    function bloom(cx, cy, r, col, alpha) {
        if (r <= 1 || alpha <= 0) return;
        const g = ctx.createRadialGradient(cx, cy, 0, cx, cy, r);
        g.addColorStop(0, rgba(col, alpha / 255));
        g.addColorStop(1, rgba(col, 0));
        ctx.fillStyle = g;
        ctx.beginPath();
        ctx.arc(cx, cy, r, 0, Math.PI * 2);
        ctx.fill();
    }

    function drawGlow() {
        if (!ctx) return;
        const w = cssW;
        const h = cssH;
        ctx.clearRect(0, 0, w, h);
        if (w <= 8 || h <= 8) return;

        if (!haloShouldShow()) { ctx.clearRect(0, 0, w, h); return; }
        const pal = currentPalette();
        const p = 1 - sim.beatPhase;
        let beatPunch;
        if (state.preset === 'music') beatPunch = p * p * p;
        else if (state.preset === 'cinema') beatPunch = p * p * 0.72;
        else if (state.preset === 'custom') beatPunch = p * p * 0.76;
        else if (state.preset === 'warm') beatPunch = p * p * 0.42;
        else beatPunch = p * p * 0.60;

        const liveEnergy = Math.max(0, Math.min(1.45, sim.transientEnergy * 0.85 + sim.hitPulse));
        const breath = 0.93 + 0.07 * Math.sin(sim.phase);
        const beatScale = sim.source === 'tempo' ? 0.45 : 1.0;
        const scaledBeat = beatPunch * beatScale;
        const pulseFactor = Math.max(0.65, Math.min(2.05, breath + scaledBeat * 0.40 + liveEnergy * 0.44));
        const baseDepth = Math.min(w, h) * 0.14 * state.thickness * (1 + 0.42 * scaledBeat + 0.44 * liveEnergy);
        const alphaScale = state.intensity * pulseFactor;
        const primaryAlpha = Math.max(20, Math.min(235, Math.round(150 * alphaScale)));

        // Banded inward falloff along all four edges.
        const bands = 8;
        const bandH = Math.max(0.5, baseDepth / bands);
        for (let i = 0; i < bands; i++) {
            const t = i / (bands - 1);
            const falloff = (1 - t) * (1 - t);
            const a = Math.round(primaryAlpha * falloff);
            if (a <= 0) continue;
            const start = i * bandH;
            const end = (i + 1) * bandH;
            ctx.fillStyle = rgba(pal.top, a / 255);
            ctx.fillRect(0, start, w, end - start);
            ctx.fillStyle = rgba(pal.bottom, a / 255);
            ctx.fillRect(0, h - end, w, end - start);
            ctx.fillStyle = rgba(pal.left, a / 255);
            ctx.fillRect(start, 0, end - start, h);
            ctx.fillStyle = rgba(pal.right, a / 255);
            ctx.fillRect(w - end, 0, end - start, h);
        }

        // Thin bright rim line on the very edge.
        const rimAlpha = Math.max(20, Math.min(255, Math.round(primaryAlpha * 0.85 + 90 * liveEnergy + 60 * scaledBeat)));
        const rimColor = mixRgb(pal.accent, [255, 255, 255], 0.35);
        const rimThickness = 1.6;
        ctx.fillStyle = rgba(rimColor, rimAlpha / 255);
        ctx.fillRect(0, 0, w, rimThickness);
        ctx.fillRect(0, h - rimThickness, w, rimThickness);
        ctx.fillRect(0, 0, rimThickness, h);
        ctx.fillRect(w - rimThickness, 0, rimThickness, h);

        sim._lastFrame = { primaryAlpha: primaryAlpha, baseDepth: baseDepth, rimAlpha: rimAlpha, liveEnergy: liveEnergy, top: pal.top, right: pal.right, bottom: pal.bottom, left: pal.left, accent: pal.accent };
        // Soft corner blooms.
        const cornerRadius = baseDepth * 1.6;
        const cornerAlpha = Math.max(8, Math.min(140, Math.round(primaryAlpha * (0.45 + 0.25 * liveEnergy))));
        bloom(0, 0, cornerRadius, mixRgb(pal.top, pal.left, 0.5), cornerAlpha);
        bloom(w, 0, cornerRadius, mixRgb(pal.top, pal.right, 0.5), cornerAlpha);
        bloom(0, h, cornerRadius, mixRgb(pal.bottom, pal.left, 0.5), cornerAlpha);
        bloom(w, h, cornerRadius, mixRgb(pal.bottom, pal.right, 0.5), cornerAlpha);
    }

    function tick(now) {
        if (!running) return;
        rafId = requestAnimationFrame(tick);
        if (now - lastDrawMs < 30) return;
        const dt = Math.min(0.066, Math.max(0.004, (now - lastFrameMs) / 1000));
        lastFrameMs = now;
        lastDrawMs = now;
        stepSimulation(dt, now);
        maybePushOverlayFrame(now);
        if (state.enabled && now - sim.mediaProbeAt > 600) { sim.mediaProbeAt = now; probePageMedia().then((v) => { sim.mediaPlaying = v; }); }
        drawGlow();
        if (hud && now - lastHudMs >= 250) {
            lastHudMs = now;
            hud.textContent = 'Halo · ' + statusText();
        }
    }

    function overlayPalette() {
        const pal = currentPalette();
        return { top: pal.top, right: pal.right, bottom: pal.bottom, left: pal.left, accent: pal.accent };
    }
    function maybePushOverlayFrame(now) {
        if (!overlayWanted) return;
        if (now - lastPushMs < 33) return;
        lastPushMs = now;
        try {
            const ipc = window.require ? window.require('electron').ipcRenderer : null;
            if (!ipc) return;
            const show = haloShouldShow();
            const f = sim._lastFrame;
            const payload = show && f ? {
                show: true,
                pal: { top: f.top, right: f.right, bottom: f.bottom, left: f.left, accent: f.accent },
                primaryAlpha: f.primaryAlpha,
                baseDepth: f.baseDepth,
                rimAlpha: f.rimAlpha,
                liveEnergy: f.liveEnergy
            } : { show: false };
            ipc.send('fokk-halo-overlay-frame', payload);
        } catch (_) {}
    }
    function setOverlayWanted(want) {
        overlayWanted = !!want;
        try {
            const ipc = window.require ? window.require('electron').ipcRenderer : null;
            if (ipc) ipc.send('fokk-halo-overlay-set', overlayWanted);
        } catch (_) {}
    }
    function statusText() {
        if (!state.enabled) return 'Off';
        if (state.mediaOnly && !sim.mediaPlaying) return 'Waiting for media to play';
        if (sim.tapLocked && sim.tapBpm >= 60 && sim.tapBpm <= 180) {
            return Math.round(sim.tapBpm) + ' BPM · Tap';
        }
        if (audioListening) {
            if (sim.soundPresent) {
                if (sim.detectedBpm >= 60) return Math.round(sim.detectedBpm) + ' BPM · Sound';
                return 'Sound · ' + Math.round(sim.bpm) + ' BPM';
            }
            return 'Listening for sound...';
        }
        return Math.round(sim.bpm || 96) + ' BPM · Tempo';
    }

    function ensureAudio() {
        if (audioListening || audioStarting) return;
        startAudioCapture().catch(() => {});
    }

    function enableGlow() {
        state.enabled = true;
        saveState();
        ensureDom();
        document.body.classList.add('halo-active');
        setOverlayWanted(true);
        resizeCanvas();
        if (state.autoSound) ensureAudio();
        if (!running) {
            running = true;
            lastFrameMs = performance.now();
            lastDrawMs = 0;
            lastHudMs = 0;
            rafId = requestAnimationFrame(tick);
        }
        refreshPanel();
    }

    function disableGlow() {
        state.enabled = false;
        saveState();
        running = false;
        if (rafId) cancelAnimationFrame(rafId);
        rafId = 0;
        document.body.classList.remove('halo-active');
        setOverlayWanted(false);
        stopAudioCapture();
        if (ctx) {
            ctx.clearRect(0, 0, cssW, cssH);
            ctx.setTransform(1, 0, 0, 1, 0, 0);
            ctx.clearRect(0, 0, canvas.width, canvas.height);
            ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
        }
        refreshPanel();
    }

    function toggleGlow() {
        if (state.enabled) disableGlow();
        else enableGlow();
    }

    async function startAudioCapture() {
        if (audioListening || audioStarting) return;
        audioStarting = true;
        audioError = '';
        refreshPanel();
        try {
            if (!navigator.mediaDevices || typeof navigator.mediaDevices.getDisplayMedia !== 'function') {
                throw new Error('Audio capture is not available in this build.');
            }
            const stream = await navigator.mediaDevices.getDisplayMedia({ video: true, audio: true });
            const audioTracks = stream.getAudioTracks();
            if (!audioTracks.length) {
                stream.getTracks().forEach(t => { try { t.stop(); } catch (_) {} });
                throw new Error('No system audio track. Check the Windows sound output device.');
            }
            const audioOnly = new MediaStream(audioTracks);
            const AudioCtor = window.AudioContext || window.webkitAudioContext;
            audioCtx = new AudioCtor();
            if (audioCtx.state === 'suspended') {
                try { await audioCtx.resume(); } catch (_) {}
            }
            audioSource = audioCtx.createMediaStreamSource(audioOnly);
            analyser = audioCtx.createAnalyser();
            analyser.fftSize = 1024;
            analyser.smoothingTimeConstant = 0.2;
            freqData = new Uint8Array(analyser.frequencyBinCount);
            audioSink = audioCtx.createGain();
            audioSink.gain.value = 0;
            audioSource.connect(analyser);
            analyser.connect(audioSink);
            audioSink.connect(audioCtx.destination);
            // Screen video is not needed; stop it right away and never read it.
            stream.getVideoTracks().forEach(t => { try { t.stop(); } catch (_) {} });
            audioStreamRef = audioOnly;
            audioListening = true;
            sim.bassAvg = 0;
            sim.soundPresent = false;
            sim.soundOffSince = 0;
            sim.detectedBpm = 0;
            sim.onsetTimes.length = 0;
            sim.lastOnsetAt = 0;
        } catch (err) {
            audioError = (err && err.message) ? err.message : 'Could not start system audio capture.';
            stopAudioCapture();
        } finally {
            audioStarting = false;
            refreshPanel();
        }
    }

    function stopAudioCapture() {
        audioListening = false;
        try { if (audioSource) audioSource.disconnect(); } catch (_) {}
        try { if (analyser) analyser.disconnect(); } catch (_) {}
        try { if (audioSink) audioSink.disconnect(); } catch (_) {}
        try { if (audioStreamRef) audioStreamRef.getTracks().forEach(t => t.stop()); } catch (_) {}
        try { if (audioCtx) audioCtx.close(); } catch (_) {}
        audioSource = null;
        analyser = null;
        audioSink = null;
        audioStreamRef = null;
        audioCtx = null;
        freqData = null;
        sim.bassAvg = 0;
        sim.bassLevel = 0;
        sim.energyLevel = 0;
        sim.soundPresent = false;
        sim.soundOffSince = 0;
        sim.detectedBpm = 0;
        sim.onsetTimes.length = 0;
        refreshPanel();
    }

    function tapBeat() {
        const now = performance.now();
        if (sim.tapTimes.length && now - sim.tapTimes[sim.tapTimes.length - 1] > 2500) sim.tapTimes.length = 0;
        sim.tapTimes.push(now);
        if (sim.tapTimes.length > 8) sim.tapTimes.shift();
        const n = sim.tapTimes.length;
        if (n >= 4) {
            const avg = (sim.tapTimes[n - 1] - sim.tapTimes[0]) / (n - 1);
            if (avg >= 250 && avg <= 1500) {
                let bpm = 60000 / avg;
                while (bpm > 180) bpm /= 2;
                while (bpm < 60) bpm *= 2;
                sim.tapBpm = bpm;
                sim.tapLocked = true;
                state.tapBpm = bpm;
                saveState();
                sim.beatPhase = 0;
                sim.hitPulse = Math.max(sim.hitPulse, 0.55);
            }
        }
        refreshPanel();
        return n;
    }

    function clearTapLock() {
        sim.tapLocked = false;
        sim.tapBpm = 0;
        sim.tapTimes.length = 0;
        state.tapBpm = 0;
        saveState();
        refreshPanel();
    }

    function openPanel() {
        const modal = document.getElementById('featureHubModal');
        const title = document.getElementById('featureModalTitle');
        const body = document.getElementById('featureModalBody');
        if (!modal || !title || !body) return;
        title.textContent = 'ondwave Halo — Beat Glow';
        body.innerHTML = `
            <div class="halo-panel">
                <div class="modal-form-group">
                    <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;">
                        <div>
                            <label class="modal-form-label" style="margin:0;">ondwave Halo</label>
                            <span class="modal-form-sub" style="margin:0;">Soft edge glow that punches on every beat</span>
                        </div>
                        <button class="modal-btn" id="haloEnableBtn" type="button">Turn On</button>
                    </div>
                </div>
                <div class="modal-form-group">
                    <label class="modal-form-label" for="haloPresetSelect">Preset</label>
                    <select class="modal-select" id="haloPresetSelect">
                        <option value="cinema">Cinema Sync</option>
                        <option value="music">Music Pulse</option>
                        <option value="spectrum">Spectrum Drift</option>
                        <option value="warm">Theater Warm</option>
                        <option value="custom">Custom Glow</option>
                    </select>
                </div>
                <div class="modal-form-group" id="haloCustomWrap">
                    <label class="modal-form-label" for="haloCustomSelect">Custom colors</label>
                    <select class="modal-select" id="haloCustomSelect"></select>
                </div>
                <div class="modal-form-group">
                    <label class="modal-form-label" for="haloIntensityRange">Brightness: <span id="haloIntensityValue">78%</span></label>
                    <input type="range" id="haloIntensityRange" min="20" max="100" step="1" style="width:100%;">
                </div>
                <div class="modal-form-group">
                    <label class="modal-form-label" for="haloThicknessRange">Glow width: <span id="haloThicknessValue">95%</span></label>
                    <input type="range" id="haloThicknessRange" min="45" max="150" step="1" style="width:100%;">
                </div>
                <div class="modal-form-group">
                    <label class="modal-form-label" for="haloSpeedRange">Speed: <span id="haloSpeedValue">1.00x</span></label>
                    <input type="range" id="haloSpeedRange" min="40" max="180" step="5" style="width:100%;">
                </div>
                <div class="modal-form-group">
                    <label class="modal-form-label">Beat source</label>
                    <div style="display:flex;gap:8px;flex-wrap:wrap;">
                        <button class="modal-btn secondary" id="haloAudioBtn" type="button">Hear PC sound beats</button>
                        <button class="modal-btn secondary" id="haloTapBtn" type="button">Tap to beat</button>
                        <button class="modal-btn secondary" id="haloTapClearBtn" type="button">Clear tap lock</button>
                    </div>
                    <label style="display:flex;gap:8px;align-items:center;font-size:12px;color:var(--text-secondary);margin-top:8px;"><input type="checkbox" id="haloMediaOnlyChk"> Glow only while media plays (recommended)</label>
                    <label style="display:flex;gap:8px;align-items:center;font-size:12px;color:var(--text-secondary);margin-top:4px;"><input type="checkbox" id="haloAutoSoundChk"> Hear PC sound beats automatically when Halo turns on</label>
                    <div class="halo-status-line" id="haloHubStatus">Halo is off.</div>
                </div>
                <p class="halo-note">Sound is analysed on this PC only while Halo is on. Nothing is recorded, stored or sent. On Windows the beat comes from the system sound output (loopback). If sound beats are hard to hear, use Tap to beat for an exact lock.</p>
            </div>
        `;

        const customSel = document.getElementById('haloCustomSelect');
        if (customSel) {
            customSel.innerHTML = CUSTOM_THEMES.map((t, i) => `<option value="${i}">${t.name}</option>`).join('');
        }
        const mediaChk = document.getElementById('haloMediaOnlyChk');
        if (mediaChk) { mediaChk.checked = state.mediaOnly; mediaChk.onchange = () => { state.mediaOnly = mediaChk.checked; saveState(); refreshPanel(); }; }
        const autoChk = document.getElementById('haloAutoSoundChk');
        if (autoChk) { autoChk.checked = state.autoSound; autoChk.onchange = () => { state.autoSound = autoChk.checked; saveState(); if (state.autoSound && state.enabled) ensureAudio(); refreshPanel(); }; }
        const enableBtn = document.getElementById('haloEnableBtn');
        if (enableBtn) enableBtn.onclick = () => toggleGlow();
        const presetSel = document.getElementById('haloPresetSelect');
        if (presetSel) {
            presetSel.onchange = () => {
                state.preset = presetSel.value;
                saveState();
                refreshPanel();
            };
        }
        if (customSel) {
            customSel.onchange = () => {
                state.customIdx = parseInt(customSel.value, 10) || 0;
                saveState();
                refreshPanel();
            };
        }
        const intensity = document.getElementById('haloIntensityRange');
        if (intensity) {
            intensity.oninput = () => {
                state.intensity = Math.max(0.2, Math.min(1, (parseInt(intensity.value, 10) || 78) / 100));
                saveState();
                refreshPanel();
            };
        }
        const thickness = document.getElementById('haloThicknessRange');
        if (thickness) {
            thickness.oninput = () => {
                state.thickness = Math.max(0.45, Math.min(1.5, (parseInt(thickness.value, 10) || 95) / 100));
                saveState();
                refreshPanel();
            };
        }
        const speed = document.getElementById('haloSpeedRange');
        if (speed) {
            speed.oninput = () => {
                state.speed = Math.max(0.4, Math.min(1.8, (parseInt(speed.value, 10) || 100) / 100));
                saveState();
                refreshPanel();
            };
        }
        const audioBtn = document.getElementById('haloAudioBtn');
        if (audioBtn) {
            audioBtn.onclick = async () => {
                if (audioListening) {
                    stopAudioCapture();
                    showToastSafe('System sound beats off');
                } else {
                    await startAudioCapture();
                    if (audioListening) showToastSafe('Listening to PC sound for beats');
                    else if (audioError) showToastSafe(audioError);
                }
            };
        }
        const tapBtn = document.getElementById('haloTapBtn');
        if (tapBtn) tapBtn.onclick = () => tapBeat();
        const tapClear = document.getElementById('haloTapClearBtn');
        if (tapClear) tapClear.onclick = () => clearTapLock();

        refreshPanel();
        modal.classList.remove('hidden');
    }

    function refreshPanel() {
        if (!document.getElementById('haloEnableBtn')) return;
        const enableBtn = document.getElementById('haloEnableBtn');
        const presetSel = document.getElementById('haloPresetSelect');
        const customWrap = document.getElementById('haloCustomWrap');
        const customSel = document.getElementById('haloCustomSelect');
        const intensity = document.getElementById('haloIntensityRange');
        const thickness = document.getElementById('haloThicknessRange');
        const speed = document.getElementById('haloSpeedRange');
        const intensityVal = document.getElementById('haloIntensityValue');
        const thicknessVal = document.getElementById('haloThicknessValue');
        const speedVal = document.getElementById('haloSpeedValue');
        const audioBtn = document.getElementById('haloAudioBtn');
        const tapBtn = document.getElementById('haloTapBtn');
        const tapClear = document.getElementById('haloTapClearBtn');
        const status = document.getElementById('haloHubStatus');

        if (enableBtn) enableBtn.textContent = state.enabled ? 'Turn Off' : 'Turn On';
        if (presetSel) presetSel.value = state.preset;
        if (customWrap) customWrap.style.display = state.preset === 'custom' ? 'block' : 'none';
        if (customSel) customSel.value = String(state.customIdx);
        if (intensity) intensity.value = String(Math.round(state.intensity * 100));
        if (thickness) thickness.value = String(Math.round(state.thickness * 100));
        if (speed) speed.value = String(Math.round(state.speed * 100));
        if (intensityVal) intensityVal.textContent = Math.round(state.intensity * 100) + '%';
        if (thicknessVal) thicknessVal.textContent = Math.round(state.thickness * 100) + '%';
        if (speedVal) speedVal.textContent = state.speed.toFixed(2) + 'x';
        if (audioBtn) {
            audioBtn.textContent = audioStarting
                ? 'Starting...'
                : (audioListening ? 'Stop PC sound beats' : 'Hear PC sound beats');
            audioBtn.disabled = audioStarting;
        }
        if (tapBtn) {
            const n = sim.tapTimes.length;
            tapBtn.textContent = sim.tapLocked
                ? 'Tap again to re-lock'
                : (n > 0 && n < 4 ? `Tap to beat (${n}/4)` : 'Tap to beat');
        }
        if (tapClear) tapClear.style.display = sim.tapLocked ? '' : 'none';
        if (status) {
            if (!state.enabled) {
                status.textContent = 'Halo is off.';
            } else {
                let text = 'On · ' + statusText();
                if (audioStarting) text += ' · starting sound...';
                else if (audioError) text += ' · ' + audioError;
                status.textContent = text;
            }
        }
    }

    function showToastSafe(msg) {
        try {
            if (typeof showToast === 'function') showToast(msg);
        } catch (_) {}
    }

    function init() {
        loadState();
        ensureDom();
        if (state.tapBpm >= 60 && state.tapBpm <= 180) {
            sim.tapBpm = state.tapBpm;
            sim.tapLocked = true;
        } else {
            sim.tapBpm = 0;
            sim.tapLocked = false;
        }
        window.addEventListener('resize', () => {
            if (running) resizeCanvas();
        });
        const onFsChange = () => { resizeCanvas(); probePageMedia().then((v) => { sim.mediaPlaying = v; }); document.body.classList.toggle('halo-fullscreen', isInFullscreen()); refreshPanel(); };
        document.addEventListener('fullscreenchange', onFsChange);
        document.addEventListener('webkitfullscreenchange', onFsChange);
        setInterval(() => { const v = isInFullscreen(); if (document.body.classList.contains('halo-fullscreen') !== v) document.body.classList.toggle('halo-fullscreen', v); }, 300);
        if (state.enabled) enableGlow();
        // Keep the open panel status line fresh while Halo is on.
        setInterval(() => {
            if (document.getElementById('haloHubStatus')) refreshPanel();
        }, 400);
    }

    window.DesktopHalo = {
        openPanel: openPanel,
        enable: enableGlow,
        disable: disableGlow,
        toggle: toggleGlow,
        tapBeat: tapBeat,
        isEnabled: () => !!state.enabled,
        probeMedia: probePageMedia,
        isMediaPlaying: () => !!sim.mediaPlaying,
        isShowing: haloShouldShow,
        startSound: startAudioCapture,
        setOverlay: setOverlayWanted,
        overlayWantedNow: () => !!overlayWanted
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();
