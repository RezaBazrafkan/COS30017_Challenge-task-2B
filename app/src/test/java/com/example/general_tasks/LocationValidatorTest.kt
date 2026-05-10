package com.example.general_tasks

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationValidatorTest {

    @Test
    fun requiredText_returnsTrue_whenFieldsAreFilled() {
        val result = LocationValidator.hasRequiredText(
            name = "Brighton Beach",
            place = "Melbourne, Victoria, Australia",
            date = "12/03/2026"
        )

        assertTrue(result)
    }

    @Test
    fun requiredText_returnsFalse_whenNameIsEmpty() {
        val result = LocationValidator.hasRequiredText(
            name = "",
            place = "Melbourne, Victoria, Australia",
            date = "12/03/2026"
        )

        assertFalse(result)
    }

    @Test
    fun validDate_returnsTrue_forCorrectFormat() {
        val result = LocationValidator.isValidDate("12/03/2026")

        assertTrue(result)
    }

    @Test
    fun validDate_returnsFalse_forWrongFormat() {
        val result = LocationValidator.isValidDate("12 March 2026")

        assertFalse(result)
    }
}