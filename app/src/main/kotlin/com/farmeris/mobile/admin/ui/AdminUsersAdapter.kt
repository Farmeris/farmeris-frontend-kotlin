package com.farmeris.mobile.admin.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.R
import com.farmeris.mobile.admin.model.AdminUserListItem

class AdminUsersAdapter(
    private val onPromoteClicked: (AdminUserListItem) -> Unit,
) : ListAdapter<AdminUserListItem, AdminUsersAdapter.AdminUserViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminUserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_user, parent, false)
        return AdminUserViewHolder(view, onPromoteClicked)
    }

    override fun onBindViewHolder(holder: AdminUserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AdminUserViewHolder(
        itemView: View,
        private val onPromoteClicked: (AdminUserListItem) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.adminUserTitle)
        private val subtitleText: TextView = itemView.findViewById(R.id.adminUserSubtitle)
        private val roleText: TextView = itemView.findViewById(R.id.adminUserRole)
        private val verifiedText: TextView = itemView.findViewById(R.id.adminUserVerified)
        private val promoteButton: Button = itemView.findViewById(R.id.adminUserPromoteButton)

        private var currentItem: AdminUserListItem? = null

        init {
            promoteButton.setOnClickListener {
                currentItem?.let(onPromoteClicked)
            }
        }

        fun bind(item: AdminUserListItem) {
            currentItem = item
            titleText.text = item.title
            subtitleText.text = item.subtitle
            roleText.text = itemView.context.getString(R.string.admin_user_role_format, item.roleLabel)
            verifiedText.text = itemView.context.getString(
                R.string.admin_user_verified_format,
                item.verifiedLabel,
            )

            promoteButton.isEnabled = item.canPromoteToSeller && !item.isPromoting
            promoteButton.text = if (item.isPromoting) {
                itemView.context.getString(R.string.admin_promoting_button)
            } else {
                itemView.context.getString(R.string.admin_promote_button)
            }
        }
    }

    private object Diff : DiffUtil.ItemCallback<AdminUserListItem>() {
        override fun areItemsTheSame(oldItem: AdminUserListItem, newItem: AdminUserListItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AdminUserListItem, newItem: AdminUserListItem): Boolean {
            return oldItem == newItem
        }
    }
}
