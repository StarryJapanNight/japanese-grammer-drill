package com.bunpou.drill

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data class Quiz(val sessionId: Long) : NavKey
