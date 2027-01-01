package com.example

import com.example.data.CurriculumRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

    @Test
    fun mainActivity_launchesWithoutCrashingOrBlocking() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertNotNull(activity)
        ShadowLooper.idleMainLooper()
        assertTrue("Activity should not be finishing after launch", !activity.isFinishing)
        controller.pause().stop().destroy()
    }

    @Test
    fun curriculum_loadsAll1000PhrasesCleanly() {
        assertEquals(1000, CurriculumRepository.allPhrases.size)
        assertTrue(CurriculumRepository.allLessons.isNotEmpty())
    }
}
