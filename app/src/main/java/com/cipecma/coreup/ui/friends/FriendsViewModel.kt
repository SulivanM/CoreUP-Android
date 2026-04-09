package com.cipecma.coreup.ui.friends

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cipecma.coreup.network.Friend
import com.cipecma.coreup.network.FriendRequest
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch

class FriendsViewModel : ViewModel() {

    private val _friends = MutableLiveData<List<Friend>>()
    val friends: LiveData<List<Friend>> = _friends

    private val _requests = MutableLiveData<List<FriendRequest>>()
    val requests: LiveData<List<FriendRequest>> = _requests

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        fetchFriends()
        fetchRequests()
    }

    fun fetchFriends() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getFriends()
                if (response.isSuccessful) {
                    _friends.postValue(response.body()?.data ?: emptyList())
                } else {
                    _error.postValue("Erreur lors de la récupération des amis")
                }
            } catch (e: Exception) {
                Log.e("FriendsViewModel", "Error fetching friends", e)
                _error.postValue("Erreur réseau")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun fetchRequests() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getFriendRequests()
                if (response.isSuccessful) {
                    _requests.postValue(response.body()?.data ?: emptyList())
                }
            } catch (e: Exception) {
                Log.e("FriendsViewModel", "Error fetching requests", e)
            }
        }
    }

    fun deleteFriend(friendId: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.deleteFriend(friendId)
                if (response.isSuccessful) {
                    fetchFriends()
                }
            } catch (e: Exception) {
                Log.e("FriendsViewModel", "Error deleting friend", e)
            }
        }
    }

    fun acceptRequest(requestId: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.acceptFriendRequest(requestId)
                if (response.isSuccessful) {
                    fetchRequests()
                    fetchFriends()
                }
            } catch (e: Exception) {
                Log.e("FriendsViewModel", "Error accepting request", e)
            }
        }
    }

    fun rejectRequest(requestId: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.rejectFriendRequest(requestId)
                if (response.isSuccessful) {
                    fetchRequests()
                }
            } catch (e: Exception) {
                Log.e("FriendsViewModel", "Error rejecting request", e)
            }
        }
    }
}
