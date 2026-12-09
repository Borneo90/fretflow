package com.fretflow.guitar.data.curriculum

import com.fretflow.guitar.data.model.FingerMarker
import com.fretflow.guitar.data.model.FretboardState

/**
 * Musically verified Stage 1 open chord voicings & easy embellishments.
 * Standard guitar tuning: 6=E, 5=A, 4=D, 3=G, 2=B, 1=e.
 */
object ChordLibrary {

    val emStandard = FretboardState(
        chordName = "E Minor",
        chordSymbol = "Em",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 2, finger = 2, intervalLabel = "5"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 3, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(6, 3, 2, 1),
        mutedStrings = emptySet()
    )

    val emForGAnchor = FretboardState(
        chordName = "E Minor (Anchor 1)",
        chordSymbol = "Em",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 2, finger = 1, isAnchor = true, intervalLabel = "5"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 2, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(6, 3, 2, 1),
        mutedStrings = emptySet()
    )

    val amStandard = FretboardState(
        chordName = "A Minor",
        chordSymbol = "Am",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 2, finger = 2, intervalLabel = "5"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 2, fret = 1, finger = 1, intervalLabel = "b3")
        ),
        openStrings = setOf(5, 1),
        mutedStrings = setOf(6)
    )

    val amAnchoredToC = FretboardState(
        chordName = "A Minor",
        chordSymbol = "Am",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 2, finger = 2, isAnchor = true, intervalLabel = "5"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 2, fret = 1, finger = 1, isAnchor = true, intervalLabel = "b3")
        ),
        openStrings = setOf(5, 1),
        mutedStrings = setOf(6)
    )

    val cMajorStandard = FretboardState(
        chordName = "C Major",
        chordSymbol = "C",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 3, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 2, intervalLabel = "3"),
            FingerMarker(stringNumber = 2, fret = 1, finger = 1, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(3, 1),
        mutedStrings = setOf(6)
    )

    val cMajorAnchoredFromAm = FretboardState(
        chordName = "C Major",
        chordSymbol = "C",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 3, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 2, isAnchor = true, intervalLabel = "3"),
            FingerMarker(stringNumber = 2, fret = 1, finger = 1, isAnchor = true, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(3, 1),
        mutedStrings = setOf(6)
    )

    val gMajorStandard = FretboardState(
        chordName = "G Major",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(stringNumber = 6, fret = 3, finger = 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 5, fret = 2, finger = 1, intervalLabel = "3"),
            FingerMarker(stringNumber = 1, fret = 3, finger = 3, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(4, 3, 2),
        mutedStrings = emptySet()
    )

    val gMajorAnchoredFromEm = FretboardState(
        chordName = "G Major",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(stringNumber = 6, fret = 3, finger = 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 5, fret = 2, finger = 1, isAnchor = true, intervalLabel = "3"),
            FingerMarker(stringNumber = 1, fret = 3, finger = 3, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(4, 3, 2),
        mutedStrings = emptySet()
    )

    // 4-Finger Acoustic G (3 2 0 0 3 3) — anchors Ring (3) on B-3 & Pinky (4) on e-3 for G <-> Cadd9 <-> D
    val gMajorFourFingerAnchor = FretboardState(
        chordName = "G Major (4-Finger Anchor)",
        chordSymbol = "G",
        markers = listOf(
            FingerMarker(stringNumber = 6, fret = 3, finger = 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 5, fret = 2, finger = 1, intervalLabel = "3"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isAnchor = true, intervalLabel = "5"),
            FingerMarker(stringNumber = 1, fret = 3, finger = 4, isAnchor = true, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(4, 3),
        mutedStrings = emptySet()
    )

    // D Major: X X 0 2 3 2 -> D, A, D, F#
    val dMajorStandard = FretboardState(
        chordName = "D Major",
        chordSymbol = "D",
        markers = listOf(
            FingerMarker(stringNumber = 3, fret = 2, finger = 1, intervalLabel = "5"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 1, fret = 2, finger = 2, intervalLabel = "3")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(6, 5)
    )

    val dMajorAnchoredRing = dMajorStandard.copy(
        markers = dMajorStandard.markers.map { if (it.finger == 3) it.copy(isAnchor = true) else it }
    )

    // D Minor: X X 0 2 3 1 -> D, A, D, F
    val dMinorStandard = FretboardState(
        chordName = "D Minor",
        chordSymbol = "Dm",
        markers = listOf(
            FingerMarker(stringNumber = 3, fret = 2, finger = 2, intervalLabel = "5"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 1, fret = 1, finger = 1, intervalLabel = "b3")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(6, 5)
    )

    // A Major: X 0 2 2 2 0 -> A, E, A, C#, E
    val aMajorStandard = FretboardState(
        chordName = "A Major",
        chordSymbol = "A",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 2, finger = 1, intervalLabel = "5"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 2, fret = 2, finger = 3, intervalLabel = "3")
        ),
        openStrings = setOf(5, 1),
        mutedStrings = setOf(6)
    )

    // E Major: 0 2 2 1 0 0 -> E, B, E, G#, B, E
    val eMajorStandard = FretboardState(
        chordName = "E Major",
        chordSymbol = "E",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 2, finger = 2, intervalLabel = "5"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 3, fret = 1, finger = 1, intervalLabel = "3")
        ),
        openStrings = setOf(6, 2, 1),
        mutedStrings = emptySet()
    )

    // Cadd9: X 3 2 0 3 3 -> C, E, G, D, G (anchors Ring 3 & Pinky 4 from 4-finger G!)
    val cAdd9 = FretboardState(
        chordName = "C add9",
        chordSymbol = "Cadd9",
        markers = listOf(
            FingerMarker(stringNumber = 5, fret = 3, finger = 2, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 4, fret = 2, finger = 1, intervalLabel = "3"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isAnchor = true, intervalLabel = "9"),
            FingerMarker(stringNumber = 1, fret = 3, finger = 4, isAnchor = true, intervalLabel = "5")
        ),
        openStrings = setOf(3),
        mutedStrings = setOf(6)
    )

    // Dsus4: X X 0 2 3 3 -> D, A, D, G
    val dSus4 = FretboardState(
        chordName = "D sus4",
        chordSymbol = "Dsus4",
        markers = listOf(
            FingerMarker(stringNumber = 3, fret = 2, finger = 1, intervalLabel = "5"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isAnchor = true, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 1, fret = 3, finger = 4, intervalLabel = "4")
        ),
        openStrings = setOf(4),
        mutedStrings = setOf(6, 5)
    )

    // Dsus2: X X 0 2 3 0 -> D, A, D, E
    val dSus2 = FretboardState(
        chordName = "D sus2",
        chordSymbol = "Dsus2",
        markers = listOf(
            FingerMarker(stringNumber = 3, fret = 2, finger = 1, intervalLabel = "5"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, isAnchor = true, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(4, 1),
        mutedStrings = setOf(6, 5)
    )

    // Asus2: X 0 2 2 0 0 -> A, E, A, B, E
    val aSus2 = FretboardState(
        chordName = "A sus2",
        chordSymbol = "Asus2",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 2, finger = 1, isAnchor = true, intervalLabel = "5"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 2, isAnchor = true, isRoot = true, intervalLabel = "R")
        ),
        openStrings = setOf(5, 2, 1),
        mutedStrings = setOf(6)
    )

    // Asus4: X 0 2 2 3 0 -> A, E, A, D, E
    val aSus4 = FretboardState(
        chordName = "A sus4",
        chordSymbol = "Asus4",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 2, finger = 1, isAnchor = true, intervalLabel = "5"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 2, isAnchor = true, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 2, fret = 3, finger = 3, intervalLabel = "4")
        ),
        openStrings = setOf(5, 1),
        mutedStrings = setOf(6)
    )

    // Easy Fmaj7: X X 3 2 1 0 -> F, A, C, E (pain-free doorway into F!)
    val fMaj7Easy = FretboardState(
        chordName = "F Major 7 (Easy F)",
        chordSymbol = "Fmaj7",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 3, finger = 3, isRoot = true, intervalLabel = "R"),
            FingerMarker(stringNumber = 3, fret = 2, finger = 2, intervalLabel = "3"),
            FingerMarker(stringNumber = 2, fret = 1, finger = 1, intervalLabel = "5")
        ),
        openStrings = setOf(1),
        mutedStrings = setOf(6, 5)
    )

    val fingerGuideOverview = FretboardState(
        chordName = "Finger Numbering",
        chordSymbol = "1–4",
        markers = listOf(
            FingerMarker(stringNumber = 4, fret = 1, finger = 1),
            FingerMarker(stringNumber = 4, fret = 2, finger = 2),
            FingerMarker(stringNumber = 4, fret = 3, finger = 3),
            FingerMarker(stringNumber = 4, fret = 4, finger = 4)
        ),
        openStrings = setOf(6, 5, 3, 2, 1),
        mutedStrings = emptySet()
    )
}
