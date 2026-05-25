package com.coreup.app.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coreup.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import com.coreup.app.ui.components.CoreTextField
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterState(
    val email: String     = "",
    val username: String  = "",
    val firstName: String = "",
    val lastName: String  = "",
    val password: String  = "",
    val confirm: String   = "",
    val loading: Boolean  = false,
    val error: String?    = null,
    val success: Boolean  = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(private val tokenStore: TokenStore) : ViewModel() {
    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state

    fun onEmail(v: String)     { _state.value = _state.value.copy(email = v, error = null) }
    fun onUsername(v: String)  { _state.value = _state.value.copy(username = v, error = null) }
    fun onFirstName(v: String) { _state.value = _state.value.copy(firstName = v) }
    fun onLastName(v: String)  { _state.value = _state.value.copy(lastName = v) }
    fun onPassword(v: String)  { _state.value = _state.value.copy(password = v, error = null) }
    fun onConfirm(v: String)   { _state.value = _state.value.copy(confirm = v, error = null) }

    fun register() = viewModelScope.launch {
        val s = _state.value
        if (s.email.isBlank() || s.username.isBlank() || s.password.isBlank()) {
            _state.value = s.copy(error = "Email, pseudo et mot de passe requis")
            return@launch
        }
        if (s.password != s.confirm) {
            _state.value = s.copy(error = "Les mots de passe ne correspondent pas")
            return@launch
        }
        if (s.password.length < 8) {
            _state.value = s.copy(error = "Mot de passe trop court (8 caractères minimum)")
            return@launch
        }
        _state.value = s.copy(loading = true, error = null)
        try {
            val res = RetrofitClient.api.register(s.email.trim(), s.password, s.username.trim(), s.firstName.trim(), s.lastName.trim())
            if (res.isSuccessful) {
                val token = res.body()?.token
                if (!token.isNullOrBlank()) {
                    tokenStore.saveToken(token)
                    RetrofitClient.setToken(token)
                    _state.value = _state.value.copy(loading = false, success = true)
                } else {
                    _state.value = _state.value.copy(loading = false, error = "Erreur: token manquant")
                }
            } else {
                val msg = res.body()?.message ?: "Erreur lors de l'inscription"
                _state.value = _state.value.copy(loading = false, error = msg)
            }
        } catch (e: Exception) {
            _state.value = _state.value.copy(loading = false, error = "Erreur réseau: ${e.message}")
        }
    }
}

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    vm: RegisterViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(state.success) { if (state.success) onRegistered() }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val alpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(500),
        label         = "reg_alpha"
    )

    val inf = rememberInfiniteTransition(label = "bg")
    val bgAlpha by inf.animateFloat(
        initialValue  = 0.02f,
        targetValue   = 0.06f,
        animationSpec = infiniteRepeatable(tween(3000, easing = EaseInOut), RepeatMode.Reverse),
        label         = "bg_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .systemBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .size(400.dp)
                .align(Alignment.Center)
                .background(Brush.radialGradient(listOf(White.copy(alpha = bgAlpha), Color.Transparent)))
        )

        IconButton(
            onClick  = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = WhiteMuted)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 80.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter            = painterResource(R.drawable.logo),
                contentDescription = "Core UP",
                contentScale       = ContentScale.Fit,
                modifier           = Modifier.size(100.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "CRÉER UN COMPTE",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color         = White,
                    fontWeight    = FontWeight.Black,
                    letterSpacing = 4.sp
                )
            )

            Spacer(Modifier.height(32.dp))

            CoreTextField(value = state.email,     onValueChange = vm::onEmail,     label = "EMAIL *",   keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(12.dp))
            CoreTextField(value = state.username,  onValueChange = vm::onUsername,  label = "PSEUDO *")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CoreTextField(value = state.firstName, onValueChange = vm::onFirstName, label = "PRÉNOM", modifier = Modifier.weight(1f))
                CoreTextField(value = state.lastName,  onValueChange = vm::onLastName,  label = "NOM",    modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            CoreTextField(value = state.password,  onValueChange = vm::onPassword,  label = "MOT DE PASSE *",    isPassword = true)
            Spacer(Modifier.height(12.dp))
            CoreTextField(value = state.confirm,   onValueChange = vm::onConfirm,   label = "CONFIRMER *",       isPassword = true)

            AnimatedVisibility(visible = state.error != null) {
                Text(
                    text      = state.error ?: "",
                    color     = Error,
                    style     = MaterialTheme.typography.bodySmall,
                    modifier  = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick  = vm::register,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(8.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                enabled  = !state.loading
            ) {
                if (state.loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Black, strokeWidth = 2.dp)
                } else {
                    Text("S'INSCRIRE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Black))
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(onClick = onBack) {
                Text(
                    "Déjà un compte ? Se connecter",
                    style = MaterialTheme.typography.bodySmall.copy(color = WhiteMuted)
                )
            }
        }
    }
}
