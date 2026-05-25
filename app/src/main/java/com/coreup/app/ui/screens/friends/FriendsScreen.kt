package com.coreup.app.ui.screens.friends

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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.models.Friend
import com.coreup.app.data.models.FriendRequest
import com.coreup.app.data.models.User
import com.coreup.app.ui.components.*
import com.coreup.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState

@HiltViewModel
class FriendsViewModel @Inject constructor() : ViewModel() {

    private val _friends  = MutableStateFlow<List<Friend>>(emptyList())
    val friends: StateFlow<List<Friend>> = _friends

    private val _requests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val requests: StateFlow<List<FriendRequest>> = _requests

    private val _sent     = MutableStateFlow<List<FriendRequest>>(emptyList())
    val sent: StateFlow<List<FriendRequest>> = _sent

    private val _searchQuery  = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading: StateFlow<Boolean> = _searchLoading

    private val _loading  = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _toast    = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast

    @OptIn(FlowPreview::class)
    private val debouncedSearch = _searchQuery
        .debounce(400)
        .distinctUntilChanged()

    init {
        loadAll()
        viewModelScope.launch {
            debouncedSearch.collect { q ->
                if (q.length >= 2) performSearch(q)
                else _searchResults.value = emptyList()
            }
        }
    }

    fun loadAll() = viewModelScope.launch {
        _loading.value = true
        try {
            val f = RetrofitClient.api.getFriends()
            val r = RetrofitClient.api.getFriendRequests()
            val s = RetrofitClient.api.getSentRequests()
            if (f.isSuccessful) _friends.value  = f.body()?.data ?: emptyList()
            if (r.isSuccessful) _requests.value = r.body()?.data ?: emptyList()
            if (s.isSuccessful) _sent.value     = s.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _loading.value = false
    }

    fun onSearchQuery(q: String) { _searchQuery.value = q }

    private suspend fun performSearch(q: String) {
        _searchLoading.value = true
        try {
            val res = RetrofitClient.api.searchUsers(q)
            if (res.isSuccessful) _searchResults.value = res.body()?.data ?: emptyList()
        } catch (_: Exception) {}
        _searchLoading.value = false
    }

    fun sendRequest(receiverId: Int) = viewModelScope.launch {
        try {
            val res = RetrofitClient.api.sendFriendRequest(mapOf("receiver_id" to receiverId))
            if (res.isSuccessful) {
                _toast.value = "Demande envoyée !"
                loadAll()
            } else _toast.value = "Erreur lors de l'envoi"
        } catch (e: Exception) { _toast.value = "Erreur: ${e.message}" }
    }

    fun accept(requesterId: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.acceptFriendRequest(requesterId)
            _toast.value = "Ami ajouté !"
            loadAll()
        } catch (_: Exception) { _toast.value = "Erreur" }
    }

    fun reject(requesterId: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.rejectFriendRequest(requesterId)
            loadAll()
        } catch (_: Exception) {}
    }

    fun cancel(receiverId: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.cancelFriendRequest(receiverId)
            _toast.value = "Demande annulée"
            loadAll()
        } catch (_: Exception) {}
    }

    fun removeFriend(friendId: Int) = viewModelScope.launch {
        try {
            RetrofitClient.api.removeFriend(friendId)
            _friends.value = _friends.value.filter { it.id != friendId }
            _toast.value = "Ami supprimé"
        } catch (_: Exception) {}
    }

    fun clearToast() { _toast.value = null }
}

private enum class FriendTab(val label: String) { AMIS("AMIS"), RECHERCHE("RECHERCHER"), DEMANDES("DEMANDES") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(onBack: () -> Unit, onViewFriendPrograms: (Int, String) -> Unit = { _, _ -> }, vm: FriendsViewModel = hiltViewModel()) {
    val friends  by vm.friends.collectAsState()
    val requests by vm.requests.collectAsState()
    val sent     by vm.sent.collectAsState()
    val query    by vm.searchQuery.collectAsState()
    val results  by vm.searchResults.collectAsState()
    val sLoading by vm.searchLoading.collectAsState()
    val loading  by vm.loading.collectAsState()
    val toast    by vm.toast.collectAsState()

    var tab                    by remember { mutableStateOf(FriendTab.AMIS) }
    var pendingRemoveFriendId  by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(toast) {
        if (toast != null) kotlinx.coroutines.delay(2000).also { vm.clearToast() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black).systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CoreTopBar(title = "COMMUNAUTÉ", onBack = onBack)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FriendTab.entries.forEach { t ->
                    val selected = tab == t
                    val badge = when (t) {
                        FriendTab.DEMANDES -> requests.size
                        else -> 0
                    }
                    Surface(
                        onClick = { tab = t },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(8.dp),
                        color    = if (selected) White else BlackCard,
                        border   = if (!selected) BorderStroke(1.dp, BlackBorder) else null
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                t.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Black else WhiteMuted
                                )
                            )
                            if (badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-4).dp, y = 4.dp)
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Error),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$badge", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = White))
                                }
                            }
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = loading,
                onRefresh    = vm::loadAll,
                modifier     = Modifier.weight(1f)
            ) {
            AnimatedContent(targetState = tab, label = "friend_tab") { currentTab ->
                when (currentTab) {
                    FriendTab.AMIS     -> FriendsList(friends, loading, onRemove = { pendingRemoveFriendId = it }, onViewPrograms = { id, name -> onViewFriendPrograms(id, name) })
                    FriendTab.RECHERCHE -> SearchTab(query, results, sLoading, sent, friends,
                        onQueryChange = vm::onSearchQuery, onSend = { vm.sendRequest(it) }, onCancel = { vm.cancel(it) })
                    FriendTab.DEMANDES -> RequestsTab(requests, onAccept = { vm.accept(it) }, onReject = { vm.reject(it) })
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

    pendingRemoveFriendId?.let { id ->
        ConfirmDeleteDialog(
            title        = "SUPPRIMER AMI",
            message      = "Retirer cet ami de votre liste ?",
            confirmLabel = "RETIRER",
            onConfirm    = { vm.removeFriend(id); pendingRemoveFriendId = null },
            onDismiss    = { pendingRemoveFriendId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendsList(friends: List<Friend>, loading: Boolean, onRemove: (Int) -> Unit, onViewPrograms: (Int, String) -> Unit) {
    if (loading) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { ShimmerBox(Modifier.fillMaxWidth().height(72.dp)) }
        }
        return
    }
    if (friends.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Aucun ami pour l'instant", style = MaterialTheme.typography.bodyMedium)
                Text("Utilisez Rechercher pour en trouver", style = MaterialTheme.typography.bodySmall)
            }
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(friends, key = { it.id }) { f ->
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    if (value != SwipeToDismissBoxValue.Settled) onRemove(f.id)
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
                        Icon(Icons.Default.PersonRemove, null, tint = White)
                    }
                }
            ) {
                FriendRow(
                    initials = f.initials,
                    name     = f.displayName,
                    onClick  = { onViewPrograms(f.id, f.displayName) },
                    trailing = {
                        IconButton(onClick = { onRemove(f.id) }) {
                            Icon(Icons.Default.PersonRemove, null, tint = WhiteFaint)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchTab(
    query: String,
    results: List<User>,
    loading: Boolean,
    sent: List<FriendRequest>,
    friends: List<Friend>,
    onQueryChange: (String) -> Unit,
    onSend: (Int) -> Unit,
    onCancel: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = query,
            onValueChange = onQueryChange,
            placeholder   = { Text("Nom, prénom ou pseudo...", color = WhiteFaint) },
            leadingIcon   = { Icon(Icons.Default.Search, null, tint = WhiteMuted) },
            modifier      = Modifier.fillMaxWidth().padding(16.dp),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = White,
                unfocusedBorderColor = BlackBorder,
                focusedTextColor     = White,
                unfocusedTextColor   = WhiteDim,
                cursorColor          = White
            ),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )

        if (loading) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { u ->
                    val isFriend = friends.any { it.id == u.id }
                    val sentReq  = sent.any { it.id == u.id }
                    FriendRow(
                        initials = u.initials,
                        name     = u.displayName,
                        trailing = {
                            when {
                                isFriend -> Icon(Icons.Default.Check, null, tint = Success)
                                sentReq  -> OutlinedButton(
                                    onClick = { onCancel(u.id) },
                                    border  = BorderStroke(1.dp, BlackBorder),
                                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = WhiteMuted)
                                ) { Text("Annuler", style = MaterialTheme.typography.labelSmall) }
                                else     -> IconButton(onClick = { onSend(u.id) }) {
                                    Icon(Icons.Default.PersonAdd, null, tint = White)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestsTab(
    requests: List<FriendRequest>,
    onAccept: (Int) -> Unit,
    onReject: (Int) -> Unit
) {
    if (requests.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aucune demande en attente", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(requests, key = { it.id }) { r ->
            FriendRow(
                initials = r.initials,
                name     = r.displayName,
                trailing = {
                    Row {
                        IconButton(onClick = { onReject(r.id) }) {
                            Icon(Icons.Default.Close, null, tint = Error)
                        }
                        IconButton(onClick = { onAccept(r.id) }) {
                            Icon(Icons.Default.Check, null, tint = Success)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun FriendRow(initials: String, name: String, trailing: @Composable () -> Unit, onClick: (() -> Unit)? = null) {
    CoreCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AvatarCircle(initials = initials)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    if (onClick != null) {
                        Text("Voir les programmes", style = MaterialTheme.typography.bodySmall.copy(color = WhiteFaint))
                    }
                }
            }
            trailing()
        }
    }
}
