package com.cipecma.coreup.ui.exercises

import android.os.Bundle
import android.util.Log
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
        binding.toolbarExercise.setNavigationOnClickListener { finish() }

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
        commentAdapter = CommentAdapter(
            onEditClick = { comment ->
                // TODO: Implémenter la modification du commentaire
            },
            onDeleteClick = { comment ->
                // TODO: Implémenter la suppression du commentaire
            }
        )
        binding.recyclerComments.apply {
            layoutManager = LinearLayoutManager(this@ExerciseDetailActivity)
            adapter = commentAdapter
        }
    }

    private fun fetchExerciseDetails() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getExercise(exerciseId)
                val exercise = response.data
                binding.apply {
                    textExerciseDescription.text = exercise.description ?: "Aucune description"
                    textExerciseMuscle.text = (exercise.muscleName ?: "Inconnu").uppercase()
                    textExerciseCategory.text = (exercise.categoryName ?: "Inconnu").uppercase()
                }
            } catch (e: Exception) {
                AlertUtils.showError(this@ExerciseDetailActivity, "Erreur lors du chargement des détails")
            }
        }
    }

    private fun fetchComments() {
        binding.loadingComments.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getExerciseComments(exerciseId)
                if (response.isSuccessful) {
                    val comments = response.body()?.data ?: emptyList()
                    commentAdapter.submitList(comments)
                    
                    if (comments.isEmpty()) {
                        binding.textNoComments.visibility = View.VISIBLE
                        binding.recyclerComments.visibility = View.GONE
                    } else {
                        binding.textNoComments.visibility = View.GONE
                        binding.recyclerComments.visibility = View.VISIBLE
                    }
                } else {
                    Log.e("ExerciseDetail", "API Error: ${response.code()}")
                    AlertUtils.showError(this@ExerciseDetailActivity, "Erreur serveur : ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("ExerciseDetail", "Error fetching comments", e)
                AlertUtils.showError(this@ExerciseDetailActivity, "Erreur lors du chargement des commentaires")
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

    class CommentAdapter(
        private val onEditClick: (ExerciseComment) -> Unit,
        private val onDeleteClick: (ExerciseComment) -> Unit
    ) : ListAdapter<ExerciseComment, CommentViewHolder>(DiffCallback) {
        object DiffCallback : DiffUtil.ItemCallback<ExerciseComment>() {
            override fun areItemsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: ExerciseComment, newItem: ExerciseComment): Boolean = oldItem == newItem
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
            val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return CommentViewHolder(binding, onEditClick, onDeleteClick)
        }

        override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class CommentViewHolder(
        private val binding: ItemCommentBinding,
        private val onEditClick: (ExerciseComment) -> Unit,
        private val onDeleteClick: (ExerciseComment) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: ExerciseComment) {
            binding.apply {
                textCommentUser.text = (comment.userName ?: "Utilisateur").uppercase()
                textCommentContent.text = comment.content
                textCommentDate.text = comment.createdAt?.substringBefore(" ") ?: ""
                
                // On pourrait vérifier ici si l'utilisateur est l'auteur du commentaire pour afficher les boutons
                // Pour l'instant on les laisse masqués ou on les affiche pour la démo
                // btnEditComment.visibility = View.VISIBLE
                // btnDeleteComment.visibility = View.VISIBLE
                
                btnEditComment.setOnClickListener { onEditClick(comment) }
                btnDeleteComment.setOnClickListener { onDeleteClick(comment) }
            }
        }
    }
}
