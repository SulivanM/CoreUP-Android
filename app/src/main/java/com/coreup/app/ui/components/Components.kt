package com.coreup.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coreup.app.ui.theme.*

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue  = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    Box(modifier = modifier
        .clip(RoundedCornerShape(8.dp))
        .background(
            Brush.linearGradient(
                colors = listOf(BlackCard, BlackElevated, BlackCard),
                start = Offset(translateAnim - 300f, 0f),
                end   = Offset(translateAnim, 0f)
            )
        )
    )
}

@Composable
fun PulseDot(color: Color = White, size: Dp = 8.dp) {
    val inf = rememberInfiniteTransition(label = "pulse")
    val alpha by inf.animateFloat(
        initialValue = 1f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ), label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun AvatarCircle(initials: String, size: Dp = 48.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(BlackElevated)
            .border(1.dp, BlackBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text  = initials,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize   = (size.value * 0.35f).sp,
                fontWeight = FontWeight.Bold,
                color      = White
            )
        )
    }
}

@Composable
fun CoreCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(BlackCard)
        .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))

    if (onClick != null) {
        Surface(
            onClick      = onClick,
            modifier     = baseModifier,
            color        = Color.Transparent,
            shape        = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Column(modifier = baseModifier.padding(16.dp), content = content)
    }
}

@Composable
fun CoreTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Black)
            .drawBehind {
                drawLine(
                    color = White.copy(alpha = 0.08f),
                    start = Offset(0f, size.height),
                    end   = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
    ) {
        val barHeight = 56.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(barHeight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    letterSpacing = 2.sp,
                    fontWeight    = FontWeight.Bold,
                    color         = White
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(barHeight)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Text("←", color = White, fontSize = 20.sp)
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
            Row(content = actions)
        }
    }
}

@Composable
fun CoreButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick  = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        enabled  = enabled && !loading,
        shape    = RoundedCornerShape(8.dp),
        colors   = ButtonDefaults.buttonColors(
            containerColor = White,
            contentColor   = Black,
            disabledContainerColor = BlackElevated,
            disabledContentColor   = WhiteFaint
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color    = Black,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text  = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun CoreOutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick  = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape    = RoundedCornerShape(8.dp),
        colors   = ButtonDefaults.outlinedButtonColors(contentColor = White),
        border   = androidx.compose.foundation.BorderStroke(1.dp, BlackBorder)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun CoreTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val visualTransformation = if (isPassword)
        androidx.compose.ui.text.input.PasswordVisualTransformation()
    else
        androidx.compose.ui.text.input.VisualTransformation.None

    OutlinedTextField(
        value               = value,
        onValueChange       = onValueChange,
        label               = { Text(label, color = WhiteFaint) },
        modifier            = modifier.fillMaxWidth(),
        visualTransformation = visualTransformation,
        keyboardOptions     = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        trailingIcon        = trailingIcon,
        singleLine          = true,
        colors              = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = White,
            unfocusedBorderColor = BlackBorder,
            focusedLabelColor    = White,
            unfocusedLabelColor  = WhiteFaint,
            cursorColor          = White,
            focusedTextColor     = White,
            unfocusedTextColor   = WhiteDim
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text     = text.uppercase(),
        style    = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String = "CONFIRMER",
    message: String,
    confirmLabel: String = "SUPPRIMER",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text(title, style = MaterialTheme.typography.headlineSmall.copy(color = White)) },
        text  = { Text(message, style = MaterialTheme.typography.bodyMedium.copy(color = WhiteMuted)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors  = ButtonDefaults.buttonColors(containerColor = Error, contentColor = White),
                shape   = RoundedCornerShape(8.dp)
            ) { Text(confirmLabel, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}

@Composable
fun TagChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(BlackElevated)
            .border(1.dp, BlackBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}
