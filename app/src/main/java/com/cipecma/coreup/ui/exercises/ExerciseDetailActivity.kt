package com.cipecma.coreup.ui.exercises

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ActivityExerciseDetailBinding
import com.cipecma.coreup.databinding.ItemCommentBinding
import com.cipecma.coreup.network.ExerciseComment
import com.cipecma.coreup.network.ExerciseCommentRequest
import com.cipecma.coreup.network.RetrofitClient
import com.cipecma.coreup.util.AlertUtils
import kotlinx.coroutines.launch

class ExerciseDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExerciseDetailBinding
    private var exerciseId: Int = -1
    private lateinit var commentAdapter: CommentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExerciseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        exerciseId = intent.getIntExtra("EXERCISE_ID", -1)
        val exerciseName = intent.getStringExtra("EXERCISE_NAME") ?: "DÉTAILS"

        binding.textExerciseTitle.text = exerciseName.uppercase()
        
        binding.toolbarExercise.setNavigationOnClickListener {
            finish()
        }

        setupRecyclerView()
        fetchExerciseDetails()
        fetchComments()

        binding.btnSendComment.setOnClickListener {
            val content = binding.editComment.text.toString().trim()
            if (content.isNotEmpty()) {
                sendComment(content)
            } else {
                AlertUtils.showError(this, "Veuillez écrire un commentaire.")
            }
        }
    }

    private fun setupRecyclerView() {
        commentAdapter = CommentAdapter()
        binding.recyclerComments.layoutManager = LinearLayoutManager(this)
        binding.recyclerComments.adapter = commentAdapter
    }

    private fun fetchExerciseDetails() {
        lifecycleScope.launch {
            try {
                val exercise = RetrofitClient.api.getExercise(exerciseId)
                binding.textExerciseDescription.text = exercise.description ?: "Aucune description"
                binding.textExerciseMuscle.text = (exercise.muscleName ?: "Inconnu").uppercase()
                binding.textExerciseCategory.text = (exercise.categoryName ?: "Inconnu").uppercase()
            } catch (e: Exception) {
                AlertUtils.showError(this@ExerciseDetailActivity, "Erreur chargement détails")
            }
        }
    }

    private fun fetchComments() {
        binding.loadingComments.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val comments = RetrofitClient.api.getExerciseComments(exerciseId)
                commentAdapter.submitList(ArrayList(comments))
                
                if (comments.isEmpty()) {
                    binding.textNoComments.visibility = View.VISIBLE
                    binding.recyclerComments.visibility = View.GONE
                } else {
                    binding.textNoComments.visibility = View.GONE
                    binding.recyclerComments.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                // Ignore
            } finally {
                binding.loadingComments.visibility = View.GONE
            }
        }
    }

    private fun sendComment(content: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.addExerciseComment(exerciseId, ExerciseCommentRequest(content))
                if (response.isSuccessful) {
                    binding.editComment.text.clear()
                    AlertUtils.showSuccess(this@ExerciseDetailActivity, "Commentaire ajouté")
                    fetchComments()
                } else {
                    AlertUtils.showError(this@ExerciseDetailActivity, "Erreur lors de l'envoi")
                }
            } catch (e: Exception) {
                AlertUtils.showError(this@ExerciseDetailActivity, "Erreur réseau")
            }
        }
    }

    class CommentAdapter : ListAdapter<ExerciseComment, CommentViewHolder>(object : DiffUtil.ItemCallback<ExerciseComment>() {
        override fun areItemsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem == newItem
    }) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
            val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return CommentViewHolder(binding)
        }

        override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
            val comment = getItem(position)
            holder.userName.text = (comment.userName ?: "Utilisateur").uppercase()
            holder.content.text = comment.content
            holder.date.text = comment.createdAt?.substringBefore(" ") ?: ""
        }
    }

    class CommentViewHolder(binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        val userName = binding.textCommentUser
        val content = binding.textCommentContent
        val date = binding.textCommentDate
    }
}
