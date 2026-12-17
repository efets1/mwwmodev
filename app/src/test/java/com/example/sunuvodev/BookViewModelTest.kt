package com.example.sunuvodev

import com.example.sunuvodev.model.BookFilter
import com.example.sunuvodev.repository.BookRepository
import com.example.sunuvodev.ui.BookViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class BookViewModelTest {

    private lateinit var viewModel: BookViewModel

    @Before
    fun setUp() {
        viewModel = BookViewModel(BookRepository())
    }

    @Test
    fun initialState_containsSampleBooksAndCorrectCounts() {
        val state = viewModel.uiState.value
        assertTrue(state.books.isNotEmpty())
        assertEquals(state.books.size, state.totalBooksCount)
        assertEquals(state.books.count { it.isRead }, state.readBooksCount)
        assertNull(state.errorMessage)
    }

    @Test
    fun addBook_withValidData_addsBookAndClearsError() {
        val initialCount = viewModel.uiState.value.totalBooksCount
        viewModel.addBook("Nutuk", "Mustafa Kemal Atatürk")

        val state = viewModel.uiState.value
        assertEquals(initialCount + 1, state.totalBooksCount)
        assertEquals("Nutuk", state.books.first().title)
        assertEquals("Mustafa Kemal Atatürk", state.books.first().author)
        assertFalse(state.books.first().isRead)
        assertNull(state.errorMessage)
    }

    @Test
    fun addBook_withEmptyTitle_showsErrorMessage() {
        val initialCount = viewModel.uiState.value.totalBooksCount
        viewModel.addBook("", "Yazar Adı")

        val state = viewModel.uiState.value
        assertEquals(initialCount, state.totalBooksCount)
        assertNotNull(state.errorMessage)
        assertEquals("Kitap başlığı boş bırakılamaz!", state.errorMessage)
    }

    @Test
    fun toggleReadStatus_togglesBookStateAndUpdatesReadCount() {
        val bookToToggle = viewModel.uiState.value.books.first()
        val initialReadCount = viewModel.uiState.value.readBooksCount
        val initialStatus = bookToToggle.isRead

        viewModel.toggleReadStatus(bookToToggle.id)

        val state = viewModel.uiState.value
        val updatedBook = state.books.first { it.id == bookToToggle.id }

        assertEquals(!initialStatus, updatedBook.isRead)
        val expectedReadCount = if (updatedBook.isRead) initialReadCount + 1 else initialReadCount - 1
        assertEquals(expectedReadCount, state.readBooksCount)
    }

    @Test
    fun filterBooks_updatesFilteredList() {
        // Tümü Filtresi
        viewModel.setFilter(BookFilter.ALL)
        val allState = viewModel.uiState.value
        assertEquals(allState.books.size, allState.filteredBooks.size)

        // Okunanlar Filtresi
        viewModel.setFilter(BookFilter.READ)
        val readState = viewModel.uiState.value
        assertTrue(readState.filteredBooks.all { it.isRead })

        // Okunacaklar Filtresi
        viewModel.setFilter(BookFilter.UNREAD)
        val unreadState = viewModel.uiState.value
        assertTrue(unreadState.filteredBooks.all { !it.isRead })
    }

    @Test
    fun deleteBook_removesBookFromList() {
        val bookToDelete = viewModel.uiState.value.books.first()
        val initialCount = viewModel.uiState.value.totalBooksCount

        viewModel.deleteBook(bookToDelete.id)

        val state = viewModel.uiState.value
        assertEquals(initialCount - 1, state.totalBooksCount)
        assertFalse(state.books.any { it.id == bookToDelete.id })
    }
}
