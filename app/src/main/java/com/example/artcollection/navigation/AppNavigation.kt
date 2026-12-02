package com.example.artcollection.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.artcollection.presentation.collection.ArtworkFiltersScreen
import com.example.artcollection.presentation.collection.CollectionScreen
import com.example.artcollection.presentation.details.DetailsScreen
import com.example.artcollection.presentation.details.DetailsErrorScreen
import com.example.artcollection.presentation.favorites.FavoriteScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.artcollection.domain.model.ArtworkFilter
import com.example.artcollection.presentation.collection.ArtworksViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@Composable
fun AppNavigation(navController: NavHostController, onBottomBarVisibilityChange: (Boolean) -> Unit) {

    val currentBackStackEntry by navController.currentBackStackEntryAsState()


    NavHost (
        navController = navController,
        startDestination = "collection"
    ) {
        composable("collection") { backStackEntry ->

            onBottomBarVisibilityChange(true)
            val viewModel: ArtworksViewModel = hiltViewModel(backStackEntry)


            CollectionScreen(
                onOpenDetails = { artworkId ->
                    navController.navigate("details/$artworkId")
                },
                onOpenFilters = {
                    navController.navigate("filters")
                },
                viewModel = viewModel
            )
        }

        composable("filters") { backStackEntry ->
            onBottomBarVisibilityChange(false)

            val collectionEntry = remember(backStackEntry) {
                navController.getBackStackEntry("collection")
            }

            val viewModel: ArtworksViewModel = hiltViewModel(collectionEntry)

            val activeFilter by viewModel.activeFilter.collectAsStateWithLifecycle()

            ArtworkFiltersScreen(
                initialFilter = activeFilter,
                onApplyFilters = { filter ->
                    viewModel.applyFilters(filter)

                    navController.popBackStack()
                },
                onClearFilters = {
                    viewModel.clearFilters()

                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("favorite") {
            onBottomBarVisibilityChange(true)
            FavoriteScreen(
                onOpenDetails = { artworkId ->
                    navController.navigate("details/$artworkId")
                }
            )
        }

        composable("details/{artworkId}") { backStackEntry ->
            onBottomBarVisibilityChange(false)

            val artworkId = backStackEntry.arguments?.getString("artworkId")?.toIntOrNull()

            if (artworkId != null) {
                DetailsScreen(
                    artworkId = artworkId,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                DetailsErrorScreen (
                    message = "Не удалось определить произведение",
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

    }

}