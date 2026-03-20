package com.darianmd.esportium.main.chats

//Variables
data class Chat(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val creatorId: String = "",
    val members: List<String> = emptyList()
)