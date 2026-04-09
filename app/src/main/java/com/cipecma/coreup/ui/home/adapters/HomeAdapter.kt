package com.cipecma.coreup.ui.home.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.databinding.ItemHomeBinding
import com.cipecma.coreup.network.Program

class HomeAdapter(
    private val onEditClick: (Program) -> Unit,
    private val onDeleteClick: (Program) -> Unit
) : ListAdapter<Program, HomeAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(program: Program) {
            binding.textViewItemHome.text = program.name
            binding.textViewItemHomeCategory.text = program.categoryName ?: "Aucune catégorie"
            binding.btnEdit.setOnClickListener { onEditClick(program) }
            binding.btnDelete.setOnClickListener { onDeleteClick(program) }
            binding.root.setOnClickListener { onEditClick(program) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Program>() {
        override fun areItemsTheSame(oldItem: Program, newItem: Program): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Program, newItem: Program): Boolean = oldItem == newItem
    }
}
