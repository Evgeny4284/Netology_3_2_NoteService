package ru.netology

abstract class CrudService<T : Identifiable> {
    protected val items = mutableListOf<T>()

    fun get(): List<T> = items.toList()

    fun getById(id: Int): T {
        return items.find { it.id == id }
            ?: throw NoSuchElementException("Элемент с id $id не найден")
    }
}