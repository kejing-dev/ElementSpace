package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.AppLanguage
import com.example.elementspace.p7c3a91e4.domain.model.Element

/**
 * The title of a 碰一碰 result: the two elements that met and any third and fourth picked under them
 * (v1.117.0, QA q33-2: with C + O + H + N picked the title still said only "C 碳 + O 氧").
 */
fun collideTitle(elements: List<Element>, language: AppLanguage): String =
    elements.joinToString("  +  ") { "${it.symbol} ${it.name(language)}" }

/**
 * The line above the table while a 碰一碰 result is open (v1.119.0, QA q35-1). English names do not fit left of the
 * opaque result card, whose title shows them in full, so in English the line gives the symbols only. Chinese names
 * are one character each and fit, so Chinese keeps the card's wording.
 */
fun collideLine(elements: List<Element>, language: AppLanguage): String =
    if (language == AppLanguage.EN) elements.joinToString("  +  ") { it.symbol } else collideTitle(elements, language)

/** [pair] followed by the elements of [picked] (symbols), in the order they were picked. */
fun collideTitleElements(pair: List<Element>, picked: List<String>, all: List<Element>): List<Element> =
    pair + picked.mapNotNull { symbol -> all.firstOrNull { it.symbol == symbol } }.filter { it !in pair }
