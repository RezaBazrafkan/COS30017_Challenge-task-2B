package com.example.general_tasks

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.junit.Rule
import org.junit.Test

class LocationEditTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun editLocationName_updatesMainActivityText() {
        onView(withContentDescription("Brighton Beach")).perform(click())

        onView(withId(R.id.nameEditText)).perform(clearText())
        onView(withId(R.id.nameEditText)).perform(
            replaceText("Brighton Test"),
            closeSoftKeyboard()
        )

        onView(withId(R.id.backButton)).perform(click())

        onView(withText("Brighton Test")).check(matches(withText("Brighton Test")))
    }
}