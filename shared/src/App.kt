package org.bb.happybirthday

import androidx.compose.runtime.Composable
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
import org.bb.happybirthday.common.BirthdayTheme
import org.bb.happybirthday.common.Destination
import org.bb.happybirthday.details.DetailsScreen
import org.bb.happybirthday.details.DetailsStore
import org.bb.happybirthday.details.DetailsViewModel
import org.jetbrains.compose.reload.DevelopmentEntryPoint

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
                        state = state
                    )
                }
            },
        )
    }
}
