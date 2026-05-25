package com.coreup.app.ui.screens.friends

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.models.Program
import com.coreup.app.data.models.WorkoutExercise
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendProgramsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val friendId: Int   = savedStateHandle.get<Int>("friendId") ?: 0
    val friendName: String = savedStateHandle.get<String>("friendName") ?: ""

    private val _programs = MutableStateFlow<List<Program>>(emptyList())
    val programs: StateFlow<List<Program>> = _programs
    private val _loading  = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _toast    = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast
    private val _expandedId = MutableStateFlow<Int?>(null)
    val expandedId: StateFlow<Int?> = _expandedId
    private val _workoutsMap = MutableStateFlow<Map<Int, List<WorkoutExercise>>>(emptyMap())
    val workoutsMap: StateFlow<Map<Int, List<WorkoutExercise>>> = _workoutsMap

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            val res = RetrofitClient.api.getFriendPrograms(friendId)
            if (res.isSuccessful) _programs.value = res.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun toggleExpand(programId: Int) = viewModelScope.launch {
        if (_expandedId.value == programId) {
            _expandedId.value = null
            return@launch
        }
        _expandedId.value = programId
        if (!_workoutsMap.value.containsKey(programId)) {
            try {
                val res = RetrofitClient.api.getProgramExercises(programId)
                if (res.isSuccessful) {
                    _workoutsMap.value = _workoutsMap.value + (programId to (res.body()?.data ?: emptyList()))
                }
            } catch (_: Exception) {}
        }
    }

    fun copyProgram(program: Program) = viewModelScope.launch {
        try {
            val workouts = _workoutsMap.value[program.id]
                ?: RetrofitClient.api.getProgramExercises(program.id).body()?.data
                ?: emptyList()
            val newBody   = mutableMapOf("name" to "${program.name} (copie)")
            program.description?.let { if (it.isNotBlank()) newBody["description"] = it }
            val createRes = RetrofitClient.api.createProgram(newBody)
            val createdId = createRes.body()?.data?.id
            if (!createRes.isSuccessful || createdId == null) {
                _toast.value = "Erreur création copie"
                return@launch
            }
            workouts.forEach { w ->
                val exBody = mutableMapOf("id_exercice" to w.exerciseId.toString())
                w.reps?.let     { r -> exBody["reps"]        = r.toString() }
                w.series?.let   { s -> exBody["nber_series"] = s.toString() }
                w.restTime?.let { t -> exBody["rest_time"]   = t.toString() }
                RetrofitClient.api.addExerciseToProgramStr(createdId, exBody)
            }
            _toast.value = "Programme copié dans vos programmes ✓"
        } catch (e: Exception) { _toast.value = "Erreur: ${e.message}" }
    }

    fun clearToast() { _toast.value = null }
}

@Composable
fun FriendProgramsScreen(
    friendId: Int,
    friendName: String,
    onBack: () -> Unit,
    vm: FriendProgramsViewModel = hiltViewModel()
) {
    val programs    by vm.programs.collectAsState()
    val loading     by vm.loading.collectAsState()
    val toast       by vm.toast.collectAsState()
    val expandedId  by vm.expandedId.collectAsState()
    val workoutsMap by vm.workoutsMap.collectAsState()

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2500).also { vm.clearToast() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CoreTopBar(title = "${friendName.uppercase()} — PROGRAMMES", onBack = onBack)

            if (loading) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(72.dp)) }
                }
            } else if (programs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FitnessCenter, null, tint = WhiteFaint, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Aucun programme public", style = MaterialTheme.typography.bodyMedium, color = WhiteMuted)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier            = Modifier.fillMaxSize()
                ) {
                    items(programs, key = { it.id }) { p ->
                        val isExpanded = expandedId == p.id
                        val workouts   = workoutsMap[p.id] ?: emptyList()
                        FriendProgramCard(
                            program    = p,
                            isExpanded = isExpanded,
                            workouts   = workouts,
                            onToggle   = { vm.toggleExpand(p.id) },
                            onCopy     = { vm.copyProgram(p) }
                        )
                    }
                }
            }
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
}

@Composable
private fun FriendProgramCard(
    program: Program,
    isExpanded: Boolean,
    workouts: List<WorkoutExercise>,
    onToggle: () -> Unit,
    onCopy: () -> Unit
) {
    CoreCard(onClick = onToggle) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(program.name, style = MaterialTheme.typography.titleMedium, color = White)
                program.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it.take(60), style = MaterialTheme.typography.bodySmall, color = WhiteMuted)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, null, tint = WhiteMuted)
                }
                Icon(
                    if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    null, tint = WhiteFaint
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = BlackBorder, modifier = Modifier.padding(bottom = 12.dp))
                if (workouts.isEmpty()) {
                    Text("Aucun exercice", style = MaterialTheme.typography.bodySmall, color = WhiteFaint)
                } else {
                    workouts.forEach { w ->
                        Row(
                            modifier              = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(w.exerciseName, style = MaterialTheme.typography.bodyMedium, color = White, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                w.series?.let  { TagChip("${it}x") }
                                w.reps?.let    { TagChip("${it}r") }
                                w.restTime?.let { TagChip("${it}s") }
                            }
                        }
                    }
                }
            }
        }
    }
}
