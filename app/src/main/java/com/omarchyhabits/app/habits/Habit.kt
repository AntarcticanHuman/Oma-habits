package com.omarchyhabits.app.habits

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** What a habit is measured in. */
enum class TargetType {
    STEPS,   // steps (auto-tracked via Health Connect when available)
    MINUTES, // e.g. reading, meditation
    PAGES,   // e.g. books read
    COUNT,   // generic occurrences
}

/**
 * A single habit the user wants to track.
 *
 * @param targetValue the daily goal for [targetType]
 * @param color accent color used in the heatmap / row
 * @param active whether the habit is currently shown in the active list
 */
data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val targetType: TargetType = TargetType.COUNT,
    val targetValue: Int = 1,
    val color: Int = 0xFF9ECE6A.toInt(),
    val active: Boolean = true,
    val createdAt: Instant = Instant.now(),
) {
    fun withName(name: String) = copy(name = name)
    fun withTarget(targetType: TargetType, targetValue: Int) =
        copy(targetType = targetType, targetValue = targetValue)
    fun withColor(color: Int) = copy(color = color)
    fun setActive(active: Boolean) = copy(active = active)
}

/**
 * A recorded completion for a habit on a given [date].
 *
 * @param value the measured value (e.g. steps taken, pages read)
 */
data class HabitCompletion(
    val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val date: LocalDate,
    val value: Int,
    val createdAt: Instant = Instant.now(),
) {
    fun withValue(value: Int) = copy(value = value)
}
