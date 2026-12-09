package com.fretflow.guitar.cast

import com.fretflow.guitar.audio.AcousticDrumSynth
import com.fretflow.guitar.audio.AcousticGuitarSynth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

/**
 * Phase 3B: Zero-fee Local Wi-Fi Smart TV Display & Audio Server.
 *
 * Designed specifically for Smart TV browsers like the 2018 LG OLED65C8PUA (webOS 4.0):
 * - Serves a pure OLED-black 10-foot Performance View at http://<phone-ip>:8088
 * - Shows a full Chord Progression Timeline with smooth beat-fill progress & NEXT chord highlight
 * - Streams real 16-bit PCM WAV buffers from AcousticGuitarSynth & AcousticDrumSynth to the TV browser
 *   so guitar demos, arpeggios, count-in clicks, and drum grooves play directly through the TV speakers
 */
class LocalTvWebServer(
    private val scope: CoroutineScope,
    private val stateProvider: () -> TvPresentationState,
    private val onStatusChanged: (running: Boolean, url: String?, hasViewer: Boolean) -> Unit,
    private val onTvAudioToggled: (enabled: Boolean) -> Unit,
    private val port: Int = DEFAULT_PORT
) {
    private val isRunning = AtomicBoolean(false)
    private val lastViewerPollMs = AtomicLong(0L)
    private val wavCache = ConcurrentHashMap<String, ByteArray>()

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null
    private var watchdogJob: Job? = null
    private var currentUrl: String? = null

    fun start(): String? {
        if (isRunning.get()) return currentUrl
        val ip = findLocalWifiIpv4() ?: "127.0.0.1"
        val url = "http://$ip:$port"

        val socket = runCatching { ServerSocket(port) }.getOrNull() ?: return null
        serverSocket = socket
        currentUrl = url
        isRunning.set(true)
        onStatusChanged(true, url, false)

        acceptJob = scope.launch(Dispatchers.IO) {
            while (isRunning.get() && isActive) {
                val client = try {
                    socket.accept()
                } catch (_: SocketException) {
                    break
                } catch (_: Exception) {
                    continue
                }
                launch(Dispatchers.IO) { handleClient(client) }
            }
        }

        // Track whether a TV browser has polled within the last 4 seconds
        watchdogJob = scope.launch(Dispatchers.IO) {
            var lastHasViewer = false
            while (isRunning.get() && isActive) {
                delay(1000L)
                val active = (System.currentTimeMillis() - lastViewerPollMs.get()) < 4000L
                if (active != lastHasViewer) {
                    lastHasViewer = active
                    onStatusChanged(true, currentUrl, active)
                }
            }
        }

        return url
    }

    fun stop() {
        isRunning.set(false)
        acceptJob?.cancel()
        watchdogJob?.cancel()
        runCatching { serverSocket?.close() }
        serverSocket = null
        currentUrl = null
        lastViewerPollMs.set(0L)
        onTvAudioToggled(false)
        onStatusChanged(false, null, false)
    }

    private fun handleClient(client: Socket) {
        client.use { sock ->
            sock.soTimeout = 4000
            val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
            val requestLine = reader.readLine() ?: return
            val fullPath = requestLine.split(" ").getOrNull(1) ?: "/"
            val cleanPath = fullPath.substringBefore("?")
            val query = fullPath.substringAfter("?", "")

            val out = sock.getOutputStream()
            when {
                cleanPath == "/state" -> {
                    lastViewerPollMs.set(System.currentTimeMillis())
                    val json = stateProvider().toJsonString().toByteArray(Charsets.UTF_8)
                    writeResponse(out, "application/json; charset=utf-8", json, cache = false)
                }

                cleanPath == "/tv-audio" -> {
                    val enabled = query.contains("enabled=1") || query.contains("enabled=true")
                    onTvAudioToggled(enabled)
                    val body = "{\"ok\":true}".toByteArray(Charsets.UTF_8)
                    writeResponse(out, "application/json; charset=utf-8", body, cache = false)
                }

                cleanPath.startsWith("/audio/drum/") -> {
                    val name = cleanPath.removePrefix("/audio/drum/").removeSuffix(".wav")
                    val wavBytes = getDrumWav(name)
                    if (wavBytes != null) {
                        writeResponse(out, "audio/wav", wavBytes, cache = true)
                    } else {
                        writeNotFound(out)
                    }
                }

                cleanPath.startsWith("/audio/note/") -> {
                    // Format: /audio/note/{string}/{fret}.wav
                    val parts = cleanPath.removePrefix("/audio/note/").removeSuffix(".wav").split("/")
                    val s = parts.getOrNull(0)?.toIntOrNull()
                    val f = parts.getOrNull(1)?.toIntOrNull()
                    if (s != null && s in 1..6 && f != null && f in 0..15) {
                        val wavBytes = getNoteWav(s, f)
                        writeResponse(out, "audio/wav", wavBytes, cache = true)
                    } else {
                        writeNotFound(out)
                    }
                }

                else -> {
                    val html = TV_WEB_RECEIVER_HTML.toByteArray(Charsets.UTF_8)
                    writeResponse(out, "text/html; charset=utf-8", html, cache = false)
                }
            }
        }
    }

    private fun getDrumWav(name: String): ByteArray? {
        return wavCache.computeIfAbsent("drum_$name") {
            val samples = when (name) {
                "kick" -> AcousticDrumSynth.kick
                "snare" -> AcousticDrumSynth.snare
                "hat" -> AcousticDrumSynth.closedHat
                "shaker" -> AcousticDrumSynth.shaker
                "rim1" -> AcousticDrumSynth.rimClickAccent
                "rim2" -> AcousticDrumSynth.rimClickSoft
                "chuck" -> AcousticDrumSynth.palmChuck
                else -> return@computeIfAbsent ByteArray(0)
            }
            encodeMonoPcmWav(samples, AcousticGuitarSynth.SAMPLE_RATE)
        }.takeIf { it.isNotEmpty() }
    }

    private fun getNoteWav(stringNumber: Int, fret: Int): ByteArray {
        val key = "note_${stringNumber}_$fret"
        return wavCache.computeIfAbsent(key) {
            val samples = AcousticGuitarSynth.getOrRenderNote(stringNumber, fret)
            // Trim to 1.85s for fast Wi-Fi transfer while keeping full warm ring
            val maxLen = minOf(samples.size, (AcousticGuitarSynth.SAMPLE_RATE * 1.85f).toInt())
            val slice = if (samples.size == maxLen) samples else samples.copyOf(maxLen)
            encodeMonoPcmWav(slice, AcousticGuitarSynth.SAMPLE_RATE)
        }
    }

    private fun encodeMonoPcmWav(samples: FloatArray, sampleRate: Int): ByteArray {
        val dataSize = samples.size * 2
        val totalSize = 44 + dataSize
        val buf = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        // RIFF header
        buf.put("RIFF".toByteArray(Charsets.US_ASCII))
        buf.putInt(36 + dataSize)
        buf.put("WAVE".toByteArray(Charsets.US_ASCII))
        // fmt chunk
        buf.put("fmt ".toByteArray(Charsets.US_ASCII))
        buf.putInt(16) // PCM chunk size
        buf.putShort(1) // PCM format
        buf.putShort(1) // Mono
        buf.putInt(sampleRate)
        buf.putInt(sampleRate * 2) // Byte rate
        buf.putShort(2) // Block align
        buf.putShort(16) // Bits per sample
        // data chunk
        buf.put("data".toByteArray(Charsets.US_ASCII))
        buf.putInt(dataSize)
        for (v in samples) {
            val clamped = v.coerceIn(-1.0f, 1.0f)
            buf.putShort((clamped * Short.MAX_VALUE).roundToInt().toShort())
        }
        return buf.array()
    }

    private fun writeResponse(
        out: java.io.OutputStream,
        contentType: String,
        body: ByteArray,
        cache: Boolean
    ) {
        val headers = buildString {
            append("HTTP/1.1 200 OK\r\n")
            append("Content-Type: $contentType\r\n")
            if (cache) {
                append("Cache-Control: public, max-age=86400\r\n")
            } else {
                append("Cache-Control: no-store, no-cache\r\n")
            }
            append("Access-Control-Allow-Origin: *\r\n")
            append("Content-Length: ${body.size}\r\n")
            append("Connection: close\r\n\r\n")
        }.toByteArray(Charsets.UTF_8)
        out.write(headers)
        out.write(body)
        out.flush()
    }

    private fun writeNotFound(out: java.io.OutputStream) {
        val body = "Not Found".toByteArray(Charsets.UTF_8)
        val headers = ("HTTP/1.1 404 Not Found\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n")
            .toByteArray(Charsets.UTF_8)
        out.write(headers)
        out.write(body)
        out.flush()
    }

    private fun findLocalWifiIpv4(): String? {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
            var fallback: String? = null
            while (interfaces.hasMoreElements()) {
                val nif = interfaces.nextElement()
                if (!nif.isUp || nif.isLoopback) continue
                val addrs = nif.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        if (nif.name.startsWith("wlan", ignoreCase = true) ||
                            ip.startsWith("192.168.") || ip.startsWith("10.")
                        ) {
                            return ip
                        }
                        if (fallback == null) fallback = ip
                    }
                }
            }
            fallback
        }.getOrNull()
    }

    companion object {
        const val DEFAULT_PORT = 8088

        /**
         * Pure OLED-black, ES5-safe HTML5 Canvas + Web Audio TV Performance View
         * compatible with 2018 LG OLED65C8PUA webOS 4.0 browser and any modern TV.
         *
         * Features:
         * - Full Chord Progression Timeline with animated beat progress fill & NEXT cue
         * - One-click Enable TV Audio button playing real acoustic guitar & drum WAVs via TV speakers
         */
        private val TV_WEB_RECEIVER_HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>FretFlow TV Performance View</title>
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; }
  html, body {
    width: 100%; height: 100%; overflow: hidden;
    background: #05070A; color: #F8FAFC;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  }
  .wrap {
    display: flex; flex-direction: column; justify-content: space-between;
    width: 100%; height: 100%; padding: 20px 38px;
  }
  .top {
    display: flex; justify-content: space-between; align-items: center;
    gap: 20px;
  }
  .lesson-label { color: #94A3B8; font-size: 20px; font-weight: 600; }
  .headline { color: #F8FAFC; font-size: 34px; font-weight: 800; margin-top: 4px; }
  .top-right { display: flex; align-items: center; gap: 22px; }
  .audio-btn {
    border: 2px solid #F59E0B; background: #2D2007; color: #FDE68A;
    font-size: 20px; font-weight: 800; padding: 14px 24px; border-radius: 14px;
    cursor: pointer; white-space: nowrap;
  }
  .audio-btn.on {
    border-color: #10B981; background: #0A3327; color: #A7F3D0;
  }
  .chord-box { text-align: right; min-width: 140px; }
  .chord-symbol { color: #F59E0B; font-size: 64px; font-weight: 900; line-height: 1; }
  .chord-name { color: #CBD5E1; font-size: 20px; font-weight: 600; margin-top: 4px; }

  /* Full Chord Progression Timeline Strip */
  .timeline {
    display: flex; align-items: stretch; gap: 14px;
    margin-top: 10px; min-height: 82px;
  }
  .timeline.hidden { display: none; }
  .chord-card {
    flex: 1; position: relative; overflow: hidden;
    background: #111621; border: 2px solid #263145; border-radius: 16px;
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    padding: 10px 14px;
  }
  .chord-card.active {
    border-color: #F59E0B; background: #1D180C;
    box-shadow: 0 0 24px rgba(245, 158, 11, 0.25);
  }
  .chord-card.next {
    border-color: #38BDF8; background: #0D1E2E;
  }
  .chord-card.next-soon {
    border-color: #38BDF8; background: #112B42;
    box-shadow: 0 0 22px rgba(56, 189, 248, 0.38);
  }
  .card-progress {
    position: absolute; left: 0; top: 0; bottom: 0; width: 0%;
    background: rgba(245, 158, 11, 0.24);
    transition: width 0.22s linear;
  }
  .card-content {
    position: relative; z-index: 2; text-align: center;
  }
  .card-tag {
    font-size: 13px; font-weight: 800; letter-spacing: 1px; text-transform: uppercase;
    margin-bottom: 2px; min-height: 16px;
  }
  .tag-now { color: #F59E0B; }
  .tag-next { color: #38BDF8; }
  .tag-wait { color: #475569; }
  .card-symbol {
    font-size: 38px; font-weight: 900; line-height: 1.05; color: #E2E8F0;
  }
  .chord-card.active .card-symbol { color: #FDE68A; }
  .chord-card.next .card-symbol, .chord-card.next-soon .card-symbol { color: #BAE6FD; }

  .board-wrap {
    flex: 1; display: flex; align-items: center; justify-content: center; padding: 8px 0;
  }
  canvas { width: 100%; height: 100%; max-height: 470px; display: block; }
  .bottom {
    display: flex; justify-content: space-between; align-items: center;
    background: #10151E; border: 1px solid #253042; border-radius: 16px;
    padding: 14px 24px;
  }
  .beats { display: flex; align-items: center; gap: 14px; }
  .beat-dot {
    width: 34px; height: 34px; border-radius: 50%;
    background: #243044; color: #94A3B8;
    display: flex; align-items: center; justify-content: center;
    font-size: 18px; font-weight: 800;
  }
  .beat-active-1 { background: #F59E0B; color: #141004; transform: scale(1.22); }
  .beat-active { background: #38BDF8; color: #051624; transform: scale(1.15); }
  .beat-countin { background: #F43F5E; color: #FFFFFF; transform: scale(1.22); }
  .meta { font-size: 21px; font-weight: 700; color: #CBD5E1; }
  .tip { font-size: 19px; color: #10B981; max-width: 48%; text-align: right; }
</style>
</head>
<body>
<div class="wrap">
  <div class="top">
    <div>
      <div id="lessonTitle" class="lesson-label">FretFlow TV</div>
      <div id="headline" class="headline">Connected — open any lesson on your phone</div>
    </div>
    <div class="top-right">
      <button id="audioBtn" class="audio-btn" type="button">Enable TV Audio</button>
      <div class="chord-box">
        <div id="chordSymbol" class="chord-symbol">—</div>
        <div id="chordName" class="chord-name"></div>
      </div>
    </div>
  </div>

  <div id="timeline" class="timeline hidden"></div>

  <div class="board-wrap">
    <canvas id="board" width="1600" height="470"></canvas>
  </div>

  <div class="bottom">
    <div style="display:flex; align-items:center; gap:22px;">
      <div id="beats" class="beats"></div>
      <div id="meta" class="meta">Waiting for phone...</div>
    </div>
    <div id="tip" class="tip"></div>
  </div>
</div>

<script>
(function() {
  var fingerColors = { 1: "#FACC15", 2: "#EC4899", 3: "#3B82F6", 4: "#F97316" };
  var fingerTextColors = { 1: "#0A0E14", 2: "#FFFFFF", 3: "#FFFFFF", 4: "#0A0E14" };
  var canvas = document.getElementById("board");
  var ctx = canvas.getContext("2d");
  var audioBtn = document.getElementById("audioBtn");

  // --- Web Audio Engine for LG webOS 4.0+ ---
  var audioCtx = null;
  var tvAudioOn = false;
  var audioBuffers = {};
  var loadingMap = {};
  var lastHandledAudioEventId = 0;

  // Groove scheduler state
  var activeGrooveRunId = 0;
  var grooveTimer = null;
  var groovePlaying = false;
  var grooveNextTime = 0;
  var grooveInCountIn = true;
  var grooveCountBeatsLeft = 4;
  var grooveSub = 0;
  var grooveChordIdx = 0;
  var latestState = null;

  function notifyPhoneAudio(enabled) {
    var xhr = new XMLHttpRequest();
    xhr.open("GET", "/tv-audio?enabled=" + (enabled ? "1" : "0") + "&t=" + Date.now(), true);
    xhr.send();
  }

  function loadBuffer(key, url) {
    if (!audioCtx || audioBuffers[key] || loadingMap[key]) return;
    loadingMap[key] = true;
    var xhr = new XMLHttpRequest();
    xhr.open("GET", url, true);
    xhr.responseType = "arraybuffer";
    xhr.onload = function() {
      if (xhr.status === 200 && xhr.response) {
        audioCtx.decodeAudioData(xhr.response, function(decoded) {
          audioBuffers[key] = decoded;
          loadingMap[key] = false;
        }, function() {
          loadingMap[key] = false;
        });
      } else {
        loadingMap[key] = false;
      }
    };
    xhr.onerror = function() { loadingMap[key] = false; };
    xhr.send();
  }

  function preloadCoreAudio() {
    var drums = ["kick", "snare", "hat", "shaker", "rim1", "rim2", "chuck"];
    for (var i = 0; i < drums.length; i++) {
      loadBuffer("drum_" + drums[i], "/audio/drum/" + drums[i] + ".wav");
    }
    var seedNotes = [
      [6,0],[6,3],[5,0],[5,2],[5,3],[4,0],[4,2],[3,0],[3,2],[2,0],[2,1],[1,0],[1,3]
    ];
    for (var j = 0; j < seedNotes.length; j++) {
      var s = seedNotes[j][0], f = seedNotes[j][1];
      loadBuffer("note_" + s + "_" + f, "/audio/note/" + s + "/" + f + ".wav");
    }
  }

  function preloadChordNotes(notes) {
    if (!notes) return;
    for (var i = 0; i < notes.length; i++) {
      var s = notes[i].s, f = notes[i].f;
      loadBuffer("note_" + s + "_" + f, "/audio/note/" + s + "/" + f + ".wav");
    }
  }

  function playBufferAt(key, when, gainVal, cutoffHz) {
    if (!audioCtx || !tvAudioOn) return;
    var buf = audioBuffers[key];
    if (!buf) return;
    var src = audioCtx.createBufferSource();
    src.buffer = buf;
    var g = audioCtx.createGain();
    g.gain.value = gainVal;
    if (cutoffHz && audioCtx.createBiquadFilter) {
      var flt = audioCtx.createBiquadFilter();
      flt.type = "lowpass";
      flt.frequency.value = cutoffHz;
      src.connect(flt);
      flt.connect(g);
    } else {
      src.connect(g);
    }
    g.connect(audioCtx.destination);
    src.start(when);
  }

  function playNotesList(notes, staggerSec, baseGain, startTime, upward, maxStrings, skipLowestBass, bassMult, trebleMult, cutoffHz) {
    if (!audioCtx || !tvAudioOn || !notes) return;
    var list = notes.slice(0);
    if (upward) {
      list.reverse();
      var cap = maxStrings || 3;
      if (list.length > cap) list = list.slice(0, cap);
    } else {
      if (skipLowestBass && list.length >= 5) list = list.slice(1);
      if (maxStrings && list.length > maxStrings) list = list.slice(0, maxStrings);
    }
    var t0 = startTime || (audioCtx.currentTime + 0.02);
    var bM = bassMult || 1.0;
    var tM = trebleMult || 1.0;
    var curT = t0;
    for (var i = 0; i < list.length; i++) {
      var key = "note_" + list[i].s + "_" + list[i].f;
      loadBuffer(key, "/audio/note/" + list[i].s + "/" + list[i].f + ".wav");
      var prog = (list.length > 1) ? (i / (list.length - 1)) : 0;
      var w = upward ? (tM * (1.0 - prog * 0.30)) : (bM * (1.0 - prog) + tM * prog);
      var jitter = 0.92 + Math.random() * 0.16;
      var g = Math.max(0.10, baseGain * w * jitter);
      playBufferAt(key, curT, g, cutoffHz);
      curT += staggerSec * (0.85 + Math.random() * 0.30);
    }
  }

  function playStrumStroke(chordNotes, strokeCode, subIdx, when) {
    var micro = Math.random() * 0.005;
    if (strokeCode === "D") {
      if (subIdx === 0) {
        // Beat 1: deep, warm bass-anchored downbeat
        playNotesList(chordNotes, 0.024, 0.42, when + micro, false, 6, false, 1.18, 0.76, 3600);
      } else if (subIdx === 2 || subIdx === 6) {
        // Beats 2 & 4: snappy, brighter backbeat wrist accent
        playNotesList(chordNotes, 0.013, 0.37, when + micro, false, 5, true, 0.78, 1.18, 5200);
      } else {
        // Beat 3 / soft connector: darker, relaxed light brush
        playNotesList(chordNotes, 0.020, 0.25, when + micro + 0.004, false, 4, false, 0.95, 0.78, 2400);
      }
    } else if (strokeCode === "U") {
      // Feathery upward flick on top 2-3 strings with relaxed pocket swing
      var isSyncAccent = (subIdx === 5);
      playNotesList(
        chordNotes,
        isSyncAccent ? 0.013 : 0.010,
        isSyncAccent ? 0.29 : 0.21,
        when + 0.011 + micro,
        true,
        isSyncAccent ? 3 : 2,
        false,
        0.70,
        1.12,
        isSyncAccent ? 4200 : 2800
      );
    } else if (strokeCode === "M") {
      playBufferAt("drum_chuck", when + micro, 0.62 + Math.random() * 0.12, 3400);
    }
  }

  function stopTvGroove() {
    groovePlaying = false;
    if (grooveTimer) {
      clearInterval(grooveTimer);
      grooveTimer = null;
    }
  }

  function startTvGroove(state) {
    stopTvGroove();
    if (!audioCtx || !tvAudioOn) return;
    if (state.chordLoopSpecs) {
      for (var c = 0; c < state.chordLoopSpecs.length; c++) {
        preloadChordNotes(state.chordLoopSpecs[c]);
      }
    }
    groovePlaying = true;
    grooveInCountIn = true;
    grooveCountBeatsLeft = 4;
    grooveSub = 0;
    grooveChordIdx = 0;
    grooveNextTime = audioCtx.currentTime + 0.06;

    grooveTimer = setInterval(function() {
      if (!groovePlaying || !latestState || !latestState.isGroovePlaying || !tvAudioOn || !latestState.routeAudioToTv) {
        stopTvGroove();
        return;
      }
      var bpm = Math.max(45, Math.min(140, latestState.bpm || 72));
      var eighthSec = 60.0 / (bpm * 2.0);
      var beatsPerBar = latestState.beatsPerBar || 4;
      var styleName = (latestState.grooveName || "").toLowerCase();
      var loopSpecs = latestState.chordLoopSpecs || [];

      while (grooveNextTime < audioCtx.currentTime + 0.14) {
        if (grooveInCountIn) {
          var countNum = 5 - grooveCountBeatsLeft;
          playBufferAt(countNum === 1 ? "drum_rim1" : "drum_rim2", grooveNextTime, 0.85);
          grooveCountBeatsLeft -= 1;
          if (grooveCountBeatsLeft <= 0) {
            grooveInCountIn = false;
            grooveSub = 0;
          }
          grooveNextTime += eighthSec * 2.0;
        } else {
          // Follow exact 8th-note Strum Pattern (D, U, M, R)
          if (latestState.playGuideGuitar && loopSpecs.length > 0) {
            var chordNotes = loopSpecs[grooveChordIdx % loopSpecs.length];
            var steps = latestState.strumSteps || ["D","R","D","R","D","R","D","R"];
            var strokeCode = steps[grooveSub % steps.length] || "R";
            playStrumStroke(chordNotes, strokeCode, grooveSub, grooveNextTime);
          }

          // Acoustic Drums
          if (styleName.indexOf("pop") >= 0) {
            if (grooveSub === 0 || grooveSub === 3 || grooveSub === 4) playBufferAt("drum_kick", grooveNextTime, 0.85);
            if (grooveSub === 2 || grooveSub === 6) playBufferAt("drum_snare", grooveNextTime, 0.70);
            playBufferAt("drum_hat", grooveNextTime, grooveSub % 2 === 0 ? 0.65 : 0.42);
            if (grooveSub % 2 === 1) playBufferAt("drum_shaker", grooveNextTime, 0.38);
          } else if (styleName.indexOf("folk") >= 0) {
            if (grooveSub === 0 || grooveSub === 3 || grooveSub === 4) playBufferAt("drum_kick", grooveNextTime, 0.80);
            if (grooveSub === 2 || grooveSub === 6) playBufferAt("drum_snare", grooveNextTime, 0.62);
            playBufferAt("drum_hat", grooveNextTime, grooveSub % 2 === 0 ? 0.58 : 0.38);
          } else {
            if (grooveSub === 0 || grooveSub === 4) playBufferAt("drum_kick", grooveNextTime, 0.75);
            if (grooveSub === 2 || grooveSub === 6) playBufferAt("drum_snare", grooveNextTime, 0.46);
            playBufferAt("drum_shaker", grooveNextTime, grooveSub % 2 === 0 ? 0.55 : 0.36);
          }

          grooveSub += 1;
          if (grooveSub >= beatsPerBar * 2) {
            grooveSub = 0;
            if (loopSpecs.length > 0) {
              grooveChordIdx = (grooveChordIdx + 1) % loopSpecs.length;
            }
          }
          grooveNextTime += eighthSec;
        }
      }
    }, 35);
  }

  audioBtn.onclick = function() {
    var AC = window.AudioContext || window.webkitAudioContext;
    if (!AC) {
      audioBtn.textContent = "TV Audio Unsupported";
      return;
    }
    if (!tvAudioOn) {
      if (!audioCtx) audioCtx = new AC();
      if (audioCtx.state === "suspended" && audioCtx.resume) {
        audioCtx.resume();
      }
      tvAudioOn = true;
      preloadCoreAudio();
      audioBtn.className = "audio-btn on";
      audioBtn.textContent = "TV Audio: ON";
      notifyPhoneAudio(true);
      // Soft confirmation woodblock click on TV speakers
      setTimeout(function() { playBufferAt("drum_rim1", audioCtx.currentTime + 0.02, 0.5); }, 250);
    } else {
      tvAudioOn = false;
      stopTvGroove();
      audioBtn.className = "audio-btn";
      audioBtn.textContent = "Enable TV Audio";
      notifyPhoneAudio(false);
    }
  };

  function handleIncomingAudio(state) {
    if (!tvAudioOn || !state.routeAudioToTv) {
      if (groovePlaying) stopTvGroove();
      return;
    }

    // 1. Handle one-shot demos (Play Demo, Hear Pattern, Pluck 1-by-1, String Tap)
    var ev = state.lastAudioEvent;
    if (ev && ev.id && ev.id !== lastHandledAudioEventId) {
      lastHandledAudioEventId = ev.id;
      if (ev.type === "pattern") {
        var pSteps = ev.patternSteps || ["D","R","D","R","D","R","D","R"];
        var pBpm = Math.max(50, Math.min(120, ev.bpm || 76));
        var eighth = 60.0 / (pBpm * 2.0);
        var baseT = audioCtx.currentTime + 0.03;
        for (var pi = 0; pi < pSteps.length; pi++) {
          playStrumStroke(ev.notes, pSteps[pi], pi, baseT + pi * eighth);
        }
      } else if (ev.type === "arpeggio") {
        playNotesList(ev.notes, 0.26, 0.72, null, false);
      } else if (ev.type === "note") {
        playNotesList(ev.notes, 0.0, 0.78, null, false);
      } else {
        playNotesList(ev.notes, 0.042, 0.46, null, false);
      }
    }

    // 2. Sync Practice Drill / Transition Auto-Switch Groove
    if (state.isGroovePlaying) {
      if (!groovePlaying || state.grooveRunId !== activeGrooveRunId) {
        activeGrooveRunId = state.grooveRunId;
        startTvGroove(state);
      }
    } else if (groovePlaying) {
      stopTvGroove();
    }
  }

  function renderTimeline(state) {
    var el = document.getElementById("timeline");
    var seq = state.chordSequence || [];
    if (seq.length <= 1) {
      el.className = "timeline hidden";
      return;
    }
    el.className = "timeline";
    var activeIdx = state.activeChordIndex % seq.length;
    var nextIdx = (activeIdx + 1) % seq.length;
    var beatsPerBar = state.beatsPerBar || 4;
    var currentBeat = state.currentBeat || 1;
    var pct = state.isGroovePlaying && !state.isCountingIn
      ? Math.round((currentBeat / beatsPerBar) * 100)
      : (state.isGroovePlaying ? 0 : 100);
    var isNextSoon = state.isGroovePlaying && !state.isCountingIn && currentBeat >= (beatsPerBar - 1);

    var html = "";
    for (var i = 0; i < seq.length; i++) {
      var isNow = (i === activeIdx);
      var isNext = (i === nextIdx);
      var cls = "chord-card";
      var tagHtml = '<div class="card-tag tag-wait">Bar ' + (i + 1) + '</div>';
      var fillW = 0;

      if (isNow) {
        cls += " active";
        tagHtml = '<div class="card-tag tag-now">' + (state.isCountingIn ? "GET READY" : "PLAY NOW") + '</div>';
        fillW = pct;
      } else if (isNext) {
        cls += isNextSoon ? " next-soon" : " next";
        tagHtml = '<div class="card-tag tag-next">' + (isNextSoon ? "SWITCH NEXT!" : "UP NEXT") + '</div>';
      }

      html += '<div class="' + cls + '">'
            + '<div class="card-progress" style="width:' + fillW + '%;"></div>'
            + '<div class="card-content">'
            + tagHtml
            + '<div class="card-symbol">' + seq[i] + '</div>'
            + '</div></div>';
    }
    el.innerHTML = html;
  }

  function drawFretboard(state) {
    var w = canvas.width;
    var h = canvas.height;
    ctx.clearRect(0, 0, w, h);

    var chord = state.currentChord;
    if (!chord) {
      ctx.fillStyle = "#64748B";
      ctx.font = "bold 36px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText("Tap a lesson on your phone to display chords here", w / 2, h / 2);
      return;
    }

    var leftHanded = !!state.leftHandedMode;
    var showNotes = !!state.showNoteNames;
    var startFret = chord.startFret || 1;
    var endFret = chord.endFret || (startFret + 4);
    var fretCount = Math.max(5, endFret - startFret + 1);
    var topPad = 42, bottomPad = 56, openCol = 136, edgePad = 36;
    var boardH = h - topPad - bottomPad;
    var stringSpacing = boardH / 5;
    var neckLeft = leftHanded ? edgePad : openCol;
    var neckRight = leftHanded ? (w - openCol) : (w - edgePad);
    var neckW = neckRight - neckLeft;
    var fretW = neckW / fretCount;

    // Rosewood neck
    ctx.fillStyle = "#2A1F19";
    ctx.fillRect(neckLeft, topPad - 16, neckW, boardH + 32);
    ctx.strokeStyle = "#3B475E";
    ctx.lineWidth = 4;
    ctx.strokeRect(neckLeft, topPad - 16, neckW, boardH + 32);

    function fretCenterX(fret) {
      var idx = fret - startFret;
      return leftHanded ? (neckRight - (idx + 0.5) * fretW) : (neckLeft + (idx + 0.5) * fretW);
    }
    function fretWireX(i) {
      return leftHanded ? (neckRight - i * fretW) : (neckLeft + i * fretW);
    }

    // Pearl inlays
    ctx.fillStyle = "rgba(226,232,240,0.22)";
    for (var i = 0; i < fretCount; i++) {
      var fn = startFret + i;
      if (fn === 3 || fn === 5 || fn === 7 || fn === 9) {
        ctx.beginPath();
        ctx.arc(fretCenterX(fn), topPad + boardH / 2, 13, 0, Math.PI * 2);
        ctx.fill();
      }
    }

    // Nut & fret wires
    for (var f = 0; f <= fretCount; f++) {
      var x = fretWireX(f);
      if (f === 0 && startFret === 1) {
        ctx.fillStyle = "#F5EFE6";
        ctx.fillRect(leftHanded ? x - 18 : x, topPad - 16, 18, boardH + 32);
      } else {
        ctx.strokeStyle = "#8E9AAF";
        ctx.lineWidth = 5;
        ctx.beginPath();
        ctx.moveTo(x, topPad - 14);
        ctx.lineTo(x, topPad + boardH + 14);
        ctx.stroke();
      }
    }

    // Fret numbers
    ctx.fillStyle = "#94A3B8";
    ctx.font = "bold 24px sans-serif";
    ctx.textAlign = "center";
    for (var n = 0; n < fretCount; n++) {
      var num = startFret + n;
      ctx.fillText(String(num), fretCenterX(num), topPad + boardH + 44);
    }

    // Muted & open sets
    var mutedMap = {};
    var openMap = {};
    for (var m = 0; m < chord.mutedStrings.length; m++) { mutedMap[chord.mutedStrings[m]] = true; }
    for (var o = 0; o < chord.openStrings.length; o++) { openMap[chord.openStrings[o].stringNumber] = chord.openStrings[o].noteName; }

    // Strum Zone Arrow on outer margin
    var activeRows = [];
    for (var ar = 0; ar < 6; ar++) { if (!mutedMap[ar + 1]) activeRows.push(ar); }
    if (activeRows.length >= 2) {
      var ax = leftHanded ? (w - 22) : 24;
      var sy = topPad + activeRows[activeRows.length - 1] * stringSpacing + 8;
      var ey = topPad + activeRows[0] * stringSpacing - 8;
      ctx.strokeStyle = "#F59E0B";
      ctx.lineWidth = 5;
      ctx.beginPath();
      ctx.moveTo(ax, sy);
      ctx.lineTo(ax, ey);
      ctx.stroke();
      ctx.fillStyle = "#F59E0B";
      ctx.beginPath();
      ctx.arc(ax, sy, 7, 0, Math.PI * 2);
      ctx.fill();
      ctx.beginPath();
      ctx.moveTo(ax, ey);
      ctx.lineTo(ax - 9, ey + 14);
      ctx.moveTo(ax, ey);
      ctx.lineTo(ax + 9, ey + 14);
      ctx.stroke();
    }

    // Strings & Open/Muted markers
    var markerX = leftHanded ? (w - openCol * 0.52) : (openCol * 0.58);
    for (var row = 0; row < 6; row++) {
      var sNum = row + 1;
      var y = topPad + row * stringSpacing;
      var isMuted = !!mutedMap[sNum];
      ctx.strokeStyle = isMuted ? "rgba(100,116,139,0.35)" : "rgba(214,199,178,0.9)";
      ctx.lineWidth = 3 + row * 1.5;
      ctx.beginPath();
      ctx.moveTo(neckLeft, y);
      ctx.lineTo(neckRight, y);
      ctx.stroke();

      if (isMuted) {
        ctx.fillStyle = "#F43F5E";
        ctx.font = "bold 32px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText("X", markerX, y + 11);
      } else if (openMap[sNum]) {
        ctx.strokeStyle = "#CBD5E1";
        ctx.lineWidth = 4;
        ctx.beginPath();
        ctx.arc(markerX, y, 22, 0, Math.PI * 2);
        ctx.stroke();
        ctx.fillStyle = "#CBD5E1";
        ctx.font = "bold 22px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(showNotes ? openMap[sNum] : "O", markerX, y + 8);
      }
    }

    // Yousician Barre Bars (drawn cleanly under finger dots)
    var barres = chord.barres || [];
    var dotR = fretCount > 6 ? 22 : 28;
    for (var bi = 0; bi < barres.length; bi++) {
      var br = barres[bi];
      if (br.fret < startFret || br.fret >= startFret + fretCount) continue;
      var loS = Math.min(br.fromString, br.toString);
      var hiS = Math.max(br.fromString, br.toString);
      var bx = fretCenterX(br.fret);
      var bTop = topPad + (loS - 1) * stringSpacing - dotR * 0.9;
      var bBot = topPad + (hiS - 1) * stringSpacing + dotR * 0.9;
      var bw = dotR * 1.5;
      ctx.fillStyle = fingerColors[br.finger] || "#FACC15";
      ctx.fillRect(bx - bw / 2, bTop, bw, bBot - bTop);
      ctx.strokeStyle = "rgba(255,255,255,0.85)";
      ctx.lineWidth = 3;
      ctx.strokeRect(bx - bw / 2, bTop, bw, bBot - bTop);
      ctx.fillStyle = fingerTextColors[br.finger] || "#0A0E14";
      ctx.font = "900 26px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(String(br.finger), bx, (bTop + bBot) / 2 + 9);
    }

    // Yousician finger dots + Teal anchor rings
    for (var k = 0; k < chord.markers.length; k++) {
      var mk = chord.markers[k];
      if (mk.fret < startFret || mk.fret >= startFret + fretCount) continue;
      var cx = fretCenterX(mk.fret);
      var cy = topPad + (mk.stringNumber - 1) * stringSpacing;

      if (mk.isAnchor) {
        ctx.strokeStyle = "#2DD4BF";
        ctx.lineWidth = 8;
        ctx.beginPath();
        ctx.arc(cx, cy, dotR + 9, 0, Math.PI * 2);
        ctx.stroke();
      }

      ctx.fillStyle = fingerColors[mk.finger] || "#FACC15";
      ctx.beginPath();
      ctx.arc(cx, cy, dotR, 0, Math.PI * 2);
      ctx.fill();

      ctx.strokeStyle = "rgba(255,255,255,0.85)";
      ctx.lineWidth = 3;
      ctx.stroke();

      ctx.fillStyle = fingerTextColors[mk.finger] || "#0A0E14";
      ctx.font = "900 30px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(String(mk.finger), cx, cy + 10);

      if (showNotes && mk.noteName) {
        ctx.fillStyle = "#0E1117";
        ctx.fillRect(cx + dotR + 6, cy - 20, 44, 28);
        ctx.strokeStyle = fingerColors[mk.finger] || "#FACC15";
        ctx.lineWidth = 2;
        ctx.strokeRect(cx + dotR + 6, cy - 20, 44, 28);
        ctx.fillStyle = "#FFFFFF";
        ctx.font = "bold 20px sans-serif";
        ctx.fillText(mk.noteName, cx + dotR + 28, cy + 1);
      }
    }
  }

  function renderUI(state) {
    latestState = state;
    document.getElementById("lessonTitle").textContent = state.lessonTitle || "FretFlow TV";
    document.getElementById("headline").textContent = state.headline || "";
    document.getElementById("tip").textContent = state.coachTip || "";

    var symEl = document.getElementById("chordSymbol");
    var nameEl = document.getElementById("chordName");
    if (state.currentChord) {
      symEl.textContent = state.currentChord.chordSymbol;
      nameEl.textContent = state.currentChord.chordName;
    } else {
      symEl.textContent = "—";
      nameEl.textContent = "";
    }

    renderTimeline(state);

    var beatsEl = document.getElementById("beats");
    var html = "";
    var total = state.beatsPerBar || 4;
    for (var b = 1; b <= total; b++) {
      var cls = "beat-dot";
      if (state.isGroovePlaying && b === state.currentBeat) {
        cls += state.isCountingIn ? " beat-countin" : (b === 1 ? " beat-active-1" : " beat-active");
      }
      html += '<div class="' + cls + '">' + b + '</div>';
    }
    beatsEl.innerHTML = html;

    var meta = state.isCountingIn
      ? ("COUNT-IN: " + state.countInBeat + "  •  " + state.bpm + " BPM")
      : (state.isGroovePlaying
          ? ("GROOVE LIVE  •  " + state.bpm + " BPM")
          : ("Slide " + state.slideNumber + " of " + state.totalSlides + "  •  " + state.bpm + " BPM"));
    document.getElementById("meta").textContent = meta;

    drawFretboard(state);
    handleIncomingAudio(state);
  }

  function poll() {
    var xhr = new XMLHttpRequest();
    xhr.open("GET", "/state?t=" + Date.now(), true);
    xhr.onreadystatechange = function() {
      if (xhr.readyState === 4 && xhr.status === 200) {
        try {
          var data = JSON.parse(xhr.responseText);
          renderUI(data);
        } catch (e) {}
      }
    };
    xhr.send();
  }

  poll();
  setInterval(poll, 160);
})();
</script>
</body>
</html>
        """.trimIndent()
    }
}
