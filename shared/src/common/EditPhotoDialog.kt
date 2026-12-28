package org.bb.happybirthday.common

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.add_photo_hint
import org.bb.happybirthday.resources.cancel
import org.bb.happybirthday.resources.choose_from_gallery
import org.bb.happybirthday.resources.face_picture
import org.bb.happybirthday.resources.photos_saved
import org.bb.happybirthday.resources.remove_picture
import org.bb.happybirthday.resources.take_photo
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditPhotoDialog(
    photoCount: Int,
    onChoose: () -> Unit,
    onCapture: (() -> Unit)?,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.face_picture)) },
        text = {
            Column {
                if (photoCount > 0) {
                    Text(pluralStringResource(Res.plurals.photos_saved, photoCount, photoCount))
                }
                Text(stringResource(Res.string.add_photo_hint))
                TextButton(onClick = {
                    onDismiss()
                    onChoose()
                }) {
                    Text(stringResource(Res.string.choose_from_gallery))
                }
                if (onCapture != null) {
                    TextButton(onClick = {
                        onDismiss()
                        onCapture()
                    }) {
                        Text(stringResource(Res.string.take_photo))
                    }
                }
                if (photoCount > 0) {
                    TextButton(onClick = {
                        onDismiss()
                        onRemove()
                    }) {
                        Text(stringResource(Res.string.remove_picture))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        },
    )
}