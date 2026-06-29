package com.example.reelcounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DataManager.init(this)

        setContent {
            var darkTheme by remember { mutableStateOf(DataManager.isDarkMode) }

            ReelCounterTheme(darkTheme = darkTheme) {
                Surface {
                    MainScreen(
                        onThemeToggle = {
                            darkTheme = DataManager.isDarkMode
                        }
                    )
                }
            }
        }
    }
}
