package com.example.mcpdemo.home

import java.util.Locale

enum class GreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING
}

enum class ActivityStatus {
    COMPLETED,
    IN_PROGRESS
}

enum class ActivityFilter {
    ALL,
    COMPLETED,
    IN_PROGRESS
}

data class HomeUserProfile(
    val displayName: String,
    val email: String,
    val initials: String,
    val rememberMe: Boolean
)

data class HomeActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val status: ActivityStatus
)

data class HomeSummary(
    val totalCount: Int,
    val completedCount: Int,
    val inProgressCount: Int
)

object HomeDashboardLogic {

    private val EMAIL_TOKEN_SEPARATORS = Regex("[._\\-+\\s]+")
    private val WHITESPACE_REGEX = Regex("\\s+")

    fun greetingPeriodForHour(hourOfDay: Int): GreetingPeriod {
        val normalizedHour = ((hourOfDay % 24) + 24) % 24
        return when (normalizedHour) {
            in 5..11 -> GreetingPeriod.MORNING
            in 12..17 -> GreetingPeriod.AFTERNOON
            else -> GreetingPeriod.EVENING
        }
    }

    fun resolveDisplayName(
        explicitName: String?,
        email: String,
        fallbackName: String = "Người dùng"
    ): String {
        val trimmedName = explicitName?.trim().orEmpty()
        if (trimmedName.isNotEmpty()) {
            return trimmedName.replace(WHITESPACE_REGEX, " ")
        }

        val localPart = email.trim().substringBefore('@').trim()
        if (localPart.isEmpty()) {
            return fallbackName
        }

        val tokens = localPart
            .split(EMAIL_TOKEN_SEPARATORS)
            .filter { it.isNotBlank() }

        if (tokens.isEmpty()) {
            return fallbackName
        }

        return tokens.joinToString(" ") { token ->
            token.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
            }
        }
    }

    fun resolveInitials(displayName: String): String {
        val words = displayName
            .trim()
            .split(WHITESPACE_REGEX)
            .filter { it.isNotBlank() }

        if (words.isEmpty()) {
            return "U"
        }

        return if (words.size == 1) {
            words.first().take(2).uppercase(Locale.ROOT)
        } else {
            val first = words.first().first().uppercaseChar()
            val last = words.last().first().uppercaseChar()
            "$first$last"
        }
    }

    fun buildUserProfile(
        explicitName: String?,
        email: String,
        rememberMe: Boolean,
        fallbackName: String = "Người dùng"
    ): HomeUserProfile {
        val sanitizedEmail = email.trim()
        val displayName = resolveDisplayName(explicitName, sanitizedEmail, fallbackName)
        return HomeUserProfile(
            displayName = displayName,
            email = sanitizedEmail,
            initials = resolveInitials(displayName),
            rememberMe = rememberMe
        )
    }

    fun calculateSummary(items: List<HomeActivityItem>): HomeSummary {
        val completed = items.count { it.status == ActivityStatus.COMPLETED }
        val inProgress = items.count { it.status == ActivityStatus.IN_PROGRESS }
        return HomeSummary(
            totalCount = items.size,
            completedCount = completed,
            inProgressCount = inProgress
        )
    }

    fun filterActivities(
        items: List<HomeActivityItem>,
        query: String,
        filter: ActivityFilter
    ): List<HomeActivityItem> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        return items.filter { item ->
            val matchesFilter = when (filter) {
                ActivityFilter.ALL -> true
                ActivityFilter.COMPLETED -> item.status == ActivityStatus.COMPLETED
                ActivityFilter.IN_PROGRESS -> item.status == ActivityStatus.IN_PROGRESS
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                item.title.lowercase(Locale.ROOT).contains(normalizedQuery) ||
                item.subtitle.lowercase(Locale.ROOT).contains(normalizedQuery)
            matchesFilter && matchesQuery
        }
    }
}
