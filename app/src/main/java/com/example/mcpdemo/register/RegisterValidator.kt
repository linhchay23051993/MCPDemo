package com.example.mcpdemo.register

data class RegisterForm(
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String,
    val confirmPassword: String,
    val isTermsAccepted: Boolean
)

enum class FullNameError { EMPTY, TOO_SHORT }
enum class EmailError { EMPTY, INVALID_FORMAT }
enum class PhoneError { EMPTY, INVALID_FORMAT }
enum class PasswordError { EMPTY, TOO_SHORT }
enum class ConfirmPasswordError { EMPTY, MISMATCH }

data class RegisterValidationResult(
    val fullNameError: FullNameError? = null,
    val emailError: EmailError? = null,
    val phoneError: PhoneError? = null,
    val passwordError: PasswordError? = null,
    val confirmPasswordError: ConfirmPasswordError? = null,
    val isTermsError: Boolean = false
) {
    val isValid: Boolean
        get() = fullNameError == null &&
            emailError == null &&
            phoneError == null &&
            passwordError == null &&
            confirmPasswordError == null &&
            !isTermsError
}

object RegisterValidator {

    private const val MIN_NAME_LENGTH = 2
    private const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    // Supports Vietnamese mobile formats: 0xxxxxxxxx (10 digits) or +84xxxxxxxxx / 84xxxxxxxxx
    private val VN_PHONE_REGEX = Regex("^(0|\\+84|84)[35789]\\d{8}$")

    fun validate(form: RegisterForm): RegisterValidationResult {
        val trimmedName = form.fullName.trim()
        val fullNameError = when {
            trimmedName.isEmpty() -> FullNameError.EMPTY
            trimmedName.length < MIN_NAME_LENGTH -> FullNameError.TOO_SHORT
            else -> null
        }

        val trimmedEmail = form.email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> EmailError.EMPTY
            !EMAIL_REGEX.matches(trimmedEmail) -> EmailError.INVALID_FORMAT
            else -> null
        }

        val normalizedPhone = normalizePhone(form.phone)
        val phoneError = when {
            normalizedPhone.isEmpty() -> PhoneError.EMPTY
            !VN_PHONE_REGEX.matches(normalizedPhone) -> PhoneError.INVALID_FORMAT
            else -> null
        }

        val passwordError = when {
            form.password.isEmpty() -> PasswordError.EMPTY
            form.password.length < MIN_PASSWORD_LENGTH -> PasswordError.TOO_SHORT
            else -> null
        }

        val confirmPasswordError = when {
            form.confirmPassword.isEmpty() -> ConfirmPasswordError.EMPTY
            form.confirmPassword != form.password -> ConfirmPasswordError.MISMATCH
            else -> null
        }

        return RegisterValidationResult(
            fullNameError = fullNameError,
            emailError = emailError,
            phoneError = phoneError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            isTermsError = !form.isTermsAccepted
        )
    }

    fun normalizePhone(rawPhone: String): String =
        rawPhone.replace(Regex("[\\s\\-.()]"), "")
}
