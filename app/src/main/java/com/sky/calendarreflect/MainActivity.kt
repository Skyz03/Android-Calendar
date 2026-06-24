package com.sky.calendarreflect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sky.calendarreflect.data.repository.AuthRepository
import com.sky.calendarreflect.ui.navigation.NavGraph
import com.sky.calendarreflect.ui.theme.CalendarReflectTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalendarReflectTheme {
                NavGraph(authRepository = authRepository)
            }
        }
    }
}
