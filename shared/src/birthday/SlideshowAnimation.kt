package org.bb.happybirthday.birthday

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal const val FrameRate = 24
private const val SlideTicks = FrameRate * SlideSeconds
private const val TransitionTicks = FrameRate / 2

// Long samples hold the stills. Only the transitions and the finale need 24 frames per second.
internal suspend fun animateSlides(
    count: Int,
    render: suspend (index: Int, pixels: IntArray) -> Unit,
    emit: suspend (pixels: IntArray, tick: Int, duration: Int) -> Unit,
) {
    require(count >= 2)
    var previous = IntArray(VideoWidth * VideoHeight)
    var next = IntArray(previous.size)
    val output = IntArray(previous.size)
    render(0, previous)
    emit(previous, 0, SlideTicks - TransitionTicks)
    for (index in 1 until count) {
        render(index, next)
        val start = index * SlideTicks
        for (step in 0 until TransitionTicks) {
            currentCoroutineContext().ensureActive()
            val t = (step + 1f) / (TransitionTicks + 1)
            reveal(previous, next, output, t * t * (3 - 2 * t))
            emit(output, start - TransitionTicks + step, 1)
        }
        if (index == count - 1) {
            val confetti = Confetti()
            repeat(SlideTicks) { tick ->
                currentCoroutineContext().ensureActive()
                next.copyInto(output)
                confetti.draw(output, tick.toDouble() / FrameRate)
                emit(output, start + tick, 1)
            }
        } else {
            emit(next, start, SlideTicks - TransitionTicks)
        }
        val swap = previous
        previous = next
        next = swap
    }
}

// Open the new card from the centre of the portrait with a fine white and gold rim.
private fun reveal(old: IntArray, new: IntArray, output: IntArray, progress: Float) {
    val cx = VideoWidth / 2
    val cy = VideoHeight * 11 / 20
    val radius = progress * (sqrt((cx * cx + cy * cy).toFloat()) + 20)
    old.copyInto(output)
    for (y in 0 until VideoHeight) {
        val dy = y - cy
        val row = y * VideoWidth
        fun span(r: Float): Int {
            if (r <= abs(dy)) return 0
            return sqrt(r * r - dy * dy).roundToInt().coerceAtMost(cx)
        }
        val outer = span(radius)
        if (outer == 0) continue
        val inner = span(radius - 10)
        if (inner < outer) {
            val middle = span(radius - 4)
            output.fill(0xffffbc45.toInt(), row + cx - outer, row + cx + outer)
            output.fill(0xffffffff.toInt(), row + cx - middle, row + cx + middle)
        }
        new.copyInto(output, row + cx - inner, row + cx - inner, row + cx + inner)
    }
}

private class Confetti {
    private val random = Random(42)
    private val colors = intArrayOf(0xef666b, 0xffb31c, 0x5297cc, 0x32ae91, 0x995cb3, 0xffffff)

    // Two bursts from the lower corners. Pieces rise, tumble and settle under gravity.
    private inner class Piece(index: Int) {
        val side = if (index % 2 == 0) 1 else -1
        val delay = random.nextDouble(0.0, 0.36)
        val vx = random.nextDouble(65.0, 525.0)
        val vy = random.nextDouble(1050.0, 1870.0)
        val spin = random.nextDouble(5.0, 14.0) * side
        val phase = random.nextDouble(0.0, 2 * PI)
        val color = colors.random(random) or 0xff000000.toInt()
        val length = random.nextDouble(6.0, 14.0)
    }

    private val pieces = List(148) { Piece(it) }

    fun draw(pixels: IntArray, time: Double) {
        for (piece in pieces) {
            val t = time - piece.delay
            if (t < 0) continue
            val angle = piece.phase + t * piece.spin
            val travel = piece.vx * t + 18 * sin(angle)
            val x = if (piece.side > 0) travel else VideoWidth - travel
            val y = VideoHeight * 0.86 - piece.vy * t + 805 * t * t
            // Taper the pieces as they pass behind the greeting and wordmark.
            val clearance = maxOf(abs(x - VideoWidth / 2) - 260, abs(y - 545) - 250)
            if (clearance <= 0) continue
            val scale = (clearance / 50).coerceAtMost(1.0)
            val c = cos(angle)
            val s = sin(angle)
            val halfWidth = (1 + 5 * abs(cos(angle * 1.6))) * scale
            val length = piece.length * scale
            val centerX = x.roundToInt()
            val centerY = y.roundToInt()
            for (dy in -16..16) {
                val row = centerY + dy
                if (row !in 0 until VideoHeight) continue
                for (dx in -16..16) {
                    val col = centerX + dx
                    if (col !in 0 until VideoWidth) continue
                    if (abs(dx * c + dy * s) < length && abs(dy * c - dx * s) < halfWidth) {
                        pixels[row * VideoWidth + col] = piece.color
                    }
                }
            }
        }
    }
}
