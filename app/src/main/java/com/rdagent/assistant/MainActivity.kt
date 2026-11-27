package com.rdagent.assistant

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rdagent.assistant.navigation.AppNav
import com.rdagent.assistant.ui.home.HomeScreen
import com.rdagent.assistant.ui.lock.LockScreen
import com.rdagent.assistant.ui.theme.RDAgentAssistantTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RDAgentAssistantTheme {
                FoundationNavHost()
            }
        }
    }
}

@Composable
fun FoundationNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppNav.startDestination,
    ) {
        composable(AppNav.LOCK) {
            LockScreen(
                onUnlocked = {
                    navController.navigate(AppNav.HOME) {
                        popUpTo(AppNav.LOCK) {
                            inclusive = AppNav.removeLockFromBackStack
                        }
                    }
                },
            )
        }
        composable(AppNav.HOME) {
            HomeScreen()
        }
    }
}
