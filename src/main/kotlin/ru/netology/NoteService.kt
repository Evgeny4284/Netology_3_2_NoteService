package ru.netology

object NoteService : CrudService<Note>() {
    private val comments = mutableListOf<Comment>()
    private var nextNoteId = 1
    private var nextCommentId = 1

    fun add(note: Note): Note {
        val newNote = note.copy(id = nextNoteId++)
        items += newNote
        return newNote
    }

    fun delete(noteId: Int): Boolean {
        val note = getById(noteId)

        for (index in comments.indices) {
            val comment = comments[index]
            if (comment.noteId == noteId && !comment.isDeleted) {
                comments[index] = comment.copy(isDeleted = true)
            }
        }

        return items.remove(note)
    }

    fun edit(note: Note): Boolean {
        getById(note.id)

        val index = items.indexOfFirst { it.id == note.id }
        items[index] = note.copy()
        return true
    }

    fun createComment(noteId: Int, comment: Comment): Comment {
        getById(noteId)

        val newComment = comment.copy(
            id = nextCommentId++,
            noteId = noteId,
            isDeleted = false
        )
        comments += newComment
        return newComment
    }

    fun deleteComment(commentId: Int): Boolean {
        val comment = findCommentById(commentId)
        check(!comment.isDeleted) {
            "Комментарий с id $commentId уже удалён"
        }

        replaceComment(comment.copy(isDeleted = true))
        return true
    }

    fun editComment(commentId: Int, text: String): Comment {
        val comment = findCommentById(commentId)
        check(!comment.isDeleted) {
            "Нельзя редактировать удалённый комментарий с id $commentId"
        }

        val updatedComment = comment.copy(text = text)
        replaceComment(updatedComment)
        return updatedComment
    }

    fun getComments(noteId: Int): List<Comment> {
        getById(noteId)

        return comments.filter {
            it.noteId == noteId && !it.isDeleted
        }
    }

    fun restoreComment(commentId: Int): Boolean {
        val comment = findCommentById(commentId)
        getById(comment.noteId)

        check(comment.isDeleted) {
            "Комментарий с id $commentId не был удалён"
        }

        replaceComment(comment.copy(isDeleted = false))
        return true
    }

    fun clear() {
        items.clear()
        comments.clear()
        nextNoteId = 1
        nextCommentId = 1
    }

    private fun findCommentById(commentId: Int): Comment {
        return comments.find { it.id == commentId }
            ?: throw NoSuchElementException(
                "Комментарий с id $commentId не найден"
            )
    }

    private fun replaceComment(comment: Comment) {
        val index = comments.indexOfFirst { it.id == comment.id }
        comments[index] = comment
    }
}