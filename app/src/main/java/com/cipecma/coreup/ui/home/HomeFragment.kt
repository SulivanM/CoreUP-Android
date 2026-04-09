package com.cipecma.coreup.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentBaseListBinding
import android.widget.ArrayAdapter
import com.cipecma.coreup.databinding.DialogEditProgramBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.cipecma.coreup.ui.base.BaseFragment
import com.cipecma.coreup.ui.home.adapters.HomeAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class HomeFragment : BaseFragment<FragmentBaseListBinding>(FragmentBaseListBinding::inflate) {

    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: HomeAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        setupUI()
        setupObservers()
        
        viewModel.fetchHomeData()
    }

    private fun setupUI() {
        binding.textHomeTitle.text = getString(R.string.menu_home)
        
        adapter = HomeAdapter(
            onEditClick = { program ->
                val intent = Intent(requireContext(), ProgramDetailActivity::class.java).apply {
                    putExtra("PROGRAM_ID", program.id)
                    putExtra("PROGRAM_NAME", program.name)
                }
                startActivity(intent)
            },
            onDeleteClick = { program ->
                AlertUtils.showConfirmation(requireContext(), "Supprimer", "Voulez-vous supprimer le programme ${program.name} ?") {
                    viewModel.deleteProgram(program.id)
                }
            }
        )

        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@HomeFragment.adapter
        }

        binding.fabAddProgram.setOnClickListener {
            showAddProgramDialog()
        }
    }

    private fun showAddProgramDialog() {
        val dialogBinding = DialogEditProgramBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.dialogTitle.text = "NOUVEAU PROGRAMME"

        var selectedCategoryId: Int? = null

        viewModel.homeData.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val categories = resource.data.second
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories.map { it.name })
                dialogBinding.spinnerCategory.setAdapter(adapter)
                dialogBinding.spinnerCategory.setOnItemClickListener { _, _, position, _ ->
                    selectedCategoryId = categories[position].id
                }
            }
        }

        dialogBinding.btnConfirmEdit.setOnClickListener {
            val name = dialogBinding.editProgramName.text.toString()
            if (name.isEmpty()) {
                AlertUtils.showError(requireContext(), "Veuillez saisir un nom")
                return@setOnClickListener
            }

            viewModel.createProgram(name, selectedCategoryId)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun setupObservers() {
        viewModel.homeData.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingSpinner.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingSpinner.visibility = View.GONE
                    val (programs, categories) = resource.data
                    adapter.submitList(programs)
                    binding.textNoPrograms.visibility = if (programs.isEmpty()) View.VISIBLE else View.GONE
                    binding.textNoPrograms.text = "Aucun programme trouvé"
                }
                is Resource.Error -> {
                    binding.loadingSpinner.visibility = View.GONE
                    AlertUtils.showError(requireContext(), resource.message)
                }
            }
        }
    }
}
