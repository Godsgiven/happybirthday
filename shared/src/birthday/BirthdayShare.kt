package org.bb.happybirthday.birthday

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.birthday_card_filename
import org.bb.happybirthday.resources.error_share_picture
import org.bb.happybirthday.resources.ok
import org.jetbrains.compose.resources.stringResource

internal expect suspend fun shareCard(bitmap: ImageBitmap, filename: String)

@Composable
internal fun rememberShareAction(layer: GraphicsLayer): () -> Unit {
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val filename = stringResource(Res.string.birthday_card_filename)
    if (failed) {
        AlertDialog(
            onDismissRequest = { failed = false },
            text = { Text(stringResource(Res.string.error_share_picture)) },
            confirmButton = { TextButton(onClick = { failed = false }) { Text(stringResource(Res.string.ok)) } },
        )
    }
    return {
        if (!sharing) scope.launch {
            sharing = true
            try {
                shareCard(layer.toImageBitmap(), filename)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                print(error)
                failed = true
            } finally {
                sharing = false
            }
        }
    }
}
