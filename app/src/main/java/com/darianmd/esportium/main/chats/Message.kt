package com.darianmd.esportium.main.chats

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Message(
    //Variables del mensaje
    val text: String = "",
    val senderId: String = "",
    val senderName: String = "",
    //Pilla tiempo actual
    @ServerTimestamp
    val timestamp: Date? = null
)