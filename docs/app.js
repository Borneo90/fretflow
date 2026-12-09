/**
 * FretFlow Standalone Web App (GitHub Pages / PWA)
 * Full 36-lesson Home Dashboard, Lesson Player, & Active-Recall Flashcard Quiz
 * synced from docs/data/curriculum.json + localStorage mastery persistence.
 */
(function () {
  "use strict";

  var STORAGE_KEY = "fretflow_web_progress_v1";
  var STAGE_TABS = [
    { number: 1, shortLabel: "Stage 1", fullTitle: "Beginner Foundations" },
    { number: 2, shortLabel: "Stage 2", fullTitle: "Neck Map & Barre Chords" },
    { number: 3, shortLabel: "Stage 3", fullTitle: "Harmony, Keys & 7th Chords" },
    { number: 4, shortLabel: "Stage 4", fullTitle: "Triads, CAGED & Voice Leading" }
  ];
  var SUB_LABELS = ["1", "&", "2", "&", "3", "&", "4", "&"];
  var STROKE_META = {
    D: { symbol: "↓", cls: "" },
    U: { symbol: "↑", cls: "up" },
    M: { symbol: "×", cls: "mute" },
    R: { symbol: "·", cls: "rest" }
  };
  var DEFAULT_PATTERNS = {
    1: { name: "Steady 4/4 Down-Strums", steps: ["D", "R", "D", "R", "D", "R", "D", "R"] },
    2: { name: "Classic Folk Groove", steps: ["D", "R", "D", "U", "R", "U", "D", "R"] },
    3: { name: "Pop Acoustic Pattern", steps: ["D", "R", "D", "U", "R", "U", "D", "U"] }
  };
  var FINGER_NAMES = { 1: "Index", 2: "Middle", 3: "Ring", 4: "Pinky" };
  var FINGER_COLORS = { 1: "#FACC15", 2: "#EC4899", 3: "#3B82F6", 4: "#F97316" };
  var FINGER_ON_TEXT = { 1: "#0A0E14", 2: "#FFFFFF", 3: "#FFFFFF", 4: "#0A0E14" };

  // Global app state
  var appState = {
    lessons: [],
    strumPatterns: [],
    progress: loadProgress(),
    route: "home", // "home" | "lesson" | "quiz"
    selectedStage: 1,
    activeLessonId: null,
    // Lesson player state
    slideIndex: 0,
    showNotes: false,
    showIntervals: false,
    fullNeck: false,
    showingSecondary: false,
    bpm: 76,
    playGuideGuitar: true,
    localChordIndex: 0,
    manualReps: 0,
    showDrillNotes: false,
    customDrillPatternId: null,
    showPatternMenu: false,
    highlightedString: null,
    statusMessage: null,
    patternDemoSub: -1,
    groove: {
      isPlaying: false, isCountingIn: false, countInBeat: 0,
      currentBeat: 1, currentSubdivision: 0, activeChordIndex: 0, completedCycles: 0
    },
    // Quiz state
    quiz: null
  };

  function loadProgress() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        var parsed = JSON.parse(raw);
        return {
          masteredLessonIds: parsed.masteredLessonIds || [],
          completedDrillLessonIds: parsed.completedDrillLessonIds || [],
          cardMastery: parsed.cardMastery || {},
          developerMode: !!parsed.developerMode,
          showNoteNamesDefault: !!parsed.showNoteNamesDefault,
          leftHandedMode: !!parsed.leftHandedMode
        };
      }
    } catch (e) {}
    return {
      masteredLessonIds: [],
      completedDrillLessonIds: [],
      cardMastery: {},
      developerMode: false,
      showNoteNamesDefault: false,
      leftHandedMode: false
    };
  }

  function saveProgress() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(appState.progress)); } catch (e) {}
  }

  function getLesson(id) {
    for (var i = 0; i < appState.lessons.length; i++) {
      if (appState.lessons[i].id === id) return appState.lessons[i];
    }
    return null;
  }

  function isLessonMastered(id) { return appState.progress.masteredLessonIds.indexOf(id) >= 0; }
  function isDrillDone(id) { return appState.progress.completedDrillLessonIds.indexOf(id) >= 0; }
  function isLessonUnlocked(lesson) {
    if (appState.progress.developerMode || lesson.orderIndex === 1) return true;
    var prev = null;
    for (var i = 0; i < appState.lessons.length; i++) {
      if (appState.lessons[i].orderIndex === lesson.orderIndex - 1) { prev = appState.lessons[i]; break; }
    }
    return !prev || isLessonMastered(prev.id);
  }
  function masteredCardCount(lesson) {
    var c = 0;
    lesson.quizDeck.forEach(function (card) {
      if (appState.progress.cardMastery[card.id] === "MASTERED") c++;
    });
    return c;
  }

  function markDrillDone(lessonId) {
    if (!isDrillDone(lessonId)) {
      appState.progress.completedDrillLessonIds.push(lessonId);
      saveProgress();
    }
  }
  function markLessonMastered(lessonId) {
    if (!isLessonMastered(lessonId)) {
      appState.progress.masteredLessonIds.push(lessonId);
      saveProgress();
    }
  }

  function stopAudioAndResetGroove() {
    window.FretFlowAudio.stopAll();
    appState.highlightedString = null;
    appState.statusMessage = null;
    appState.patternDemoSub = -1;
    appState.groove = {
      isPlaying: false, isCountingIn: false, countInBeat: 0,
      currentBeat: 1, currentSubdivision: 0, activeChordIndex: 0, completedCycles: 0
    };
  }

  function openHome() {
    stopAudioAndResetGroove();
    appState.route = "home";
    render();
    window.scrollTo(0, 0);
  }

  function openLesson(lessonId) {
    var lesson = getLesson(lessonId);
    if (!lesson) return;
    stopAudioAndResetGroove();
    appState.route = "lesson";
    appState.activeLessonId = lessonId;
    appState.slideIndex = 0;
    appState.showNotes = appState.progress.showNoteNamesDefault;
    appState.showIntervals = false;
    appState.fullNeck = false;
    appState.showingSecondary = false;
    appState.bpm = lesson.backingTrackConfig.defaultBpm;
    appState.playGuideGuitar = true;
    appState.localChordIndex = 0;
    appState.manualReps = 0;
    appState.showDrillNotes = false;
    appState.customDrillPatternId = null;
    appState.showPatternMenu = false;
    render();
    window.scrollTo(0, 0);
  }

  function openQuiz(lessonId) {
    var lesson = getLesson(lessonId);
    if (!lesson) return;
    stopAudioAndResetGroove();
    appState.route = "quiz";
    appState.activeLessonId = lessonId;
    appState.showNotes = true;
    appState.showIntervals = false;
    appState.fullNeck = false;
    appState.showingSecondary = false;
    appState.quiz = {
      totalUnique: lesson.quizDeck.length,
      queue: lesson.quizDeck.slice(0),
      isRevealed: false,
      masteredIds: {},
      missedIds: {},
      retryCount: 0
    };
    render();
    window.scrollTo(0, 0);
  }

  function selectSlide(idx) {
    var lesson = getLesson(appState.activeLessonId);
    if (!lesson) return;
    stopAudioAndResetGroove();
    appState.slideIndex = Math.max(0, Math.min(lesson.slides.length - 1, idx));
    appState.showingSecondary = false;
    appState.localChordIndex = 0;
    appState.manualReps = 0;
    appState.showDrillNotes = false;
    appState.customDrillPatternId = null;
    appState.showPatternMenu = false;
    render();
    window.scrollTo(0, 0);
  }

  function getLearnedPatternsForLesson(lesson) {
    if (!appState.strumPatterns.length) return [];
    if (appState.progress.developerMode) return appState.strumPatterns.slice(0);
    return appState.strumPatterns.filter(function (p) {
      return p.introducedInLesson <= lesson.orderIndex;
    });
  }

  function formatPatternArrows(steps) {
    return (steps || []).slice(0, 8).map(function (c) {
      return (STROKE_META[c] || STROKE_META.R).symbol;
    }).join(" ");
  }

  function getActiveSlidePattern(lesson, slide) {
    if (slide.slideType === "PRACTICE_DRILL" && appState.customDrillPatternId) {
      var found = appState.strumPatterns.find(function (p) { return p.id === appState.customDrillPatternId; });
      if (found) return found;
    }
    if (slide.strumPattern) return slide.strumPattern;
    return DEFAULT_PATTERNS[lesson.orderIndex] || DEFAULT_PATTERNS[3];
  }

  function getDisplayedChord(slide) {
    if (!slide) return null;
    if (slide.slideType === "TRANSITION") {
      var showSec = appState.groove.isPlaying
        ? (appState.groove.activeChordIndex % 2 === 1)
        : appState.showingSecondary;
      return (showSec && slide.secondaryFretboardState) ? slide.secondaryFretboardState : slide.fretboardState;
    }
    if (slide.slideType === "PRACTICE_DRILL" && slide.chordLoop && slide.chordLoop.length) {
      var idx = appState.groove.isPlaying
        ? (appState.groove.activeChordIndex % slide.chordLoop.length)
        : (appState.localChordIndex % slide.chordLoop.length);
      return slide.chordLoop[idx];
    }
    return slide.fretboardState;
  }

  function esc(str) {
    return String(str || "")
      .replace(/&/g, "&amp;").replace(/</g, "&lt;")
      .replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }

  // ==================== RENDER DISPATCH ====================
  function render() {
    var root = document.getElementById("app");
    if (appState.route === "lesson") {
      renderLessonPlayer(root);
    } else if (appState.route === "quiz") {
      renderFlashcardQuiz(root);
    } else {
      renderHome(root);
    }
  }

  // ==================== HOME SCREEN ====================
  function renderHome(root) {
    var lessons = appState.lessons;
    var masteredTotal = lessons.filter(function (l) { return isLessonMastered(l.id); }).length;
    var pct = lessons.length ? Math.round((masteredTotal / lessons.length) * 100) : 0;
    var nextLesson = lessons.find(function (l) { return !isLessonMastered(l.id); }) || lessons[0];

    var stageTabsHtml = STAGE_TABS.map(function (tab) {
      var stLessons = lessons.filter(function (l) { return l.stageNumber === tab.number; });
      var stDone = stLessons.filter(function (l) { return isLessonMastered(l.id); }).length;
      var active = appState.selectedStage === tab.number ? "active" : "";
      return '<button class="stage-tab ' + active + '" data-stage="' + tab.number + '">'
        + '<span class="stage-tab-label">' + tab.shortLabel + '</span>'
        + '<span class="stage-tab-count">' + stDone + '/' + stLessons.length + '</span>'
        + '</button>';
    }).join("");

    var activeTab = STAGE_TABS.find(function (t) { return t.number === appState.selectedStage; }) || STAGE_TABS[0];
    var stageLessons = lessons.filter(function (l) { return l.stageNumber === appState.selectedStage; });

    // Group by unit
    var units = [];
    var unitMap = {};
    stageLessons.forEach(function (l) {
      if (!unitMap[l.unitNumber]) {
        unitMap[l.unitNumber] = { num: l.unitNumber, title: l.unitTitle, lessons: [] };
        units.push(unitMap[l.unitNumber]);
      }
      unitMap[l.unitNumber].lessons.push(l);
    });

    var unitsHtml = units.map(function (u) {
      var cards = u.lessons.map(function (l) {
        var mastered = isLessonMastered(l.id);
        var drillDone = isDrillDone(l.id);
        var unlocked = isLessonUnlocked(l);
        var mCards = masteredCardCount(l);
        var pillCls = mastered ? "status-mastered" : (appState.progress.developerMode ? "status-dev" : (unlocked ? "status-ready" : "status-soft"));
        var pillTxt = mastered ? "Mastered" : (appState.progress.developerMode ? "Dev Unlocked" : (unlocked ? "Ready" : "Soft Locked"));
        var tags = l.chordsIntroduced.map(function (c) { return '<span class="chord-tag">' + esc(c) + '</span>'; }).join("");

        return '<div class="lesson-card ' + (mastered ? "mastered" : "") + '">'
          + '<div class="lesson-top">'
          + '  <div><span class="lesson-num">' + l.orderIndex + '</span><span class="lesson-meta">LESSON ' + l.orderIndex + ' • ' + l.estimatedMinutes + ' MIN</span></div>'
          + '  <span class="status-pill ' + pillCls + '">' + pillTxt + '</span>'
          + '</div>'
          + '<h3 class="lesson-title">' + esc(l.title) + '</h3>'
          + '<p class="lesson-sub">' + esc(l.subtitle) + '</p>'
          + '<div class="chord-tags">' + tags + '</div>'
          + '<div class="goal-box"><div class="goal-kicker ' + (drillDone ? "done" : "") + '">' + (drillDone ? "✓ Daily Goal Completed" : "Daily Practice Goal") + '</div>' + esc(l.dailyDrillGoal) + '</div>'
          + '<div class="lesson-stats"><span>' + l.slides.length + ' micro-slides</span><span>Flashcards: ' + mCards + '/' + l.quizDeck.length + ' mastered</span></div>'
          + '<div class="lesson-actions">'
          + '  <button class="' + (unlocked ? "btn-primary" : "btn-surface") + '" style="flex:1.25" data-open-lesson="' + l.id + '">▶ ' + (unlocked ? "Start Lesson" : "Preview") + '</button>'
          + '  <button class="btn-outline btn-outline-sky" style="flex:0.95" data-open-quiz="' + l.id + '">Quiz (' + l.quizDeck.length + ')</button>'
          + '</div>'
          + '</div>';
      }).join("");

      return '<div class="unit-header"><span class="unit-badge">UNIT ' + u.num + '</span><span class="unit-title">' + esc(u.title) + '</span></div>'
        + '<div class="lesson-grid">' + cards + '</div>';
    }).join("");

    root.innerHTML = ''
      + '<div class="home-container">'
      + '  <div class="topbar-brand">'
      + '    <div class="brand-left">'
      + '      <div class="brand-icon">♪</div>'
      + '      <div><h1 class="brand-title">FretFlow</h1><p class="brand-sub">36-Lesson Beginner → Intermediate Guitar Mastery</p></div>'
      + '    </div>'
      + '    <span class="pill-badge">● Web Audio Live</span>'
      + '  </div>'

      + '  <div class="card">'
      + '    <div class="mastery-row"><strong>Overall Mastery</strong><span class="mastery-count">' + masteredTotal + ' / ' + lessons.length + ' Mastered</span></div>'
      + '    <div class="progress-track"><div class="progress-fill" style="width:' + pct + '%"></div></div>'
      + (nextLesson ? (
          '    <button class="continue-btn" data-open-lesson="' + nextLesson.id + '">'
        + '      <div><div class="continue-kicker">CONTINUE • LESSON ' + nextLesson.orderIndex + '</div><div class="continue-title">' + esc(nextLesson.title) + '</div></div>'
        + '      <span class="continue-arrow">▶</span>'
        + '    </button>'
        ) : "")
      + '    <div class="chip-row">'
      + '      <button class="chip ' + (appState.progress.showNoteNamesDefault ? "active-sky" : "") + '" id="toggleNotesDef">Note Names: ' + (appState.progress.showNoteNamesDefault ? "ON" : "OFF") + '</button>'
      + '      <button class="chip ' + (appState.progress.leftHandedMode ? "active-amber" : "") + '" id="toggleLeftHand">' + (appState.progress.leftHandedMode ? "Left-Handed Neck" : "Right-Handed Neck") + '</button>'
      + '    </div>'
      + '  </div>'

      + '  <div class="card dev-card ' + (appState.progress.developerMode ? "on" : "") + '">'
      + '    <div class="dev-row">'
      + '      <div><strong>Developer Mode</strong><div class="brand-sub">' + (appState.progress.developerMode ? "All 36 lessons & quizzes unlocked freely" : "Enable to jump into any Stage 1–4 lesson freely") + '</div></div>'
      + '      <button class="switch-btn ' + (appState.progress.developerMode ? "on" : "") + '" id="toggleDevMode" aria-label="Toggle Developer Mode"><span class="switch-knob"></span></button>'
      + '    </div>'
      + (appState.progress.developerMode ? '<button class="reset-btn" id="resetProgressBtn">↺ Reset All Mastery</button>' : '')
      + '  </div>'

      + '  <div class="stage-tabs">' + stageTabsHtml + '</div>'
      + '  <h2 class="stage-heading">' + activeTab.shortLabel + ': ' + activeTab.fullTitle + '</h2>'
      + unitsHtml
      + '</div>';

    // Bind events
    root.querySelectorAll("[data-stage]").forEach(function (btn) {
      btn.onclick = function () {
        appState.selectedStage = parseInt(btn.getAttribute("data-stage"), 10);
        render();
      };
    });
    root.querySelectorAll("[data-open-lesson]").forEach(function (btn) {
      btn.onclick = function () { openLesson(btn.getAttribute("data-open-lesson")); };
    });
    root.querySelectorAll("[data-open-quiz]").forEach(function (btn) {
      btn.onclick = function () { openQuiz(btn.getAttribute("data-open-quiz")); };
    });
    document.getElementById("toggleDevMode").onclick = function () {
      appState.progress.developerMode = !appState.progress.developerMode;
      saveProgress(); render();
    };
    document.getElementById("toggleNotesDef").onclick = function () {
      appState.progress.showNoteNamesDefault = !appState.progress.showNoteNamesDefault;
      saveProgress(); render();
    };
    document.getElementById("toggleLeftHand").onclick = function () {
      appState.progress.leftHandedMode = !appState.progress.leftHandedMode;
      saveProgress(); render();
    };
    var resetBtn = document.getElementById("resetProgressBtn");
    if (resetBtn) {
      resetBtn.onclick = function () {
        appState.progress.masteredLessonIds = [];
        appState.progress.completedDrillLessonIds = [];
        appState.progress.cardMastery = {};
        saveProgress(); render();
      };
    }
  }

  // ==================== FRETBOARD & STRUM HELPERS ====================
  function buildFretboardCardHtml(chord, canvasId) {
    if (!chord) return "";
    var hasIntervals = (chord.markers || []).some(function (m) { return !!m.intervalLabel; });
    var hasAnchors = (chord.markers || []).some(function (m) { return !!m.isAnchor; });
    var fingers = [];
    (chord.markers || []).forEach(function (m) { if (fingers.indexOf(m.finger) < 0) fingers.push(m.finger); });
    (chord.barres || []).forEach(function (b) { if (fingers.indexOf(b.finger) < 0) fingers.push(b.finger); });
    fingers.sort();
    if (!fingers.length) fingers = [1, 2, 3, 4];

    var legendHtml = fingers.map(function (f) {
      return '<span class="legend-pill"><span class="legend-dot" style="background:' + FINGER_COLORS[f] + ';color:' + FINGER_ON_TEXT[f] + '">' + f + '</span>' + FINGER_NAMES[f] + '</span>';
    }).join("") + (hasAnchors ? '<span class="legend-pill legend-anchor">◎ Anchor (Keep Planted)</span>' : "");

    return '<div class="board-card">'
      + '  <div class="board-header">'
      + '    <div class="board-name-group">'
      + '      <span class="chord-badge">' + esc(chord.chordSymbol) + '</span>'
      + '      <div><div class="board-chord-name">' + esc(chord.chordName) + '</div>'
      + (chord.nashvilleNumber ? '<div class="board-fn">Function: ' + esc(chord.nashvilleNumber) + '</div>' : '')
      + '      </div>'
      + '    </div>'
      + '    <div class="board-toggles">'
      + (hasIntervals ? '<button class="mini-chip ' + (appState.showIntervals ? "on-amber" : "") + '" id="btnToggleIntervals">' + (appState.showIntervals ? "R-3-5" : "1-2-3") + '</button>' : '')
      + '      <button class="mini-chip ' + (appState.showNotes ? "on-sky" : "") + '" id="btnToggleNotes">' + (appState.showNotes ? "Notes: ON" : "Notes") + '</button>'
      + '      <button class="mini-chip ' + (appState.fullNeck ? "on-emerald" : "") + '" id="btnToggleNeck">' + (appState.fullNeck ? "12 Frets" : "Zoom") + '</button>'
      + '    </div>'
      + '  </div>'
      + '  <div class="board-scroll"><canvas id="' + canvasId + '"></canvas></div>'
      + '  <div class="board-hint">' + (appState.fullNeck ? "Scroll horizontally to view all 12 frets • " : "") + 'Tap any active string to hear its note</div>'
      + '  <div class="legend-row">' + legendHtml + '</div>'
      + '</div>';
  }

  function buildStrumStripHtml(pattern, activeSub, isPlaying) {
    var cells = pattern.steps.slice(0, 8).map(function (code, idx) {
      var m = STROKE_META[code] || STROKE_META.R;
      var cur = isPlaying && idx === activeSub;
      var cellCls = cur ? (code === "M" ? "active-mute" : "active") : "";
      return '<div class="strum-cell ' + cellCls + '" data-strum-idx="' + idx + '">'
        + '<div class="strum-arrow ' + m.cls + '">' + m.symbol + '</div>'
        + '<div class="strum-sub">' + SUB_LABELS[idx] + '</div>'
        + '</div>';
    }).join("");

    return '<div class="strum-card">'
      + '  <div class="strum-head">'
      + '    <div><span style="color:var(--amber);font-size:11px;font-weight:800">STRUM GUIDE</span> <span style="color:var(--text-sec);font-size:12px;margin-left:6px">' + esc(pattern.name) + '</span></div>'
      + '    <button class="mini-chip on-amber" id="btnHearPattern">▶ Hear</button>'
      + '  </div>'
      + '  <div class="strum-grid">' + cells + '</div>'
      + '</div>';
  }

  // ==================== LESSON PLAYER ====================
  function renderLessonPlayer(root) {
    var lesson = getLesson(appState.activeLessonId);
    if (!lesson) { openHome(); return; }
    var slide = lesson.slides[appState.slideIndex];
    var isDrill = slide.slideType === "PRACTICE_DRILL";
    var isTransition = slide.slideType === "TRANSITION";
    var displayedChord = getDisplayedChord(slide);
    var activePattern = getActiveSlidePattern(lesson, slide);
    var showStrum = (slide.slideType === "CHORD_SHAPE" || isDrill || !!slide.strumPattern);

    var stepperHtml = lesson.slides.map(function (s, idx) {
      var cls = idx === appState.slideIndex ? "active" : (idx < appState.slideIndex ? "done" : "");
      var isWarmup = s.slideType === "CONCEPT" && (s.headline || "").indexOf("New Strum Pattern") === 0;
      if (s.slideType === "PRACTICE_DRILL" || isWarmup) cls += " drill";
      var label = s.slideType === "PRACTICE_DRILL" ? "Drill" : (isWarmup ? "Strum" : String(idx + 1));
      return '<button class="step-pill ' + cls + '" data-slide="' + idx + '">' + label + '</button>';
    }).join("");

    var typeNames = { CONCEPT: "CORE IDEA", CHORD_SHAPE: "CHORD SHAPE", TRANSITION: "CHORD TRANSITION", PRACTICE_DRILL: "DAILY PRACTICE DRILL" };
    var showSec = appState.groove.isPlaying ? (appState.groove.activeChordIndex % 2 === 1) : appState.showingSecondary;

    // Transition controls block
    var transitionHtml = "";
    if (isTransition && slide.fretboardState && slide.secondaryFretboardState) {
      var loopTxt = appState.groove.isPlaying
        ? (appState.groove.isCountingIn ? ("Auto-Switch: Count-In " + appState.groove.countInBeat + "...") : ("Stop Auto-Switch (Beat " + appState.groove.currentBeat + " of 4)"))
        : ("⟳ Hands-Free Auto-Switch (" + slide.fretboardState.chordSymbol + " ↔ " + slide.secondaryFretboardState.chordSymbol + ")");
      transitionHtml = ''
        + '<div class="transition-row">'
        + '  <button class="chord-toggle-btn ' + (!showSec ? "active" : "") + '" id="btnChordA"><span class="chord-toggle-sym">' + esc(slide.fretboardState.chordSymbol) + '</span><span class="chord-toggle-sub">From: ' + esc(slide.fretboardState.chordName) + '</span></button>'
        + '  <span style="color:var(--amber);font-size:20px;font-weight:900">↔</span>'
        + '  <button class="chord-toggle-btn ' + (showSec ? "active" : "") + '" id="btnChordB"><span class="chord-toggle-sym">' + esc(slide.secondaryFretboardState.chordSymbol) + '</span><span class="chord-toggle-sub">To: ' + esc(slide.secondaryFretboardState.chordName) + '</span></button>'
        + '</div>'
        + '<button class="' + (appState.groove.isPlaying ? "btn-coral" : "btn-emerald") + '" id="btnAutoSwitch" style="width:100%">' + esc(loopTxt) + '</button>';
    }

    // Practice Drill Control Panel
    var drillHtml = "";
    if (isDrill && slide.chordLoop && slide.chordLoop.length) {
      var activeLoopIdx = appState.groove.isPlaying
        ? (appState.groove.activeChordIndex % slide.chordLoop.length)
        : (appState.localChordIndex % slide.chordLoop.length);
      var nextLoopIdx = (activeLoopIdx + 1) % slide.chordLoop.length;
      var beatsPerBar = lesson.backingTrackConfig.beatsPerChord || 4;
      var fillPct = appState.groove.isPlaying && !appState.groove.isCountingIn
        ? Math.round((appState.groove.currentBeat / beatsPerBar) * 100)
        : (appState.groove.isPlaying ? 0 : 100);
      var targetReps = slide.targetReps || 4;
      var reps = Math.max(appState.manualReps, appState.groove.completedCycles);
      var drillComplete = isDrillDone(lesson.id) || reps >= targetReps;

      var timelineTiles = slide.chordLoop.map(function (c, i) {
        var isNow = i === activeLoopIdx;
        var isNext = i === nextLoopIdx && slide.chordLoop.length > 1;
        var cls = isNow ? "active" : (isNext ? "next" : "");
        var tag = isNow ? (appState.groove.isCountingIn ? "READY" : "NOW") : (isNext ? "NEXT" : ("Bar " + (i + 1)));
        var w = isNow ? fillPct : 0;
        return '<button class="drill-chord-tile ' + cls + '" data-loop-idx="' + i + '">'
          + '<div class="drill-chord-fill" style="width:' + w + '%"></div>'
          + '<div class="drill-chord-inner"><div class="drill-chord-tag">' + tag + '</div><div class="drill-chord-sym">' + esc(c.chordSymbol) + '</div></div>'
          + '</button>';
      }).join("");

      var beatDots = "";
      for (var b = 1; b <= beatsPerBar; b++) {
        var bCls = "";
        if (appState.groove.isPlaying && b === appState.groove.currentBeat) {
          bCls = appState.groove.isCountingIn ? "b-count" : (b === 1 ? "b1" : "b-on");
        }
        beatDots += '<span class="beat-dot ' + bCls + '">' + b + '</span>';
      }

      var bpmText = appState.groove.isCountingIn
        ? ('<span style="color:var(--amber)">Count-In: ' + appState.groove.countInBeat + '...</span>')
        : (appState.bpm + ' BPM');

      var learnedPatterns = getLearnedPatternsForLesson(lesson);
      var defaultPatId = slide.strumPattern ? slide.strumPattern.id : null;
      var activePatId = activePattern.id || defaultPatId;
      var isUsingCustomPat = !!appState.customDrillPatternId && appState.customDrillPatternId !== defaultPatId;

      var patternMenuHtml = "";
      if (learnedPatterns.length > 1) {
        var drawerHtml = "";
        if (appState.showPatternMenu) {
          var optRows = learnedPatterns.map(function (p) {
            var isSel = p.id === activePatId;
            var isDef = p.id === defaultPatId;
            return '<button class="pattern-option ' + (isSel ? "selected" : "") + '" data-pick-pattern="' + esc(p.id) + '">'
              + '<div class="pattern-opt-left">'
              + '  <div class="pattern-opt-title">' + (isSel ? "✓ " : "") + esc(p.name)
              + '    <span class="pattern-opt-badge">L' + p.introducedInLesson + '</span>'
              + (isDef ? '<span class="pattern-opt-default">Lesson Default</span>' : '')
              + '  </div>'
              + '</div>'
              + '<span class="pattern-opt-arrows">' + formatPatternArrows(p.steps) + '</span>'
              + '</button>';
          }).join("");
          drawerHtml = '<div class="pattern-menu-drawer">'
            + '<div class="pattern-menu-hint">Practice these chords with any strumming pattern you\'ve learned' + (appState.progress.developerMode ? ' (All 16 unlocked in Dev Mode)' : '') + ' — switches live even while playing!</div>'
            + optRows
            + '</div>';
        }

        patternMenuHtml = ''
          + '<button class="pattern-menu-btn ' + (isUsingCustomPat ? "custom" : "") + '" id="btnPatternMenu">'
          + '  <span>⇄ Pattern: <strong style="color:' + (isUsingCustomPat ? "var(--sky)" : "var(--amber)") + '">' + esc(activePattern.name) + '</strong>'
          + (isUsingCustomPat ? ' <span class="pattern-opt-badge" style="color:var(--sky)">Custom</span>' : '')
          + '  </span>'
          + '  <span style="color:var(--text-sec);font-size:12px">' + (appState.showPatternMenu ? "Close ▲" : ("Learned (" + learnedPatterns.length + ") ▾")) + '</span>'
          + '</button>'
          + drawerHtml;
      }

      drillHtml = '<div class="card col-stack" style="gap:10px;padding:12px">'
        + '  <div class="drill-timeline">' + timelineTiles + '</div>'
        + '  <div class="beats-row">'
        + '    <strong style="font-size:15px">' + bpmText + '</strong>'
        + '    <div class="beat-dots">' + beatDots + '</div>'
        + '    <button class="mini-chip ' + (appState.playGuideGuitar ? "on-amber" : "on-sky") + '" id="btnToggleGuide">' + (appState.playGuideGuitar ? "Gtr+Drums" : "Drums Only") + '</button>'
        + '  </div>'
        + '  <input type="range" class="bpm-slider" id="bpmSlider" min="' + lesson.backingTrackConfig.minBpm + '" max="' + lesson.backingTrackConfig.maxBpm + '" value="' + appState.bpm + '" />'
        + '  <div style="display:flex;gap:8px">'
        + '    <button class="' + (appState.groove.isPlaying ? "btn-coral" : "btn-emerald") + '" style="flex:1.25" id="btnToggleGroove">' + (appState.groove.isPlaying ? "❚❚ Stop Groove" : "▶ Start Groove") + '</button>'
        + '    <button class="btn-outline" style="flex:1;border-color:' + (drillComplete ? "var(--emerald)" : "var(--border)") + ';color:' + (drillComplete ? "var(--emerald)" : "var(--text)") + '" id="btnAddRep">' + (drillComplete ? "✓ " : "+ ") + 'Reps ' + reps + '/' + targetReps + '</button>'
        + '  </div>'
        + patternMenuHtml
        + '</div>';
    }

    var notesHtml = '<div class="instruction-card">' + esc(slide.instructionText) + '</div>'
      + (slide.coachTip ? '<div class="tip-card"><div class="tip-title">💡 Coach Tip</div>' + esc(slide.coachTip) + '</div>' : '');

    var collapsibleNotesHtml = isDrill
      ? ('<button class="btn-outline" style="width:100%;height:42px;justify-content:space-between" id="btnToggleDrillNotes"><span>' + (appState.showDrillNotes ? "Hide Drill Instructions & Tip" : "Show Drill Instructions & Tip") + '</span><span>' + (appState.showDrillNotes ? "▲" : "▼") + '</span></button>' + (appState.showDrillNotes ? notesHtml : ""))
      : notesHtml;

    var activeSubForStrip = appState.groove.isPlaying && !appState.groove.isCountingIn
      ? appState.groove.currentSubdivision
      : appState.patternDemoSub;
    var stripPlaying = (appState.groove.isPlaying && !appState.groove.isCountingIn) || (appState.patternDemoSub >= 0);

    var isFirst = appState.slideIndex === 0;
    var isLast = appState.slideIndex === lesson.slides.length - 1;
    var demoLabel = isTransition ? "Demo A→B" : (slide.strumPattern && !isDrill ? "Play Pattern" : "Play Demo");

    root.innerHTML = ''
      + '<div class="player-shell">'
      + '  <header class="player-topbar"><div class="player-topbar-inner">'
      + '    <div class="player-nav-row">'
      + '      <button class="icon-btn" id="btnBackHome">← Lessons</button>'
      + '      <div class="player-title">Lesson ' + lesson.orderIndex + ': ' + esc(lesson.title) + '</div>'
      + '      <button class="icon-btn" style="color:var(--sky)" id="btnTopQuiz">Quiz</button>'
      + '    </div>'
      + '    <div class="stepper-row">' + stepperHtml + '</div>'
      + '  </div></header>'

      + '  <main class="player-main">'
      + (appState.statusMessage ? '<div class="status-toast">♪ ' + esc(appState.statusMessage) + '</div>' : '')
      + '    <div class="split-layout">'
      + '      <div class="col-stack">'
      + (displayedChord ? buildFretboardCardHtml(displayedChord, "lessonBoardCanvas") : '')
      + (showStrum && displayedChord ? buildStrumStripHtml(activePattern, activeSubForStrip, stripPlaying) : '')
      + (displayedChord && !isDrill ? '<button class="btn-outline btn-outline-sky" style="width:100%" id="btnPluckOneByOne">♪ Pluck ' + esc(displayedChord.chordSymbol) + ' String-by-String (Check Buzz)</button>' : '')
      + '      </div>'
      + '      <div class="col-stack">'
      + '        <div><span class="type-pill">' + (typeNames[slide.slideType] || "LESSON") + '</span><h2 class="slide-headline">' + esc(slide.headline) + '</h2></div>'
      + transitionHtml
      + drillHtml
      + collapsibleNotesHtml
      + '      </div>'
      + '    </div>'
      + '    <div class="kbd-hint">Keyboard shortcuts: ← / → Slides • Space Play/Stop Groove • P Play Demo</div>'
      + '  </main>'

      + '  <footer class="bottom-dock"><div class="bottom-dock-inner">'
      + '    <button class="btn-outline dock-btn" style="flex:1" id="btnPrevSlide" ' + (isFirst ? "disabled" : "") + '>← Prev</button>'
      + '    <button class="btn-surface dock-btn" style="flex:1.35" id="btnPlayDemo" ' + (!displayedChord ? "disabled" : "") + '>🔊 ' + demoLabel + '</button>'
      + '    <button class="' + (isLast ? "btn-emerald" : "btn-primary") + ' dock-btn" style="flex:1.05" id="btnNextSlide">' + (isLast ? "Quiz →" : "Next →") + '</button>'
      + '  </div></footer>'
      + '</div>';

    // Draw Canvas Fretboard & bind tap-a-string
    if (displayedChord) {
      var canvas = document.getElementById("lessonBoardCanvas");
      window.FretFlowBoard.draw(canvas, displayedChord, {
        showNotes: appState.showNotes,
        showIntervals: appState.showIntervals,
        fullNeck: appState.fullNeck,
        leftHanded: appState.progress.leftHandedMode,
        highlightedString: appState.highlightedString,
        compact: isDrill
      });
      window.FretFlowBoard.bindStringTap(canvas, function (sNum, fret, note) {
        appState.statusMessage = "String " + sNum + " • " + (fret === 0 ? "Open" : ("Fret " + fret)) + " (" + note + ")";
        window.FretFlowAudio.playSingleString(sNum, fret, function (hi) {
          appState.highlightedString = hi;
          if (!hi) appState.statusMessage = null;
          redrawLessonCanvasOnly(displayedChord, isDrill);
        });
        render();
      });
    }

    // Bind controls
    document.getElementById("btnBackHome").onclick = openHome;
    document.getElementById("btnTopQuiz").onclick = function () { openQuiz(lesson.id); };
    root.querySelectorAll("[data-slide]").forEach(function (b) {
      b.onclick = function () { selectSlide(parseInt(b.getAttribute("data-slide"), 10)); };
    });

    bindBoardToggles();

    var btnPluck = document.getElementById("btnPluckOneByOne");
    if (btnPluck && displayedChord) {
      btnPluck.onclick = function () {
        appState.statusMessage = "String-by-string: " + displayedChord.chordName;
        render();
        window.FretFlowAudio.playChordStrum(displayedChord, true, function (hi) {
          appState.highlightedString = hi;
          redrawLessonCanvasOnly(displayedChord, isDrill);
        }, function () {
          appState.statusMessage = null;
          render();
        });
      };
    }

    var btnHear = document.getElementById("btnHearPattern");
    if (btnHear && displayedChord) {
      btnHear.onclick = function () {
        runPatternDemo(displayedChord, activePattern);
      };
    }

    // Transition buttons
    var btnA = document.getElementById("btnChordA");
    if (btnA) btnA.onclick = function () { stopAudioAndResetGroove(); appState.showingSecondary = false; render(); };
    var btnB = document.getElementById("btnChordB");
    if (btnB) btnB.onclick = function () { stopAudioAndResetGroove(); appState.showingSecondary = true; render(); };
    var btnAuto = document.getElementById("btnAutoSwitch");
    if (btnAuto) {
      btnAuto.onclick = function () {
        if (appState.groove.isPlaying) {
          stopAudioAndResetGroove(); render();
        } else {
          startGrooveSession(
            lesson,
            [slide.fretboardState, slide.secondaryFretboardState],
            "Warm Acoustic Pulse",
            slide.strumPattern ? slide.strumPattern.steps : DEFAULT_PATTERNS[1].steps,
            true,
            null
          );
        }
      };
    }

    // Practice drill buttons
    root.querySelectorAll("[data-loop-idx]").forEach(function (tile) {
      tile.onclick = function () {
        var i = parseInt(tile.getAttribute("data-loop-idx"), 10);
        appState.localChordIndex = i;
        window.FretFlowAudio.selectChordIndex(i);
        render();
      };
    });
    var slider = document.getElementById("bpmSlider");
    if (slider) {
      slider.oninput = function () {
        appState.bpm = parseInt(slider.value, 10);
        window.FretFlowAudio.updateBpm(appState.bpm);
        var strong = root.querySelector(".beats-row strong");
        if (strong && !appState.groove.isCountingIn) strong.textContent = appState.bpm + " BPM";
      };
    }
    var btnGuide = document.getElementById("btnToggleGuide");
    if (btnGuide) {
      btnGuide.onclick = function () {
        appState.playGuideGuitar = !appState.playGuideGuitar;
        window.FretFlowAudio.setGuideGuitar(appState.playGuideGuitar);
        render();
      };
    }
    var btnGroove = document.getElementById("btnToggleGroove");
    if (btnGroove) {
      btnGroove.onclick = function () {
        if (appState.groove.isPlaying) {
          stopAudioAndResetGroove(); render();
        } else {
          appState.showDrillNotes = false;
          startGrooveSession(
            lesson,
            slide.chordLoop,
            lesson.backingTrackConfig.grooveName,
            activePattern.steps,
            appState.playGuideGuitar,
            slide.targetReps || 4
          );
        }
      };
    }
    var btnRep = document.getElementById("btnAddRep");
    if (btnRep) {
      btnRep.onclick = function () {
        appState.manualReps += 1;
        if (appState.manualReps >= (slide.targetReps || 4)) markDrillDone(lesson.id);
        render();
      };
    }
    var btnDrillNotes = document.getElementById("btnToggleDrillNotes");
    if (btnDrillNotes) {
      btnDrillNotes.onclick = function () { appState.showDrillNotes = !appState.showDrillNotes; render(); };
    }
    var btnPatternMenu = document.getElementById("btnPatternMenu");
    if (btnPatternMenu) {
      btnPatternMenu.onclick = function () { appState.showPatternMenu = !appState.showPatternMenu; render(); };
    }
    root.querySelectorAll("[data-pick-pattern]").forEach(function (optBtn) {
      optBtn.onclick = function () {
        var pickedId = optBtn.getAttribute("data-pick-pattern");
        var defaultId = slide.strumPattern ? slide.strumPattern.id : null;
        appState.customDrillPatternId = (pickedId === defaultId) ? null : pickedId;
        appState.showPatternMenu = false;
        var chosen = appState.strumPatterns.find(function (p) { return p.id === pickedId; });
        if (chosen) {
          window.FretFlowAudio.updateStrumSteps(chosen.steps);
        }
        render();
      };
    });

    // Bottom Dock
    document.getElementById("btnPrevSlide").onclick = function () { if (!isFirst) selectSlide(appState.slideIndex - 1); };
    document.getElementById("btnNextSlide").onclick = function () {
      if (!isLast) selectSlide(appState.slideIndex + 1);
      else openQuiz(lesson.id);
    };
    document.getElementById("btnPlayDemo").onclick = function () {
      triggerPrimaryLessonDemo(lesson, slide, displayedChord, activePattern, isDrill);
    };
  }

  function redrawLessonCanvasOnly(chord, compact) {
    var canvas = document.getElementById("lessonBoardCanvas") || document.getElementById("quizBoardCanvas");
    if (canvas && chord) {
      window.FretFlowBoard.draw(canvas, chord, {
        showNotes: appState.showNotes,
        showIntervals: appState.showIntervals,
        fullNeck: appState.fullNeck,
        leftHanded: appState.progress.leftHandedMode,
        highlightedString: appState.highlightedString,
        compact: !!compact
      });
    }
  }

  function bindBoardToggles() {
    var n = document.getElementById("btnToggleNotes");
    if (n) n.onclick = function () { appState.showNotes = !appState.showNotes; render(); };
    var iv = document.getElementById("btnToggleIntervals");
    if (iv) iv.onclick = function () { appState.showIntervals = !appState.showIntervals; render(); };
    var nk = document.getElementById("btnToggleNeck");
    if (nk) nk.onclick = function () { appState.fullNeck = !appState.fullNeck; render(); };
  }

  function runPatternDemo(chord, pattern) {
    stopAudioAndResetGroove();
    appState.statusMessage = "Pattern: " + pattern.name + " (" + chord.chordSymbol + ")";
    appState.patternDemoSub = 0;
    render();
    window.FretFlowAudio.playStrumPatternDemo(chord, pattern.steps, appState.bpm, function (subIdx) {
      appState.patternDemoSub = subIdx;
      document.querySelectorAll("[data-strum-idx]").forEach(function (el) {
        var i = parseInt(el.getAttribute("data-strum-idx"), 10);
        el.classList.remove("active", "active-mute");
        if (i === subIdx) el.classList.add(pattern.steps[i] === "M" ? "active-mute" : "active");
      });
    }, function () {
      appState.patternDemoSub = -1;
      appState.statusMessage = null;
      render();
    });
  }

  function triggerPrimaryLessonDemo(lesson, slide, displayedChord, activePattern, isDrill) {
    if (!displayedChord) return;
    if (slide.slideType === "TRANSITION" && slide.fretboardState && slide.secondaryFretboardState) {
      stopAudioAndResetGroove();
      appState.showingSecondary = false;
      appState.statusMessage = "Transition demo: " + slide.fretboardState.chordSymbol + " → " + slide.secondaryFretboardState.chordSymbol;
      render();
      window.FretFlowAudio.playTransitionDemo(
        slide.fretboardState,
        slide.secondaryFretboardState,
        function () { appState.showingSecondary = true; render(); },
        function (hi) { appState.highlightedString = hi; redrawLessonCanvasOnly(getDisplayedChord(slide), false); },
        function () { appState.statusMessage = null; render(); }
      );
    } else if (slide.strumPattern && !isDrill) {
      runPatternDemo(displayedChord, activePattern);
    } else {
      appState.statusMessage = "Acoustic strum: " + displayedChord.chordName;
      render();
      window.FretFlowAudio.playChordStrum(displayedChord, false, function (hi) {
        appState.highlightedString = hi;
        redrawLessonCanvasOnly(displayedChord, isDrill);
      }, function () {
        appState.statusMessage = null;
        render();
      });
    }
  }

  function startGrooveSession(lesson, chordLoop, grooveName, strumSteps, playGuideGuitar, targetReps) {
    appState.groove = {
      isPlaying: true, isCountingIn: true, countInBeat: 1,
      currentBeat: 1, currentSubdivision: 0, activeChordIndex: 0, completedCycles: 0
    };
    render();
    window.FretFlowAudio.startGroove({
      chordLoop: chordLoop,
      bpm: appState.bpm,
      beatsPerChord: lesson.backingTrackConfig.beatsPerChord || 4,
      grooveName: grooveName,
      playGuideGuitar: playGuideGuitar,
      strumSteps: strumSteps,
      onTick: function (tick) {
        var prevChord = appState.groove.activeChordIndex;
        var prevBeat = appState.groove.currentBeat;
        var prevCount = appState.groove.isCountingIn;
        appState.groove = tick;
        if (targetReps && tick.completedCycles >= targetReps) {
          markDrillDone(lesson.id);
        }
        // Full re-render when chord, beat, or count-in changes; fast DOM highlight on "&" 8th subdivisions
        if (tick.activeChordIndex !== prevChord || tick.currentBeat !== prevBeat || tick.isCountingIn !== prevCount) {
          render();
        } else {
          document.querySelectorAll("[data-strum-idx]").forEach(function (el) {
            var i = parseInt(el.getAttribute("data-strum-idx"), 10);
            el.classList.remove("active", "active-mute");
            if (!tick.isCountingIn && i === tick.currentSubdivision) {
              el.classList.add(strumSteps[i] === "M" ? "active-mute" : "active");
            }
          });
        }
      }
    });
  }

  // ==================== FLASHCARD QUIZ ====================
  function renderFlashcardQuiz(root) {
    var lesson = getLesson(appState.activeLessonId);
    var q = appState.quiz;
    if (!lesson || !q) { openHome(); return; }

    var masteredCount = Object.keys(q.masteredIds).length;
    var pct = q.totalUnique ? Math.round((masteredCount / q.totalUnique) * 100) : 100;
    var isDone = q.queue.length === 0;
    var card = isDone ? null : q.queue[0];

    if (isDone) {
      markLessonMastered(lesson.id);
    }

    var bodyHtml = "";
    var dockHtml = "";

    if (isDone) {
      var msg = q.retryCount === 0
        ? ('Flawless run! You recalled every shape and transition in "' + lesson.title + '" on the first try.')
        : ('Great persistence! You worked through ' + q.retryCount + ' review ' + (q.retryCount === 1 ? "card" : "cards") + ' and mastered "' + lesson.title + '".');
      bodyHtml = '<div class="quiz-complete">'
        + '  <div class="trophy-circle">🏆</div>'
        + '  <h2 style="font-size:28px;margin:0">Lesson ' + lesson.orderIndex + ' Mastered!</h2>'
        + '  <p class="quiz-sub">' + esc(msg) + '</p>'
        + '  <button class="btn-emerald" style="width:100%;height:56px" id="btnQuizDoneHome">Back to Lesson Roadmap</button>'
        + '  <div style="display:flex;gap:10px;width:100%">'
        + '    <button class="btn-outline" style="flex:1" id="btnQuizRetry">Quiz Again</button>'
        + '    <button class="btn-outline" style="flex:1" id="btnQuizReviewSlides">Review Slides</button>'
        + '  </div>'
        + '</div>';
    } else if (!q.isRevealed) {
      var isRetry = !!q.missedIds[card.id];
      bodyHtml = '<div class="quiz-front-card">'
        + '  <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:center">'
        + '    <span class="status-pill status-dev">' + esc(card.promptBadge.toUpperCase()) + '</span>'
        + (isRetry ? '<span class="status-pill" style="background:var(--coral-bg);color:var(--coral)">REVIEW AGAIN</span>' : '')
        + '  </div>'
        + '  <h2 class="quiz-prompt">' + esc(card.promptText) + '</h2>'
        + '  <p class="quiz-sub">' + esc(card.subPrompt) + '</p>'
        + '  <button class="btn-outline" style="border-color:rgba(245,158,11,0.65);color:var(--amber)" id="btnQuizAudioHint">🔊 Hear Reference</button>'
        + '  <div style="font-size:12px;color:var(--text-muted)">Play it on your guitar first, then tap Reveal below</div>'
        + '</div>';
      dockHtml = '<button class="btn-primary dock-btn" style="width:100%" id="btnRevealCard">👁 Reveal Solution</button>';
    } else {
      var sol = (appState.showingSecondary && card.secondarySolutionState) ? card.secondarySolutionState : card.solutionFretboardState;
      var secToggleHtml = card.secondarySolutionState ? (
          '<div class="transition-row">'
        + '  <button class="chord-toggle-btn ' + (!appState.showingSecondary ? "active" : "") + '" id="btnSolA"><span class="chord-toggle-sym">1. ' + esc(card.solutionFretboardState.chordSymbol) + '</span></button>'
        + '  <span style="color:var(--text-sec)">↔</span>'
        + '  <button class="chord-toggle-btn ' + (appState.showingSecondary ? "active" : "") + '" id="btnSolB"><span class="chord-toggle-sym">2. ' + esc(card.secondarySolutionState.chordSymbol) + '</span></button>'
        + '</div>'
      ) : "";

      bodyHtml = '<div class="col-stack" style="max-width:740px;margin:0 auto">'
        + '  <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">'
        + '    <div><div style="font-size:11px;font-weight:800;color:var(--emerald)">SOLUTION CHECK</div><h2 style="margin:2px 0 0;font-size:20px">' + esc(card.promptText) + '</h2></div>'
        + '    <button class="btn-outline" style="height:42px;border-color:rgba(245,158,11,0.7);color:var(--amber)" id="btnQuizDemo">🔊 Demo</button>'
        + '  </div>'
        + secToggleHtml
        + buildFretboardCardHtml(sol, "quizBoardCanvas")
        + '  <div class="instruction-card"><div style="font-size:12px;font-weight:800;color:var(--sky);margin-bottom:4px">Key Checkpoint</div>' + esc(card.solutionSummary) + '</div>'
        + '</div>';
      dockHtml = ''
        + '<button class="btn-outline btn-outline-coral dock-btn" style="flex:1" id="btnNeedPractice">↺ Need Practice</button>'
        + '<button class="btn-emerald dock-btn" style="flex:1" id="btnGotIt">✓ Got It!</button>';
    }

    root.innerHTML = ''
      + '<div class="player-shell">'
      + '  <header class="player-topbar"><div class="player-topbar-inner">'
      + '    <div class="player-nav-row">'
      + '      <button class="icon-btn" id="btnQuizBack">← Roadmap</button>'
      + '      <div class="player-title">Lesson ' + lesson.orderIndex + ' Flashcard Quiz</div>'
      + '      <span class="lesson-meta">' + masteredCount + '/' + q.totalUnique + ' • ' + q.queue.length + ' left</span>'
      + '    </div>'
      + '    <div class="progress-track" style="margin-top:8px;height:5px"><div class="progress-fill" style="width:' + pct + '%"></div></div>'
      + '  </div></header>'
      + '  <main class="player-main">' + bodyHtml + '</main>'
      + (dockHtml ? '<footer class="bottom-dock"><div class="bottom-dock-inner">' + dockHtml + '</div></footer>' : '')
      + '</div>';

    document.getElementById("btnQuizBack").onclick = openHome;

    if (isDone) {
      document.getElementById("btnQuizDoneHome").onclick = openHome;
      document.getElementById("btnQuizRetry").onclick = function () { openQuiz(lesson.id); };
      document.getElementById("btnQuizReviewSlides").onclick = function () { openLesson(lesson.id); };
    } else if (!q.isRevealed) {
      document.getElementById("btnRevealCard").onclick = function () { q.isRevealed = true; render(); };
      document.getElementById("btnQuizAudioHint").onclick = function () {
        window.FretFlowAudio.playChordStrum(card.solutionFretboardState, false);
      };
    } else {
      var activeSol = (appState.showingSecondary && card.secondarySolutionState) ? card.secondarySolutionState : card.solutionFretboardState;
      var qCanvas = document.getElementById("quizBoardCanvas");
      window.FretFlowBoard.draw(qCanvas, activeSol, {
        showNotes: appState.showNotes, showIntervals: appState.showIntervals,
        fullNeck: appState.fullNeck, leftHanded: appState.progress.leftHandedMode,
        highlightedString: appState.highlightedString, compact: false
      });
      window.FretFlowBoard.bindStringTap(qCanvas, function (sNum, fret) {
        window.FretFlowAudio.playSingleString(sNum, fret, function (hi) {
          appState.highlightedString = hi;
          redrawLessonCanvasOnly(activeSol, false);
        });
      });
      bindBoardToggles();

      document.getElementById("btnQuizDemo").onclick = function () {
        window.FretFlowAudio.playChordStrum(activeSol, false, function (hi) {
          appState.highlightedString = hi;
          redrawLessonCanvasOnly(activeSol, false);
        });
      };
      var sA = document.getElementById("btnSolA");
      if (sA) sA.onclick = function () { appState.showingSecondary = false; render(); };
      var sB = document.getElementById("btnSolB");
      if (sB) sB.onclick = function () { appState.showingSecondary = true; render(); };

      document.getElementById("btnNeedPractice").onclick = function () {
        appState.progress.cardMastery[card.id] = "LEARNING";
        saveProgress();
        var tail = q.queue.slice(1);
        tail.splice(Math.min(2, tail.length), 0, card);
        q.queue = tail;
        q.missedIds[card.id] = true;
        q.retryCount += 1;
        q.isRevealed = false;
        appState.showingSecondary = false;
        render();
      };
      document.getElementById("btnGotIt").onclick = function () {
        appState.progress.cardMastery[card.id] = "MASTERED";
        saveProgress();
        q.queue = q.queue.slice(1);
        q.masteredIds[card.id] = true;
        q.isRevealed = false;
        appState.showingSecondary = false;
        render();
      };
    }
  }

  // Keyboard shortcuts for laptop practice
  window.addEventListener("keydown", function (ev) {
    if (ev.target && (ev.target.tagName === "INPUT" || ev.target.tagName === "TEXTAREA")) return;
    if (appState.route === "lesson") {
      if (ev.key === "ArrowRight") {
        var nextBtn = document.getElementById("btnNextSlide");
        if (nextBtn) nextBtn.click();
      } else if (ev.key === "ArrowLeft") {
        var prevBtn = document.getElementById("btnPrevSlide");
        if (prevBtn && !prevBtn.disabled) prevBtn.click();
      } else if (ev.key === " ") {
        ev.preventDefault();
        var grooveBtn = document.getElementById("btnToggleGroove") || document.getElementById("btnAutoSwitch") || document.getElementById("btnPlayDemo");
        if (grooveBtn) grooveBtn.click();
      } else if (ev.key.toLowerCase() === "p") {
        var demoBtn = document.getElementById("btnPlayDemo");
        if (demoBtn) demoBtn.click();
      }
    } else if (appState.route === "quiz" && ev.key === " ") {
      ev.preventDefault();
      var rev = document.getElementById("btnRevealCard");
      if (rev) rev.click();
    }
  });

  // Redraw canvas cleanly on window resize / phone rotation
  var resizeTimer = null;
  window.addEventListener("resize", function () {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () {
      if (appState.route === "lesson" || appState.route === "quiz") render();
    }, 120);
  });

  // Boot: load exported 36-lesson curriculum JSON + 16 strumming patterns
  fetch("./data/curriculum.json")
    .then(function (r) { return r.json(); })
    .then(function (data) {
      appState.lessons = data.lessons || [];
      appState.strumPatterns = data.strumPatterns || [];
      var next = appState.lessons.find(function (l) { return !isLessonMastered(l.id); });
      appState.selectedStage = next ? next.stageNumber : 1;
      render();
    })
    .catch(function (err) {
      document.getElementById("app").innerHTML =
        '<div class="loading-screen"><h2>Could not load curriculum.json</h2><p>' + esc(err) + '</p></div>';
    });
})();
