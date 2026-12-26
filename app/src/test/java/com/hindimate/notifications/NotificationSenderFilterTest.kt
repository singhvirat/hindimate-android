package com.hindimate.notifications

import com.hindimate.core.preferences.NotificationFilterMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationSenderFilterTest {

    @Test
    fun `ALL mode allows every notification`() {
        assertTrue(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ALL,
                filterTerms = emptySet(),
                senderTitle = "Random Person",
                conversationTitle = "Random Group"
            )
        )
    }

    @Test
    fun `ONLY_SELECTED matches contact names, group names, and normalized phone numbers`() {
        val terms = setOf("Office Group", "Mom", "9876543210")

        // Empty whitelist should block until at least one rule is added
        assertFalse(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ONLY_SELECTED,
                filterTerms = emptySet(),
                senderTitle = "Mom"
            )
        )

        // Contact match (case-insensitive)
        assertTrue(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ONLY_SELECTED,
                filterTerms = terms,
                senderTitle = "mom ❤️"
            )
        )

        // Group conversation match even when individual sender is different
        assertTrue(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ONLY_SELECTED,
                filterTerms = terms,
                senderTitle = "Rahul",
                conversationTitle = "Office Group"
            )
        )

        // Phone number normalized match across formatting & country code
        assertTrue(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ONLY_SELECTED,
                filterTerms = terms,
                senderTitle = "+91 98765 43210"
            )
        )

        // Unmatched sender is skipped
        assertFalse(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.ONLY_SELECTED,
                filterTerms = terms,
                senderTitle = "Spam Deals",
                conversationTitle = "Promo Group"
            )
        )
    }

    @Test
    fun `EXCLUDE_SELECTED mutes matching contacts or groups and allows all others`() {
        val muted = setOf("College Spam", "+919111122222")

        assertFalse(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.EXCLUDE_SELECTED,
                filterTerms = muted,
                senderTitle = "Amit",
                conversationTitle = "College Spam"
            )
        )

        assertFalse(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.EXCLUDE_SELECTED,
                filterTerms = muted,
                senderTitle = "+91 91111-22222"
            )
        )

        assertTrue(
            NotificationSenderFilter.shouldTranslate(
                mode = NotificationFilterMode.EXCLUDE_SELECTED,
                filterTerms = muted,
                senderTitle = "Priya",
                conversationTitle = "Family"
            )
        )
    }
}
