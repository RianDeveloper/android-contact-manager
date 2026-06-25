package com.example.contactmanager

import android.app.Application
import com.example.contactmanager.data.ContactDatabase
import com.example.contactmanager.data.ContactRepository

class ContactManagerApp : Application() {
    val database by lazy { ContactDatabase.getInstance(this) }
    val repository by lazy { ContactRepository(database.contactDao()) }
}
