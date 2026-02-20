package com.memoar.app.domain.model

enum class Category(val label: String, val emoji: String) {
    WORK("Work", "\uD83D\uDCBC"),
    HEALTH("Health", "\uD83D\uDCAA"),
    RELATIONSHIP("Relationship", "\u2764\uFE0F"),
    LEARNING("Learning", "\uD83D\uDCDA"),
    FUN("Fun", "\uD83C\uDFAE"),
    SELF_CARE("Self-care", "\uD83E\uDDD8")
}
