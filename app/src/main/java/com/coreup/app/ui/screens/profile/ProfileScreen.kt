package com.coreup.app.ui.screens.profile

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import com.coreup.app.data.models.UserInfo
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileStats(val exercises: Int, val programs: Int, val friends: Int)

@HiltViewModel
class ProfileViewModel @Inject constructor(private val tokenStore: TokenStore) : ViewModel() {
    private val _user    = MutableStateFlow<UserInfo?>(null)
    val user: StateFlow<UserInfo?> = _user
    private val _stats   = MutableStateFlow<ProfileStats?>(null)
    val stats: StateFlow<ProfileStats?> = _stats
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _toast   = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            val res = RetrofitClient.api.getMyInfo()
            if (res.isSuccessful) _user.value = res.body()?.user
            val ex   = RetrofitClient.api.getExercises().body()?.data?.size  ?: 0
            val prog = RetrofitClient.api.getPrograms().body()?.data?.size   ?: 0
            val fr   = RetrofitClient.api.getFriends().body()?.data?.size    ?: 0
            _stats.value = ProfileStats(ex, prog, fr)
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun updateProfile(firstName: String, lastName: String) = viewModelScope.launch {
        val userId = tokenStore.getUserId()
        if (userId <= 0) { _toast.value = "Erreur: ID utilisateur introuvable"; return@launch }
        try {
            val body = buildMap<String, String> {
                if (firstName.isNotBlank()) put("first_name", firstName)
                if (lastName.isNotBlank())  put("last_name",  lastName)
            }
            val res = RetrofitClient.api.updateUser(userId, body)
            if (res.isSuccessful) { _toast.value = "Profil mis à jour ✓"; load() }
            else _toast.value = "Erreur lors de la mise à jour"
        } catch (e: Exception) { _toast.value = "Erreur: ${e.message}" }
    }

    fun clearToast() { _toast.value = null }
}

@Composable
fun ProfileScreen(onBack: () -> Unit, vm: ProfileViewModel = hiltViewModel()) {
    val user    by vm.user.collectAsState()
    val stats   by vm.stats.collectAsState()
    val loading by vm.loading.collectAsState()
    val toast   by vm.toast.collectAsState()

    var showEdit by remember { mutableStateOf(false) }

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2000).also { vm.clearToast() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            CoreTopBar(
                title   = "PROFIL",
                onBack  = onBack,
                actions = {
                    IconButton(onClick = { showEdit = true }) {
                        Icon(Icons.Default.Edit, null, tint = White)
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BlackCard)
                    .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (loading && user == null) {
                    ShimmerBox(Modifier.fillMaxWidth().height(100.dp))
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(50))
                                .background(BlackElevated)
                                .border(2.dp, BlackBorder, RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = user?.let {
                                val f = it.firstName.takeIf { n -> n.isNotBlank() }
                                val l = it.lastName.takeIf { n -> n.isNotBlank() }
                                if (f != null && l != null) "${f[0]}${l[0]}".uppercase()
                                else it.email.take(2).uppercase()
                            } ?: "??"
                            Text(initials, style = MaterialTheme.typography.headlineMedium.copy(color = White, fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(16.dp))
                        user?.let { u ->
                            val displayName = when {
                                u.firstName.isNotBlank() && u.lastName.isNotBlank() -> "${u.firstName} ${u.lastName}"
                                u.firstName.isNotBlank() -> u.firstName
                                else -> u.email.substringBefore("@")
                            }
                            Text(displayName.uppercase(), style = MaterialTheme.typography.headlineSmall.copy(color = White, letterSpacing = 2.sp, fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(4.dp))
                            Text(u.email, style = MaterialTheme.typography.bodyMedium.copy(color = WhiteMuted))
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            stats?.let { s ->
                Text(
                    "STATISTIQUES",
                    style    = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp, color = WhiteMuted),
                    modifier = Modifier.padding(start = 24.dp, bottom = 12.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BlackCard)
                        .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))
                        .padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatItem("${s.exercises}", "EXERCICES")
                    Box(Modifier.width(1.dp).height(36.dp).background(BlackBorder))
                    ProfileStatItem("${s.programs}", "PROGRAMMES")
                    Box(Modifier.width(1.dp).height(36.dp).background(BlackBorder))
                    ProfileStatItem("${s.friends}", "AMIS")
                }
            }

            Spacer(Modifier.height(32.dp))
        }

        AnimatedVisibility(
            visible  = toast != null,
            enter    = fadeIn() + slideInVertically { it },
            exit     = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(White)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(toast ?: "", color = Black, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showEdit) {
        EditProfileDialog(
            user      = user,
            onDismiss = { showEdit = false },
            onConfirm = { firstName, lastName ->
                vm.updateProfile(firstName, lastName)
                showEdit = false
            }
        )
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(color = White, fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 1.sp))
    }
}

@Composable
private fun EditProfileDialog(user: UserInfo?, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var firstName by remember { mutableStateOf(user?.firstName ?: "") }
    var lastName  by remember { mutableStateOf(user?.lastName  ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text("MODIFIER PROFIL", style = MaterialTheme.typography.headlineSmall, color = White) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CoreTextField(value = firstName, onValueChange = { firstName = it }, label = "PRÉNOM")
                CoreTextField(value = lastName,  onValueChange = { lastName  = it }, label = "NOM")
            }
        },
        confirmButton = {
            Button(
                onClick  = { onConfirm(firstName, lastName) },
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp),
                enabled  = firstName.isNotBlank() || lastName.isNotBlank()
            ) { Text("SAUVEGARDER", style = MaterialTheme.typography.labelLarge.copy(color = Black)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}
