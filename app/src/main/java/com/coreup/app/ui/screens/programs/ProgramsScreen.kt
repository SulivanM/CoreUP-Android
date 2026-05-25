package com.coreup.app.ui.screens.programs

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.models.Exercise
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
class ProgramsViewModel @Inject constructor() : ViewModel() {
    private val _programs = MutableStateFlow<List<Program>>(emptyList())
    val programs: StateFlow<List<Program>> = _programs
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _selectedProgram = MutableStateFlow<Program?>(null)
    val selectedProgram: StateFlow<Program?> = _selectedProgram
    private val _workouts = MutableStateFlow<List<WorkoutExercise>>(emptyList())
    val workouts: StateFlow<List<WorkoutExercise>> = _workouts
    private val _allExercises = MutableStateFlow<List<Exercise>>(emptyList())
    val allExercises: StateFlow<List<Exercise>> = _allExercises
    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    fun onSearch(q: String) { _searchQuery.value = q }

    init { load() }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            val res = RetrofitClient.api.getPrograms()
            if (res.isSuccessful) _programs.value = res.body()?.data ?: emptyList()
            val ex = RetrofitClient.api.getExercises()
            if (ex.isSuccessful) _allExercises.value = ex.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun selectProgram(p: Program) {
        _selectedProgram.value = p
        viewModelScope.launch {
            try {
                val res = RetrofitClient.api.getProgramExercises(p.id)
                if (res.isSuccessful) _workouts.value = res.body()?.data ?: emptyList()
            } catch (_: Exception) {}
        }
    }

    fun clearSelection() { _selectedProgram.value = null; _workouts.value = emptyList() }

    fun updateProgram(id: Int, name: String, desc: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        try {
            val body = mutableMapOf("name" to name).also { if (desc.isNotBlank()) it["description"] = desc }
            val res = RetrofitClient.api.updateProgram(id, body)
            if (res.isSuccessful) {
                _programs.value = _programs.value.map { if (it.id == id) res.body()?.data ?: it else it }
                _selectedProgram.value?.let { if (it.id == id) _selectedProgram.value = res.body()?.data }
                _toast.value = "Programme modifié ✓"
            }
        } catch (_: Exception) { _toast.value = "Erreur modification" }
    }

    fun createProgram(name: String, desc: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        try {
            val body = mutableMapOf("name" to name).also { if (desc.isNotBlank()) it["description"] = desc }
            val res = RetrofitClient.api.createProgram(body)
            if (res.isSuccessful) { load(); _toast.value = "Programme créé ✓" }
        } catch (_: Exception) { _toast.value = "Erreur création" }
    }

    fun deleteProgram(id: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.deleteProgram(id)
            _programs.value = _programs.value.filter { it.id != id }
            _toast.value = "Programme supprimé"
        } catch (_: Exception) {}
    }

    fun addExerciseToProgram(programId: Int, exerciseId: Int) = viewModelScope.launch {
        try {
            val res = RetrofitClient.api.addExerciseToProgram(programId, mapOf("id_exercice" to exerciseId))
            if (res.isSuccessful) {
                _selectedProgram.value?.let { selectProgram(it) }
                _toast.value = "Exercice ajouté ✓"
            }
        } catch (_: Exception) { _toast.value = "Erreur ajout" }
    }

    fun removeExerciseFromProgram(programId: Int, workoutId: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.deleteExerciseFromProgram(programId, workoutId)
            _workouts.value = _workouts.value.filter { it.id != workoutId }
            _toast.value = "Exercice retiré"
        } catch (_: Exception) {}
    }

    fun updateWorkoutExercise(programId: Int, workoutId: Int, reps: String, series: String, rest: String) = viewModelScope.launch {
        try {
            val body = mutableMapOf<String, String>().also {
                if (reps.isNotBlank())   it["reps"]        = reps
                if (series.isNotBlank()) it["nber_series"] = series
                if (rest.isNotBlank())   it["rest_time"]   = rest
            }
            val res = RetrofitClient.api.updateWorkoutExercise(programId, workoutId, body)
            if (res.isSuccessful) {
                _selectedProgram.value?.let { selectProgram(it) }
                _toast.value = "Exercice mis à jour ✓"
            }
        } catch (_: Exception) { _toast.value = "Erreur mise à jour" }
    }

    fun copyProgram(program: Program) = viewModelScope.launch {
        try {
            val workouts    = RetrofitClient.api.getProgramExercises(program.id).body()?.data ?: emptyList()
            val newBody     = mutableMapOf("name" to "${program.name} (copie)")
            program.description?.let { if (it.isNotBlank()) newBody["description"] = it }
            val createRes   = RetrofitClient.api.createProgram(newBody)
            val createdId   = createRes.body()?.data?.id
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
            load()
            _toast.value = "Programme copié ✓"
        } catch (e: Exception) { _toast.value = "Erreur: ${e.message}" }
    }

    fun clearToast() { _toast.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramsScreen(
    onBack: () -> Unit,
    onStartWorkout: (Int, String) -> Unit = { _, _ -> },
    vm: ProgramsViewModel = hiltViewModel()
) {
    val programs     by vm.programs.collectAsState()
    val loading      by vm.loading.collectAsState()
    val selected     by vm.selectedProgram.collectAsState()
    val workouts     by vm.workouts.collectAsState()
    val allExercises by vm.allExercises.collectAsState()
    val toast        by vm.toast.collectAsState()
    val searchQuery    by vm.searchQuery.collectAsState()
    val filteredPrograms = remember(programs, searchQuery) {
        if (searchQuery.isBlank()) programs
        else programs.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    var showCreate           by remember { mutableStateOf(false) }
    var showAddEx            by remember { mutableStateOf(false) }
    var editTarget           by remember { mutableStateOf<Program?>(null) }
    var pendingDeleteProgram by remember { mutableStateOf<Int?>(null) }
    var pendingRemoveWorkout by remember { mutableStateOf<Pair<Int,Int>?>(null) }
    var editWorkoutTarget    by remember { mutableStateOf<WorkoutExercise?>(null) }

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2000).also { vm.clearToast() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CoreTopBar(
                title  = if (selected != null) selected!!.name.uppercase() else "PROGRAMMES",
                onBack = if (selected != null) ({ vm.clearSelection() }) else onBack,
                actions = {
                    if (selected != null) {
                        IconButton(onClick = { showAddEx = true }) {
                            Icon(Icons.Default.Add, null, tint = White)
                        }
                    } else {
                        IconButton(onClick = { showCreate = true }) {
                            Icon(Icons.Default.Add, null, tint = White)
                        }
                    }
                }
            )

            AnimatedContent(targetState = selected, label = "programs_content") { prog ->
                if (prog == null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value         = searchQuery,
                            onValueChange = vm::onSearch,
                            placeholder   = { Text("Rechercher un programme...", color = WhiteFaint) },
                            leadingIcon   = { Icon(Icons.Default.Search, null, tint = WhiteMuted) },
                            trailingIcon  = if (searchQuery.isNotBlank()) ({
                                IconButton(onClick = { vm.onSearch("") }) {
                                    Icon(Icons.Default.Clear, null, tint = WhiteFaint)
                                }
                            }) else null,
                            modifier      = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            colors        = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor   = White,
                                unfocusedBorderColor = BlackBorder,
                                focusedTextColor     = White,
                                unfocusedTextColor   = WhiteDim,
                                cursorColor          = White
                            ),
                            shape      = RoundedCornerShape(8.dp),
                            singleLine = true
                        )
                        if (loading) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                repeat(4) { ShimmerBox(Modifier.fillMaxWidth().height(80.dp)) }
                            }
                        } else if (filteredPrograms.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        if (searchQuery.isNotBlank()) "Aucun résultat pour \"$searchQuery\""
                                        else "Aucun programme",
                                        style = MaterialTheme.typography.bodyMedium, color = WhiteMuted
                                    )
                                    if (searchQuery.isBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text("Appuyez sur + pour créer", style = MaterialTheme.typography.bodySmall, color = WhiteFaint)
                                    }
                                }
                            }
                        } else {
                            PullToRefreshBox(
                                isRefreshing = loading,
                                onRefresh    = vm::load,
                                modifier     = Modifier.fillMaxSize()
                            ) {
                                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(filteredPrograms, key = { it.id }) { p ->
                                        ProgramCard(p,
                                            onSelect = { vm.selectProgram(p) },
                                            onEdit   = { editTarget = p },
                                            onDelete = { pendingDeleteProgram = p.id },
                                            onCopy   = { vm.copyProgram(p) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier       = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            prog.description?.let { desc ->
                                item { CoreCard { Text(desc, style = MaterialTheme.typography.bodyMedium, color = WhiteMuted) } }
                            }
                            item { SectionHeader("EXERCICES (${workouts.size})") }
                            items(workouts, key = { it.id }) { w ->
                                WorkoutCard(
                                    w        = w,
                                    onEdit   = { editWorkoutTarget = w },
                                    onRemove = { pendingRemoveWorkout = prog.id to w.id }
                                )
                            }
                            if (workouts.isEmpty()) {
                                item {
                                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                        Text("Aucun exercice — appuyez sur +", style = MaterialTheme.typography.bodySmall, color = WhiteFaint)
                                    }
                                }
                            }
                        }
                        if (workouts.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BlackSurface)
                                    .border(1.dp, BlackBorder, RoundedCornerShape(0.dp))
                                    .padding(16.dp)
                            ) {
                                Button(
                                    onClick  = { onStartWorkout(prog.id, prog.name) },
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                                    shape    = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, tint = Black, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "DÉMARRER LA SÉANCE",
                                        style = MaterialTheme.typography.labelLarge.copy(color = Black, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = toast != null,
            enter   = fadeIn() + slideInVertically { it },
            exit    = fadeOut() + slideOutVertically { it },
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

    pendingDeleteProgram?.let { id ->
        ConfirmDeleteDialog(
            message   = "Supprimer ce programme ? Cette action est irréversible.",
            onConfirm = { vm.deleteProgram(id); pendingDeleteProgram = null },
            onDismiss = { pendingDeleteProgram = null }
        )
    }

    pendingRemoveWorkout?.let { (progId, workoutId) ->
        ConfirmDeleteDialog(
            title     = "RETIRER",
            message   = "Retirer cet exercice du programme ?",
            confirmLabel = "RETIRER",
            onConfirm = { vm.removeExerciseFromProgram(progId, workoutId); pendingRemoveWorkout = null },
            onDismiss = { pendingRemoveWorkout = null }
        )
    }

    if (showCreate) {
        CreateProgramDialog(
            onDismiss = { showCreate = false },
            onCreate  = { name, desc -> vm.createProgram(name, desc); showCreate = false }
        )
    }

    if (showAddEx && selected != null) {
        AddExerciseDialog(
            exercises = allExercises,
            onDismiss = { showAddEx = false },
            onAdd     = { exId -> vm.addExerciseToProgram(selected!!.id, exId); showAddEx = false }
        )
    }

    editWorkoutTarget?.let { w ->
        EditWorkoutDialog(
            workout   = w,
            onDismiss = { editWorkoutTarget = null },
            onConfirm = { reps, series, rest ->
                selected?.let { prog ->
                    vm.updateWorkoutExercise(prog.id, w.id, reps, series, rest)
                }
                editWorkoutTarget = null
            }
        )
    }

    editTarget?.let { p ->
        EditProgramDialog(
            program   = p,
            onDismiss = { editTarget = null },
            onConfirm = { name, desc -> vm.updateProgram(p.id, name, desc); editTarget = null }
        )
    }
}

@Composable
private fun ProgramCard(p: Program, onSelect: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onCopy: () -> Unit = {}) {
    var showMenu by remember { mutableStateOf(false) }
    CoreCard(onClick = onSelect) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleMedium, color = White)
                p.description?.let { Text(it.take(60), style = MaterialTheme.typography.bodySmall, color = WhiteMuted) }
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, null, tint = WhiteFaint)
                }
                DropdownMenu(
                    expanded         = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier         = Modifier.background(BlackCard).border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                ) {
                    DropdownMenuItem(
                        text        = { Text("Modifier", color = White) },
                        onClick     = { onEdit(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Edit, null, tint = White) }
                    )
                    DropdownMenuItem(
                        text        = { Text("Copier", color = White) },
                        onClick     = { onCopy(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, null, tint = White) }
                    )
                    DropdownMenuItem(
                        text        = { Text("Supprimer", color = Error) },
                        onClick     = { onDelete(); showMenu = false },
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = Error) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutCard(w: WorkoutExercise, onEdit: () -> Unit, onRemove: () -> Unit) {
    CoreCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(w.exerciseName, style = MaterialTheme.typography.titleMedium, color = White)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    w.series?.let   { TagChip("${it}x séries") }
                    w.reps?.let     { TagChip("${it} reps") }
                    w.restTime?.let { TagChip("${it}s repos") }
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, null, tint = WhiteFaint)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Remove, null, tint = Error)
            }
        }
    }
}

@Composable
private fun CreateProgramDialog(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text("NOUVEAU PROGRAMME", style = MaterialTheme.typography.headlineSmall, color = White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CoreTextField(value = name, onValueChange = { name = it }, label = "NOM")
                CoreTextField(value = desc, onValueChange = { desc = it }, label = "DESCRIPTION (optionnel)")
            }
        },
        confirmButton = {
            Button(
                onClick  = { if (name.isNotBlank()) onCreate(name, desc) },
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp),
                enabled  = name.isNotBlank()
            ) { Text("CRÉER", style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}

@Composable
private fun AddExerciseDialog(exercises: List<Exercise>, onDismiss: () -> Unit, onAdd: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = if (query.isBlank()) exercises
    else exercises.filter { it.name.contains(query, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text("AJOUTER EXERCICE", style = MaterialTheme.typography.headlineSmall, color = White) },
        text = {
            Column {
                OutlinedTextField(
                    value         = query,
                    onValueChange = { query = it },
                    placeholder   = { Text("Rechercher...", color = WhiteFaint) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = WhiteMuted) },
                    modifier      = Modifier.fillMaxWidth(),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = White,
                        unfocusedBorderColor = BlackBorder,
                        focusedTextColor     = White,
                        unfocusedTextColor   = WhiteDim,
                        cursorColor          = White
                    ),
                    shape      = RoundedCornerShape(8.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            onClick = { onAdd(ex.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(8.dp),
                            color    = BlackElevated,
                            border   = BorderStroke(1.dp, BlackBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.name, style = MaterialTheme.typography.bodyMedium, color = White, modifier = Modifier.weight(1f))
                                Icon(Icons.Default.Add, null, tint = WhiteFaint, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("FERMER", color = WhiteMuted) }
        }
    )
}

@Composable
private fun EditWorkoutDialog(workout: WorkoutExercise, onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var reps   by remember { mutableStateOf(workout.reps?.toString()    ?: "") }
    var series by remember { mutableStateOf(workout.series?.toString()  ?: "") }
    var rest   by remember { mutableStateOf(workout.restTime?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text("MODIFIER L'EXERCICE", style = MaterialTheme.typography.headlineSmall, color = White) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(workout.exerciseName.uppercase(), style = MaterialTheme.typography.labelMedium, color = WhiteMuted)
                Spacer(Modifier.height(4.dp))
                CoreTextField(value = series, onValueChange = { series = it }, label = "SÉRIES",          keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                CoreTextField(value = reps,   onValueChange = { reps   = it }, label = "RÉPÉTITIONS",     keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                CoreTextField(value = rest,   onValueChange = { rest   = it }, label = "REPOS (secondes)", keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            }
        },
        confirmButton = {
            Button(
                onClick  = { onConfirm(reps, series, rest) },
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp)
            ) { Text("SAUVEGARDER", style = MaterialTheme.typography.labelLarge.copy(color = Black)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}

@Composable
private fun EditProgramDialog(program: Program, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf(program.name) }
    var desc by remember { mutableStateOf(program.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text("MODIFIER PROGRAMME", style = MaterialTheme.typography.headlineSmall, color = White) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CoreTextField(value = name, onValueChange = { name = it }, label = "NOM")
                CoreTextField(value = desc, onValueChange = { desc = it }, label = "DESCRIPTION")
            }
        },
        confirmButton = {
            Button(
                onClick  = { if (name.isNotBlank()) onConfirm(name, desc) },
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp),
                enabled  = name.isNotBlank()
            ) { Text("SAUVEGARDER", style = MaterialTheme.typography.labelLarge.copy(color = Black)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}
