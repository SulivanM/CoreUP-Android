package com.cipecma.coreup.ui.friends.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemFriendBinding
import com.cipecma.coreup.network.Friend

class FriendsAdapter(
    private val onViewPrograms: (Friend) -> Unit,
    private val onDelete: (Friend) -> Unit
) : ListAdapter<Friend, FriendsAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFriendBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemFriendBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(friend: Friend) {
            binding.textViewFriendName.text = friend.username
            binding.btnViewPrograms.setOnClickListener { onViewPrograms(friend) }
            binding.btnDeleteFriend.setOnClickListener { onDelete(friend) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Friend>() {
        override fun areItemsTheSame(oldItem: Friend, newItem: Friend): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Friend, newItem: Friend): Boolean = oldItem == newItem
    }
}
