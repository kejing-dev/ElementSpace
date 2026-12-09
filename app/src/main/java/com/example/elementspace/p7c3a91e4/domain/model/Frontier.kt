package com.example.elementspace.p7c3a91e4.domain.model

/** A research paper as cited on a frontier card. Every DOI was checked against Crossref when it was added. */
data class Paper(val authors: String, val title: String, val journal: String, val year: Int, val doi: String) {
    val line: String
        get() = "$authors. $title. $journal ($year). doi:$doi"
}

/**
 * One topic of 前沿 (v1.21.0): research of the last decades that grew out of the chemistry on the
 * table, told for a curious reader: what it is, why it matters, what is still open, and where to read
 * the original work. [elements] are the atomic numbers the topic turns on; the card opens them.
 */
data class FrontierTopic(
    val id: String,
    val title: L10n,
    val tagline: L10n,
    /** The Nobel Prize the work won, or null. */
    val prize: L10n?,
    val what: L10n,
    val why: L10n,
    val open: L10n,
    val elements: List<Int>,
    val papers: List<Paper>,
    /** Ids in the molecule library of 3D structures that belong to the topic (v1.22.0). */
    val models: List<String> = emptyList(),
    /** Forms of an element that the atom window can build (graphite, C₆₀, ozone) and the topic's text names (v1.77.0). */
    val forms: List<ElementForm> = emptyList(),
)

/** One allotrope of an element: [id] is the [Allotrope.id] among those of [atomicNumber]; [name] is what the button says. */
data class ElementForm(val atomicNumber: Int, val id: String, val name: L10n)
