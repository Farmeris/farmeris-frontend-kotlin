package com.farmeris.mobile.products.owner.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.farmeris.mobile.R
import com.farmeris.mobile.products.owner.model.OwnerManagedProductImage

class OwnerProductImagesAdapter(
    private val onDeleteClicked: (OwnerManagedProductImage) -> Unit,
) :
    ListAdapter<OwnerManagedProductImage, OwnerProductImagesAdapter.OwnerImageViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OwnerImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_owner_product_image, parent, false)
        return OwnerImageViewHolder(view, onDeleteClicked)
    }

    override fun onBindViewHolder(holder: OwnerImageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OwnerImageViewHolder(
        itemView: View,
        private val onDeleteClicked: (OwnerManagedProductImage) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.ownerProductImage)
        private val fileNameView: TextView = itemView.findViewById(R.id.ownerProductImageFileName)
        private val deleteButton: Button = itemView.findViewById(R.id.ownerProductImageDeleteButton)
        private var currentItem: OwnerManagedProductImage? = null

        fun bind(item: OwnerManagedProductImage) {
            currentItem = item
            fileNameView.text = item.fileName
            imageView.load(item.url) {
                crossfade(true)
                placeholder(android.R.color.darker_gray)
                error(android.R.color.darker_gray)
            }
            deleteButton.setOnClickListener {
                currentItem?.let(onDeleteClicked)
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<OwnerManagedProductImage>() {
        override fun areItemsTheSame(
            oldItem: OwnerManagedProductImage,
            newItem: OwnerManagedProductImage,
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: OwnerManagedProductImage,
            newItem: OwnerManagedProductImage,
        ): Boolean {
            return oldItem == newItem
        }
    }
}
