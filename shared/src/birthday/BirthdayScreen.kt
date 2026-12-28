package org.bb.happybirthday.birthday

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.bb.happybirthday.birthday.components.BirthdayAgeHeading
import org.bb.happybirthday.birthday.components.BirthdayFaceImage
import org.bb.happybirthday.common.Blue
import org.bb.happybirthday.common.BlueAccent
import org.bb.happybirthday.common.Gold
import org.bb.happybirthday.common.GoldAccent
import org.bb.happybirthday.common.Mint
import org.bb.happybirthday.common.MintAccent
import org.bb.happybirthday.common.Navy
import org.bb.happybirthday.common.PrimaryButton
import org.bb.happybirthday.details.BirthdayPhoto
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.back
import org.bb.happybirthday.resources.bgElephant
import org.bb.happybirthday.resources.bgFox
import org.bb.happybirthday.resources.bgPelican
import org.bb.happybirthday.resources.camera
import org.bb.happybirthday.resources.create_video
import org.bb.happybirthday.resources.edit_face_picture
import org.bb.happybirthday.resources.nanit
import org.bb.happybirthday.resources.nanit_logo
import org.bb.happybirthday.resources.share
import org.bb.happybirthday.resources.video
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.sqrt

enum class BirthdayScene(val art: DrawableResource, val background: Color, val accent: Color) {
    Elephant(Res.drawable.bgElephant, Gold, GoldAccent),
    Fox(Res.drawable.bgFox, Mint, MintAccent),
    Pelican(Res.drawable.bgPelican, Blue, BlueAccent),
}

@Composable
@Preview
internal fun BirthdayScreen(
    name: String = "Name",
    birthday: Long = 1780000000000,
    image: ImageBitmap? = null,
    photos: List<BirthdayPhoto> = emptyList(),
    changingPhoto: Boolean = false,
    onEditPhoto: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val birthdayScene = rememberSaveable { BirthdayScene.entries.random() }
    val age = currentAge(birthday)
    val layer = rememberGraphicsLayer()
    val share = rememberShareAction(layer)
    var creating by remember { mutableStateOf(false) }
    val enabled = !changingPhoto && !creating
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(birthdayScene.background),
        contentAlignment = Alignment.Center,
    ) {
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val topPadding = maxOf(20.dp, insets.calculateTopPadding())
        val diameter = minOf(228.dp, (maxWidth - 100.dp).coerceAtLeast(80.dp))
        val stroke = diameter * (7f / 228)
        val bottomPadding = maxOf(20.dp, insets.calculateBottomPadding())
        val pictureCenter = PhotoBottom + diameter / 2
        // The center of the badge lies on the centerline of the ring at 45 degrees.
        val diagonal = (diameter - stroke) / (2f * sqrt(2f))

        // Keep the original portrait composition on wide windows. Crop the sides on tall phones.
        BirthdayCard(
            name, age, image, birthdayScene,
            modifier = Modifier.widthIn(max = maxHeight * (375f / 667)).fillMaxSize()
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                },
            diameter = diameter,
            topPadding = topPadding,
        )

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 4.dp, top = topPadding + 4.dp),
        ) {
            Icon(
                painterResource(Res.drawable.back),
                stringResource(Res.string.back),
                tint = Navy
            )
        }
        // The GB image shouldn't overlap camera button.
        IconButton(
            onClick = onEditPhoto,
            enabled = enabled,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = diagonal, y = 24.dp - pictureCenter - diagonal)
                .size(48.dp),
        ) {
            Icon(
                painterResource(Res.drawable.camera),
                stringResource(Res.string.edit_face_picture),
                tint = Color.White,
                modifier = Modifier
                    .size(36.dp)
                    .background(birthdayScene.accent, CircleShape)
                    .padding(start = 9.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (photos.isEmpty()) maxOf(53.dp, bottomPadding) else bottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton(
                modifier = Modifier,
                enabled = enabled,
                image = Res.drawable.share,
                onClick = share,
            )
            if (photos.isNotEmpty()) {
                PrimaryButton(
                    modifier = Modifier,
                    enabled = enabled,
                    image = Res.drawable.video,
                    label = Res.string.create_video,
                    color = Navy,
                    onClick = { creating = true },
                )
            }
        }
        if (creating) {
            SlideshowExport(name, birthdayScene, photos) { creating = false }
        }
    }
}

private val PhotoBottom = 186.dp

@Composable
internal fun BirthdayCard(
    name: String,
    age: Age,
    image: ImageBitmap?,
    scene: BirthdayScene,
    modifier: Modifier,
    diameter: Dp = 228.dp,
    topPadding: Dp = 20.dp,
    isVideo: Boolean = false,
) {
    Box(modifier.background(scene.background), contentAlignment = Alignment.BottomCenter) {
        BirthdayFaceImage(
            image, scene, diameter * (7f / 228),
            Modifier.padding(bottom = PhotoBottom).size(diameter),
        )
        // The animal illustration overlaps the portrait, but never the controls.
        Image(painterResource(scene.art), null, contentScale = ContentScale.Crop)
        BirthdayAgeHeading(
            name, age,
            Modifier.fillMaxSize().padding(top = topPadding, bottom = PhotoBottom + diameter),
            isVideo = isVideo,
        )
        Image(
            painterResource(Res.drawable.nanit),
            stringResource(Res.string.nanit_logo),
            Modifier.padding(bottom = 146.dp),
        )
    }
}
