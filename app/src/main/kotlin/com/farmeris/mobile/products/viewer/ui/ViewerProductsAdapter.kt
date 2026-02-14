package com.farmeris.mobile.products.viewer.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.farmeris.mobile.R
import com.farmeris.mobile.products.model.ProductListItem

class ViewerProductsAdapter(
    private val onProductClicked: (ProductListItem) -> Unit,
) : ListAdapter<ProductListItem, ViewerProductsAdapter.ProductViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view, onProductClicked)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        itemView: View,
        private val onProductClicked: (ProductListItem) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.productTitle)
        private val seller: TextView = itemView.findViewById(R.id.productSeller)
        private val subtitle: TextView = itemView.findViewById(R.id.productSubtitle)
        private val price: TextView = itemView.findViewById(R.id.productPrice)
        private val tags: TextView = itemView.findViewById(R.id.productTags)
        private val image: ImageView = itemView.findViewById(R.id.productImage)

        private var currentItem: ProductListItem? = null

        init {
            itemView.setOnClickListener {
                currentItem?.let(onProductClicked)
            }
        }

        fun bind(item: ProductListItem) {
            currentItem = item
            title.text = item.title
            seller.text = itemView.context.getString(R.string.product_card_seller_format, item.sellerId)
            subtitle.text = item.subtitle
            price.text = item.priceLabel
            tags.text = item.tagsLabel

            image.load(item.cardImageUrl) {
                crossfade(true)
                placeholder(android.R.color.darker_gray)
                error(android.R.color.darker_gray)
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<ProductListItem>() {
        override fun areItemsTheSame(oldItem: ProductListItem, newItem: ProductListItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: ProductListItem,
            newItem: ProductListItem,
        ): Boolean {
            return oldItem == newItem
        }
    }
}
