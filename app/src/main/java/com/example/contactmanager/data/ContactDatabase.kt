package com.example.contactmanager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class ContactGroupConverter {
    @TypeConverter
    fun fromGroup(group: ContactGroup): String = group.name

    @TypeConverter
    fun toGroup(value: String): ContactGroup = ContactGroup.fromName(value)
}

@Database(entities = [Contact::class], version = 1, exportSchema = false)
@TypeConverters(ContactGroupConverter::class)
abstract class ContactDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: ContactDatabase? = null

        fun getInstance(context: Context): ContactDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ContactDatabase::class.java,
                    "contact_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
