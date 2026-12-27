package com.example.moodjournalapplication

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasChildCount
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED
import com.google.firebase.firestore.Source
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SignInTest {

    private var app: ActivityScenario<MainActivity>? = null

    @Before
    fun startSignedOut() = TestBackend.signOut()

    @After
    fun closeApp() {
        app?.close()
    }

    private fun openApp() {
        app = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun fillIn(email: String, password: String) {
        waitFor(withId(R.id.emailInput))
        onView(withId(R.id.emailInput)).perform(scrollTo(), replaceText(email))
        onView(withId(R.id.passwordInput))
            .perform(scrollTo(), replaceText(password), closeSoftKeyboard())
    }

    private fun press(button: Int) = onView(withId(button)).perform(scrollTo(), click())

    private fun assertMessage(text: Int) = eventually {
        onView(withId(R.id.tvLoginMessage)).check(matches(withText(text)))
    }

    private fun assertDenied(request: () -> Task<*>) {
        val error = assertThrows(ExecutionException::class.java) {
            Tasks.await(request(), 20, TimeUnit.SECONDS)
        }
        assertEquals(PERMISSION_DENIED, (error.cause as FirebaseFirestoreException).code)
    }

    @Test
    fun moodsStayWithTheAccountThatLoggedThem() {
        val first = TestBackend.newEmail()
        openApp()
        fillIn(first, TestBackend.PASSWORD)
        press(R.id.btnCreateAccount)
        logMood(R.id.cardHappy, "private note")
        press(R.id.btnLogAnother)
        waitFor(withId(R.id.btnSignOut))
        onView(withId(R.id.btnSignOut)).perform(click())

        // A second person on the same phone sees only their own mood.
        fillIn(TestBackend.newEmail(), TestBackend.PASSWORD)
        press(R.id.btnCreateAccount)
        logMood(R.id.cardSad, "someone else")
        eventually {
            onView(withId(R.id.recyclerViewHistory)).check(matches(hasChildCount(1)))
        }
        press(R.id.btnLogAnother)
        waitFor(withId(R.id.btnSignOut))
        onView(withId(R.id.btnSignOut)).perform(click())

        // The first person signs back in and their mood is still there.
        fillIn(first, TestBackend.PASSWORD)
        press(R.id.btnSignIn)
        waitFor(withId(R.id.btnLogMood))
        assertEquals("private note", TestBackend.entries().single().getString("note"))
    }

    @Test
    fun badDetailsAreRejectedWithAClearMessage() {
        val email = TestBackend.newUser()
        TestBackend.signOut()
        openApp()

        waitFor(withId(R.id.btnSignIn))
        press(R.id.btnSignIn)
        assertMessage(R.string.enter_email_and_password)
        press(R.id.btnForgotPassword)
        assertMessage(R.string.enter_email)

        fillIn(email, "wrong-password")
        press(R.id.btnSignIn)
        assertMessage(R.string.wrong_email_or_password)

        fillIn(email, TestBackend.PASSWORD)
        press(R.id.btnCreateAccount)
        assertMessage(R.string.email_in_use)

        fillIn(TestBackend.newEmail(), "123")
        press(R.id.btnCreateAccount)
        assertMessage(R.string.weak_password)

        fillIn("not-an-email", TestBackend.PASSWORD)
        press(R.id.btnCreateAccount)
        assertMessage(R.string.invalid_email)
        assertNull(TestBackend.auth.currentUser)
    }

    @Test
    fun passwordResetCanBeRequested() {
        val email = TestBackend.newUser()
        TestBackend.signOut()
        openApp()
        fillIn(email, "")
        press(R.id.btnForgotPassword)
        assertMessage(R.string.reset_sent)
    }

    @Test
    fun rulesBlockEveryoneButTheOwner() {
        TestBackend.newUser()
        val owner = TestBackend.auth.currentUser!!
        val moods = moodsOf(owner)
        val mood = Tasks.await(moods.add(mapOf("mood" to "Happy")), 20, TimeUnit.SECONDS)

        fun assertLockedOut() {
            assertDenied { moods.get(Source.SERVER) }
            assertDenied { mood.delete() }
            assertDenied { moods.add(mapOf("mood" to "Sad")) }
            assertDenied {
                FirebaseFirestore.getInstance().collection("tbl_mood").get(Source.SERVER)
            }
        }

        TestBackend.newUser()
        assertNotEquals(owner.uid, TestBackend.auth.currentUser!!.uid)
        assertLockedOut()
        TestBackend.signOut()
        assertLockedOut()
    }
}
