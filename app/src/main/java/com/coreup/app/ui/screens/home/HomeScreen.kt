package com.coreup.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.navigation.Screen
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeStats(val exercises: Int, val programs: Int, val friends: Int)

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName
    private val _stats = MutableStateFlow<HomeStats?>(null)
    val stats: StateFlow<HomeStats?> = _stats
    private val _pendingRequests = MutableStateFlow(0)
    val pendingRequests: StateFlow<Int> = _pendingRequests

    init {
        viewModelScope.launch {
            try {
                val res = RetrofitClient.api.getMyInfo()
                if (res.isSuccessful) {
                    val u = res.body()?.user
                    _firstName.value = u?.firstName?.takeIf { it.isNotBlank() }
                        ?: u?.email?.substringBefore("@")
                        ?: ""
                }
            } catch (_: Exception) {}
        }
        viewModelScope.launch {
            try {
                val ex   = RetrofitClient.api.getExercises().body()?.data?.size    ?: 0
                val prog = RetrofitClient.api.getPrograms().body()?.data?.size     ?: 0
                val fr   = RetrofitClient.api.getFriends().body()?.data?.size      ?: 0
                val req  = RetrofitClient.api.getFriendRequests().body()?.data?.size ?: 0
                _stats.value = HomeStats(ex, prog, fr)
                _pendingRequests.value = req
            } catch (_: Exception) {}
        }
    }
}

data class NavItem(val icon: ImageVector, val label: String, val route: String, val description: String, val badge: Int = 0)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, onLogout: () -> Unit, onProfile: () -> Unit = {}, vm: HomeViewModel = hiltViewModel()) {
    val firstName       by vm.firstName.collectAsState()
    val stats           by vm.stats.collectAsState()
    val pendingRequests by vm.pendingRequests.collectAsState()

    val navItems = listOf(
        NavItem(Icons.Default.FitnessCenter,            "EXERCICES",  Screen.Exercises.route, "Bibliothèque complète"),
        NavItem(Icons.AutoMirrored.Filled.Assignment,   "PROGRAMMES", Screen.Programs.route,  "Mes programmes"),
        NavItem(Icons.Default.People,                   "AMIS",       Screen.Friends.route,   "Communauté",      pendingRequests),
        NavItem(Icons.Default.Psychology,               "IA COACH",   Screen.Ai.route,        "Assistant Coming Soon"),
        NavItem(Icons.Default.Person,                   "PROFIL",     Screen.Profile.route,   "Mon compte"),
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val inf = rememberInfiniteTransition(label = "home_bg")
    val bgAlpha by inf.animateFloat(
        initialValue = 0.02f, targetValue = 0.05f,
        animationSpec = infiniteRepeatable(tween(4000, easing = EaseInOut), RepeatMode.Reverse),
        label = "home_glow"
    )

    Box(modifier = Modifier.fillMaxSize().background(Black)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Brush.verticalGradient(listOf(White.copy(bgAlpha), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "BIENVENUE${if (firstName.isNotBlank()) "," else ""}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp, color = WhiteMuted)
                    )
                    AnimatedContent(targetState = firstName, label = "name") { name ->
                        Text(
                            text  = if (name.isNotBlank()) name.uppercase() else "CORE UP",
                            style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 4.sp, color = White)
                        )
                    }
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = WhiteMuted)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BlackCard)
                    .border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PulseDot(color = Success)
                Spacer(Modifier.width(8.dp))
                Text("CONNECTÉ", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp, color = Success))
            }

            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(
                visible = stats != null,
                enter   = fadeIn(tween(400)) + expandVertically(tween(400))
            ) {
                stats?.let { s ->
                    val exAnim   by animateIntAsState(s.exercises, tween(700),             label = "ex")
                    val progAnim by animateIntAsState(s.programs,  tween(700, delayMillis = 120), label = "prog")
                    val frAnim   by animateIntAsState(s.friends,   tween(700, delayMillis = 240), label = "fr")

                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BlackCard)
                            .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HomeStatItem("$exAnim",   "EXERCICES")
                        Box(Modifier.width(1.dp).height(36.dp).background(BlackBorder))
                        HomeStatItem("$progAnim", "PROGRAMMES")
                        Box(Modifier.width(1.dp).height(36.dp).background(BlackBorder))
                        HomeStatItem("$frAnim",   "AMIS")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "MENU",
                style    = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp, color = WhiteMuted),
                modifier = Modifier.padding(start = 24.dp, bottom = 16.dp)
            )

            navItems.forEachIndexed { index, item ->
                val delay = index * 80
                var itemVisible by remember { mutableStateOf(false) }
                LaunchedEffect(visible) {
                    kotlinx.coroutines.delay(delay.toLong())
                    itemVisible = visible
                }
                AnimatedVisibility(
                    visible = itemVisible,
                    enter   = fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 2 }
                ) {
                    NavCard(
                        item    = item,
                        onClick = { if (item.route == Screen.Profile.route) onProfile() else onNavigate(item.route) }
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HomeStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(color = White, fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 1.sp))
    }
}

@Composable
private fun NavCard(item: NavItem, onClick: () -> Unit) {
    Surface(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        shape    = RoundedCornerShape(12.dp),
        color    = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BlackCard)
                .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BlackElevated)
                            .border(1.dp, BlackBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = White, modifier = Modifier.size(22.dp))
                    }
                    if (item.badge > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Error),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${item.badge}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = White))
                        }
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(item.label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = White))
                    Text(item.description, style = MaterialTheme.typography.bodySmall.copy(color = WhiteMuted))
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = WhiteFaint)
        }
    }
}
