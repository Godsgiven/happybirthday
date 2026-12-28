package org.bb.happybirthday.details

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.div
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bb.happybirthday.birthday.currentAge
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.error_load_details
import org.bb.happybirthday.resources.error_load_picture
import org.bb.happybirthday.resources.error_open_picture
import org.bb.happybirthday.resources.error_remove_picture
import org.bb.happybirthday.resources.error_save_details
import org.bb.happybirthday.resources.error_take_photo
import org.jetbrains.compose.resources.StringResource

internal expect val capturePhoto: (suspend (PlatformFile) -> Boolean)?

internal data class DetailsUiState(
    val details: BirthdayDetails? = null,
    val photos: List<BirthdayPhoto> = emptyList(),
    val image: ImageBitmap? = null,
    val changingPhoto: Boolean = true,
    val error: StringResource? = null,
)

internal class DetailsViewModel(private val store: DetailsStore) : ViewModel() {
    private val current = MutableStateFlow(DetailsUiState())
    val state = current.asStateFlow()

    // Serialize writes and keep only the latest edit while a write is in progress.
    private val edits = Channel<BirthdayDetails>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            attempt(Res.string.error_load_details) {
                val details = store.loadDetails()
                current.update { it.copy(details = details) }
            }
            if (current.value.details == null) {
                current.update { it.copy(details = BirthdayDetails()) }
            }
            attempt(Res.string.error_load_picture) {
                showPhotos(store.photos())
            }
            current.update { it.copy(changingPhoto = false) }
        }
        viewModelScope.launch {
            for (details in edits) {
                attempt(Res.string.error_save_details) { store.saveDetails(details) }
            }
        }
    }

    fun edit(details: BirthdayDetails) {
        current.update { it.copy(details = details) }
        edits.trySend(details)
        if (details.birthday != null && current.value.photos.any { it.age == null }) {
            changePhoto(Res.string.error_save_details) { showPhotos(store.photos()) }
        }
    }

    fun choosePhoto() = changePhoto(Res.string.error_open_picture) {
        val source = FileKit.openFilePicker(FileKitType.Image) ?: return@changePhoto
        addPhoto(source)
    }

    fun takePhoto() = changePhoto(Res.string.error_take_photo) {
        val destination = FileKit.cacheDir / "birthday-camera.jpg"
        try {
            if (capturePhoto?.invoke(destination) == true) addPhoto(destination)
        } finally {
            destination.delete(mustExist = false)
        }
    }

    fun removePhoto() = changePhoto(Res.string.error_remove_picture) {
        val photos = current.value.photos
        store.removeImage(photos.lastOrNull() ?: return@changePhoto)
        showPhotos(photos.dropLast(1))
    }

    private suspend fun addPhoto(source: PlatformFile) {
        val age = current.value.details?.birthday?.let(::currentAge)
        showPhotos(current.value.photos + store.saveImage(source, age))
    }

    private suspend fun showPhotos(photos: List<BirthdayPhoto>) {
        val portrait = photos.lastOrNull()?.load()
        val birthday = current.value.details?.birthday
        val history = if (birthday != null && photos.any { it.age == null }) {
            store.fillMissingAges(photos, currentAge(birthday))
        } else {
            photos
        }
        current.update { it.copy(photos = history, image = portrait) }
    }

    private fun changePhoto(message: StringResource, action: suspend () -> Unit) {
        if (current.value.changingPhoto) return
        viewModelScope.launch {
            current.update { it.copy(changingPhoto = true) }
            try {
                attempt(message, action)
            } finally {
                current.update { it.copy(changingPhoto = false) }
            }
        }
    }

    fun clearError() {
        current.update { it.copy(error = null) }
    }

    private suspend fun attempt(message: StringResource, action: suspend () -> Unit) {
        try {
            action()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            current.update { it.copy(error = message) }
        }
    }
}
