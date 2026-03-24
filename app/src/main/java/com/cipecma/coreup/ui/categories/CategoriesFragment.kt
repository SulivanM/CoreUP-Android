package com.cipecma.coreup.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemHomeBinding

class CategoriesFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val categoriesViewModel = ViewModelProvider(this)[CategoriesViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.textHomeTitle.text = getString(R.string.menu_categories)

        val adapter = CategoriesAdapter()
        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }

        categoriesViewModel.categories.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class CategoriesAdapter : ListAdapter<String, CategoriesViewHolder>(DiffCallback) {
        
        object DiffCallback : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
            override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriesViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return CategoriesViewHolder(binding)
        }

        override fun onBindViewHolder(holder: CategoriesViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class CategoriesViewHolder(private val binding: ItemHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(category: String) {
            binding.textViewItemHome.text = category
            binding.imageViewItemHome.setImageResource(R.drawable.ic_camera_black_24dp)
        }
    }
}
