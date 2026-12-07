package com.josecordeiro.recimecodingchallenge.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.josecordeiro.recimecodingchallenge.feature.detail.ui.DetailScreen
import com.josecordeiro.recimecodingchallenge.feature.home.ui.HomeScreen
import com.josecordeiro.recimecodingchallenge.feature.search.ui.SearchScreen

@Composable
fun ReciMeNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
        enterTransition = { slideIntoContainer(SlideDirection.Start) },
        exitTransition = { slideOutOfContainer(SlideDirection.Start) },
        popEnterTransition = { slideIntoContainer(SlideDirection.End) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End) },
        predictivePopEnterTransition = { slideIntoContainer(SlideDirection.End) },
        predictivePopExitTransition = { slideOutOfContainer(SlideDirection.End) }
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onSearchClick = { navController.navigate(SearchRoute) },
                onRecipeClick = { recipeId -> navController.navigate(DetailRoute(recipeId)) }
            )
        }
        composable<SearchRoute> {
            SearchScreen(
                onRecipeClick = { recipeId -> navController.navigate(DetailRoute(recipeId)) },
                onBack = navController::navigateUp
            )
        }
        composable<DetailRoute> {
            DetailScreen(onBack = navController::navigateUp)
        }
    }
}
