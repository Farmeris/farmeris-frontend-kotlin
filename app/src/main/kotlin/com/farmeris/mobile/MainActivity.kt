package com.farmeris.mobile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.farmeris.mobile.products.ui.ProductsAdapter
import com.farmeris.mobile.products.ui.ProductsUiEvent
import com.farmeris.mobile.products.ui.ProductsViewModel
import kotlinx.coroutines.launch
import android.view.View

class MainActivity : AppCompatActivity() {
    private val viewModel: ProductsViewModel by viewModels()

    private lateinit var sellerIdInput: EditText
    private lateinit var loadProductsButton: Button
    private lateinit var loadingBar: ProgressBar
    private lateinit var errorText: TextView
    private lateinit var productsList: RecyclerView

    private val productsAdapter = ProductsAdapter { product ->
        viewModel.openProductDetail(product.id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupList()
        bindActions()
        collectUiState()
        collectEvents()
    }

    private fun setupViews() {
        sellerIdInput = findViewById(R.id.sellerIdInput)
        loadProductsButton = findViewById(R.id.loadProductsButton)
        loadingBar = findViewById(R.id.loadingBar)
        errorText = findViewById(R.id.errorText)
        productsList = findViewById(R.id.productsList)
    }

    private fun setupList() {
        productsList.layoutManager = LinearLayoutManager(this)
        productsList.adapter = productsAdapter
    }

    private fun bindActions() {
        loadProductsButton.setOnClickListener {
            viewModel.onSellerIdChanged(sellerIdInput.text.toString())
            viewModel.loadProducts()
        }
    }

    private fun collectUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    sellerIdInput.setTextIfChanged(state.sellerIdInput)
                    loadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    errorText.text = state.errorMessage.orEmpty()
                    errorText.visibility = if (state.errorMessage.isNullOrBlank()) View.GONE else View.VISIBLE
                    productsAdapter.submitList(state.products)
                }
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is ProductsUiEvent.ShowMessage -> {
                            AlertDialog.Builder(this@MainActivity)
                                .setTitle(getString(R.string.notice_title))
                                .setMessage(event.message)
                                .setPositiveButton(android.R.string.ok, null)
                                .show()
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

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }
}
