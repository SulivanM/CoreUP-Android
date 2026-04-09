package com.cipecma.coreup.ui.friends.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemSentRequestBinding
import com.cipecma.coreup.network.FriendRequest

class SentRequestsAdapter(
    private val onCancel: (FriendRequest) -> Unit
) : ListAdapter<FriendRequest, SentRequestsAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSentRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemSentRequestBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(request: FriendRequest) {
            binding.textSentName.text = request.username
            binding.root.setOnClickListener { onCancel(request) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<FriendRequest>() {
        override fun areItemsTheSame(oldItem: FriendRequest, newItem: FriendRequest): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FriendRequest, newItem: FriendRequest): Boolean = oldItem == newItem
    }
}
