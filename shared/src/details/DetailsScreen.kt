package org.bb.happybirthday.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.bb.happybirthday.common.Plum
import org.bb.happybirthday.details.components.DateDialog
import org.bb.happybirthday.details.components.DetailsForm
import org.bb.happybirthday.details.components.DetailsImage
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.birthday_title
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailsScreen(
    state: DetailsUiState,
    onEdit: (BirthdayDetails) -> Unit,
    onEditPhoto: () -> Unit,
    onShowBirthday: () -> Unit,
) {
    val details = state.details ?: return
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = details.birthday)
    val dateFormatter = remember { DatePickerDefaults.dateFormatter() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.birthday_title),
            color = Plum,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        DetailsImage(
            bitmap = state.image,
            busy = state.changingPhoto,
            onEdit = onEditPhoto,
        )
        Spacer(Modifier.height(15.dp))
        DetailsForm(
            name = details.name,
            onNameChange = { onEdit(details.copy(name = it)) },
            date = dateFormatter.formatDate(details.birthday, datePickerState.locale),
            onChooseDate = {
                focusManager.clearFocus()
                datePickerState.selectedDateMillis = details.birthday
                details.birthday?.let { datePickerState.displayedMonthMillis = it }
                showDatePicker = true
            },
            onShowBirthday = {
                focusManager.clearFocus()
                onShowBirthday()
            },
        )
    }
    if (showDatePicker) {
        DateDialog(
            state = datePickerState,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                onEdit(details.copy(birthday = it))
                showDatePicker = false
            },
        )
    }
}
