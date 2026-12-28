package org.bb.happybirthday.birthday

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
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
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.back
import org.bb.happybirthday.resources.bgElephant
import org.bb.happybirthday.resources.bgFox
import org.bb.happybirthday.resources.bgPelican
import org.bb.happybirthday.resources.nanit
import org.bb.happybirthday.resources.nanit_logo
import org.bb.happybirthday.resources.share
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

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
    changingPhoto: Boolean = false,
    onBack: () -> Unit = {},
) {
    val birthdayScene = rememberSaveable { BirthdayScene.entries.random() }
    val age = ageOn(pickerDate(birthday), Clock.System.todayIn(TimeZone.currentSystemDefault()))
    val layer = rememberGraphicsLayer()
    // val share = rememberShareAction(layer)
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
        val bottomPadding = maxOf(53.dp, insets.calculateBottomPadding())
        val photoBottom = bottomPadding + 133.dp

        Box(contentAlignment = Alignment.BottomCenter) {
            BirthdayFaceImage(
                image,
                birthdayScene,
                stroke,
                Modifier
                    .padding(bottom = 186.dp)
                    .size(diameter)
            )
            // The GB image overlap BirthdayFaceImage.
            Image(
                painterResource(birthdayScene.art),
                null,
                contentScale = ContentScale.Crop,
            )
            BirthdayAgeHeading(
                name,
                age,
                Modifier
                    .fillMaxSize()
                    .padding(top = topPadding, bottom = photoBottom + diameter),
            )
        }

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 4.dp, top = topPadding + 4.dp),
        ) {
            Icon(painterResource(Res.drawable.back), stringResource(Res.string.back), tint = Navy)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter),
        ) {

            Image(
                painterResource(Res.drawable.nanit),
                stringResource(Res.string.nanit_logo),
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 53.dp)
            )
            PrimaryButton(
                modifier = Modifier
                    .padding(bottom = 53.dp),
                enabled = !changingPhoto,
                image = Res.drawable.share,
                onClick = {},
            )
        }
    }
}
