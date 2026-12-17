package com.example.mcpdemo.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.mcpdemo.MainActivity
import com.example.mcpdemo.R
import com.example.mcpdemo.databinding.ActivityLoginBinding
import com.example.mcpdemo.home.HomeActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isSubmitting = false
    private var registeredFullName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupFocusLabelHighlights()
        setupInputListeners()
        setupClickListeners()
        applyInitialExtras()
    }

    private fun setupEdgeToEdge() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true
        insetsController.isAppearanceLightNavigationBars = true

        val baseTop = binding.contentContainer.paddingTop
        val baseBottom = binding.contentContainer.paddingBottom
        val baseStart = binding.contentContainer.paddingLeft
        val baseEnd = binding.contentContainer.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollView) { _, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            binding.contentContainer.updatePadding(
                left = baseStart + bars.left,
                top = baseTop + bars.top,
                right = baseEnd + bars.right,
                bottom = baseBottom + bars.bottom
            )
            windowInsets
        }
    }

    private fun setupFocusLabelHighlights() {
        val activeColor = ContextCompat.getColor(this, R.color.register_primary)
        val defaultColor = ContextCompat.getColor(this, R.color.register_on_surface_variant)

        val fieldPairs: List<Pair<TextInputEditText, TextView>> = listOf(
            binding.etEmail to binding.tvLabelEmail,
            binding.etPassword to binding.tvLabelPassword
        )

        fieldPairs.forEach { (editText, labelView) ->
            editText.setOnFocusChangeListener { _, hasFocus ->
                labelView.setTextColor(if (hasFocus) activeColor else defaultColor)
            }
        }
    }

    private fun setupInputListeners() {
        binding.etEmail.doAfterTextChanged { clearFieldError(binding.tilEmail) }
        binding.etPassword.doAfterTextChanged { clearFieldError(binding.tilPassword) }

        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.tvForgotPassword.setOnClickListener {
            hideKeyboard()
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_forgot_password_title)
                .setMessage(R.string.dialog_forgot_password_message)
                .setPositiveButton(R.string.dialog_close, null)
                .show()
        }

        binding.btnGoogle.setOnClickListener {
            hideKeyboard()
            Snackbar.make(binding.root, R.string.login_msg_google_signin, Snackbar.LENGTH_SHORT)
                .show()
        }

        binding.tvRegisterAction.setOnClickListener {
            hideKeyboard()
            if (isTaskRoot) {
                startActivity(Intent(this, MainActivity::class.java))
            }
            finish()
        }
    }

    private fun applyInitialExtras() {
        val prefilledEmail = intent.getStringExtra(EXTRA_EMAIL).orEmpty().trim()
        registeredFullName = intent.getStringExtra(EXTRA_FULL_NAME)?.trim()?.ifEmpty { null }
        val fromRegister = intent.getBooleanExtra(EXTRA_FROM_REGISTER, false)
        val fromLogout = intent.getBooleanExtra(EXTRA_FROM_LOGOUT, false)

        if (prefilledEmail.isNotEmpty()) {
            binding.etEmail.setText(prefilledEmail)
            binding.etEmail.setSelection(prefilledEmail.length)
        }

        if (fromRegister) {
            binding.etPassword.requestFocus()
            binding.root.post {
                Snackbar.make(
                    binding.root,
                    R.string.login_msg_from_register,
                    Snackbar.LENGTH_LONG
                ).show()
            }
        } else if (fromLogout) {
            binding.root.post {
                Snackbar.make(
                    binding.root,
                    R.string.login_msg_from_logout,
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun attemptLogin() {
        if (isSubmitting) return
        hideKeyboard()

        val form = LoginForm(
            email = binding.etEmail.text?.toString().orEmpty(),
            password = binding.etPassword.text?.toString().orEmpty(),
            rememberMe = binding.cbRememberMe.isChecked
        )

        val result = LoginValidator.validate(form)
        renderValidationErrors(result)

        if (!result.isValid) {
            focusFirstErrorField(result)
            return
        }

        submitLogin(form)
    }

    private fun renderValidationErrors(result: LoginValidationResult) {
        setFieldError(
            binding.tilEmail,
            when (result.emailError) {
                LoginEmailError.EMPTY -> getString(R.string.error_email_empty)
                LoginEmailError.INVALID_FORMAT -> getString(R.string.error_email_invalid)
                null -> null
            }
        )

        setFieldError(
            binding.tilPassword,
            when (result.passwordError) {
                LoginPasswordError.EMPTY -> getString(R.string.error_password_empty)
                LoginPasswordError.TOO_SHORT -> getString(R.string.error_password_short)
                null -> null
            }
        )
    }

    private fun focusFirstErrorField(result: LoginValidationResult) {
        val targetView: View? = when {
            result.emailError != null -> binding.etEmail
            result.passwordError != null -> binding.etPassword
            else -> null
        }

        targetView?.let { view ->
            view.requestFocus()
            binding.scrollView.post {
                binding.scrollView.smoothScrollTo(0, (view.top - 120).coerceAtLeast(0))
            }
        }
    }

    private fun submitLogin(form: LoginForm) {
        setSubmittingState(true)

        lifecycleScope.launch {
            delay(800.milliseconds)
            setSubmittingState(false)

            val homeIntent = HomeActivity.createIntent(
                context = this@LoginActivity,
                email = form.email.trim(),
                displayName = registeredFullName,
                rememberMe = form.rememberMe
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(homeIntent)
            finish()
        }
    }

    private fun setSubmittingState(submitting: Boolean) {
        isSubmitting = submitting
        binding.btnLogin.isEnabled = !submitting
        binding.btnGoogle.isEnabled = !submitting
        binding.btnLogin.text = getString(
            if (submitting) R.string.login_btn_submitting else R.string.login_btn_submit
        )
        binding.progressLogin.isVisible = submitting
    }

    private fun setFieldError(layout: TextInputLayout, errorMessage: String?) {
        layout.isErrorEnabled = errorMessage != null
        layout.error = errorMessage
    }

    private fun clearFieldError(layout: TextInputLayout) {
        if (layout.error != null || layout.isErrorEnabled) {
            layout.error = null
            layout.isErrorEnabled = false
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val token = currentFocus?.windowToken ?: binding.root.windowToken
        imm.hideSoftInputFromWindow(token, 0)
    }

    companion object {
        const val EXTRA_EMAIL = "com.example.mcpdemo.login.EXTRA_EMAIL"
        const val EXTRA_FULL_NAME = "com.example.mcpdemo.login.EXTRA_FULL_NAME"
        const val EXTRA_FROM_REGISTER = "com.example.mcpdemo.login.EXTRA_FROM_REGISTER"
        const val EXTRA_FROM_LOGOUT = "com.example.mcpdemo.login.EXTRA_FROM_LOGOUT"

        fun createIntent(
            context: Context,
            prefilledEmail: String? = null,
            prefilledFullName: String? = null,
            fromRegister: Boolean = false,
            fromLogout: Boolean = false
        ): Intent = Intent(context, LoginActivity::class.java).apply {
            if (!prefilledEmail.isNullOrBlank()) {
                putExtra(EXTRA_EMAIL, prefilledEmail.trim())
            }
            if (!prefilledFullName.isNullOrBlank()) {
                putExtra(EXTRA_FULL_NAME, prefilledFullName.trim())
            }
            putExtra(EXTRA_FROM_REGISTER, fromRegister)
            putExtra(EXTRA_FROM_LOGOUT, fromLogout)
        }
    }
}
