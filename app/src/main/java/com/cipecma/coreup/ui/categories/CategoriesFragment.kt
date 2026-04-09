package com.cipecma.coreup.ui.categories

import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentBaseListBinding
import com.cipecma.coreup.ui.base.BaseFragment
import com.cipecma.coreup.ui.categories.adapters.CategoriesAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class CategoriesFragment : BaseFragment<FragmentBaseListBinding>(FragmentBaseListBinding::inflate) {

    private lateinit var viewModel: CategoriesViewModel
    private lateinit var adapter: CategoriesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[CategoriesViewModel::class.java]

        setupUI()
        setupObservers()
        
        viewModel.fetchCategories()
    }

    private fun setupUI() {
        binding.textHomeTitle.text = getString(R.string.menu_categories)
        binding.fabAddProgram.visibility = View.VISIBLE
        binding.fabAddProgram.setOnClickListener {
            showAddCategoryDialog()
        }
        
        adapter = CategoriesAdapter { category ->
            AlertUtils.showSuccess(requireContext(), "Catégorie : ${category.name}")
        }

        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@CategoriesFragment.adapter
        }
    }

    private fun showAddCategoryDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Nom de la catégorie"
            setPadding(64, 32, 64, 32)
        }

        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("NOUVELLE CATÉGORIE")
            .setView(input)
            .setPositiveButton("CRÉER") { _, _ ->
                val name = input.text.toString()
                if (name.isNotEmpty()) {
                    viewModel.createCategory(name)
                }
            }
            .setNegativeButton("ANNULER", null)
            .show()
    }

    private fun setupObservers() {
        viewModel.categoriesState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingSpinner.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingSpinner.visibility = View.GONE
                    adapter.submitList(resource.data)
                    binding.textNoPrograms.visibility = if (resource.data.isEmpty()) View.VISIBLE else View.GONE
                    binding.textNoPrograms.text = "Aucune catégorie disponible"
                }
                is Resource.Error -> {
                    binding.loadingSpinner.visibility = View.GONE
                    AlertUtils.showError(requireContext(), resource.message)
                }
            }
        }
    }
}
