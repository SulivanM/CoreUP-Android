package com.cipecma.coreup.ui.home

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemHomeBinding
import com.cipecma.coreup.network.Program
import com.cipecma.coreup.util.AlertUtils

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var homeViewModel: HomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        val adapter = HomeAdapter(
            onItemClick = { program -> openProgramDetails(program) },
            onEditClick = { program -> showUpdateProgramDialog(program) },
            onDeleteClick = { program -> showDeleteConfirmationDialog(program) }
        )
        binding.recyclerviewHome.adapter = adapter
        
        homeViewModel.programs.observe(viewLifecycleOwner) { programs ->
            if (programs.isNullOrEmpty()) {
                binding.recyclerviewHome.visibility = View.GONE
                binding.textNoPrograms.visibility = View.VISIBLE
            } else {
                binding.recyclerviewHome.visibility = View.VISIBLE
                binding.textNoPrograms.visibility = View.GONE
                adapter.submitList(programs)
            }
        }

        homeViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        homeViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                AlertUtils.showError(requireContext(), it)
                homeViewModel.clearError()
            }
        }

        binding.fabAddProgram.setOnClickListener { showAddProgramDialog() }

        return binding.root
    }

    private fun showProgramOptions(program: Program) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_program_options, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val optionView = dialogView.findViewById<TextView>(R.id.option_view)
        val optionEdit = dialogView.findViewById<TextView>(R.id.option_edit)
        val optionDelete = dialogView.findViewById<TextView>(R.id.option_delete)

        titleView.text = program.name.uppercase()

        val dialog = AlertUtils.showCustomDialog(
            context = requireContext(),
            view = dialogView,
            title = program.name,
            positiveButtonText = null,
            negativeButtonText = null
        )

        optionView.setOnClickListener {
            dialog.dismiss()
            openProgramDetails(program)
        }
        optionEdit.setOnClickListener {
            dialog.dismiss()
            showUpdateProgramDialog(program)
        }
        optionDelete.setOnClickListener {
            dialog.dismiss()
            showDeleteConfirmationDialog(program)
        }
    }

    private fun openProgramDetails(program: Program) {
        val intent = Intent(requireContext(), ProgramDetailActivity::class.java).apply {
            putExtra("PROGRAM_ID", program.id)
            putExtra("PROGRAM_NAME", program.name)
        }
        startActivity(intent)
    }

    @SuppressLint("SetTextI18n")
    private fun showAddProgramDialog() {
        homeViewModel.fetchCategories()
        
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_program, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val inputName = dialogView.findViewById<EditText>(R.id.edit_program_name)
        val spinner = dialogView.findViewById<AutoCompleteTextView>(R.id.spinner_category)

        titleView.text = "NOUVEAU PROGRAMME"
        
        var selectedIndex = 0
        homeViewModel.categories.observe(viewLifecycleOwner) { categories ->
            if (categories.isEmpty()) return@observe
            
            val categoryNames = categories.map { it.name.uppercase() }
            val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, categoryNames)
            spinner.setAdapter(adapter)
            
            if (spinner.text.isEmpty()) {
                spinner.setText(categoryNames[0], false)
                selectedIndex = 0
            }
            
            spinner.setOnItemClickListener { _, _, position, _ ->
                selectedIndex = position
            }
        }

        AlertUtils.showCustomDialog(
            context = requireContext(),
            view = dialogView,
            title = "NOUVEAU PROGRAMME",
            positiveButtonText = "CRÉER",
            onConfirm = {
                val name = inputName.text.toString()
                val categories = homeViewModel.categories.value ?: emptyList()
                val categoryId = if (categories.isNotEmpty() && selectedIndex < categories.size) categories[selectedIndex].id else null
                
                if (name.isNotEmpty() && categoryId != null) {
                    homeViewModel.createProgram(name, categoryId)
                } else if (name.isEmpty()) {
                    AlertUtils.showError(requireContext(), "Le nom est obligatoire")
                } else {
                    AlertUtils.showError(requireContext(), "Veuillez sélectionner une catégorie")
                }
            }
        )
    }

    @SuppressLint("SetTextI18n")
    private fun showUpdateProgramDialog(program: Program) {
        homeViewModel.fetchCategories()
        
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_program, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val inputName = dialogView.findViewById<EditText>(R.id.edit_program_name)
        val spinner = dialogView.findViewById<AutoCompleteTextView>(R.id.spinner_category)

        titleView.text = "MODIFIER LE PROGRAMME"
        inputName.setText(program.name.uppercase())
        
        var selectedIndex = 0
        homeViewModel.categories.observe(viewLifecycleOwner) { categories ->
            if (categories.isEmpty()) return@observe

            val categoryNames = categories.map { it.name.uppercase() }
            val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, categoryNames)
            spinner.setAdapter(adapter)
            
            val currentCatIndex = categories.indexOfFirst { it.id == program.categoryId }
            val initialPosition = if (currentCatIndex != -1) currentCatIndex else 0
            
            if (spinner.text.isEmpty()) {
                spinner.setText(categoryNames[initialPosition], false)
                selectedIndex = initialPosition
            }

            spinner.setOnItemClickListener { _, _, position, _ ->
                selectedIndex = position
            }
        }

        AlertUtils.showCustomDialog(
            context = requireContext(),
            view = dialogView,
            title = "MODIFIER LE PROGRAMME",
            positiveButtonText = "ENREGISTRER",
            onConfirm = {
                val name = inputName.text.toString()
                val categories = homeViewModel.categories.value ?: emptyList()
                val categoryId = if (categories.isNotEmpty() && selectedIndex < categories.size) categories[selectedIndex].id else null
                
                if (name.isNotEmpty() && categoryId != null) {
                    homeViewModel.updateProgram(program.id, name, categoryId)
                }
            }
        )
    }

    private fun showDeleteConfirmationDialog(program: Program) {
        AlertUtils.showConfirmation(
            context = requireContext(),
            title = "SUPPRIMER",
            message = "Voulez-vous vraiment supprimer '${program.name}' ?",
            positiveButtonText = "SUPPRIMER",
            isDestructive = true,
            onConfirm = {
                homeViewModel.deleteProgram(program.id)
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class HomeAdapter(
        private val onItemClick: (Program) -> Unit,
        private val onEditClick: (Program) -> Unit,
        private val onDeleteClick: (Program) -> Unit
    ) : ListAdapter<Program, HomeViewHolder>(DiffCallback) {
        object DiffCallback : DiffUtil.ItemCallback<Program>() {
            override fun areItemsTheSame(oldItem: Program, newItem: Program): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Program, newItem: Program): Boolean = oldItem == newItem
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return HomeViewHolder(binding, onItemClick, onEditClick, onDeleteClick)
        }

        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class HomeViewHolder(
        private val binding: ItemHomeBinding,
        private val onItemClick: (Program) -> Unit,
        private val onEditClick: (Program) -> Unit,
        private val onDeleteClick: (Program) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(program: Program) {
            binding.apply {
                textViewItemHome.text = program.name
                textViewItemHomeCategory.text = program.categoryName ?: ""
                imageViewItemHome.setImageResource(R.drawable.ic_fitness)
                root.setOnClickListener { onItemClick(program) }
                btnEdit.setOnClickListener { onEditClick(program) }
                btnDelete.setOnClickListener { onDeleteClick(program) }
            }
        }
    }
}
