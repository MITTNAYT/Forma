package com.forma.app.core.widget

import com.forma.app.data.local.dao.HabitCompletionDao
import com.forma.app.data.local.dao.HabitDao
import com.forma.app.domain.repository.UserPreferencesRepository
import com.forma.app.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun habitDao(): HabitDao
    fun habitCompletionDao(): HabitCompletionDao
    fun userPreferencesRepository(): UserPreferencesRepository
    fun toggleHabitCompletionUseCase(): ToggleHabitCompletionUseCase
}

