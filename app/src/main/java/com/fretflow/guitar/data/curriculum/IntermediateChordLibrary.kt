package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.BarreMarker
import com.fretflow.guitar.data.model.FingerMarker
import com.fretflow.guitar.data.model.FretboardState

/**
 * Musically verified Stage 2–4 chord voicings:
 * - Neck landmarks & movable Power Chords
 * - Mini-barre F, full E-shape & A-shape Major/Minor barres
 * - Open & movable Dominant 7th, Major 7th, and Minor 7th chords
 * - Top-3 (G-B-e) & Middle-3 (D-G-B) Triads & Inversions
 * - CAGED 5-position map, Slash Chords, Embellishments & Borrowed/Secondary Dominants
 */
object IntermediateChordLibrary {

    // ================= STAGE 2: NECK LANDMARKS, POWER CHORDS & BARRES =================

    val string6Landmarks = FretboardState(
        chordName = "String 6 Landmarks (G-A-B-C)",
        chordSymbol = "E Str",
        markers = listOf(
            FingerMarker(6, 1, 1, isRoot = true, intervalLabel = "F"),
            FingerMarker(6, 3, 1, isRoot = true, intervalLabel = "G"),
            FingerMarker(6, 5, 2, isRoot = true, intervalLabel = "A"),
            FingerMarker(6, 7, 3, isRoot = true, intervalLabel = "B"),
            FingerMarker(6, 8, 4, isRoot = true, intervalLabel = "C")
        ),
        openStrings = setOf(6),
        mutedStrings = setOf(5, 4, 3, 2, 1),
        recommendedStartFret = 1,
        recommendedEndFret = 8
    )

    val string5Landmarks = FretboardState(
        chordName = "String 5 Landmarks (B-C-D-E)",
        chordSymbol = "A Str",
        markers = listOf(
            FingerMarker(5, 2, 1, isRoot = true, intervalLabel = "B"),
            FingerMarker(5, 3, 1, isRoot = true, intervalLabel = "C"),
            FingerMarker(5, 5, 2, isRoot = true, intervalLabel = "D"),
            FingerMarker(5, 7, 3, isRoot = true, intervalLabel = "E"),
            FingerMarker(5, 8, 4, isRoot = true, intervalLabel = "F")
        ),
        openStrings = setOf(5),
        mutedStrings = setOf(6, 4, 3, 2, 1),
        recommendedStartFret = 1,
        recommendedEndFret = 8
    )

    // Movable 6th-string root Power Chords (Root + 5th + Octave)
    fun powerChordE6(name: String, symbol: String, rootFret: Int): FretboardState {
        val start = (rootFret - 1).coerceAtLeast(1)
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(6, rootFret, 1, isRoot = true, intervalLabel = "R"),
                FingerMarker(5, rootFret + 2, 3, intervalLabel = "5"),
                FingerMarker(4, rootFret + 2, 4, isRoot = true, intervalLabel = "R")
            ),
            openStrings = emptySet(),
            mutedStrings = setOf(3, 2, 1),
            recommendedStartFret = start,
            recommendedEndFret = start + 4
        )
    }

    // Movable 5th-string root Power Chords
    fun powerChordA5(name: String, symbol: String, rootFret: Int): FretboardState {
        val start = (rootFret - 1).coerceAtLeast(1)
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(5, rootFret, 1, isRoot = true, intervalLabel = "R"),
                FingerMarker(4, rootFret + 2, 3, intervalLabel = "5"),
                FingerMarker(3, rootFret + 2, 4, isRoot = true, intervalLabel = "R")
            ),
            openStrings = emptySet(),
            mutedStrings = setOf(6, 2, 1),
            recommendedStartFret = start,
            recommendedEndFret = start + 4
        )
    }

    val g5Power = powerChordE6("G5 Power Chord", "G5", 3)
    val a5Power = powerChordE6("A5 Power Chord", "A5", 5)
    val c5Power = powerChordA5("C5 Power Chord", "C5", 3)
    val d5Power = powerChordA5("D5 Power Chord", "D5", 5)

    // 4-string Mini-Barre F: X X 3 2 1 1 -> F, A, C, F
    val fMiniBarre = FretboardState(
        chordName = "F Major (4-String Mini-Barre)",
        chordSymbol = "F",
        markers = listOf(
            FingerMarker(4, 3, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(3, 2, 2, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5),
        barres = listOf(BarreMarker(fret = 1, fromString = 2, toString = 1, finger = 1))
    )

    // Full 6-String E-Shape Major Barre (R, 5, R, 3, 5, R)
    fun eShapeMajorBarre(name: String, symbol: String, rootFret: Int, nashville: String? = null): FretboardState {
        val start = if (rootFret <= 2) 1 else rootFret - 1
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(5, rootFret + 2, 3, intervalLabel = "5"),
                FingerMarker(4, rootFret + 2, 4, isRoot = true, intervalLabel = "R"),
                FingerMarker(3, rootFret + 1, 2, intervalLabel = "3")
            ),
            openStrings = emptySet(),
            mutedStrings = emptySet(),
            barres = listOf(BarreMarker(fret = rootFret, fromString = 6, toString = 1, finger = 1)),
            recommendedStartFret = start,
            recommendedEndFret = start + 4,
            nashvilleNumber = nashville
        )
    }

    // Full 6-String E-Shape Minor Barre (lift finger 2 -> b3 on string 3!)
    fun eShapeMinorBarre(name: String, symbol: String, rootFret: Int, nashville: String? = null): FretboardState {
        val start = if (rootFret <= 2) 1 else rootFret - 1
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(5, rootFret + 2, 3, intervalLabel = "5"),
                FingerMarker(4, rootFret + 2, 4, isRoot = true, intervalLabel = "R")
            ),
            openStrings = emptySet(),
            mutedStrings = emptySet(),
            barres = listOf(BarreMarker(fret = rootFret, fromString = 6, toString = 1, finger = 1)),
            recommendedStartFret = start,
            recommendedEndFret = start + 4,
            nashvilleNumber = nashville
        )
    }

    // Full 5-String A-Shape Minor Barre (X R 5 R b3 5)
    fun aShapeMinorBarre(name: String, symbol: String, rootFret: Int, nashville: String? = null): FretboardState {
        val start = if (rootFret <= 2) 1 else rootFret - 1
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(4, rootFret + 2, 3, intervalLabel = "5"),
                FingerMarker(3, rootFret + 2, 4, isRoot = true, intervalLabel = "R"),
                FingerMarker(2, rootFret + 1, 2, intervalLabel = "b3")
            ),
            openStrings = emptySet(),
            mutedStrings = setOf(6),
            barres = listOf(BarreMarker(fret = rootFret, fromString = 5, toString = 1, finger = 1)),
            recommendedStartFret = start,
            recommendedEndFret = start + 4,
            nashvilleNumber = nashville
        )
    }

    // 5-String A-Shape Major Barre (Index on root, Ring mini-barres strings 4-3-2, high e muted)
    fun aShapeMajorBarre(name: String, symbol: String, rootFret: Int, nashville: String? = null): FretboardState {
        val start = if (rootFret <= 2) 1 else rootFret - 1
        return FretboardState(
            chordName = name,
            chordSymbol = symbol,
            markers = listOf(
                FingerMarker(5, rootFret, 1, isRoot = true, intervalLabel = "R")
            ),
            openStrings = emptySet(),
            mutedStrings = setOf(6, 1),
            barres = listOf(BarreMarker(fret = rootFret + 2, fromString = 4, toString = 2, finger = 3)),
            recommendedStartFret = start,
            recommendedEndFret = start + 4,
            nashvilleNumber = nashville
        )
    }

    val fMajorBarre = eShapeMajorBarre("F Major (E-Shape Barre)", "F", 1)
    val gMajorBarre = eShapeMajorBarre("G Major (E-Shape Barre)", "G", 3)
    val aMajorBarre = eShapeMajorBarre("A Major (E-Shape Barre)", "A", 5)
    val bbMajorEBarre = eShapeMajorBarre("Bb Major (E-Shape Barre)", "Bb", 6)

    val fMinorBarre = eShapeMinorBarre("F Minor (E-Shape Barre)", "Fm", 1)
    val fSharpMinorBarre = eShapeMinorBarre("F# Minor (E-Shape Barre)", "F#m", 2)
    val gMinorBarre = eShapeMinorBarre("G Minor (E-Shape Barre)", "Gm", 3)
    val aMinorBarre = eShapeMinorBarre("A Minor (E-Shape Barre)", "Am", 5)

    val bMinorBarre = aShapeMinorBarre("B Minor (A-Shape Barre)", "Bm", 2)
    val cMinorBarre = aShapeMinorBarre("C Minor (A-Shape Barre)", "Cm", 3)
    val cSharpMinorBarre = aShapeMinorBarre("C# Minor (A-Shape Barre)", "C#m", 4)
    val dMinorBarre = aShapeMinorBarre("D Minor (A-Shape Barre)", "Dm", 5)

    val bbMajorABarre = aShapeMajorBarre("Bb Major (A-Shape Barre)", "Bb", 1)
    val bMajorABarre = aShapeMajorBarre("B Major (A-Shape Barre)", "B", 2)
    val cMajorABarre = aShapeMajorBarre("C Major (A-Shape Barre)", "C", 3)
    val dMajorABarre = aShapeMajorBarre("D Major (A-Shape Barre)", "D", 5)

    // ================= STAGE 3: 7TH CHORDS (DOM7, MAJ7, MIN7) =================

    // G7: 3 2 0 0 0 1 -> G, B, D, G, B, F
    val g7Open = FretboardState(
        chordName = "G Dominant 7",
        chordSymbol = "G7",
        markers = listOf(
            FingerMarker(6, 3, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(5, 2, 2, intervalLabel = "3"),
            FingerMarker(1, 1, 1, intervalLabel = "b7")
        ),
        openStrings = setOf(4, 3, 2),
        mutedStrings = emptySet(),
        nashvilleNumber = "V7"
    )

    // E7: 0 2 0 1 0 0 -> E, B, D, G#, B, E
    val e7Open = FretboardState(
        chordName = "E Dominant 7",
        chordSymbol = "E7",
        markers = listOf(
            FingerMarker(5, 2, 2, intervalLabel = "5"),
            FingerMarker(3, 1, 1, intervalLabel = "3")
        ),
        openStrings = setOf(6, 4, 2, 1),
        mutedStrings = emptySet(),
        nashvilleNumber = "V7"
    )

    // A7: X 0 2 0 2 0 -> A, E, G, C#, E
    val a7Open = FretboardState(
        chordName = "A Dominant 7",
        chordSymbol = "A7",
        markers = listOf(
            FingerMarker(4, 2, 2, intervalLabel = "5"),
            FingerMarker(2, 2, 3, intervalLabel = "3")
        ),
        openStrings = setOf(5, 3, 1),
        mutedStrings = setOf(6),
        nashvilleNumber = "V7"
    )

    // D7: X X 0 2 1 2 -> D, A, C, F#
    val d7Open = FretboardState(
        chordName = "D Dominant 7",
        chordSymbol = "D7",
        markers = listOf(
            FingerMarker(3, 2, 2, intervalLabel = "5"),
            FingerMarker(2, 1, 1, intervalLabel = "b7"),
            FingerMarker(1, 2, 3, intervalLabel = "3")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(6, 5),
        nashvilleNumber = "V7"
    )

    // B7: X 2 1 2 0 2 -> B, D#, A, B, F#
    val b7Open = FretboardState(
        chordName = "B Dominant 7",
        chordSymbol = "B7",
        markers = listOf(
            FingerMarker(5, 2, 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(4, 1, 1, intervalLabel = "3"),
            FingerMarker(3, 2, 3, intervalLabel = "b7"),
            FingerMarker(1, 2, 4, intervalLabel = "5")
        ),
        openStrings = setOf(2),
        mutedStrings = setOf(6),
        nashvilleNumber = "V7"
    )

    // C7: X 3 2 3 1 0 -> C, E, Bb, C, E
    val c7Open = FretboardState(
        chordName = "C Dominant 7",
        chordSymbol = "C7",
        markers = listOf(
            FingerMarker(5, 3, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(4, 2, 2, intervalLabel = "3"),
            FingerMarker(3, 3, 4, intervalLabel = "b7"),
            FingerMarker(2, 1, 1, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(1),
        mutedStrings = setOf(6)
    )

    // Cmaj7: X 3 2 0 0 0 -> C, E, G, B, E (lift 1 finger from C!)
    val cMaj7Open = FretboardState(
        chordName = "C Major 7",
        chordSymbol = "Cmaj7",
        markers = listOf(
            FingerMarker(5, 3, 3, isAnchor = true, isRoot = true, intervalLabel = "R"),
            FingerMarker(4, 2, 2, isAnchor = true, intervalLabel = "3")
        ),
        openStrings = setOf(3, 2, 1),
        mutedStrings = setOf(6),
        nashvilleNumber = "Imaj7"
    )

    // Gmaj7: 3 2 0 0 0 2 -> G, B, D, G, B, F#
    val gMaj7Open = FretboardState(
        chordName = "G Major 7",
        chordSymbol = "Gmaj7",
        markers = listOf(
            FingerMarker(6, 3, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(5, 2, 2, intervalLabel = "3"),
            FingerMarker(1, 2, 1, intervalLabel = "7")
        ),
        openStrings = setOf(4, 3, 2),
        mutedStrings = emptySet(),
        nashvilleNumber = "Imaj7"
    )

    // Am7: X 0 2 0 1 0 -> A, E, G, C, E (lift Ring finger from Am!)
    val aMin7Open = FretboardState(
        chordName = "A Minor 7",
        chordSymbol = "Am7",
        markers = listOf(
            FingerMarker(4, 2, 2, isAnchor = true, intervalLabel = "5"),
            FingerMarker(2, 1, 1, isAnchor = true, intervalLabel = "b3")
        ),
        openStrings = setOf(5, 3, 1),
        mutedStrings = setOf(6),
        nashvilleNumber = "vi7"
    )

    // Em7: 0 2 0 0 0 0 -> E, B, D, G, B, E
    val eMin7Open = FretboardState(
        chordName = "E Minor 7",
        chordSymbol = "Em7",
        markers = listOf(
            FingerMarker(5, 2, 2, isAnchor = true, intervalLabel = "5")
        ),
        openStrings = setOf(6, 4, 3, 2, 1),
        mutedStrings = emptySet(),
        nashvilleNumber = "vi7"
    )

    // Dm7: X X 0 2 1 1 -> D, A, C, F
    val dMin7Open = FretboardState(
        chordName = "D Minor 7",
        chordSymbol = "Dm7",
        markers = listOf(
            FingerMarker(3, 2, 2, intervalLabel = "5")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(6, 5),
        barres = listOf(BarreMarker(fret = 1, fromString = 2, toString = 1, finger = 1)),
        nashvilleNumber = "ii7"
    )

    // ================= STAGE 4: TRIADS, CAGED, SLASH & BORROWED CHORDS =================

    // Top-3-String (G-B-e) Major Triads for G Major (G, B, D):
    // 1. 2nd Inversion (D-shape at frets 7-8-7): G-7(D=5), B-8(G=R), e-7(B=3)
    val triadGTop2ndInv = FretboardState(
        chordName = "G Triad (D-Shape • 2nd Inv)",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(3, 7, 1, intervalLabel = "5"),
            FingerMarker(2, 8, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(1, 7, 2, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        recommendedStartFret = 6,
        recommendedEndFret = 10
    )

    // 2. Root Position (E-shape top 3 at frets 4-3-3): G-4(B=3), B-3(D=5), e-3(G=R) -> actually 1st Inv (B-D-G)!
    val triadGTop1stInv = FretboardState(
        chordName = "G Triad (E-Shape Top • 1st Inv)",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(3, 4, 2, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        barres = listOf(BarreMarker(fret = 3, fromString = 2, toString = 1, finger = 1)),
        recommendedStartFret = 2,
        recommendedEndFret = 6
    )

    // 3. Root Position on top 3 (C-shape top at frets 12-12-10 -> G-12(G=R), B-12(B=3), e-10(D=5))
    val triadGTopRoot = FretboardState(
        chordName = "G Triad (Root Position • G-B-D)",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(3, 12, 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(2, 12, 3, intervalLabel = "3"),
            FingerMarker(1, 10, 1, intervalLabel = "5")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        recommendedStartFret = 8,
        recommendedEndFret = 12
    )

    // C Major Top-3 Triad right near Fret 8 (E-shape top: G-9(E=3), B-8(G=5), e-8(C=R))
    val triadCTopAt8 = FretboardState(
        chordName = "C Triad (Fret 8 • 1st Inv)",
        chordSymbol = "C",
        markers = listOf(
            FingerMarker(3, 9, 2, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        barres = listOf(BarreMarker(fret = 8, fromString = 2, toString = 1, finger = 1)),
        recommendedStartFret = 6,
        recommendedEndFret = 10
    )

    // D Major Top-3 Triad right near Fret 7 (A-shape top: G-7(D=R), B-7(F#=3), e-5(A=5))
    val triadDTopAt7 = FretboardState(
        chordName = "D Triad (Fret 5–7 • Root Pos)",
        chordSymbol = "D",
        markers = listOf(
            FingerMarker(3, 7, 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(2, 7, 3, intervalLabel = "3"),
            FingerMarker(1, 5, 1, intervalLabel = "5")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        recommendedStartFret = 5,
        recommendedEndFret = 9
    )

    // Minor Top-3 Triads (drop 3rd by 1 fret!)
    // Em Top-3 at Fret 7–9 (G-9(E=R), B-8(G=b3), e-7(B=5))
    val triadEmTopAt7 = FretboardState(
        chordName = "Em Triad (Root Pos • E-G-B)",
        chordSymbol = "Em",
        markers = listOf(
            FingerMarker(3, 9, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(2, 8, 2, intervalLabel = "b3"),
            FingerMarker(1, 7, 1, intervalLabel = "5")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        recommendedStartFret = 6,
        recommendedEndFret = 10
    )

    // Am Top-3 at Fret 5 (G-5(C=b3), B-5(E=5), e-5(A=R))
    val triadAmTopAt5 = FretboardState(
        chordName = "Am Triad (Fret 5 Mini-Barre)",
        chordSymbol = "Am",
        markers = emptyList(),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 4),
        barres = listOf(BarreMarker(fret = 5, fromString = 3, toString = 1, finger = 1)),
        recommendedStartFret = 4,
        recommendedEndFret = 8
    )

    // Middle-3-String (D-G-B) Triads (Warm band-friendly rhythm voicings!)
    // G Major on D-G-B at fret 5-4-3: D-5(G=R), G-4(B=3), B-3(D=5)
    val triadGMidAt3 = FretboardState(
        chordName = "G Mid-Triad (D-G-B • Root Pos)",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(4, 5, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(3, 4, 2, intervalLabel = "3"),
            FingerMarker(2, 3, 1, intervalLabel = "5")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 1),
        recommendedStartFret = 2,
        recommendedEndFret = 6
    )

    // C Major on D-G-B at fret 5-5-5: D-5(G=5), G-5(C=R), B-5(E=3)
    val triadCMidAt5 = FretboardState(
        chordName = "C Mid-Triad (D-G-B • 2nd Inv)",
        chordSymbol = "C",
        markers = emptyList(),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 1),
        barres = listOf(BarreMarker(fret = 5, fromString = 4, toString = 2, finger = 1)),
        recommendedStartFret = 4,
        recommendedEndFret = 8
    )

    // D Major on D-G-B at fret 7-7-7: D-7(A=5), G-7(D=R), B-7(F#=3)
    val triadDMidAt7 = FretboardState(
        chordName = "D Mid-Triad (D-G-B • 2nd Inv)",
        chordSymbol = "D",
        markers = emptyList(),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 1),
        barres = listOf(BarreMarker(fret = 7, fromString = 4, toString = 2, finger = 1)),
        recommendedStartFret = 5,
        recommendedEndFret = 9
    )

    // Em on D-G-B at fret 5-4-5: D-5(G=b3), G-4(B=5), B-5(E=R)
    val triadEmMidAt4 = FretboardState(
        chordName = "Em Mid-Triad (D-G-B • 1st Inv)",
        chordSymbol = "Em",
        markers = listOf(
            FingerMarker(4, 5, 2, intervalLabel = "b3"),
            FingerMarker(3, 4, 1, intervalLabel = "5"),
            FingerMarker(2, 5, 3, isRoot = true, intervalLabel = "R")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 1),
        recommendedStartFret = 3,
        recommendedEndFret = 7
    )

    // CAGED Positions for C Major across the 12-fret neck (C -> A -> G -> E -> D)
    val cagedC_GShape = FretboardState(
        chordName = "C Major (G-Shape Core • Fret 5–8)",
        chordSymbol = "C (G)",
        markers = listOf(
            FingerMarker(6, 8, 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(5, 7, 2, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(1),
        barres = listOf(BarreMarker(fret = 5, fromString = 4, toString = 2, finger = 1)),
        recommendedStartFret = 5,
        recommendedEndFret = 9
    )

    val cagedC_EShape = eShapeMajorBarre("C Major (E-Shape • Fret 8)", "C (E)", 8)

    val cagedC_DShape = FretboardState(
        chordName = "C Major (D-Shape • Fret 10–12)",
        chordSymbol = "C (D)",
        markers = listOf(
            FingerMarker(4, 10, 1, isRoot = true, intervalLabel = "R"),
            FingerMarker(3, 12, 2, intervalLabel = "5"),
            FingerMarker(2, 13, 4, isRoot = true, intervalLabel = "R"),
            FingerMarker(1, 12, 3, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5),
        recommendedStartFret = 9,
        recommendedEndFret = 13
    )

    // Slash Chords & Walking Basslines
    // G/B: X 2 0 0 3 3 -> B, D, G, D, G (smooth bass walk C -> G/B -> Am!)
    val gOverB = FretboardState(
        chordName = "G / B (Walk-Down Bass)",
        chordSymbol = "G/B",
        markers = listOf(
            FingerMarker(5, 2, 1, intervalLabel = "3/Bass"),
            FingerMarker(2, 3, 3, intervalLabel = "5"),
            FingerMarker(1, 3, 4, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(4, 3),
        mutedStrings = setOf(6)
    )

    // D/F#: 2 X 0 2 3 2 -> F#, D, A, D, F# (smooth bass walk G -> D/F# -> Em!)
    val dOverFSharp = FretboardState(
        chordName = "D / F# (Walk-Down Bass)",
        chordSymbol = "D/F#",
        markers = listOf(
            FingerMarker(6, 2, 1, intervalLabel = "3/Bass"),
            FingerMarker(3, 2, 2, intervalLabel = "5"),
            FingerMarker(2, 3, 4, isRoot = true, intervalLabel = "R"),
            FingerMarker(1, 2, 3, intervalLabel = "3")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(5)
    )

    // C/G: 3 3 2 0 1 0 -> G, C, E, G, C, E (big resonant acoustic C with G bass)
    val cOverG = FretboardState(
        chordName = "C / G (Full Bass C)",
        chordSymbol = "C/G",
        markers = listOf(
            FingerMarker(6, 3, 3, intervalLabel = "5/Bass"),
            FingerMarker(5, 3, 4, isRoot = true, intervalLabel = "R"),
            FingerMarker(4, 2, 2, intervalLabel = "3"),
            FingerMarker(2, 1, 1, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(3, 1),
        mutedStrings = emptySet()
    )

    // Soul / Hendrix Embellished C Triad Double-Stop (Fret 5 bar + hammer to 7 on D & G)
    val soulCEmbellish = FretboardState(
        chordName = "C Triad + Soul Hammer (D-G-B)",
        chordSymbol = "C6/9",
        markers = listOf(
            FingerMarker(4, 7, 3, intervalLabel = "6"),
            FingerMarker(2, 5, 1, isAnchor = true, intervalLabel = "3")
        ),
        openStrings = emptySet(),
        mutedStrings = setOf(6, 5, 1),
        barres = listOf(BarreMarker(fret = 5, fromString = 4, toString = 2, finger = 1)),
        recommendedStartFret = 4,
        recommendedEndFret = 8
    )
}
