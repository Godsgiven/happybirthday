package org.bb.happybirthday.birthday.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import org.bb.happybirthday.birthday.BirthdayScene
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.baby
import org.bb.happybirthday.resources.baby_photo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BirthdayFaceImage(
    bitmap: ImageBitmap?,
    birthdayScene: BirthdayScene,
    stroke: Dp,
    modifier: Modifier
) {
    Box(
        modifier
            .clip(CircleShape)
            .background(birthdayScene.accent.copy(alpha = 0.36f))
            .border(stroke, birthdayScene.accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap == null) {
            Icon(
                painterResource(Res.drawable.baby), null,
                modifier = Modifier.fillMaxSize(0.49f), tint = birthdayScene.accent,
            )
        } else {
            Image(
                bitmap, stringResource(Res.string.baby_photo),
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
            )
        }
    }
}