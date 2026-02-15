package com.farmeris.mobile.auth.oauth

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import com.farmeris.mobile.BuildConfig
import com.farmeris.mobile.R
import com.farmeris.mobile.auth.model.AuthResponseDto
import com.farmeris.mobile.auth.model.toSession
import com.farmeris.mobile.core.serialization.JsonCodec
import com.farmeris.mobile.core.session.SessionRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString

class GoogleOAuthActivity : AppCompatActivity() {
    private lateinit var oauthWebView: WebView
    private lateinit var oauthProgressBar: ProgressBar
    private lateinit var oauthStatusText: TextView
    private lateinit var oauthCancelButton: Button

    private val json = JsonCodec.json
    private var callbackHandled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_google_oauth)

        oauthWebView = findViewById(R.id.oauthWebView)
        oauthProgressBar = findViewById(R.id.oauthProgressBar)
        oauthStatusText = findViewById(R.id.oauthStatusText)
        oauthCancelButton = findViewById(R.id.oauthCancelButton)

        oauthCancelButton.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (oauthWebView.canGoBack()) {
                    oauthWebView.goBack()
                } else {
                    finish()
                }
            }
        })

        setupWebView()
        oauthWebView.loadUrl(googleLoginUrl())
    }

    override fun onDestroy() {
        oauthWebView.stopLoading()
        oauthWebView.destroy()
        super.onDestroy()
    }

    private fun setupWebView() {
        val cookies = CookieManager.getInstance()
        cookies.setAcceptCookie(true)
        cookies.setAcceptThirdPartyCookies(oauthWebView, true)

        oauthWebView.settings.javaScriptEnabled = true
        oauthWebView.settings.domStorageEnabled = true
        oauthWebView.settings.loadsImagesAutomatically = true

        oauthWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                oauthProgressBar.progress = newProgress
                oauthProgressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }
        }

        oauthWebView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                oauthStatusText.text = request?.url?.toString().orEmpty()
                return false
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                oauthStatusText.text = url

                if (url.contains("/auth/oauth2/google/callback")) {
                    tryConsumeCallbackBody(view)
                }
            }
        }
    }

    private fun tryConsumeCallbackBody(view: WebView) {
        if (callbackHandled) {
            return
        }

        callbackHandled = true

        view.evaluateJavascript("document.body ? document.body.innerText : ''") { rawJavascriptValue ->
            val bodyText = decodeJsString(rawJavascriptValue)
            val authResponse = runCatching {
                json.decodeFromString<AuthResponseDto>(bodyText)
            }.getOrNull()

            if (authResponse?.jwtToken.isNullOrBlank()) {
                finishWithError(getString(R.string.oauth_callback_payload_error))
                return@evaluateJavascript
            }

            val session = runCatching { authResponse.toSession() }.getOrElse {
                finishWithError(getString(R.string.oauth_session_mapping_error))
                return@evaluateJavascript
            }

            lifecycleScope.launch {
                sessionRepository().save(session)
                setResult(Activity.RESULT_OK)
                finish()
            }
        }
    }

    private fun sessionRepository(): SessionRepository {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            SessionRepositoryEntryPoint::class.java,
        )
        return entryPoint.sessionRepository()
    }

    private fun decodeJsString(rawJavascriptValue: String): String {
        if (rawJavascriptValue.isBlank() || rawJavascriptValue == "null") {
            return ""
        }

        return runCatching {
            json.decodeFromString<String>(rawJavascriptValue)
        }.getOrDefault("")
    }

    private fun finishWithError(message: String) {
        intent.putExtra(EXTRA_ERROR_MESSAGE, message)
        setResult(Activity.RESULT_CANCELED, intent)
        finish()
    }

    private fun googleLoginUrl(): String {
        return BuildConfig.API_BASE_URL.trimEnd('/') + "/auth/oauth2/google/login"
    }

    companion object {
        const val EXTRA_ERROR_MESSAGE = "extra_error_message"
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
private interface SessionRepositoryEntryPoint {
    fun sessionRepository(): SessionRepository
}
