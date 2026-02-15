package com.farmeris.mobile.admin.ui

import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.R
import com.farmeris.mobile.admin.model.toListItem

class AdminSectionUi(
    activity: AppCompatActivity,
) {
    val section: View = activity.findViewById(R.id.adminSection)

    private val currentRoleText: TextView = activity.findViewById(R.id.adminCurrentRoleText)
    private val accessHintText: TextView = activity.findViewById(R.id.adminAccessHintText)
    private val loadUsersButton: Button = activity.findViewById(R.id.adminLoadUsersButton)
    private val loadingBar: ProgressBar = activity.findViewById(R.id.adminLoadingBar)
    private val errorText: TextView = activity.findViewById(R.id.adminErrorText)
    private val emptyText: TextView = activity.findViewById(R.id.adminEmptyText)
    private val usersList: RecyclerView = activity.findViewById(R.id.adminUsersList)

    fun setupList() {
        usersList.layoutManager = LinearLayoutManager(usersList.context)
    }

    fun bindListAdapter(adapter: AdminUsersAdapter) {
        usersList.adapter = adapter
    }

    fun bindLoadUsers(action: () -> Unit) {
        loadUsersButton.setOnClickListener { action() }
    }

    fun render(
        state: AdminUiState,
        adapter: AdminUsersAdapter,
        currentRoleFormat: String,
    ) {
        currentRoleText.text = currentRoleFormat.format(state.currentRole.wireValue)
        accessHintText.visibility = if (state.hasAdminAccess) View.GONE else View.VISIBLE

        loadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

        errorText.text = state.errorMessage.orEmpty()
        errorText.visibility = if (state.errorMessage.isNullOrBlank()) {
            View.GONE
        } else {
            View.VISIBLE
        }

        val isBusy = state.isLoading || state.promotingUserId != null
        loadUsersButton.isEnabled = state.hasAdminAccess && !isBusy

        emptyText.visibility = if (
            !state.isLoading &&
            state.users.isEmpty() &&
            state.errorMessage.isNullOrBlank() &&
            state.hasAdminAccess
        ) {
            View.VISIBLE
        } else {
            View.GONE
        }

        adapter.submitList(
            state.users.map { user ->
                user.toListItem(isPromoting = state.promotingUserId == user.id)
            },
        )
    }
}
