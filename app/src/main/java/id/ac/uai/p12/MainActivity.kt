package id.ac.uai.p12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.uai.p12.notification.NotificationHelper
import id.ac.uai.p12.ui.BackgroundReminderScreen
import id.ac.uai.p12.ui.HomeScreen

object Routes {
    const val HOME = "home"
    const val REMINDER = "reminder"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Membuat channel tidak memerlukan izin; yang tidak boleh otomatis hanya permintaan izinnya.
        NotificationHelper.createChannel(this)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Routes.HOME) {
                    composable(Routes.HOME) {
                        HomeScreen(onOpenReminder = { navController.navigate(Routes.REMINDER) })
                    }
                    composable(Routes.REMINDER) {
                        BackgroundReminderScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
