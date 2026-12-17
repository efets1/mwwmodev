package com.example.sunuvodev.ui

import com.example.sunuvodev.model.Book
import com.example.sunuvodev.model.BookFilter

/**
 * Ekran durumunu (UI State) temsil eden immutable veri sınıfı.
 * StateFlow ile yayınlanır ve View tarafında gözlemlenir.
 */
data class BookUiState(
    val books: List<Book> = emptyList(),
    val filteredBooks: List<Book> = emptyList(),
    val currentFilter: BookFilter = BookFilter.ALL,
    val totalBooksCount: Int = 0,
    val readBooksCount: Int = 0,
    val errorMessage: String? = null
)
