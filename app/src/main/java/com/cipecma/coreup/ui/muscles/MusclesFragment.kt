package com.cipecma.coreup.ui.muscles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentHomeBinding
import com.cipecma.coreup.databinding.ItemHomeBinding

class MusclesFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val musclesViewModel = ViewModelProvider(this)[MusclesViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.textHomeTitle.text = getString(R.string.menu_muscles)

        val adapter = MusclesAdapter()
        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }

        musclesViewModel.muscles.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class MusclesAdapter : ListAdapter<String, MusclesViewHolder>(DiffCallback) {
        
        object DiffCallback : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
            override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusclesViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return MusclesViewHolder(binding)
        }

        override fun onBindViewHolder(holder: MusclesViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class MusclesViewHolder(private val binding: ItemHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(muscle: String) {
            binding.textViewItemHome.text = muscle
            binding.imageViewItemHome.setImageResource(R.drawable.ic_camera_black_24dp)
        }
    }
}
