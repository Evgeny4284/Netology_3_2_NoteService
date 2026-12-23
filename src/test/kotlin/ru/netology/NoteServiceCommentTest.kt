package ru.netology

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NoteServiceCommentTest {

    @Before
    fun setUp() {
        NoteService.clear()
    }

    private fun addNote(): Note {
        return NoteService.add(
            Note(title = "Заметка", text = "Текст заметки")
        )
    }

    private fun addComment(noteId: Int): Comment {
        return NoteService.createComment(
            noteId = noteId,
            comment = Comment(text = "Тестовый комментарий")
        )
    }

    @Test
    fun createComment_shouldSaveComment() {
        val note = addNote()

        val comment = addComment(note.id)

        assertEquals(1, comment.id)
        assertEquals(note.id, comment.noteId)
        assertEquals(listOf(comment), NoteService.getComments(note.id))
    }

    @Test
    fun getComments_shouldReturnOnlyActiveCommentsOfRequestedNote() {
        val firstNote = addNote()
        val secondNote = addNote()
        val firstComment = addComment(firstNote.id)
        val deletedComment = addComment(firstNote.id)
        addComment(secondNote.id)
        NoteService.deleteComment(deletedComment.id)

        val result = NoteService.getComments(firstNote.id)

        assertEquals(listOf(firstComment), result)
    }

    @Test
    fun editComment_shouldUpdateText() {
        val note = addNote()
        val comment = addComment(note.id)

        val updatedComment = NoteService.editComment(
            commentId = comment.id,
            text = "Новый текст"
        )

        assertEquals("Новый текст", updatedComment.text)
        assertEquals(
            listOf(updatedComment),
            NoteService.getComments(note.id)
        )
    }

    @Test
    fun deleteComment_shouldHideComment() {
        val note = addNote()
        val comment = addComment(note.id)

        val result = NoteService.deleteComment(comment.id)

        assertTrue(result)
        assertTrue(NoteService.getComments(note.id).isEmpty())
    }

    @Test
    fun restoreComment_shouldRestoreDeletedComment() {
        val note = addNote()
        val comment = addComment(note.id)
        NoteService.deleteComment(comment.id)

        val result = NoteService.restoreComment(comment.id)

        assertTrue(result)
        assertEquals(listOf(comment), NoteService.getComments(note.id))
    }

    @Test(expected = NoSuchElementException::class)
    fun createComment_shouldThrowForMissingNote() {
        NoteService.createComment(
            noteId = 999,
            comment = Comment(text = "Комментарий")
        )
    }

    @Test(expected = NoSuchElementException::class)
    fun getComments_shouldThrowForMissingNote() {
        NoteService.getComments(999)
    }

    @Test(expected = NoSuchElementException::class)
    fun deleteComment_shouldThrowForMissingComment() {
        NoteService.deleteComment(999)
    }

    @Test(expected = IllegalStateException::class)
    fun deleteComment_shouldThrowWhenAlreadyDeleted() {
        val note = addNote()
        val comment = addComment(note.id)
        NoteService.deleteComment(comment.id)

        NoteService.deleteComment(comment.id)
    }

    @Test(expected = IllegalStateException::class)
    fun editComment_shouldThrowForDeletedComment() {
        val note = addNote()
        val comment = addComment(note.id)
        NoteService.deleteComment(comment.id)

        NoteService.editComment(comment.id, "Новый текст")
    }

    @Test(expected = IllegalStateException::class)
    fun restoreComment_shouldThrowForActiveComment() {
        val note = addNote()
        val comment = addComment(note.id)

        NoteService.restoreComment(comment.id)
    }

    @Test(expected = NoSuchElementException::class)
    fun restoreComment_shouldThrowWhenParentNoteDeleted() {
        val note = addNote()
        val comment = addComment(note.id)
        NoteService.delete(note.id)

        NoteService.restoreComment(comment.id)
    }
}