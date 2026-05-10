package com.example.general_tasks

// Contains simple checks for the edit form.
object LocationValidator {

    fun hasRequiredText(name: String, place: String, date: String): Boolean {
        return name.trim().isNotEmpty()
                && place.trim().isNotEmpty()
                && date.trim().isNotEmpty()
    }

    fun isValidDate(date: String): Boolean {
        val datePattern = Regex("""\d{2}/\d{2}/\d{4}""")
        return datePattern.matches(date.trim())
    }
}