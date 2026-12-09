package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.BackingTrackConfig
import com.fretflow.guitar.data.model.Lesson
import com.fretflow.guitar.data.model.LessonSlide
import com.fretflow.guitar.data.model.QuizCard
import com.fretflow.guitar.data.model.QuizPromptType
import com.fretflow.guitar.data.model.SlideType
import com.fretflow.guitar.ui.components.StrumPattern

/**
 * Stage 3: Practical Harmony & 7th Chords (Lessons 22–28, Units 8–9)
 * Goal: Understand Root-3rd-5th chord construction, transpose progressions
 * using the Nashville Number System + Capo, navigate Minor Keys, and color chords with 7ths.
 */
object Stage3Curriculum {

    private const val STAGE_NUM = 3
    private const val STAGE_TITLE = "Harmony, Keys & 7th Chords"

    val lessons: List<Lesson> = listOf(
        lesson22(), lesson23(), lesson24(), lesson25(),
        lesson26(), lesson27(), lesson28()
    )

    // ==================== UNIT 8: CHORD ANATOMY & NUMBER SYSTEM ====================

    private fun lesson22(): Lesson {
        val id = "lesson_22_chord_anatomy"
        return Lesson(
            id = id, orderIndex = 22, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 8, unitTitle = "Chord Anatomy & The Number System",
            title = "Chord Anatomy (Root – 3rd – 5th)",
            subtitle = "Why moving one single note by 1 fret turns Major into Minor",
            dailyDrillGoal = "Flip E↔Em, A↔Am, and D↔Dm while naming the single string that holds the 3rd.",
            estimatedMinutes = 9,
            chordsIntroduced = listOf("R–3–5", "R–b3–5"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Every Basic Chord Uses Only 3 Notes!",
                    "Even a huge 6-string guitar chord only contains 3 unique notes repeated across octaves: the Root (R, names the chord), the 3rd (decides happy Major vs. sad Minor), and the 5th (adds power and stability). Tap '1-2-3' on the fretboard to switch to 'R-3-5' Interval View!",
                    "Seeing R–3–5 turns random dot patterns into instant musical X-ray vision.",
                    ChordLibrary.eMajorStandard
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Spot the 3rd: E Major → E Minor",
                    "Turn 'R-3-5' ON! Look at string 3 (G string): on E Major, Finger 1 plays G# (the Major 3rd). Lift Finger 1 to open G (down 1 fret = b3) and E Major immediately becomes E Minor!",
                    "Major = R – 3 – 5.  Minor = R – b3 – 5. Always just 1 fret on the 3rd!",
                    ChordLibrary.eMajorStandard, ChordLibrary.emStandard
                ),
                LessonSlide(
                    2, SlideType.TRANSITION, "Same Rule Everywhere: D Major → D Minor",
                    "Look at string 1 on D Major (F# on fret 2 = Major 3rd). Drop it 1 fret to F (fret 1 = b3) and you get D Minor! The exact same 1-fret rule works on every barre chord and triad too.",
                    "Now you never have to guess why lifting Finger 2 turned an E-shape barre minor!",
                    ChordLibrary.dMajorStandard, ChordLibrary.dMinorStandard
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: Major ↔ Minor Flip (E → Em → A → Am)",
                    "Listen carefully as you flip each Major chord into its Minor twin on the groove!",
                    "Notice the 3rd sits on G-1 for E/Em and on B-2/B-1 for A/Am.",
                    ChordLibrary.eMajorStandard,
                    chordLoop = listOf(ChordLibrary.eMajorStandard, ChordLibrary.emStandard, ChordLibrary.aMajorStandard, ChordLibrary.amStandard),
                    strumPattern = StrumPattern.quarterDowns, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l22_q1", id, "Which interval decides Major vs. Minor?", "Think about the 3 notes inside a triad: R, 3, 5.", QuizPromptType.NOTE_RECALL, ChordLibrary.eMajorStandard, ChordLibrary.emStandard, "The 3rd! Lowering the Major 3rd by 1 fret creates the Minor 3rd (b3)."),
                QuizCard("l22_q2", id, "Find the 3rd in Open A Major", "Which string drops down 1 fret to turn A into Am?", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, ChordLibrary.amStandard, "String 2 (B string): C# (fret 2) drops 1 fret to C (fret 1)."),
                QuizCard("l22_q3", id, "Find the 3rd in Open D Major", "Which string drops 1 fret to turn D into Dm?", QuizPromptType.TRANSITION, ChordLibrary.dMajorStandard, ChordLibrary.dMinorStandard, "String 1 (High e): F# (fret 2) drops 1 fret to F (fret 1).")
            ),
            backingTrackConfig = BackingTrackConfig(72, 52, 108, "Warm Acoustic Pulse", 4, listOf("E", "Em", "A", "Am"))
        )
    }

    private fun lesson23(): Lesson {
        val id = "lesson_23_nashville_numbers"
        return Lesson(
            id = id, orderIndex = 23, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 8, unitTitle = "Chord Anatomy & The Number System",
            title = "Diatonic Major Keys (I–ii–iii–IV–V–vi)",
            subtitle = "The Nashville Number System: why 1–5–6m–4 works in every key",
            dailyDrillGoal = "Play I–V–vi–IV in both Key of G (G–D–Em–C) and Key of C (C–G–Am–F) hearing the same motion.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("I", "IV", "V", "vi", "ii", "iii"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Every Major Key Has the Exact Same 6-Chord Family",
                    "Build a chord on each note of any Major scale and you ALWAYS get the same pattern: 1 Major (I), 2 minor (ii), 3 minor (iii), 4 Major (IV), 5 Major (V), 6 minor (vi). That's why C–G–Am–F and G–D–Em–C feel identical emotionally—both are 1 – 5 – 6m – 4!",
                    "Big 3 Major chords = I, IV, V.  Big 3 Minor chords = ii, iii, vi.",
                    ChordLibrary.gMajorStandard.copy(nashvilleNumber = "I (1 in Key of G)")
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Same Blueprint, Two Keys: Key of G vs. Key of C",
                    "In Key of G: I=G, IV=C, V=D, vi=Em.  In Key of C: I=C, IV=F, V=G, vi=Am.  Notice how G is the I chord in Key of G, yet becomes the V (tension) chord in Key of C!",
                    "Pro session players read numbers (1–5–6m–4) so they can switch keys in 2 seconds.",
                    ChordLibrary.gMajorStandard.copy(nashvilleNumber = "I in G  /  V in C"),
                    ChordLibrary.cMajorStandard.copy(nashvilleNumber = "IV in G  /  I in C")
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: 1–5–6m–4 in Key of G (G → D → Em → C)",
                    "As you play each chord, say its Nashville number out loud: 'One (G) → Five (D) → Six-minor (Em) → Four (C)'!",
                    "Notice the 'Function' badge right on the fretboard header!",
                    ChordLibrary.gMajorStandard.copy(nashvilleNumber = "I (1)"),
                    chordLoop = listOf(
                        ChordLibrary.gMajorStandard.copy(nashvilleNumber = "I (1)"),
                        ChordLibrary.dMajorStandard.copy(nashvilleNumber = "V (5)"),
                        ChordLibrary.emStandard.copy(nashvilleNumber = "vi (6m)"),
                        ChordLibrary.cMajorStandard.copy(nashvilleNumber = "IV (4)")
                    ),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l23_q1", id, "What is the IV (4) chord in the Key of G?", "Count 4 letters up from G: G–A–B–C!", QuizPromptType.NOTE_RECALL, ChordLibrary.cMajorStandard.copy(nashvilleNumber = "IV in Key of G"), solutionSummary = "C Major is the IV chord in the Key of G (I=G, IV=C, V=D)."),
                QuizCard("l23_q2", id, "What is the vi (6m) chord in the Key of C?", "Count 6 up from C: C–D–E–F–G–A!", QuizPromptType.NOTE_RECALL, ChordLibrary.amStandard.copy(nashvilleNumber = "vi in Key of C"), solutionSummary = "A Minor (Am) is the vi chord in C Major."),
                QuizCard("l23_q3", id, "Which 3 chords are ALWAYS Major in any major key?", "Check the Roman numeral capitals: I, ii, iii, IV, V, vi.", QuizPromptType.NOTE_RECALL, ChordLibrary.dMajorStandard.copy(nashvilleNumber = "I – IV – V"), solutionSummary = "I (1), IV (4), and V (5) are always Major; ii, iii, and vi are Minor!")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 120, "Pop Acoustic Kit", 4, listOf("G", "D", "Em", "C"))
        )
    }

    private fun lesson24(): Lesson {
        val id = "lesson_24_transposing_capo"
        return Lesson(
            id = id, orderIndex = 24, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 8, unitTitle = "Chord Anatomy & The Number System",
            title = "Instant Transposition & Capo Mastery",
            subtitle = "Playing any song in any key using open chord families + a Capo",
            dailyDrillGoal = "Transpose 1–5–6m–4 across Key of D (D–A–Bm–G) and learn the Capo fret shortcut.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("Key of D", "Key of A", "Capo Math"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "How a Capo Works Like a Movable Nut",
                    "Every fret you move a capo up raises the key by 1 half-step! Play easy Key-of-G shapes (G–D–Em–C) with a Capo on Fret 2 → you're actually sounding in the Key of A (A–E–F#m–D)! Capo on Fret 4 → Key of B!",
                    "Just count up the alphabet from your shape's Home chord using 'B-C' and 'E-F' = 1 fret!",
                    ChordLibrary.gMajorStandard.copy(nashvilleNumber = "Capo 2 + G Shape = Key of A")
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Transposing Without a Capo: Key of D (I–V–vi–IV)",
                    "Want to play 1–5–6m–4 in the Key of D with NO capo? Plug in D's family: I=D, V=A, vi=Bm, IV=G! Notice how your Bm barre from Stage 2 unlocks real songs in D!",
                    "Five guitar-friendly keys cover 90% of songs: G, C, D, A, and E.",
                    ChordLibrary.dMajorStandard.copy(nashvilleNumber = "I in D"),
                    IntermediateChordLibrary.bMinorBarre.copy(nashvilleNumber = "vi in D")
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Transposed 1–5–6m–4 in Key of D",
                    "Play D (I) → A (V) → Bm (vi) → G (IV) and notice it has the EXACT same emotional lift as G–D–Em–C!",
                    "Got a real capo nearby? Clip it on Fret 2 and play G–D–Em–C to hear Key of A!",
                    ChordLibrary.dMajorStandard.copy(nashvilleNumber = "I (1)"),
                    chordLoop = listOf(
                        ChordLibrary.dMajorStandard.copy(nashvilleNumber = "I (1)"),
                        ChordLibrary.aMajorStandard.copy(nashvilleNumber = "V (5)"),
                        IntermediateChordLibrary.bMinorBarre.copy(nashvilleNumber = "vi (6m)"),
                        ChordLibrary.gMajorStandard.copy(nashvilleNumber = "IV (4)")
                    ),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l24_q1", id, "Capo Math: G Shapes on Capo Fret 2", "What actual key are you sounding in?", QuizPromptType.NOTE_RECALL, ChordLibrary.aMajorStandard, solutionSummary = "G + 2 frets (G → G# → A) = Key of A Major!"),
                QuizCard("l24_q2", id, "Capo Math: C Shapes on Capo Fret 2", "What key does C–G–Am–F sound in with Capo 2?", QuizPromptType.NOTE_RECALL, ChordLibrary.dMajorStandard, solutionSummary = "C + 2 frets (C → C# → D) = Key of D Major!"),
                QuizCard("l24_q3", id, "Transpose I–IV–V into Key of A", "Name and play the 1, 4, and 5 chords in Key of A.", QuizPromptType.TRANSITION, ChordLibrary.aMajorStandard, ChordLibrary.eMajorStandard, "I = A, IV = D, V = E!")
            ),
            backingTrackConfig = BackingTrackConfig(84, 60, 120, "Pop Acoustic Kit", 4, listOf("D", "A", "Bm", "G"))
        )
    }

    private fun lesson25(): Lesson {
        val id = "lesson_25_minor_keys"
        return Lesson(
            id = id, orderIndex = 25, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 8, unitTitle = "Chord Anatomy & The Number System",
            title = "Minor Keys & Relative Major / Minor",
            subtitle = "Using the same chords to make dark, epic Minor-key progressions",
            dailyDrillGoal = "Play Am → F → C → G (i–VI–III–VII) and hear Am feel like 'Home'.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("i–VI–III–VII", "i–iv–V"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Relative Minor: Same Chords, New Home!",
                    "Every Major key has a twin 'Relative Minor' (its 6th chord!): C Major ↔ A Minor, and G Major ↔ E Minor. They share the EXACT same 6 chords—you simply treat the minor chord (Am or Em) as Home (i)!",
                    "C–G–Am–F feels uplifting (Major). Start on Am (Am–F–C–G) and it suddenly feels cinematic and epic!",
                    ChordLibrary.amStandard.copy(nashvilleNumber = "i (Home in A Minor)")
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "The Classic Minor Pull: Dm → E7 → Am (iv → V7 → i)",
                    "In A Minor, the natural v chord is Em—but swapping Em for bright, tense E Major (or E7) creates a huge dramatic pull straight home into Am! Listen via 'Demo A→B'.",
                    "This minor 'V7 → i' turnaround powers rock, flamenco, pop, and metal alike.",
                    IntermediateChordLibrary.e7Open.copy(nashvilleNumber = "V7 in Am"),
                    ChordLibrary.amStandard.copy(nashvilleNumber = "i (Home)")
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Epic Minor Loop (Am → F → C → G)",
                    "Play the classic i – VI – III – VII progression in A Minor (use Mini-F or Full F Barre)! Hear how Am anchors the whole groove.",
                    "Next time try Em → C → G → D—the exact same i–VI–III–VII in E Minor!",
                    ChordLibrary.amStandard.copy(nashvilleNumber = "i"),
                    chordLoop = listOf(
                        ChordLibrary.amStandard.copy(nashvilleNumber = "i"),
                        IntermediateChordLibrary.fMiniBarre.copy(nashvilleNumber = "VI"),
                        ChordLibrary.cMajorStandard.copy(nashvilleNumber = "III"),
                        ChordLibrary.gMajorStandard.copy(nashvilleNumber = "VII")
                    ),
                    strumPattern = StrumPattern.popStrum, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l25_q1", id, "What is the Relative Minor of G Major?", "Find the vi (6th) chord in Key of G.", QuizPromptType.NOTE_RECALL, ChordLibrary.emStandard.copy(nashvilleNumber = "Relative Minor of G"), solutionSummary = "E Minor (Em) shares every single chord with G Major!"),
                QuizCard("l25_q2", id, "Dramatic Minor Turnaround: E7 → Am", "Play E7 pulling cleanly back home into Am.", QuizPromptType.TRANSITION, IntermediateChordLibrary.e7Open, ChordLibrary.amStandard, "E7 creates powerful tension that resolves straight into A Minor."),
                QuizCard("l25_q3", id, "Minor Progression Recall", "Play i–VI–III–VII in A Minor.", QuizPromptType.EAR_CHECK, ChordLibrary.amStandard, IntermediateChordLibrary.fMiniBarre, "Am (i) → F (VI) → C (III) → G (VII)!")
            ),
            backingTrackConfig = BackingTrackConfig(82, 58, 120, "Pop Acoustic Kit", 4, listOf("Am", "F", "C", "G"))
        )
    }

    // ==================== UNIT 9: SEVENTH CHORDS & SOULFUL COLOR ====================

    private fun lesson26(): Lesson {
        val id = "lesson_26_dominant_sevenths"
        return Lesson(
            id = id, orderIndex = 26, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 9, unitTitle = "Seventh Chords & Soulful Color",
            title = "Dominant 7ths & Blues Pull (V7 → I)",
            subtitle = "Adding the bluesy flat-7 (b7) for instant blues, rock & strong turnarounds",
            dailyDrillGoal = "Play a bluesy A7 → D7 → E7 → A7 turnaround hearing the spicy b7 tension.",
            estimatedMinutes = 11,
            chordsIntroduced = listOf("E7", "A7", "D7", "G7", "B7"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "What Makes a Dominant 7th Sound Bluesy?",
                    "Add one extra note—the flat-7 (b7)—on top of a Major triad (R–3–5–b7) and you get a Dominant 7th! It sounds gritty, energetic, and pulls like a magnet back to the I chord. Best part: most open 7ths are EASIER to play than regular chords!",
                    "Tap '1-2-3' → 'R-3-5' to spot the b7 note!",
                    IntermediateChordLibrary.a7Open
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Effortless 2-Finger Blues: E7 ↔ A7",
                    "E7: just lift Finger 3 off E Major (only 2 fingers!). A7: just lift Finger 2 off A Major (only 2 fingers!). Pair them with D7 (inverted triangle on fret 1–2) and you have an entire Blues toolkit!",
                    "Also check out open G7 (3-2-0-0-0-1) and B7 (X-2-1-2-0-2) in the flashcards!",
                    IntermediateChordLibrary.e7Open, IntermediateChordLibrary.a7Open
                ),
                LessonSlide(
                    2, SlideType.CHORD_SHAPE, "Open D7 & B7 — Classic Folk / Blues Flavors",
                    "D7 flips the D triangle backward: Finger 1 on B-1 (the b7 = C!), Finger 2 on G-2, Finger 3 on High e-2. Strum top 4 strings and hear how strongly D7 pulls into G Major!",
                    "Use D7 right before G at the end of a chorus for a classic lift.",
                    IntermediateChordLibrary.d7Open, strumPattern = StrumPattern.folkGroove
                ),
                LessonSlide(
                    3, SlideType.PRACTICE_DRILL, "Daily Drill: 12-Bar Blues Groove (A7 → D7 → A7 → E7)",
                    "Jam a crunchy blues turnaround using A7, D7, and E7! Feel how every dominant 7th gives that unmistakable blues swagger.",
                    "Try B7 as the V7 chord in Key of E (E7 → A7 → B7 → E7) next!",
                    IntermediateChordLibrary.a7Open,
                    chordLoop = listOf(IntermediateChordLibrary.a7Open, IntermediateChordLibrary.d7Open, IntermediateChordLibrary.a7Open, IntermediateChordLibrary.e7Open),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l26_q1", id, "Play Open A7", "Only 2 fingers! Leave the open G string (b7) ringing.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.a7Open, solutionSummary = "Mute 6; Finger 2 on D-2, Finger 3 on B-2, open G string provides the b7!"),
                QuizCard("l26_q2", id, "Play Open D7", "Inverted D triangle with Finger 1 on B-1.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.d7Open, solutionSummary = "Mute 6 & 5; Finger 2 on G-2, Finger 1 on B-1 (b7), Finger 3 on e-2."),
                QuizCard("l26_q3", id, "Play Open G7 → C Resolution", "Hear G7's F note (e-1) pull straight into C Major!", QuizPromptType.TRANSITION, IntermediateChordLibrary.g7Open, ChordLibrary.cMajorStandard, "G7 (3-2-0-0-0-1) resolves with classic magnetism into C Major."),
                QuizCard("l26_q4", id, "Play Open B7", "Classic V7 chord in the Key of E.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.b7Open, solutionSummary = "Mute 6; 2 on A-2, 1 on D-1, 3 on G-2, open B, 4 on e-2.")
            ),
            backingTrackConfig = BackingTrackConfig(86, 60, 124, "Steady Folk Groove", 4, listOf("A7", "D7", "A7", "E7"))
        )
    }

    private fun lesson27(): Lesson {
        val id = "lesson_27_maj7_min7"
        return Lesson(
            id = id, orderIndex = 27, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 9, unitTitle = "Seventh Chords & Soulful Color",
            title = "Major 7th & Minor 7th Textures",
            subtitle = "Lush indie, R&B, and ballad colors by lifting just one finger",
            dailyDrillGoal = "Play a dreamy Cmaj7 → Am7 → Dm7 → G7 progression with silky tone.",
            estimatedMinutes = 10,
            chordsIntroduced = listOf("Cmaj7", "Gmaj7", "Am7", "Em7", "Dm7"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.TRANSITION, "Dreamy Upgrade: C → Cmaj7 (Lift Finger 1!)",
                    "Hold C Major and simply lift Finger 1 off B-1 so the open B string rings! That B note is the Major 7th of C—turning plain C into warm, nostalgic Cmaj7 with ZERO extra effort.",
                    "Compare: Dominant 7th (b7) = bluesy tension.  Major 7th (7) = dreamy, sunset calm.",
                    ChordLibrary.cMajorStandard, IntermediateChordLibrary.cMaj7Open
                ),
                LessonSlide(
                    1, SlideType.TRANSITION, "Soulful Minor Upgrades: Am7 & Em7",
                    "From Am, lift Finger 3 off G-2 to reveal open G (b7) → lush Am7! From Em, lift Finger 3 off D-2 (only ONE finger left on A-2!) → warm Em7!",
                    "And for Dm7, mini-barre B-1 & e-1 with Finger 1 and put Finger 2 on G-2.",
                    IntermediateChordLibrary.aMin7Open, IntermediateChordLibrary.eMin7Open
                ),
                LessonSlide(
                    2, SlideType.PRACTICE_DRILL, "Daily Drill: Soulful Jazz-Pop Loop (Cmaj7 → Am7 → Dm7 → G7)",
                    "Play the iconic I–vi–ii–V progression upgraded with 7th chords! Listen to how smooth and grown-up it sounds compared to plain triads.",
                    "Strum gently near the neck for a warm acoustic studio vibe.",
                    IntermediateChordLibrary.cMaj7Open,
                    chordLoop = listOf(IntermediateChordLibrary.cMaj7Open, IntermediateChordLibrary.aMin7Open, IntermediateChordLibrary.dMin7Open, IntermediateChordLibrary.g7Open),
                    strumPattern = StrumPattern.folkGroove, targetReps = 5
                )
            ),
            quizDeck = listOf(
                QuizCard("l27_q1", id, "Play Cmaj7", "Lift Finger 1 off C Major so open B rings.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.cMaj7Open, solutionSummary = "Mute 6; Finger 3 on A-3, Finger 2 on D-2; strings 3, 2, 1 ring open."),
                QuizCard("l27_q2", id, "Play Am7", "Lift Ring finger (3) off A Minor.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.aMin7Open, solutionSummary = "Mute 6; Finger 2 on D-2, Finger 1 on B-1; open A, G, and high e."),
                QuizCard("l27_q3", id, "Play Dm7", "Mini-barre fret 1 on strings 1 & 2, add Finger 2 on G-2.", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.dMin7Open, solutionSummary = "Mute 6 & 5; open D, Finger 2 on G-2, Finger 1 mini-barres B-1 & e-1."),
                QuizCard("l27_q4", id, "Ear & Mood Check: Cmaj7 vs. C7", "How does a Major 7th feel compared to a Dominant 7th?", QuizPromptType.EAR_CHECK, IntermediateChordLibrary.cMaj7Open, IntermediateChordLibrary.c7Open, "Cmaj7 feels calm, dreamy, and resolved; C7 feels bluesy and wants to pull forward!")
            ),
            backingTrackConfig = BackingTrackConfig(74, 52, 108, "Warm Acoustic Pulse", 4, listOf("Cmaj7", "Am7", "Dm7", "G7"))
        )
    }

    private fun lesson28(): Lesson {
        val id = "lesson_28_stage3_milestone"
        return Lesson(
            id = id, orderIndex = 28, stageNumber = STAGE_NUM, stageTitle = STAGE_TITLE,
            unitNumber = 9, unitTitle = "Seventh Chords & Soulful Color",
            title = "Stage 3 Milestone Jam & Ear Boss Quiz",
            subtitle = "Graduating Practical Harmony—Keys, Minor Keys & 7th Chord Color",
            dailyDrillGoal = "Play a lush Key of G 7th-chord progression (Gmaj7 → Em7 → Cmaj7 → D7) smoothly in time.",
            estimatedMinutes = 12,
            chordsIntroduced = listOf("Gmaj7", "Em7", "Cmaj7", "D7"),
            slides = listOf(
                LessonSlide(
                    0, SlideType.CONCEPT, "Stage 3 Checkpoint: You Speak the Language of Chords!",
                    "You now understand R–3–5 chord anatomy, the Nashville Number System (I–ii–iii–IV–V–vi), Capo transposition, Relative Minor keys, and Dominant/Major/Minor 7th flavors! Next up in Stage 4: compact Triads, CAGED neck mastery, and expressive voice leading.",
                    "Toggle 'R-3-5' and 'Notes' ON to admire how smoothly these 7th chords connect!",
                    IntermediateChordLibrary.gMaj7Open
                ),
                LessonSlide(
                    1, SlideType.PRACTICE_DRILL, "Stage 3 Graduation Jam: Gmaj7 → Em7 → Cmaj7 → D7",
                    "Play I–vi–IV–V in Key of G dressed up in studio 7th chords! Hear D7 pull right back home to dreamy Gmaj7.",
                    "Pass the Boss Quiz next to unlock Stage 4: Compact Triads & CAGED!",
                    IntermediateChordLibrary.gMaj7Open,
                    chordLoop = listOf(IntermediateChordLibrary.gMaj7Open, IntermediateChordLibrary.eMin7Open, IntermediateChordLibrary.cMaj7Open, IntermediateChordLibrary.d7Open),
                    strumPattern = StrumPattern.folkGroove, targetReps = 4
                )
            ),
            quizDeck = listOf(
                QuizCard("l28_q1", id, "Boss Recall: Play Gmaj7", "Drop High e from fret 3 down to fret 2 (F# = Maj7).", QuizPromptType.SHAPE_RECALL, IntermediateChordLibrary.gMaj7Open, solutionSummary = "Finger 3 on Low E-3, Finger 2 on A-2, Finger 1 on High e-2."),
                QuizCard("l28_q2", id, "Boss Theory: Key of D (I–V–vi–IV)", "Name the 4 chords in order for Key of D.", QuizPromptType.NOTE_RECALL, ChordLibrary.dMajorStandard, IntermediateChordLibrary.bMinorBarre, "D (I) → A (V) → Bm (vi) → G (IV)."),
                QuizCard("l28_q3", id, "Boss Ear Check: Major 7th vs. Dominant 7th", "Which 7th chord acts as the strong V7 magnet pulling back to I?", QuizPromptType.EAR_CHECK, IntermediateChordLibrary.d7Open, IntermediateChordLibrary.gMaj7Open, "Dominant 7th (D7) pulls magnetically home to G / Gmaj7!")
            ),
            backingTrackConfig = BackingTrackConfig(78, 55, 114, "Steady Folk Groove", 4, listOf("Gmaj7", "Em7", "Cmaj7", "D7"))
        )
    }
}
