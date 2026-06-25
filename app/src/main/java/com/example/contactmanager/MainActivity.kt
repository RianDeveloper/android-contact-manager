package com.example.contactmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.contactmanager.ui.form.ContactFormScreen
import com.example.contactmanager.ui.form.ContactFormViewModel
import com.example.contactmanager.ui.list.ContactListScreen
import com.example.contactmanager.ui.list.ContactListViewModel
import com.example.contactmanager.ui.navigation.Routes
import com.example.contactmanager.ui.theme.ContactManagerTheme
import com.example.contactmanager.util.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ContactManagerApp
        val repository = app.repository

        setContent {
            ContactManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Routes.LIST
                    ) {
                        composable(Routes.LIST) {
                            val viewModel: ContactListViewModel = viewModel(
                                factory = ViewModelFactory {
                                    ContactListViewModel(repository)
                                }
                            )
                            ContactListScreen(
                                viewModel = viewModel,
                                onAddContact = {
                                    navController.navigate(Routes.formRoute())
                                },
                                onEditContact = { contactId ->
                                    navController.navigate(Routes.formRoute(contactId))
                                }
                            )
                        }

                        composable(
                            route = Routes.FORM,
                            arguments = listOf(
                                navArgument("contactId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                }
                            )
                        ) { backStackEntry ->
                            val contactId = backStackEntry.arguments?.getLong("contactId") ?: -1L
                            val viewModel: ContactFormViewModel = viewModel(
                                factory = ViewModelFactory {
                                    ContactFormViewModel(repository, contactId)
                                }
                            )
                            ContactFormScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
