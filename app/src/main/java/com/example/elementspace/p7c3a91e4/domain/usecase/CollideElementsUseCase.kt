package com.example.elementspace.p7c3a91e4.domain.usecase

import com.example.elementspace.p7c3a91e4.domain.model.Compound
import com.example.elementspace.p7c3a91e4.domain.model.CompoundKind
import com.example.elementspace.p7c3a91e4.domain.model.Element
import com.example.elementspace.p7c3a91e4.domain.model.ElementCategory
import com.example.elementspace.p7c3a91e4.domain.model.L10n
import com.example.elementspace.p7c3a91e4.domain.model.Reaction

/** What happens when two elements (as simple substances) are brought together (v1.6.0 "碰一碰"). */
sealed interface CollideResult {
    /** The library has their reaction(s); [why] says who gives and who takes electrons. */
    data class Reacts(val reactions: List<Reaction>, val why: L10n) : CollideResult

    /** They do not react, and we can say why. */
    /** [twoMetals]: the reason is "both are metals"; what melting them together gives is added by [collideWhy]. */
    data class NoReaction(val why: L10n, val twoMetals: Boolean = false, val source: L10n? = null, val notDirectly: Boolean = false) : CollideResult

    /** One of them only exists as a few atoms: no experiment to show. */
    data class NoExperiment(val why: L10n) : CollideResult

    /**
     * The textbook states a rule for the two families and the library has no equation for this pair (v1.97.0):
     * the card says the rule and where it is from, and names no product.
     */
    data class ReactsByRule(val why: L10n, val source: L10n) : CollideResult

    /** No common direct reaction in the textbooks or the reference; the card links each element's own reactions. */
    data object NoCommonReaction : CollideResult
}

/** The few words beside the two names: a [CollideResult] read together with what the two elements can make. */
enum class CollideVerdict { REACTS, BY_RULE, NO_REACTION, ALLOY, NOT_DIRECTLY, NO_EXPERIMENT, UNKNOWN }

/**
 * "No reaction" alone is wrong above a list of compounds or alloys (v1.76.0): two metals that are listed with an
 * alloy get [CollideVerdict.ALLOY], and a pair that has compounds made by other routes [CollideVerdict.NOT_DIRECTLY].
 */
fun collideVerdict(result: CollideResult, compounds: List<Compound>): CollideVerdict =
    when (result) {
        is CollideResult.Reacts -> CollideVerdict.REACTS
        is CollideResult.ReactsByRule -> CollideVerdict.BY_RULE
        is CollideResult.NoExperiment -> CollideVerdict.NO_EXPERIMENT
        CollideResult.NoCommonReaction -> CollideVerdict.UNKNOWN
        is CollideResult.NoReaction ->
            when {
                // QA q17-2: the reason itself says binary compounds exist, whether or not the library lists one (bromine).
                result.notDirectly -> CollideVerdict.NOT_DIRECTLY
                compounds.isEmpty() -> CollideVerdict.NO_REACTION
                compounds.all { it.kind == CompoundKind.ALLOY || it.kind == CompoundKind.INTERMETALLIC } -> CollideVerdict.ALLOY
                else -> CollideVerdict.NOT_DIRECTLY
            }
    }

/** A sentence with its source, shown under "no common direct reaction" where a book says why (v1.100.0). */
data class CollideNote(val text: L10n, val source: L10n, val general: Boolean = false)

private val METALS =
    setOf(ElementCategory.ALKALI_METAL, ElementCategory.ALKALINE_EARTH, ElementCategory.TRANSITION_METAL, ElementCategory.POST_TRANSITION, ElementCategory.LANTHANIDE, ElementCategory.ACTINIDE)

/**
 * Nitrogen or hydrogen with a partner it has no common direct reaction with: how that element behaves (nitrogen: why it
 * reacts so little; hydrogen, v1.101.0: what it does react with when heated; boron and silicon, v1.101.0: what §18.3
 * says of the element, which names no metal and so gives no pair a rule; phosphorus, arsenic, antimony and tellurium,
 * v1.102.0: what §18.8, §18.4 and §18.3 say of the element; carbon with a transition metal, v1.102.0: §19.1 on carbon
 * as the reducing agent for d-block ions). Null for every other answer.
 *
 * QA q19-1 (v1.103.0): tellurium's sentence shows with every partner; carbon or phosphorus with a transition metal
 * starts with §19.1's sentence that the d-block elements react with nonmetals, and is a general statement too.
 *
 * [CollideNote.general] (QA q18-1): the book says in general terms that the element reacts with elements like the
 * partner ("nearly all metals", "most elements") without naming the pair. The card then says "only a general
 * statement" instead of "no common direct reaction", which the sentence would contradict. Boron's sentence about
 * metals shows with a metal only; with another partner the partner's own note shows, or boron at room temperature.
 */
fun collideNote(a: Element, b: Element, result: CollideResult): CollideNote? =
    when {
        result != CollideResult.NoCommonReaction -> null
        // QA q19-1: "combines directly with most elements" holds for every partner, so tellurium's sentence comes first.
        a.symbol == "Te" || b.symbol == "Te" -> TELLURIUM_NOTE
        a.symbol == "N" || b.symbol == "N" -> listOf(a, b).firstOrNull { it.category == ElementCategory.ALKALI_METAL }?.let { alkaliNitrogenNote(it) } ?: NITROGEN_NOTE
        setOf(a.symbol, b.symbol) == setOf("H", "C") -> HYDROGEN_CARBON_NOTE
        a.symbol == "H" || b.symbol == "H" -> HYDROGEN_NOTE
        (a.symbol == "B" && b.category in METALS) || (b.symbol == "B" && a.category in METALS) -> BORON_NOTE
        a.symbol == "Si" || b.symbol == "Si" -> SILICON_NOTE
        (a.symbol == "P" && b.category == ElementCategory.TRANSITION_METAL) ||
            (b.symbol == "P" && a.category == ElementCategory.TRANSITION_METAL) -> PHOSPHORUS_METAL_NOTE
        a.symbol == "P" || b.symbol == "P" -> PHOSPHORUS_NOTE
        a.symbol == "As" || b.symbol == "As" -> ARSENIC_NOTE
        a.symbol == "Sb" || b.symbol == "Sb" -> ANTIMONY_NOTE
        (a.symbol == "C" && b.category == ElementCategory.TRANSITION_METAL) ||
            (b.symbol == "C" && a.category == ElementCategory.TRANSITION_METAL) -> CARBON_METAL_NOTE
        a.symbol == "B" || b.symbol == "B" -> BORON_ROOM_NOTE
        else -> null
    }

private val OPENSTAX_HYDROGEN =
    L10n(
        "OpenStax《Chemistry 2e》第 18.5 节「Occurrence, Preparation, and Compounds of Hydrogen」",
        "OpenStax, Chemistry 2e, §18.5 (Occurrence, Preparation, and Compounds of Hydrogen)",
    )

/** What the book's table records for hydrogen + carbon, and no more: the table gives no conditions for the line. */
private val HYDROGEN_CARBON_NOTE =
    CollideNote(
        L10n(
            "OpenStax 的表 18.1 汇总氢气和各种元素的反应，氢气和碳一行记为不反应（H₂ + C ⟶ no reaction）。表里这一行没有写条件。",
            "Table 18.1 of OpenStax sums up the reactions of hydrogen with the elements; its line for hydrogen and carbon reads H₂ + C ⟶ (no reaction). The table gives no conditions for this line.",
        ),
        OPENSTAX_HYDROGEN,
    )

private val HYDROGEN_NOTE =
    CollideNote(
        L10n(
            "通常条件下氢气的化学性质比较不活泼，加热时才发生许多反应。加热时，氢气和第 1 族的金属以及钙、锶、钡（第 2 族里较活泼的金属）反应，生成离子型氢化物。",
            "Under normal conditions hydrogen is relatively inactive chemically, but when heated it enters into many chemical reactions. When heated, hydrogen reacts with the metals of group 1 and with calcium, strontium and barium (the more active metals of group 2), giving ionic hydrides.",
        ),
        OPENSTAX_HYDROGEN,
    )

private val OPENSTAX_METALLOIDS =
    L10n(
        "OpenStax《Chemistry 2e》第 18.3 节「Structure and General Properties of the Metalloids」",
        "OpenStax, Chemistry 2e, §18.3 (Structure and General Properties of the Metalloids)",
    )

private val BORON_NOTE =
    CollideNote(
        L10n(
            "单质硼在常温下很不活泼，只和氟、氧反应。温度更高时，它能和碲、稀有气体以外的各种非金属反应，也能和几乎所有金属反应；课本没有列出是哪些金属。",
            "Elemental boron is chemically inert at room temperature, reacting only with fluorine and oxygen. At higher temperatures it reacts with all nonmetals except tellurium and the noble gases, and with nearly all metals; the book does not list which metals.",
        ),
        OPENSTAX_METALLOIDS,
        general = true,
    )

/** Boron with a partner that is neither a metal nor has a note of its own (QA q18-1): the first sentence only. */
private val BORON_ROOM_NOTE =
    CollideNote(
        L10n(
            "单质硼在常温下很不活泼，只和氟、氧反应。",
            "Elemental boron is chemically inert at room temperature, reacting only with fluorine and oxygen.",
        ),
        OPENSTAX_METALLOIDS,
    )

private val SILICON_NOTE =
    CollideNote(
        L10n(
            "硅的表面会生成一层很薄的氧化物薄膜（主要是二氧化硅 SiO₂）而钝化，这一点和某些金属相似。高温下硅和卤素反应，生成易挥发的四卤化物，例如 SiF₄。",
            "Like some metals, silicon is passivated by a very thin film of oxide (primarily silicon dioxide, SiO₂). At high temperatures silicon reacts with the halogens, forming volatile tetrahalides such as SiF₄.",
        ),
        OPENSTAX_METALLOIDS,
    )

/**
 * Sodium, potassium, rubidium or caesium with nitrogen (QA q17-4). v1.100.0 answered "they combine, by a general rule"
 * from the first sentence below; the same section names lithium only, so the pair has no answer of its own again and
 * the card shows both sentences of the book and says that the section gives no equation for this metal.
 */
private fun alkaliNitrogenNote(metal: Element): CollideNote =
    CollideNote(
        L10n(
            "课本写：一些活泼金属（比如碱金属和碱土金属）能把氮气还原，生成金属氮化物。同一节又说，氮气很不活泼，因为两个氮原子之间是很强的三键；常温下它常见的反应只有几种：和锂生成 Li₃N，和某些过渡金属配合物反应，以及在固氮细菌里和氢或氧反应。这一节没有给出${metal.nameZh}和氮气的方程式。",
            "The book says that some active metals (such as the alkali metals and the alkaline earth metals) can reduce nitrogen to form metal nitrides. The same section says that nitrogen is very unreactive because of the very strong triple bond between its two atoms: at room temperature its only common reactions are with lithium, giving Li₃N, with certain transition metal complexes, and with hydrogen or oxygen in nitrogen-fixing bacteria. The section gives no equation for ${metal.nameEn.lowercase()} and nitrogen.",
        ),
        NITROGEN_NOTE.source,
    )

private val PHOSPHORUS_NOTE =
    CollideNote(
        L10n(
            "磷是活泼的非金属。它能和卤素直接反应，生成三卤化物 PX₃ 和五卤化物 PX₅。白磷是最活泼的同素异形体，在空气中会自燃；红磷的活泼性低得多。",
            "Phosphorus is an active nonmetal. It reacts directly with the halogens, forming trihalides, PX₃, and pentahalides, PX₅. White phosphorus is the most reactive allotrope and bursts into flame in air; red phosphorus is much less reactive.",
        ),
        L10n(
            "OpenStax《Chemistry 2e》第 18.8 节「Occurrence, Preparation, and Properties of Phosphorus」和第 18.4 节「Structure and General Properties of the Nonmetals」",
            "OpenStax, Chemistry 2e, §18.8 (Occurrence, Preparation, and Properties of Phosphorus) and §18.4 (Structure and General Properties of the Nonmetals)",
        ),
    )

private val OPENSTAX_TRANSITION =
    L10n(
        "OpenStax《Chemistry 2e》第 19.1 节「Occurrence, Preparation, and Properties of Transition Metals and Their Compounds」",
        "OpenStax, Chemistry 2e, §19.1 (Occurrence, Preparation, and Properties of Transition Metals and Their Compounds)",
    )

/** §19.1 on the d- and f-block elements and the nonmetals: general, it names no pair (QA q19-1). */
private val METALS_WITH_NONMETALS =
    L10n(
        "d 区和 f 区元素都能和非金属反应，生成二元化合物，常常需要加热；课本没有列出是哪些非金属。",
        "Both the d- and f-block elements react with nonmetals to form binary compounds, and heating is often required; the book does not list which nonmetals.",
    )

/** Phosphorus with a transition metal (QA q19-1): §19.1's general sentence, then what §18.8 and §18.4 say of phosphorus. */
private val PHOSPHORUS_METAL_NOTE =
    CollideNote(
        L10n("${METALS_WITH_NONMETALS.zh}${PHOSPHORUS_NOTE.text.zh}", "${METALS_WITH_NONMETALS.en} ${PHOSPHORUS_NOTE.text.en}"),
        L10n(
            "${OPENSTAX_TRANSITION.zh}；第 18.8 节「Occurrence, Preparation, and Properties of Phosphorus」和第 18.4 节「Structure and General Properties of the Nonmetals」",
            "${OPENSTAX_TRANSITION.en}, §18.8 (Occurrence, Preparation, and Properties of Phosphorus) and §18.4 (Structure and General Properties of the Nonmetals)",
        ),
        general = true,
    )

private val ARSENIC_NOTE =
    CollideNote(
        L10n(
            "砷和锑在化合物里通常显 +3 或 +5 价；砷还能形成 −3 价的砷化物。这两种元素在干燥空气里只是略微失去光泽，受热时容易被氧化。",
            "Arsenic and antimony generally form compounds in which they show an oxidation state of +3 or +5; arsenic can also form arsenides, with an oxidation state of −3. Both elements tarnish only slightly in dry air but readily oxidize when warmed.",
        ),
        OPENSTAX_METALLOIDS,
    )

private val ANTIMONY_NOTE =
    CollideNote(
        L10n(
            "锑在干燥空气里只是略微失去光泽，受热时容易被氧化。它容易和氟、氯、溴、碘反应生成三卤化物，氟或氯过量时生成五卤化物 SbF₅、SbCl₅；和硫共热时生成 Sb₂S₃ 或 Sb₂S₅。",
            "Antimony tarnishes only slightly in dry air but readily oxidizes when warmed. It reacts readily with fluorine, chlorine, bromine or iodine, yielding trihalides, or the pentahalides SbF₅ and SbCl₅ with excess fluorine or chlorine; heated with sulfur it forms Sb₂S₃ or Sb₂S₅.",
        ),
        OPENSTAX_METALLOIDS,
    )

private val TELLURIUM_NOTE =
    CollideNote(
        L10n(
            "碲能和大多数元素直接化合；课本没有列出是哪些元素。最稳定的碲化合物是碲化物（Te²⁻ 和活泼金属、镧系元素形成的盐），以及碲和氧、氟、氯的化合物。",
            "Tellurium combines directly with most elements; the book does not list them. Its most stable compounds are the tellurides (salts of Te²⁻ formed with active metals and lanthanides) and its compounds with oxygen, fluorine and chlorine.",
        ),
        OPENSTAX_METALLOIDS,
        general = true,
    )

/** Carbon with a transition metal: what the book says carbon does to the ions of these metals, not a reaction of the pair. */
private val CARBON_METAL_NOTE =
    CollideNote(
        L10n(
            "${METALS_WITH_NONMETALS.zh}讲到碳的地方，说的是碳和这类金属的化合物：把 d 区元素的离子还原成单质一般不难，多数情况下碳就是足够强的还原剂。炼铁很长时间用木炭做还原剂，大约 1620 年起改用焦炭。",
            "${METALS_WITH_NONMETALS.en} Where it comes to carbon, it describes carbon and the compounds of these metals: in general it is not difficult to reduce ions of the d-block elements to the free element, and carbon is a sufficiently strong reducing agent in most cases. Iron was long made with charcoal as the reducing agent, and with coke from about 1620.",
        ),
        OPENSTAX_TRANSITION,
        general = true,
    )

private val NITROGEN_NOTE =
    CollideNote(
        L10n(
            "氮气很不活泼，因为两个氮原子之间是很强的三键。常温下它常见的反应只有几种：和锂生成 Li₃N，和某些过渡金属配合物反应，以及在固氮细菌里和氢或氧反应。",
            "Nitrogen is very unreactive because of the very strong triple bond between its two atoms. At room temperature its only common reactions are with lithium, giving Li₃N, with certain transition metal complexes, and with hydrogen or oxygen in nitrogen-fixing bacteria.",
        ),
        L10n(
            "OpenStax《Chemistry 2e》第 18.7 节「Occurrence, Preparation, and Properties of Nitrogen」",
            "OpenStax, Chemistry 2e, §18.7 (Occurrence, Preparation, and Properties of Nitrogen)",
        ),
    )

/**
 * The reason shown under a "no reaction" verdict (v1.84.0). For two metals the sentence about melting them together
 * follows what is listed for the pair, so that the text never promises an alloy the verdict does not show
 * (Au + Pt, Na + Au and Li + Au said "no reaction" above "melted together they form an alloy").
 */
fun collideWhy(result: CollideResult.NoReaction, compounds: List<Compound>): L10n {
    if (!result.twoMetals) return result.why
    val listed = compounds.any { it.kind == CompoundKind.ALLOY || it.kind == CompoundKind.INTERMETALLIC }
    val more =
        if (listed) {
            L10n("把它们熔在一起得到的是合金，见下面。", " Melted together they form an alloy: see below.")
        } else {
            L10n(
                "两种金属熔在一起，有的互相溶解成合金，有的生成金属间化合物，也有的互不相溶；这一对这里没有收录。",
                " Melted together, two metals may dissolve in each other as an alloy, form an intermetallic compound, or not mix at all; this pair is not listed here.",
            )
        }
    return L10n(result.why.zh + more.zh, result.why.en + more.en)
}

/**
 * Rules, in order: a library reaction between the two simple substances; elements with no
 * chemistry to show; noble gases; pairs known not to combine; a family rule from the textbook;
 * two metals; otherwise "no common direct reaction". It never guesses a product: only reactions
 * in the sourced library are shown as reactions, and a family rule is shown as a rule.
 */
class CollideElementsUseCase(
    private val reactions: List<Reaction>,
    /** Elements that have no common reaction at all, with the reason (ElementReactions.NOTES). */
    private val notes: Map<String, L10n>,
    private val configuration: ElectronConfigurationUseCase = ElectronConfigurationUseCase(),
) {
    operator fun invoke(a: Element, b: Element): CollideResult {
        val pair = setOf(a.symbol, b.symbol)
        val hits =
            reactions.filter { r ->
                r.reactants.size == 2 && r.reactants.all { ChemicalFormula.count(it.formula).size == 1 } &&
                    r.reactants.flatMap { ChemicalFormula.count(it.formula).keys }.toSet() == pair
            }
        if (hits.isNotEmpty()) return CollideResult.Reacts(hits, whyReacts(a, b))

        // He, Ne and Ar are in the notes too, but their reason is the full shell (next rule), not scarcity.
        listOf(a, b).firstOrNull { it.symbol in notes && it.symbol !in setOf("He", "Ne", "Ar") }?.let { return CollideResult.NoExperiment(notes.getValue(it.symbol)) }

        listOf(a, b).firstOrNull { it.category == ElementCategory.NOBLE_GAS }?.let { gas ->
            val outer = configuration(gas.atomicNumber).valenceElectrons
            val heavy = gas.atomicNumber >= 36
            val zh = "${gas.nameZh}是稀有气体，最外层 $outer 个电子已经排满，既不容易失去电子，也不容易得到电子，所以不反应。" +
                if (heavy) "只有氟这种得电子能力最强的元素才能和它化合。" else ""
            val en = "${gas.nameEn} is a noble gas: its outer shell is full with $outer electrons, so it neither gives nor takes electrons easily and does not react." +
                if (heavy) " Only fluorine, the strongest electron taker, combines with it." else ""
            return CollideResult.NoReaction(L10n(zh, en))
        }

        NO_DIRECT[pair]?.let { return CollideResult.NoReaction(it, source = NO_DIRECT_SOURCE[pair], notDirectly = it === HALOGEN_OXYGEN) }
        if ("Ra" in pair) {
            return CollideResult.NoExperiment(
                L10n(
                    "镭有很强的放射性，全世界提炼出的金属镭也很少，一般不用它的单质做化合实验。它的化学性质和同族的钡相似。",
                    "Radium is intensely radioactive and very little of the metal has ever been made, so it is not used for experiments like this. Chemically it behaves like barium, the element above it.",
                )
            )
        }

        byRule(a, b)?.let { return it }
        byFluorine(a, b)?.let { return it }
        byBoron(a, b)?.let { return it }

        // Caesium and gold are two metals that do make a compound (CsAu, with Au⁻): do not say "an alloy, no reaction".
        if (pair == setOf("Cs", "Au")) return CollideResult.NoCommonReaction

        if (a.isMetal() && b.isMetal()) {
            return CollideResult.NoReaction(
                L10n(
                    "${a.nameZh}和${b.nameZh}都是金属，原子都倾向于失去电子，没有谁来接收，所以不发生化学反应。",
                    "${a.nameEn} and ${b.nameEn} are both metals: both tend to give electrons away and neither takes them, so there is no chemical reaction.",
                ),
                twoMetals = true,
            )
        }
        return CollideResult.NoCommonReaction
    }

    /**
     * v1.97.0: what OpenStax Chemistry 2e says of a whole family, for the pairs without an equation
     * (sentences and what was left out: factory polish/v1.97.0-rule-sources.md).
     */
    private fun byRule(a: Element, b: Element): CollideResult.ReactsByRule? {
        val metal = listOf(a, b).firstOrNull { it.category in RULE_METALS } ?: return null
        val other = if (metal === a) b else a
        val missing = L10n("这一对的方程式这里还没有收录。", " The equation for this pair is not in the library yet.")
        if (other.symbol == "S") {
            // Alkali and alkaline-earth metals have their own equations with sulfur; this is for the others.
            if (metal.category == ElementCategory.ALKALI_METAL || metal.symbol in RULE_LEFT_OUT || metal.symbol in SULFIDE_LEFT_OUT) return null
            return CollideResult.ReactsByRule(
                L10n(
                    "${metal.nameZh}是金属。硫和氧一样，表现出明显的非金属性：它能氧化金属，生成各种二元硫化物，硫在其中显 −2 价。" + missing.zh,
                    "${metal.nameEn} is a metal. Like oxygen, sulfur behaves as a distinct nonmetal: it oxidises metals, giving a variety of binary sulfides in which sulfur has the oxidation state 2−." + missing.en,
                ),
                OPENSTAX_18_10,
            )
        }
        // The two rules below are stated for the alkali metals and for the d- and f-block only.
        if (metal.category == ElementCategory.POST_TRANSITION) return null
        if (metal.category == ElementCategory.ALKALI_METAL) {
            // Nitrogen is not among the partners (QA q17-4): the pair has a note instead, see alkaliNitrogenNote.
            if (other.symbol !in ALKALI_PARTNERS) return null
            return CollideResult.ReactsByRule(
                L10n(
                    "${metal.nameZh}是碱金属。碱金属很活泼，能和大多数非金属直接化合，生成含 +1 价金属离子的二元离子化合物。" + missing.zh,
                    "${metal.nameEn} is an alkali metal. The alkali metals are very reactive: they combine directly with most nonmetals, giving binary ionic compounds that contain 1+ metal ions." + missing.en,
                ),
                OPENSTAX_18_1,
            )
        }
        if (other.symbol !in HALOGENS || metal.group == 12 || metal.symbol in RULE_LEFT_OUT || (other.symbol == "I" && metal.symbol in IODIDE_LEFT_OUT)) return null
        val (kindZh, kindEn) =
            when {
                metal.category == ElementCategory.LANTHANIDE -> "镧系金属（f 区元素）" to "a lanthanide (an f-block element)"
                metal.category == ElementCategory.ACTINIDE -> "锕系金属（f 区元素）" to "an actinide (an f-block element)"
                else -> "过渡金属（d 区元素）" to "a transition metal (a d-block element)"
            }
        val fluorine = other.symbol == "F"
        return CollideResult.ReactsByRule(
            L10n(
                "${metal.nameZh}是$kindZh。d 区和 f 区的金属能和卤素直接化合，生成卤化物，往往需要加热。生成哪一种卤化物，取决于金属和卤素的用量，也取决于卤素的氧化能力" +
                    (if (fluorine) "；氟通常把金属氧化到最高价态" else "") + "。" + missing.zh,
                "${metal.nameEn} is $kindEn. The d- and f-block metals react directly with the halogens to form halides; heating is often required. " +
                    "Which halide forms depends on the relative amounts of metal and halogen and on how strong an oxidising agent the halogen is" +
                    (if (fluorine) "; fluorine generally takes a metal to its highest oxidation state" else "") + "." + missing.en,
            ),
            OPENSTAX_19_1,
        )
    }

    /** v1.100.0: fluorine with the elements that had no answer, from the sentence of §18.11 about all the elements. */
    private fun byFluorine(a: Element, b: Element): CollideResult.ReactsByRule? {
        val other =
            when {
                a.symbol == "F" -> b
                b.symbol == "F" -> a
                else -> return null
            }
        if (other.symbol !in FLUORINE_PARTNERS) return null
        return CollideResult.ReactsByRule(
            L10n(
                "氟是已知元素里最强的氧化剂。除了较轻的稀有气体（氦、氖、氩），它能和所有元素直接反应，生成二元氟化物。${other.nameZh}和氟的方程式这里还没有收录。",
                "Fluorine is the most powerful oxidising agent of the known elements. It reacts directly with all of the elements except the lighter noble gases (helium, neon and argon), forming binary fluorides. The equation for ${other.nameEn.lowercase()} and fluorine is not in the library yet.",
            ),
            OPENSTAX_18_11,
        )
    }

    /** v1.100.0: boron with the nonmetals that had no answer, from the sentence of §18.3 about higher temperatures. */
    private fun byBoron(a: Element, b: Element): CollideResult.ReactsByRule? {
        val other =
            when {
                a.symbol == "B" -> b
                b.symbol == "B" -> a
                else -> return null
            }
        if (other.symbol !in BORON_PARTNERS) return null
        return CollideResult.ReactsByRule(
            L10n(
                "单质硼在常温下很不活泼，只和氟、氧反应。温度更高时，它能和碲、稀有气体以外的各种非金属反应。${other.nameZh}和硼的方程式这里还没有收录。",
                "Elemental boron is chemically inert at room temperature, reacting only with fluorine and oxygen. At higher temperatures it reacts with all nonmetals except tellurium and the noble gases. The equation for ${other.nameEn.lowercase()} and boron is not in the library yet.",
            ),
            OPENSTAX_18_3,
        )
    }

    private companion object {
        val RULE_METALS = setOf(ElementCategory.ALKALI_METAL, ElementCategory.TRANSITION_METAL, ElementCategory.POST_TRANSITION, ElementCategory.LANTHANIDE, ElementCategory.ACTINIDE)
        val HALOGENS = setOf("F", "Cl", "Br", "I")

        /** §18.1 says "all the nonmetals"; carbon is left to its own answer (my doubt, see the sources file). Nitrogen has the sentence of §18.7 (QA q16-5). */
        val ALKALI_PARTNERS = setOf("P", "Se")

        /** No stable isotope and rarely handled as the metal: left at "no common direct reaction". */
        val RULE_LEFT_OUT = setOf("Tc", "Pm", "Ac", "Pa", "Np", "Pu", "Am")

        /** Iodides I doubt are made from the elements and have no read source for: left out. */
        val IODIDE_LEFT_OUT = setOf("Mo", "Ru", "Rh", "Re", "Os", "Ir")
        val OPENSTAX_19_1 =
            L10n(
                "OpenStax《Chemistry 2e》第 19.1 节「Occurrence, Preparation, and Properties of Transition Metals and Their Compounds」",
                "OpenStax, Chemistry 2e, §19.1 (Occurrence, Preparation, and Properties of Transition Metals and Their Compounds)",
            )
        /** Sulfides I doubt are made from the elements (gold) or that nobody makes (polonium): left out, no read source either way. */
        val SULFIDE_LEFT_OUT = setOf("Au", "Po")
        val OPENSTAX_18_10 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.10 节「Occurrence, Preparation, and Properties of Sulfur」",
                "OpenStax, Chemistry 2e, §18.10 (Occurrence, Preparation, and Properties of Sulfur)",
            )
        val OPENSTAX_18_1 = L10n("OpenStax《Chemistry 2e》第 18.1 节「Periodicity」", "OpenStax, Chemistry 2e, §18.1 (Periodicity)")

        /** §18.11 says "all of the elements except the lighter noble gases". Oxygen and nitrogen are left out (see the sources file), and so are the radioactive ones. */
        /** §18.3 says "all nonmetals, except tellurium and the noble gases"; hydrogen is left out (my doubt, see the sources file). */
        val BORON_PARTNERS = setOf("C", "P", "S", "Se")
        val OPENSTAX_18_3 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.3 节「Structure and General Properties of the Metalloids」",
                "OpenStax, Chemistry 2e, §18.3 (Structure and General Properties of the Metalloids)",
            )
        val FLUORINE_PARTNERS = setOf("Ga", "Ge", "As", "Se", "Cd", "In", "Sn", "Te", "I", "Hg", "Tl", "Pb", "Bi")
        val OPENSTAX_18_7 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.7 节「Occurrence, Preparation, and Properties of Nitrogen」",
                "OpenStax, Chemistry 2e, §18.7 (Occurrence, Preparation, and Properties of Nitrogen)",
            )
        val OPENSTAX_18_5 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.5 节「Occurrence, Preparation, and Compounds of Hydrogen」",
                "OpenStax, Chemistry 2e, §18.5 (Occurrence, Preparation, and Compounds of Hydrogen)",
            )
        val OPENSTAX_18_9 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.9 节「Occurrence, Preparation, and Compounds of Oxygen」",
                "OpenStax, Chemistry 2e, §18.9 (Occurrence, Preparation, and Compounds of Oxygen)",
            )
        val OPENSTAX_18_11 =
            L10n(
                "OpenStax《Chemistry 2e》第 18.11 节「Occurrence, Preparation, and Properties of Halogens」",
                "OpenStax, Chemistry 2e, §18.11 (Occurrence, Preparation, and Properties of Halogens)",
            )
        private val HALOGEN_OXYGEN =
            L10n(
                "卤素不和氧气直接反应。氧和卤素的二元化合物是有的，要用卤素和含氧的化合物反应来制备。",
                "The halogens do not react directly with oxygen. Binary compounds of oxygen and the halogens exist, and are prepared by reactions of the halogens with oxygen-containing compounds.",
            )
        private val CHLORINE_EXCEPTIONS =
            L10n(
                "氯能和大多数非金属反应，生成共价的分子化合物，但碳、氮气和氧气是明显的例外。",
                "Chlorine attacks most nonmetals, forming covalent molecular compounds; carbon, nitrogen (N₂) and oxygen (O₂) are notable exceptions.",
            )

        /** Where the sentence of a [NO_DIRECT] pair is from, for the pairs whose sentence is OpenStax's (v1.100.0). */
        val NO_DIRECT_SOURCE: Map<Set<String>, L10n> by lazy {
            mapOf(
                setOf("H", "P") to OPENSTAX_18_5,
                setOf("S", "I") to OPENSTAX_18_11,
                setOf("Pd", "O") to OPENSTAX_19_1,
                setOf("O", "Cl") to OPENSTAX_18_9,
                setOf("O", "Br") to OPENSTAX_18_9,
                setOf("O", "I") to OPENSTAX_18_9,
                setOf("C", "Cl") to OPENSTAX_18_11,
                setOf("N", "Cl") to OPENSTAX_18_11,
                setOf("B", "Te") to OPENSTAX_18_3,
            )
        }

        /** Well-known pairs that do not combine directly, with the textbook reason. */
        val NO_DIRECT: Map<Set<String>, L10n> =
            mapOf(
                setOf("Au", "O") to L10n("金很不活泼，即使在高温下也不和氧气反应，所以说「真金不怕火炼」。", "Gold is very unreactive: it does not react with oxygen even at high temperature."),
                setOf("Pt", "O") to L10n("铂很不活泼，在空气中加热也不被氧化，所以能做坩埚和电极。", "Platinum is very unreactive: heating in air does not oxidise it, which is why it is used for crucibles and electrodes."),
                setOf("Ag", "O") to L10n("银不活泼，在空气中加热也不和氧气化合（氧化银受热反而分解）。银器变黑是因为生成了硫化银。", "Silver is unreactive: it does not combine with oxygen even when heated in air (silver oxide decomposes on heating). Silverware tarnishes because silver sulfide forms."),
                // v1.96.0: said in OpenStax Chemistry 2e §18.5, §18.11 and §18.3 (factory polish/v1.96.0-inorganic-sources.md).
                setOf("H", "P") to L10n(
                    "磷化氢（PH₃）不能像氨那样由两种单质直接化合得到。它要用别的办法制备，比如让酸和离子型磷化物反应。",
                    "Unlike ammonia, phosphine (PH₃) cannot be formed by direct union of the elements. It is prepared in other ways, for instance by the action of an acid on an ionic phosphide.",
                ),
                setOf("S", "I") to L10n(
                    "碘不和硫反应。氟、氯、溴都能和硫化合（过量的氟生成 SF₆，氯生成 SCl₂，溴生成 S₂Br₂），碘不能。",
                    "Iodine does not react with sulfur. Fluorine, chlorine and bromine all do (excess fluorine gives SF₆, chlorine SCl₂, bromine S₂Br₂); iodine does not.",
                ),
                // v1.100.0: OpenStax Chemistry 2e §18.9 (halogens and oxygen) and §18.11 (chlorine's exceptions); factory polish/v1.100.0-halogen-oxygen-sources.md.
                // QA q16-5 P2: the library's 2Pd + O₂ → 2PdO spoke against OpenStax §19.1 and was taken out.
                setOf("Pd", "O") to L10n(
                    "加热时，氧气能和过渡元素反应，但钯、铂、银、金除外。",
                    "On heating, oxygen reacts with all of the transition elements except palladium, platinum, silver and gold.",
                ),
                setOf("O", "Cl") to HALOGEN_OXYGEN,
                setOf("O", "Br") to HALOGEN_OXYGEN,
                setOf("O", "I") to HALOGEN_OXYGEN,
                setOf("C", "Cl") to CHLORINE_EXCEPTIONS,
                setOf("N", "Cl") to CHLORINE_EXCEPTIONS,
                setOf("B", "Te") to L10n(
                    "硼在常温下很不活泼，只和氟、氧反应；温度更高时它能和各种非金属反应，但碲和稀有气体除外。",
                    "Boron is chemically inert at room temperature, reacting only with fluorine and oxygen; at higher temperatures it reacts with all nonmetals except tellurium and the noble gases.",
                ),
            )
    }

    private fun Element.isMetal(): Boolean =
        category in setOf(ElementCategory.ALKALI_METAL, ElementCategory.ALKALINE_EARTH, ElementCategory.TRANSITION_METAL, ElementCategory.POST_TRANSITION, ElementCategory.LANTHANIDE, ElementCategory.ACTINIDE)

    private fun Element.isMainGroupMetal(): Boolean = category in setOf(ElementCategory.ALKALI_METAL, ElementCategory.ALKALINE_EARTH, ElementCategory.POST_TRANSITION)

    private fun whyReacts(a: Element, b: Element): L10n {
        val noble = listOf(a, b).firstOrNull { it.category == ElementCategory.NOBLE_GAS }
        if (noble != null) {
            val other = if (noble == a) b else a
            return L10n(
                "稀有气体通常不反应。但${other.nameZh}得电子的能力最强，能把${noble.nameZh}原子的电子拉过来一些，所以它们能化合。",
                "Noble gases normally do not react, but ${other.nameEn} is the strongest electron taker and can pull electrons from ${noble.nameEn}, so they combine.",
            )
        }
        val metal = listOf(a, b).firstOrNull { it.isMetal() }
        if (metal != null) {
            val other = if (metal == a) b else a
            val given = if (metal.isMainGroupMetal()) configuration(metal.atomicNumber).valenceElectrons else null
            val metalZh = if (given != null) "${metal.nameZh}是金属，最外层只有 $given 个电子，容易失去" else "${metal.nameZh}是金属，容易失去电子"
            val metalEn = if (given != null) "${metal.nameEn} is a metal with only $given outer electron${if (given == 1) "" else "s"}, easily lost" else "${metal.nameEn} is a metal and loses electrons easily"
            val outer = configuration(other.atomicNumber).valenceElectrons
            val need = if (other.symbol == "H") 1 else 8 - outer
            val takerZh = if (other.category != ElementCategory.METALLOID && need in 1..4) "${other.nameZh}最外层 $outer 个电子，再得 $need 个就排满" else "${other.nameZh}得电子的能力比${metal.nameZh}强"
            val takerEn = if (other.category != ElementCategory.METALLOID && need in 1..4) "${other.nameEn} has $outer outer electron${if (outer == 1) "" else "s"} and needs $need more to fill its shell" else "${other.nameEn} attracts electrons more strongly than ${metal.nameEn}"
            return L10n(
                "$metalZh；$takerZh。反应时${metal.nameZh}失去电子（化合价升高），${other.nameZh}得到电子（化合价降低）。",
                "$metalEn; $takerEn. In the reaction ${metal.nameEn} loses electrons (oxidation state rises) and ${other.nameEn} gains them (it falls).",
            )
        }
        // Two non-metals (or a metalloid): they share electrons.
        val ea = a.electronegativity
        val eb = b.electronegativity
        val stronger = if (ea != null && eb != null && ea != eb) (if (ea > eb) a else b) else null
        return L10n(
            "${a.nameZh}和${b.nameZh}都不容易失去电子，谁也夺不走对方的，于是共用电子对（共价键）。" + (stronger?.let { "共用的电子对偏向得电子能力更强的${it.nameZh}。" } ?: ""),
            "Neither ${a.nameEn} nor ${b.nameEn} gives up electrons easily, so they share electron pairs (covalent bonds)." + (stronger?.let { " The shared pairs lie closer to ${it.nameEn}, the stronger electron taker." } ?: ""),
        )
    }
}

/** One line for the atom card when the atom has become an ion. */
object IonText {
    private val NOBLE = mapOf(2 to L10n("氦", "helium"), 10 to L10n("氖", "neon"), 18 to L10n("氩", "argon"), 36 to L10n("氪", "krypton"), 54 to L10n("氙", "xenon"), 86 to L10n("氡", "radon"))

    fun explain(element: Element, charge: Int, shells: List<Int>): L10n {
        val n = kotlin.math.abs(charge)
        val electrons = element.atomicNumber - charge
        val shellText = shells.filter { it > 0 }.joinToString("、")
        val like = NOBLE[electrons]
        val lostZh = if (charge > 0) "失去 $n 个电子，带 $n 个单位正电荷" else "得到 $n 个电子，带 $n 个单位负电荷"
        val lostEn = if (charge > 0) "lost $n electron${if (n == 1) "" else "s"}, so it carries $n positive charge${if (n == 1) "" else "s"}" else "gained $n electron${if (n == 1) "" else "s"}, so it carries $n negative charge${if (n == 1) "" else "s"}"
        return if (like != null && electrons > 0) {
            L10n(
                "${element.nameZh}原子$lostZh。现在电子排布是 $shellText，和${like.zh}原子一样最外层排满，所以这种离子很稳定。",
                "The ${element.nameEn} atom has $lostEn. Its electrons are now arranged ${shells.filter { it > 0 }.joinToString(", ")}, the same full outer shell as ${like.en}, which makes this ion stable.",
            )
        } else if (electrons == 0) {
            L10n("${element.nameZh}原子$lostZh，只剩一个原子核（质子）。", "The ${element.nameEn} atom has $lostEn; only the bare nucleus is left.")
        } else {
            L10n("${element.nameZh}原子$lostZh。电子排布变成 $shellText。", "The ${element.nameEn} atom has $lostEn. Its electrons are now arranged ${shells.filter { it > 0 }.joinToString(", ")}.")
        }
    }
}
