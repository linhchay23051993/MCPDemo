package com.example.mcpdemo

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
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
import com.example.mcpdemo.databinding.ActivityRegisterBinding
import com.example.mcpdemo.login.LoginActivity
import com.example.mcpdemo.register.ConfirmPasswordError
import com.example.mcpdemo.register.EmailError
import com.example.mcpdemo.register.FullNameError
import com.example.mcpdemo.register.PasswordError
import com.example.mcpdemo.register.PhoneError
import com.example.mcpdemo.register.RegisterForm
import com.example.mcpdemo.register.RegisterValidationResult
import com.example.mcpdemo.register.RegisterValidator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupFocusLabelHighlights()
        setupInputListeners()
        setupTermsSpannable()
        setupClickListeners()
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
            binding.etFullName to binding.tvLabelFullName,
            binding.etEmail to binding.tvLabelEmail,
            binding.etPhone to binding.tvLabelPhone,
            binding.etPassword to binding.tvLabelPassword,
            binding.etConfirmPassword to binding.tvLabelConfirmPassword
        )

        fieldPairs.forEach { (editText, labelView) ->
            editText.setOnFocusChangeListener { _, hasFocus ->
                labelView.setTextColor(if (hasFocus) activeColor else defaultColor)
            }
        }
    }

    private fun setupInputListeners() {
        binding.etFullName.doAfterTextChanged { clearFieldError(binding.tilFullName) }
        binding.etEmail.doAfterTextChanged { clearFieldError(binding.tilEmail) }
        binding.etPhone.doAfterTextChanged { clearFieldError(binding.tilPhone) }
        binding.etPassword.doAfterTextChanged { clearFieldError(binding.tilPassword) }
        binding.etConfirmPassword.doAfterTextChanged { clearFieldError(binding.tilConfirmPassword) }

        binding.cbTerms.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tvTermsError.isVisible = false
            }
        }

        binding.etConfirmPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister()
                true
            } else {
                false
            }
        }
    }

    private fun setupTermsSpannable() {
        val fullText = getString(R.string.register_terms_full)
        val termsLink = getString(R.string.register_terms_link)
        val privacyLink = getString(R.string.register_privacy_link)
        val primaryColor = ContextCompat.getColor(this, R.color.register_primary)

        val spannable = SpannableString(fullText)

        fun applyLinkSpan(target: String, onClick: () -> Unit) {
            val start = fullText.indexOf(target)
            if (start < 0) return
            val end = start + target.length
            spannable.setSpan(
                object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        onClick()
                    }

                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.color = primaryColor
                        ds.isUnderlineText = false
                        ds.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    }
                },
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        applyLinkSpan(termsLink) {
            showInfoDialog(
                title = getString(R.string.dialog_terms_title),
                message = getString(R.string.dialog_terms_message)
            )
        }
        applyLinkSpan(privacyLink) {
            showInfoDialog(
                title = getString(R.string.dialog_privacy_title),
                message = getString(R.string.dialog_privacy_message)
            )
        }

        binding.tvTerms.text = spannable
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = Color.TRANSPARENT
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnRegister.setOnClickListener {
            attemptRegister()
        }

        binding.btnGoogle.setOnClickListener {
            hideKeyboard()
            Snackbar.make(binding.root, R.string.msg_google_signup, Snackbar.LENGTH_SHORT).show()
        }

        binding.tvLoginAction.setOnClickListener {
            hideKeyboard()
            startActivity(LoginActivity.createIntent(this))
        }
    }

    private fun attemptRegister() {
        if (isSubmitting) return
        hideKeyboard()

        val form = RegisterForm(
            fullName = binding.etFullName.text?.toString().orEmpty(),
            email = binding.etEmail.text?.toString().orEmpty(),
            phone = binding.etPhone.text?.toString().orEmpty(),
            password = binding.etPassword.text?.toString().orEmpty(),
            confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty(),
            isTermsAccepted = binding.cbTerms.isChecked
        )

        val result = RegisterValidator.validate(form)
        renderValidationErrors(result)

        if (!result.isValid) {
            focusFirstErrorField(result)
            return
        }

        submitRegistration(form)
    }

    private fun renderValidationErrors(result: RegisterValidationResult) {
        setFieldError(
            binding.tilFullName,
            when (result.fullNameError) {
                FullNameError.EMPTY -> getString(R.string.error_full_name_empty)
                FullNameError.TOO_SHORT -> getString(R.string.error_full_name_short)
                null -> null
            }
        )

        setFieldError(
            binding.tilEmail,
            when (result.emailError) {
                EmailError.EMPTY -> getString(R.string.error_email_empty)
                EmailError.INVALID_FORMAT -> getString(R.string.error_email_invalid)
                null -> null
            }
        )

        setFieldError(
            binding.tilPhone,
            when (result.phoneError) {
                PhoneError.EMPTY -> getString(R.string.error_phone_empty)
                PhoneError.INVALID_FORMAT -> getString(R.string.error_phone_invalid)
                null -> null
            }
        )

        setFieldError(
            binding.tilPassword,
            when (result.passwordError) {
                PasswordError.EMPTY -> getString(R.string.error_password_empty)
                PasswordError.TOO_SHORT -> getString(R.string.error_password_short)
                null -> null
            }
        )

        setFieldError(
            binding.tilConfirmPassword,
            when (result.confirmPasswordError) {
                ConfirmPasswordError.EMPTY -> getString(R.string.error_confirm_password_empty)
                ConfirmPasswordError.MISMATCH -> getString(R.string.error_confirm_password_mismatch)
                null -> null
            }
        )

        binding.tvTermsError.text = getString(R.string.error_terms_required)
        binding.tvTermsError.isVisible = result.isTermsError
    }

    private fun focusFirstErrorField(result: RegisterValidationResult) {
        val targetView: View? = when {
            result.fullNameError != null -> binding.etFullName
            result.emailError != null -> binding.etEmail
            result.phoneError != null -> binding.etPhone
            result.passwordError != null -> binding.etPassword
            result.confirmPasswordError != null -> binding.etConfirmPassword
            result.isTermsError -> binding.cbTerms
            else -> null
        }

        targetView?.let { view ->
            view.requestFocus()
            binding.scrollView.post {
                binding.scrollView.smoothScrollTo(0, (view.top - 120).coerceAtLeast(0))
            }
        }
    }

    private fun submitRegistration(form: RegisterForm) {
        setSubmittingState(true)

        lifecycleScope.launch {
            delay(800.milliseconds)
            setSubmittingState(false)

            val registeredEmail = form.email.trim()
            val registeredFullName = form.fullName.trim()
            resetForm()
            startActivity(
                LoginActivity.createIntent(
                    context = this@MainActivity,
                    prefilledEmail = registeredEmail,
                    prefilledFullName = registeredFullName,
                    fromRegister = true
                )
            )
        }
    }

    private fun setSubmittingState(submitting: Boolean) {
        isSubmitting = submitting
        binding.btnRegister.isEnabled = !submitting
        binding.btnGoogle.isEnabled = !submitting
        binding.btnRegister.text = getString(
            if (submitting) R.string.register_btn_submitting else R.string.register_btn_submit
        )
        binding.progressRegister.isVisible = submitting
    }

    private fun resetForm() {
        binding.etFullName.text?.clear()
        binding.etEmail.text?.clear()
        binding.etPhone.text?.clear()
        binding.etPassword.text?.clear()
        binding.etConfirmPassword.text?.clear()
        binding.cbTerms.isChecked = true
        clearFieldError(binding.tilFullName)
        clearFieldError(binding.tilEmail)
        clearFieldError(binding.tilPhone)
        clearFieldError(binding.tilPassword)
        clearFieldError(binding.tilConfirmPassword)
        binding.tvTermsError.isVisible = false
        currentFocus?.clearFocus()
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

    private fun showInfoDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.dialog_close, null)
            .show()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
        val token = currentFocus?.windowToken ?: binding.root.windowToken
        imm.hideSoftInputFromWindow(token, 0)
    }
}
