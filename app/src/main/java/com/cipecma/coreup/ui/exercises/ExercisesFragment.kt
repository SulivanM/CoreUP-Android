package com.cipecma.coreup.ui.exercises

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemExerciseBinding
import com.cipecma.coreup.network.Exercise

class ExercisesFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val exercisesViewModel = ViewModelProvider(this)[ExercisesViewModel::class.java]

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.textHomeTitle.text = getString(R.string.menu_exercices)
        val emptyTextView = binding.textNoPrograms
        emptyTextView.text = "Aucun exercice disponible x)"

        val adapter = ExercisesAdapter { exercise ->
            val intent = Intent(requireContext(), ExerciseDetailActivity::class.java).apply {
                putExtra("EXERCISE_ID", exercise.id)
                putExtra("EXERCISE_NAME", exercise.name)
            }
            startActivity(intent)
        }
        binding.recyclerviewHome.layoutManager = LinearLayoutManager(context)
        binding.recyclerviewHome.adapter = adapter

        exercisesViewModel.exercises.observe(viewLifecycleOwner) { exercises ->
            if (exercises.isNullOrEmpty()) {
                binding.recyclerviewHome.visibility = View.GONE
                emptyTextView.visibility = View.VISIBLE
            } else {
                binding.recyclerviewHome.visibility = View.VISIBLE
                emptyTextView.visibility = View.GONE
                adapter.submitList(exercises)
            }
        }

        binding.fabAddProgram.visibility = View.GONE

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class ExercisesAdapter(private val onClick: (Exercise) -> Unit) :
        ListAdapter<Exercise, ExercisesViewHolder>(object : DiffUtil.ItemCallback<Exercise>() {
            override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean =
                oldItem == newItem
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExercisesViewHolder {
            val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ExercisesViewHolder(binding, onClick)
        }

        @SuppressLint("SetTextI18n")
        override fun onBindViewHolder(holder: ExercisesViewHolder, position: Int) {
            val exercise = getItem(position)
            holder.bind(exercise)
        }
    }

    class ExercisesViewHolder(
        private val binding: ItemExerciseBinding,
        private val onClick: (Exercise) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        @SuppressLint("SetTextI18n")
        fun bind(exercise: Exercise) {
            binding.textViewExerciseName.text = exercise.name
            binding.textViewExerciseDescription.text = exercise.description ?: ""
            
            val details = if (exercise.timeSeries != null) {
                "${exercise.seriesCount} séries x ${exercise.timeSeries} | Repos: ${exercise.restTime}s"
            } else {
                "${exercise.seriesCount} séries x ${exercise.reps} reps | Repos: ${exercise.restTime}s"
            }
            binding.textViewExerciseDetails.text = details
            binding.imageViewItemExercise.setImageResource(R.drawable.ic_fitness)
            
            binding.root.setOnClickListener { onClick(exercise) }
        }
    }
}
