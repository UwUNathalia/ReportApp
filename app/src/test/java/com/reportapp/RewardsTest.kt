package com.importantpeople.reportapp

import com.importantpeople.reportapp.data.model.Badge
import com.importantpeople.reportapp.data.model.Rewards
import com.importantpeople.reportapp.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardsTest {

    @Test
    fun level_increasesEvery50Points() {
        assertEquals(1, Rewards.levelFor(0))
        assertEquals(1, Rewards.levelFor(49))
        assertEquals(2, Rewards.levelFor(50))
        assertEquals(4, Rewards.levelFor(180))
    }

    @Test
    fun pointsToNextLevel_isWhatIsMissing() {
        assertEquals(30, Rewards.progressInLevel(130))
        assertEquals(20, Rewards.pointsToNextLevel(130))
        assertEquals(50, Rewards.pointsToNextLevel(0))
    }

    @Test
    fun badges_unlockByReportCount() {
        assertFalse(Badge.FIRST_REPORT.isUnlocked(0))
        assertTrue(Badge.FIRST_REPORT.isUnlocked(1))
        assertFalse(Badge.CITY_GUARDIAN.isUnlocked(9))
        assertTrue(Badge.CITY_GUARDIAN.isUnlocked(10))
    }

    @Test
    fun profile_initialsAndProgress() {
        assertEquals("LN", UserProfile(name = "Luna Natalia Ruiz").initials)
        assertEquals("?", UserProfile(name = "").initials)
        assertEquals(0.5f, UserProfile(points = 75).levelProgress, 0.001f)
    }
}
