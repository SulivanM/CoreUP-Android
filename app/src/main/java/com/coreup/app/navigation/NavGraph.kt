package com.coreup.app.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.coreup.app.ui.screens.ai.AiScreen
import com.coreup.app.ui.screens.auth.LoginScreen
import com.coreup.app.ui.screens.auth.LoginViewModel
import com.coreup.app.ui.screens.auth.RegisterScreen
import com.coreup.app.ui.screens.exercises.ExerciseDetailScreen
import com.coreup.app.ui.screens.exercises.ExercisesScreen
import com.coreup.app.ui.screens.friends.FriendProgramsScreen
import com.coreup.app.ui.screens.friends.FriendsScreen
import com.coreup.app.ui.screens.home.HomeScreen
import com.coreup.app.ui.screens.profile.ProfileScreen
import com.coreup.app.ui.screens.programs.ProgramsScreen
import com.coreup.app.ui.screens.workout.WorkoutSessionScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class Screen(val route: String) {
    object Login          : Screen("login")
    object Home           : Screen("home")
    object Exercises      : Screen("exercises")
    object Programs       : Screen("programs")
    object Friends        : Screen("friends")
    object Ai             : Screen("ai")
    object WorkoutSession : Screen("workout/{programId}/{programName}") {
        fun route(id: Int, name: String) = "workout/$id/${name.encodeURLSegment()}"
    }
    object Profile : Screen("profile")
    object FriendPrograms : Screen("friend_programs/{friendId}/{friendName}") {
        fun route(id: Int, name: String) = "friend_programs/$id/${name.encodeURLSegment()}"
    }
    object Register : Screen("register")
    object ExerciseDetail : Screen("exercise/{exerciseId}") {
        fun route(id: Int) = "exercise/$id"
    }
}

private fun String.encodeURLSegment() = java.net.URLEncoder.encode(this, "UTF-8")

@HiltViewModel
class AppViewModel @Inject constructor(
    private val tokenStore: TokenStore
) : ViewModel() {

    val authState = tokenStore.tokenFlow
        .map { token ->
            if (!token.isNullOrBlank()) {
                RetrofitClient.setToken(token)
                true
            } else {
                false
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun logout() = viewModelScope.launch {
        tokenStore.clearToken()
        RetrofitClient.setToken("")
    }
}

private val enterTransition: EnterTransition = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 }
private val exitTransition: ExitTransition  = fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 4 }
private val popEnter: EnterTransition       = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 }
private val popExit: ExitTransition         = fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 4 }

@Composable
fun NavGraph(vm: AppViewModel = hiltViewModel()) {
    val authState by vm.authState.collectAsState()
    val navController = rememberNavController()

    LaunchedEffect(authState) {
        when (authState) {
            true -> navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
            false -> {}
            null  -> {}
        }
    }

    NavHost(
        navController    = navController,
        startDestination = Screen.Login.route,
        enterTransition  = { enterTransition },
        exitTransition   = { exitTransition },
        popEnterTransition = { popEnter },
        popExitTransition  = { popExit }
    ) {
        composable(Screen.Login.route) {
            val loginVm: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = loginVm,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegistered = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { navController.navigate(it) },
                onLogout   = {
                    vm.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onProfile  = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.Exercises.route) {
            ExercisesScreen(
                onBack           = { navController.popBackStack() },
                onViewDetail     = { id -> navController.navigate(Screen.ExerciseDetail.route(id)) }
            )
        }
        composable(
            route     = Screen.ExerciseDetail.route,
            arguments = listOf(navArgument("exerciseId") { type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("exerciseId") ?: return@composable
            ExerciseDetailScreen(
                exerciseId = id,
                onBack     = { navController.popBackStack() }
            )
        }
        composable(Screen.Programs.route) {
            ProgramsScreen(
                onBack         = { navController.popBackStack() },
                onStartWorkout = { id, name ->
                    navController.navigate(Screen.WorkoutSession.route(id, name))
                }
            )
        }
        composable(
            route     = Screen.WorkoutSession.route,
            arguments = listOf(
                navArgument("programId")   { type = NavType.IntType },
                navArgument("programName") { type = NavType.StringType }
            )
        ) { back ->
            val id   = back.arguments?.getInt("programId") ?: return@composable
            val name = back.arguments?.getString("programName")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            } ?: ""
            WorkoutSessionScreen(
                programId   = id,
                programName = name,
                onBack      = { navController.popBackStack() }
            )
        }
        composable(Screen.Friends.route) {
            FriendsScreen(
                onBack              = { navController.popBackStack() },
                onViewFriendPrograms = { id, name ->
                    navController.navigate(Screen.FriendPrograms.route(id, name))
                }
            )
        }
        composable(Screen.Ai.route) {
            AiScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Profile.route) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route     = Screen.FriendPrograms.route,
            arguments = listOf(
                navArgument("friendId")   { type = NavType.IntType },
                navArgument("friendName") { type = NavType.StringType }
            )
        ) { back ->
            val id   = back.arguments?.getInt("friendId") ?: return@composable
            val name = back.arguments?.getString("friendName")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            } ?: ""
            FriendProgramsScreen(
                friendId   = id,
                friendName = name,
                onBack     = { navController.popBackStack() }
            )
        }
    }
}
