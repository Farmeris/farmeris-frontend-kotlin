package com.farmeris.mobile.userprofile.ui

import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.farmeris.mobile.R

class UserProfileSectionUi(
    activity: AppCompatActivity,
) {
    val section: View = activity.findViewById(R.id.userProfileSection)

    private val lookupUserIdInput: EditText = activity.findViewById(R.id.userProfileLookupUserIdInput)
    private val loadByIdButton: Button = activity.findViewById(R.id.userProfileLoadByIdButton)
    private val loadMineButton: Button = activity.findViewById(R.id.userProfileLoadMineButton)
    private val loadingBar: ProgressBar = activity.findViewById(R.id.userProfileLoadingBar)
    private val errorText: TextView = activity.findViewById(R.id.userProfileErrorText)
    private val summaryText: TextView = activity.findViewById(R.id.userProfileSummaryText)
    private val nameInput: EditText = activity.findViewById(R.id.userProfileNameInput)
    private val ownerInput: EditText = activity.findViewById(R.id.userProfileOwnerInput)
    private val contactInput: EditText = activity.findViewById(R.id.userProfileContactInput)
    private val addressInput: EditText = activity.findViewById(R.id.userProfileAddressInput)
    private val businessRegistrationInput: EditText = activity.findViewById(R.id.userProfileBusinessRegistrationInput)
    private val taxIdInput: EditText = activity.findViewById(R.id.userProfileTaxIdInput)
    private val vatNumberInput: EditText = activity.findViewById(R.id.userProfileVatNumberInput)
    private val legalAddressInput: EditText = activity.findViewById(R.id.userProfileLegalAddressInput)
    private val saveButton: Button = activity.findViewById(R.id.userProfileSaveButton)
    private val updateButton: Button = activity.findViewById(R.id.userProfileUpdateButton)
    private val deleteButton: Button = activity.findViewById(R.id.userProfileDeleteButton)

    fun bindActions(
        onLoadById: (lookupUserId: String) -> Unit,
        onLoadMine: () -> Unit,
        onSave: () -> Unit,
        onUpdate: () -> Unit,
        onDelete: () -> Unit,
    ) {
        loadByIdButton.setOnClickListener { onLoadById(lookupUserIdInput.text.toString()) }
        loadMineButton.setOnClickListener { onLoadMine() }
        saveButton.setOnClickListener { onSave() }
        updateButton.setOnClickListener { onUpdate() }
        deleteButton.setOnClickListener { onDelete() }
    }

    fun render(
        state: UserProfileUiState,
        summaryEmptyText: String,
    ) {
        lookupUserIdInput.setTextIfChanged(state.lookupUserIdInput)
        nameInput.setTextIfChanged(state.nameInput)
        ownerInput.setTextIfChanged(state.ownerInput)
        contactInput.setTextIfChanged(state.contactInput)
        addressInput.setTextIfChanged(state.addressInput)
        businessRegistrationInput.setTextIfChanged(state.businessRegistrationNumberInput)
        taxIdInput.setTextIfChanged(state.taxIdInput)
        vatNumberInput.setTextIfChanged(state.vatNumberInput)
        legalAddressInput.setTextIfChanged(state.legalAddressInput)

        loadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

        errorText.text = state.errorMessage.orEmpty()
        errorText.visibility = if (state.errorMessage.isNullOrBlank()) {
            View.GONE
        } else {
            View.VISIBLE
        }

        summaryText.text = state.loadedProfile?.summary() ?: summaryEmptyText

        val canMutateMine = state.hasSession && !state.isLoading
        loadByIdButton.isEnabled = !state.isLoading
        loadMineButton.isEnabled = canMutateMine
        saveButton.isEnabled = canMutateMine
        updateButton.isEnabled = canMutateMine
        deleteButton.isEnabled = canMutateMine
    }

    fun currentFormValues(): UserProfileFormValues {
        return UserProfileFormValues(
            name = nameInput.text.toString(),
            owner = ownerInput.text.toString(),
            contact = contactInput.text.toString(),
            address = addressInput.text.toString(),
            businessRegistrationNumber = businessRegistrationInput.text.toString(),
            taxId = taxIdInput.text.toString(),
            vatNumber = vatNumberInput.text.toString(),
            legalAddress = legalAddressInput.text.toString(),
        )
    }

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }
}

data class UserProfileFormValues(
    val name: String,
    val owner: String,
    val contact: String,
    val address: String,
    val businessRegistrationNumber: String,
    val taxId: String,
    val vatNumber: String,
    val legalAddress: String,
)
