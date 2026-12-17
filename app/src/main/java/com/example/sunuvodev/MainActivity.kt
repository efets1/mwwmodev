package com.example.sunuvodev

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sunuvodev.databinding.ActivityMainBinding
import com.example.sunuvodev.model.BookFilter
import com.example.sunuvodev.ui.BookAdapter
import com.example.sunuvodev.ui.BookViewModel
import kotlinx.coroutines.launch

/**
 * View Katmanı: UI bileşenlerini başlatır, kullanıcı etkileşimlerini ViewModel'e iletir
 * ve ViewModel tarafından yayınlanan StateFlow durumunu (BookUiState) gözlemler.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: BookViewModel by viewModels()
    private lateinit var bookAdapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupRecyclerView() {
        bookAdapter = BookAdapter(
            onToggleReadStatus = { book ->
                viewModel.toggleReadStatus(book.id)
            },
            onDelete = { book ->
                viewModel.deleteBook(book.id)
            },
        )
        binding.rvBooks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = bookAdapter
        }
    }

    private fun setupListeners() {
        // Kitap Ekle Butonu
        binding.btnAddBook.setOnClickListener {
            val title = binding.etBookTitle.text?.toString().orEmpty()
            val author = binding.etBookAuthor.text?.toString().orEmpty()

            viewModel.addBook(title, author)
        }

        // Başlık yazıldığında hata uyarısını kaldır
        binding.etBookTitle.doOnTextChanged { _, _, _, _ ->
            if (binding.tilBookTitle.error != null) {
                binding.tilBookTitle.error = null
                viewModel.clearError()
            }
        }

        // Filtre Düğmeleri Grubu
        binding.toggleGroupFilter.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val filter = when (checkedId) {
                    R.id.btnFilterRead -> BookFilter.READ
                    R.id.btnFilterUnread -> BookFilter.UNREAD
                    else -> BookFilter.ALL
                }
                viewModel.setFilter(filter)
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // 1. Sayaç Güncellemesi
                    binding.tvReadCounter.text = getString(
                        R.string.read_counter_format,
                        state.readBooksCount,
                        state.totalBooksCount
                    )

                    // 2. Liste Güncellemesi
                    bookAdapter.submitList(state.filteredBooks)
                    binding.tvEmptyMessage.isVisible = state.filteredBooks.isEmpty()

                    // 3. Hata / Uyarı Durumu (Boş başlık uyarısı)
                    if (state.errorMessage != null) {
                        binding.tilBookTitle.error = state.errorMessage
                        Toast.makeText(this@MainActivity, state.errorMessage, Toast.LENGTH_SHORT).show()
                    } else {
                        binding.tilBookTitle.error = null
                        // Kitap başarıyla eklendiyse metin alanlarını temizle
                        if ((binding.etBookTitle.text?.isNotBlank() == true) && (binding.tilBookTitle.error == null)) {
                            binding.etBookTitle.text?.clear()
                            binding.etBookAuthor.text?.clear()
                        }
                    }
                }
            }
        }
    }
}
