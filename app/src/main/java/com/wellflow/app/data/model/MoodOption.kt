package com.wellflow.app.data.model

/**
 * Data class representing a mood option for mood selection
 */
data class MoodOption(
    val emoji: String,
    val name: String
) {
    companion object {
        fun getDefaultMoods(): List<MoodOption> {
            return listOf(
                MoodOption("😊", "Happy"),
                MoodOption("😌", "Relaxed"),
                MoodOption("😐", "Neutral"),
                MoodOption("😔", "Sad"),
                MoodOption("😢", "Crying"),
                MoodOption("😡", "Angry"),
                MoodOption("😰", "Anxious"),
                MoodOption("😴", "Sleepy"),
                MoodOption("🤩", "Excited"),
                MoodOption("🥳", "Celebratory")
            )
        }
    }
}
