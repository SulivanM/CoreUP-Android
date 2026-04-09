package com.cipecma.coreup.ui.friends

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemFriendBinding
import com.cipecma.coreup.databinding.ItemFriendRequestBinding
import com.cipecma.coreup.network.Friend
import com.cipecma.coreup.network.FriendRequest
import com.cipecma.coreup.network.FriendRequestInput
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FriendsFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: FriendsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this)[FriendsViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.textHomeTitle.text = getString(R.string.menu_amis)
        binding.fabAddProgram.contentDescription = "Ajouter un ami"

        val friendsAdapter = FriendsAdapter { friend ->
            // TODO: Navigate to friend's programs
            Toast.makeText(context, "Voir les programmes de ${friend.username}", Toast.LENGTH_SHORT).show()
        }
        val requestsAdapter = RequestsAdapter(
            onAccept = { viewModel.acceptRequest(it.id) },
            onReject = { viewModel.rejectRequest(it.id) }
        )

        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ConcatAdapter(requestsAdapter, friendsAdapter)
        }

        viewModel.friends.observe(viewLifecycleOwner) {
            friendsAdapter.submitList(it)
            updateEmptyState()
        }

        viewModel.requests.observe(viewLifecycleOwner) {
            requestsAdapter.submitList(it)
            updateEmptyState()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.loadingSpinner.visibility = if (it) View.VISIBLE else View.GONE
        }

        binding.fabAddProgram.setOnClickListener {
            showAddFriendDialog()
        }

        return binding.root
    }

    private fun updateEmptyState() {
        val noFriends = viewModel.friends.value.isNullOrEmpty()
        val noRequests = viewModel.requests.value.isNullOrEmpty()
        binding.textNoPrograms.visibility = if (noFriends && noRequests) View.VISIBLE else View.GONE
        binding.textNoPrograms.text = getString(R.string.no_friends_or_requests)
    }

    private fun showAddFriendDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(getString(R.string.add_friend))
        val input = EditText(requireContext())
        input.hint = getString(R.string.user_id_hint)
        builder.setView(input)

        builder.setPositiveButton(getString(R.string.send_request)) { _, _ ->
            val idStr = input.text.toString()
            if (idStr.isNotEmpty()) {
                val id = idStr.toIntOrNull()
                if (id != null) {
                    sendRequest(id)
                }
            }
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        builder.show()
    }

    private fun sendRequest(receiverId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.sendFriendRequest(FriendRequestInput(receiverId))
                withContext(Dispatchers.Main) {
                    val ctx = context ?: return@withContext
                    if (response.isSuccessful) {
                        Toast.makeText(ctx, getString(R.string.request_sent), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(ctx, getString(R.string.error_sending_request), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    context?.let { ctx ->
                        Toast.makeText(ctx, getString(R.string.network_error), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class FriendsAdapter(private val onClick: (Friend) -> Unit) : ListAdapter<Friend, FriendViewHolder>(FriendDiffCallback) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
            val binding = ItemFriendBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return FriendViewHolder(binding, onClick)
        }

        override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class FriendViewHolder(private val binding: ItemFriendBinding, private val onClick: (Friend) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(friend: Friend) {
            binding.textViewFriendName.text = friend.username
            binding.root.setOnClickListener { onClick(friend) }
            binding.btnViewPrograms.setOnClickListener { onClick(friend) }
        }
    }

    object FriendDiffCallback : DiffUtil.ItemCallback<Friend>() {
        override fun areItemsTheSame(oldItem: Friend, newItem: Friend): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Friend, newItem: Friend): Boolean = oldItem == newItem
    }

    class RequestsAdapter(private val onAccept: (FriendRequest) -> Unit, private val onReject: (FriendRequest) -> Unit) : ListAdapter<FriendRequest, RequestViewHolder>(RequestDiffCallback) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
            val binding = ItemFriendRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return RequestViewHolder(binding, onAccept, onReject)
        }

        override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class RequestViewHolder(private val binding: ItemFriendRequestBinding, private val onAccept: (FriendRequest) -> Unit, private val onReject: (FriendRequest) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(request: FriendRequest) {
            binding.textViewRequestName.text = binding.root.context.getString(R.string.friend_request_from, request.username)
            binding.btnAccept.setOnClickListener { onAccept(request) }
            binding.btnReject.setOnClickListener { onReject(request) }
        }
    }

    object RequestDiffCallback : DiffUtil.ItemCallback<FriendRequest>() {
        override fun areItemsTheSame(oldItem: FriendRequest, newItem: FriendRequest): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FriendRequest, newItem: FriendRequest): Boolean = oldItem == newItem
    }
}
