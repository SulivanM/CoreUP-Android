package com.cipecma.coreup.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.ActivityProgramDetailBinding
import com.cipecma.coreup.databinding.ItemExerciseBinding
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
        val programName = intent.getStringExtra("PROGRAM_NAME") ?: "DÉTAILS"

        binding.textDetailTitle.text = programName.uppercase()

        // Setup Back Button
        binding.btnBack.setOnClickListener {
            finish()
        }

        val adapter = ExerciseAdapter()
        binding.recyclerProgramExercises.adapter = adapter

        fetchProgramDetails()

        binding.fabAddExerciseToProgram.setOnClickListener {
            Toast.makeText(this, "Fonctionnalité d'ajout d'exercice à venir", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchProgramDetails() {
        binding.loadingSpinner.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val program = RetrofitClient.api.getProgram(programId)
                binding.textDetailTitle.text = program.name.uppercase()
                binding.textDetailCategory.text = (program.categoryName ?: "SANS CATÉGORIE").uppercase()
                
                program.exercises?.let {
                    (binding.recyclerProgramExercises.adapter as ExerciseAdapter).submitList(it)
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProgramDetailActivity, "Erreur lors du chargement des détails", Toast.LENGTH_SHORT).show()
            } finally {
                binding.loadingSpinner.visibility = View.GONE
            }
        }
    }

    class ExerciseAdapter : ListAdapter<Exercise, ExerciseViewHolder>(object : DiffUtil.ItemCallback<Exercise>() {
        override fun areItemsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Exercise, newItem: Exercise): Boolean = oldItem == newItem
    }) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
            val binding = ItemExerciseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ExerciseViewHolder(binding)
        }

        @SuppressLint("SetTextI18n")
        override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
            val exercise = getItem(position)
            holder.nameText.text = exercise.name.uppercase()
            holder.descriptionText.text = exercise.description ?: ""
            
            val details = if (exercise.timeSeries != null) {
                "${exercise.seriesCount} SÉRIES X ${exercise.timeSeries} | REPOS: ${exercise.restTime}S"
            } else {
                "${exercise.seriesCount} SÉRIES X ${exercise.reps} REPS | REPOS: ${exercise.restTime}S"
            }
            holder.detailText.text = details
            holder.imageView.setImageResource(R.drawable.ic_fitness)
        }
    }

    class ExerciseViewHolder(binding: ItemExerciseBinding) : RecyclerView.ViewHolder(binding.root) {
        val nameText: TextView = binding.textViewExerciseName
        val descriptionText: TextView = binding.textViewExerciseDescription
        val detailText: TextView = binding.textViewExerciseDetails
        val imageView: ImageView = binding.imageViewItemExercise
    }
}
