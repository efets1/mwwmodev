package com.example.sunuvodev.ui

import androidx.lifecycle.ViewModel
import com.example.sunuvodev.model.Book
import com.example.sunuvodev.model.BookFilter
import com.example.sunuvodev.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel Katmanı: Kullanıcı olaylarını işler, repository ile verileri yönetir
 * ve güncel BookUiState durumunu StateFlow ile View'a sunar.
 */
class BookViewModel(
    private val repository: BookRepository = BookRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        loadBooks()
    }

    /**
     * Repository'den kitapları çeker ve filtrelenmiş liste ile sayaçları günceller.
     */
    private fun loadBooks() {
        val allBooks = repository.getBooks()
        updateStateWith(allBooks, _uiState.value.currentFilter)
    }

    /**
     * Yeni kitap ekler. Başlık veya Yazar boş ise ekran durumunda uyarı mesajı yayınlar.
     */
    fun addBook(title: String, author: String) {
        val trimmedTitle = title.trim()
        val trimmedAuthor = author.trim()

        if (trimmedTitle.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Kitap başlığı boş bırakılamaz!") }
            return
        }

        val authorName = trimmedAuthor.ifEmpty { "Bilinmeyen Yazar" }
        repository.addBook(trimmedTitle, authorName)
        
        // Başarılı eklemeden sonra hatayı temizle ve listeyi yenile
        _uiState.update { it.copy(errorMessage = null) }
        loadBooks()
    }

    /**
     * Kitabın okuma durumunu (Okundu / Okunacak) değiştirir.
     */
    fun toggleReadStatus(bookId: String) {
        repository.toggleReadStatus(bookId)
        loadBooks()
    }

    /**
     * Kitabı listeden siler.
     */
    fun deleteBook(bookId: String) {
        repository.deleteBook(bookId)
        loadBooks()
    }

    /**
     * Gösterim filtresini günceller (Tümü, Okunanlar, Okunacaklar).
     */
    fun setFilter(filter: BookFilter) {
        val allBooks = repository.getBooks()
        updateStateWith(allBooks, filter)
    }

    /**
     * Hata/Uyarı mesajını sıfırlar.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun updateStateWith(allBooks: List<Book>, filter: BookFilter) {
        val filtered = when (filter) {
            BookFilter.ALL -> allBooks
            BookFilter.READ -> allBooks.filter { it.isRead }
            BookFilter.UNREAD -> allBooks.filter { !it.isRead }
        }
        val readCount = allBooks.count { it.isRead }

        _uiState.update {
            it.copy(
                books = allBooks,
                filteredBooks = filtered,
                currentFilter = filter,
                totalBooksCount = allBooks.size,
                readBooksCount = readCount
            )
        }
    }
}
