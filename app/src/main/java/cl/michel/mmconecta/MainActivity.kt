package cl.michel.mmconecta

import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.Manifest
import android.os.Build
import android.os.Bundle
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import cl.michel.mmconecta.repository.LocalProfilePhotoRepository
import cl.michel.mmconecta.repository.SystemContentNotifier
import cl.michel.mmconecta.viewmodel.ProfilePhotoViewModel
import cl.michel.mmconecta.viewmodel.NotificationsViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.michel.mmconecta.repository.LocalProfileRepository
import cl.michel.mmconecta.repository.LocalFavoritesRepository
import cl.michel.mmconecta.repository.RemotePostsRepository
import cl.michel.mmconecta.repository.RemoteWorkshopsRepository
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.getValue
import cl.michel.mmconecta.ui.profile.ProfileScreen
import cl.michel.mmconecta.viewmodel.ProfileViewModel
import cl.michel.mmconecta.ui.detail.ContentDetailScreen
import cl.michel.mmconecta.ui.home.HomeScreen
import cl.michel.mmconecta.viewmodel.HomeViewModel
import cl.michel.mmconecta.viewmodel.PostsViewModel
import cl.michel.mmconecta.ui.posts.PostsScreen
import cl.michel.mmconecta.viewmodel.WorkshopsViewModel
import cl.michel.mmconecta.ui.workshops.WorkshopsScreen
import cl.michel.mmconecta.ui.theme.MMConectaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MMConectaTheme {
                val homeViewModel: HomeViewModel = viewModel(factory = viewModelFactory {
                    initializer { HomeViewModel(LocalFavoritesRepository(applicationContext)) }
                })
                val profileViewModel: ProfileViewModel = viewModel(factory = viewModelFactory {
                    initializer { ProfileViewModel(LocalProfileRepository(applicationContext)) }
                })
                val photoViewModel: ProfilePhotoViewModel = viewModel(factory = viewModelFactory {
                    initializer { ProfilePhotoViewModel(LocalProfilePhotoRepository(filesDir)) }
                })
                val notificationsViewModel: NotificationsViewModel = viewModel(factory = viewModelFactory {
                    initializer { NotificationsViewModel(SystemContentNotifier(applicationContext)) }
                })
                val postsViewModel: PostsViewModel = viewModel(factory = viewModelFactory {
                    initializer { PostsViewModel(RemotePostsRepository()) }
                })
                val workshopsViewModel: WorkshopsViewModel = viewModel(factory = viewModelFactory {
                    initializer { WorkshopsViewModel(RemoteWorkshopsRepository()) }
                })
                val photoState by photoViewModel.uiState.collectAsStateWithLifecycle()
                val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) {
                    photoViewModel.onCameraResult(it)
                }
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) notificationsViewModel.sendTestNotification()
                    else notificationsViewModel.permissionDenied()
                }
                val notificationsState by notificationsViewModel.uiState.collectAsStateWithLifecycle()
                val postsState by postsViewModel.uiState.collectAsStateWithLifecycle()
                val workshopsState by workshopsViewModel.uiState.collectAsStateWithLifecycle()
                val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
                val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    enterTransition = {
                        slideInHorizontally(
                            animationSpec = tween(280),
                            initialOffsetX = { fullWidth -> fullWidth / 5 }
                        ) + fadeIn(animationSpec = tween(220))
                    },
                    exitTransition = { fadeOut(animationSpec = tween(120)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                    popExitTransition = {
                        slideOutHorizontally(
                            animationSpec = tween(220),
                            targetOffsetX = { fullWidth -> fullWidth / 5 }
                        ) + fadeOut(animationSpec = tween(100))
                    }
                ) {
                    composable("profile") {
                        ProfileScreen(profileState, profileViewModel::changeName, profileViewModel::changeEmail,
                            profileViewModel::selectBusiness, profileViewModel::toggleInterest,
                            profileViewModel::save, profileViewModel::clearProfile,
                            onBack = { navController.popBackStack() },
                            photoState = photoState,
                            onTakePhoto = {
                                try {
                                    cameraLauncher.launch(null)
                                } catch (error: ActivityNotFoundException) {
                                    photoViewModel.cameraUnavailable()
                                } catch (error: SecurityException) {
                                    photoViewModel.cameraUnavailable()
                                }
                            })
                    }
                    composable("novedades-api") {
                        PostsScreen(
                            state = postsState,
                            onRetry = postsViewModel::loadPosts,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("talleres") {
                        WorkshopsScreen(
                            state = workshopsState,
                            onTitleChanged = workshopsViewModel::changeTitle,
                            onCategoryChanged = workshopsViewModel::changeCategory,
                            onDescriptionChanged = workshopsViewModel::changeDescription,
                            onSave = workshopsViewModel::saveWorkshop,
                            onDelete = workshopsViewModel::deleteSelectedWorkshop,
                            onClear = workshopsViewModel::clearForm,
                            onSelect = workshopsViewModel::selectWorkshop,
                            onRetry = workshopsViewModel::loadWorkshops,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "detalle/{contentId}",
                        arguments = listOf(navArgument("contentId") { type = NavType.StringType })
                    ) { entry ->
                        ContentDetailScreen(
                            homeViewModel.findContent(entry.arguments?.getString("contentId")),
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("home") {
                        HomeScreen(state, homeViewModel::selectCategory,
                            onContentSelected = { navController.navigate("detalle/${Uri.encode(it)}") { launchSingleTop = true } },
                            onProfileSelected = { navController.navigate("profile") { launchSingleTop = true } },
                            onFavoriteSelected = homeViewModel::toggleFavorite,
                            onFavoritesFilterChanged = homeViewModel::showFavorites,
                            onRetryFavorites = homeViewModel::loadFavorites,
                            notificationsState = notificationsState,
                            onSendNotification = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsViewModel.sendTestNotification()
                                }
                            },
                            onApiSelected = { navController.navigate("novedades-api") { launchSingleTop = true } },
                            onWorkshopsSelected = { navController.navigate("talleres") { launchSingleTop = true } }
                        )
                    }
                }
            }
        }
    }
}
