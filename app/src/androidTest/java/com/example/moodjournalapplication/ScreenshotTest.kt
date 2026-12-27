package com.example.moodjournalapplication

import android.graphics.Bitmap
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith

/** Takes the README screenshots, using sample entries in the local Firebase emulators. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    private fun capture(name: String) {
        Thread.sleep(12_000) // toasts queue up, so wait for all of them to disappear
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val dir = instrumentation.targetContext.getExternalFilesDir("screenshots")
        File(dir, "$name.png").outputStream().use {
            instrumentation.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun takeScreenshots() {
        TestBackend.signOut()
        ActivityScenario.launch(MainActivity::class.java).use {
            waitFor(withId(R.id.emailInput))
            capture("sign-in")
        }

        TestBackend.newUser()
        ActivityScenario.launch(MainActivity::class.java).use {
            logMood(R.id.cardNeutral, "Long day, but got things done")
            onView(withId(R.id.btnLogAnother)).perform(click())
            logMood(R.id.cardVeryHappy, "Finished my project!")
            onView(withId(R.id.btnLogAnother)).perform(click())

            waitFor(withId(R.id.btnLogMood))
            onView(withId(R.id.cardHappy)).perform(click())
            onView(withId(R.id.noteInp))
                .perform(replaceText("Coffee with friends"), closeSoftKeyboard())
            capture("log-mood")

            onView(withId(R.id.btnLogMood)).perform(click())
            waitFor(withId(R.id.btnLogAnother))
            onView(withId(R.id.recyclerViewHistory)).perform(scrollTo())
            capture("mood-history")
        }
    }
}
