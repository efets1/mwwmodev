package com.example.sunuvodev.model

import java.util.UUID

/**
 * Kitap Okuma Listesi için Model sınıfı.
 * @param id Kitabın benzersiz kimliği.
 * @param title Kitap başlığı.
 * @param author Kitap yazarı.
 * @param isRead Okunma durumu (true: Okundu, false: Okunacak).
 */
data class Book(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val author: String,
    val isRead: Boolean = false
)
