package com.memoar.app.domain.model

data class Highlight(
    val id: Long = 0,
    val text: String,
    val category: Category? = null,
    val photoUri: String? = null,
    val orderIndex: Int = 0
)
