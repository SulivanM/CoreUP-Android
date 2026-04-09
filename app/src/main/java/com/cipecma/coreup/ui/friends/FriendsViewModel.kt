package com.cipecma.coreup.ui.friends

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseViewModel
import com.cipecma.coreup.util.Resource
import com.google.gson.Gson
import retrofit2.Response

class FriendsViewModel : BaseViewModel() {

    private val _friendsState = MutableLiveData<Resource<Triple<List<Friend>, List<FriendRequest>, List<FriendRequest>>>>()
    val friendsState: LiveData<Resource<Triple<List<Friend>, List<FriendRequest>, List<FriendRequest>>>> = _friendsState

    private val _searchState = MutableLiveData<Resource<List<User>>>()
    val searchState: LiveData<Resource<List<User>>> = _searchState

    private val _actionState = MutableLiveData<Resource<Unit>>()
    val actionState: LiveData<Resource<Unit>> = _actionState

    fun fetchFriendsData() {
        launchSafe(_friendsState) {
            val friends = handleResponse(RetrofitClient.api.getFriends())
            val received = handleResponse(RetrofitClient.api.getFriendRequests())
            val sent = handleResponse(RetrofitClient.api.getSentFriendRequests())
            Triple(friends, received, sent)
        }
    }

    fun searchUsers(query: String) {
        launchSafe(_searchState) {
            handleResponse(RetrofitClient.api.searchUsers(query))
        }
    }

    fun acceptRequest(id: Int) {
        launchSafe(_actionState) {
            handleResponse(RetrofitClient.api.acceptFriendRequest(id))
            fetchFriendsData()
        }
    }

    fun rejectRequest(id: Int) {
        launchSafe(_actionState) {
            handleResponse(RetrofitClient.api.rejectFriendRequest(id))
            fetchFriendsData()
        }
    }

    fun cancelRequest(id: Int) {
        launchSafe(_actionState) {
            handleResponse(RetrofitClient.api.cancelFriendRequest(id))
            fetchFriendsData()
        }
    }

    fun deleteFriend(id: Int) {
        launchSafe(_actionState) {
            handleResponse(RetrofitClient.api.deleteFriend(id))
            fetchFriendsData()
        }
    }

    fun sendFriendRequest(receiverId: Int) {
        launchSafe(_actionState) {
            handleResponse(RetrofitClient.api.sendFriendRequest(FriendRequestInput(receiverId)))
            fetchFriendsData()
        }
    }

    fun clearActionState() {
        _actionState.value = null
    }
}
