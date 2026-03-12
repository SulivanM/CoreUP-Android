package com.cipecma.coreup.ui.home

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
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
        val options = arrayOf("Voir les exercices", "Modifier le programme", "Supprimer")
        AlertDialog.Builder(requireContext())
            .setTitle(program.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openProgramDetails(program)
                    1 -> showUpdateProgramDialog(program)
                    2 -> showDeleteConfirmationDialog(program)
                }
            }
            .show()
    }

    private fun openProgramDetails(program: Program) {
        val intent = Intent(requireContext(), ProgramDetailActivity::class.java).apply {
            putExtra("PROGRAM_ID", program.id)
            putExtra("PROGRAM_NAME", program.name)
        }
        startActivity(intent)
    }

    private fun showAddProgramDialog() {
        val categories = homeViewModel.categories.value ?: emptyList()
        val categoryNames = listOf("Sélectionner une catégorie") + categories.map { it.name }

        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Nouveau Programme")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(60, 40, 60, 20)

        val inputName = EditText(context)
        inputName.hint = "Nom du programme"
        layout.addView(inputName)

        val spinner = Spinner(context)
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categoryNames)
        spinner.adapter = adapter
        layout.addView(spinner)

        builder.setView(layout)

        builder.setPositiveButton("Créer") { _, _ ->
            val name = inputName.text.toString()
            val selectedIndex = spinner.selectedItemPosition
            val categoryId = if (selectedIndex > 0) categories[selectedIndex - 1].id else null
            
            if (name.isNotEmpty()) {
                homeViewModel.createProgram(name, categoryId)
            } else {
                Toast.makeText(context, "Le nom est obligatoire", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Annuler", null)
        builder.show()
    }

    private fun showUpdateProgramDialog(program: Program) {
        val categories = homeViewModel.categories.value ?: emptyList()
        val categoryNames = listOf("Aucune catégorie") + categories.map { it.name }
        
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Modifier le programme")

        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(60, 40, 60, 20)

        val inputName = EditText(context)
        inputName.setText(program.name)
        layout.addView(inputName)

        val spinner = Spinner(context)
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categoryNames)
        spinner.adapter = adapter
        
        val currentCatIndex = categories.indexOfFirst { it.id == program.categoryId }
        spinner.setSelection(if (currentCatIndex != -1) currentCatIndex + 1 else 0)
        
        layout.addView(spinner)

        builder.setView(layout)

        builder.setPositiveButton("Enregistrer") { _, _ ->
            val name = inputName.text.toString()
            val selectedIndex = spinner.selectedItemPosition
            val categoryId = if (selectedIndex > 0) categories[selectedIndex - 1].id else null
            
            if (name.isNotEmpty()) {
                homeViewModel.updateProgram(program.id, name, categoryId)
            }
        }
        builder.setNegativeButton("Annuler", null)
        builder.show()
    }

    private fun showDeleteConfirmationDialog(program: Program) {
        AlertDialog.Builder(requireContext())
            .setTitle("Supprimer")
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
        val imageView: ImageView = binding.imageViewItemHome
        val textView: TextView = binding.textViewItemHome
        val categoryView: TextView = binding.textViewItemHomeCategory
    }
}
