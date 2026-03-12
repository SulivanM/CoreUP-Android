package com.cipecma.coreup.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ActivityProgramDetailBinding
import com.cipecma.coreup.databinding.ItemHomeBinding
import com.cipecma.coreup.network.Exercise
import com.cipecma.coreup.network.RetrofitClient
import kotlinx.coroutines.launch

class ProgramDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgramDetailBinding
    private var programId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgramDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        programId = intent.getIntExtra("PROGRAM_ID", -1)
        val programName = intent.getStringExtra("PROGRAM_NAME") ?: "Détails"

        binding.textDetailTitle.text = programName

        val adapter = ExerciseAdapter()
        binding.recyclerProgramExercises.adapter = adapter

        fetchProgramDetails()

        binding.fabAddExerciseToProgram.setOnClickListener {
            // Ici on pourrait ouvrir une liste d'exercices à ajouter
            Toast.makeText(this, "Fonctionnalité d'ajout d'exercice à venir", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchProgramDetails() {
        lifecycleScope.launch {
            try {
                val program = RetrofitClient.api.getProgram(programId)
                binding.textDetailTitle.text = program.name
                binding.textDetailCategory.text = program.categoryName ?: "Sans catégorie"
                
                // Si l'API renvoie les exercices dans l'objet program
                program.exercises?.let {
                    adapter().submitList(it)
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProgramDetailActivity, "Erreur lors du chargement des détails", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun adapter() = binding.recyclerProgramExercises.adapter as ExerciseAdapter

    class ExerciseAdapter : ListAdapter<Exercise, ExerciseViewHolder>(object : DiffUtil.ItemCallback<Exercise>() {
        override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem == newItem
    }) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ExerciseViewHolder(binding)
        }
        override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
            val exercise = getItem(position)
            holder.nameText.text = exercise.name
            holder.detailText.text = "${exercise.seriesCount} séries x ${exercise.reps} reps"
        }
    }

    class ExerciseViewHolder(binding: ItemHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        val nameText: TextView = binding.textViewItemHome
        val detailText: TextView = binding.textViewItemHomeCategory
    }
}
