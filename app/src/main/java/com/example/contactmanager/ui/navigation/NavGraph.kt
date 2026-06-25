package com.example.contactmanager.ui.navigation

object Routes {
    const val LIST = "list"
    const val FORM = "form/{contactId}"

    fun formRoute(contactId: Long = -1L) = "form/$contactId"
}
