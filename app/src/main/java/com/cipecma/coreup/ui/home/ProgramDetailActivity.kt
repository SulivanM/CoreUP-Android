package com.cipecma.coreup.ui.home

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import com.cipecma.coreup.databinding.DialogAddExerciseToProgramBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.cipecma.coreup.network.*
import com.cipecma.coreup.ui.base.BaseActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.ActivityProgramDetailBinding
import com.cipecma.coreup.ui.exercises.adapters.ProgramExercisesAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class ProgramDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityProgramDetailBinding
    private val viewModel: ProgramDetailViewModel by viewModels()
    private lateinit var adapter: ProgramExercisesAdapter
    private var programId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgramDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        programId = intent.getIntExtra("PROGRAM_ID", -1)
        if (programId == -1) {
            finish()
            return
        }

        setupToolbar()
        setupUI()
        setupObservers()

        binding.fabAddExerciseToProgram.setOnClickListener {
            showExerciseToProgramDialog()
        }

        viewModel.fetchProgramDetails(programId)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.layoutToolbar.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.menu_home)
        binding.layoutToolbar.toolbar.setNavigationIcon(R.drawable.ic_back)
        binding.layoutToolbar.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupUI() {
        adapter = ProgramExercisesAdapter(
            onClick = { },
            onEditClick = { exercise ->
                showExerciseToProgramDialog(exercise)
            },
            onDeleteClick = { exercise ->
                AlertUtils.showConfirmation(this, getString(R.string.dialog_remove_title), getString(R.string.dialog_remove_exercise_msg)) {
                    viewModel.deleteProgramExercise(programId, exercise.id)
                }
            }
        )

        binding.recyclerProgramExercises.apply {
            layoutManager = LinearLayoutManager(this@ProgramDetailActivity)
            this.adapter = this@ProgramDetailActivity.adapter
        }
    }

    private fun showExerciseToProgramDialog(exercise: ProgramExercise? = null) {
        viewModel.fetchAllExercises()
        
        val dialogBinding = DialogAddExerciseToProgramBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setTitle(if (exercise == null) getString(R.string.dialog_add_exercise_title) else getString(R.string.dialog_edit_exercise_title))
            .create()

        var selectedExerciseId: Int? = exercise?.exerciseId

        if (exercise != null) {
            dialogBinding.spinnerExercises.visibility = View.GONE
            dialogBinding.textExerciseNamePlaceholder.visibility = View.VISIBLE
            dialogBinding.textExerciseNamePlaceholder.text = exercise.exerciseName
            dialogBinding.editSeries.setText(exercise.seriesCount?.toString())
            dialogBinding.editReps.setText(exercise.reps?.toString())
            dialogBinding.editWeight.setText(exercise.weight?.toString())
            dialogBinding.btnConfirmAdd.text = getString(R.string.dialog_edit_exercise_title)
        }

        viewModel.allExercises.observe(this) { resource ->
            if (resource is Resource.Success) {
                val exercises = resource.data
                val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, exercises.map { it.name })
                dialogBinding.spinnerExercises.setAdapter(adapter)
                dialogBinding.spinnerExercises.setOnItemClickListener { _, _, position, _ ->
                    selectedExerciseId = exercises[position].id
                }
            }
        }

        dialogBinding.btnConfirmAdd.setOnClickListener {
            val exId = selectedExerciseId
            if (exId == null) {
                AlertUtils.showError(this, getString(R.string.error_select_exercise))
                return@setOnClickListener
            }

            val series = dialogBinding.editSeries.text.toString().toIntOrNull()
            val reps = dialogBinding.editReps.text.toString().toIntOrNull()
            val weight = dialogBinding.editWeight.text.toString().toDoubleOrNull()

            if (exercise == null) {
                viewModel.addExerciseToProgram(programId, exId, reps, weight, series)
            } else {
                viewModel.updateProgramExercise(programId, exercise.id, exId, reps, weight, series)
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun setupObservers() {
        viewModel.programState.observe(this) { resource ->
            if (resource is Resource.Success) {
                binding.textDetailTitle.text = resource.data.name
                binding.textDetailCategory.text = resource.data.categoryName ?: "Sans catégorie"
            }
        }

        viewModel.exercisesState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingSpinner.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingSpinner.visibility = View.GONE
                    adapter.submitList(resource.data)
                }
                is Resource.Error -> {
                    binding.loadingSpinner.visibility = View.GONE
                    AlertUtils.showError(this, resource.message)
                }
            }
        }

        viewModel.actionState.observe(this) { resource ->
            if (resource is Resource.Success) {
                AlertUtils.showSuccess(this, getString(R.string.operation_success))
            } else if (resource is Resource.Error) {
                AlertUtils.showError(this, resource.message)
            }
        }
    }
}
