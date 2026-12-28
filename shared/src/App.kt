package org.bb.happybirthday

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.ui.NavDisplay
import org.bb.happybirthday.birthday.BirthdayScreen
import org.bb.happybirthday.common.BirthdayTheme
import org.bb.happybirthday.common.Destination
import org.bb.happybirthday.common.EditPhotoDialog
import org.bb.happybirthday.common.goBack
import org.bb.happybirthday.common.showBirthday
import org.bb.happybirthday.details.DetailsScreen
import org.bb.happybirthday.details.DetailsStore
import org.bb.happybirthday.details.DetailsViewModel
import org.bb.happybirthday.details.capturePhoto
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.ok
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.stringResource

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    BirthdayTheme {
        val model = viewModel { DetailsViewModel(DetailsStore()) }
        val state by model.state.collectAsStateWithLifecycle()
        val backStack = rememberSerializable(serializer = NavBackStackSerializer<Destination>()) {
            NavBackStack(Destination.Details)
        }
        var showPhotoOptions by rememberSaveable { mutableStateOf(false) }
        NavDisplay(
            backStack = backStack,
            onBack = {},
            entryProvider = entryProvider {
                entry(Destination.Details) {
                    DetailsScreen(
                        state = state,
                        onEdit = model::edit,
                        onEditPhoto = { showPhotoOptions = true },
                        onShowBirthday = backStack::showBirthday,
                    )
                }
                entry(Destination.Birthday) {
                    // A restored stack can arrive before the saved details have loaded.
                    val details = state.details ?: return@entry
                    if (details.birthday == null) {
                        LaunchedEffect(Unit) { backStack.goBack() }
                        return@entry
                    }
                    BirthdayScreen(
                        name = details.name,
                        birthday = details.birthday,
                        image = state.image,
                        photos = state.photos,
                        changingPhoto = state.changingPhoto,
                        onEditPhoto = { showPhotoOptions = true },
                        onBack = backStack::goBack,
                    )
                }

            },
        )
        if (showPhotoOptions) {
            EditPhotoDialog(
                photoCount = state.photos.size,
                onChoose = model::choosePhoto,
                onCapture = if (capturePhoto != null) model::takePhoto else null,
                onRemove = model::removePhoto,
                onDismiss = { showPhotoOptions = false },
            )
        }
        state.error?.let { message ->
            AlertDialog(
                onDismissRequest = model::clearError,
                text = { Text(stringResource(message)) },
                confirmButton = {
                    TextButton(onClick = model::clearError) { Text(stringResource(Res.string.ok)) }
                },
            )
        }
    }
}
