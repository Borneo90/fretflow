/**
 * FretFlow Interactive Horizontal Canvas Fretboard
 * Matches Android InteractiveFretboard:
 * - Yousician finger colors (1 Yellow, 2 Pink, 3 Blue, 4 Orange, Open Gray)
 * - Pulsing Teal anchor halos, Barre bars, Strum Zone arrow, pearl inlays
 * - Supports Note Names, R-3-5 Intervals, 12-Fret Full Neck, Left-Handed flip, & Tap-a-String!
 */
window.FretFlowBoard = (function () {
  "use strict";

  var FINGER_COLORS = { 1: "#FACC15", 2: "#EC4899", 3: "#3B82F6", 4: "#F97316" };
  var FINGER_TEXT = { 1: "#0A0E14", 2: "#FFFFFF", 3: "#FFFFFF", 4: "#0A0E14" };
  var OPEN_LABELS = { 6: "E", 5: "A", 4: "D", 3: "G", 2: "B", 1: "e" };

  function draw(canvas, chord, opts) {
    if (!canvas || !chord) return;
    var ctx = canvas.getContext("2d");
    var dpr = window.devicePixelRatio || 1;
    var fullNeck = !!opts.fullNeck;
    var cssW = fullNeck ? Math.max(canvas.parentElement.clientWidth || 720, 860) : (canvas.parentElement.clientWidth || 640);
    var cssH = opts.compact ? 195 : 236;

    if (canvas.width !== Math.round(cssW * dpr) || canvas.height !== Math.round(cssH * dpr)) {
      canvas.width = Math.round(cssW * dpr);
      canvas.height = Math.round(cssH * dpr);
      canvas.style.width = cssW + "px";
      canvas.style.height = cssH + "px";
    }

    ctx.save();
    ctx.scale(dpr, dpr);
    ctx.clearRect(0, 0, cssW, cssH);

    var leftHanded = !!opts.leftHanded;
    var showNotes = !!opts.showNotes;
    var showIntervals = !!opts.showIntervals;
    var highlightedString = opts.highlightedString || null;

    var startFret = fullNeck ? 1 : (chord.startFret || 1);
    var endFret = fullNeck ? 12 : (chord.endFret || (startFret + 4));
    var fretCount = fullNeck ? 12 : Math.max(5, endFret - startFret + 1);

    var topPad = 20, bottomPad = 28, openCol = 54, edgePad = 12, nutW = 8;
    var boardH = cssH - topPad - bottomPad;
    var stringSpacing = boardH / 5;
    var neckLeft = leftHanded ? edgePad : openCol;
    var neckRight = leftHanded ? (cssW - openCol) : (cssW - edgePad);
    var neckW = neckRight - neckLeft;
    var fretW = neckW / fretCount;

    // Store geometry for click/tap-a-string detection
    canvas._boardMetrics = { topPad: topPad, stringSpacing: stringSpacing, chord: chord };

    function fretCenterX(f) {
      var idx = f - startFret;
      return leftHanded ? (neckRight - (idx + 0.5) * fretW) : (neckLeft + (idx + 0.5) * fretW);
    }
    function fretWireX(i) {
      return leftHanded ? (neckRight - i * fretW) : (neckLeft + i * fretW);
    }

    // 1. Rosewood fretboard body
    var grad = ctx.createLinearGradient(0, topPad, 0, topPad + boardH);
    grad.addColorStop(0, "#32251E");
    grad.addColorStop(0.5, "#241B16");
    grad.addColorStop(1, "#32251E");
    roundRect(ctx, neckLeft, topPad - 8, neckW, boardH + 16, 10);
    ctx.fillStyle = grad;
    ctx.fill();
    ctx.strokeStyle = "rgba(45, 56, 77, 0.85)";
    ctx.lineWidth = 1.5;
    ctx.stroke();

    // 2. Pearl inlays (frets 3, 5, 7, 9, 12)
    ctx.fillStyle = "rgba(226, 232, 240, 0.24)";
    for (var i = 0; i < fretCount; i++) {
      var fn = startFret + i;
      var cxInlay = fretCenterX(fn);
      if (fn === 3 || fn === 5 || fn === 7 || fn === 9) {
        ctx.beginPath();
        ctx.arc(cxInlay, topPad + boardH / 2, 6, 0, Math.PI * 2);
        ctx.fill();
      } else if (fn === 12) {
        ctx.beginPath(); ctx.arc(cxInlay, topPad + stringSpacing * 1.5, 5.5, 0, Math.PI * 2); ctx.fill();
        ctx.beginPath(); ctx.arc(cxInlay, topPad + stringSpacing * 3.5, 5.5, 0, Math.PI * 2); ctx.fill();
      }
    }

    // 3. Ivory nut & nickel fret wires
    for (var f = 0; f <= fretCount; f++) {
      var x = fretWireX(f);
      if (f === 0 && startFret === 1) {
        ctx.fillStyle = "#F5EFE6";
        ctx.fillRect(leftHanded ? x - nutW : x, topPad - 8, nutW, boardH + 16);
      } else {
        ctx.strokeStyle = "rgba(148, 163, 184, 0.65)";
        ctx.lineWidth = 2.2;
        ctx.beginPath();
        ctx.moveTo(x, topPad - 7);
        ctx.lineTo(x, topPad + boardH + 7);
        ctx.stroke();
      }
    }

    // 4. Fret numbers underneath
    ctx.fillStyle = "#94A3B8";
    ctx.font = "600 11px system-ui, -apple-system, sans-serif";
    ctx.textAlign = "center";
    ctx.textBaseline = "top";
    for (var n = 0; n < fretCount; n++) {
      var num = startFret + n;
      ctx.fillText(String(num), fretCenterX(num), topPad + boardH + 10);
    }

    // Open & Muted lookups
    var mutedMap = {}, openMap = {};
    (chord.mutedStrings || []).forEach(function (s) { mutedMap[s] = true; });
    (chord.openStrings || []).forEach(function (o) { openMap[o.stringNumber] = o.noteName; });

    // 5. Strum Zone Arrow
    var activeRows = [];
    for (var ar = 0; ar < 6; ar++) { if (!mutedMap[ar + 1]) activeRows.push(ar); }
    if (activeRows.length >= 2) {
      var ax = leftHanded ? (cssW - 10) : 10;
      var sy = topPad + activeRows[activeRows.length - 1] * stringSpacing + 4;
      var ey = topPad + activeRows[0] * stringSpacing - 4;
      ctx.strokeStyle = "rgba(245, 158, 11, 0.85)";
      ctx.lineWidth = 2.2;
      ctx.beginPath(); ctx.moveTo(ax, sy); ctx.lineTo(ax, ey); ctx.stroke();
      ctx.fillStyle = "#F59E0B";
      ctx.beginPath(); ctx.arc(ax, sy, 3.2, 0, Math.PI * 2); ctx.fill();
      ctx.beginPath();
      ctx.moveTo(ax, ey); ctx.lineTo(ax - 4, ey + 6);
      ctx.moveTo(ax, ey); ctx.lineTo(ax + 4, ey + 6);
      ctx.stroke();
    }

    // 6. Strings & Open/Muted badges
    var markerX = leftHanded ? (cssW - openCol * 0.54) : (openCol * 0.56);
    ctx.textBaseline = "middle";
    for (var row = 0; row < 6; row++) {
      var sNum = row + 1;
      var y = topPad + row * stringSpacing;
      var isMuted = !!mutedMap[sNum];
      var isHi = highlightedString === sNum && !isMuted;
      var thick = 1.5 + row * 0.55;

      if (isHi) {
        ctx.strokeStyle = "rgba(251, 191, 36, 0.45)";
        ctx.lineWidth = thick + 8;
        ctx.beginPath(); ctx.moveTo(neckLeft, y); ctx.lineTo(neckRight, y); ctx.stroke();
      }
      ctx.strokeStyle = isHi ? "#FBBF24" : (isMuted ? "rgba(100,116,139,0.35)" : "rgba(214,199,178,0.88)");
      ctx.lineWidth = thick;
      ctx.beginPath(); ctx.moveTo(neckLeft, y); ctx.lineTo(neckRight, y); ctx.stroke();

      ctx.textAlign = "center";
      if (isMuted) {
        ctx.fillStyle = "#F43F5E";
        ctx.font = "800 13px system-ui, sans-serif";
        ctx.fillText("X", markerX, y + 0.5);
      } else if (openMap[sNum]) {
        var rColor = isHi ? "#FBBF24" : "#CBD5E1";
        ctx.fillStyle = "rgba(203, 213, 225, 0.16)";
        ctx.beginPath(); ctx.arc(markerX, y, 10.5, 0, Math.PI * 2); ctx.fill();
        ctx.strokeStyle = rColor;
        ctx.lineWidth = 2;
        ctx.stroke();
        ctx.fillStyle = rColor;
        ctx.font = "700 10.5px system-ui, sans-serif";
        ctx.fillText(showNotes ? openMap[sNum] : "O", markerX, y + 0.5);
      } else {
        ctx.fillStyle = "#64748B";
        ctx.font = "600 11px system-ui, sans-serif";
        ctx.fillText(OPEN_LABELS[sNum], markerX, y + 0.5);
      }
    }

    var dotR = opts.compact ? 11.5 : (fretCount > 6 ? 11.5 : 14);

    // 7. Barre Bars (underneath finger dots)
    (chord.barres || []).forEach(function (br) {
      if (br.fret < startFret || br.fret >= startFret + fretCount) return;
      var lo = Math.min(br.fromString, br.toString);
      var hi = Math.max(br.fromString, br.toString);
      var bx = fretCenterX(br.fret);
      var bTop = topPad + (lo - 1) * stringSpacing - dotR * 0.92;
      var bBot = topPad + (hi - 1) * stringSpacing + dotR * 0.92;
      var halfW = dotR * 0.78;
      roundRect(ctx, bx - halfW, bTop, halfW * 2, bBot - bTop, halfW);
      ctx.fillStyle = FINGER_COLORS[br.finger] || "#FACC15";
      ctx.fill();
      ctx.strokeStyle = "rgba(255,255,255,0.85)";
      ctx.lineWidth = 1.8;
      ctx.stroke();

      ctx.fillStyle = FINGER_TEXT[br.finger] || "#0A0E14";
      ctx.font = "800 12px system-ui, sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(String(br.finger), bx, (bTop + bBot) / 2 + 0.5);
    });

    // 8. Finger Dots + Anchor Halos + Optional Note/Interval Badges
    (chord.markers || []).forEach(function (m) {
      if (m.fret < startFret || m.fret >= startFret + fretCount) return;
      var cx = fretCenterX(m.fret);
      var cy = topPad + (m.stringNumber - 1) * stringSpacing;
      var color = FINGER_COLORS[m.finger] || "#FACC15";

      if (m.isAnchor) {
        ctx.fillStyle = "rgba(45, 212, 191, 0.25)";
        ctx.beginPath(); ctx.arc(cx, cy, dotR + 6, 0, Math.PI * 2); ctx.fill();
        ctx.strokeStyle = "#2DD4BF";
        ctx.lineWidth = 3;
        ctx.beginPath(); ctx.arc(cx, cy, dotR + 3.5, 0, Math.PI * 2); ctx.stroke();
      }

      ctx.fillStyle = color;
      ctx.beginPath(); ctx.arc(cx, cy, dotR, 0, Math.PI * 2); ctx.fill();
      ctx.strokeStyle = (showIntervals && m.isRoot) ? "#2DD4BF" : "rgba(255,255,255,0.85)";
      ctx.lineWidth = (showIntervals && m.isRoot) ? 3 : 1.8;
      ctx.stroke();

      var centerLabel = (showIntervals && m.intervalLabel) ? m.intervalLabel : String(m.finger);
      ctx.fillStyle = FINGER_TEXT[m.finger] || "#0A0E14";
      ctx.font = (centerLabel.length > 1 ? "800 10px" : "800 13px") + " system-ui, sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(centerLabel, cx, cy + 0.5);

      if (showNotes && m.noteName) {
        var nw = m.noteName.length > 1 ? 24 : 18;
        var nh = 16;
        var px = cx + dotR * 0.55;
        var py = cy - dotR - 6;
        roundRect(ctx, px, py, nw, nh, 5);
        ctx.fillStyle = "rgba(14, 17, 23, 0.94)";
        ctx.fill();
        ctx.strokeStyle = color;
        ctx.lineWidth = 1.3;
        ctx.stroke();
        ctx.fillStyle = "#F8FAFC";
        ctx.font = "700 9.5px system-ui, sans-serif";
        ctx.fillText(m.noteName, px + nw / 2, py + nh / 2 + 0.5);
      }
    });

    ctx.restore();
  }

  function bindStringTap(canvas, onStringTap) {
    if (!canvas || canvas._tapBound) return;
    canvas._tapBound = true;
    canvas.style.cursor = "pointer";
    canvas.addEventListener("click", function (ev) {
      var m = canvas._boardMetrics;
      if (!m || !m.chord) return;
      var rect = canvas.getBoundingClientRect();
      var y = ev.clientY - rect.top;
      var row = Math.max(0, Math.min(5, Math.round((y - m.topPad) / m.stringSpacing)));
      var stringNum = row + 1;
      var muted = m.chord.mutedStrings || [];
      if (muted.indexOf(stringNum) >= 0) return;
      var fret = window.FretFlowAudio.chordFretForString(m.chord, stringNum);
      var note = window.FretFlowAudio.noteNameFor(stringNum, fret);
      onStringTap(stringNum, fret, note);
    });
  }

  function roundRect(ctx, x, y, w, h, r) {
    var rad = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.arcTo(x + w, y, x + w, y + h, rad);
    ctx.arcTo(x + w, y + h, x, y + h, rad);
    ctx.arcTo(x, y + h, x, y, rad);
    ctx.arcTo(x, y, x + w, y, rad);
    ctx.closePath();
  }

  return { draw: draw, bindStringTap: bindStringTap };
})();
