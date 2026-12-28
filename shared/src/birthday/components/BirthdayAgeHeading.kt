package org.bb.happybirthday.birthday.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.bb.happybirthday.birthday.Age
import org.bb.happybirthday.common.Navy
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.age_months
import org.bb.happybirthday.resources.age_years
import org.bb.happybirthday.resources.birthday_heading
import org.bb.happybirthday.resources.leftSwirls
import org.bb.happybirthday.resources.num0
import org.bb.happybirthday.resources.num1
import org.bb.happybirthday.resources.num10
import org.bb.happybirthday.resources.num11
import org.bb.happybirthday.resources.num12
import org.bb.happybirthday.resources.num2
import org.bb.happybirthday.resources.num3
import org.bb.happybirthday.resources.num4
import org.bb.happybirthday.resources.num5
import org.bb.happybirthday.resources.num6
import org.bb.happybirthday.resources.num7
import org.bb.happybirthday.resources.num8
import org.bb.happybirthday.resources.num9
import org.bb.happybirthday.resources.rightSwirls
import org.bb.happybirthday.resources.video_age_heading
import org.bb.happybirthday.resources.video_years
import org.bb.happybirthday.resources.video_years_months
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun BirthdayAgeHeading(name: String, age: Age, modifier: Modifier, isVideo: Boolean = false) {
    val style = TextStyle(
        color = Navy,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        textGeometricTransform = TextGeometricTransform(scaleX = 0.95f),
        fontSize = 21.5.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.65).sp,
        textAlign = TextAlign.Center,
    )
    val autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = style.fontSize)
    val heading = if (isVideo) Res.string.video_age_heading else Res.string.birthday_heading
    val ageLabel = when {
        age.inMonths -> pluralStringResource(Res.plurals.age_months, age.value)
        !isVideo || age.remainingMonths == 0 -> pluralStringResource(Res.plurals.age_years, age.value)
        else -> stringResource(
            Res.string.video_years_months,
            pluralStringResource(Res.plurals.video_years, age.value),
            age.remainingMonths,
            pluralStringResource(Res.plurals.age_months, age.remainingMonths),
        )
    }
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(heading, name.trim().uppercase()),
            modifier = Modifier.fillMaxWidth(0.7f),
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            autoSize = autoSize,
        )
        Spacer(Modifier.height(7.dp))
        AgeNumber(age.value)
        Spacer(Modifier.height(15.dp))
        Text(
            ageLabel,
            modifier = if (isVideo) Modifier.fillMaxWidth(0.72f) else Modifier,
            style = style,
            maxLines = 1,
            autoSize = autoSize,
        )
    }
}

private val numbers = listOf(
    Res.drawable.num0, Res.drawable.num1, Res.drawable.num2, Res.drawable.num3,
    Res.drawable.num4, Res.drawable.num5, Res.drawable.num6, Res.drawable.num7,
    Res.drawable.num8, Res.drawable.num9, Res.drawable.num10, Res.drawable.num11,
    Res.drawable.num12,
)

@Composable
private fun AgeNumber(value: Int) {
    val digits = numbers.getOrNull(value)?.let { listOf(it) }
        ?: value.toString().map { numbers[it.digitToInt()] }
    val size = when {
        value < 10 -> 1F
        value < 100 -> 1F * 0.86f
        else -> 0.73f
    }
    val swirl = Modifier.offset(y = 3.dp * size).size(52.dp * size, 45.dp * size)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(21.dp * size),
    ) {
        Image(painterResource(Res.drawable.leftSwirls), null, swirl)
        Row(verticalAlignment = Alignment.CenterVertically) {
            digits.forEachIndexed { index, digit ->
                Image(
                    painterResource(digit), if (index == 0) value.toString() else null,
                    Modifier.height(88.dp * size), contentScale = ContentScale.FillHeight,
                )
            }
        }
        Image(painterResource(Res.drawable.rightSwirls), null, swirl)
    }
}
