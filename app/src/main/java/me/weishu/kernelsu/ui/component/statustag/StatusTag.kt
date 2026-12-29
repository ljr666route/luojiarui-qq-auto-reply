// Copied from KernelSU manager ui/component/statustag/StatusTag.kt (GPL-3.0, commit 6f02d30),
// adapted: Miuix variant only.
package me.weishu.kernelsu.ui.component.statustag

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun StatusTag(
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    contentColor: Color
) {
    StatusTagMiuix(label, modifier, backgroundColor, contentColor)
}
