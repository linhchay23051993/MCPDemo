package com.example.mcpdemo.login

data class LoginForm(
    val email: String,
    val password: String,
    val rememberMe: Boolean = false
)

enum class LoginEmailError { EMPTY, INVALID_FORMAT }
enum class LoginPasswordError { EMPTY, TOO_SHORT }

data class LoginValidationResult(
    val emailError: LoginEmailError? = null,
    val passwordError: LoginPasswordError? = null
) {
    val isValid: Boolean
        get() = emailError == null && passwordError == null
}

object LoginValidator {

    private const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    fun validate(form: LoginForm): LoginValidationResult {
        val trimmedEmail = form.email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> LoginEmailError.EMPTY
            !EMAIL_REGEX.matches(trimmedEmail) -> LoginEmailError.INVALID_FORMAT
            else -> null
        }

        val passwordError = when {
            form.password.isEmpty() -> LoginPasswordError.EMPTY
            form.password.length < MIN_PASSWORD_LENGTH -> LoginPasswordError.TOO_SHORT
            else -> null
        }

        return LoginValidationResult(
            emailError = emailError,
            passwordError = passwordError
        )
    }
}
