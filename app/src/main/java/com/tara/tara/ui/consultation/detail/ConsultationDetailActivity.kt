package com.tara.tara.ui.consultation.detail

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.data.model.Consultation
import com.tara.tara.databinding.ActivityConsultationDetailBinding
import com.tara.tara.viewmodel.consultation.ConsultationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class ConsultationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsultationDetailBinding
    private val viewModel: ConsultationViewModel by viewModels()
    private lateinit var messageAdapter: ConsultationMessageAdapter

    private var consultationId: Int = -1
    private var consultationSubject: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConsultationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // bikin status bar transparan sekali untuk semua activity
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // atur warna status bar
        window.statusBarColor = getColor(R.color.primary)

        // atur warna teks/icon status bar → true = icon gelap (hitam), false = icon terang (putih)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = true

        // otomatis kasih padding top di root view sesuai status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(
                view.paddingLeft,
                statusBarInsets.top,
                view.paddingRight,
                view.paddingBottom
            )
            insets
        }

        // khusus input bar → naik saat keyboard muncul
        ViewCompat.setOnApplyWindowInsetsListener(binding.layoutMessageInput) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val bottom = maxOf(imeInsets.bottom, navInsets.bottom)

            view.setPadding(
                view.paddingLeft,
                view.paddingTop,
                view.paddingRight,
                bottom
            )
            insets
        }

        getIntentData()
        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        if (consultationId != -1) {
            viewModel.loadConsultationDetail(consultationId)
        }

        startPollingConsultationDetail()
    }

    private fun startPollingConsultationDetail() {
        lifecycleScope.launch {
            while (true) {
                if (consultationId != -1) {
                    viewModel.loadConsultationDetail(consultationId)
                }
                kotlinx.coroutines.delay(5000) // refresh tiap 5 detik
            }
        }
    }

    private fun getIntentData() {
        consultationId = intent.getIntExtra("consultation_id", -1)
        consultationSubject = intent.getStringExtra("consultation_subject") ?: "Konsultasi"
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = consultationSubject
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        messageAdapter = ConsultationMessageAdapter()

        binding.recyclerViewMessages.apply {
            layoutManager = LinearLayoutManager(this@ConsultationDetailActivity).apply {
                stackFromEnd = true // penting untuk chat, mulai dari bawah
            }
            adapter = messageAdapter
        }
    }

    private fun setupClickListeners() {
        binding.buttonSend.setOnClickListener {
            sendMessage()
        }

        binding.editTextMessage.setOnEditorActionListener { _, _, _ ->
            sendMessage()
            true
        }

        // scroll otomatis ke bawah kalau EditText fokus
        binding.editTextMessage.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.recyclerViewMessages.postDelayed({
                    if (messageAdapter.itemCount > 0) {
                        binding.recyclerViewMessages.scrollToPosition(messageAdapter.itemCount - 1)
                    }
                }, 300)
            }
        }
    }

    private fun sendMessage() {
        val message = binding.editTextMessage.text.toString().trim()

        if (message.isEmpty()) {
            Toast.makeText(this, "Pesan tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (consultationId != -1) {
            viewModel.replyToConsultation(consultationId, message)
            binding.editTextMessage.text?.clear()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.consultationDetail.collect { consultation ->
                consultation?.let {
                    updateUI(it)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                binding.buttonSend.isEnabled = !isLoading
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(this@ConsultationDetailActivity, it, Toast.LENGTH_LONG).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.messageAdded.collect { added ->
                if (added) {
                    viewModel.loadConsultationDetail(consultationId)

                    // Scroll ke bawah setelah pesan baru
                    binding.recyclerViewMessages.scrollToPosition(
                        messageAdapter.itemCount - 1
                    )
                }
            }
        }
    }

    private fun updateUI(consultation: Consultation) {
        binding.textViewStatus.text = consultation.status.uppercase()
        when (consultation.status.lowercase()) {
            "open" -> {
                binding.textViewStatus.setTextColor(getColor(R.color.primary))
                binding.layoutMessageInput.visibility = android.view.View.VISIBLE
            }
            "closed" -> {
                binding.textViewStatus.setTextColor(getColor(R.color.error))
                binding.layoutMessageInput.visibility = android.view.View.GONE
            }
        }

        consultation.messages?.let { messages ->
            messageAdapter.submitList(messages)

            if (messages.isNotEmpty()) {
                binding.recyclerViewMessages.scrollToPosition(messages.size - 1)
            }

            if (messages.isEmpty()) {
                binding.textViewEmpty.visibility = android.view.View.VISIBLE
                binding.recyclerViewMessages.visibility = android.view.View.GONE
            } else {
                binding.textViewEmpty.visibility = android.view.View.GONE
                binding.recyclerViewMessages.visibility = android.view.View.VISIBLE
            }
        }
    }
}
