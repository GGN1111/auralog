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
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.concurrent.TimeUnit
import org.hamcrest.Matcher

/** Points the app at the local Firestore emulator so tests never touch the real database. */
object TestDb {
    // 10.0.2.2 is the host computer as seen from an Android emulator.
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply { useEmulator("10.0.2.2", 8080) }
    }

    fun entries(): List<DocumentSnapshot> =
        Tasks.await(db.collection("tbl_mood").get(Source.SERVER), 20, TimeUnit.SECONDS).documents

    fun clear() = entries().forEach {
        Tasks.await(it.reference.delete(), 20, TimeUnit.SECONDS)
    }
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
