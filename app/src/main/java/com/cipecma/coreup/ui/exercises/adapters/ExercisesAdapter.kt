package com.cipecma.coreup.ui.exercises.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemExerciseBinding
import com.cipecma.coreup.network.Exercise

class ExercisesAdapter(
    private val onClick: (Exercise) -> Unit,
    private val onEditClick: (Exercise) -> Unit,
    private val onDeleteClick: (Exercise) -> Unit
) : ListAdapter<Exercise, ExercisesAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemExerciseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(exercise: Exercise) {
            binding.textViewExerciseName.text = exercise.name
            
            if (exercise.description.isNullOrEmpty()) {
                binding.textViewExerciseDescription.visibility = View.GONE
            } else {
                binding.textViewExerciseDescription.visibility = View.VISIBLE
                binding.textViewExerciseDescription.text = exercise.description
            }

            val details = buildString {
                if (exercise.seriesCount > 0) append("${exercise.seriesCount} SÉRIES")
                if (exercise.reps != null) append(" X ${exercise.reps} REPS")
                if (exercise.weight != null) append(" | ${exercise.weight} KG")
                if (exercise.restTime != null) append(" | REPOS: ${exercise.restTime}S")
            }
            binding.textViewExerciseDetails.text = details

            binding.btnEditExercise.setOnClickListener { onEditClick(exercise) }
            binding.btnDeleteExercise.setOnClickListener { onDeleteClick(exercise) }
            binding.root.setOnClickListener { onClick(exercise) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Exercise>() {
        override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem == newItem
    }
}
