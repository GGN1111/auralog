package com.example.moodjournalapplication

import android.view.View
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.hamcrest.Matcher

/** Points the app at the local Firebase emulators so tests never touch the real project. */
object TestBackend {
    const val PASSWORD = "test-password"

    // 10.0.2.2 is the host computer as seen from an Android emulator.
    val auth: FirebaseAuth by lazy {
        FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080)
        FirebaseAuth.getInstance().apply { useEmulator("10.0.2.2", 9099) }
    }

    fun newEmail() = "${UUID.randomUUID()}@example.com"

    /** Signs in as a brand new person with no moods, and returns their email. */
    fun newUser(): String {
        val email = newEmail()
        Tasks.await(auth.createUserWithEmailAndPassword(email, PASSWORD), 20, TimeUnit.SECONDS)
        return email
    }

    fun signOut() = auth.signOut()

    fun entries(): List<DocumentSnapshot> =
        Tasks.await(moodsOf(auth.currentUser!!).get(Source.SERVER), 20, TimeUnit.SECONDS).documents
}

/** Retries until the check passes, because Firestore answers in the background. */
fun eventually(timeoutMs: Long = 10_000, check: () -> Unit) {
    val end = System.currentTimeMillis() + timeoutMs
    while (true) {
        try {
            return check()
        } catch (e: Throwable) {
            if (System.currentTimeMillis() > end) throw e
            Thread.sleep(100)
        }
    }
}

fun waitFor(view: Matcher<View>) = eventually { onView(view).check(matches(isDisplayed())) }

fun logMood(cardId: Int, note: String = "") {
    waitFor(withId(R.id.btnLogMood))
    onView(withId(cardId)).perform(click())
    onView(withId(R.id.noteInp)).perform(replaceText(note), closeSoftKeyboard())
    onView(withId(R.id.btnLogMood)).perform(click())
    waitFor(withId(R.id.btnLogAnother))
}
