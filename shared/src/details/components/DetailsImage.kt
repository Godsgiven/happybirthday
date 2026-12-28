package org.bb.happybirthday.details.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.bb.happybirthday.common.FieldBackground
import org.bb.happybirthday.common.Violet
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.camera
import org.bb.happybirthday.resources.faceLogo
import org.bb.happybirthday.resources.partyHat
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DetailsImage(
    bitmap: ImageBitmap?,
    busy: Boolean,
    onEdit: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    Box(contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(Res.drawable.faceLogo),
            contentDescription = null,
            modifier = Modifier.requiredSize(320.dp, 164.dp),
        )
        Box(
            modifier = Modifier
                .size(150.dp, 164.dp)
                .clickable(enabled = !busy, role = Role.Button) {
                    focusManager.clearFocus()
                    onEdit()
                },
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.offset(y = 9.dp).size(126.dp).clip(CircleShape),
                )
            }
            Image(
                painter = painterResource(Res.drawable.partyHat),
                contentDescription = null,
                modifier = Modifier.requiredSize(320.dp, 164.dp),
            )
            val badge = Modifier.offset(x = 49.dp, y = 56.dp)
                .size(36.dp)
                .background(Violet, CircleShape)
            if (busy) {
                CircularProgressIndicator(
                    modifier = badge.padding(9.dp),
                    color = FieldBackground,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.camera),
                    contentDescription = null,
                    tint = FieldBackground,
                    modifier = badge.padding(start = 9.dp, top = 8.dp, end = 4.dp, bottom = 6.dp)
                )
            }
        }
    }
}