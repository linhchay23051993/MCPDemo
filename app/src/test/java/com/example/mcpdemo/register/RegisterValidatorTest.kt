package com.example.mcpdemo.register

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterValidatorTest {

    private fun validForm() = RegisterForm(
        fullName = "Nguyễn Văn A",
        email = "nguyenvana@example.com",
        phone = "0912 345 678",
        password = "Password123",
        confirmPassword = "Password123",
        isTermsAccepted = true
    )

    @Test
    fun `valid form passes validation`() {
        val result = RegisterValidator.validate(validForm())
        assertTrue(result.isValid)
        assertNull(result.fullNameError)
        assertNull(result.emailError)
        assertNull(result.phoneError)
        assertNull(result.passwordError)
        assertNull(result.confirmPasswordError)
        assertFalse(result.isTermsError)
    }

    @Test
    fun `valid +84 Vietnamese phone passes validation`() {
        val result = RegisterValidator.validate(validForm().copy(phone = "+84 912-345-678"))
        assertTrue(result.isValid)
        assertNull(result.phoneError)
    }

    @Test
    fun `empty fields return empty errors`() {
        val result = RegisterValidator.validate(
            RegisterForm(
                fullName = "   ",
                email = "",
                phone = "",
                password = "",
                confirmPassword = "",
                isTermsAccepted = false
            )
        )
        assertFalse(result.isValid)
        assertEquals(FullNameError.EMPTY, result.fullNameError)
        assertEquals(EmailError.EMPTY, result.emailError)
        assertEquals(PhoneError.EMPTY, result.phoneError)
        assertEquals(PasswordError.EMPTY, result.passwordError)
        assertEquals(ConfirmPasswordError.EMPTY, result.confirmPasswordError)
        assertTrue(result.isTermsError)
    }

    @Test
    fun `short name invalid email invalid phone short password mismatch fail validation`() {
        val result = RegisterValidator.validate(
            RegisterForm(
                fullName = "A",
                email = "not-an-email",
                phone = "12345",
                password = "1234567",
                confirmPassword = "different",
                isTermsAccepted = true
            )
        )
        assertFalse(result.isValid)
        assertEquals(FullNameError.TOO_SHORT, result.fullNameError)
        assertEquals(EmailError.INVALID_FORMAT, result.emailError)
        assertEquals(PhoneError.INVALID_FORMAT, result.phoneError)
        assertEquals(PasswordError.TOO_SHORT, result.passwordError)
        assertEquals(ConfirmPasswordError.MISMATCH, result.confirmPasswordError)
        assertFalse(result.isTermsError)
    }
}
