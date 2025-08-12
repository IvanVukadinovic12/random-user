package com.randomuser.app.ui.utils

import androidx.compose.foundation.lazy.LazyListState
import com.randomuser.app.core.constants.StringConstants
import com.randomuser.app.domain.models.UserDomain
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun LazyListState.shouldLoadMore(threshold: Int = 5): Boolean {
    val layoutInfo = this.layoutInfo
    val totalItemsNumber = layoutInfo.totalItemsCount
    val lastVisibleItemIndex = (layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) + 1
    return lastVisibleItemIndex > (totalItemsNumber - threshold)
}

fun String.capitalizeFirstChar(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

fun String.formatApiDate(): String {
    return try {
        val inputFormat = SimpleDateFormat(StringConstants.DATE_FORMAT_INPUT, Locale.getDefault())
        val outputFormat = SimpleDateFormat(StringConstants.DATE_FORMAT_OUTPUT, Locale.getDefault())
        val date = inputFormat.parse(this)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        this
    }
}

val UserDomain.fullName: String
    get() = "$firstName $lastName"

val UserDomain.locationText: String
    get() = "${address.city}, ${address.country}"

val UserDomain.ageAndGenderText: String
    get() = "$age years old • ${gender.capitalizeFirstChar()}"

val UserDomain.fullAddress: String
    get() = "${address.street}\n${address.city}, ${address.state}\n${address.country} ${address.postcode}"

val UserDomain.personalInfo: String
    get() = "Nationality: $nationality\nDate of Birth: ${dateOfBirth.formatApiDate()}\nRegistered: ${registeredDate.formatApiDate()}"
