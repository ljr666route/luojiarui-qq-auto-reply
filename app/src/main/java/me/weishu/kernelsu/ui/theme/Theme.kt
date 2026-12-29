// Adapted from KernelSU manager ui/theme/Theme.kt (GPL-3.0, see LICENSE-GPL-3.0.txt):
// only LocalColorMode / isInDarkTheme retained for FloatingBottomBar.
package me.weishu.kernelsu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalColorMode = staticCompositionLocalOf { 0 }

@Composable
@ReadOnlyComposable
fun isInDarkTheme(): Boolean {
    return when (LocalColorMode.current) {
        1, 4 -> false
        2, 5, 6 -> true
        else -> isSystemInDarkTheme()
    }
}
