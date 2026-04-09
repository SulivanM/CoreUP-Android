package com.cipecma.coreup.ui.friends

import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.cipecma.coreup.R
import com.cipecma.coreup.databinding.FragmentBaseListBinding
import com.cipecma.coreup.ui.base.BaseFragment
import com.cipecma.coreup.ui.friends.adapters.FriendsAdapter
import com.cipecma.coreup.ui.friends.adapters.RequestsAdapter
import com.cipecma.coreup.ui.friends.adapters.SentRequestsAdapter
import com.cipecma.coreup.ui.friends.adapters.UserSearchAdapter
import com.cipecma.coreup.util.AlertUtils
import com.cipecma.coreup.util.Resource

class FriendsFragment : BaseFragment<FragmentBaseListBinding>(FragmentBaseListBinding::inflate) {

    private lateinit var viewModel: FriendsViewModel
    private lateinit var friendsAdapter: FriendsAdapter
    private lateinit var requestsAdapter: RequestsAdapter
    private lateinit var sentRequestsAdapter: SentRequestsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[FriendsViewModel::class.java]

        setupUI()
        setupObservers()
        
        viewModel.fetchFriendsData()
    }

    private fun setupUI() {
        binding.textHomeTitle.text = getString(R.string.menu_amis)
        
        friendsAdapter = FriendsAdapter(
            onViewPrograms = { },
            onDelete = { friend ->
                AlertUtils.showConfirmation(requireContext(), "Supprimer", "Supprimer ${friend.username} ?") {
                    viewModel.deleteFriend(friend.id)
                }
            }
        )

        requestsAdapter = RequestsAdapter(
            onAccept = { request -> viewModel.acceptRequest(request.id) },
            onReject = { request -> viewModel.rejectRequest(request.id) }
        )

        sentRequestsAdapter = SentRequestsAdapter { request ->
            AlertUtils.showConfirmation(requireContext(), "Annuler", "Annuler la demande envoyée à ${request.username} ?") {
                viewModel.cancelRequest(request.id)
            }
        }

        binding.recyclerviewHome.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ConcatAdapter(requestsAdapter, sentRequestsAdapter, friendsAdapter)
        }

        binding.fabAddProgram.setImageResource(android.R.drawable.ic_menu_add)
        binding.fabAddProgram.setOnClickListener {
            showSearchDialog()
        }
    }

    private fun showSearchDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_user_search, null)
        val editSearch = dialogView.findViewById<android.widget.EditText>(R.id.edit_search_user)
        val recycler = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recycler_search_results)

        val searchAdapter = UserSearchAdapter { user ->
            viewModel.sendFriendRequest(user.id ?: -1)
        }

        recycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }

        viewModel.searchState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                searchAdapter.submitList(resource.data)
            }
        }

        editSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                if (query.length >= 2) viewModel.searchUsers(query)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        AlertUtils.showCustomDialog(requireContext(), dialogView, "Rechercher un ami", null, "FERMER")
    }

    private fun setupObservers() {
        viewModel.friendsState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.loadingSpinner.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.loadingSpinner.visibility = View.GONE
                    requestsAdapter.submitList(resource.data.second)
                    sentRequestsAdapter.submitList(resource.data.third)
                    friendsAdapter.submitList(resource.data.first)
                    binding.textNoPrograms.visibility = if (resource.data.first.isEmpty() && resource.data.second.isEmpty() && resource.data.third.isEmpty()) View.VISIBLE else View.GONE
                    binding.textNoPrograms.text = "Aucun ami ou demande"
                }
                is Resource.Error -> {
                    binding.loadingSpinner.visibility = View.GONE
                    AlertUtils.showError(requireContext(), resource.message)
                }
            }
        }

        viewModel.actionState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                AlertUtils.showSuccess(requireContext(), "Opération réussie")
                viewModel.clearActionState()
            } else if (resource is Resource.Error) {
                AlertUtils.showError(requireContext(), resource.message)
                viewModel.clearActionState()
            }
        }
    }
}
