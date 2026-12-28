package org.bb.happybirthday.details.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.bb.happybirthday.common.FieldBackground
import org.bb.happybirthday.common.FieldBorder
import org.bb.happybirthday.common.Hint
import org.bb.happybirthday.common.Lavender
import org.bb.happybirthday.common.MutedPlum
import org.bb.happybirthday.common.Plum
import org.bb.happybirthday.common.Violet
import org.bb.happybirthday.resources.Res
import org.bb.happybirthday.resources.birthday_label
import org.bb.happybirthday.resources.birthday_placeholder
import org.bb.happybirthday.resources.calendar
import org.bb.happybirthday.resources.gift
import org.bb.happybirthday.resources.name_label
import org.bb.happybirthday.resources.name_placeholder
import org.bb.happybirthday.resources.person
import org.bb.happybirthday.resources.show_birthday_screen
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val FieldShape = RoundedCornerShape(16.dp)

@Composable
internal fun DetailsForm(
    name: String,
    onNameChange: (String) -> Unit,
    date: String?,
    onChooseDate: () -> Unit,
    onShowBirthday: () -> Unit,
) {
    val nameLabel = stringResource(Res.string.name_label)
    val birthdayLabel = stringResource(Res.string.birthday_label)
    Column(
        modifier = Modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth(),
    ) {
        Text(nameLabel, color = Plum, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = nameLabel },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            placeholder = { Text(stringResource(Res.string.name_placeholder), color = Hint) },
            leadingIcon = { Icon(painterResource(Res.drawable.person), null, tint = Violet) },
            shape = FieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Plum,
                unfocusedTextColor = Plum,
                focusedContainerColor = FieldBackground,
                unfocusedContainerColor = FieldBackground,
                unfocusedBorderColor = FieldBorder,
            ),
        )
        Spacer(Modifier.height(16.dp))
        Text(birthdayLabel, color = Plum, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Surface(
            onClick = onChooseDate,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    role = Role.Button
                    contentDescription = birthdayLabel
                },
            color = FieldBackground,
            shape = FieldShape,
            border = BorderStroke(1.dp, FieldBorder),
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(Res.drawable.calendar), null, tint = Violet)
                Spacer(Modifier.width(16.dp))
                Text(
                    date ?: stringResource(Res.string.birthday_placeholder),
                    color = if (date == null) Hint else Plum,
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        // TODO: replace with PrimaryButton()
        Button(
            onClick = onShowBirthday,
            enabled = name.isNotBlank() && date != null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = Lavender,
                disabledContentColor = MutedPlum,
            ),
        ) {
            Icon(painterResource(Res.drawable.gift), null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(Res.string.show_birthday_screen), style = MaterialTheme.typography.titleMedium)
        }
    }
}
