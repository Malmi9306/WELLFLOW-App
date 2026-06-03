package com.wellflow.app.ui.onboarding

/**
 * Data class representing an onboarding page
 */
data class OnboardingPage(
    val icon: String,
    val title: String,
    val description: String,
    val type: OnboardingPageType
)

/**
 * Enum for different types of onboarding pages
 */
enum class OnboardingPageType {
    WELCOME,
    FEATURES,
    GETTING_STARTED
}

/**
 * Companion object with predefined onboarding pages
 */
object OnboardingPages {
    
    val pages = listOf(
        OnboardingPage(
            icon = "🌊",
            title = "Welcome to WellFlow",
            description = "Your personal wellness companion for building healthy habits and tracking your daily progress",
            type = OnboardingPageType.WELCOME
        ),
        OnboardingPage(
            icon = "🚀",
            title = "Ready to Start?",
            description = "Begin your wellness journey today and build the healthy lifestyle you've always wanted",
            type = OnboardingPageType.GETTING_STARTED
        )
    )
}

