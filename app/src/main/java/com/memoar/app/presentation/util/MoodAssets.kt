package com.memoar.app.presentation.util

import com.memoar.app.R
import com.memoar.app.domain.model.Mood

object MoodAssets {
    fun getIconRes(mood: Mood): Int = when (mood) {
        Mood.AMAZING  -> R.drawable.mood_amazing
        Mood.GOOD     -> R.drawable.mood_good
        Mood.OKAY     -> R.drawable.mood_okay
        Mood.ROUGH    -> R.drawable.mood_rough
        Mood.TERRIBLE -> R.drawable.mood_terrible
    }
}
