package com.example.data.model

import com.example.data.local.CustomVocabEntity
import com.example.data.local.MyWorldCardEntity

enum class AutoSmsBannerStatus {
    SENDING,
    SENT,
    COOLDOWN,
    SETUP_REQUIRED,
    FAILED
}

data class AutoSmsChildBanner(
    val symbolId: String,
    val symbolLabel: String,
    val status: AutoSmsBannerStatus,
    val messageText: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ConfigurableSmsSymbol(
    val symbolId: String,
    val label: String,
    val spokenEn: String,
    val categoryKey: String,
    val categoryTitle: String,
    val defaultEnabled: Boolean
)

data class SmsCategoryOption(
    val key: String,
    val title: String
)

object SymbolSmsMessageBuilder {

    const val CATEGORY_HELP = "HELP"
    const val CATEGORY_MY_WORLD = "MY_WORLD"

    val defaultEnabledSymbolIds: Set<String> = setOf(
        "need_hungry",
        "need_thirsty",
        "need_water",
        "need_toilet",
        "cat_hc_hurt",
        "ctx_hosp_hurts",
        "help_me",
        "help_parent",
        "help_medical",
        "help_uncomfortable"
    )

    val allSmsCategories: List<SmsCategoryOption> = listOf(
        SmsCategoryOption(ChildSymbolCategory.FOOD_DRINKS.key, "Food & Drinks"),
        SmsCategoryOption(ChildSymbolCategory.HEALTH_COMFORT.key, "Health & Comfort"),
        SmsCategoryOption(CATEGORY_HELP, "I Need Help (Urgent)"),
        SmsCategoryOption(ChildSymbolCategory.FEELINGS.key, "Feelings"),
        SmsCategoryOption(ChildSymbolCategory.NEEDS_WANTS.key, "Needs & Wants"),
        SmsCategoryOption(ChildSymbolCategory.PEOPLE.key, "People"),
        SmsCategoryOption(ChildSymbolCategory.ACTIVITIES.key, "Activities"),
        SmsCategoryOption(ChildSymbolCategory.PLACES.key, "Places"),
        SmsCategoryOption(CATEGORY_MY_WORLD, "My World Photos"),
        SmsCategoryOption(ChildSymbolCategory.CUSTOM_SYMBOLS.key, "Custom Symbols")
    )

    fun categoryTitle(key: String): String =
        allSmsCategories.firstOrNull { it.key.equals(key, ignoreCase = true) }?.title
            ?: ChildSymbolCategory.fromKey(key).title.en

    fun allBuiltInSymbols(): List<ConfigurableSmsSymbol> {
        val seen = LinkedHashSet<String>()
        val items = mutableListOf<ConfigurableSmsSymbol>()

        fun addSymbol(id: String, label: String, spokenEn: String, categoryKey: String) {
            if (seen.add(id)) {
                items += ConfigurableSmsSymbol(
                    symbolId = id,
                    label = label,
                    spokenEn = spokenEn,
                    categoryKey = categoryKey,
                    categoryTitle = categoryTitle(categoryKey),
                    defaultEnabled = id in defaultEnabledSymbolIds
                )
            }
        }

        TalkMateCatalog.coreNeedsCards.forEach { card ->
            addSymbol(card.id, card.label.en, card.spokenText.en, card.category.key)
        }
        TalkMateExtendedCatalog.helpCards.forEach { card ->
            addSymbol(card.id, card.label.en, card.spokenText.en, CATEGORY_HELP)
        }
        TalkMateExtendedCatalog.feelingsCards.forEach { feeling ->
            addSymbol(feeling.id, feeling.label.en, feeling.spokenText.en, ChildSymbolCategory.FEELINGS.key)
        }
        ChildSymbolCategory.entries
            .filter { it != ChildSymbolCategory.FEELINGS && it != ChildSymbolCategory.CUSTOM_SYMBOLS }
            .forEach { cat ->
                TalkMateExtendedCatalog.categoryCards(cat).forEach { card ->
                    addSymbol(card.id, card.label.en, card.spokenText.en, card.category.key)
                }
            }
        CommunicationContext.entries.forEach { ctx ->
            TalkMateCatalog.contextCards(ctx).forEach { card ->
                addSymbol(card.id, card.label.en, card.spokenText.en, card.category.key)
            }
        }

        return items
    }

    fun allConfigurableSymbols(
        customVocab: List<CustomVocabEntity>,
        myWorldCards: List<MyWorldCardEntity>
    ): List<ConfigurableSmsSymbol> {
        val base = allBuiltInSymbols().toMutableList()
        val existingIds = base.mapTo(HashSet()) { it.symbolId }

        customVocab
            .filter { it.sectionType != "SENTENCE" }
            .forEach { custom ->
                val id = "custom_${custom.id}"
                if (existingIds.add(id)) {
                    val catKey = if (custom.sectionType == "NEEDS") {
                        ChildSymbolCategory.NEEDS_WANTS.key
                    } else if (ChildSymbolCategory.entries.any { it.key.equals(custom.subCategory, true) }) {
                        ChildSymbolCategory.fromKey(custom.subCategory).key
                    } else {
                        ChildSymbolCategory.CUSTOM_SYMBOLS.key
                    }
                    base += ConfigurableSmsSymbol(
                        symbolId = id,
                        label = custom.labelEn,
                        spokenEn = custom.spokenEn,
                        categoryKey = catKey,
                        categoryTitle = categoryTitle(catKey),
                        defaultEnabled = false
                    )
                }
            }

        myWorldCards.forEach { world ->
            val id = "world_${world.id}"
            if (existingIds.add(id)) {
                base += ConfigurableSmsSymbol(
                    symbolId = id,
                    label = world.title,
                    spokenEn = world.spokenMessageEn,
                    categoryKey = CATEGORY_MY_WORLD,
                    categoryTitle = categoryTitle(CATEGORY_MY_WORLD),
                    defaultEnabled = false
                )
            }
        }

        return base
    }

    fun buildDynamicMessage(
        symbolId: String,
        symbolLabel: String,
        spokenEn: String,
        childName: String,
        customMessage: String
    ): String {
        val name = childName.trim().ifBlank { "Your child" }
        val customTrimmed = customMessage.trim()
        if (customTrimmed.isNotEmpty()) {
            return customTrimmed
                .replace("{childName}", name, ignoreCase = true)
                .replace("{child}", name, ignoreCase = true)
                .take(450)
        }

        return when (symbolId) {
            "need_hungry" -> "$name is hungry and needs food. Please help."
            "need_thirsty" -> "$name is thirsty and needs a drink. Please help."
            "need_water" -> "$name needs water."
            "need_food" -> "$name needs food. Please help."
            "need_play" -> "$name would like to play."
            "need_sleep" -> "$name wants to rest or sleep."
            "need_toilet", "ctx_travel_restroom" -> "$name needs the toilet. Please assist."
            "need_parent", "help_parent" -> "$name wants their parent right away."
            "need_break", "ctx_school_quiet", "help_quiet" -> "$name needs a quiet break right now."
            "need_outside" -> "$name wants to go outside."
            "need_toy" -> "$name wants their favourite toy."
            "ctx_hosp_hurts", "cat_hc_hurt" -> "$name is experiencing pain and needs help."
            "cat_hc_loud", "ctx_travel_loud" -> "$name says it is too loud and needs quiet support."
            "help_me" -> "$name tapped Help Me and needs immediate assistance."
            "help_come_here" -> "$name is asking you to come here right now."
            "help_uncomfortable" -> "$name feels uncomfortable and needs help."
            "help_medical" -> "$name needs medical help immediately. Please respond."
            "feel_happy" -> "$name is feeling happy."
            "feel_sad" -> "$name is feeling sad and may need comfort."
            "feel_angry" -> "$name is feeling angry and needs calm support."
            "feel_scared" -> "$name is feeling scared. Please check in."
            "feel_tired" -> "$name is feeling tired and may need rest."
            "feel_excited" -> "$name is feeling excited."
            "feel_confused" -> "$name is feeling confused and may need help."
            "feel_uncomfortable" -> "$name is feeling uncomfortable. Please check in."
            "feel_dont_know" -> "$name is unsure how they are feeling right now."
            else -> {
                val cleanLabel = symbolLabel.trim().ifBlank { "a symbol" }
                val cleanSpoken = spokenEn.trim()
                if (cleanSpoken.isNotBlank() && !cleanSpoken.equals(cleanLabel, ignoreCase = true)) {
                    "$name tapped '$cleanLabel': $cleanSpoken"
                } else {
                    "$name tapped '$cleanLabel'."
                }
            }
        }.take(450)
    }
}
