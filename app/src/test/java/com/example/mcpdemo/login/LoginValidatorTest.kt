package com.example.mcpdemo.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun `valid email and password pass validation`() {
        // Arrange
        val form = LoginForm(
            email = "nguyenvana@example.com",
            password = "Password123",
            rememberMe = true
        )

        // Act
        val result = LoginValidator.validate(form)

        // Assert
        assertTrue(result.isValid)
        assertNull(result.emailError)
        assertNull(result.passwordError)
    }

    @Test
    fun `email with surrounding whitespace and exact 8 char password passes validation`() {
        // Arrange
        val form = LoginForm(
            email = "  user+demo@sub.example.vn  ",
            password = "12345678",
            rememberMe = false
        )

        // Act
        val result = LoginValidator.validate(form)

        // Assert
        assertTrue(result.isValid)
        assertNull(result.emailError)
        assertNull(result.passwordError)
    }

    @Test
    fun `empty and blank fields return empty errors`() {
        // Arrange
        val form = LoginForm(
            email = "   ",
            password = "",
            rememberMe = false
        )

        // Act
        val result = LoginValidator.validate(form)

        // Assert
        assertFalse(result.isValid)
        assertEquals(LoginEmailError.EMPTY, result.emailError)
        assertEquals(LoginPasswordError.EMPTY, result.passwordError)
    }

    @Test
    fun `invalid email formats return invalid format error`() {
        val invalidEmails = listOf(
            "plainaddress",
            "missing-tld@domain",
            "@missinglocal.com",
            "has space@example.com",
            "double@@example.com"
        )

        invalidEmails.forEach { email ->
            // Arrange
            val form = LoginForm(email = email, password = "Password123")

            // Act
            val result = LoginValidator.validate(form)

            // Assert
            assertFalse("Expected invalid email: $email", result.isValid)
            assertEquals("Expected INVALID_FORMAT for: $email", LoginEmailError.INVALID_FORMAT, result.emailError)
            assertNull(result.passwordError)
        }
    }

    @Test
    fun `password shorter than 8 characters returns too short error`() {
        // Arrange
        val form = LoginForm(
            email = "nguyenvana@example.com",
            password = "1234567"
        )

        // Act
        val result = LoginValidator.validate(form)

        // Assert
        assertFalse(result.isValid)
        assertNull(result.emailError)
        assertEquals(LoginPasswordError.TOO_SHORT, result.passwordError)
    }

    @Test
    fun `invalid email and short password report both errors simultaneously`() {
        // Arrange
        val form = LoginForm(
            email = "bad-email",
            password = "short"
        )

        // Act
        val result = LoginValidator.validate(form)

        // Assert
        assertFalse(result.isValid)
        assertEquals(LoginEmailError.INVALID_FORMAT, result.emailError)
        assertEquals(LoginPasswordError.TOO_SHORT, result.passwordError)
    }
}
