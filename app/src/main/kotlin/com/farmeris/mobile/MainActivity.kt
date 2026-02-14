package com.farmeris.mobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.auth.oauth.GoogleOAuthActivity
import com.farmeris.mobile.auth.ui.AuthMode
import com.farmeris.mobile.auth.ui.AuthUiEvent
import com.farmeris.mobile.auth.ui.AuthViewModel
import com.farmeris.mobile.navigation.MainDestination
import com.farmeris.mobile.navigation.MainMenuViewModel
import com.farmeris.mobile.products.ui.ProductsAdapter
import com.farmeris.mobile.products.ui.ProductsUiEvent
import com.farmeris.mobile.products.ui.ProductsViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val productsViewModel: ProductsViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val mainMenuViewModel: MainMenuViewModel by viewModels()

    private lateinit var menuAuthButton: Button
    private lateinit var menuProductsButton: Button
    private lateinit var authSection: View
    private lateinit var productsSection: View

    private lateinit var authModeContainer: View
    private lateinit var authModeLoginButton: Button
    private lateinit var authModeRegisterButton: Button
    private lateinit var authGuestContainer: View
    private lateinit var authAuthenticatedContainer: View
    private lateinit var authLoginFieldsContainer: View
    private lateinit var authRegisterFieldsContainer: View

    private lateinit var authLoginInput: EditText
    private lateinit var authLoginPasswordInput: EditText
    private lateinit var authRegisterUsernameInput: EditText
    private lateinit var authRegisterEmailInput: EditText
    private lateinit var authRegisterPasswordInput: EditText
    private lateinit var authRegisterPasswordConfirmationInput: EditText

    private lateinit var authLoginButton: Button
    private lateinit var authRegisterButton: Button
    private lateinit var authGoogleOauthButton: Button
    private lateinit var authLogoutButton: Button
    private lateinit var authRefreshCsrfButton: Button

    private lateinit var authLoadingBar: ProgressBar
    private lateinit var authErrorText: TextView
    private lateinit var authSessionText: TextView

    private lateinit var sellerIdInput: EditText
    private lateinit var loadProductsButton: Button
    private lateinit var productsLoadingBar: ProgressBar
    private lateinit var productsErrorText: TextView
    private lateinit var productsList: RecyclerView

    private val productsAdapter = ProductsAdapter { product ->
        productsViewModel.openProductDetail(product.id)
    }

    private val googleOauthLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val errorMessage = result.data?.getStringExtra(GoogleOAuthActivity.EXTRA_ERROR_MESSAGE)

        when {
            result.resultCode == RESULT_OK -> {
                showNotice(getString(R.string.auth_oauth_success))
            }
            !errorMessage.isNullOrBlank() -> {
                showNotice(errorMessage)
            }
            result.resultCode == RESULT_CANCELED -> {
                showNotice(getString(R.string.auth_oauth_cancelled))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupList()
        bindActions()
        collectMainMenuState()
        collectAuthUiState()
        collectAuthEvents()
        collectProductsUiState()
        collectProductsEvents()
    }

    private fun setupViews() {
        menuAuthButton = findViewById(R.id.menuAuthButton)
        menuProductsButton = findViewById(R.id.menuProductsButton)
        authSection = findViewById(R.id.authSection)
        productsSection = findViewById(R.id.productsSection)

        authModeContainer = findViewById(R.id.authModeContainer)
        authModeLoginButton = findViewById(R.id.authModeLoginButton)
        authModeRegisterButton = findViewById(R.id.authModeRegisterButton)
        authGuestContainer = findViewById(R.id.authGuestContainer)
        authAuthenticatedContainer = findViewById(R.id.authAuthenticatedContainer)
        authLoginFieldsContainer = findViewById(R.id.authLoginFieldsContainer)
        authRegisterFieldsContainer = findViewById(R.id.authRegisterFieldsContainer)

        authLoginInput = findViewById(R.id.authLoginInput)
        authLoginPasswordInput = findViewById(R.id.authLoginPasswordInput)
        authRegisterUsernameInput = findViewById(R.id.authRegisterUsernameInput)
        authRegisterEmailInput = findViewById(R.id.authRegisterEmailInput)
        authRegisterPasswordInput = findViewById(R.id.authRegisterPasswordInput)
        authRegisterPasswordConfirmationInput = findViewById(R.id.authRegisterPasswordConfirmationInput)

        authLoginButton = findViewById(R.id.authLoginButton)
        authRegisterButton = findViewById(R.id.authRegisterButton)
        authGoogleOauthButton = findViewById(R.id.authGoogleOauthButton)
        authLogoutButton = findViewById(R.id.authLogoutButton)
        authRefreshCsrfButton = findViewById(R.id.authRefreshCsrfButton)

        authLoadingBar = findViewById(R.id.authLoadingBar)
        authErrorText = findViewById(R.id.authErrorText)
        authSessionText = findViewById(R.id.authSessionText)

        sellerIdInput = findViewById(R.id.sellerIdInput)
        loadProductsButton = findViewById(R.id.loadProductsButton)
        productsLoadingBar = findViewById(R.id.productsLoadingBar)
        productsErrorText = findViewById(R.id.productsErrorText)
        productsList = findViewById(R.id.productsList)
    }

    private fun setupList() {
        productsList.layoutManager = LinearLayoutManager(this)
        productsList.adapter = productsAdapter
    }

    private fun bindActions() {
        menuAuthButton.setOnClickListener { mainMenuViewModel.openAuth() }
        menuProductsButton.setOnClickListener { mainMenuViewModel.openProducts() }

        authModeLoginButton.setOnClickListener { authViewModel.switchToLoginMode() }
        authModeRegisterButton.setOnClickListener { authViewModel.switchToRegisterMode() }
        authGoogleOauthButton.setOnClickListener { authViewModel.startGoogleOAuth() }

        authLoginButton.setOnClickListener {
            authViewModel.onLoginInputChanged(authLoginInput.text.toString())
            authViewModel.onLoginPasswordInputChanged(authLoginPasswordInput.text.toString())
            authViewModel.login()
        }

        authRegisterButton.setOnClickListener {
            authViewModel.onRegisterUsernameChanged(authRegisterUsernameInput.text.toString())
            authViewModel.onRegisterEmailChanged(authRegisterEmailInput.text.toString())
            authViewModel.onRegisterPasswordChanged(authRegisterPasswordInput.text.toString())
            authViewModel.onRegisterPasswordConfirmationChanged(
                authRegisterPasswordConfirmationInput.text.toString(),
            )
            authViewModel.register()
        }

        authRefreshCsrfButton.setOnClickListener {
            authViewModel.refreshCsrfToken()
        }

        authLogoutButton.setOnClickListener {
            authViewModel.logout()
        }

        loadProductsButton.setOnClickListener {
            productsViewModel.onSellerIdChanged(sellerIdInput.text.toString())
            productsViewModel.loadProducts()
        }
    }

    private fun collectMainMenuState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mainMenuViewModel.destination.collect { destination ->
                    renderDestination(destination)
                }
            }
        }
    }

    private fun collectAuthUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    authLoginInput.setTextIfChanged(state.loginInput)
                    authLoginPasswordInput.setTextIfChanged(state.loginPasswordInput)
                    authRegisterUsernameInput.setTextIfChanged(state.registerUsernameInput)
                    authRegisterEmailInput.setTextIfChanged(state.registerEmailInput)
                    authRegisterPasswordInput.setTextIfChanged(state.registerPasswordInput)
                    authRegisterPasswordConfirmationInput
                        .setTextIfChanged(state.registerPasswordConfirmationInput)

                    authLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    authErrorText.text = state.errorMessage.orEmpty()
                    authErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    val isAuthenticated = state.session != null
                    authGuestContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE
                    authAuthenticatedContainer.visibility = if (isAuthenticated) View.VISIBLE else View.GONE
                    authModeContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE

                    authSessionText.text = state.session?.toSummary()
                        ?: getString(R.string.auth_session_none)

                    val isLoginMode = state.mode == AuthMode.LOGIN
                    authLoginFieldsContainer.visibility = if (isLoginMode) View.VISIBLE else View.GONE
                    authRegisterFieldsContainer.visibility = if (isLoginMode) View.GONE else View.VISIBLE
                    authLoginButton.visibility = if (isLoginMode) View.VISIBLE else View.GONE
                    authRegisterButton.visibility = if (isLoginMode) View.GONE else View.VISIBLE
                    authModeLoginButton.isEnabled = !isLoginMode
                    authModeRegisterButton.isEnabled = isLoginMode
                }
            }
        }
    }

    private fun collectAuthEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.events.collect { event ->
                    when (event) {
                        AuthUiEvent.OpenGoogleOAuth -> {
                            openGoogleOAuthScreen()
                        }

                        is AuthUiEvent.ShowMessage -> {
                            showNotice(event.message)
                        }
                    }
                }
            }
        }
    }

    private fun collectProductsUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                productsViewModel.uiState.collect { state ->
                    sellerIdInput.setTextIfChanged(state.sellerIdInput)
                    productsLoadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

                    productsErrorText.text = state.errorMessage.orEmpty()
                    productsErrorText.visibility = if (state.errorMessage.isNullOrBlank()) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }

                    productsAdapter.submitList(state.products)
                }
            }
        }
    }

    private fun collectProductsEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                productsViewModel.events.collect { event ->
                    when (event) {
                        is ProductsUiEvent.ShowMessage -> {
                            showNotice(event.message)
                        }

                        is ProductsUiEvent.ShowProductDetail -> {
                            AlertDialog.Builder(this@MainActivity)
                                .setTitle(event.title)
                                .setMessage(event.body)
                                .setPositiveButton(android.R.string.ok, null)
                                .show()
                        }
                    }
                }
            }
        }
    }

    private fun renderDestination(destination: MainDestination) {
        when (destination) {
            MainDestination.AUTH -> {
                authSection.visibility = View.VISIBLE
                productsSection.visibility = View.GONE
                menuAuthButton.isEnabled = false
                menuProductsButton.isEnabled = true
            }

            MainDestination.PRODUCTS -> {
                authSection.visibility = View.GONE
                productsSection.visibility = View.VISIBLE
                menuAuthButton.isEnabled = true
                menuProductsButton.isEnabled = false
            }
        }
    }

    private fun openGoogleOAuthScreen() {
        val intent = Intent(this, GoogleOAuthActivity::class.java)
        googleOauthLauncher.launch(intent)
    }

    private fun showNotice(message: String) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.notice_title))
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }
}
