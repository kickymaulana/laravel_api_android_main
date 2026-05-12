package com.jetbrains.kmpapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.jetbrains.kmpapp.screens.detail.DetailScreen
import com.jetbrains.kmpapp.screens.list.ListScreen
import com.russhwolf.settings.Settings
import kotlinx.serialization.Serializable
import org.koin.compose.getKoin

@Serializable
object ListDestination

@Serializable
object UserDestination

@Serializable
data class UserDetailDestination(val userId: Int)

@Serializable
data class EditUserDestination(val userId: Int)

@Serializable
object AddUserDestination

@Serializable
object LoginDestination

@Serializable
data class DetailDestination(val objectId: Int)

@Composable
fun App() {
    val settings: Settings = getKoin().get()
    val initialToken = settings.getStringOrNull("auth_token")
    val startDest = if (initialToken != null) UserDestination else LoginDestination

    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    ) {
        Surface {
            val navController: NavHostController = rememberNavController()
            NavHost(navController = navController, startDestination = startDest) {
                composable<LoginDestination> {
                    com.jetbrains.kmpapp.screens.login.LoginScreen(onLoginSuccess = {
                        navController.navigate(UserDestination) {
                            popUpTo(LoginDestination) { inclusive = true }
                        }
                    })
                }
                composable<UserDestination> {
                    com.jetbrains.kmpapp.screens.MainScreen(
                        onNavigateToAddUser = {
                            navController.navigate(AddUserDestination)
                        },
                        onNavigateToDetail = { userId ->
                            navController.navigate(UserDetailDestination(userId))
                        },
                        onLogout = {
                            navController.navigate(LoginDestination) {
                                popUpTo(UserDestination) { inclusive = true }
                            }
                        }
                    )
                }
                composable<UserDetailDestination> { backStackEntry ->
                    val userId = backStackEntry.toRoute<UserDetailDestination>().userId
                    com.jetbrains.kmpapp.screens.user.UserDetailScreen(
                        userId = userId,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onNavigateToEdit = { id ->
                            navController.navigate(EditUserDestination(id))
                        }
                    )
                }
                composable<EditUserDestination> { backStackEntry ->
                    val userId = backStackEntry.toRoute<EditUserDestination>().userId
                    com.jetbrains.kmpapp.screens.user.EditUserScreen(
                        userId = userId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable<AddUserDestination> {
                    com.jetbrains.kmpapp.screens.user.AddUserScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable<ListDestination> {
                    ListScreen(navigateToDetails = { objectId ->
                        navController.navigate(DetailDestination(objectId))
                    })
                }
                composable<DetailDestination> { backStackEntry ->
                    DetailScreen(
                        objectId = backStackEntry.toRoute<DetailDestination>().objectId,
                        navigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
