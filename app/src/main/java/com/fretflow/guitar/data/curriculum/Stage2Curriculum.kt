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
 * Stage 2: Breaking Out of Open Position (Lessons 13–21, Units 5–7)
 * Goal: Master Strings 6 & 5 note geography, movable Power Chords,
 * pain-free F-chord ramp, and full E-shape & A-shape Major/Minor Barre Chords.
 */
object Stage2Curriculum {

    private const val STAGE_NUM = 2
    private const val STAGE_TITLE = "Neck Map & Barre Chords"

    private val rockEighths = StrumPattern(
        name = "Driving Rock 8ths",
        steps = listOf(
            StrumStroke.DOWN, StrumStroke.DOWN,
            StrumStroke.DOWN, StrumStroke.DOWN,
            StrumStroke.DOWN, StrumStroke.DOWN,
            StrumStroke.DOWN, StrumStroke.UP
        )
    )

    val lessons: List<Lesson> = listOf(
        lesson13(), lesson14(), lesson15(),
        lesson16(), lesson17(), lesson18(),
        lesson19(), lesson20(), lesson21()
    )

    // ==================== UNIT 5: FRETBOARD MAP & POWER BRIDGE ====================

    private fun lesson13(): Lesson {
        val id = "lesson_13_neck_landmarks"
        return Lesson(
            id = id, orderIndex = 13, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 5, unitTitle = "Fretboard Map & Power Bridge",
            title = "Mapping Strings 6 & 5 (Inlay Landmarks)",
            subtitle = "The 2-string GPS that unlocks every power chord & barre chord",
            dailyDrillGoal = "Find F, G, A, B, C on string 6 and B, C, D, E, F on string 5 within 2 seconds each.",
            estimatedMinutes = 9,
            chordsIntroduced = listOf("E String", "A String"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Two Rules Unlock the Whole Neck",
                    "The musical alphabet runs A–B–C–D–E–F–G. Every pair has a 2-fret jump EXCEPT two natural half-step neighbors that are only 1 fret apart: B–C and E–F! Memorize 'Big Cats Eat Fish' (B-C, E-F = 1 fret).",
                    "Toggle 'Notes: ON' and '12 Frets' on the fretboard to watch the alphabet climb!",
                    IntermediateChordLibrary.string6Landmarks
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "String 6 (Low E) Inlay Landmarks",
                    "Use your guitar's pearl dot inlays as instant GPS! On string 6: Fret 1 = F, Dot 3 = G, Dot 5 = A, Dot 7 = B, Fret 8 = C, Dot 12 = E (octave). Tap each fret to hear its pitch!",
                    "Just memorizing Dots 3-5-7 (G-A-B) gives you every nearby sharp and flat automatically.",
                    IntermediateChordLibrary.string6Landmarks
                ),
                LessonSlide(
                    2, SlideType.CHORD_SHAPE, "String 5 (A) Inlay Landmarks",
                    "On string 5 (open A): Fret 2 = B, Dot 3 = C, Dot 5 = D, Dot 7 = E, Fret 8 = F, Dot 12 = A. Notice Dot 3 = C, Dot 5 = D, Dot 7 = E—super easy 'C-D-E' staircase!",
                    "Tap string 5 at frets 3, 5, 7 on your guitar while saying 'C, D, E' out loud.",
                    IntermediateChordLibrary.string5Landmarks
                )
            ),
            quizDeck = listOf(
                QuizCard("l13_q1", id, "Find G & A on String 6", "Which two inlay dots give you G and A on the Low E string?", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.string6Landmarks, solutionSummary = "Fret 3 = G (1st dot) and Fret 5 = A (2nd dot)."),
                QuizCard("l13_q2", id, "Find C, D, E on String 5", "Locate C, D, and E along the A string dots.", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.string5Landmarks, solutionSummary = "Fret 3 = C, Fret 5 = D, Fret 7 = E!"),
                QuizCard("l13_q3", id, "Half-Step Rule Check", "Which two letter pairs are only 1 fret apart (no sharp/flat between)?", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.string6Landmarks, solutionSummary = "B–C and E–F are always 1 fret apart ('Big Cats Eat Fish').")
            ),
            backingTrackConfig = BackingTrackConfig(70, 50, 100, "Warm Acoustic Pulse", 4, listOf("G", "A", "C", "D"))
        )
    }

    private fun lesson14(): Lesson {
        val id = "lesson_14_power_chords"
        return Lesson(
            id = id, orderIndex = 14, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 5, unitTitle = "Fretboard Map & Power Bridge",
            title = "Movable Power Chords (E5 & A5 Shapes)",
            subtitle = "Zero-barre movable chords that build the skeleton of barre chords",
            dailyDrillGoal = "Slide cleanly through G5 → C5 → D5 → A5 without accidentally hitting the top 3 strings.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("G5", "A5", "C5", "D5"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "6th-String Power Chord (G5 at Fret 3)",
                    "Place Finger 1 on Low E-3 (Root = G), Finger 3 on A-5, and Pinky 4 on D-5. Mute the top 3 thinner strings lightly with the underside of Finger 1! Slide this exact grip anywhere on string 6 and it takes the name of your Index finger's note!",
                    "Power chords contain only Root + 5th—they work in both Major and Minor rock songs!",
                    IntermediateChordLibrary.g5Power, strumPattern = rockEighths
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Jumping Strings: G5 (Fret 3) ↔ C5 (Fret 3)",
                    "Drop that exact 1–3–4 shape down one string onto string 5 (fret 3 = C) for C5! Rest the tip of Finger 1 gently against string 6 to keep Low E muted.",
                    "Notice Fingers 3 & 4 are training the EXACT shape needed for full barre chords!",
                    IntermediateChordLibrary.g5Power, IntermediateChordLibrary.c5Power
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Rock Power Loop (G5 → C5 → D5 → A5)",
                    "Slide across the neck using your inlay landmarks: Fret 3 (G5) → Fret 3 string 5 (C5) → Fret 5 string 5 (D5) → Fret 5 string 6 (A5)!",
                    "Keep your thumb relaxed behind the neck while sliding smoothly.",
                    IntermediateChordLibrary.g5Power,
                    chordLoop = listOf(IntermediateChordLibrary.g5Power, IntermediateChordLibrary.c5Power, IntermediateChordLibrary.d5Power, IntermediateChordLibrary.a5Power),
                    strumPattern = rockEighths, targetReps = 6
                )
            ),
            quizDeck = listOf(
                QuizCard("l14_q1", id, "Play A5 Power Chord", "Find A on string 6 (dot 5) and build the 1–3–4 shape.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.a5Power, solutionSummary = "Finger 1 on E-5 (A), Finger 3 on A-7, Pinky 4 on D-7. Mute top 3 strings."),
                QuizCard("l14_q2", id, "Play D5 Power Chord", "Find D on string 5 (dot 5) and build the A5-shape.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.d5Power, solutionSummary = "Mute Low E; Finger 1 on A-5 (D), Finger 3 on D-7, Pinky 4 on G-7."),
                QuizCard("l14_q3", id, "Switch: G5 → C5", "Hop the exact same 3-finger shape down one string at fret 3.", QuizPromptType.TRANSITION, IntermediateChordLibrary.g5Power, IntermediateChordLibrary.c5Power, "Keep your hand frame frozen as you jump from string 6 to string 5.")
            ),
            backingTrackConfig = BackingTrackConfig(90, 65, 130, "Pop Acoustic Kit", 4, listOf("G5", "C5", "D5", "A5"))
        )
    }

    private fun lesson15(): Lesson {
        val id = "lesson_15_f_chord_ramp"
        return Lesson(
            id = id, orderIndex = 15, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 5, unitTitle = "Fretboard Map & Power Bridge",
            title = "The F-Chord Ramp (Safe Barre Prep)",
            subtitle = "From Fmaj7 to 4-string mini-barre F without hand cramping",
            dailyDrillGoal = "Get all 4 strings of Mini-Barre F ringing cleanly and switch C ↔ F 8 times.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("Fmaj7", "F (Mini)"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "Step 1 → Step 2: Fmaj7 to 4-String Mini-Barre F",
                    "Start on your easy Fmaj7 (D-3, G-2, B-1, open e). Now flatten just the tip of Finger 1 slightly so it covers BOTH B-1 and High e-1 (shown by the yellow barre bar!). Mute strings 6 & 5.",
                    "Roll Finger 1 slightly toward its bony thumb-side edge—never squeeze hard with your thumb!",
                    ChordLibrary.fMaj7Easy, IntermediateChordLibrary.fMiniBarre
                ),
                LessonSlide(
                    1, SlideType.CONCEPT, "Arm-Weight Leverage (Zero Death-Grip!)",
                    "Barre chords fail when players pinch like a clothespin. Instead, relax your thumb behind the neck and gently pull your fretting elbow slightly back toward your ribs—let natural arm weight press the strings!",
                    "Stop and shake out your hand every 2 minutes. Short daily sessions build strength fastest.",
                    IntermediateChordLibrary.fMiniBarre
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: C → Mini-F → Am → G",
                    "Practice switching smoothly into 4-string Mini-Barre F in a real musical groove! Use 'Pluck String-by-String' to verify both barred top strings ring cleanly.",
                    "Even if string 1 buzzes a little at first, keep the rhythm moving—clarity comes within 2–3 weeks.",
                    ChordLibrary.cMajorStandard,
                    chordLoop = listOf(ChordLibrary.cMajorStandard, IntermediateChordLibrary.fMiniBarre, ChordLibrary.amStandard, ChordLibrary.gMajorStandard),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l15_q1", id, "Play 4-String Mini-Barre F", "Flatten Finger 1 across strings 1 & 2 on fret 1.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.fMiniBarre, solutionSummary = "Mute 6 & 5. Finger 3 on D-3, Finger 2 on G-2, Finger 1 mini-barres B-1 & e-1."),
                QuizCard("l15_q2", id, "Barre Leverage Check", "What should supply most of the barre pressure instead of thumb pinching?", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.fMiniBarre, solutionSummary = "Gentle backward pull from your fretting arm weight + rolling onto the bony side edge of Finger 1!"),
                QuizCard("l15_q3", id, "Switch: C → Mini-Barre F", "Keep Finger 1 near fret 1 as Fingers 2 & 3 drop one string.", QuizPromptType.TRANSITION, ChordLibrary.cMajorStandard, IntermediateChordLibrary.fMiniBarre, "Flatten Finger 1 across B-1 & e-1 while 2 & 3 shift to G-2 and D-3.")
            ),
            backingTrackConfig = BackingTrackConfig(72, 52, 108, "Steady Folk Groove", 4, listOf("C", "F", "Am", "G"))
        )
    }

    // ==================== UNIT 6: E-SHAPE BARRE MASTERY ====================

    private fun lesson16(): Lesson {
        val id = "lesson_16_e_shape_major_barre"
        return Lesson(
            id = id, orderIndex = 16, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 6, unitTitle = "E-Shape Barre Mastery",
            title = "Full 6-String E-Shape Major Barres",
            subtitle = "Turning Open E into F, G, A, and Bb anywhere on the neck",
            dailyDrillGoal = "Ring all 6 strings cleanly on A Barre (Fret 5) and G Barre (Fret 3), then test F (Fret 1).",
            estimatedMinutes = 12,
            chordsIntroduced = listOf("F Barre", "G Barre", "A Barre", "Bb Barre"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Start at Fret 5 (A Barre) — Easier Than Fret 1!",
                    "Pro tip: Fret 1 (F Major) has the highest string tension on the entire guitar! Learn the E-shape barre at Fret 5 (A Major) first where strings are softer and frets are closer together.",
                    "Notice the shape: Finger 1 acts as a movable nut while Fingers 2, 3, 4 play an Open E Major shape!",
                    IntermediateChordLibrary.aMajorBarre
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Full 6-String F Major Barre (Fret 1)",
                    "Once Fret 5 (A) and Fret 3 (G) ring clearly, slide the exact same shape down to Fret 1 for full F Major! Roll Finger 1 slightly onto its side right behind the fret wire.",
                    "Finger 1 only really needs to press strings 6, 2, and 1—Fingers 2, 3, 4 handle strings 5, 4, 3!",
                    IntermediateChordLibrary.fMajorBarre, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Sliding E-Shape Barres (G → A → Bb → G)",
                    "Keep your barre frame shaped like a statue and glide along string 6: Fret 3 (G) → Fret 5 (A) → Fret 6 (Bb) → Fret 3 (G)!",
                    "Relax pressure slightly during the slide so your hand stays fresh.",
                    IntermediateChordLibrary.gMajorBarre,
                    chordLoop = listOf(IntermediateChordLibrary.gMajorBarre, IntermediateChordLibrary.aMajorBarre, IntermediateChordLibrary.bbMajorEBarre, IntermediateChordLibrary.gMajorBarre),
                    strumPattern = StrumPattern.folkGroove, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l16_q1", id, "Play A Major (E-Shape Barre)", "Find A on string 6 (fret 5) and form the E-shape barre.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.aMajorBarre, solutionSummary = "Barre fret 5 (Finger 1); Finger 3 on A-7, Pinky 4 on D-7, Finger 2 on G-6."),
                QuizCard("l16_q2", id, "Play G Major (E-Shape Barre)", "Slide the E-shape barre to dot 3 (G).", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.gMajorBarre, solutionSummary = "Barre fret 3; Finger 3 on A-5, Pinky 4 on D-5, Finger 2 on G-4."),
                QuizCard("l16_q3", id, "Play Full F Major Barre", "Full 6-string E-shape barre at fret 1.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.fMajorBarre, solutionSummary = "Barre fret 1; Finger 3 on A-3, Pinky 4 on D-3, Finger 2 on G-2.")
            ),
            backingTrackConfig = BackingTrackConfig(72, 52, 108, "Steady Folk Groove", 4, listOf("G", "A", "Bb", "G"))
        )
    }

    private fun lesson17(): Lesson {
        val id = "lesson_17_e_shape_minor_barre"
        return Lesson(
            id = id, orderIndex = 17, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 6, unitTitle = "E-Shape Barre Mastery",
            title = "E-Shape Minor Barres (Fm, F#m, Gm, Am)",
            subtitle = "Lifting one finger unlocks every minor chord on string 6",
            dailyDrillGoal = "Flip cleanly between Major and Minor E-shape barres at frets 3 & 5.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("Fm", "F#m", "Gm", "Am Barre"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "One-Finger Magic: G Major → G Minor Barre",
                    "Hold your E-shape G Major barre at Fret 3. Now simply lift Finger 2 off string 3! Bonus trick: gently rest Finger 2 on top of Finger 1 to give your barre finger extra reinforcement!",
                    "That one lifted finger drops the major 3rd down 1 fret into a minor 3rd (b3).",
                    IntermediateChordLibrary.gMajorBarre, IntermediateChordLibrary.gMinorBarre
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "F# Minor (Fret 2) — Essential Key of A & D Chord",
                    "Slide your E-shape minor barre to Fret 2 for F#m! You'll see F#m constantly in songs in the keys of A and D.",
                    "Pluck string 3 to make sure your index barre presses G-2 cleanly without buzz.",
                    IntermediateChordLibrary.fSharpMinorBarre, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Barre Groove (A → F#m → G → Am)",
                    "Alternate Major and Minor E-shape barres across frets 2, 3, and 5!",
                    "Drop BPM to 62 if you want extra time to verify string 3 rings clearly.",
                    IntermediateChordLibrary.aMajorBarre,
                    chordLoop = listOf(IntermediateChordLibrary.aMajorBarre, IntermediateChordLibrary.fSharpMinorBarre, IntermediateChordLibrary.gMajorBarre, IntermediateChordLibrary.aMinorBarre),
                    strumPattern = StrumPattern.folkGroove, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l17_q1", id, "Play G Minor Barre (Gm)", "Fret 3 E-shape barre with Finger 2 lifted.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.gMinorBarre, solutionSummary = "Barre fret 3; Finger 3 on A-5, Pinky 4 on D-5. Finger 2 lifted!"),
                QuizCard("l17_q2", id, "Play F# Minor Barre (F#m)", "E-shape minor barre at fret 2.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.fSharpMinorBarre, solutionSummary = "Barre fret 2; Finger 3 on A-4, Pinky 4 on D-4."),
                QuizCard("l17_q3", id, "Flip Major → Minor: A → Am (Fret 5)", "Lift Finger 2 cleanly on fret 5.", QuizPromptType.TRANSITION, IntermediateChordLibrary.aMajorBarre, IntermediateChordLibrary.aMinorBarre, "Only Finger 2 lifts (G-6 → barred G-5) to turn A Major into A Minor!")
            ),
            backingTrackConfig = BackingTrackConfig(72, 52, 108, "Steady Folk Groove", 4, listOf("A", "F#m", "G", "Am"))
        )
    }

    private fun lesson18(): Lesson {
        val id = "lesson_18_open_to_barre_switching"
        return Lesson(
            id = id, orderIndex = 18, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 6, unitTitle = "E-Shape Barre Mastery",
            title = "Open-to-Barre Switching Drills",
            subtitle = "Real-song transitions like C ↔ F and A ↔ F#m in steady time",
            dailyDrillGoal = "Switch cleanly between Open C ↔ Full F Barre and Open A ↔ F#m in rhythm.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("C ↔ F", "A ↔ F#m"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "The Classic Hurdle: Open C ↔ Full F Barre",
                    "Lead the switch with Fingers 3 & 4 (or 2-3-4) forming the E-shape while Finger 1 flattens onto fret 1! Don't place the barre first and hunt for the other fingers—land the whole shape together.",
                    "Use Hands-Free Auto-Switch at 60 BPM for 2 focused minutes.",
                    ChordLibrary.cMajorStandard, IntermediateChordLibrary.fMajorBarre
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Key of A Staple: Open A ↔ F#m Barre",
                    "From Open A (fret 2), keep your hand right in fret 2 territory and swing Finger 1 across fret 2 while 3 & 4 drop onto fret 4 for F#m!",
                    "Notice your hand barely travels left or right—stay compact in fret 2!",
                    ChordLibrary.aMajorStandard, IntermediateChordLibrary.fSharpMinorBarre
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Real Song Mix (A → F#m → D → E)",
                    "Play the classic 50s/pop progression mixing open chords (A, D, E) with your F#m barre chord cleanly in time!",
                    "Keep that pendulum strumming arm steady through the F#m switch.",
                    ChordLibrary.aMajorStandard,
                    chordLoop = listOf(ChordLibrary.aMajorStandard, IntermediateChordLibrary.fSharpMinorBarre, ChordLibrary.dMajorStandard, ChordLibrary.eMajorStandard),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l18_q1", id, "Switch: Open C → Full F Barre", "Land your E-shape fingers together with the fret-1 barre.", QuizPromptType.TRANSITION, ChordLibrary.cMajorStandard, IntermediateChordLibrary.fMajorBarre, "Form the E-shape in mid-air as Finger 1 drops flat behind fret 1."),
                QuizCard("l18_q2", id, "Switch: Open A → F#m Barre", "Stay right at fret 2 for a super compact switch.", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, IntermediateChordLibrary.fSharpMinorBarre, "Barre fret 2 with Finger 1 and place 3 & 4 on A-4 and D-4."),
                QuizCard("l18_q3", id, "4-Chord Recall: A → F#m → D → E", "Strum 1 bar each without stopping the beat.", QuizPromptType.EAR_CHECK, ChordLibrary.aMajorStandard, IntermediateChordLibrary.fSharpMinorBarre, "Classic I–vi–IV–V in A Major mixing open and barre grips!")
            ),
            backingTrackConfig = BackingTrackConfig(78, 56, 115, "Pop Acoustic Kit", 4, listOf("A", "F#m", "D", "E"))
        )
    }

    // ==================== UNIT 7: A-SHAPE BARRES & STAGE 2 MASTERY ====================

    private fun lesson19(): Lesson {
        val id = "lesson_19_a_shape_minor_barre"
        return Lesson(
            id = id, orderIndex = 19, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 7, unitTitle = "A-Shape Barres & Stage 2 Mastery",
            title = "A-Shape Minor Barres (Bm, Cm, Dm)",
            subtitle = "Moving Open Am up the 5th string—unlocking songs in G & D",
            dailyDrillGoal = "Play clean Bm (Fret 2) and complete 5 cycles of D → A → Bm → G.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("Bm", "Cm", "C#m", "Dm Barre"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "Meet B Minor (Bm) — Your 5th-String Barre",
                    "Place Finger 1 barring strings 5 down to 1 at Fret 2 (touching Low E gently with the very tip to mute string 6!), then form an Am shape with Fingers 2 (B-3), 3 (D-4), and 4 (G-4)!",
                    "A-shape minor barres are physically MUCH easier than A-shape major—start right here!",
                    IntermediateChordLibrary.bMinorBarre, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Movable Minor Slide: Bm (Fret 2) ↔ Dm (Fret 5)",
                    "Use your String 5 inlay landmarks! Fret 2 = Bm, Fret 3 = Cm, Fret 4 = C#m, Fret 5 = Dm. One shape unlocks every minor chord on string 5!",
                    "Check string 6 stays muted (X) by letting Finger 1's fingertip lightly brush it.",
                    IntermediateChordLibrary.bMinorBarre, IntermediateChordLibrary.dMinorBarre
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Anthem in D (D → A → Bm → G)",
                    "One of the most joyful progressions on guitar: D → A → Bm → G! Keep your right hand grooving through Bm.",
                    "Try switching to 'Drums Only' once Bm rings clearly on Beat 1.",
                    ChordLibrary.dMajorStandard,
                    chordLoop = listOf(ChordLibrary.dMajorStandard, ChordLibrary.aMajorStandard, IntermediateChordLibrary.bMinorBarre, ChordLibrary.gMajorStandard),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l19_q1", id, "Play B Minor Barre (Bm)", "5th-string Am-shape barre at fret 2, string 6 muted.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.bMinorBarre, solutionSummary = "Mute string 6. Barre fret 2 (strings 5–1); 2 on B-3, 3 on D-4, 4 on G-4."),
                QuizCard("l19_q2", id, "Play C Minor Barre (Cm)", "Slide Bm up 1 fret to C on string 5 (dot 3).", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.cMinorBarre, solutionSummary = "Barre fret 3 (strings 5–1); 2 on B-4, 3 on D-5, 4 on G-5."),
                QuizCard("l19_q3", id, "Switch: Open A → Bm", "Pivot smoothly from fret 2 A into fret 2 Bm.", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, IntermediateChordLibrary.bMinorBarre, "Barre fret 2 with Finger 1 and drop 2–3–4 into the Am shape.")
            ),
            backingTrackConfig = BackingTrackConfig(80, 56, 118, "Pop Acoustic Kit", 4, listOf("D", "A", "Bm", "G"))
        )
    }

    private fun lesson20(): Lesson {
        val id = "lesson_20_a_shape_major_barre"
        return Lesson(
            id = id, orderIndex = 20, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 7, unitTitle = "A-Shape Barres & Stage 2 Mastery",
            title = "A-Shape Major Barres (Bb, B, C, D)",
            subtitle = "The ring-finger mini-barre trick that makes Bb & B effortless",
            dailyDrillGoal = "Play clean C (Fret 3) and Bb (Fret 1) A-shape barres with crisp muted outer strings.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("Bb", "B", "C Barre", "D Barre"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "The Double-Barre Secret: C Major at Fret 3",
                    "Start at Fret 3 (C) where frets are comfortable! Place Finger 1 on string 5 (fret 3 = C), and lay Finger 3 (Ring) flat across strings 4, 3, and 2 at fret 5! Don't stress about string 1—most pros intentionally mute High e with the back of Finger 3!",
                    "Bending the last knuckle of your Ring finger slightly backward lets it press D-G-B cleanly.",
                    IntermediateChordLibrary.cMajorABarre, strumPattern = StrumPattern.quarterDowns
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Unlocking Bb & B Major: Fret 1 ↔ Fret 2",
                    "Slide that exact 2-finger double-barre down to Fret 1 for Bb Major (essential in Key of F!) and Fret 2 for B Major (essential in Key of E!).",
                    "You now have movable Major & Minor barres on BOTH strings 6 and 5!",
                    IntermediateChordLibrary.bbMajorABarre, IntermediateChordLibrary.bMajorABarre
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Key of F Progression (F → C → Dm → Bb)",
                    "Combine your E-shape barre (F) with A-shape barres (C, Dm, Bb) for a full neck-spanning progression!",
                    "Stay in frets 1–5—notice how close all four chords live when you mix E & A shapes!",
                    IntermediateChordLibrary.fMajorBarre,
                    chordLoop = listOf(IntermediateChordLibrary.fMajorBarre, IntermediateChordLibrary.cMajorABarre, IntermediateChordLibrary.dMinorBarre, IntermediateChordLibrary.bbMajorABarre),
                    strumPattern = StrumPattern.folkGroove, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l20_q1", id, "Play Bb Major (A-Shape Barre)", "Finger 1 on A-1, Ring mini-barre on fret 3 of D-G-B.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.bbMajorABarre, solutionSummary = "Mute strings 6 & 1. Finger 1 on A-1, Finger 3 barres D-3, G-3, B-3."),
                QuizCard("l20_q2", id, "Play B Major (A-Shape Barre)", "Slide Bb up 1 fret to B on string 5.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.bMajorABarre, solutionSummary = "Finger 1 on A-2, Finger 3 barres D-4, G-4, B-4."),
                QuizCard("l20_q3", id, "Switch: F Barre → Bb Barre", "Keep Finger 1 anchored at fret 1 while flipping E-shape to A-shape!", QuizPromptType.TRANSITION, IntermediateChordLibrary.fMajorBarre, IntermediateChordLibrary.bbMajorABarre, "Fret 1 stays your home base—switch from 6th-string E-shape to 5th-string A-shape!")
            ),
            backingTrackConfig = BackingTrackConfig(74, 52, 110, "Steady Folk Groove", 4, listOf("F", "C", "Dm", "Bb"))
        )
    }

    private fun lesson21(): Lesson {
        val id = "lesson_21_stage2_milestone"
        return Lesson(
            id = id, orderIndex = 21, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 7, unitTitle = "A-Shape Barres & Stage 2 Mastery",
            title = "Stage 2 Milestone Jam & Boss Quiz",
            subtitle = "Full neck freedom—mixing open, power, E-shape & A-shape barres",
            dailyDrillGoal = "Play 4 full cycles of G → Bm → C (Barre) → D (Barre) cleanly in time.",
            estimatedMinutes = 12,
            chordsIntroduced = listOf("G Barre", "Bm", "C Barre", "D Barre"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Stage 2 Checkpoint: You Conquered the Barre Wall!",
                    "You now know the notes on strings 6 & 5, movable power chords, and all 4 essential barre families (E Major, E Minor, A Major, A Minor). You can technically play ANY major or minor chord in any key on earth!",
                    "Next in Stage 3: we'll pull back the curtain on WHY chords work together.",
                    IntermediateChordLibrary.gMajorBarre
                ),
                LessonSlide(
                    1, SlideType.PRACTICE_DRILL, "Stage 2 Graduation Jam: G → Bm → C → D (All Barres!)",
                    "Play a complete 4-chord progression using ONLY movable barre shapes across frets 2–5: G (E-shape fret 3) → Bm (A-shape fret 2) → C (A-shape fret 3) → D (A-shape fret 5)!",
                    "Notice how little your hand moves across the neck!",
                    IntermediateChordLibrary.gMajorBarre,
                    chordLoop = listOf(IntermediateChordLibrary.gMajorBarre, IntermediateChordLibrary.bMinorBarre, IntermediateChordLibrary.cMajorABarre, IntermediateChordLibrary.dMajorABarre),
                    strumPattern = StrumPattern.popStrum, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l21_q1", id, "Boss Recall: F Major Barre", "6th-string E-shape barre at fret 1.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.fMajorBarre, solutionSummary = "Barre fret 1; 3 on A-3, 4 on D-3, 2 on G-2."),
                QuizCard("l21_q2", id, "Boss Recall: Bm Barre", "5th-string Am-shape barre at fret 2.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.bMinorBarre, solutionSummary = "Mute string 6; barre fret 2; 2 on B-3, 3 on D-4, 4 on G-4."),
                QuizCard("l21_q3", id, "Boss Recall: D Major (A-Shape Barre)", "Find D on string 5 (dot 5) and form the A-shape major barre.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.dMajorABarre, solutionSummary = "Finger 1 on A-5, Ring mini-barre on fret 7 of D-G-B."),
                QuizCard("l21_q4", id, "Root GPS Check: Fret 5", "Name the E-shape barre at fret 5 and the A-shape minor barre at fret 5.", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.aMajorBarre, IntermediateChordLibrary.dMinorBarre, "String 6 fret 5 = A Major; String 5 fret 5 = D Minor!")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 118, "Pop Acoustic Kit", 4, listOf("G", "Bm", "C", "D"))
        )
    }
}
