package com.omarchyhabits.app.habits

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

interface HabitRepository {
    suspend fun getHabits(): List<Habit>
    suspend fun addHabit(habit: Habit): String
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(id: String)
    suspend fun getCompletions(habitId: String): List<HabitCompletion>
    suspend fun getCompletion(habitId: String, date: LocalDate): HabitCompletion?
    suspend fun addOrUpdateCompletion(completion: HabitCompletion)
    suspend fun deleteCompletion(id: String)
}

/**
 * In-memory implementation of [HabitRepository].
 *
 * Backed by concurrent maps so it's safe to call from any dispatcher. Later
 * this can be swapped for Room / DataStore without changing the call sites.
 */
class InMemoryHabitRepository : HabitRepository {
    private val habits = ConcurrentHashMap<String, Habit>()
    private val completions = ConcurrentHashMap<String, HabitCompletion>()
    private val mutex = Mutex()

    override suspend fun getHabits(): List<Habit> =
        mutex.withLock { habits.values.toList().sortedBy { it.createdAt } }

    override suspend fun addHabit(habit: Habit): String = mutex.withLock {
        habits[habit.id] = habit
        habit.id
    }

    override suspend fun updateHabit(habit: Habit) = mutex.withLock {
        require(habits.containsKey(habit.id)) { "Unknown habit id: ${habit.id}" }
        habits[habit.id] = habit
    }

    override suspend fun deleteHabit(id: String) = mutex.withLock {
        habits.remove(id)
        val toRemove = completions.values.filter { it.habitId == id }.map { it.id }
        toRemove.forEach { completions.remove(it) }
    }

    override suspend fun getCompletions(habitId: String): List<HabitCompletion> =
        mutex.withLock {
            completions.values
                .filter { it.habitId == habitId }
                .sortedBy { it.date }
                .toList()
        }

    override suspend fun getCompletion(habitId: String, date: LocalDate): HabitCompletion? =
        mutex.withLock {
            completions.values.firstOrNull { it.habitId == habitId && it.date == date }
        }

    override suspend fun addOrUpdateCompletion(completion: HabitCompletion) = mutex.withLock {
        val existing = getCompletion(completion.habitId, completion.date)
        if (existing != null) {
            completions[existing.id] = completion.withValue(completion.value)
        } else {
            completions[completion.id] = completion
        }
    }

    override suspend fun deleteCompletion(id: String) = mutex.withLock {
        completions.remove(id)
        Unit
    }
}
