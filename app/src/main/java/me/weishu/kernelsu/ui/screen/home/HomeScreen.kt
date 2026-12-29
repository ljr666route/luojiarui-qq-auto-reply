// Copied from KernelSU manager ui/screen/home/HomeScreen.kt (GPL-3.0, commit 6f02d30),
// adapted: entry delegates to HomePagerMiuix with state/actions bound by KsuUi (text/data only).
package me.weishu.kernelsu.ui.screen.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun HomePager(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp = 0.dp,
    extraContent: @Composable () -> Unit = {},
) {
    HomePagerMiuix(
        state = state,
        actions = actions,
        bottomInnerPadding = bottomInnerPadding,
        extraContent = extraContent,
    )
}
