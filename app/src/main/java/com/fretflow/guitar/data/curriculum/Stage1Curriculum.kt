package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.BackingTrackConfig
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.LessonSlide
import com.fretflow.guitar.data.model.QuizCard
import com.fretflow.guitar.data.model.QuizPromptType
import com.fretflow.guitar.data.model.SlideType
import com.fretflow.guitar.ui.components.StrumPattern
import com.fretflow.guitar.ui.components.StrumStroke

/**
 * Stage 1: Beginner Foundations (Lessons 1–12, Units 1–4)
 * Goal: Master all 8 essential open chords + easy color embellishments,
 * pendulum strumming autopilot, and early 4-chord musical progressions.
 */
object Stage1Curriculum {

    private const val STAGE_NUM = 1
    private const val STAGE_TITLE = "Beginner Foundations"

    private val pendulumEighths = StrumPattern(
        name = "Continuous 8th-Note Pendulum",
        steps = listOf(
            StrumStroke.DOWN, StrumStroke.UP,
            StrumStroke.DOWN, StrumStroke.UP,
            StrumStroke.DOWN, StrumStroke.UP,
            StrumStroke.DOWN, StrumStroke.UP
        )
    )

    private val dynamicMuteGroove = StrumPattern(
        name = "Dynamic Mute & Chuck Groove",
        steps = listOf(
            StrumStroke.DOWN, StrumStroke.REST,
            StrumStroke.MUTE, StrumStroke.UP,
            StrumStroke.REST, StrumStroke.UP,
            StrumStroke.MUTE, StrumStroke.REST
        )
    )

    val lessons: List<Lesson> = listOf(
        lesson1(), lesson2(), lesson3(),
        lesson4(), lesson5(), lesson6(),
        lesson7(), lesson8(), lesson9(),
        lesson10(), lesson11(), lesson12()
    )

    // ==================== UNIT 1: FIRST SHAPES & INSTANT MUSIC ====================

    private fun lesson1(): Lesson {
        val id = "lesson_1_open_em_am"
        return Lesson(
            id = id, orderIndex = 1, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 1, unitTitle = "First Open Shapes & Instant Music",
            title = "Foundational Open Shapes",
            subtitle = "E Minor (Em) & A Minor (Am) — Clean tone & smooth switching",
            dailyDrillGoal = "Switch cleanly between Em and Am 10 times with every ringing string clear.",
            estimatedMinutes = 8,
            chordsIntroduced = listOf("Em", "Am"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Meet Your Fretting Hand (1–4)",
                    "Match each Yousician color and number on the fretboard to your fretting hand: 1 Yellow (Index), 2 Pink (Middle), 3 Blue (Ring), 4 Orange (Pinky). Place fingertips right behind the metal fret wire—not on top of it.",
                    "Curve your fingers like you're holding a tennis ball so neighboring open strings ring freely.",
                    ChordLibrary.fingerGuideOverview, demoAudioAsset = "demo_open_strings"
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Your First Chord: E Minor (Em)",
                    "Place Finger 2 on string 5 (fret 2) and Finger 3 on string 4 (fret 2). Every other string stays open (O). Follow the amber Strum Zone arrow and strum all 6 strings smoothly.",
                    "Tap 'Pluck Em String-by-String' to check every single string for buzz.",
                    ChordLibrary.emStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    2, SlideType.CHORD_SHAPE, "Shape #2: A Minor (Am)",
                    "Shift your 2–3 finger pair down one string (strings 4 and 3, fret 2), then drop Finger 1 onto string 2, fret 1. Notice the X on string 6—start your strum on string 5!",
                    "Keep your thumb centered behind the neck so Finger 1 clears the skinny 1st string.",
                    ChordLibrary.amStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    3, SlideType.TRANSITION, "The 2–3 Pair Hop: Em ↔ Am",
                    "Fingers 2 and 3 stay glued side-by-side and hop together down one string from Em to Am while Finger 1 drops onto the 1st fret. Try Hands-Free Auto-Switch to practice without touching your phone!",
                    "Hover close to the strings—never lift fingers high off the fretboard.",
                    ChordLibrary.emStandard, ChordLibrary.amStandard
                ),
                LessonSlide(
                    4, SlideType.PRACTICE_DRILL, "Daily Drill: 10 Clean Switches",
                    "Start the groove for a 4-beat count-in, then strum Em for 4 beats and Am for 4 beats. Aim for 10 relaxed, buzz-free switches.",
                    "Slow and buzz-free always beats fast and sloppy.",
                    ChordLibrary.emStandard, chordLoop = listOf(ChordLibrary.emStandard, ChordLibrary.amStandard),
                    strumPattern = StrumPattern.quarterDowns, targetReps = 10
                )
            ),
            quizDeck = listOf(
                QuizCard("l1_q1", id, "Play E Minor (Em)", "Form Em from memory, then reveal to check your fingers.", QuizPromptType.SHAPE_RECALL, ChordLibrary.emStandard, solutionSummary = "Finger 2 on A-2, Finger 3 on D-2. All 6 strings ring open."),
                QuizCard("l1_q2", id, "Play A Minor (Am)", "Watch for the muted low E string! Form Am, then flip.", QuizPromptType.SHAPE_RECALL, ChordLibrary.amStandard, solutionSummary = "Mute string 6 (X). Finger 2 on D-2, Finger 3 on G-2, Finger 1 on B-1."),
                QuizCard("l1_q3", id, "Switch: Em → Am", "Hop your 2–3 pair together down one string into Am.", QuizPromptType.TRANSITION, ChordLibrary.emStandard, ChordLibrary.amStandard, "Keep Fingers 2 & 3 paired; add Finger 1 on B-1 and skip string 6."),
                QuizCard("l1_q4", id, "Which string is muted (X) on Am?", "Think about which string you skip so A Minor sounds crisp.", QuizPromptType.NOTE_RECALL, ChordLibrary.amStandard, solutionSummary = "String 6 (Low E) is muted (X) so open string 5 (A) anchors the chord.")
            ),
            backingTrackConfig = BackingTrackConfig(70, 50, 110, "Warm Acoustic Pulse", 4, listOf("Em", "Am"))
        )
    }

    private fun lesson2(): Lesson {
        val id = "lesson_2_anchor_c_g"
        return Lesson(
            id = id, orderIndex = 2, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 1, unitTitle = "First Open Shapes & Instant Music",
            title = "Anchor Fingers & Open C / G",
            subtitle = "Shared pivot fingers for effortless muscle memory",
            dailyDrillGoal = "Pivot smoothly between Am ↔ C using double anchors, then practice G ↔ Em.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("C", "G"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "The Secret to Fast Changes: Anchor Fingers",
                    "An anchor finger stays planted on the exact same fret and string while other fingers move. Glowing teal rings on the fretboard show which fingers stay glued down!",
                    "Never lift a finger that already belongs to the next chord.",
                    ChordLibrary.amAnchoredToC
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Magic Pivot: Am → C Major",
                    "Start on Am. Keep Fingers 1 (B-1) and 2 (D-2) completely planted! Simply lift Finger 3 from string 3 (fret 2) and reach it to string 5 (fret 3). That's open C Major!",
                    "Mute string 6 (X) on both Am and C. Practice lifting ONLY Finger 3.",
                    ChordLibrary.amAnchoredToC, ChordLibrary.cMajorAnchoredFromAm
                ),
                LessonSlide(
                    2, SlideType.CHORD_SHAPE, "Open C Major (C) — Check Your Arch",
                    "Hold C Major cleanly: Finger 3 on A-3, Finger 2 on D-2, Finger 1 on B-1, letting open G and high e ring brightly.",
                    "If the open G string buzzes, arch Finger 2 higher onto its fingertip.",
                    ChordLibrary.cMajorStandard, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    3, SlideType.CHORD_SHAPE, "Big & Bright: Open G Major (G)",
                    "Place Finger 2 on string 6 (fret 3), Finger 1 on string 5 (fret 2), and Finger 3 on skinny string 1 (fret 3). Strum all 6 strings wide and full!",
                    "Lead with Finger 2 on the low E string—your hand naturally opens up to reach string 1.",
                    ChordLibrary.gMajorStandard, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    4, SlideType.TRANSITION, "Anchor Bridge: G ↔ Em",
                    "Between G and Em, Finger 1 stays anchored on string 5 (fret 2) while Finger 2 drops onto string 4 (fret 2). Try Hands-Free Auto-Switch!",
                    "Look ahead to the target fret a half-second before switching.",
                    ChordLibrary.gMajorAnchoredFromEm, ChordLibrary.emForGAnchor
                ),
                LessonSlide(
                    5, SlideType.PRACTICE_DRILL, "Daily Drill: Anchor Switch Circuit",
                    "Run the 4-bar groove: Am → C → G → Em. Keep your glowing teal anchor fingers calm and glued to the wood!",
                    "Toggle 'Notes' ON for one round to see where C and G roots live.",
                    ChordLibrary.amAnchoredToC,
                    chordLoop = listOf(ChordLibrary.amAnchoredToC, ChordLibrary.cMajorAnchoredFromAm, ChordLibrary.gMajorAnchoredFromEm, ChordLibrary.emForGAnchor),
                    strumPattern = StrumPattern.folkGroove, targetReps = 8
                )
            ),
            quizDeck = listOf(
                QuizCard("l2_q1", id, "Play Open C Major (C)", "Form C cleanly with string 6 muted (X).", QuizPromptType.SHAPE_RECALL, ChordLibrary.cMajorStandard, solutionSummary = "Mute string 6. Finger 3 on A-3, Finger 2 on D-2, Finger 1 on B-1."),
                QuizCard("l2_q2", id, "Play Open G Major (G)", "Let all 6 strings ring bright and full.", QuizPromptType.SHAPE_RECALL, ChordLibrary.gMajorStandard, solutionSummary = "Finger 2 on Low E-3, Finger 1 on A-2, Finger 3 on High e-3."),
                QuizCard("l2_q3", id, "Anchor Pivot: Am → C", "Which two fingers stay planted while Finger 3 moves?", QuizPromptType.TRANSITION, ChordLibrary.amAnchoredToC, ChordLibrary.cMajorAnchoredFromAm, "Fingers 1 (B-1) and 2 (D-2) stay anchored; only Finger 3 moves from G-2 to A-3."),
                QuizCard("l2_q4", id, "Anchor Bridge: G → Em", "Keep one finger glued to string 5 while switching.", QuizPromptType.TRANSITION, ChordLibrary.gMajorAnchoredFromEm, ChordLibrary.emForGAnchor, "Anchor Finger 1 on A-2 and tuck Finger 2 onto D-2.")
            ),
            backingTrackConfig = BackingTrackConfig(72, 52, 115, "Steady Folk Groove", 4, listOf("Am", "C", "G", "Em"))
        )
    }

    private fun lesson3(): Lesson {
        val id = "lesson_3_first_progression"
        return Lesson(
            id = id, orderIndex = 3, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 1, unitTitle = "First Open Shapes & Instant Music",
            title = "Your First 4-Chord Progression",
            subtitle = "G → Em → C → Am — Home, movement & playing in time",
            dailyDrillGoal = "Play 4 full cycles of G → Em → C → Am in steady time without pausing.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("G", "Em", "C", "Am"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Feeling Home vs. Movement",
                    "In G → Em → C → Am, G Major feels like 'Home' (resting), while Em, C, and Am take you on a musical loop that wants to come back home to G.",
                    "No heavy theory needed—just listen for the warm resolution when the loop returns to G.",
                    ChordLibrary.gMajorStandard
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "First Half: G → Em (Warm Drop)",
                    "Strum bright G Major for 4 beats, then melt into E Minor with Finger 1 anchored on string 5.",
                    "Keep your strumming hand moving steadily on beats 1–2–3–4.",
                    ChordLibrary.gMajorAnchoredFromEm, ChordLibrary.emForGAnchor
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Second Half: C → Am (Reverse Anchor)",
                    "From C Major, keep Fingers 1 & 2 anchored and tuck Finger 3 onto string 3 (fret 2) for Am.",
                    "Notice how reversing your Am → C anchor feels effortless!",
                    ChordLibrary.cMajorAnchoredFromAm, ChordLibrary.amAnchoredToC
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Play-Along Groove: G → Em → C → Am",
                    "Hit Start Groove for a 4-beat count-in, then play along with the acoustic drum track and chord spotlight! Switch between Gtr+Drums or Drums Only anytime.",
                    "Drop tempo to 60 BPM until 4 full cycles feel relaxed.",
                    ChordLibrary.gMajorStandard,
                    chordLoop = listOf(ChordLibrary.gMajorStandard, ChordLibrary.emStandard, ChordLibrary.cMajorStandard, ChordLibrary.amStandard),
                    strumPattern = StrumPattern.popStrum, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l3_q1", id, "Which chord is 'Home' in G → Em → C → Am?", "Play the resting Home chord.", QuizPromptType.NOTE_RECALL, ChordLibrary.gMajorStandard, solutionSummary = "G Major is the Home chord (I). Returning to G feels grounded."),
                QuizCard("l3_q2", id, "Play Transition: C → Am", "Use your double anchors to switch cleanly.", QuizPromptType.TRANSITION, ChordLibrary.cMajorAnchoredFromAm, ChordLibrary.amAnchoredToC, "Hold Fingers 1 & 2 down; move Finger 3 from A-3 to G-2."),
                QuizCard("l3_q3", id, "Loop Turnaround: Am → G", "Bring the loop cleanly back home to G.", QuizPromptType.TRANSITION, ChordLibrary.amStandard, ChordLibrary.gMajorStandard, "Lead with Finger 2 to Low E-3, drop 1 on A-2 and 3 on High e-3."),
                QuizCard("l3_q4", id, "Full Progression Ear Check", "Strum one clean bar each: G → Em → C → Am → G.", QuizPromptType.EAR_CHECK, ChordLibrary.gMajorStandard, ChordLibrary.cMajorStandard, "Sequence: G (Home) → Em → C → Am → back to G!")
            ),
            backingTrackConfig = BackingTrackConfig(80, 55, 120, "Pop Acoustic Kit", 4, listOf("G", "Em", "C", "Am"))
        )
    }

    // ==================== UNIT 2: COMPLETING THE OPEN TOOLKIT ====================

    private fun lesson4(): Lesson {
        val id = "lesson_4_open_d_dm"
        return Lesson(
            id = id, orderIndex = 4, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 2, unitTitle = "Completing the Open Toolkit",
            title = "The Bright Triangle: Open D & Dm",
            subtitle = "4-string clarity & ring-finger anchor between G and D",
            dailyDrillGoal = "Strum clean 4-string D & Dm chords and switch G ↔ D smoothly 10 times.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("D", "Dm"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "Open D Major (D) — Compact Triangle",
                    "Place Finger 1 on G-2, Finger 3 on B-3, and Finger 2 on High e-2. Notice the two X markers on strings 6 and 5—start your strum cleanly on the open 4th (D) string!",
                    "Arch Finger 3 cleanly so it doesn't touch the skinny 1st string underneath.",
                    ChordLibrary.dMajorStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Open D Minor (Dm) — Expressive & Warm",
                    "Keep Finger 3 anchored on B-3! Drop the 1st string down one fret (Finger 1 on High e-1) and move Finger 2 onto G-2. Hear how one single fret changes happy D Major into moody D Minor!",
                    "Check all 4 ringing strings with 'Pluck Dm String-by-String'.",
                    ChordLibrary.dMinorStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Ring-Finger Anchor: 4-Finger G ↔ D",
                    "If you play G with Finger 3 on B-3 and Pinky 4 on e-3, Finger 3 stays completely anchored when switching straight to D Major! Try Hands-Free Auto-Switch.",
                    "This single anchor unlocks hundreds of classic acoustic songs.",
                    ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.dMajorAnchoredRing
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: G → D → Em → C (Pop Classic)",
                    "Put D Major right to work in one of the most famous 4-chord progressions in music: G → D → Em → C!",
                    "Focus on starting your D strum cleanly from the 4th string.",
                    ChordLibrary.gMajorFourFingerAnchor,
                    chordLoop = listOf(ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.dMajorAnchoredRing, ChordLibrary.emStandard, ChordLibrary.cMajorStandard),
                    strumPattern = StrumPattern.folkGroove, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l4_q1", id, "Play Open D Major (D)", "Form D Major and strum only the top 4 strings.", QuizPromptType.SHAPE_RECALL, ChordLibrary.dMajorStandard, solutionSummary = "Mute strings 6 & 5. Finger 1 on G-2, Finger 3 on B-3, Finger 2 on e-2."),
                QuizCard("l4_q2", id, "Play Open D Minor (Dm)", "Remember which fret drops down 1 step on string 1!", QuizPromptType.SHAPE_RECALL, ChordLibrary.dMinorStandard, solutionSummary = "Mute strings 6 & 5. Finger 2 on G-2, Finger 3 on B-3, Finger 1 on e-1."),
                QuizCard("l4_q3", id, "Anchor Switch: G → D", "Keep Finger 3 planted on B-3 during the move.", QuizPromptType.TRANSITION, ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.dMajorAnchoredRing, "Finger 3 stays anchored on B-3 while Fingers 1 & 2 form the D triangle."),
                QuizCard("l4_q4", id, "Which two strings are muted on D & Dm?", "Check your strum zone arrow before revealing.", QuizPromptType.NOTE_RECALL, ChordLibrary.dMajorStandard, solutionSummary = "Strings 6 (Low E) and 5 (A) are muted so the open 4th string (D) is the bass note.")
            ),
            backingTrackConfig = BackingTrackConfig(74, 55, 115, "Steady Folk Groove", 4, listOf("G", "D", "Em", "C"))
        )
    }

    private fun lesson5(): Lesson {
        val id = "lesson_5_open_a_e"
        return Lesson(
            id = id, orderIndex = 5, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 2, unitTitle = "Completing the Open Toolkit",
            title = "Rock & Folk Staples: Open A & E",
            subtitle = "Completing all 8 essential open chords",
            dailyDrillGoal = "Play clean A → D → E cycles with all 5/6 active strings ringing clearly.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("A", "E"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "Open E Major (E) — Big 6-String Power",
                    "Start from your familiar Em shape (Fingers 2 & 3 on fret 2) and simply drop Finger 1 onto string 3, fret 1! Notice E Major is the exact same hand shape as Am, just shifted up one string!",
                    "Strum all 6 strings—E Major is one of the fullest chords on guitar.",
                    ChordLibrary.eMajorStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Open A Major (A) — Tight 3-in-a-Row",
                    "Tuck Fingers 1, 2, and 3 tightly on fret 2 across strings 4, 3, and 2 (D, G, B). Mute string 6 (X) and let open string 5 (A) and string 1 (e) ring out!",
                    "Keep Finger 3 right behind the 2nd fret wire so all three fingers fit comfortably.",
                    ChordLibrary.aMajorStandard, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Classic Rock Trio: A ↔ D ↔ E",
                    "Notice how Finger 1 stays on the 3rd string (G) moving from E (fret 1) to D (fret 2) — it slides smoothly along the same string like a guide rail!",
                    "Slide Finger 1 lightly without lifting it off the G string between E and D.",
                    ChordLibrary.aMajorStandard, ChordLibrary.eMajorStandard
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: A → D → E → A",
                    "Congratulations—you now know all 8 essential open guitar chords (Em, Am, Dm, C, G, D, A, E)! Jam the timeless A → D → E → A groove.",
                    "Focus on crisp bass notes: string 5 for A, string 4 for D, string 6 for E.",
                    ChordLibrary.aMajorStandard,
                    chordLoop = listOf(ChordLibrary.aMajorStandard, ChordLibrary.dMajorStandard, ChordLibrary.eMajorStandard, ChordLibrary.aMajorStandard),
                    strumPattern = StrumPattern.popStrum, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l5_q1", id, "Play Open E Major (E)", "Just add Finger 1 to Em!", QuizPromptType.SHAPE_RECALL, ChordLibrary.eMajorStandard, solutionSummary = "Finger 2 on A-2, Finger 3 on D-2, Finger 1 on G-1. All 6 strings open."),
                QuizCard("l5_q2", id, "Play Open A Major (A)", "Stack 3 fingers on fret 2 and skip string 6.", QuizPromptType.SHAPE_RECALL, ChordLibrary.aMajorStandard, solutionSummary = "Mute string 6. Fingers 1, 2, 3 on fret 2 of D, G, B; strings 5 & 1 open."),
                QuizCard("l5_q3", id, "Switch: A → E", "Move cleanly from 5-string A to 6-string E.", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, ChordLibrary.eMajorStandard, "Shift fingers up toward the low strings and drop Finger 1 onto G-1."),
                QuizCard("l5_q4", id, "Shape Twin Check: E Major vs. Am", "How are E Major and A Minor related physically?", QuizPromptType.NOTE_RECALL, ChordLibrary.eMajorStandard, ChordLibrary.amStandard, "They are the exact same 3-finger shape shifted by one string!")
            ),
            backingTrackConfig = BackingTrackConfig(80, 55, 120, "Pop Acoustic Kit", 4, listOf("A", "D", "E", "A"))
        )
    }

    private fun lesson6(): Lesson {
        val id = "lesson_6_cadd9_sus_color"
        return Lesson(
            id = id, orderIndex = 6, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 2, unitTitle = "Completing the Open Toolkit",
            title = "Instant Acoustic Color: Cadd9 & Sus",
            subtitle = "Lush modern acoustic voicings with effortless 1-finger moves",
            dailyDrillGoal = "Play G → Cadd9 → Dsus4 → D keeping Ring (3) anchored throughout.",
            estimatedMinutes = 9,
            chordsIntroduced = listOf("Cadd9", "Dsus4", "Dsus2", "Asus2", "Asus4"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "The Effortless Duo: 4-Finger G ↔ Cadd9",
                    "Hold 4-finger G (Ring 3 on B-3, Pinky 4 on e-3). To play Cadd9, simply hop Fingers 1 & 2 down one string each while Fingers 3 & 4 stay glued down! Instant pro acoustic shimmer.",
                    "Skip string 6 on Cadd9—it's physically easier than regular C and sounds huge!",
                    ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.cAdd9
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Suspended Sparkle: D → Dsus4 → Dsus2",
                    "Hold D Major. Drop Pinky 4 onto High e-3 for Dsus4 (bright suspense), then lift both Middle & Pinky for open High e on Dsus2 (airy shimmer). One finger creates a melody inside the chord!",
                    "Keep Fingers 1 & 3 glued down while decorating string 1.",
                    ChordLibrary.dSus4, ChordLibrary.dSus2
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Airy A Colors: Asus2 ↔ Asus4",
                    "From A Major, lift Finger 3 for shimmering Asus2 (open B string), or slide Finger 3 up to B-3 for Asus4. Both keep Fingers 1 & 2 anchored on fret 2.",
                    "Great for acoustic intros and keeping long 4-bar chords interesting.",
                    ChordLibrary.aSus2, ChordLibrary.aSus4
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: G → Cadd9 → Dsus4 → D",
                    "Play this stadium-acoustic staple! Notice your Ring finger (3) NEVER has to leave B-3 for the entire 4-bar loop.",
                    "Let the top two sparkling strings ring out on every beat.",
                    ChordLibrary.gMajorFourFingerAnchor,
                    chordLoop = listOf(ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.cAdd9, ChordLibrary.dSus4, ChordLibrary.dMajorAnchoredRing),
                    strumPattern = StrumPattern.folkGroove, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l6_q1", id, "Play Cadd9", "Keep Fingers 3 & 4 planted on fret 3 of B and e.", QuizPromptType.SHAPE_RECALL, ChordLibrary.cAdd9, solutionSummary = "Mute string 6. Finger 2 on A-3, Finger 1 on D-2, Finger 3 on B-3, Finger 4 on e-3."),
                QuizCard("l6_q2", id, "Decorate D: Dsus4 → Dsus2", "Add Pinky on e-3, then open string 1 completely.", QuizPromptType.TRANSITION, ChordLibrary.dSus4, ChordLibrary.dSus2, "Fingers 1 & 3 stay anchored; only string 1 changes (fret 3 → open)."),
                QuizCard("l6_q3", id, "Play Asus2", "Lift one finger off A Major to open the B string.", QuizPromptType.SHAPE_RECALL, ChordLibrary.aSus2, solutionSummary = "Mute string 6. Fingers 1 & 2 on D-2 and G-2; open B & e strings ring brightly."),
                QuizCard("l6_q4", id, "Anchor Check: G → Cadd9", "Which two fingers never lift during G ↔ Cadd9?", QuizPromptType.NOTE_RECALL, ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.cAdd9, "Ring (3) on B-3 and Pinky (4) on e-3 stay completely glued down!")
            ),
            backingTrackConfig = BackingTrackConfig(78, 55, 118, "Steady Folk Groove", 4, listOf("G", "Cadd9", "Dsus4", "D"))
        )
    }

    // ==================== UNIT 3: RHYTHM AUTOPILOT & STRUMMING ====================

    private fun lesson7(): Lesson {
        val id = "lesson_7_pendulum_strumming"
        return Lesson(
            id = id, orderIndex = 7, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 3, unitTitle = "Rhythm Autopilot & Strumming",
            title = "The Constant Pendulum (↓ ↑ ↓ ↑)",
            subtitle = "Solving rhythm disconnection by never stopping your strumming arm",
            dailyDrillGoal = "Keep your strumming hand moving steadily down-up on 8th notes for 8 straight bars.",
            estimatedMinutes = 9,
            chordsIntroduced = listOf("Em", "G"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Why Beginners Lose the Beat",
                    "Most players hesitate on chord changes because their strumming hand freezes while their fretting hand thinks. The pro secret: your strumming arm is a pendulum—it ALWAYS moves Down on numbers (1 2 3 4) and Up on 'ands' (&)!",
                    "When a strum is a 'rest' (·), your hand STILL swings past the strings without touching them.",
                    ChordLibrary.emStandard, strumPattern = pendulumEighths
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Light Grip, Loose Wrist",
                    "Hold your pick gently—just tight enough not to drop it. On down-strums brush across all active strings; on up-strums, lightly kiss just the top 3–4 thinner strings so it sounds crisp, never clunky.",
                    "Count out loud: '1 & 2 & 3 & 4 &' while watching the Strum Guide strip.",
                    ChordLibrary.gMajorStandard, strumPattern = pendulumEighths
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Non-Stop Pendulum (Em → G)",
                    "Start the groove at 65 BPM in Drums Only or Gtr+Drums. Follow every ↓ and ↑ arrow—even if your left hand is a split-second late, NEVER freeze your strumming hand!",
                    "Your right hand is the drummer for your guitar.",
                    ChordLibrary.emStandard,
                    chordLoop = listOf(ChordLibrary.emStandard, ChordLibrary.gMajorStandard),
                    strumPattern = pendulumEighths, targetReps = 8
                )
            ),
            quizDeck = listOf(
                QuizCard("l7_q1", id, "Pendulum Rule Check", "Which direction does your hand move on the '&' beats?", QuizPromptType.NOTE_RECALL, ChordLibrary.emStandard, solutionSummary = "Always UP (↑) on '&' beats and DOWN (↓) on numbered beats 1, 2, 3, 4."),
                QuizCard("l7_q2", id, "Up-Strum Feel Check", "Which strings should an up-strum lightly catch?", QuizPromptType.NOTE_RECALL, ChordLibrary.gMajorStandard, solutionSummary = "Lightly brush the top 3–4 thinner strings so up-strums sound bright and effortless."),
                QuizCard("l7_q3", id, "Ghost Stroke Check", "What does your strumming arm do on a rest (·)?", QuizPromptType.EAR_CHECK, ChordLibrary.emStandard, solutionSummary = "It keeps swinging smoothly in rhythm without brushing the strings!")
            ),
            backingTrackConfig = BackingTrackConfig(66, 50, 105, "Warm Acoustic Pulse", 4, listOf("Em", "G"))
        )
    }

    private fun lesson8(): Lesson {
        val id = "lesson_8_essential_patterns"
        return Lesson(
            id = id, orderIndex = 8, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 3, unitTitle = "Rhythm Autopilot & Strumming",
            title = "Essential Pop & Folk Patterns",
            subtitle = "Mastering 'Old Faithful' (↓  ↓ ↑  ↑ ↓ ↑) & split-second chord changes",
            dailyDrillGoal = "Play the classic ↓  ↓ ↑  ↑ ↓ ↑ groove cleanly across G → Em → C → D.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("G", "Em", "C", "D"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Meet 'Old Faithful': ↓  ↓ ↑  ↑ ↓ ↑",
                    "This single strumming pattern powers thousands of pop, folk, and rock songs! Notice the magic moment on Beat 3: your arm swings DOWN past the strings in the air (ghost stroke), then catches the UP-strum right on '3 &'.",
                    "Say the rhythm out loud first: 'DOWN — DOWN-UP — (miss) UP-DOWN-UP'.",
                    ChordLibrary.gMajorStandard, strumPattern = StrumPattern.popStrum
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "The Pro Secret: Last '&' Open Strum",
                    "How do pros switch chords cleanly at fast tempos? Lift your fretting fingers on the VERY LAST '&' up-strum before the next bar! That tiny open-string brush buys you a free split-second to land squarely on Beat 1.",
                    "Listeners never notice the quick open brush—they ONLY notice if Beat 1 is late!",
                    ChordLibrary.cMajorStandard, ChordLibrary.dMajorStandard, strumPattern = StrumPattern.popStrum
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Old Faithful Groove",
                    "Lock into G → Em → C → D with the Pop Acoustic Kit! Start slow (68 BPM) until the 'miss on Beat 3' feels completely natural.",
                    "Tap 'Drums Only' once you lock in the pattern!",
                    ChordLibrary.gMajorStandard,
                    chordLoop = listOf(ChordLibrary.gMajorStandard, ChordLibrary.emStandard, ChordLibrary.cMajorStandard, ChordLibrary.dMajorStandard),
                    strumPattern = StrumPattern.popStrum, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l8_q1", id, "Beat 3 Ghost Check", "What happens on Beat 3 in ↓  ↓ ↑  ↑ ↓ ↑?", QuizPromptType.NOTE_RECALL, ChordLibrary.gMajorStandard, solutionSummary = "Your hand swings DOWN past the strings without hitting them, setting up the crisp UP-strum on '&'."),
                QuizCard("l8_q2", id, "Fast Switch Trick", "When can you safely lift your fingers to prepare the next chord?", QuizPromptType.TRANSITION, ChordLibrary.cMajorStandard, ChordLibrary.dMajorStandard, "On the very last '&' up-strum so you land firmly on Beat 1 of the next bar!"),
                QuizCard("l8_q3", id, "Groove Performance Check", "Play 2 full bars of Old Faithful on G → Em without stopping.", QuizPromptType.EAR_CHECK, ChordLibrary.gMajorStandard, ChordLibrary.emStandard, "Count: 1 (2 &) (& 4 &) while keeping the pendulum smooth.")
            ),
            backingTrackConfig = BackingTrackConfig(74, 55, 115, "Pop Acoustic Kit", 4, listOf("G", "Em", "C", "D"))
        )
    }

    private fun lesson9(): Lesson {
        val id = "lesson_9_dynamics_muting"
        return Lesson(
            id = id, orderIndex = 9, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 3, unitTitle = "Rhythm Autopilot & Strumming",
            title = "Dynamics, Muting & Groove Control",
            subtitle = "Adding percussive chucks, quiet verses & punchy choruses",
            dailyDrillGoal = "Play an Em → C → G → D groove alternating soft strums and crisp Beat 2 & 4 mutes.",
            estimatedMinutes = 9,
            chordsIntroduced = listOf("Em", "C", "G", "D"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Percussive Muting ('The Chuck')",
                    "Watch the red '×' markers on Beats 2 and 4 in the Strum Guide! Right as you strum down on Beats 2 and 4, lightly touch the fleshy side of your strumming palm onto the strings to create a crisp snare-drum 'chk!' sound.",
                    "Great rhythm guitar feels like a drum kit built right into your strings.",
                    ChordLibrary.emStandard, strumPattern = dynamicMuteGroove
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Dynamics: Whisper vs. Chorus",
                    "Try playing 1 bar softly near the neck (warm and mellow for verses), then 1 bar firmer over the soundhole (punchy for choruses). Contrast makes simple chords sound like a real record!",
                    "Never hit every beat at 100% volume—accent Beats 2 & 4 to make heads nod.",
                    ChordLibrary.cMajorStandard, strumPattern = dynamicMuteGroove
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Percussive Groove (Em → C → G → D)",
                    "Jam along with the kit and add a crisp palm-mute chuck right on Beats 2 and 4—right on top of the snare drum!",
                    "Switch to 'Drums Only' to hear how tightly your chucks lock with the snare.",
                    ChordLibrary.emStandard,
                    chordLoop = listOf(ChordLibrary.emStandard, ChordLibrary.cMajorStandard, ChordLibrary.gMajorStandard, ChordLibrary.dMajorStandard),
                    strumPattern = dynamicMuteGroove, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l9_q1", id, "Snare Backbeat Check", "Which two beats get the percussive palm-mute chuck (×)?", QuizPromptType.NOTE_RECALL, ChordLibrary.emStandard, solutionSummary = "Beats 2 and 4—locking right on top of the drummer's snare backbeat!"),
                QuizCard("l9_q2", id, "Tone Position Check", "Where do you strum for a warmer, softer verse sound?", QuizPromptType.NOTE_RECALL, ChordLibrary.cMajorStandard, solutionSummary = "Slightly closer to the neck with a lighter touch; move toward the bridge for bright punch."),
                QuizCard("l9_q3", id, "Clean Stop Drill", "Strum G on Beat 1, then silence all 6 strings crisply on Beat 2.", QuizPromptType.EAR_CHECK, ChordLibrary.gMajorStandard, solutionSummary = "Rest the side of your strumming palm gently across all 6 strings for a tight stop.")
            ),
            backingTrackConfig = BackingTrackConfig(80, 58, 118, "Pop Acoustic Kit", 4, listOf("Em", "C", "G", "D"))
        )
    }

    // ==================== UNIT 4: EARLY SONGS & STAGE 1 MASTERY ====================

    private fun lesson10(): Lesson {
        val id = "lesson_10_classic_engines_fmaj7"
        return Lesson(
            id = id, orderIndex = 10, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 4, unitTitle = "Early Songs & Stage 1 Mastery",
            title = "Classic 4-Chord Engines & Easy Fmaj7",
            subtitle = "The pain-free doorway to F + playing in the Key of C",
            dailyDrillGoal = "Switch cleanly between C ↔ Fmaj7 and play 6 cycles of C → G → Am → Fmaj7.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("Fmaj7", "C", "G", "Am"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "Meet Easy F (Fmaj7) — Zero Barre Needed!",
                    "Before we ever touch full barre chords in Stage 2, meet Fmaj7: Finger 3 on D-3, Finger 2 on G-2, Finger 1 on B-1, and let the skinny High e string ring open! Mute strings 6 & 5.",
                    "Notice the diagonal staircase—it's the exact same diagonal grip as C Major shifted down one string!",
                    ChordLibrary.fMaj7Easy, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "The Staircase Hop: C ↔ Fmaj7",
                    "Look at Fingers 2 and 3 in C Major vs. Fmaj7: Finger 1 stays completely anchored on B-1 while Fingers 2 and 3 hop together down one string! Effortless key-of-C switching.",
                    "Try Hands-Free Auto-Switch to lock in the C ↔ Fmaj7 hop!",
                    ChordLibrary.cMajorStandard, ChordLibrary.fMaj7Easy
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: The Anthem Loop (C → G → Am → Fmaj7)",
                    "Play the single most famous pop progression in the key of C—no painful barre required yet! Listen to how Fmaj7 adds a dreamy acoustic shimmer.",
                    "Keep Finger 1 planted on B-1 during Am → Fmaj7 → C!",
                    ChordLibrary.cMajorStandard,
                    chordLoop = listOf(ChordLibrary.cMajorStandard, ChordLibrary.gMajorStandard, ChordLibrary.amStandard, ChordLibrary.fMaj7Easy),
                    strumPattern = StrumPattern.popStrum, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l10_q1", id, "Play Easy F (Fmaj7)", "Form the 4-string staircase with open High e.", QuizPromptType.SHAPE_RECALL, ChordLibrary.fMaj7Easy, solutionSummary = "Mute strings 6 & 5. Finger 3 on D-3, Finger 2 on G-2, Finger 1 on B-1, open e."),
                QuizCard("l10_q2", id, "Anchor Switch: C → Fmaj7", "Keep Finger 1 glued on B-1 while hopping 2 & 3.", QuizPromptType.TRANSITION, ChordLibrary.cMajorStandard, ChordLibrary.fMaj7Easy, "Finger 1 stays on B-1; Fingers 2 & 3 shift down one string together."),
                QuizCard("l10_q3", id, "Key of C Loop Recall", "Name and play the 4 chords in C → G → Am → Fmaj7.", QuizPromptType.EAR_CHECK, ChordLibrary.cMajorStandard, ChordLibrary.fMaj7Easy, "C (Home) → G (Lift) → Am (Emotional turn) → Fmaj7 (Dreamy build).")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 120, "Pop Acoustic Kit", 4, listOf("C", "G", "Am", "Fmaj7"))
        )
    }

    private fun lesson11(): Lesson {
        val id = "lesson_11_ear_home_tension"
        return Lesson(
            id = id, orderIndex = 11, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 4, unitTitle = "Early Songs & Stage 1 Mastery",
            title = "Ear Training: Hearing Home & Tension",
            subtitle = "Training your ears to feel resolution before naming music theory",
            dailyDrillGoal = "Play D → G and G → C pairs and hear which chord feels like 'home' vs. 'pull'.",
            estimatedMinutes = 8,
            chordsIntroduced = listOf("G", "D", "C", "Em"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "Tension → Release (D → G)",
                    "Tap 'Demo A→B' and listen closely! When you stop on D Major, the music feels like a question mark hanging in mid-air. The instant it lands on G Major, your ear relaxes—that's Home (Tonic)!",
                    "Every great song is simply a conversation between Home and Tension.",
                    ChordLibrary.dMajorStandard, ChordLibrary.gMajorStandard
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Bright vs. Reflective (G → Em)",
                    "Tap 'Demo A→B' between G Major and E Minor. Major chords feel open and sunny; Minor chords feel warm, moody, or reflective. Your ear already recognizes these moods naturally!",
                    "Try toggling 'R-3-5' later in Stage 3—you'll see why a single fret creates that whole mood!",
                    ChordLibrary.gMajorStandard, ChordLibrary.emStandard
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Listen & Resolve (G → C → D → G)",
                    "Play G (Home) → C (Journey away) → D (Strong tension!) → G (Warm resolution home). Feel the magnetic pull from D right back to G!",
                    "Pause for 2 seconds on D once and notice how badly your ear wants G!",
                    ChordLibrary.gMajorStandard,
                    chordLoop = listOf(ChordLibrary.gMajorStandard, ChordLibrary.cMajorStandard, ChordLibrary.dMajorStandard, ChordLibrary.gMajorStandard),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l11_q1", id, "Ear Check: D → G", "Which chord feels like the relaxed 'Home' arrival?", QuizPromptType.EAR_CHECK, ChordLibrary.gMajorStandard, ChordLibrary.dMajorStandard, "G Major feels like Home; D Major creates forward pull toward G."),
                QuizCard("l11_q2", id, "Mood Check: Major vs. Minor", "Play E Major, then lift Finger 1 to hear E Minor.", QuizPromptType.TRANSITION, ChordLibrary.eMajorStandard, ChordLibrary.emStandard, "E Major sounds bright & bold; E Minor sounds dark & reflective."),
                QuizCard("l11_q3", id, "Tension Builder in Key of C", "In C → Fmaj7 → G → C, which chord pulls hardest back to C?", QuizPromptType.NOTE_RECALL, ChordLibrary.gMajorStandard, ChordLibrary.cMajorStandard, "G Major builds the strongest pull back home to C Major!")
            ),
            backingTrackConfig = BackingTrackConfig(76, 55, 112, "Steady Folk Groove", 4, listOf("G", "C", "D", "G"))
        )
    }

    private fun lesson12(): Lesson {
        val id = "lesson_12_stage1_milestone"
        return Lesson(
            id = id, orderIndex = 12, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 4, unitTitle = "Early Songs & Stage 1 Mastery",
            title = "Stage 1 Milestone Jam & Boss Quiz",
            subtitle = "Graduating Beginner Foundations across all 8 open chords + groove",
            dailyDrillGoal = "Complete 4 full cycles of the Stage 1 Graduation Jam at 85+ BPM in Drums-Only mode.",
            estimatedMinutes = 12,
            chordsIntroduced = listOf("G", "D", "Em", "Cadd9", "Am", "Dm", "A", "E"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Stage 1 Checkpoint: You're Playing Real Music!",
                    "You've learned all 8 essential open chords (Em, Am, Dm, C, G, D, A, E), acoustic color shapes (Cadd9, sus2/4, Fmaj7), pendulum strumming, and palm-mute grooves. Let's put it all together before unlocking the rest of the neck in Stage 2!",
                    "If any single chord still buzzes, spend 2 minutes on its string-by-string check first.",
                    ChordLibrary.gMajorFourFingerAnchor
                ),
                LessonSlide(
                    1, SlideType.PRACTICE_DRILL, "Graduation Jam: G → D → Em → Cadd9",
                    "Run 4 confident cycles at 85+ BPM with the Pop Acoustic Kit—then switch to 'Drums Only' to prove your rhythm hand is completely independent!",
                    "Ready for Stage 2? Pass the Stage 1 Boss Quiz next to unlock Fretboard Geography & Power Chords!",
                    ChordLibrary.gMajorFourFingerAnchor,
                    chordLoop = listOf(ChordLibrary.gMajorFourFingerAnchor, ChordLibrary.dMajorAnchoredRing, ChordLibrary.emStandard, ChordLibrary.cAdd9),
                    strumPattern = StrumPattern.popStrum, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l12_q1", id, "Boss Recall: D Minor (Dm)", "Play Dm cleanly without hitting strings 6 or 5.", QuizPromptType.SHAPE_RECALL, ChordLibrary.dMinorStandard, solutionSummary = "Strings 6 & 5 muted; G-2 (2), B-3 (3), e-1 (1)."),
                QuizCard("l12_q2", id, "Boss Recall: Open A & E", "Switch cleanly between A Major and E Major.", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, ChordLibrary.eMajorStandard, "A: fret 2 stack on D-G-B (skip 6). E: A-2, D-2, G-1 (all 6)."),
                QuizCard("l12_q3", id, "Boss Recall: Easy Fmaj7", "Play the 4-string staircase Fmaj7 cleanly.", QuizPromptType.SHAPE_RECALL, ChordLibrary.fMaj7Easy, solutionSummary = "Mute 6 & 5; D-3 (3), G-2 (2), B-1 (1), open high e."),
                QuizCard("l12_q4", id, "Boss Recall: Cadd9 → Dsus4", "Keep Finger 3 anchored on B-3 between both shapes.", QuizPromptType.TRANSITION, ChordLibrary.cAdd9, ChordLibrary.dSus4, "Ring (3) stays glued to B-3; both shimmer on the high strings!")
            ),
            backingTrackConfig = BackingTrackConfig(88, 65, 120, "Pop Acoustic Kit", 4, listOf("G", "D", "Em", "Cadd9"))
        )
    }
}
