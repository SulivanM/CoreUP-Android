package com.cipecma.coreup.ui.exercises

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentBaseListBinding
import android.widget.ArrayAdapter
import com.cipecma.coreup.databinding.DialogEditExerciseBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.cipecma.coreup.network.ApiResponse
import com.cipecma.coreup.network.Category
import com.cipecma.coreup.network.Exercise
import com.cipecma.coreup.ui.base.BaseFragment
import com.cipecma.coreup.ui.exercises.adapters.ExercisesAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.`Resource`

class ExercisesFragment : BaseFragment<FragmentBaseListBinding>(FragmentBaseListBinding::inflate) {

    private lateinit var viewModel: ExercisesViewModel
    private lateinit var adapter: ExercisesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[ExercisesViewModel::class.java]

        setupUI()
        setupObservers()
        
        viewModel.fetchExercises()
    }

    private fun setupUI() {
        binding.textHomeTitle.text = getString(R.string.menu_exercices)
        binding.fabAddProgram.visibility = View.VISIBLE
        binding.fabAddProgram.setOnClickListener {
            showExerciseDialog()
        }

        adapter = ExercisesAdapter(
            onClick = { exercise ->
                val intent = Intent(requireContext(), ExerciseDetailActivity::class.java).apply {
                    putExtra("EXERCISE_ID", exercise.id)
                    putExtra("EXERCISE_NAME", exercise.name)
                }
                startActivity(intent)
            },
            onEditClick = { exercise -> 
                showExerciseDialog(exercise)
            },
            onDeleteClick = { exercise ->
                AlertUtils.showConfirmation(requireContext(), getString(R.string.dialog_delete_title), getString(R.string.dialog_delete_exercise_msg, exercise.name)) {
                    viewModel.deleteExercise(exercise.id)
                }
            }
        )

        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@ExercisesFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.exercisesState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingSpinner.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingSpinner.visibility = View.GONE
                    val exercises = resource.data
                    adapter.submitList(exercises)
                    binding.textNoPrograms.apply {
                        visibility = if (exercises.isEmpty()) View.VISIBLE else View.GONE
                        text = getString(R.string.no_exercises_found)
                    }
                }
                is Resource.Error -> {
                    binding.loadingSpinner.visibility = View.GONE
                    AlertUtils.showError(requireContext(), resource.message)
                }
            }
        }

        viewModel.actionState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                AlertUtils.showSuccess(requireContext(), getString(R.string.exercise_save_success))
            } else if (resource is Resource.Error) {
                AlertUtils.showError(requireContext(), resource.message)
            }
        }
    }

    private fun showExerciseDialog(exercise: Exercise? = null) {
        viewModel.fetchMetadata()
        val dialogBinding = DialogEditExerciseBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        var selectedCategoryId: Int? = exercise?.categoryId
        var selectedMuscleId: Int? = exercise?.muscleId

        if (exercise != null) {
            dialogBinding.editExerciseName.setText(exercise.name)
            dialogBinding.editExerciseDescription.setText(exercise.description)
            dialogBinding.btnConfirmExercise.text = getString(R.string.dialog_edit_exercise_title)
        }

        viewModel.categoriesState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val categories = resource.data
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories.map { it.name })
                dialogBinding.spinnerCategory.setAdapter(adapter)
                
                exercise?.let { ex ->
                    val pos = categories.indexOfFirst { it.id == ex.categoryId }
                    if (pos >= 0) dialogBinding.spinnerCategory.setText(categories[pos].name, false)
                }

                dialogBinding.spinnerCategory.setOnItemClickListener { _, _, position, _ ->
                    selectedCategoryId = categories[position].id
                }
            }
        }

        viewModel.musclesState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val muscles = resource.data
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, muscles.map { it.name })
                dialogBinding.spinnerMuscle.setAdapter(adapter)

                exercise?.let { ex ->
                    val pos = muscles.indexOfFirst { it.id == ex.muscleId }
                    if (pos >= 0) dialogBinding.spinnerMuscle.setText(muscles[pos].name, false)
                }

                dialogBinding.spinnerMuscle.setOnItemClickListener { _, _, position, _ ->
                    selectedMuscleId = muscles[position].id
                }
            }
        }

        dialogBinding.btnConfirmExercise.setOnClickListener {
            val name = dialogBinding.editExerciseName.text.toString()
            val description = dialogBinding.editExerciseDescription.text.toString()
            val catId = selectedCategoryId
            val muscId = selectedMuscleId

            if (name.isEmpty() || catId == null || muscId == null) {
                AlertUtils.showError(requireContext(), getString(R.string.error_fill_required_fields))
                return@setOnClickListener
            }

            if (exercise == null) {
                viewModel.createExercise(name, description, catId, muscId)
            } else {
                viewModel.updateExercise(exercise.id, name, description, catId, muscId)
            }
            dialog.dismiss()
        }

        dialog.show()
    }
}
