package com.cipecma.coreup.ui.exercises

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

class ExercisesFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val exercisesViewModel = ViewModelProvider(this).get(ExercisesViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.textHomeTitle.text = getString(R.string.menu_exercices)

        val adapter = ExercisesAdapter()
        binding.recyclerviewHome.layoutManager = LinearLayoutManager(context)
        binding.recyclerviewHome.adapter = adapter

        exercisesViewModel.exercises.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class ExercisesAdapter :
        ListAdapter<String, ExercisesViewHolder>(object : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(oldItem: String, newItem: String): Boolean =
                oldItem == newItem

            override fun areContentsTheSame(oldItem: String, newItem: String): Boolean =
                oldItem == newItem
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExercisesViewHolder {
            val binding = ItemHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ExercisesViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ExercisesViewHolder, position: Int) {
            holder.textView.text = getItem(position)
            holder.imageView.setImageResource(R.drawable.ic_camera_black_24dp)
        }
    }

    class ExercisesViewHolder(binding: ItemHomeBinding) : RecyclerView.ViewHolder(binding.root) {
        val textView: TextView = binding.textViewItemHome
        val imageView: ImageView = binding.imageViewItemHome
    }
}
