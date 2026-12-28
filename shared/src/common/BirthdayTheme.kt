package org.bb.happybirthday.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.fredoka
import org.jetbrains.compose.resources.Font

private val BirthdayColorScheme = lightColorScheme(
    primary = Violet,
    background = BirthdayBackground,
    onBackground = Plum,
)

@Composable
internal fun BirthdayTheme(content: @Composable () -> Unit) {
    val fredoka = FontFamily(
        Font(Res.font.fredoka),
        Font(Res.font.fredoka, FontWeight.Medium),
        Font(Res.font.fredoka, FontWeight.SemiBold),
    )
    val typography = MaterialTheme.typography.copy(
        headlineLarge = TextStyle(
            fontFamily = fredoka,
            fontWeight = FontWeight.SemiBold,
            fontSize = 38.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = fredoka,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
        ),
        bodyLarge = TextStyle(fontFamily = fredoka, fontSize = 17.sp),
    )

    MaterialTheme(
        colorScheme = BirthdayColorScheme,
        typography = typography,
        content = content,
    )
}
