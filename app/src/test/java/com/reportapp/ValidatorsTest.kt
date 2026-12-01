package com.importantpeople.reportapp

import com.importantpeople.reportapp.util.Validators
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun validEmail_isAccepted() {
        assertTrue(Validators.isValidEmail("luna@unbosque.edu.co"))
        assertTrue(Validators.isValidEmail("  nico.moreno@gmail.com "))
    }

    @Test
    fun invalidEmail_isRejected() {
        assertFalse(Validators.isValidEmail(""))
        assertFalse(Validators.isValidEmail("logan@"))
        assertFalse(Validators.isValidEmail("sin-arroba.com"))
    }

    @Test
    fun password_needsSixCharacters() {
        assertFalse(Validators.isValidPassword("12345"))
        assertTrue(Validators.isValidPassword("123456"))
    }

    @Test
    fun name_needsThreeLetters() {
        assertFalse(Validators.isValidName(" Lu "))
        assertTrue(Validators.isValidName("Luna"))
    }

    @Test
    fun passwordsMatch_comparesExactly() {
        assertTrue(Validators.passwordsMatch("secreto1", "secreto1"))
        assertFalse(Validators.passwordsMatch("secreto1", "Secreto1"))
    }
}
