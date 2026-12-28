package org.bb.happybirthday.birthday

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SlideshowAnimationTest {
    @Test
    fun revealAndConfettiKeepTheTimelineAndGreetingIntact() = runBlocking {
        val start = FrameRate * SlideSeconds
        var expectedTick = 0
        var movingFrames = 0
        val center = VideoHeight / 2 * VideoWidth + VideoWidth / 2
        animateSlides(2, { index, pixels -> pixels.fill(index) }) { pixels, tick, duration ->
            assertEquals(expectedTick, tick)
            expectedTick += duration
            if (tick == start - FrameRate / 4) {
                assertEquals(1, pixels[center])
                assertEquals(0, pixels.first())
            }
            if (tick >= start) {
                assertEquals(1, pixels[center])
                if (pixels.any { it != 1 }) movingFrames++
            }
        }
        assertEquals(start * 2, expectedTick)
        assertTrue(movingFrames > FrameRate)
    }
}
