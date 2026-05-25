package com.coreup.app.ui.screens.exercises

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import com.coreup.app.data.models.Category
import com.coreup.app.data.models.Exercise
import com.coreup.app.data.models.Muscle
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState

enum class SortOrder(val label: String) { AZ("A→Z"), ZA("Z→A"), CATEGORY("Catégorie"), MUSCLE("Muscle") }

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    private val tokenStore: TokenStore
) : ViewModel() {
    private val _exercises        = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises
    private val _categories       = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories
    private val _muscles          = MutableStateFlow<List<Muscle>>(emptyList())
    val muscles: StateFlow<List<Muscle>> = _muscles
    private val _loading          = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _query            = MutableStateFlow("")
    val query: StateFlow<String> = _query
    private val _toast            = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast
    private val _currentUserId    = MutableStateFlow(0)
    val currentUserId: StateFlow<Int> = _currentUserId
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory
    private val _selectedMuscle   = MutableStateFlow<String?>(null)
    val selectedMuscle: StateFlow<String?> = _selectedMuscle
    private val _sortOrder = MutableStateFlow(SortOrder.AZ)
    val sortOrder: StateFlow<SortOrder> = _sortOrder
    fun onSortChange(order: SortOrder) { _sortOrder.value = order }

    init {
        viewModelScope.launch { _currentUserId.value = tokenStore.getUserId() }
        load()
    }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            val ex = RetrofitClient.api.getExercises()
            if (ex.isSuccessful) _exercises.value = ex.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        try {
            val cat = RetrofitClient.api.getCategories()
            if (cat.isSuccessful) _categories.value = cat.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        try {
            val mus = RetrofitClient.api.getMuscles()
            if (mus.isSuccessful) _muscles.value = mus.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun onQueryChange(q: String)          { _query.value = q }
    fun onCategorySelect(name: String?)   { _selectedCategory.value = if (_selectedCategory.value == name) null else name }
    fun onMuscleSelect(name: String?)     { _selectedMuscle.value = if (_selectedMuscle.value == name) null else name }

    fun createExercise(name: String, desc: String, reps: String, series: String, rest: String, categoryId: String, muscleId: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        try {
            val body = mutableMapOf("name" to name).also {
                if (desc.isNotBlank())       it["description"] = desc
                if (reps.isNotBlank())       it["reps"]        = reps
                if (series.isNotBlank())     it["nber_series"] = series
                if (rest.isNotBlank())       it["rest_time"]   = rest
                if (categoryId.isNotBlank()) it["id_cat"]      = categoryId
                if (muscleId.isNotBlank())   it["id_muscle"]   = muscleId
            }
            val res = RetrofitClient.api.createExercise(body)
            if (res.isSuccessful) { load(); _toast.value = "Exercice créé ✓" }
            else _toast.value = "Erreur création"
        } catch (_: Exception) { _toast.value = "Erreur réseau" }
    }

    fun updateExercise(id: Int, name: String, desc: String, reps: String, series: String, rest: String, categoryId: String, muscleId: String) = viewModelScope.launch {
        try {
            val body = mutableMapOf("name" to name).also {
                if (desc.isNotBlank())       it["description"] = desc
                if (reps.isNotBlank())       it["reps"]        = reps
                if (series.isNotBlank())     it["nber_series"] = series
                if (rest.isNotBlank())       it["rest_time"]   = rest
                if (categoryId.isNotBlank()) it["id_cat"]      = categoryId
                if (muscleId.isNotBlank())   it["id_muscle"]   = muscleId
            }
            val res = RetrofitClient.api.updateExercise(id, body)
            if (res.isSuccessful) { load(); _toast.value = "Exercice modifié ✓" }
        } catch (_: Exception) { _toast.value = "Erreur réseau" }
    }

    fun deleteExercise(id: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.deleteExercise(id)
            _exercises.value = _exercises.value.filter { it.id != id }
            _toast.value = "Exercice supprimé"
        } catch (_: Exception) {}
    }

    fun clearToast() { _toast.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(onBack: () -> Unit, onViewDetail: (Int) -> Unit = {}, vm: ExercisesViewModel = hiltViewModel()) {
    val exercises        by vm.exercises.collectAsState()
    val categories       by vm.categories.collectAsState()
    val muscles          by vm.muscles.collectAsState()
    val loading          by vm.loading.collectAsState()
    val query            by vm.query.collectAsState()
    val toast            by vm.toast.collectAsState()
    val currentUserId    by vm.currentUserId.collectAsState()
    val selectedCategory by vm.selectedCategory.collectAsState()
    val selectedMuscle   by vm.selectedMuscle.collectAsState()
    val sortOrder        by vm.sortOrder.collectAsState()
    var showSortMenu     by remember { mutableStateOf(false) }

    var showCreate      by remember { mutableStateOf(false) }
    var editTarget      by remember { mutableStateOf<Exercise?>(null) }
    var pendingDeleteId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2000).also { vm.clearToast() }
    }

    val filtered = exercises
        .let { list -> if (query.isBlank()) list else list.filter { it.name.contains(query, ignoreCase = true) } }
        .let { list -> if (selectedCategory == null) list else list.filter { it.category == selectedCategory } }
        .let { list -> if (selectedMuscle == null) list else list.filter { it.muscleName == selectedMuscle } }
        .let { list -> when (sortOrder) {
            SortOrder.AZ       -> list.sortedBy { it.name.lowercase() }
            SortOrder.ZA       -> list.sortedByDescending { it.name.lowercase() }
            SortOrder.CATEGORY -> list.sortedBy { it.category ?: "zzz" }
            SortOrder.MUSCLE   -> list.sortedBy { it.muscleName ?: "zzz" }
        }}

    val myExercises    = if (currentUserId != 0) filtered.filter { it.userId == currentUserId } else emptyList()
    val otherExercises = if (currentUserId != 0) filtered.filter { it.userId != currentUserId } else filtered

    val activeFilterCount = listOfNotNull(selectedCategory, selectedMuscle).size

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CoreTopBar(
                title   = "EXERCICES",
                onBack  = onBack,
                actions = {
                    if (activeFilterCount > 0) {
                        IconButton(onClick = { vm.onCategorySelect(null); vm.onMuscleSelect(null) }) {
                            BadgedBox(badge = { Badge(containerColor = White) { Text("$activeFilterCount", color = Black, style = MaterialTheme.typography.labelSmall) } }) {
                                Icon(Icons.Default.FilterList, null, tint = White)
                            }
                        }
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, null, tint = if (sortOrder != SortOrder.AZ) White else WhiteMuted)
                        }
                        DropdownMenu(
                            expanded         = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier         = Modifier.background(BlackCard).border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                        ) {
                            SortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text        = { Text(order.label, color = if (sortOrder == order) White else WhiteMuted) },
                                    onClick     = { vm.onSortChange(order); showSortMenu = false },
                                    leadingIcon = { if (sortOrder == order) Icon(Icons.Default.Check, null, tint = White) }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { showCreate = true }) {
                        Icon(Icons.Default.Add, null, tint = White)
                    }
                }
            )

            OutlinedTextField(
                value         = query,
                onValueChange = vm::onQueryChange,
                placeholder   = { Text("Rechercher...", color = WhiteFaint) },
                leadingIcon   = { Icon(Icons.Default.Search, null, tint = WhiteMuted) },
                modifier      = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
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

            if (categories.isNotEmpty()) {
                LazyRow(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val selected = selectedCategory == cat.name
                        FilterPill(label = cat.name, selected = selected, onClick = { vm.onCategorySelect(cat.name) })
                    }
                }
            }

            if (muscles.isNotEmpty()) {
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(muscles, key = { it.id }) { mus ->
                        val selected = selectedMuscle == mus.name
                        FilterPill(label = mus.name, selected = selected, onClick = { vm.onMuscleSelect(mus.name) })
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh    = vm::load,
                modifier     = Modifier.weight(1f)
            ) {
            if (loading) {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
                    items(6) { ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 12.dp)) }
                }
            } else if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FitnessCenter, null, tint = WhiteFaint, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Aucun exercice trouvé", style = MaterialTheme.typography.bodyMedium.copy(color = WhiteMuted))
                        if (activeFilterCount > 0) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { vm.onCategorySelect(null); vm.onMuscleSelect(null) }) {
                                Text("Effacer les filtres", color = White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (myExercises.isNotEmpty()) {
                        item { SectionHeader("MES EXERCICES") }
                        items(myExercises, key = { it.id }) { ex ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value != SwipeToDismissBoxValue.Settled) {
                                        pendingDeleteId = ex.id
                                    }
                                    false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Error)
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = White)
                                    }
                                }
                            ) {
                                ExerciseCard(ex = ex, isOwner = true, onEdit = { editTarget = ex }, onDelete = { pendingDeleteId = ex.id }, onClick = { onViewDetail(ex.id) })
                            }
                        }
                    }
                    if (otherExercises.isNotEmpty()) {
                        if (myExercises.isNotEmpty()) item { SectionHeader("AUTRES EXERCICES") }
                        items(otherExercises, key = { it.id }) { ex ->
                            ExerciseCard(ex = ex, isOwner = false, onEdit = {}, onDelete = {}, onClick = { onViewDetail(ex.id) })
                        }
                    }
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

    pendingDeleteId?.let { id ->
        ConfirmDeleteDialog(
            message  = "Supprimer cet exercice ? Cette action est irréversible.",
            onConfirm = { vm.deleteExercise(id); pendingDeleteId = null },
            onDismiss = { pendingDeleteId = null }
        )
    }

    if (showCreate) {
        ExerciseFormDialog(
            title      = "NOUVEL EXERCICE",
            exercise   = null,
            categories = categories,
            muscles    = muscles,
            onDismiss  = { showCreate = false },
            onConfirm  = { n, d, r, s, rest, catId, musId ->
                vm.createExercise(n, d, r, s, rest, catId, musId)
                showCreate = false
            }
        )
    }

    editTarget?.let { ex ->
        ExerciseFormDialog(
            title      = "MODIFIER",
            exercise   = ex,
            categories = categories,
            muscles    = muscles,
            onDismiss  = { editTarget = null },
            onConfirm  = { n, d, r, s, rest, catId, musId ->
                vm.updateExercise(ex.id, n, d, r, s, rest, catId, musId)
                editTarget = null
            }
        )
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val bgColor      = if (selected) White else BlackCard
    val textColor    = if (selected) Black else WhiteMuted
    val borderColor  = if (selected) White else BlackBorder

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = textColor, letterSpacing = 0.5.sp))
    }
}

@Composable
private fun ExerciseCard(ex: Exercise, isOwner: Boolean, onEdit: () -> Unit, onDelete: () -> Unit, onClick: () -> Unit = {}) {
    var showMenu by remember { mutableStateOf(false) }
    CoreCard(onClick = onClick) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(ex.name, style = MaterialTheme.typography.titleMedium.copy(color = White))
                ex.description?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it.take(80) + if (it.length > 80) "…" else "",
                        style    = MaterialTheme.typography.bodySmall.copy(color = WhiteMuted),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    ex.category?.let    { TagChip(it) }
                    ex.muscleName?.let  { TagChip(it) }
                    ex.series?.let      { TagChip("${it}x séries") }
                    ex.reps?.let        { TagChip("${it} reps") }
                    ex.restTime?.let    { TagChip("${it}s repos") }
                }
            }
            if (isOwner) {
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
                            text        = { Text("Supprimer", color = Error) },
                            onClick     = { onDelete(); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Error) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseFormDialog(
    title: String,
    exercise: Exercise?,
    categories: List<Category>,
    muscles: List<Muscle>,
    onDismiss: () -> Unit,
    onConfirm: (name: String, desc: String, reps: String, series: String, rest: String, categoryId: String, muscleId: String) -> Unit
) {
    var name     by remember { mutableStateOf(exercise?.name ?: "") }
    var desc     by remember { mutableStateOf(exercise?.description ?: "") }
    var reps     by remember { mutableStateOf(exercise?.reps?.toString() ?: "") }
    var series   by remember { mutableStateOf(exercise?.series?.toString() ?: "") }
    var rest     by remember { mutableStateOf(exercise?.restTime?.toString() ?: "") }

    var selectedCatId  by remember { mutableStateOf("") }
    var selectedMusId  by remember { mutableStateOf("") }
    var showCatMenu    by remember { mutableStateOf(false) }
    var showMusMenu    by remember { mutableStateOf(false) }

    val selectedCatName = categories.find { it.id.toString() == selectedCatId }?.name
        ?: exercise?.category ?: "Catégorie"
    val selectedMusName = muscles.find { it.id.toString() == selectedMusId }?.name
        ?: exercise?.muscleName ?: "Muscle"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BlackCard,
        shape            = RoundedCornerShape(12.dp),
        title = { Text(title, style = MaterialTheme.typography.headlineSmall.copy(color = White)) },
        text  = {
            Column(
                modifier            = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CoreTextField(value = name,   onValueChange = { name = it },   label = "NOM *")
                CoreTextField(value = desc,   onValueChange = { desc = it },   label = "DESCRIPTION")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CoreTextField(value = series, onValueChange = { series = it }, label = "SÉRIES", modifier = Modifier.weight(1f))
                    CoreTextField(value = reps,   onValueChange = { reps = it },   label = "REPS",   modifier = Modifier.weight(1f))
                }
                CoreTextField(value = rest, onValueChange = { rest = it }, label = "REPOS (sec)")

                if (categories.isNotEmpty()) {
                    Box {
                        OutlinedButton(
                            onClick  = { showCatMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(8.dp),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = if (selectedCatId.isNotBlank() || exercise?.category != null) White else WhiteFaint),
                            border   = androidx.compose.foundation.BorderStroke(1.dp, BlackBorder)
                        ) {
                            Text(selectedCatName, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(
                            expanded         = showCatMenu,
                            onDismissRequest = { showCatMenu = false },
                            modifier         = Modifier.background(BlackCard).border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                        ) {
                            DropdownMenuItem(
                                text    = { Text("— Aucune —", color = WhiteMuted) },
                                onClick = { selectedCatId = ""; showCatMenu = false }
                            )
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text    = { Text(cat.name, color = White) },
                                    onClick = { selectedCatId = cat.id.toString(); showCatMenu = false }
                                )
                            }
                        }
                    }
                }

                if (muscles.isNotEmpty()) {
                    Box {
                        OutlinedButton(
                            onClick  = { showMusMenu = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(8.dp),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = if (selectedMusId.isNotBlank() || exercise?.muscleName != null) White else WhiteFaint),
                            border   = androidx.compose.foundation.BorderStroke(1.dp, BlackBorder)
                        ) {
                            Text(selectedMusName, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(
                            expanded         = showMusMenu,
                            onDismissRequest = { showMusMenu = false },
                            modifier         = Modifier.background(BlackCard).border(1.dp, BlackBorder, RoundedCornerShape(8.dp))
                        ) {
                            DropdownMenuItem(
                                text    = { Text("— Aucun —", color = WhiteMuted) },
                                onClick = { selectedMusId = ""; showMusMenu = false }
                            )
                            muscles.forEach { mus ->
                                DropdownMenuItem(
                                    text    = { Text(mus.name, color = White) },
                                    onClick = { selectedMusId = mus.id.toString(); showMusMenu = false }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick  = { if (name.isNotBlank()) onConfirm(name, desc, reps, series, rest, selectedCatId, selectedMusId) },
                colors   = ButtonDefaults.buttonColors(containerColor = White, contentColor = Black),
                shape    = RoundedCornerShape(8.dp),
                enabled  = name.isNotBlank()
            ) { Text(if (exercise == null) "CRÉER" else "MODIFIER", style = MaterialTheme.typography.labelLarge.copy(color = Black)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ANNULER", color = WhiteMuted) }
        }
    )
}
