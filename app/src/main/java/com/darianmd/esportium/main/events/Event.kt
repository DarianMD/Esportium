package com.darianmd.esportium.main.events

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Event(
    //Variables del evento
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",
    val place: String = "",
    val creatorId: String = "",
    @ServerTimestamp
    val createdAt: Date? = null
)