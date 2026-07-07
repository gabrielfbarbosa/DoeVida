package br.com.doevida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.doevida.ui.bloodcenters.BloodCentersRoute
import br.com.doevida.ui.navigation.BloodCentersDestination
import br.com.doevida.ui.navigation.RegistrationDestination
import br.com.doevida.ui.registration.RegistrationRoute
import br.com.doevida.ui.theme.DoeVidaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoeVidaTheme {
                DoeVidaApp()
            }
        }
    }
}

@Composable
private fun DoeVidaApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute<RegistrationDestination>() } == true,
                    onClick = { navController.navigateSingleTop(RegistrationDestination) },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    label = { Text(stringResource(R.string.bottom_nav_donations)) },
                )
                NavigationBarItem(
                    selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute<BloodCentersDestination>() } == true,
                    onClick = { navController.navigateSingleTop(BloodCentersDestination) },
                    icon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                    label = { Text(stringResource(R.string.bottom_nav_blood_centers)) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RegistrationDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<RegistrationDestination> { RegistrationRoute() }
            composable<BloodCentersDestination> { BloodCentersRoute() }
        }
    }
}

// Padrão recomendado para bottom navigation: instância única por destino
// (launchSingleTop) e estado das abas preservado ao alternar (save/restoreState).
private fun <T : Any> NavHostController.navigateSingleTop(destination: T) {
    navigate(destination) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
