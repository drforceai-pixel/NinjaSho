package com.example.game

import com.example.data.KnifeRarity
import com.example.data.OrigamiKnife
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

object OrigamiKnifeCatalog {
    private const val BASE_SEED = 20260401L

    private val prefixesFa = listOf(
        "تیغه", "خنجر", "کاغذتیغ", "سایه‌تیغ", "نوربر", "طوفان‌بر",
        "اوریگامی", "کریستال", "شفق", "شب‌شکن", "الماس", "آذرخش",
        "افق", "اختر", "تندباد", "تیزپا",
    )
    private val suffixesFa = listOf(
        "بنفش", "فیروزه‌ای", "یاقوت", "زرین", "سایه", "کیهانی",
        "نئونی", "یخی", "آتشین", "زبرجد", "مخملی", "فولادین",
        "سپید", "تاریک", "مرموز", "اژدها",
    )
    private val prefixesEn = listOf(
        "Fold", "Kite", "Crane", "Shard", "Prism", "Vortex",
        "Zenith", "Cipher", "Vector", "Shadow", "Nova", "Pulse",
        "Aegis", "Specter", "Drifter", "Eclipse",
    )
    private val suffixesEn = listOf(
        "Edge", "Fang", "Talon", "Dart", "Spire", "Wing",
        "Needle", "Crescent", "Lotus", "Viper", "Katana", "Blade",
        "Reaver", "Spark", "Wisp", "Crest",
    )

    private val origamiMaterialsEn = listOf(
        "Washi Paper", "Dyed Silk Fold", "Crisp Foil", "Carbon Sheet", "Obsidian Vellum", "Astral Parchment",
    )
    private val origamiFoldsEn = listOf(
        "Center Valley", "Zigzag Rib", "Chevron Crease", "Twin Pleat", "Kite Spine", "Diamond Gusset",
    )
    private val origamiMaterialsFa = listOf(
        "کاغذ واشی", "ابریشم تاشده", "فویل براق", "ورق کربن", "کاغذ آبسیدین", "طومار کیهانی",
    )
    private val origamiFoldsFa = listOf(
        "تای مرکزی", "شیار زیگزاگ", "چین هفتی", "دوتای متقارن", "ستون بادبادکی", "پهلوی الماسی",
    )

    fun craftDetails(knife: OrigamiKnife, isPersian: Boolean): String {
        val rarityLabel = if (isPersian) knife.rarity.labelFa else knife.rarity.labelEn
        val mat = if (isPersian) {
            origamiMaterialsFa[knife.index % origamiMaterialsFa.size]
        } else {
            origamiMaterialsEn[knife.index % origamiMaterialsEn.size]
        }
        val fold = if (isPersian) {
            origamiFoldsFa[(knife.bladeStyle + knife.notchCount) % origamiFoldsFa.size]
        } else {
            origamiFoldsEn[(knife.bladeStyle + knife.notchCount) % origamiFoldsEn.size]
        }
        return "$rarityLabel • $mat • $fold"
    }

    private val palettePairs = listOf(
        Triple(0xFF2EE59DL, 0xFF22D3EEL, 0xFF2EE59DL), // Mint / Cyan (Crane Origami signature)
        Triple(0xFF34D399L, 0xFF0EA5E9L, 0xFF22D3EEL), // Emerald / Aqua
        Triple(0xFF60A5FAL, 0xFFA855F7L, 0xFF93C5FDL), // Mist Blue / Violet
        Triple(0xFFE0F2FEL, 0xFF38BDF8L, 0xFF7DD3FCL), // Lotus Ice / Cyan
        Triple(0xFFF43F5EL, 0xFF9F1239L, 0xFFFB7185L), // Apple Crimson
        Triple(0xFFFACC15L, 0xFFD97706L, 0xFFFDE047L), // Gold Origami
        Triple(0xFFF472B6L, 0xFF9D174DL, 0xFFF9A8D4L), // Sakura Neon
        Triple(0xFF818CF8L, 0xFF4338CAL, 0xFFA5B4FCL), // Indigo Rift
        Triple(0xFFFB923CL, 0xFFC2410CL, 0xFFFDBA74L), // Solar Flare
        Triple(0xFF2DD4BFL, 0xFF0F766EL, 0xFF99F6E4L), // Teal Blade
    )

    private val cache = HashMap<Int, OrigamiKnife>()

    fun rarityForIndex(index: Int): KnifeRarity = when {
        index <= 2 -> KnifeRarity.COMMON
        index <= 5 -> KnifeRarity.UNCOMMON
        index <= 9 -> KnifeRarity.RARE
        index <= 14 -> KnifeRarity.EPIC
        index <= 20 -> KnifeRarity.MYTHIC
        index <= 25 -> KnifeRarity.LEGENDARY
        else -> {
            val cycle = (index - 26) % 6
            when (cycle) {
                0 -> KnifeRarity.RARE
                1 -> KnifeRarity.EPIC
                2 -> KnifeRarity.MYTHIC
                3 -> KnifeRarity.EPIC
                4 -> KnifeRarity.MYTHIC
                else -> KnifeRarity.LEGENDARY
            }
        }
    }

    /**
     * Exact pricing formula:
     * index 0 is free; others = ((roundToInt(base * (index/6 * 0.24 + 1)^1.18) + index * 22) + 5) / 10 * 10
     */
    fun priceForIndex(index: Int): Int {
        if (index <= 0) return 0
        val base = rarityForIndex(index).basePrice.toDouble()
        val scale = (index.toDouble() / 6.0 * 0.24 + 1.0).pow(1.18)
        val raw = (base * scale).roundToInt() + index * 22
        return ((raw + 5) / 10) * 10
    }

    fun getKnife(index: Int): OrigamiKnife {
        val safeIdx = index.coerceAtLeast(0)
        cache[safeIdx]?.let { return it }
        val built = generateKnife(safeIdx)
        cache[safeIdx] = built
        return built
    }

    fun getKnifeById(id: String): OrigamiKnife {
        val idx = id.removePrefix("origami_").toIntOrNull() ?: 0
        return getKnife(idx)
    }

    fun getRange(startIndex: Int, count: Int): List<OrigamiKnife> {
        val list = ArrayList<OrigamiKnife>(count)
        for (i in 0 until count) {
            list.add(getKnife(startIndex + i))
        }
        return list
    }

    private fun generateKnife(index: Int): OrigamiKnife {
        val rarity = rarityForIndex(index)
        val price = priceForIndex(index)
        if (index == 0) {
            return OrigamiKnife(
                index = 0,
                id = "origami_0",
                nameFa = "اوریگامی درنا",
                nameEn = "Crane Origami",
                rarity = KnifeRarity.COMMON,
                price = 0,
                primaryColorHex = 0xFF2EE59DL,
                secondaryColorHex = 0xFF22D3EEL,
                glowColorHex = 0xFF2EE59DL,
                bladeStyle = 0,
                notchCount = 0,
                trailColorHex = 0xFF22D3EEL,
                facetAngle = 18f,
            )
        }
        val rng = Random(BASE_SEED + index.toLong() * 7919L)
        val pFa = prefixesFa[rng.nextInt(prefixesFa.size)]
        val sFa = suffixesFa[rng.nextInt(suffixesFa.size)]
        val pEn = prefixesEn[rng.nextInt(prefixesEn.size)]
        val sEn = suffixesEn[rng.nextInt(suffixesEn.size)]
        val palette = palettePairs[rng.nextInt(palettePairs.size)]
        val bladeStyle = rng.nextInt(6)
        val notchCount = rng.nextInt(4)
        val facetAngle = 10f + rng.nextFloat() * 24f

        val (finalFa, finalEn, finalStyle, finalPalette) = when (index) {
            1 -> Quad("نیش شکوفه", "Sakura Fang", 1, palettePairs[1])
            2 -> Quad("تیغه مه", "Mist Spire", 2, palettePairs[2])
            3 -> Quad("نیزه نیلوفر", "Lotus Lance", 3, palettePairs[3])
            else -> Quad(
                if (index > 25) "$pFa $sFa #$index" else "$pFa $sFa",
                if (index > 25) "$pEn $sEn #$index" else "$pEn $sEn",
                bladeStyle,
                palette,
            )
        }

        return OrigamiKnife(
            index = index,
            id = "origami_$index",
            nameFa = finalFa,
            nameEn = finalEn,
            rarity = rarity,
            price = price,
            primaryColorHex = finalPalette.first,
            secondaryColorHex = finalPalette.second,
            glowColorHex = finalPalette.third,
            bladeStyle = finalStyle,
            notchCount = notchCount,
            trailColorHex = finalPalette.third,
            facetAngle = facetAngle,
        )
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
