package com.jobtracker.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.jobtracker.pro.presentation.navigation.BottomNavBar
import com.jobtracker.pro.presentation.navigation.NavGraph
import com.jobtracker.pro.presentation.navigation.Screen
import com.jobtracker.pro.presentation.navigation.bottomNavItems
import com.jobtracker.pro.presentation.screen.auth.AuthState
import com.jobtracker.pro.presentation.screen.auth.AuthViewModel
import com.jobtracker.pro.presentation.screen.auth.LoginScreen
import com.jobtracker.pro.presentation.theme.JobTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-Activity entry point.
 * Handles Google Sign-In launcher and shows either [LoginScreen] or the main
 * app shell depending on [AuthState].
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            JobTrackerTheme {
                val authViewModel: AuthViewModel = hiltViewModel()
                val authState by authViewModel.authState.collectAsStateWithLifecycle()

                // ── Google Sign-In launcher ───────────────────────────────────
                val googleSignInLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    try {
                        val account = task.getResult(ApiException::class.java)
                        account.idToken?.let { authViewModel.onGoogleSignInResult(it) }
                    } catch (e: ApiException) {
                        // Sign-in failed — state stays Unauthenticated automatically
                    }
                }

                fun launchGoogleSignIn() {
                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build()
                    val client = GoogleSignIn.getClient(this, gso)
                    googleSignInLauncher.launch(client.signInIntent)
                }

                // ── Auth gate ─────────────────────────────────────────────────
                when (authState) {
                    is AuthState.Authenticated -> {
                        // Main app shell
                        val navController = rememberNavController()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route
                        val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }

                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            contentWindowInsets = WindowInsets(0),
                            bottomBar = {
                                if (showBottomBar) {
                                    BottomNavBar(
                                        currentRoute = currentRoute,
                                        onNavigate = { screen ->
                                            navController.navigate(screen.route) {
                                                popUpTo(Screen.Dashboard.route) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            NavGraph(
                                navController = navController,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    else -> {
                        // Show LoginScreen for Loading, Unauthenticated, SigningIn, Error
                        LoginScreen(
                            authState = authState,
                            onSignInClick = { launchGoogleSignIn() }
                        )
                    }
                }
            }
        }
    }
}
