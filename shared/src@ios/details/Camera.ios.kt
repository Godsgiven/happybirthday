package org.bb.happybirthday.details

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.openCameraPicker

internal actual val capturePhoto: (suspend (PlatformFile) -> Boolean)? = { destination ->
    FileKit.openCameraPicker(destinationFile = destination) != null
}
