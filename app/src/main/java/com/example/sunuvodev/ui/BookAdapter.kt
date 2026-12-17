package com.example.sunuvodev.ui

import android.graphics.Paint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sunuvodev.R
import com.example.sunuvodev.databinding.ItemBookBinding
import com.example.sunuvodev.model.Book

/**
 * Kitap listesi için RecyclerView ListAdapter sınıfı.
 */
class BookAdapter(
    private val onToggleReadStatus: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
) : ListAdapter<Book, BookAdapter.BookViewHolder>(BookDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookViewHolder(
        private val binding: ItemBookBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            val context = binding.root.context
            binding.tvBookTitle.text = book.title
            binding.tvBookAuthor.text = book.author

            // Checkbox durumu
            binding.cbReadStatus.setOnCheckedChangeListener(null)
            binding.cbReadStatus.isChecked = book.isRead

            if (book.isRead) {
                // Okundu stili: Üstü çizili başlık ve yeşil Chip
                binding.tvBookTitle.paintFlags =
                    binding.tvBookTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.chipStatus.text = context.getString(R.string.status_read)
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_read)
                )
                binding.chipStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
            } else {
                // Okunacak stili: Normal başlık ve turuncu Chip
                binding.tvBookTitle.paintFlags =
                    binding.tvBookTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.chipStatus.text = context.getString(R.string.status_unread)
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_unread)
                )
                binding.chipStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
            }

            // Tıklama olayları
            binding.cbReadStatus.setOnClickListener {
                onToggleReadStatus(book)
            }

            binding.btnDelete.setOnClickListener {
                onDelete(book)
            }
        }
    }

    private class BookDiffCallback : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean {
            return oldItem == newItem
        }
    }
}
