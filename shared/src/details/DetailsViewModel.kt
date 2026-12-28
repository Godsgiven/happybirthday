package org.bb.happybirthday.details

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

internal data class DetailsUiState(
    val details: BirthdayDetails? = null,
    val image: ImageBitmap? = null,
    val changingPhoto: Boolean = true,
    val error: StringResource? = null,
)

internal class DetailsViewModel(private val store: DetailsStore) : ViewModel() {
    private val current = MutableStateFlow(DetailsUiState())
    val state = current.asStateFlow()

    init {
        viewModelScope.launch {
            if (current.value.details == null) {
                current.update { it.copy(details = BirthdayDetails()) }
            }
            current.update { it.copy(changingPhoto = false) }
        }
    }
}
