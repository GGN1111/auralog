package com.example.moodjournalapplication

import androidx.cardview.widget.CardView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasChildCount
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.hasSibling
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoodJournalTest {

    private val activity = ActivityScenarioRule(MainActivity::class.java)

    // Each test starts signed in as a new person, before the first screen opens.
    @get:Rule
    val rules: RuleChain = RuleChain
        .outerRule(object : ExternalResource() {
            override fun before() {
                TestBackend.newUser()
            }
        })
        .around(activity)

    private fun deleteButtonFor(note: String) = allOf(
        withId(R.id.btnDeleteMood), hasSibling(hasDescendant(withText(note)))
    )

    private fun assertHistorySize(size: Int) = eventually {
        onView(withId(R.id.recyclerViewHistory)).check(matches(hasChildCount(size)))
    }

    private fun logThreeMoods() {
        logMood(R.id.cardSad, "first")
        onView(withId(R.id.btnLogAnother)).perform(click())
        logMood(R.id.cardNeutral, "second")
        onView(withId(R.id.btnLogAnother)).perform(click())
        logMood(R.id.cardHappy, "third")
        assertHistorySize(3)
    }

    @Test
    fun loggingWithoutAMoodSavesNothing() {
        onView(withId(R.id.btnLogMood)).perform(click())
        Thread.sleep(1_000)
        onView(withId(R.id.btnLogMood)).check(matches(isDisplayed()))
        assertTrue(TestBackend.entries().isEmpty())
    }

    @Test
    fun everyMoodIsSavedAndShown() {
        val moods = listOf(
            Triple(R.id.cardVerySad, "Very Sad", "😢"),
            Triple(R.id.cardSad, "Sad", "😔"),
            Triple(R.id.cardNeutral, "Neutral", "😐"),
            Triple(R.id.cardHappy, "Happy", "😊"),
            Triple(R.id.cardVeryHappy, "Very Happy", "😄"),
        )
        for ((card, name, emoji) in moods) {
            logMood(card, "note for $name")
            onView(withId(R.id.textView15)).check(matches(withText(name)))
            onView(withId(R.id.textView7)).check(matches(withText(emoji)))
            onView(withId(R.id.lblNote)).check(matches(withText("note for $name")))

            val saved = TestBackend.entries().single { it.getString("mood") == name }
            assertEquals(emoji, saved.getString("emoji"))
            assertEquals("note for $name", saved.getString("note"))
            assertNotNull(saved.getTimestamp("timestamp"))

            onView(withId(R.id.btnLogAnother)).perform(click())
        }
    }

    @Test
    fun emptyNoteGetsAPlaceholder() {
        logMood(R.id.cardHappy)
        onView(withId(R.id.lblNote)).check(matches(withText("No note added")))
        assertEquals("No note added", TestBackend.entries().single().getString("note"))
    }

    @Test
    fun formIsResetAfterLogging() {
        fun happyCardColor(): Int {
            var color = 0
            activity.scenario.onActivity {
                color = it.findViewById<CardView>(R.id.cardHappy).cardBackgroundColor.defaultColor
            }
            return color
        }

        val original = happyCardColor()
        logMood(R.id.cardHappy, "done")
        onView(withId(R.id.btnLogAnother)).perform(click())
        waitFor(withId(R.id.btnLogMood))
        onView(withId(R.id.noteInp)).check(matches(withText("")))
        assertEquals("the mood card is still highlighted", original, happyCardColor())
    }

    @Test
    fun deletingRemovesOnlyThatEntry() {
        logThreeMoods()
        onView(deleteButtonFor("third")).perform(scrollTo(), click())
        onView(withText("Delete Mood Entry")).check(matches(isDisplayed()))
        onView(withId(android.R.id.button1)).perform(click())

        eventually { assertEquals(2, TestBackend.entries().size) }
        Thread.sleep(1_000) // let every delete callback finish
        assertHistorySize(2)
        onView(deleteButtonFor("third")).check(doesNotExist())
        onView(deleteButtonFor("second")).check(matches(withEffectiveVisibility(Visibility.VISIBLE)))
        onView(deleteButtonFor("first")).check(matches(withEffectiveVisibility(Visibility.VISIBLE)))
    }

    @Test
    fun cancellingDeleteKeepsTheEntry() {
        logMood(R.id.cardHappy, "keep me")
        assertHistorySize(1)
        onView(deleteButtonFor("keep me")).perform(scrollTo(), click())
        onView(withId(android.R.id.button2)).perform(click())
        assertHistorySize(1)
        assertEquals(1, TestBackend.entries().size)
    }

    @Test
    fun deletingTheLastEntryShowsTheEmptyMessage() {
        logMood(R.id.cardHappy, "only one")
        assertHistorySize(1)
        onView(deleteButtonFor("only one")).perform(scrollTo(), click())
        onView(withId(android.R.id.button1)).perform(click())
        eventually {
            onView(withId(R.id.tvNoHistory))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)))
        }
    }
}
