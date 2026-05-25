package com.coreup.app.ui.screens.workout

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.models.WorkoutExercise
import com.coreup.app.ui.components.ShimmerBox
import com.coreup.app.ui.components.TagChip
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseSessionState(
    val workout: WorkoutExercise,
    val setsCompleted: Int = 0
)

@HiltViewModel
class WorkoutSessionViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _exercises      = MutableStateFlow<List<ExerciseSessionState>>(emptyList())
    val exercises: StateFlow<List<ExerciseSessionState>> = _exercises
    private val _currentIndex   = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex
    private val _timerActive    = MutableStateFlow(false)
    val timerActive: StateFlow<Boolean> = _timerActive
    private val _timerRemaining = MutableStateFlow(0)
    val timerRemaining: StateFlow<Int> = _timerRemaining
    private val _timerTotal     = MutableStateFlow(0)
    val timerTotal: StateFlow<Int> = _timerTotal
    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds
    private val _loading        = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading
    private val _finished       = MutableStateFlow(false)
    val finished: StateFlow<Boolean> = _finished
    private val _programName    = MutableStateFlow("")
    val programName: StateFlow<String> = _programName

    private var timerJob: Job? = null
    private var elapsedJob: Job? = null
    private var loaded = false

    fun load(programId: Int, name: String) {
        if (loaded) return
        loaded = true
        _programName.value = name
        viewModelScope.launch {
            _loading.value = true
            try {
                val res = RetrofitClient.api.getProgramExercises(programId)
                if (res.isSuccessful) {
                    val list = res.body()?.data ?: emptyList()
                    _exercises.value = list.map { ExerciseSessionState(it) }
                    startElapsedTimer()
                }
            } catch (_: Exception) {}
            _loading.value = false
        }
    }

    fun completeSet() {
        val idx  = _currentIndex.value
        val list = _exercises.value.toMutableList()
        val cur  = list[idx]
        val newCount = cur.setsCompleted + 1
        list[idx] = cur.copy(setsCompleted = newCount)
        _exercises.value = list

        val total = cur.workout.series ?: 1
        if (newCount >= total) {
            val rest = cur.workout.restTime ?: 0
            if (rest > 0) startRestTimer(rest) else vibrate()
        }
    }

    fun undoSet() {
        val idx  = _currentIndex.value
        val list = _exercises.value.toMutableList()
        val cur  = list[idx]
        if (cur.setsCompleted > 0) {
            list[idx] = cur.copy(setsCompleted = cur.setsCompleted - 1)
            _exercises.value = list
            stopRestTimer()
        }
    }

    fun next() {
        stopRestTimer()
        val next = _currentIndex.value + 1
        if (next >= _exercises.value.size) {
            _finished.value = true
            elapsedJob?.cancel()
        } else {
            _currentIndex.value = next
        }
    }

    fun previous() {
        stopRestTimer()
        val prev = _currentIndex.value - 1
        if (prev >= 0) _currentIndex.value = prev
    }

    fun skipTimer() = stopRestTimer()

    val totalSetsCompleted get() = _exercises.value.sumOf { it.setsCompleted }

    private fun startRestTimer(seconds: Int) {
        timerJob?.cancel()
        _timerTotal.value     = seconds
        _timerRemaining.value = seconds
        _timerActive.value    = true
        timerJob = viewModelScope.launch {
            while (_timerRemaining.value > 0) {
                delay(1000)
                _timerRemaining.value -= 1
            }
            vibrate()
            _timerActive.value = false
        }
    }

    private fun stopRestTimer() {
        timerJob?.cancel()
        _timerActive.value    = false
        _timerRemaining.value = 0
    }

    private fun startElapsedTimer() {
        elapsedJob = viewModelScope.launch {
            while (true) { delay(1000); _elapsedSeconds.value += 1 }
        }
    }

    private fun vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(400)
                }
            }
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        elapsedJob?.cancel()
    }
}

@Composable
fun WorkoutSessionScreen(
    programId: Int,
    programName: String,
    onBack: () -> Unit,
    vm: WorkoutSessionViewModel = hiltViewModel()
) {
    LaunchedEffect(programId) { vm.load(programId, programName) }

    val exercises      by vm.exercises.collectAsState()
    val currentIndex   by vm.currentIndex.collectAsState()
    val timerActive    by vm.timerActive.collectAsState()
    val timerRemaining by vm.timerRemaining.collectAsState()
    val timerTotal     by vm.timerTotal.collectAsState()
    val elapsed        by vm.elapsedSeconds.collectAsState()
    val loading        by vm.loading.collectAsState()
    val finished       by vm.finished.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {

        when {
            loading -> WorkoutLoadingContent()
            finished -> WorkoutFinishedContent(
                elapsedSeconds  = elapsed,
                totalExercises  = exercises.size,
                totalSets       = vm.totalSetsCompleted,
                onBack          = onBack
            )
            exercises.isNotEmpty() -> {
                val cur = exercises[currentIndex]
                val totalSeries = cur.workout.series ?: 1

                WorkoutActiveContent(
                    exercise     = cur,
                    index        = currentIndex,
                    total        = exercises.size,
                    elapsed      = elapsed,
                    onBack       = onBack,
                    onCompleteSet = vm::completeSet,
                    onUndoSet    = vm::undoSet,
                    onNext       = vm::next,
                    onPrevious   = vm::previous,
                    canNext      = currentIndex < exercises.size - 1 || cur.setsCompleted >= totalSeries,
                    canPrev      = currentIndex > 0
                )

                AnimatedVisibility(
                    visible  = timerActive,
                    enter    = fadeIn(tween(300)),
                    exit     = fadeOut(tween(300))
                ) {
                    RestTimerOverlay(
                        remaining = timerRemaining,
                        total     = timerTotal,
                        onSkip    = vm::skipTimer
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutActiveContent(
    exercise: ExerciseSessionState,
    index: Int,
    total: Int,
    elapsed: Int,
    onBack: () -> Unit,
    onCompleteSet: () -> Unit,
    onUndoSet: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    canNext: Boolean,
    canPrev: Boolean
) {
    val w          = exercise.workout
    val totalSeries = w.series ?: 1
    val done       = exercise.setsCompleted
    val allDone    = done >= totalSeries
    val progress   = (index.toFloat() + if (allDone) 1f else done.toFloat() / totalSeries) / total

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Black)
                .drawBehind {
                    drawLine(White.copy(0.08f), Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    formatElapsed(elapsed),
                    style = MaterialTheme.typography.labelLarge.copy(color = WhiteMuted, letterSpacing = 2.sp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, null, tint = WhiteMuted)
                }
                Spacer(Modifier.width(48.dp))
            }
        }

        LinearProgressIndicator(
            progress         = { progress },
            modifier         = Modifier.fillMaxWidth(),
            color            = White,
            trackColor       = BlackElevated,
            strokeCap        = StrokeCap.Butt
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    "EXERCICE ${index + 1} / $total",
                    style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 2.sp)
                )
                if (allDone) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Success, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("TERMINÉ", style = MaterialTheme.typography.labelSmall.copy(color = Success, letterSpacing = 1.sp))
                    }
                }
            }

            Text(
                w.exerciseName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    color        = White,
                    fontWeight   = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            w.description?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = WhiteMuted))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                w.series?.let  { TagChip("${it} séries") }
                w.reps?.let    { TagChip("${it} reps") }
                w.restTime?.let { TagChip("${it}s repos") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "SETS",
                    style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 2.sp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(totalSeries) { i ->
                        val isDone = i < done
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isDone) White else Color.Transparent)
                                .border(2.dp, if (isDone) White else BlackBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${i + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color      = if (isDone) Black else WhiteFaint,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            AnimatedContent(targetState = allDone, label = "set_btn") { isAllDone ->
                if (isAllDone) {
                    Button(
                        onClick  = onUndoSet,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = BlackElevated, contentColor = WhiteMuted),
                        shape    = RoundedCornerShape(8.dp),
                        border   = BorderStroke(1.dp, BlackBorder)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ANNULER DERNIER SET", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick  = onCompleteSet,
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                        shape    = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "SET ${done + 1} TERMINÉ",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Black)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BlackSurface)
                .border(1.dp, BlackBorder, RoundedCornerShape(0.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick  = onPrevious,
                enabled  = canPrev,
                shape    = RoundedCornerShape(8.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = White),
                border   = BorderStroke(1.dp, if (canPrev) BlackBorder else Color.Transparent),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("PRÉC.", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick  = onNext,
                shape    = RoundedCornerShape(8.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (index == total - 1) "TERMINER" else "SUIV.",
                    style = MaterialTheme.typography.labelMedium.copy(color = Black, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp), tint = Black)
            }
        }
    }
}

@Composable
private fun RestTimerOverlay(remaining: Int, total: Int, onSkip: () -> Unit) {
    val progress = if (total > 0) remaining.toFloat() / total else 0f
    val sweep    = 360f * progress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black.copy(alpha = 0.92f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                "REPOS",
                style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 4.sp)
            )

            Box(
                modifier         = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = BlackElevated
                val arcColor   = White
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .drawBehind {
                            drawArc(
                                color      = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter  = false,
                                style      = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                                topLeft    = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size       = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx())
                            )
                            drawArc(
                                color      = arcColor,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter  = false,
                                style      = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                                topLeft    = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size       = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx())
                            )
                        }
                )
                Text(
                    "$remaining",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color      = White,
                        fontWeight = FontWeight.W100,
                        fontSize   = 72.sp
                    )
                )
            }

            Text(
                "secondes",
                style = MaterialTheme.typography.bodySmall.copy(color = WhiteFaint)
            )

            TextButton(onClick = onSkip) {
                Text(
                    "PASSER",
                    style = MaterialTheme.typography.labelMedium.copy(color = WhiteMuted, letterSpacing = 2.sp)
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.SkipNext, null, tint = WhiteMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun WorkoutFinishedContent(
    elapsedSeconds: Int,
    totalExercises: Int,
    totalSets: Int,
    onBack: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(100); visible = true }

    Column(
        modifier            = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = visible,
            enter   = scaleIn(tween(400, easing = EaseOutBack)) + fadeIn(tween(400))
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    null,
                    tint     = Black,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        AnimatedVisibility(visible = visible, enter = fadeIn(tween(600, delayMillis = 200))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "SÉANCE TERMINÉE",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color        = White,
                        fontWeight   = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    "Excellent travail 💪",
                    style = MaterialTheme.typography.bodyMedium.copy(color = WhiteMuted)
                )
            }
        }

        Spacer(Modifier.height(40.dp))

        AnimatedVisibility(visible = visible, enter = fadeIn(tween(600, delayMillis = 400))) {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BlackCard)
                    .border(1.dp, BlackBorder, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "DURÉE",     value = formatElapsed(elapsedSeconds))
                StatDivider()
                StatItem(label = "EXERCICES", value = "$totalExercises")
                StatDivider()
                StatItem(label = "SETS",      value = "$totalSets")
            }
        }

        Spacer(Modifier.height(40.dp))

        AnimatedVisibility(visible = visible, enter = fadeIn(tween(600, delayMillis = 600))) {
            Button(
                onClick  = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "TERMINER",
                    style = MaterialTheme.typography.labelLarge.copy(color = Black, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(color = White, fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 1.sp))
    }
}

@Composable
private fun StatDivider() {
    Box(modifier = Modifier.width(1.dp).height(40.dp).background(BlackBorder))
}

@Composable
private fun WorkoutLoadingContent() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(80.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(32.dp))
        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(24.dp))
        Spacer(Modifier.height(8.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(200.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(60.dp))
    }
}

private fun formatElapsed(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
