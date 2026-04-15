package com.tara.tara.ui.notification

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.databinding.FragmentNotificationBinding
import com.tara.tara.viewmodel.notification.NotificationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class NotificationFragment : Fragment() {

    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotificationViewModel by viewModels()
    private lateinit var notificationAdapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupObservers()

        // Load initial data
        viewModel.loadNotifications()
    }

    private fun setupToolbar() {
        binding.toolbar.title = "Notifikasi"

        binding.toolbar.inflateMenu(R.menu.menu_notification)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_mark_all_read -> {
                    viewModel.markAllAsRead()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        notificationAdapter = NotificationAdapter { notification ->
            viewModel.deleteNotification(notification.id)
        }

        binding.recyclerViewNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadNotifications()
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.swipeRefreshLayout.isRefreshing = state.isLoading

                when {
                    state.notifications.isNotEmpty() -> {
                        binding.recyclerViewNotifications.visibility = View.VISIBLE
                        // PERBAIKAN: Tambahkan .root
                        binding.layoutEmptyState.root.visibility = View.GONE
                        notificationAdapter.submitList(state.notifications)
                    }
                    state.isLoading -> {
                        // PERBAIKAN: Tambahkan .root
                        binding.layoutEmptyState.root.visibility = View.GONE
                    }
                    else -> {
                        binding.recyclerViewNotifications.visibility = View.GONE
                        // PERBAIKAN: Tambahkan .root
                        binding.layoutEmptyState.root.visibility = View.VISIBLE
                    }
                }

                state.errorMessage?.let { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }

                state.successMessage?.let { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}