package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.BackingTrackConfig
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.LessonSlide
import com.fretflow.guitar.data.model.QuizCard
import com.fretflow.guitar.data.model.QuizPromptType
import com.fretflow.guitar.data.model.SlideType
import com.fretflow.guitar.ui.components.StrumPattern

/**
 * Stage 4: Solid Intermediate — Triads, CAGED Fluency & Expressive Harmony (Lessons 29–36, Units 10–12)
 * Goal: Break free of 6-string barres with compact 3-string triads & inversions,
 * map the entire 12-fret neck with CAGED, walk basslines with slash chords, and master secondary dominants.
 */
object Stage4Curriculum {

    private const val STAGE_NUM = 4
    private const val STAGE_TITLE = "Triads, CAGED & Voice Leading"

    val lessons: List<Lesson> = listOf(
        lesson29(), lesson30(), lesson31(),
        lesson32(), lesson33(), lesson34(),
        lesson35(), lesson36()
    )

    // ==================== UNIT 10: COMPACT TRIADS & INVERSIONS ====================

    private fun lesson29(): Lesson {
        val id = "lesson_29_top3_major_triads"
        return Lesson(
            id = id, orderIndex = 29, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 10, unitTitle = "Compact Triads & Inversions",
            title = "Top-3-String Major Triads (G–B–e)",
            subtitle = "Zero-fatigue 3-note chords & inversions up the entire neck",
            dailyDrillGoal = "Play G Major in all 3 top-string inversions (Frets 3, 7, and 10–12) cleanly.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("1st Inv", "2nd Inv", "Root Pos"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Why Pros Love 3-Note Triads Over Giant Barres",
                    "Remember Lesson 22: every chord only needs 3 notes (R, 3, 5)! Playing compact 3-string triads on G–B–e eliminates hand fatigue, cuts cleanly through a band mix, and lets you play ANY progression right where your hand already sits!",
                    "Notice there are ONLY 3 major shapes on the top 3 strings—they repeat all the way up the neck!",
                    IntermediateChordLibrary.triadGTop1stInv
                ),
                LessonSlide(
                    1, SlideType.CHORD_SHAPE, "Inversion #1 & #2: E-Shape Top (Fret 3) & D-Shape (Fret 7)",
                    "At Fret 3–4 (E-shape top): G-4(B), B-3(D), e-3(G) — 1st Inversion (3rd in bass). Now slide up to Fret 7–8 (looks just like Open D!): G-7(D), B-8(G), e-7(B) — 2nd Inversion (5th in bass)!",
                    "Tap '1-2-3' → 'R-3-5' to memorize which string holds the Root in each shape!",
                    IntermediateChordLibrary.triadGTop2ndInv
                ),
                LessonSlide(
                    2, SlideType.CHORD_SHAPE, "Root Position Triad (Fret 10–12): G–B–D",
                    "Up at Frets 10–12: G-12(G=Root), B-12(B=3rd), e-10(D=5th). That's Root Position! You just mapped G Major across the entire 12-fret neck using only 3 tiny shapes.",
                    "Strum ONLY the top 3 strings cleanly—follow the amber Strum Zone arrow!",
                    IntermediateChordLibrary.triadGTopRoot
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: Climbing G Triads Up the Neck (3 → 7 → 10)",
                    "Climb all 3 inversions of G Major up and down the neck in time! Hear the same G chord rise like a melody.",
                    "Once comfortable, try playing G (fret 7) → C (fret 8) → D (fret 5–7) in ONE tiny zone!",
                    IntermediateChordLibrary.triadGTop1stInv,
                    chordLoop = listOf(IntermediateChordLibrary.triadGTop1stInv, IntermediateChordLibrary.triadGTop2ndInv, IntermediateChordLibrary.triadGTopRoot, IntermediateChordLibrary.triadGTop2ndInv),
                    strumPattern = StrumPattern.quarterDowns, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l29_q1", id, "Play G Triad (D-Shape • Fret 7)", "Play G–7, B–8, e–7 on the top 3 strings.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadGTop2ndInv, solutionSummary = "D-shape at frets 7–8–7! Root G sits on the B string (fret 8)."),
                QuizCard("l29_q2", id, "Play C Triad Near Fret 8", "Use the E-shape top triad at frets 9–8–8!", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadCTopAt8, solutionSummary = "G-9 (E), mini-barre B-8 (G) & e-8 (C=Root)."),
                QuizCard("l29_q3", id, "Play D Triad Near Fret 5–7", "Root position triad: G-7, B-7, e-5.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadDTopAt7, solutionSummary = "G-7 (D=Root), B-7 (F#=3rd), e-5 (A=5th)!")
            ),
            backingTrackConfig = BackingTrackConfig(74, 52, 108, "Warm Acoustic Pulse", 4, listOf("G(3)", "G(7)", "G(10)", "G(7)"))
        )
    }

    private fun lesson30(): Lesson {
        val id = "lesson_30_top3_minor_voice_leading"
        return Lesson(
            id = id, orderIndex = 30, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 10, unitTitle = "Compact Triads & Inversions",
            title = "Minor Triads & 3-Fret Voice Leading",
            subtitle = "Playing G → D → Em → C high on the neck without jumping around",
            dailyDrillGoal = "Play G → D → Em → C smoothly inside Frets 5–9 using compact top-3 triads.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("Em Triad", "Am Triad", "Voice Leading"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "Major → Minor Triad Morph (Drop the 3rd by 1 Fret!)",
                    "Take any Major triad, find its 3rd (toggle 'R-3-5' ON!), and drop that single note down 1 fret! Look at Em at Fret 7–9 (G-9, B-8, e-7) and Am at Fret 5 (super easy 1-finger mini-barre across G-5, B-5, e-5!).",
                    "Notice how tiny and effortless minor triads are compared to 6-string barres!",
                    IntermediateChordLibrary.triadEmTopAt7, IntermediateChordLibrary.triadAmTopAt5
                ),
                LessonSlide(
                    1, SlideType.CONCEPT, "What Is Voice Leading?",
                    "Voice leading means connecting chords using the SHORTEST finger movement possible—so the top notes flow like a smooth vocal melody instead of jumping wildly up and down the neck!",
                    "Watch the frets in the drill below: G (7–8) → D (5–7) → Em (7–9) → C (8–9). Your hand stays in ONE zone!",
                    IntermediateChordLibrary.triadGTop2ndInv
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: 1-Zone Voice Leading (G → D → Em → C)",
                    "Play the classic 4-chord progression entirely in Frets 5–9 using top-3 triads! Imagine jamming with a second guitarist playing open chords—zero frequency clash, pure studio sparkle!",
                    "Pluck ONLY the top 3 strings (G, B, e) cleanly!",
                    IntermediateChordLibrary.triadGTop2ndInv,
                    chordLoop = listOf(IntermediateChordLibrary.triadGTop2ndInv, IntermediateChordLibrary.triadDTopAt7, IntermediateChordLibrary.triadEmTopAt7, IntermediateChordLibrary.triadCTopAt8),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l30_q1", id, "Play Am Top-3 Triad (Fret 5)", "Easiest minor triad on guitar—just 1 finger!", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadAmTopAt5, solutionSummary = "Mini-barre Finger 1 across G-5 (C), B-5 (E), e-5 (A=Root)!"),
                QuizCard("l30_q2", id, "Play Em Top-3 Triad (Frets 7–9)", "Staircase shape: G-9, B-8, e-7.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadEmTopAt7, solutionSummary = "G-9 (E=Root), B-8 (G=b3), e-7 (B=5th)."),
                QuizCard("l30_q3", id, "Smooth Voice Leading: G (Fret 7) → C (Fret 8)", "Switch between G and C moving barely 1 fret!", QuizPromptType.TRANSITION, IntermediateChordLibrary.triadGTop2ndInv, IntermediateChordLibrary.triadCTopAt8, "B-8 stays anchored (G note is shared by both G and C chords!)")
            ),
            backingTrackConfig = BackingTrackConfig(78, 55, 114, "Steady Folk Groove", 4, listOf("G", "D", "Em", "C"))
        )
    }

    private fun lesson31(): Lesson {
        val id = "lesson_31_middle3_triads"
        return Lesson(
            id = id, orderIndex = 31, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 10, unitTitle = "Compact Triads & Inversions",
            title = "Middle-3-String Triads (D–G–B)",
            subtitle = "Warm, punchy rhythm voicings that sit cleanly in any band mix",
            dailyDrillGoal = "Play G → Em → C → D cleanly on the middle 3 strings (D, G, B) in Frets 3–7.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("D–G–B Triads"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CHORD_SHAPE, "Warm Band Tone: G Triad on D–G–B (Frets 5–4–3)",
                    "Move your triad world down one string set onto D–G–B! Look at G Major at Frets 5–4–3 (D-5=G, G-4=B, B-3=D)—it's literally the middle 3 strings of your Fret-3 G barre chord without needing a full barre!",
                    "Middle-3 triads sound warmer than top-3 triads and cleaner than muddy 6-string chords.",
                    IntermediateChordLibrary.triadGMidAt3
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "The Effortless Flat-Bar Triads: C (Fret 5) ↔ D (Fret 7)",
                    "Remember the ring-finger mini-barre from A-shape barres? Play JUST strings D–G–B flat at Fret 5 = C Major! Slide up 2 frets to Fret 7 = D Major! One finger gives you punchy funk/rock rhythm chords.",
                    "Mute strings 6, 5, and 1 lightly with surrounding fingers so only D–G–B ring.",
                    IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.triadDMidAt7
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Studio Rhythm Loop (G → Em → C → D on D–G–B)",
                    "Play a super tight, warm rhythm part right in the middle of the neck: G (5-4-3) → Em (5-4-5) → C (5-5-5) → D (7-7-7)!",
                    "Notice G → Em only moves ONE note on the B string (fret 3 → fret 5)!",
                    IntermediateChordLibrary.triadGMidAt3,
                    chordLoop = listOf(IntermediateChordLibrary.triadGMidAt3, IntermediateChordLibrary.triadEmMidAt4, IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.triadDMidAt7),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l31_q1", id, "Play G Mid-Triad (D–G–B)", "Diagonal shape at frets 5–4–3.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadGMidAt3, solutionSummary = "D-5 (G=R), G-4 (B=3), B-3 (D=5). Mute 6, 5, and 1."),
                QuizCard("l31_q2", id, "Play C & D Mid-Triads", "Flat 1-finger mini-barres on D–G–B at frets 5 and 7!", QuizPromptType.TRANSITION, IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.triadDMidAt7, "Fret 5 flat on D–G–B = C Major; Fret 7 flat = D Major."),
                QuizCard("l31_q3", id, "Smooth Switch: G → Em on D–G–B", "Hold D-5 and G-4 while B-3 hops to B-5.", QuizPromptType.TRANSITION, IntermediateChordLibrary.triadGMidAt3, IntermediateChordLibrary.triadEmMidAt4, "Only the B string moves (D → E), turning G Major into Em!")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 118, "Pop Acoustic Kit", 4, listOf("G", "Em", "C", "D"))
        )
    }

    // ==================== UNIT 11: CAGED NECK MAP & MOTION ====================

    private fun lesson32(): Lesson {
        val id = "lesson_32_caged_neck_map"
        return Lesson(
            id = id, orderIndex = 32, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 11, unitTitle = "CAGED Neck Map & Motion",
            title = "CAGED as a Connected Fretboard Map",
            subtitle = "Linking your open chords & triads into 5 overlapping zones (C→A→G→E→D)",
            dailyDrillGoal = "Locate C Major across all 5 CAGED zones from Fret 1 to Fret 12 without hesitating.",
            estimatedMinutes = 12,
            chordsIntroduced = listOf("C", "A", "G", "E", "D Shapes"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "CAGED Is a Map—Not 5 Painful Barre Chords!",
                    "You ALREADY know all 5 shapes of CAGED—they're just open C, A, G, E, and D linked head-to-tail up the neck! The top fret of one shape overlaps the bottom fret of the next in exact spelling order: C → A → G → E → D.",
                    "Never force a painful 6-string G-shape barre—grab its triad core instead!",
                    ChordLibrary.cMajorStandard
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Overlapping Link: A-Shape C (Fret 3–5) → G-Shape C (Fret 5–8)",
                    "Play C Major as an A-shape barre at Fret 3 (your Ring finger barres Fret 5 on D–G–B). Now put your Index finger on that EXACT same Fret 5 bar and add Low E-8 (C) & A-7 (E)—boom, you stepped straight into the G-shape zone!",
                    "Every single CAGED neighbor shares a common fret boundary!",
                    IntermediateChordLibrary.cMajorABarre, IntermediateChordLibrary.cagedC_GShape
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Upper Neck Link: E-Shape C (Fret 8) → D-Shape C (Fret 10–12)",
                    "From G-shape (Low E-8 = C), drop Index onto Fret 8 for your familiar E-shape C barre! Then step to D-10 (C) for the bright D-shape C triad up at Frets 10–13. You just mapped ALL 12 frets!",
                    "Toggle '12 Frets' ON to see where each zone lives on the full neck.",
                    IntermediateChordLibrary.cagedC_EShape, IntermediateChordLibrary.cagedC_DShape
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: 5-Position CAGED Tour of C Major",
                    "Climb all 5 CAGED zones of C Major smoothly from Nut to Fret 12: C (Open) → A (Fret 3) → G-Core (Fret 5) → E (Fret 8) → D (Fret 10)!",
                    "Repeat the exact same spelling starting on G (G → E → D → C → A) next!",
                    ChordLibrary.cMajorStandard,
                    chordLoop = listOf(ChordLibrary.cMajorStandard, IntermediateChordLibrary.cMajorABarre, IntermediateChordLibrary.cagedC_GShape, IntermediateChordLibrary.cagedC_EShape),
                    strumPattern = StrumPattern.quarterDowns, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l32_q1", id, "What CAGED shape comes right after A-shape?", "Spell C–A–G–E–D up the neck!", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.cagedC_GShape, solutionSummary = "G-shape comes right after A-shape, sharing the exact same middle-3 fret bar!"),
                QuizCard("l32_q2", id, "Play C Major (E-Shape • Fret 8)", "Find C on string 6 (fret 8) and play the E-shape barre.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.cagedC_EShape, solutionSummary = "Barre fret 8; 3 on A-10, 4 on D-10, 2 on G-9."),
                QuizCard("l32_q3", id, "Play C Major (D-Shape • Fret 10–13)", "Root C on D-10, bright D-triangle on frets 12–13–12.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.cagedC_DShape, solutionSummary = "D-10 (C=R), G-12 (G=5), B-13 (C=R), e-12 (E=3).")
            ),
            backingTrackConfig = BackingTrackConfig(72, 50, 105, "Warm Acoustic Pulse", 4, listOf("C(C)", "C(A)", "C(G)", "C(E)"))
        )
    }

    private fun lesson33(): Lesson {
        val id = "lesson_33_slash_chords"
        return Lesson(
            id = id, orderIndex = 33, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 11, unitTitle = "CAGED Neck Map & Motion",
            title = "Slash Chords & Walking Basslines",
            subtitle = "Piano-like descending basslines using G/B, D/F#, and C/G",
            dailyDrillGoal = "Play C → G/B → Am → G and G → D/F# → Em → C hearing the smooth bassline walk.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("G/B", "D/F#", "C/G"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Decoding Slash Chords in 5 Seconds",
                    "A slash chord like 'G/B' simply means: play a G chord on top, with a B note as your LOWEST bass note (Chord / Bass). Songwriters use them so the bass note walks step-by-step down a scale instead of jumping!",
                    "Listen to the bassline in C → G/B → Am: C (A-3) → B (A-2) → A (open A)!",
                    IntermediateChordLibrary.gOverB
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Bass Walk #1: C → G/B → Am",
                    "Play C (bass on A-3). For G/B, drop Finger 1 onto A-2 (B) and Ring/Pinky on B-3 & e-3 (mute string 6!). Then lift to open A for Am. Instant songwriter magic!",
                    "Also try C/G (put Ring on Low E-3, Pinky on A-3) for a massive acoustic C chord!",
                    ChordLibrary.cMajorStandard, IntermediateChordLibrary.gOverB
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Bass Walk #2: G → D/F# → Em",
                    "Start on G (Low E-3 = G). For D/F#, play D on top and grab Low E-2 (F#) with Finger 1 (or thumb wrap!), muting string 5. Then release to open Low E for Em! Bass walks G → F# → E!",
                    "Heard in hundreds of classic rock & folk ballads.",
                    ChordLibrary.gMajorFourFingerAnchor, IntermediateChordLibrary.dOverFSharp
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: Songwriter Walk-Down (C → G/B → Am → C/G)",
                    "Listen closely to the smooth bassline descending through your guitar on Beat 1 of each bar!",
                    "Accent the lowest active string slightly on Beat 1 so the bassline sings.",
                    ChordLibrary.cMajorStandard,
                    chordLoop = listOf(ChordLibrary.cMajorStandard, IntermediateChordLibrary.gOverB, ChordLibrary.amStandard, IntermediateChordLibrary.cOverG),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l33_q1", id, "What does 'G/B' mean?", "Which letter is the chord and which is the bass note?", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.gOverB, solutionSummary = "G Major chord on top with B (string 5, fret 2) as the lowest bass note!"),
                QuizCard("l33_q2", id, "Play D/F#", "Play D Major on top with F# on string 6, fret 2.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.dOverFSharp, solutionSummary = "Finger 1 on Low E-2 (F#), mute string 5, open D, 2 on G-2, 4 on B-3, 3 on e-2."),
                QuizCard("l33_q3", id, "Bass Walk Switch: C → G/B", "Walk the 5th-string bass smoothly from fret 3 down to fret 2.", QuizPromptType.TRANSITION, ChordLibrary.cMajorStandard, IntermediateChordLibrary.gOverB, "C (A-3) steps seamlessly down 1 fret to G/B (A-2) on the way to open Am!")
            ),
            backingTrackConfig = BackingTrackConfig(76, 54, 110, "Steady Folk Groove", 4, listOf("C", "G/B", "Am", "C/G"))
        )
    }

    private fun lesson34(): Lesson {
        val id = "lesson_34_triad_embellishments"
        return Lesson(
            id = id, orderIndex = 34, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 11, unitTitle = "CAGED Neck Map & Motion",
            title = "Triad Embellishments & Soul Fills",
            subtitle = "Hendrix / R&B double-stop hammer-ons that bring rhythm playing to life",
            dailyDrillGoal = "Decorate your Fret-5 C Mid-Triad and Fret-7 D Mid-Triad with smooth Ring-finger hammer-ons.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("C6/9 Fill", "Double-Stops"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "The Iconic Soul / Hendrix Chord Fill (Fret 5 C Triad)",
                    "Hold your 1-finger C Mid-Triad flat across D–G–B at Fret 5. Because Fingers 2, 3, and 4 are completely FREE, hammer Ring Finger 3 onto D-7 (A = sweet 6th!) and release back to Fret 5! Instant R&B, soul, and classic rock sparkle.",
                    "This is why compact triads beat 6-string barres—your free fingers become a melody machine!",
                    IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.soulCEmbellish
                ),
                LessonSlide(
                    1, SlideType.CONCEPT, "Blending Chords & Melody in Rhythm Playing",
                    "Try the exact same trick on open chords too: hammer Finger 2 onto D-2 inside C Major, or lift/drop Finger 2 on Dsus2 ↔ D ↔ Dsus4. Little 1-note hammer-ons turn simple rhythm bars into signature hooks.",
                    "Keep your Groove timing rock-steady—embellishments should decorate the beat, never rush it!",
                    IntermediateChordLibrary.soulCEmbellish
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Soul Triad Groove (G → C → C6/9 Fill → D)",
                    "Groove on your middle-3 triads and add that juicy Fret-7 Ring-finger hammer-on during bar 3!",
                    "Listen to how cleanly the D–G–B strings pop over the Pop Acoustic Kit.",
                    IntermediateChordLibrary.triadGMidAt3,
                    chordLoop = listOf(IntermediateChordLibrary.triadGMidAt3, IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.soulCEmbellish, IntermediateChordLibrary.triadDMidAt7),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l34_q1", id, "Play the Soul C Triad Hammer Fill", "Hold C flat on fret 5 (D–G–B) and hammer Finger 3 to D-7.", QuizPromptType.TRANSITION, IntermediateChordLibrary.triadCMidAt5, IntermediateChordLibrary.soulCEmbellish, "Index anchors fret 5 while Finger 3 hammers D-7 for that classic soul 6th!"),
                QuizCard("l34_q2", id, "Why do triads unlock chord embellishments?", "Compare free fingers on a 6-string barre vs. a 3-string triad.", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.soulCEmbellish, solutionSummary = "Compact 3-string triads leave 2–3 fingers completely free for hammer-ons, pull-offs, and double-stops!")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 118, "Pop Acoustic Kit", 4, listOf("G", "C", "C6/9", "D"))
        )
    }

    // ==================== UNIT 12: EXPRESSIVE HARMONY & CAPSTONE ====================

    private fun lesson35(): Lesson {
        val id = "lesson_35_secondary_borrowed"
        return Lesson(
            id = id, orderIndex = 35, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 12, unitTitle = "Expressive Harmony & Capstone",
            title = "Secondary Dominants & Borrowed Chords",
            subtitle = "The magic behind 'outside' chords like E7 → Am and bittersweet Fm → C",
            dailyDrillGoal = "Play C → E7 → Am → Fm and hear both the secondary dominant pull and minor-iv nostalgia.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("V/vi (E7)", "iv (Fm)", "bVII"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "Magic Trick #1: Secondary Dominant (E7 → Am in Key of C)",
                    "In the Key of C, the normal iii chord is Em. Watch what happens when you flip Em into bright, tense E7 instead—it acts as a temporary 'V7 of Am' (written V/vi) and catapults you dramatically into A Minor! Tap 'Demo A→B' to hear the Beatles/Radiohead magic!",
                    "Rule: Want to spotlight ANY chord? Play the Dominant 7th a 5th above it right before!",
                    IntermediateChordLibrary.e7Open.copy(nashvilleNumber = "V/vi (Outside Pull!)"),
                    ChordLibrary.amStandard.copy(nashvilleNumber = "vi (Target)")
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Magic Trick #2: The Bittersweet Minor-Four (F → Fm → C)",
                    "In Key of C, the IV chord is happy F Major. Borrow F Minor (iv) from the parallel minor key right before returning to C Major! That single falling half-step (A → Ab → G) creates one of the most nostalgic, spine-tingling resolutions in all of music.",
                    "Try the same trick in Key of G: C → Cm → G! And try F Major → G (borrowed bVII rock lift!).",
                    IntermediateChordLibrary.fMinorBarre.copy(nashvilleNumber = "iv (Borrowed Nostalgia)"),
                    ChordLibrary.cMajorStandard.copy(nashvilleNumber = "I (Home)")
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Cinema Chord Progression (C → E7 → Am → Fm)",
                    "Play this breathtaking progression featuring BOTH a Secondary Dominant (E7) AND a Borrowed Minor-Four (Fm)!",
                    "Listen to how Fm melts straight back into C Major when the loop restarts!",
                    ChordLibrary.cMajorStandard.copy(nashvilleNumber = "I"),
                    chordLoop = listOf(
                        ChordLibrary.cMajorStandard.copy(nashvilleNumber = "I"),
                        IntermediateChordLibrary.e7Open.copy(nashvilleNumber = "V/vi"),
                        ChordLibrary.amStandard.copy(nashvilleNumber = "vi"),
                        IntermediateChordLibrary.fMinorBarre.copy(nashvilleNumber = "iv")
                    ),
                    strumPattern = StrumPattern.folkGroove, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l35_q1", id, "In Key of C, which chord does E7 pull strongly into?", "Think: E7 is V/vi (the dominant of the 6th chord).", QuizPromptType.TRANSITION, IntermediateChordLibrary.e7Open, ChordLibrary.amStandard, "E7 pulls strongly into A Minor (Am) because E is the V of A!"),
                QuizCard("l35_q2", id, "Play the Bittersweet Minor-Four: Fm → C", "Flip F Major to F Minor (lift Finger 2) before resolving to C!", QuizPromptType.TRANSITION, IntermediateChordLibrary.fMinorBarre, ChordLibrary.cMajorStandard, "Fm (iv) creates a nostalgic chromatic pull (A → Ab → G) straight home to C!"),
                QuizCard("l35_q3", id, "Spot the Borrowed Minor-Four in Key of G", "In Key of G (IV = C), which borrowed chord gives that nostalgic pull back to G?", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.cMinorBarre, ChordLibrary.gMajorStandard, "C Minor (Cm, the iv chord) resolves nostalgically back home to G Major!")
            ),
            backingTrackConfig = BackingTrackConfig(72, 50, 104, "Warm Acoustic Pulse", 4, listOf("C", "E7", "Am", "Fm"))
        )
    }

    private fun lesson36(): Lesson {
        val id = "lesson_36_intermediate_capstone"
        return Lesson(
            id = id, orderIndex = 36, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 12, unitTitle = "Expressive Harmony & Capstone",
            title = "Intermediate Mastery Capstone",
            subtitle = "Combining open, slash, triad & expressive harmony across the entire neck",
            dailyDrillGoal = "Play the 4-bar Intermediate Capstone smoothly in time, then test all 4 stages in the Final Quiz.",
            estimatedMinutes = 15,
            chordsIntroduced = listOf("Full Neck Mastery"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "You Made It: From First Em to Full Fretboard Fluency!",
                    "Across 36 lessons, you mastered all 8 open chords, pendulum rhythm, strings 6 & 5 landmarks, power chords, E & A barres, R–3–5 anatomy, Nashville numbers, Capo math, 7th chords, top & middle triads, CAGED, slash bass walks, and borrowed harmony!",
                    "You now have every tool needed to learn songs by ear, jam with a band, and write your own progressions.",
                    IntermediateChordLibrary.triadGTop2ndInv
                ),
                LessonSlide(
                    1, SlideType.PRACTICE_DRILL, "Final Capstone Jam: G → D/F# → Em7 → Cmaj7 (Then Try High Triads!)",
                    "Start with this lush full-range progression combining a walking slash bass (D/F#) and 7th textures (Em7, Cmaj7)—then challenge yourself to play a second chorus up at Frets 5–9 using your compact Triads!",
                    "Congratulations—pass the Final Capstone Quiz to earn 36/36 FretFlow Mastery!",
                    ChordLibrary.gMajorFourFingerAnchor,
                    chordLoop = listOf(ChordLibrary.gMajorFourFingerAnchor, IntermediateChordLibrary.dOverFSharp, IntermediateChordLibrary.eMin7Open, IntermediateChordLibrary.cMaj7Open),
                    strumPattern = StrumPattern.popStrum, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l36_q1", id, "Capstone Check #1: D/F# Bass Walk", "Play G → D/F# smoothly.", QuizPromptType.TRANSITION, ChordLibrary.gMajorFourFingerAnchor, IntermediateChordLibrary.dOverFSharp, "Low E walks cleanly from fret 3 (G) to fret 2 (F#) on the way to Em!"),
                QuizCard("l36_q2", id, "Capstone Check #2: High Neck G Triad", "Play G Major on the top 3 strings at Fret 7–8.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.triadGTop2ndInv, solutionSummary = "D-shape triad on G-7, B-8 (Root), e-7."),
                QuizCard("l36_q3", id, "Capstone Check #3: Secondary Dominant", "Play E7 → Am (V/vi → vi in Key of C).", QuizPromptType.TRANSITION, IntermediateChordLibrary.e7Open, ChordLibrary.amStandard, "E7 pulls magnetically into A Minor!"),
                QuizCard("l36_q4", id, "Capstone Check #4: CAGED Spelling", "Name the 5 overlapping fretboard zones in order up the neck.", QuizPromptType.NOTE_RECALL, IntermediateChordLibrary.cagedC_EShape, solutionSummary = "C → A → G → E → D! Every chord repeats through all 5 zones up to fret 12.")
            ),
            backingTrackConfig = BackingTrackConfig(80, 56, 118, "Pop Acoustic Kit", 4, listOf("G", "D/F#", "Em7", "Cmaj7"))
        )
    }
}
