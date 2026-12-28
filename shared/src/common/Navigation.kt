package org.bb.happybirthday.common

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal enum class Destination : NavKey { Details, Birthday }

internal fun NavBackStack<Destination>.showBirthday() {
    if (last() == Destination.Details) add(Destination.Birthday)
}

internal fun NavBackStack<Destination>.goBack() {
    if (size > 1) removeAt(lastIndex)
}