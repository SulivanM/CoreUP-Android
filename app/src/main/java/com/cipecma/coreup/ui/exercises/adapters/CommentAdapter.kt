package com.cipecma.coreup.ui.exercises.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemCommentBinding
import com.cipecma.coreup.network.ExerciseComment

class CommentAdapter : ListAdapter<ExerciseComment, CommentAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: ExerciseComment) {
            binding.textCommentUser.text = comment.userName ?: "Utilisateur"
            binding.textCommentContent.text = comment.content
            binding.textCommentDate.text = comment.createdAt?.substringBefore(" ") ?: ""
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ExerciseComment>() {
        override fun areItemsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem == newItem
    }
}
