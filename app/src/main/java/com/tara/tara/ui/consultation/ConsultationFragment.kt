package com.tara.tara.ui.consultation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tara.tara.R
import com.tara.tara.data.model.Consultation
import com.tara.tara.databinding.FragmentConsultationBinding
import com.tara.tara.ui.consultation.create.ConsultationCreateActivity
import com.tara.tara.ui.consultation.detail.ConsultationDetailActivity
import com.tara.tara.viewmodel.consultation.ConsultationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ConsultationFragment : Fragment() {

    private var _binding: FragmentConsultationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConsultationViewModel by viewModels()
    private lateinit var consultationAdapter: ConsultationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConsultationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        setupToolbar()
        setupRecyclerView()
        setupSwipeToDelete()
        observeViewModel()
        setupFab()

        // Load consultations
        viewModel.loadConsultations()
    }

    private fun setupFab() {
        binding.fabAddConsultation.setOnClickListener {
            val intent = Intent(requireContext(), ConsultationCreateActivity::class.java)
            startActivity(intent)
        }
    }

//    private fun setupToolbar() {
//
//        binding.toolbar.inflateMenu(R.menu.menu_consultation)
//        binding.toolbar.setOnMenuItemClickListener { menuItem ->
//            when (menuItem.itemId) {
//                R.id.addConsutation -> {
//                    val intent = Intent(requireContext(), ConsultationCreateActivity::class.java)
//                    startActivity(intent)
//                    true
//                }
//                else -> false
//            }
//        }
//    }

    private fun setupRecyclerView() {
        consultationAdapter = ConsultationAdapter { consultation ->
            openConsultationDetail(consultation)
        }

        binding.recyclerViewConsultations.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = consultationAdapter
        }

        // Setup swipe refresh
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadConsultations()
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: androidx.recyclerview.widget.RecyclerView,
                viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder,
                target: androidx.recyclerview.widget.RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: androidx.recyclerview.widget.RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val consultation = consultationAdapter.currentList[position]

                // Show confirmation dialog
                showDeleteConfirmationDialog(consultation, position)
            }
        })

        itemTouchHelper.attachToRecyclerView(binding.recyclerViewConsultations)
    }

    private fun showDeleteConfirmationDialog(consultation: Consultation, position: Int) {

        val icon = androidx.core.content.ContextCompat.getDrawable(requireContext(), R.drawable.ic_delete)
        icon?.setTint(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary))

        val dialog = MaterialAlertDialogBuilder(requireContext(), R.style.Theme_App_Dialog_Logout)
            .setIcon(icon)
            .setTitle("Hapus Konsultasi")
            .setMessage("Apakah Anda yakin ingin menghapus konsultasi \"${consultation.subject}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                // Aksi Hapus
                viewModel.deleteConsultation(consultation.id)
            }
            .setNegativeButton("Batal") { _, _ ->
                // PENTING: Kembalikan posisi item jika batal (agar tidak stuck bekas swipe)
                consultationAdapter.notifyItemChanged(position)
            }
            .setOnCancelListener {
                // Handle jika user klik di luar dialog (cancel)
                consultationAdapter.notifyItemChanged(position)
            }
            .show()

        // 4. Ubah warna tombol "Hapus" menjadi MERAH (Destructive Action)
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            .setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.consultations.collect { consultations ->
                consultationAdapter.submitList(consultations)
                binding.swipeRefreshLayout.isRefreshing = false

                // Show empty state if no consultations
                if (consultations.isEmpty()) {
                    binding.ivConsultation.visibility = View.VISIBLE
                    binding.textViewEmpty.visibility = View.VISIBLE
                    binding.recyclerViewConsultations.visibility = View.GONE
                } else {
                    binding.ivConsultation.visibility = View.GONE
                    binding.textViewEmpty.visibility = View.GONE
                    binding.recyclerViewConsultations.visibility = View.VISIBLE
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                if (isLoading) {
                    binding.progressBar.visibility = View.VISIBLE
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.consultationDeleted.collect { deleted ->
                if (deleted) {
                    Toast.makeText(requireContext(), "Konsultasi berhasil dihapus", Toast.LENGTH_SHORT).show()
                    viewModel.resetConsultationDeleted()
                }
            }
        }
    }

    private fun openConsultationDetail(consultation: Consultation) {
        val intent = Intent(requireContext(), ConsultationDetailActivity::class.java).apply {
            putExtra("consultation_id", consultation.id)
            putExtra("consultation_subject", consultation.subject)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadConsultations()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}