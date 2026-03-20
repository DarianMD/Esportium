package com.darianmd.esportium.main.services

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Service(
    //Variables servicio
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val place: String = "",
    val location: String = "",
    val price: String = "",
    val contact: String = "",
    val creatorId: String = "",
    //Tiempo actual
    @ServerTimestamp
    val createdAt: Date? = null
)