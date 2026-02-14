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
    private val onSetAsCardClicked: ((OwnerManagedProductImage) -> Unit)? = null,
) :
    ListAdapter<OwnerManagedProductImage, OwnerProductImagesAdapter.OwnerImageViewHolder>(Diff) {
    private var showSetAsCardAction: Boolean = true

    fun setShowSetAsCardAction(value: Boolean) {
        if (showSetAsCardAction == value) {
            return
        }
        showSetAsCardAction = value
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OwnerImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_owner_product_image, parent, false)
        return OwnerImageViewHolder(view, onDeleteClicked, onSetAsCardClicked)
    }

    override fun onBindViewHolder(holder: OwnerImageViewHolder, position: Int) {
        holder.bind(
            item = getItem(position),
            showSetAsCardAction = showSetAsCardAction,
        )
    }

    class OwnerImageViewHolder(
        itemView: View,
        private val onDeleteClicked: (OwnerManagedProductImage) -> Unit,
        private val onSetAsCardClicked: ((OwnerManagedProductImage) -> Unit)?,
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.ownerProductImage)
        private val fileNameView: TextView = itemView.findViewById(R.id.ownerProductImageFileName)
        private val deleteButton: Button = itemView.findViewById(R.id.ownerProductImageDeleteButton)
        private val setAsCardButton: Button = itemView.findViewById(R.id.ownerProductImageSetCardButton)
        private var currentItem: OwnerManagedProductImage? = null

        fun bind(item: OwnerManagedProductImage, showSetAsCardAction: Boolean) {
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

            if (onSetAsCardClicked == null || !showSetAsCardAction) {
                setAsCardButton.visibility = View.GONE
                setAsCardButton.setOnClickListener(null)
            } else {
                setAsCardButton.visibility = View.VISIBLE
                setAsCardButton.setOnClickListener {
                    currentItem?.let(onSetAsCardClicked)
                }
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
