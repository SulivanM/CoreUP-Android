package com.coreup.app.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coreup.app.R
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginSuccess: () -> Unit, onRegister: () -> Unit = {}) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.success) {
        if (state.success) onLoginSuccess()
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val alpha by animateFloatAsState(
        targetValue   = if (visible) 1f else 0f,
        animationSpec = tween(600),
        label         = "login_alpha"
    )
    val translateY by animateFloatAsState(
        targetValue   = if (visible) 0f else 60f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label         = "login_y"
    )

    val inf = rememberInfiniteTransition(label = "bg")
    val bgAlpha by inf.animateFloat(
        initialValue  = 0.03f,
        targetValue   = 0.07f,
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp)
                .alpha(alpha)
                .offset(y = translateY.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(0.3f))

            Image(
                painter            = painterResource(R.drawable.logo),
                contentDescription = "Core UP",
                contentScale       = ContentScale.Fit,
                modifier           = Modifier.size(160.dp)
            )
            Spacer(Modifier.height(32.dp))

            CoreTextField(
                value         = state.email,
                onValueChange = viewModel::onEmailChange,
                label         = "EMAIL"
            )
            Spacer(Modifier.height(16.dp))
            CoreTextField(
                value         = state.password,
                onValueChange = viewModel::onPasswordChange,
                label         = "MOT DE PASSE",
                isPassword    = true
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (state.rememberMe) White else BlackElevated)
                        .border(1.dp, if (state.rememberMe) White else BlackBorder, RoundedCornerShape(4.dp))
                        .clickable { viewModel.onRememberMeChange(!state.rememberMe) },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.rememberMe) {
                        Text("✓", color = Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text  = "SE SOUVENIR DE MOI",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                    color = if (state.rememberMe) WhiteDim else WhiteFaint,
                    modifier = Modifier.clickable { viewModel.onRememberMeChange(!state.rememberMe) }
                )
            }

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
                onClick  = viewModel::login,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(8.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = White,
                    contentColor           = Black,
                    disabledContainerColor = White,
                    disabledContentColor   = Black
                ),
                enabled = !state.loading
            ) {
                if (state.loading) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = Black,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text  = "CONNEXION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color      = Black
                        )
                    )
                }
            }

            Spacer(Modifier.weight(0.7f))

            TextButton(onClick = onRegister) {
                Text(
                    "Pas de compte ? S'inscrire",
                    style = MaterialTheme.typography.bodySmall.copy(color = WhiteMuted)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier              = Modifier.fillMaxWidth()
            ) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .size(4.dp, if (i == 1) 4.dp else 2.dp)
                            .background(if (i == 1) White else WhiteFaint)
                    )
                    if (i < 2) Spacer(Modifier.width(6.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
