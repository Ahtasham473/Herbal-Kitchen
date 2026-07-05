package com.herbalkitchen.cabinets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.herbalkitchen.cabinets.ui.HerbalViewModel
import com.herbalkitchen.cabinets.ui.screens.CabinetScreen
import com.herbalkitchen.cabinets.ui.screens.DashboardScreen
import com.herbalkitchen.cabinets.ui.screens.PairingsScreen
import com.herbalkitchen.cabinets.ui.screens.RegisterScreen
import com.herbalkitchen.cabinets.ui.screens.ScanResultScreen
import com.herbalkitchen.cabinets.ui.screens.ScanScreen
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeText
import com.herbalkitchen.cabinets.ui.theme.HerbalDarkGreen
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldLight
import com.herbalkitchen.cabinets.ui.theme.HerbalGreenAccent
import com.herbalkitchen.cabinets.ui.theme.HerbalKitchenTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HerbalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HerbalKitchenTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: HerbalViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val scanState by viewModel.scanState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = HerbalDarkGreen,
        bottomBar = {
            if (isLoggedIn) {
                NavigationBar(
                    containerColor = HerbalGreenAccent,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    AppNavItem("home", "Home", R.drawable.p1_icon_tab_home_active, selectedTab, viewModel)
                    AppNavItem("scan", "Scan", R.drawable.p2_icon_tab_scan_active, selectedTab, viewModel)
                    AppNavItem("cabinet", "Cabinet", R.drawable.p3_icon_tab_cabinet_active, selectedTab, viewModel)
                    AppNavItem("pairing", "Pairings", R.drawable.p4_icon_tab_pair_active, selectedTab, viewModel)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isLoggedIn) {
                RegisterScreen(viewModel = viewModel)
            } else {
                when (selectedTab) {
                    "home" -> DashboardScreen(viewModel = viewModel)
                    "scan" -> if (scanState == "result") {
                        ScanResultScreen(viewModel = viewModel)
                    } else {
                        ScanScreen(viewModel = viewModel)
                    }
                    "cabinet" -> CabinetScreen(viewModel = viewModel)
                    "pairing" -> PairingsScreen(viewModel = viewModel)
                    else -> DashboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AppNavItem(
    tab: String,
    label: String,
    iconRes: Int,
    selectedTab: String,
    viewModel: HerbalViewModel
) {
    NavigationBarItem(
        selected = selectedTab == tab,
        onClick = { viewModel.selectTab(tab) },
        icon = {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                modifier = Modifier.size(24.dp)
            )
        },
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.Unspecified,
            selectedTextColor = HerbalGoldLight,
            unselectedIconColor = Color.Unspecified,
            unselectedTextColor = HerbalBeigeText.copy(alpha = 0.65f),
            indicatorColor = Color.Transparent
        ),
        modifier = Modifier.testTag("nav_$tab")
    )
}
