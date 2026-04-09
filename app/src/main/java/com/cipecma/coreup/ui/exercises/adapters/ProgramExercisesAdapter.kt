package com.cipecma.coreup.ui.exercises.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemExerciseBinding
import com.cipecma.coreup.network.ProgramExercise

class ProgramExercisesAdapter(
    private val onClick: (ProgramExercise) -> Unit,
    private val onEditClick: (ProgramExercise) -> Unit,
    private val onDeleteClick: (ProgramExercise) -> Unit
) : ListAdapter<ProgramExercise, ProgramExercisesAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemExerciseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(exercise: ProgramExercise) {
            binding.textViewExerciseName.text = exercise.exerciseName
            
            if (exercise.description.isNullOrEmpty()) {
                binding.textViewExerciseDescription.visibility = View.GONE
            } else {
                binding.textViewExerciseDescription.visibility = View.VISIBLE
                binding.textViewExerciseDescription.text = exercise.description
            }

            val details = buildString {
                val sc = exercise.seriesCount ?: 0
                if (sc > 0) append("$sc SÉRIES")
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

    class DiffCallback : DiffUtil.ItemCallback<ProgramExercise>() {
        override fun areItemsTheSame(oldItem: ProgramExercise, newItem: ProgramExercise): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ProgramExercise, newItem: ProgramExercise): Boolean = oldItem == newItem
    }
}
