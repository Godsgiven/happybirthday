package org.bb.happybirthday

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.vinceglb.filekit.FileKit
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.app_name
import org.jetbrains.compose.resources.stringResource
import java.io.File

fun main() {
    val home = File(System.getProperty("user.home"), ".happybirthday")
    FileKit.init(filesDir = home, cacheDir = File(home, "cache"))
    application {
        Window(onCloseRequest = ::exitApplication, title = stringResource(Res.string.app_name)) {
            App()
        }
    }
}