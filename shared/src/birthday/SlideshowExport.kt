package org.bb.happybirthday.birthday

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bb.happybirthday.common.Navy
import org.bb.happybirthday.details.BirthdayPhoto
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.cancel
import org.bb.happybirthday.resources.creating_video
import org.bb.happybirthday.resources.error_video
import org.bb.happybirthday.resources.heart
import org.bb.happybirthday.resources.leftSwirls
import org.bb.happybirthday.resources.nanit
import org.bb.happybirthday.resources.ok
import org.bb.happybirthday.resources.rightSwirls
import org.bb.happybirthday.resources.video_ending
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private class Slide(val index: Int, val portrait: ImageBitmap?, val age: Age?) {
    val recorded = CompletableDeferred<Unit>()
}

@Composable
internal fun SlideshowExport(
    name: String,
    scene: BirthdayScene,
    photos: List<BirthdayPhoto>,
    onDismiss: () -> Unit,
) {
    val count = photos.size + 1
    var slide by remember { mutableStateOf<Slide?>(null) }
    var failed by remember { mutableStateOf(false) }
    val layer = rememberGraphicsLayer()
    LaunchedEffect(Unit) {
        try {
            createVideo(count) { index ->
                val photo = photos.getOrNull(index)
                val next = Slide(index, photo?.load(), photo?.let { checkNotNull(it.age) })
                withContext(Dispatchers.Main) {
                    slide = next
                    next.recorded.await()
                    layer.toImageBitmap()
                }
            }
            onDismiss()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    // Record one portrait-sized frame per request, independent of device insets,
    // text scaling and window size. Never draw this layer over the live card.
    slide?.let { frame ->
        val density = Density(VideoWidth / 375f)
        CompositionLocalProvider(LocalDensity provides density) {
            Box(
                Modifier.requiredSize(with(density) { VideoWidth.toDp() }, with(density) { VideoHeight.toDp() })
                    .clearAndSetSemantics {}
                    .drawWithContent {
                        layer.record { this@drawWithContent.drawContent() }
                        frame.recorded.complete(Unit)
                    }
            ) {
                if (frame.age != null) {
                    BirthdayCard(
                        name, frame.age, frame.portrait, scene, Modifier.fillMaxSize(),
                        isVideo = true,
                    )
                } else {
                    EndingCard(name, scene)
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            if (failed) {
                Text(stringResource(Res.string.error_video))
            } else {
                val current = (slide?.index ?: 0) + 1
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(Res.string.creating_video, current, count))
                    LinearProgressIndicator(progress = { current.toFloat() / count })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (failed) Res.string.ok else Res.string.cancel))
            }
        },
    )
}

@Composable
private fun EndingCard(name: String, scene: BirthdayScene) {
    Box(Modifier.fillMaxSize().background(scene.background), contentAlignment = Alignment.Center) {
        Image(painterResource(scene.art), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(
            Modifier.padding(start = 48.dp, end = 48.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(Res.drawable.leftSwirls), null)
                Image(painterResource(Res.drawable.heart), null)
                Image(painterResource(Res.drawable.rightSwirls), null)
            }
            Text(
                stringResource(Res.string.video_ending, name.trim()),
                color = Navy,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 34.sp),
            )
            Image(painterResource(Res.drawable.nanit), null, Modifier.size(118.dp, 40.dp))
        }
    }
}
