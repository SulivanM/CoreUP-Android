package com.cipecma.coreup.ui.exercises

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import com.cipecma.coreup.ui.base.BaseActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.databinding.ActivityExerciseDetailBinding
import com.cipecma.coreup.ui.exercises.adapters.CommentAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class ExerciseDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityExerciseDetailBinding
    private val viewModel: ExerciseDetailViewModel by viewModels()
    private lateinit var adapter: CommentAdapter
    private var exerciseId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExerciseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        exerciseId = intent.getIntExtra("EXERCISE_ID", -1)
        if (exerciseId == -1) {
            finish()
            return
        }

        setupToolbar()
        setupUI()
        setupObservers()

        viewModel.fetchExerciseDetail(exerciseId)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.layoutToolbar.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "DÉTAILS EXERCICE"
        binding.layoutToolbar.toolbar.setNavigationIcon(com.cipecma.coreup.R.drawable.ic_back)
        binding.layoutToolbar.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupUI() {
        adapter = CommentAdapter()
        binding.recyclerComments.apply {
            layoutManager = LinearLayoutManager(this@ExerciseDetailActivity)
            this.adapter = this@ExerciseDetailActivity.adapter
        }

        binding.btnSendComment.setOnClickListener {
            val content = binding.editComment.text.toString()
            if (content.isNotEmpty()) {
                viewModel.addComment(exerciseId, content)
                binding.editComment.text.clear()
            }
        }
    }

    private fun setupObservers() {
        viewModel.exerciseState.observe(this) { resource ->
            if (resource is Resource.Success) {
                supportActionBar?.title = resource.data.name
                binding.textExerciseDescription.text = resource.data.description ?: "Pas de description"
            }
        }

        viewModel.commentsState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingComments.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingComments.visibility = View.GONE
                    adapter.submitList(resource.data)
                }
                is Resource.Error -> {
                    binding.loadingComments.visibility = View.GONE
                    AlertUtils.showError(this, resource.message)
                }
            }
        }

        viewModel.actionState.observe(this) { resource ->
            if (resource is Resource.Error) {
                AlertUtils.showError(this, resource.message)
            }
        }
    }
}
