package ru.netology

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NoteServiceTest {

    @Before
    fun setUp() {
        NoteService.clear()
    }

    @Test
    fun add_shouldAssignIdAndSaveNote() {
        val note = NoteService.add(
            Note(title = "Первая заметка", text = "Текст заметки")
        )

        assertEquals(1, note.id)
        assertEquals(listOf(note), NoteService.get())
        assertEquals(note, NoteService.getById(note.id))
    }

    @Test
    fun edit_shouldUpdateExistingNote() {
        val note = NoteService.add(
            Note(title = "Старый заголовок", text = "Старый текст")
        )
        val updatedNote = note.copy(
            title = "Новый заголовок",
            text = "Новый текст"
        )

        val result = NoteService.edit(updatedNote)

        assertTrue(result)
        assertEquals(updatedNote, NoteService.getById(note.id))
    }

    @Test
    fun delete_shouldRemoveNote() {
        val note = NoteService.add(Note(title = "Заметка"))

        val result = NoteService.delete(note.id)

        assertTrue(result)
        assertTrue(NoteService.get().isEmpty())
    }

    @Test(expected = NoSuchElementException::class)
    fun getById_shouldThrowForMissingNote() {
        NoteService.getById(999)
    }

    @Test(expected = NoSuchElementException::class)
    fun edit_shouldThrowForMissingNote() {
        NoteService.edit(
            Note(id = 999, title = "Несуществующая заметка")
        )
    }

    @Test(expected = NoSuchElementException::class)
    fun delete_shouldThrowForMissingNote() {
        NoteService.delete(999)
    }
}