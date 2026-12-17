package com.example.sunuvodev.repository

import com.example.sunuvodev.model.Book

/**
 * Model Katmanı: Kitap verilerini ve iş kurallarını yöneten Repository.
 * Veriler bellekte (in-memory list) tutulur.
 */
class BookRepository {

    private val booksList = mutableListOf(
        Book(title = "1984", author = "George Orwell", isRead = true),
        Book(title = "Suç ve Ceza", author = "Fyodor Dostoyevski", isRead = false),
        Book(title = "Simyacı", author = "Paulo Coelho", isRead = true),
        Book(title = "Küçük Prens", author = "Antoine de Saint-Exupéry", isRead = false),
    )

    fun getBooks(): List<Book> {
        return booksList.toList()
    }

    fun addBook(title: String, author: String): Book {
        val newBook = Book(title = title, author = author, isRead = false)
        booksList.add(0, newBook) // Yeni eklenen kitabı üste ekle
        return newBook
    }

    fun toggleReadStatus(id: String) {
        val index = booksList.indexOfFirst { it.id == id }
        if (index != -1) {
            val currentBook = booksList[index]
            booksList[index] = currentBook.copy(isRead = !currentBook.isRead)
        }
    }

    fun deleteBook(id: String) {
        booksList.removeAll { it.id == id }
    }
}
