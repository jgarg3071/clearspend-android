package dev.jatingarg.clearspend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.jatingarg.clearspend.ui.ClearSpendApp
import dev.jatingarg.clearspend.ui.theme.ClearSpendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.argb(0xF2, 0xF4, 0xF7, 0xF5),
                darkScrim = android.graphics.Color.argb(0xF2, 0x0D, 0x15, 0x12),
            ),
        )
        setContent {
            ClearSpendTheme {
                ClearSpendApp(startScreen = intent.getStringExtra("screen"))
            }
        }
    }
}
