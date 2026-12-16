package com.example.kharcha.data.backup

import android.util.Base64
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import com.example.kharcha.data.local.CustomCategoryEntity
import com.example.kharcha.data.local.ExpenseEntity
import com.example.kharcha.data.local.ExpensePhotoEntity
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH
import com.example.kharcha.data.photo.MAX_EXPENSE_PHOTO_BYTES
import com.example.kharcha.data.photo.isValidExpensePhoto
import java.io.Reader
import java.io.Writer
import java.util.Locale
import java.util.concurrent.TimeUnit

internal object BackupJson {
    private const val FORMAT = "kharcha-backup"
    private const val VERSION = 3L

    fun write(output: Writer, snapshot: BackupSnapshot) {
        with(JsonWriter(output)) {
            setIndent("  ")
            beginObject()
            name("format").value(FORMAT)
            name("version").value(VERSION)
            name("customCategories").beginArray()
            for (category in snapshot.customCategories) {
                beginObject()
                name("key").value(category.storageKey)
                name("name").value(category.name)
                name("archived").value(category.archived)
                endObject()
            }
            endArray()
            name("expenses").beginArray()
            for (expense in snapshot.expenses) {
                beginObject()
                name("id").value(expense.id.toLong())
                name("title").value(expense.title)
                name("amountInPaise").value(expense.amountInPaise)
                name("categoryKey").value(expense.categoryKey)
                name("expenseEpochDay").value(expense.expenseEpochDay)
                name("createdAtEpochMillis").value(expense.createdAtEpochMillis)
                endObject()
            }
            endArray()
            name("photos").beginArray()
            for (photo in snapshot.photos) {
                beginObject()
                name("expenseId").value(photo.expenseId.toLong())
                name("jpeg").value(Base64.encodeToString(photo.jpeg, Base64.NO_WRAP))
                endObject()
            }
            endArray()
            endObject()
            flush()
        }
    }

    fun read(input: Reader): BackupSnapshot = with(JsonReader(input)) {
        var format: String? = null
        var version: Long? = null
        var categories: List<CustomCategoryEntity>? = null
        var expenses: List<ExpenseEntity>? = null
        var photos: List<ExpensePhotoEntity>? = null
        readFields { field ->
            when (field) {
                "format" -> format = readString()
                "version" -> version = readInteger()
                "customCategories" -> categories = readArray { readCategory() }
                "expenses" -> expenses = readArray { readExpense() }
                "photos" -> photos = readArray { readPhoto() }
                else -> skipValue()
            }
        }
        require(format == FORMAT && peek() == JsonToken.END_DOCUMENT)

        val attachedPhotos = when (version) {
            1L -> emptyList()
            2L, VERSION -> requireNotNull(photos)
            else -> throw IllegalArgumentException("Unsupported backup version")
        }
        val snapshot = BackupSnapshot(requireNotNull(expenses), requireNotNull(categories), attachedPhotos)
        val keys = ExpenseCategory.defaults.map { it.storageKey }.toMutableSet()
        val names = ExpenseCategory.defaults.map { it.name.lowercase(Locale.ROOT) }.toMutableSet()
        require(snapshot.customCategories.all { keys.add(it.storageKey) && names.add(it.normalizedName) })
        val ids = mutableSetOf<Int>()
        require(snapshot.expenses.all { ids.add(it.id) && it.categoryKey in keys })
        val photoIds = mutableSetOf<Int>()
        require(snapshot.photos.all { it.expenseId in ids && photoIds.add(it.expenseId) })
        snapshot
    }

    private fun JsonReader.readPhoto(): ExpensePhotoEntity {
        var id: Long? = null
        var encodedPhoto: String? = null
        readFields { field ->
            when (field) {
                "expenseId" -> id = readInteger()
                "jpeg" -> encodedPhoto = readString()
                else -> skipValue()
            }
        }
        val expenseId = requireNotNull(id)
        val encoded = requireNotNull(encodedPhoto)
        require(expenseId in 1L..Int.MAX_VALUE.toLong() && encoded.length <= 4 * ((MAX_EXPENSE_PHOTO_BYTES + 2) / 3))
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)
        require(isValidExpensePhoto(bytes))
        return ExpensePhotoEntity(expenseId.toInt(), bytes)
    }

    private fun JsonReader.readCategory(): CustomCategoryEntity {
        var key: String? = null
        var label: String? = null
        var archived = false
        readFields { field ->
            when (field) {
                "key" -> key = readString()
                "name" -> label = readString()
                "archived" -> archived = nextBoolean()
                else -> skipValue()
            }
        }
        val storageKey = requireNotNull(key)
        val name = requireNotNull(label)
        require(storageKey.isNotBlank() && name.isNotBlank() && name.length <= MAX_CATEGORY_NAME_LENGTH)
        require(name == name.trim())
        return CustomCategoryEntity(storageKey, name, name.lowercase(Locale.ROOT), archived)
    }

    private fun JsonReader.readExpense(): ExpenseEntity {
        var id: Long? = null
        var title: String? = null
        var amount: Long? = null
        var categoryKey: String? = null
        var expenseDay: Long? = null
        var createdAt: Long? = null
        readFields { field ->
            when (field) {
                "id" -> id = readInteger()
                "title" -> title = readString()
                "amountInPaise" -> amount = readInteger()
                "categoryKey" -> categoryKey = readString()
                "expenseEpochDay" -> expenseDay = readInteger()
                "createdAtEpochMillis" -> createdAt = readInteger()
                else -> skipValue()
            }
        }
        val expenseId = requireNotNull(id)
        val expenseTitle = requireNotNull(title)
        val amountInPaise = requireNotNull(amount)
        val epochDay = requireNotNull(expenseDay)
        require(expenseId in 1L..Int.MAX_VALUE.toLong() && expenseTitle.isNotBlank() && amountInPaise > 0)
        require(TimeUnit.MILLISECONDS.toDays(TimeUnit.DAYS.toMillis(epochDay)) == epochDay)
        return ExpenseEntity(
            id = expenseId.toInt(),
            title = expenseTitle,
            amountInPaise = amountInPaise,
            categoryKey = requireNotNull(categoryKey),
            expenseEpochDay = epochDay,
            createdAtEpochMillis = requireNotNull(createdAt),
        )
    }

    private fun JsonReader.readFields(readField: (String) -> Unit) {
        val names = mutableSetOf<String>()
        beginObject()
        while (hasNext()) {
            val name = nextName()
            require(names.add(name))
            readField(name)
        }
        endObject()
    }

    private fun <T> JsonReader.readArray(readItem: () -> T): List<T> {
        beginArray()
        val items = buildList { while (hasNext()) add(readItem()) }
        endArray()
        return items
    }

    private fun JsonReader.readString(): String {
        require(peek() == JsonToken.STRING)
        return nextString()
    }

    private fun JsonReader.readInteger(): Long {
        require(peek() == JsonToken.NUMBER)
        return requireNotNull(nextString().toLongOrNull())
    }
}
