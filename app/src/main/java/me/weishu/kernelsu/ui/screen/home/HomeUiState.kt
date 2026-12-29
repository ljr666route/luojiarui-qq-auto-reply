// Copied from KernelSU manager ui/screen/home/HomeUiState.kt (GPL-3.0, commit 6f02d30),
// adapted: kernel/manager fields bound to auto-reply data (text/data binding only).
package me.weishu.kernelsu.ui.screen.home

import androidx.compose.runtime.Immutable

@Immutable
data class HomeUiState(
    val ksuVersion: Int?,
    val versionText: String,
    val lkmMode: Boolean?,
    val isSafeMode: Boolean = false,
    val isLateLoadMode: Boolean = false,
    val showCustomLkmBadge: Boolean = false,
    val badgeText: String = "",
    val systemInfo: SystemInfo,
) {
    val isSELinuxPermissive: Boolean
        get() = systemInfo.selinuxStatus == "Permissive"
}

@Immutable
data class HomeActions(
    val onInstallClick: () -> Unit,
    val onOpenUrl: (String) -> Unit,
    val onJailbreakClick: () -> Unit = {},
)
