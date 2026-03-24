package com.cipecma.coreup.ui.home

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemHomeBinding
import com.cipecma.coreup.network.Program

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
        val root: View = binding.root

        val recyclerView = binding.recyclerviewHome
        val emptyTextView = binding.textNoPrograms
        val loadingSpinner = binding.loadingSpinner
        
        val adapter = HomeAdapter(
            onItemClick = { program -> showProgramOptions(program) }
        )
        
        recyclerView.adapter = adapter
        
        homeViewModel.programs.observe(viewLifecycleOwner) { programs ->
            if (programs.isNullOrEmpty()) {
                recyclerView.visibility = View.GONE
                emptyTextView.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyTextView.visibility = View.GONE
                adapter.submitList(programs)
            }
        }

        homeViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            loadingSpinner.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        homeViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                homeViewModel.clearError()
            }
        }

        binding.fabAddProgram.setOnClickListener {
            showAddProgramDialog()
        }

        return root
    }

    private fun showProgramOptions(program: Program) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_program_options, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val optionView = dialogView.findViewById<TextView>(R.id.option_view)
        val optionEdit = dialogView.findViewById<TextView>(R.id.option_edit)
        val optionDelete = dialogView.findViewById<TextView>(R.id.option_delete)

        titleView.text = program.name.uppercase()

        val dialog = AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setView(dialogView)
            .create()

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

        dialog.show()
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
        val categories = homeViewModel.categories.value ?: emptyList()
        val categoryNames = listOf("SÉLECTIONNER UNE CATÉGORIE") + categories.map { it.name.uppercase() }

        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_program, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val inputName = dialogView.findViewById<EditText>(R.id.edit_program_name)
        val spinner = dialogView.findViewById<Spinner>(R.id.spinner_category)

        titleView.text = "NOUVEAU PROGRAMME"
        
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, categoryNames)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        spinner.adapter = adapter

        AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setView(dialogView)
            .setPositiveButton("Créer") { _, _ ->
                val name = inputName.text.toString()
                val selectedIndex = spinner.selectedItemPosition
                val categoryId = if (selectedIndex > 0) categories[selectedIndex - 1].id else null
                
                if (name.isNotEmpty()) {
                    homeViewModel.createProgram(name, categoryId)
                } else {
                    Toast.makeText(requireContext(), "Le nom est obligatoire", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    @SuppressLint("SetTextI18n")
    private fun showUpdateProgramDialog(program: Program) {
        val categories = homeViewModel.categories.value ?: emptyList()
        val categoryNames = listOf("AUCUNE CATÉGORIE") + categories.map { it.name.uppercase() }
        
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_program, null)
        val titleView = dialogView.findViewById<TextView>(R.id.dialog_title)
        val inputName = dialogView.findViewById<EditText>(R.id.edit_program_name)
        val spinner = dialogView.findViewById<Spinner>(R.id.spinner_category)

        titleView.text = "MODIFIER LE PROGRAMME"
        inputName.setText(program.name.uppercase())
        
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, categoryNames)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        spinner.adapter = adapter
        
        val currentCatIndex = categories.indexOfFirst { it.id == program.categoryId }
        spinner.setSelection(if (currentCatIndex != -1) currentCatIndex + 1 else 0)

        AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setView(dialogView)
            .setPositiveButton("Enregistrer") { _, _ ->
                val name = inputName.text.toString()
                val selectedIndex = spinner.selectedItemPosition
                val categoryId = if (selectedIndex > 0) categories[selectedIndex - 1].id else null
                
                if (name.isNotEmpty()) {
                    homeViewModel.updateProgram(program.id, name, categoryId)
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(program: Program) {
        AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setTitle("SUPPRIMER")
            .setMessage("Voulez-vous vraiment supprimer '${program.name}' ?")
            .setPositiveButton("Supprimer") { _, _ ->
                homeViewModel.deleteProgram(program.id)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class HomeAdapter(private val onItemClick: (Program) -> Unit) :
        ListAdapter<Program, HomeViewHolder>(object : DiffUtil.ItemCallback<Program>() {
            override fun areItemsTheSame(oldItem: Program, newItem: Program): Boolean =
                oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Program, newItem: Program): Boolean =
                oldItem == newItem
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return HomeViewHolder(binding)
        }

        override fun onBindViewHolder(holder: HomeViewHolder, position: Int) {
            val program = getItem(position)
            holder.textView.text = program.name
            holder.categoryView.text = program.categoryName ?: "Sans catégorie"
            holder.imageView.setImageResource(R.drawable.ic_fitness)
            holder.itemView.setOnClickListener { onItemClick(program) }
        }
    }

    class HomeViewHolder(binding: ItemHomeBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val imageView: android.widget.ImageView = binding.imageViewItemHome
        val textView: TextView = binding.textViewItemHome
        val categoryView: TextView = binding.textViewItemHomeCategory
    }
}
