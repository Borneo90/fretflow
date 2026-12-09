/**
 * FretFlow Web Audio Engine
 * Direct port of AcousticGuitarSynth + AcousticDrumSynth + Humanized Strumming Engine
 * Zero external audio downloads (<20 KB code) — instant load on iPhone, Android, and laptops.
 */
window.FretFlowAudio = (function () {
  "use strict";

  var SAMPLE_RATE = 44100;
  var OPEN_HZ = { 6: 82.4069, 5: 110.0, 4: 146.8324, 3: 195.9977, 2: 246.9417, 1: 329.6276 };
  var CHROMATIC = ["C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"];
  var OPEN_SEMI = { 6: 4, 5: 9, 4: 2, 3: 7, 2: 11, 1: 4 };

  var ctx = null;
  var noteBufferCache = {};
  var drumBufferCache = null;
  var activeStringSources = {}; // stringNumber -> [{ src, gain }] for gentle natural damping

  // Groove scheduler state
  var grooveTimer = null;
  var grooveCfg = null;
  var grooveNextTime = 0;
  var grooveInCountIn = true;
  var grooveCountBeatsLeft = 4;
  var grooveSub = 0;
  var grooveChordIdx = 0;
  var grooveCompletedCycles = 0;
  var demoTimeouts = [];

  function ensureContext() {
    if (!ctx) {
      var AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return null;
      ctx = new AC({ sampleRate: SAMPLE_RATE });
    }
    if (ctx.state === "suspended" && ctx.resume) {
      ctx.resume();
    }
    if (!drumBufferCache) {
      drumBufferCache = buildDrumBuffers(ctx);
    }
    return ctx;
  }

  function noteNameFor(stringNumber, fret) {
    var base = OPEN_SEMI[stringNumber];
    if (base === undefined) return "";
    return CHROMATIC[(base + fret) % 12];
  }

  function chordFretForString(chord, stringNumber) {
    if (!chord) return 0;
    for (var i = 0; i < chord.markers.length; i++) {
      if (chord.markers[i].stringNumber === stringNumber) return chord.markers[i].fret;
    }
    var barres = chord.barres || [];
    for (var b = 0; b < barres.length; b++) {
      var lo = Math.min(barres[b].fromString, barres[b].toString);
      var hi = Math.max(barres[b].fromString, barres[b].toString);
      if (stringNumber >= lo && stringNumber <= hi) return barres[b].fret;
    }
    return 0;
  }

  function activeStringsLowToHigh(chord) {
    if (!chord) return [];
    var muted = {};
    (chord.mutedStrings || []).forEach(function (s) { muted[s] = true; });
    var out = [];
    for (var s = 6; s >= 1; s--) {
      if (!muted[s]) out.push(s);
    }
    return out;
  }

  // Deterministic PRNG for consistent warm guitar timbre
  function makeRng(seed) {
    var s = seed >>> 0;
    return function () {
      s = (1664525 * s + 1013904223) >>> 0;
      return (s / 4294967296) * 2.0 - 1.0;
    };
  }

  // 2nd-order Audio EQ Cookbook Biquad Filter
  function Biquad(b0, b1, b2, a1, a2) {
    this.b0 = b0; this.b1 = b1; this.b2 = b2; this.a1 = a1; this.a2 = a2;
    this.x1 = 0; this.x2 = 0; this.y1 = 0; this.y2 = 0;
  }
  Biquad.prototype.process = function (x) {
    var y = this.b0 * x + this.b1 * this.x1 + this.b2 * this.x2 - this.a1 * this.y1 - this.a2 * this.y2;
    this.x2 = this.x1; this.x1 = x;
    this.y2 = this.y1; this.y1 = y;
    return y;
  };
  function peakingEq(sr, freq, q, gainDb) {
    var A = Math.pow(10, gainDb / 40);
    var w0 = (2 * Math.PI * freq) / sr;
    var c = Math.cos(w0), alpha = Math.sin(w0) / (2 * q);
    var a0 = 1 + alpha / A;
    return new Biquad((1 + alpha * A) / a0, (-2 * c) / a0, (1 - alpha * A) / a0, (-2 * c) / a0, (1 - alpha / A) / a0);
  }
  function lowPassEq(sr, freq, q) {
    var w0 = (2 * Math.PI * freq) / sr;
    var c = Math.cos(w0), alpha = Math.sin(w0) / (2 * q);
    var a0 = 1 + alpha;
    return new Biquad((1 - c) / (2 * a0), (1 - c) / a0, (1 - c) / (2 * a0), (-2 * c) / a0, (1 - alpha) / a0);
  }
  function highPassEq(sr, freq, q) {
    var w0 = (2 * Math.PI * freq) / sr;
    var c = Math.cos(w0), alpha = Math.sin(w0) / (2 * q);
    var a0 = 1 + alpha;
    return new Biquad((1 + c) / (2 * a0), -(1 + c) / a0, (1 + c) / (2 * a0), (-2 * c) / a0, (1 - alpha) / a0);
  }

  function getOrRenderNoteBuffer(audioCtx, stringNumber, fret) {
    var key = stringNumber + "_" + fret;
    if (noteBufferCache[key]) return noteBufferCache[key];

    var sr = audioCtx.sampleRate;
    var freq = (OPEN_HZ[stringNumber] || 110.0) * Math.pow(2.0, fret / 12.0);
    var totalSamples = Math.floor(sr * 2.1);
    var isWound = stringNumber >= 4;
    var brightnessMap = { 6: 0.44, 5: 0.47, 4: 0.50, 3: 0.54, 2: 0.58, 1: 0.61 };
    var decayMap = { 6: 0.9978, 5: 0.9975, 4: 0.9971, 3: 0.9966, 2: 0.9961, 1: 0.9956 };
    var brightness = brightnessMap[stringNumber] || 0.55;
    var decayFactor = decayMap[stringNumber] || 0.9965;
    var lowpassS = Math.max(0.28, Math.min(0.58, 1.0 - brightness));

    var exactPeriod = sr / freq;
    var delayLen = Math.max(16, Math.floor(exactPeriod - lowpassS - 0.5));
    var frac = (exactPeriod - lowpassS) - delayLen;
    if (frac < 0.25) { delayLen -= 1; frac += 1.0; }
    var allpassC = (1.0 - frac) / (1.0 + frac);

    var rng = makeRng(stringNumber * 1009 + fret * 97 + 42);
    var rawNoise = new Float64Array(delayLen);
    var delayLine = new Float64Array(delayLen);
    var pinkState = 0;
    var i;
    for (i = 0; i < delayLen; i++) {
      pinkState = 0.84 * pinkState + 0.16 * rng();
      var pos = i / delayLen;
      var tri = pos < 0.28 ? (pos / 0.28) : ((1.0 - pos) / 0.72);
      rawNoise[i] = pinkState * 0.55 + (tri * 2.0 - 1.0) * (isWound ? 0.55 : 0.42);
    }

    var pickPos = Math.max(0.18, Math.min(0.28, 0.20 + (stringNumber - 1) * 0.012));
    var pickDelay = Math.max(2, Math.min(delayLen - 1, Math.floor(delayLen * pickPos)));
    var mean = 0;
    for (i = 0; i < delayLen; i++) {
      var del = i >= pickDelay ? rawNoise[i - pickDelay] : 0;
      delayLine[i] = rawNoise[i] - 0.72 * del;
      mean += delayLine[i];
    }
    mean /= delayLen;
    for (i = 0; i < delayLen; i++) delayLine[i] -= mean;
    for (var pass = 0; pass < 2; pass++) {
      var prev = delayLine[delayLen - 1];
      for (i = 0; i < delayLen; i++) {
        var sm = 0.52 * delayLine[i] + 0.48 * prev;
        prev = sm;
        delayLine[i] = sm;
      }
    }

    var airMode = peakingEq(sr, 110, 2.6, 3.8);
    var topMode = peakingEq(sr, 220, 2.8, 3.2);
    var midMode = peakingEq(sr, 420, 2.2, 1.6);
    var harshCut = peakingEq(sr, 2300, 1.2, -3.2);
    var silkLp = lowPassEq(sr, 3100, 0.707);

    var writePtr = 0, prevLp = 0, prevApIn = 0, prevApOut = 0, dcIn = 0, dcOut = 0;
    var attackSamples = Math.max(1, Math.floor(sr * 0.0075));
    var fadeStart = Math.floor(totalSamples * 0.78);
    var fadeLen = Math.max(1, totalSamples - fadeStart);
    var temp = new Float32Array(totalSamples);
    var peak = 0.0001;

    for (var n = 0; n < totalSamples; n++) {
      var cur = delayLine[writePtr];
      var lpOut = ((1.0 - lowpassS) * cur + lowpassS * prevLp) * decayFactor;
      prevLp = cur;
      var apOut = allpassC * lpOut + prevApIn - allpassC * prevApOut;
      prevApIn = lpOut;
      prevApOut = apOut;
      delayLine[writePtr] = apOut;
      writePtr = (writePtr + 1) % delayLen;

      var s = silkLp.process(harshCut.process(midMode.process(topMode.process(airMode.process(cur)))));
      var dc = s - dcIn + 0.995 * dcOut;
      dcIn = s; dcOut = dc;

      var env = 1.0;
      if (n < attackSamples) {
        var tA = n / attackSamples;
        env *= tA * tA * (3.0 - 2.0 * tA);
      }
      if (n > fadeStart) {
        var tF = (n - fadeStart) / fadeLen;
        env *= (1.0 - tF) * (1.0 - tF);
      }
      var val = dc * env;
      temp[n] = val;
      var av = Math.abs(val);
      if (av > peak) peak = av;
    }

    var targetGain = { 6: 0.48, 5: 0.46, 4: 0.44, 3: 0.41, 2: 0.39, 1: 0.37 }[stringNumber] || 0.42;
    var scale = targetGain / peak;
    var audioBuf = audioCtx.createBuffer(1, totalSamples, sr);
    var ch = audioBuf.getChannelData(0);
    for (var k = 0; k < totalSamples; k++) ch[k] = temp[k] * scale;

    noteBufferCache[key] = audioBuf;
    return audioBuf;
  }

  function buildDrumBuffers(audioCtx) {
    var sr = audioCtx.sampleRate;
    function mkBuf(lenSec, fn) {
      var len = Math.floor(sr * lenSec);
      var b = audioCtx.createBuffer(1, len, sr);
      fn(b.getChannelData(0), len, sr);
      return b;
    }

    var kick = mkBuf(0.28, function (ch, len) {
      var phase = 0;
      for (var i = 0; i < len; i++) {
        var t = i / sr;
        phase += (2 * Math.PI * (50 + 98 * Math.exp(-t * 36))) / sr;
        var body = Math.sin(phase) * Math.exp(-t * 12.5);
        var click = Math.sin(2 * Math.PI * 2100 * t) * Math.exp(-t * 220) * 0.22;
        ch[i] = (body + click) * Math.min(1, i / (sr * 0.002)) * 0.68;
      }
    });

    var snare = mkBuf(0.22, function (ch, len) {
      var rng = makeRng(1337), hp = highPassEq(sr, 1100, 0.75), lp = lowPassEq(sr, 6200, 0.8), phase = 0;
      for (var i = 0; i < len; i++) {
        var t = i / sr;
        phase += (2 * Math.PI * (185 + 45 * Math.exp(-t * 45))) / sr;
        var shell = Math.sin(phase) * Math.exp(-t * 20) * 0.45;
        var wire = lp.process(hp.process(rng())) * Math.exp(-t * 19) * 0.65;
        ch[i] = (shell + wire) * Math.min(1, i / (sr * 0.0015)) * 0.56;
      }
    });

    var hat = mkBuf(0.065, function (ch, len) {
      var rng = makeRng(9001), hp = highPassEq(sr, 6400, 0.8);
      for (var i = 0; i < len; i++) {
        var t = i / sr;
        var metal = (Math.sin(2 * Math.PI * 7350 * t) + Math.sin(2 * Math.PI * 9820 * t)) * 0.14;
        ch[i] = (hp.process(rng()) * 0.85 + metal) * Math.exp(-t * 62) * Math.min(1, i / (sr * 0.001)) * 0.24;
      }
    });

    var shaker = mkBuf(0.075, function (ch, len) {
      var rng = makeRng(5150), hp = highPassEq(sr, 4200, 0.7), lp = lowPassEq(sr, 9500, 0.7);
      for (var i = 0; i < len; i++) {
        var env = Math.pow(Math.sin(Math.PI * (i / len)), 1.4);
        ch[i] = lp.process(hp.process(rng())) * env * 0.16;
      }
    });

    function woodblock(freq, gain) {
      return mkBuf(0.075, function (ch, len) {
        for (var i = 0; i < len; i++) {
          var t = i / sr;
          var tone = Math.sin(2 * Math.PI * freq * t) + 0.35 * Math.sin(2 * Math.PI * freq * 1.48 * t);
          ch[i] = tone * Math.exp(-t * 58) * Math.min(1, i / (sr * 0.0012)) * gain * 0.45;
        }
      });
    }

    var chuck = mkBuf(0.075, function (ch, len) {
      var rng = makeRng(4242), hp = highPassEq(sr, 900, 0.8), lp = lowPassEq(sr, 3400, 0.85);
      for (var i = 0; i < len; i++) {
        var t = i / sr;
        var scratch = lp.process(hp.process(rng())) * 0.72;
        var wood = Math.sin(2 * Math.PI * 240 * t) * Math.exp(-t * 65) * 0.30;
        ch[i] = (scratch + wood) * Math.exp(-t * 52) * Math.min(1, i / (sr * 0.002)) * 0.55;
      }
    });

    return {
      kick: kick, snare: snare, hat: hat, shaker: shaker,
      rim1: woodblock(1180, 0.65), rim2: woodblock(860, 0.45), chuck: chuck
    };
  }

  function dampAllStrings(when) {
    if (!ctx) return;
    var t = when || ctx.currentTime;
    Object.keys(activeStringSources).forEach(function (k) {
      var list = activeStringSources[k] || [];
      list.forEach(function (item) {
        try {
          item.gain.gain.cancelScheduledValues(t);
          item.gain.gain.setValueAtTime(item.gain.gain.value, t);
          item.gain.gain.linearRampToValueAtTime(0.0001, t + 0.018);
          item.src.stop(t + 0.025);
        } catch (e) {}
      });
      activeStringSources[k] = [];
    });
  }

  function playBufferNode(buf, when, gainVal, cutoffHz, stringTag) {
    if (!ctx || !buf) return;
    var src = ctx.createBufferSource();
    src.buffer = buf;
    var g = ctx.createGain();
    g.gain.setValueAtTime(gainVal, when);

    if (cutoffHz && ctx.createBiquadFilter) {
      var flt = ctx.createBiquadFilter();
      flt.type = "lowpass";
      flt.frequency.setValueAtTime(cutoffHz, when);
      src.connect(flt);
      flt.connect(g);
    } else {
      src.connect(g);
    }
    g.connect(ctx.destination);
    src.start(when);

    if (stringTag >= 1 && stringTag <= 6) {
      // Gently damp previous ring on this exact string
      var prevList = activeStringSources[stringTag] || [];
      prevList.forEach(function (old) {
        try {
          old.gain.gain.setValueAtTime(old.gain.gain.value, when);
          old.gain.gain.linearRampToValueAtTime(0.0001, when + 0.015);
          old.src.stop(when + 0.022);
        } catch (e) {}
      });
      activeStringSources[stringTag] = [{ src: src, gain: g }];
    }
  }

  function playHumanizedStrum(chord, strokeCode, subIdx, when) {
    if (!ctx || !chord) return;
    var t = when || (ctx.currentTime + 0.015);
    var micro = Math.random() * 0.005;

    if (strokeCode === "M") {
      dampAllStrings(t + micro);
      playBufferNode(drumBufferCache.chuck, t + micro, 0.62 + Math.random() * 0.12, 3400, -1);
      return;
    }
    if (strokeCode === "R") return;

    var active = activeStringsLowToHigh(chord);
    if (!active.length) return;

    var upward = (strokeCode === "U");
    var list, staggerSec, baseGain, bassM, trebM, cutoffHz, pocketOffset = 0;

    if (upward) {
      var isSyncAccent = (subIdx === 5);
      list = active.slice().reverse().slice(0, Math.min(isSyncAccent ? 3 : 2, active.length));
      staggerSec = isSyncAccent ? 0.013 : 0.010;
      baseGain = isSyncAccent ? 0.34 : 0.24;
      bassM = 0.72; trebM = 1.12;
      cutoffHz = isSyncAccent ? 4200 : 2800;
      pocketOffset = 0.011;
    } else if (subIdx === 0) {
      list = active;
      staggerSec = 0.024;
      baseGain = 0.48;
      bassM = 1.18; trebM = 0.78;
      cutoffHz = 3600;
    } else if (subIdx === 2 || subIdx === 6) {
      list = active.length >= 5 ? active.slice(1) : active;
      staggerSec = 0.013;
      baseGain = 0.42;
      bassM = 0.78; trebM = 1.18;
      cutoffHz = 5200;
    } else {
      list = active.slice(0, Math.min(4, active.length));
      staggerSec = 0.020;
      baseGain = 0.30;
      bassM = 0.95; trebM = 0.78;
      cutoffHz = 2400;
      pocketOffset = 0.004;
    }

    var curT = t + pocketOffset + micro;
    for (var i = 0; i < list.length; i++) {
      var sNum = list[i];
      var fret = chordFretForString(chord, sNum);
      var buf = getOrRenderNoteBuffer(ctx, sNum, fret);
      var prog = list.length > 1 ? (i / (list.length - 1)) : 0;
      var w = upward ? (trebM * (1.0 - prog * 0.30)) : (bassM * (1.0 - prog) + trebM * prog);
      var jitter = 0.92 + Math.random() * 0.16;
      playBufferNode(buf, curT, Math.max(0.10, baseGain * w * jitter), cutoffHz, sNum);
      curT += staggerSec * (0.85 + Math.random() * 0.30);
    }
  }

  function clearDemoTimers() {
    demoTimeouts.forEach(function (id) { clearTimeout(id); });
    demoTimeouts = [];
  }

  function playChordStrum(chord, arpeggiate, onHighlightString, onDone) {
    var audioCtx = ensureContext();
    if (!audioCtx || !chord) return;
    clearDemoTimers();
    var active = activeStringsLowToHigh(chord);
    var staggerSec = arpeggiate ? 0.27 : 0.042;
    var baseGain = arpeggiate ? 0.78 : 0.48;
    var t0 = audioCtx.currentTime + 0.02;

    active.forEach(function (sNum, idx) {
      var fret = chordFretForString(chord, sNum);
      var buf = getOrRenderNoteBuffer(audioCtx, sNum, fret);
      var offset = arpeggiate ? (idx * staggerSec) : (idx * staggerSec + idx * idx * 0.0014);
      var g = Math.max(0.32, baseGain - idx * 0.02);
      playBufferNode(buf, t0 + offset, g, arpeggiate ? 4600 : 3800, sNum);

      demoTimeouts.push(setTimeout(function () {
        if (onHighlightString) onHighlightString(sNum);
      }, Math.round(offset * 1000)));
    });

    var endMs = Math.round((active.length * staggerSec + 0.30) * 1000);
    demoTimeouts.push(setTimeout(function () {
      if (onHighlightString) onHighlightString(null);
      if (onDone) onDone();
    }, endMs));
  }

  function playSingleString(stringNumber, fret, onHighlightString) {
    var audioCtx = ensureContext();
    if (!audioCtx) return;
    var buf = getOrRenderNoteBuffer(audioCtx, stringNumber, fret);
    playBufferNode(buf, audioCtx.currentTime + 0.01, 0.80, 4400, stringNumber);
    if (onHighlightString) {
      onHighlightString(stringNumber);
      demoTimeouts.push(setTimeout(function () { onHighlightString(null); }, 380));
    }
  }

  function playTransitionDemo(first, second, onShowSecond, onHighlightString, onDone) {
    playChordStrum(first, false, onHighlightString, null);
    demoTimeouts.push(setTimeout(function () {
      if (onShowSecond) onShowSecond();
      playChordStrum(second, false, onHighlightString, onDone);
    }, 1050));
  }

  function playStrumPatternDemo(chord, steps, bpm, onSubdivision, onDone) {
    var audioCtx = ensureContext();
    if (!audioCtx || !chord) return;
    clearDemoTimers();
    var pattern = (steps && steps.length) ? steps : ["D", "R", "D", "R", "D", "R", "D", "R"];
    var eighthSec = 60.0 / (Math.max(50, Math.min(125, bpm || 76)) * 2.0);
    var t0 = audioCtx.currentTime + 0.03;

    pattern.forEach(function (code, idx) {
      var when = t0 + idx * eighthSec;
      playHumanizedStrum(chord, code, idx, when);
      demoTimeouts.push(setTimeout(function () {
        if (onSubdivision) onSubdivision(idx);
      }, Math.round(idx * eighthSec * 1000)));
    });

    demoTimeouts.push(setTimeout(function () {
      if (onDone) onDone();
    }, Math.round(pattern.length * eighthSec * 1000 + 250)));
  }

  function stopGroove() {
    if (grooveTimer) {
      clearInterval(grooveTimer);
      grooveTimer = null;
    }
    grooveCfg = null;
  }

  function startGroove(cfg) {
    var audioCtx = ensureContext();
    if (!audioCtx || !cfg || !cfg.chordLoop || !cfg.chordLoop.length) return;
    stopGroove();
    clearDemoTimers();

    // Warm up note buffers for every chord in this loop before count-in finishes
    cfg.chordLoop.forEach(function (chord) {
      activeStringsLowToHigh(chord).forEach(function (s) {
        getOrRenderNoteBuffer(audioCtx, s, chordFretForString(chord, s));
      });
    });

    grooveCfg = {
      chordLoop: cfg.chordLoop,
      bpm: cfg.bpm || 76,
      beatsPerChord: cfg.beatsPerChord || 4,
      grooveName: (cfg.grooveName || "Warm Acoustic Pulse").toLowerCase(),
      playGuideGuitar: cfg.playGuideGuitar !== false,
      strumSteps: (cfg.strumSteps && cfg.strumSteps.length) ? cfg.strumSteps : ["D", "R", "D", "R", "D", "R", "D", "R"],
      onTick: cfg.onTick
    };

    grooveInCountIn = true;
    grooveCountBeatsLeft = 4;
    grooveSub = 0;
    grooveChordIdx = 0;
    grooveCompletedCycles = 0;
    grooveNextTime = audioCtx.currentTime + 0.06;

    grooveTimer = setInterval(function () {
      if (!grooveCfg || !ctx) { stopGroove(); return; }
      var bpm = Math.max(45, Math.min(140, grooveCfg.bpm));
      var eighthSec = 60.0 / (bpm * 2.0);
      var style = grooveCfg.grooveName;

      while (grooveNextTime < ctx.currentTime + 0.14) {
        var scheduledWhen = grooveNextTime;
        if (grooveInCountIn) {
          var countNum = 5 - grooveCountBeatsLeft;
          playBufferNode(countNum === 1 ? drumBufferCache.rim1 : drumBufferCache.rim2, scheduledWhen, 0.85, null, -1);
          emitTickDelayed(scheduledWhen, {
            isPlaying: true, isCountingIn: true, countInBeat: countNum,
            currentBeat: countNum, currentSubdivision: 0,
            activeChordIndex: grooveChordIdx, completedCycles: grooveCompletedCycles
          });
          grooveCountBeatsLeft -= 1;
          if (grooveCountBeatsLeft <= 0) {
            grooveInCountIn = false;
            grooveSub = 0;
          }
          grooveNextTime += eighthSec * 2.0;
        } else {
          var sub = grooveSub;
          var cIdx = grooveChordIdx;
          var chord = grooveCfg.chordLoop[cIdx % grooveCfg.chordLoop.length];

          if (grooveCfg.playGuideGuitar && chord) {
            if (sub === 0) dampAllStrings(scheduledWhen);
            var code = grooveCfg.strumSteps[sub % grooveCfg.strumSteps.length] || "R";
            playHumanizedStrum(chord, code, sub, scheduledWhen);
          }

          // Acoustic Drum Kit (5 distinct groove styles matching Stages 1–4)
          if (style.indexOf("rock") >= 0) {
            // Driving Rock Drive Kit (Stage 2 Power Chords & Barres)
            if (sub === 0 || sub === 3 || sub === 4 || sub === 7) playBufferNode(drumBufferCache.kick, scheduledWhen, sub === 7 ? 0.62 : 0.86, null, -1);
            if (sub === 2 || sub === 6) playBufferNode(drumBufferCache.snare, scheduledWhen, 0.76, null, -1);
            playBufferNode(drumBufferCache.hat, scheduledWhen, sub % 2 === 0 ? 0.66 : 0.46, null, -1);
          } else if (style.indexOf("soul") >= 0 || style.indexOf("blues") >= 0) {
            // Laid-back Soul / Blues Pocket Kit (Stage 3–4 7th Chords & Triads)
            if (sub === 0 || sub === 3 || sub === 5) playBufferNode(drumBufferCache.kick, scheduledWhen, sub === 0 ? 0.78 : 0.58, null, -1);
            if (sub === 2 || sub === 6) playBufferNode(drumBufferCache.snare, scheduledWhen, 0.54, null, -1);
            playBufferNode(drumBufferCache.shaker, scheduledWhen, sub % 2 === 0 ? 0.48 : 0.34, null, -1);
            if (sub % 2 === 0) playBufferNode(drumBufferCache.hat, scheduledWhen, 0.36, null, -1);
          } else if (style.indexOf("pop") >= 0) {
            if (sub === 0 || sub === 3 || sub === 4) playBufferNode(drumBufferCache.kick, scheduledWhen, 0.82, null, -1);
            if (sub === 2 || sub === 6) playBufferNode(drumBufferCache.snare, scheduledWhen, 0.66, null, -1);
            playBufferNode(drumBufferCache.hat, scheduledWhen, sub % 2 === 0 ? 0.62 : 0.40, null, -1);
            if (sub % 2 === 1) playBufferNode(drumBufferCache.shaker, scheduledWhen, 0.34, null, -1);
          } else if (style.indexOf("folk") >= 0) {
            if (sub === 0 || sub === 3 || sub === 4) playBufferNode(drumBufferCache.kick, scheduledWhen, 0.78, null, -1);
            if (sub === 2 || sub === 6) playBufferNode(drumBufferCache.snare, scheduledWhen, 0.58, null, -1);
            playBufferNode(drumBufferCache.hat, scheduledWhen, sub % 2 === 0 ? 0.56 : 0.36, null, -1);
          } else {
            if (sub === 0 || sub === 4) playBufferNode(drumBufferCache.kick, scheduledWhen, 0.74, null, -1);
            if (sub === 2 || sub === 6) playBufferNode(drumBufferCache.snare, scheduledWhen, 0.44, null, -1);
            playBufferNode(drumBufferCache.shaker, scheduledWhen, sub % 2 === 0 ? 0.54 : 0.34, null, -1);
          }

          emitTickDelayed(scheduledWhen, {
            isPlaying: true, isCountingIn: false, countInBeat: 0,
            currentBeat: Math.floor(sub / 2) + 1, currentSubdivision: sub,
            activeChordIndex: cIdx, completedCycles: grooveCompletedCycles
          });

          grooveSub += 1;
          if (grooveSub >= grooveCfg.beatsPerChord * 2) {
            grooveSub = 0;
            grooveChordIdx = (grooveChordIdx + 1) % grooveCfg.chordLoop.length;
            if (grooveChordIdx === 0) grooveCompletedCycles += 1;
          }
          grooveNextTime += eighthSec;
        }
      }
    }, 30);
  }

  function emitTickDelayed(when, payload) {
    if (!grooveCfg || !grooveCfg.onTick || !ctx) return;
    var delayMs = Math.max(0, Math.round((when - ctx.currentTime) * 1000));
    var cb = grooveCfg.onTick;
    setTimeout(function () {
      if (grooveCfg) cb(payload);
    }, delayMs);
  }

  function updateBpm(bpm) { if (grooveCfg) grooveCfg.bpm = bpm; }
  function setGuideGuitar(enabled) { if (grooveCfg) grooveCfg.playGuideGuitar = enabled; }
  function updateStrumSteps(steps) {
    if (grooveCfg && steps && steps.length) grooveCfg.strumSteps = steps;
  }
  function selectChordIndex(idx) {
    if (grooveCfg) grooveChordIdx = idx % grooveCfg.chordLoop.length;
  }
  function stopAll() {
    clearDemoTimers();
    stopGroove();
    dampAllStrings();
  }

  return {
    noteNameFor: noteNameFor,
    chordFretForString: chordFretForString,
    playChordStrum: playChordStrum,
    playSingleString: playSingleString,
    playTransitionDemo: playTransitionDemo,
    playStrumPatternDemo: playStrumPatternDemo,
    startGroove: startGroove,
    updateBpm: updateBpm,
    setGuideGuitar: setGuideGuitar,
    updateStrumSteps: updateStrumSteps,
    selectChordIndex: selectChordIndex,
    stopGroove: stopGroove,
    stopAll: stopAll
  };
})();
