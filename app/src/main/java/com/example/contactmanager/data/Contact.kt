package com.example.contactmanager.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ContactGroup(val displayName: String) {
    FRIENDS("Друзья"),
    FAMILY("Семья"),
    WORK("Работа"),
    OTHER("Другие");

    companion object {
        fun fromName(name: String): ContactGroup =
            entries.find { it.name == name } ?: OTHER
    }
}

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    @ColumnInfo(name = "contact_group")
    val group: ContactGroup = ContactGroup.OTHER
)
