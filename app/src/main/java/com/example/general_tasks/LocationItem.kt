package com.example.general_tasks

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Stores the data for one location.
@Parcelize
data class LocationItem(
    val name: String,
    val place: String,
    val lastVisitDate: String,
    val rating: Float,
    val imageResId: Int,
    val isFavourite: Boolean
) : Parcelable