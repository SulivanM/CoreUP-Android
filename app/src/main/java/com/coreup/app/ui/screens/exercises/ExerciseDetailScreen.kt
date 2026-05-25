package com.coreup.app.ui.screens.exercises

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import com.coreup.app.data.models.Exercise
import com.coreup.app.data.models.ExerciseComment
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExerciseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val tokenStore: TokenStore
) : ViewModel() {
    val exerciseId: Int = savedStateHandle.get<Int>("exerciseId") ?: 0

    private val _exercise    = MutableStateFlow<Exercise?>(null)
    val exercise: StateFlow<Exercise?> = _exercise
    private val _comments    = MutableStateFlow<List<ExerciseComment>>(emptyList())
    val comments: StateFlow<List<ExerciseComment>> = _comments
    private val _loading     = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _commentText = MutableStateFlow("")
    val commentText: StateFlow<String> = _commentText
    private val _sending     = MutableStateFlow(false)
    val sending: StateFlow<Boolean> = _sending
    private val _toast       = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast
    private val _currentUserId = MutableStateFlow(0)
    val currentUserId: StateFlow<Int> = _currentUserId

    init {
        viewModelScope.launch { _currentUserId.value = tokenStore.getUserId() }
        load()
    }

    fun load() = viewModelScope.launch {
        _loading.value = true
        try {
            val ex = RetrofitClient.api.getExercise(exerciseId)
            if (ex.isSuccessful) _exercise.value = ex.body()?.data
            val cm = RetrofitClient.api.getExerciseComments(exerciseId)
            if (cm.isSuccessful) _comments.value = cm.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun onCommentChange(text: String) { _commentText.value = text }

    fun sendComment() = viewModelScope.launch {
        val text = _commentText.value.trim()
        if (text.isBlank()) return@launch
        _sending.value = true
        try {
            val res = RetrofitClient.api.addExerciseComment(exerciseId, text)
            if (res.isSuccessful) {
                _commentText.value = ""
                val cm = RetrofitClient.api.getExerciseComments(exerciseId)
                if (cm.isSuccessful) _comments.value = cm.body()?.data ?: emptyList()
                _toast.value = "Commentaire ajouté ✓"
            }
        } catch (_: Exception) { _toast.value = "Erreur envoi" }
        _sending.value = false
    }

    fun clearToast() { _toast.value = null }
}

@Composable
fun ExerciseDetailScreen(
    exerciseId: Int,
    onBack: () -> Unit,
    onEdit: ((Exercise) -> Unit)? = null,
    onDelete: ((Int) -> Unit)? = null,
    vm: ExerciseDetailViewModel = hiltViewModel()
) {
    val exercise     by vm.exercise.collectAsState()
    val comments     by vm.comments.collectAsState()
    val loading      by vm.loading.collectAsState()
    val commentText  by vm.commentText.collectAsState()
    val sending      by vm.sending.collectAsState()
    val toast        by vm.toast.collectAsState()
    val currentUserId by vm.currentUserId.collectAsState()

    val isOwner = exercise != null && currentUserId != 0 && exercise!!.userId == currentUserId

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2000).also { vm.clearToast() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CoreTopBar(
                title   = exercise?.name?.uppercase() ?: "EXERCICE",
                onBack  = onBack,
                actions = {
                    if (isOwner && onEdit != null && onDelete != null) {
                        exercise?.let { ex ->
                            IconButton(onClick = { onEdit(ex) }) {
                                Icon(Icons.Default.Edit, null, tint = White)
                            }
                            IconButton(onClick = { onDelete(ex.id) }) {
                                Icon(Icons.Default.Delete, null, tint = Error)
                            }
                        }
                    }
                }
            )

            if (loading && exercise == null) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerBox(Modifier.fillMaxWidth().height(120.dp))
                    ShimmerBox(Modifier.fillMaxWidth().height(80.dp))
                }
            } else {
                LazyColumn(
                    modifier       = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    exercise?.let { ex ->
                        item {
                            CoreCard {
                                if (ex.category != null || ex.muscleName != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ex.category?.let   { TagChip(it) }
                                        ex.muscleName?.let { TagChip(it) }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                }
                                ex.description?.takeIf { it.isNotBlank() }?.let { desc ->
                                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = WhiteDim)
                                    Spacer(Modifier.height(12.dp))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    ex.series?.let  { StatCell("SÉRIES",  "$it") }
                                    ex.reps?.let    { StatCell("REPS",    "$it") }
                                    ex.restTime?.let { StatCell("REPOS",  "${it}s") }
                                }
                            }
                        }

                        item {
                            SectionHeader("COMMENTAIRES (${comments.size})")
                        }
                    }

                    if (comments.isEmpty() && !loading) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text("Aucun commentaire — soyez le premier !", style = MaterialTheme.typography.bodySmall, color = WhiteFaint)
                            }
                        }
                    }

                    items(comments, key = { it.id }) { c ->
                        CommentCard(comment = c)
                    }
                }

                HorizontalDivider(color = BlackBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BlackSurface)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value         = commentText,
                        onValueChange = vm::onCommentChange,
                        placeholder   = { Text("Ajouter un commentaire...", color = WhiteFaint) },
                        modifier      = Modifier.weight(1f),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = White,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor     = White,
                            unfocusedTextColor   = WhiteDim,
                            cursorColor          = White
                        ),
                        shape     = RoundedCornerShape(8.dp),
                        maxLines  = 3
                    )
                    IconButton(
                        onClick  = vm::sendComment,
                        enabled  = commentText.isNotBlank() && !sending
                    ) {
                        if (sending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, null, tint = if (commentText.isNotBlank()) White else WhiteFaint)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible  = toast != null,
            enter    = fadeIn() + slideInVertically { it },
            exit     = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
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
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(color = White, fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = WhiteMuted, letterSpacing = 1.sp))
    }
}

@Composable
private fun CommentCard(comment: ExerciseComment) {
    CoreCard {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(BlackElevated)
                    .border(1.dp, BlackBorder, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    (comment.userName?.take(1) ?: "?").uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(color = White)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        comment.userName ?: "Anonyme",
                        style = MaterialTheme.typography.labelMedium.copy(color = White, fontWeight = FontWeight.Bold)
                    )
                    comment.createdAt?.let { date ->
                        Text(
                            date.take(10),
                            style = MaterialTheme.typography.labelSmall.copy(color = WhiteFaint, fontSize = 10.sp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(comment.content, style = MaterialTheme.typography.bodyMedium.copy(color = WhiteDim))
            }
        }
    }
}
