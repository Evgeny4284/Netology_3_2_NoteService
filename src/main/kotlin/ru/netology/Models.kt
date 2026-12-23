package ru.netology

interface Identifiable {
    val id: Int
}

data class Note(
    override val id: Int = 0,
    val title: String = "",
    val text: String = ""
) : Identifiable

data class Comment(
    override val id: Int = 0,
    val noteId: Int = 0,
    val text: String = "",
    val isDeleted: Boolean = false
) : Identifiable