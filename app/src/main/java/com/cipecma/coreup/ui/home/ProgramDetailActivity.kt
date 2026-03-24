package com.cipecma.coreup.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.ActivityProgramDetailBinding
import com.cipecma.coreup.databinding.DialogAddExerciseToProgramBinding
import com.cipecma.coreup.databinding.ItemExerciseBinding
import com.cipecma.coreup.network.Exercise
import com.cipecma.coreup.util.AlertUtils

class ProgramDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgramDetailBinding
    private val viewModel: ProgramDetailViewModel by viewModels()
    private var programId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgramDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        programId = intent.getIntExtra("PROGRAM_ID", -1)
        val programName = intent.getStringExtra("PROGRAM_NAME") ?: "DÉTAILS"

        binding.textProgramToolbarTitle.text = programName.uppercase()
        binding.textDetailTitle.text = programName.uppercase()
        binding.toolbarProgram.setNavigationOnClickListener { finish() }

        val adapter = ExerciseAdapter()
        binding.recyclerProgramExercises.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@ProgramDetailActivity)
            this.adapter = adapter
        }

        setupObservers()

        viewModel.fetchProgramDetails(programId)

        binding.fabAddExerciseToProgram.setOnClickListener {
            showAddExerciseDialog()
        }
    }

    private fun setupObservers() {
        viewModel.program.observe(this) { program ->
            val nameUpper = program.name.uppercase()
            binding.textProgramToolbarTitle.text = nameUpper
            binding.textDetailTitle.text = nameUpper
            binding.textDetailCategory.text = (program.categoryName ?: "SANS CATÉGORIE").uppercase()
            (binding.recyclerProgramExercises.adapter as ExerciseAdapter).submitList(program.exercises ?: emptyList())
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                AlertUtils.showError(this, it)
                viewModel.clearError()
            }
        }

        viewModel.exerciseAdded.observe(this) { added ->
            if (added) {
                AlertUtils.showSuccess(this, "Exercice ajouté au programme")
                viewModel.resetExerciseAdded()
            }
        }
    }

    private fun showAddExerciseDialog() {
        val dialogBinding = DialogAddExerciseToProgramBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        viewModel.exercises.observe(this) { exercises ->
            val exerciseNames = exercises.map { it.name.uppercase() }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, exerciseNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dialogBinding.spinnerExercises.adapter = adapter
        }

        viewModel.fetchAllExercises()

        dialogBinding.btnConfirmAdd.setOnClickListener {
            val selectedPosition = dialogBinding.spinnerExercises.selectedItemPosition
            val exercises = viewModel.exercises.value
            
            if (exercises != null && selectedPosition != -1) {
                val exerciseId = exercises[selectedPosition].id
                val series = dialogBinding.editSeries.text.toString().toIntOrNull()
                val reps = dialogBinding.editReps.text.toString().toIntOrNull()
                val weight = dialogBinding.editWeight.text.toString().toDoubleOrNull()

                viewModel.addExerciseToProgram(programId, exerciseId, reps, weight, series)
                dialog.dismiss()
            } else {
                AlertUtils.showError(this, "Veuillez sélectionner un exercice")
            }
        }

        dialog.show()
    }

    class ExerciseAdapter : ListAdapter<Exercise, ExerciseViewHolder>(DiffCallback) {
        object DiffCallback : DiffUtil.ItemCallback<Exercise>() {
            override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem == newItem
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
            val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ExerciseViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class ExerciseViewHolder(private val binding: ItemExerciseBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(exercise: Exercise) {
            binding.apply {
                textViewExerciseName.text = exercise.name.uppercase()
                textViewExerciseDescription.text = exercise.description ?: ""
                
                val details = if (exercise.timeSeries != null) {
                    "${exercise.seriesCount} SÉRIES X ${exercise.timeSeries} | REPOS: ${exercise.restTime}S"
                } else {
                    "${exercise.seriesCount} SÉRIES X ${exercise.reps} REPS | REPOS: ${exercise.restTime}S"
                }
                textViewExerciseDetails.text = details
                imageViewItemExercise.setImageResource(R.drawable.ic_fitness)
            }
        }
    }
}
