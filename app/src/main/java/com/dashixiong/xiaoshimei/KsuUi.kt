// UI based on KernelSU manager (GPL-3.0, https://github.com/tiann/KernelSU)
// FloatingBottomBar/BlurExt copied from KernelSU source; see LICENSE-GPL-3.0.txt and NOTICE-KernelSU.md
// Author: 大师兄罗嘉瑞和可爱的小师妹
package com.dashixiong.xiaoshimei

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.ui.component.FloatingBottomBar
import me.weishu.kernelsu.ui.component.FloatingBottomBarItem
import me.weishu.kernelsu.ui.util.LocalPageBackdrop
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.screen.home.HomeActions
import me.weishu.kernelsu.ui.screen.home.HomePager
import me.weishu.kernelsu.ui.screen.home.HomeUiState
import me.weishu.kernelsu.ui.screen.home.SystemInfo
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.AppSettings
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.OuterScreenApps
import top.yukonga.miuix.kmp.icon.symbol.PrivacySecurity
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

object KsuUi {
    class Data(
        @JvmField val verified: Boolean,
        @JvmField val forceLocked: Boolean,
        @JvmField val tier: String,
        @JvmField val version: String,
        @JvmField val modelPlan: Boolean,
        @JvmField val planLabel: String,
        @JvmField val officialPlan: Boolean,
        @JvmField val values: Map<String, String>,
        @JvmField val tones: Array<String>,
        @JvmField val lengths: Array<String>,
        @JvmField val channels: Array<String>,
        @JvmField val official: Array<String>,
        @JvmField val officialUrls: Array<String>,
        @JvmField val protos: Array<String>,
        @JvmField val bridgeModels: Array<String>,
        @JvmField val permRows: Array<Array<String>>
    )
    interface Callbacks {
        fun verify(card: String)
        fun save(v: Map<String, String>)
        fun shop()
        fun logout()
        fun update()
        fun mode(m: String)
        fun perm(action: String)
    }

    @JvmStatic
    fun show(activity: Activity, data: Data, cb: Callbacks) {
        (activity as ComponentActivity).setContent {
            MiuixTheme {
                App(activity, data, cb)
            }
        }
    }

    @Composable
    private fun Field(label: String, value: String, onChange: (String) -> Unit, multi: Boolean = false, password: Boolean = false, hint: String = "") {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(label, style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            OutlinedTextField(
                value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
                singleLine = !multi, minLines = if (multi) 5 else 1,
                placeholder = { if (hint.isNotEmpty()) Text(hint) },
                visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                shape = RoundedCornerShape(14.dp)
            )
        }
    }

    @Composable
    private fun BigButton(text: String, onClick: () -> Unit) {
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text(text, style = MiuixTheme.textStyles.button)
        }
    }


    @Composable
    private fun InfoRow(icon: top.yukonga.miuix.kmp.symbol.VariableSymbol, title: String, summary: String, onClick: (() -> Unit)? = null) {
        Row(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon.toImageVector(weight = SymbolWeights.Medium), contentDescription = title,
                modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MiuixTheme.textStyles.headline2)
                Spacer(Modifier.height(2.dp))
                Text(summary, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
            }
        }
    }
    @Composable
    private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
        Box(Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(28.dp))
            .background(MiuixTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(vertical = 8.dp), content = content)
        }
    }
    @Composable
    private fun App(activity: Activity, data: Data, cb: Callbacks) {
        val v = data.values
        var page by remember { mutableIntStateOf(0) }
        var card by remember { mutableStateOf("") }
        var persona by remember { mutableStateOf(v["persona"] ?: "") }
        var allowlist by remember { mutableStateOf(v["allowlist"] ?: "") }
        var group by remember { mutableStateOf(v["group"] != "false") }
        var toneIdx by remember { mutableIntStateOf(data.tones.indexOf(v["tone"]).coerceAtLeast(0)) }
        var lenIdx by remember { mutableIntStateOf(data.lengths.indexOf(v["length"]).coerceAtLeast(0)) }
        var channelIdx by remember { mutableIntStateOf((v["channelIdx"] ?: "0").toIntOrNull() ?: 0) }
        var presetIdx by remember { mutableIntStateOf((v["presetIdx"] ?: "0").toIntOrNull() ?: 0) }
        var protoIdx by remember { mutableIntStateOf((v["protoIdx"] ?: "0").toIntOrNull() ?: 0) }
        var bridgeIdx by remember { mutableIntStateOf(data.bridgeModels.indexOf(v["bridgeModel"]).coerceAtLeast(0)) }
        var baseUrl by remember { mutableStateOf(v["baseUrl"] ?: "") }
        var apiKey by remember { mutableStateOf(v["apiKey"] ?: "") }
        var model by remember { mutableStateOf(v["model"] ?: "") }
        var modeIdx by remember { mutableIntStateOf(when (v["mode"]) { "noroot" -> 1; "rootnolsp" -> 2; else -> 0 }) }
        val backdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
        val pageBackdrop = rememberBlurBackdrop(true)
        fun save() = cb.save(mapOf(
            "persona" to persona, "allowlist" to allowlist, "group" to group.toString(),
            "tone" to data.tones[toneIdx], "length" to data.lengths[lenIdx],
            "channelIdx" to channelIdx.toString(), "presetIdx" to presetIdx.toString(),
            "protoIdx" to protoIdx.toString(), "bridgeModel" to data.bridgeModels[bridgeIdx],
            "baseUrl" to baseUrl, "apiKey" to apiKey, "model" to model
        ))
        val titles = listOf("主页", "AI 配置", "人设", "设置")
        val icons = listOf(
            MiuixIcons.Symbol.HomeScreen, MiuixIcons.Symbol.PrivacySecurity,
            MiuixIcons.Symbol.OuterScreenApps, MiuixIcons.Symbol.AppSettings
        )
        // Original KernelSU HomeMiuix StatusCard/InfoCard, data binding only.
        fun homeState(working: Boolean) = HomeUiState(
            ksuVersion = if (working) 233 else null,
            versionText = "v" + data.version,
            lkmMode = modeIdx == 0,
            systemInfo = SystemInfo(
                kernelVersion = when (modeIdx) { 0 -> "LSPosed 注入"; 2 -> "root免LSP · 自动放行"; else -> "无障碍 + 通知监听" },
                managerVersion = "v" + data.version,
                deviceModel = data.planLabel,
                fingerprint = data.tier,
                selinuxStatus = if (working) "Enforcing" else "Permissive",
                seccompStatus = if (group) 2 else 0
            )
        )
        val homeActions = HomeActions(
            onInstallClick = { if (data.verified) page = 1 },
            onOpenUrl = { if (it == "shop") cb.shop() else cb.update() },
            onJailbreakClick = { cb.shop() }
        )
        CompositionLocalProvider(LocalPageBackdrop provides pageBackdrop) {
            Scaffold(
                bottomBar = {
                    if (data.verified) {
                        FloatingBottomBar(
                            modifier = Modifier.padding(start = 28.dp, end = 28.dp, bottom = 28.dp),
                            selectedIndex = page, onSelected = { page = it },
                            backdrop = backdrop, tabsCount = 4,
                            isBlurEnabled = isRuntimeShaderSupported()
                        ) { activate ->
                            titles.forEachIndexed { i, t ->
                                FloatingBottomBarItem(selected = page == i, onClick = { activate(i) },
                                    modifier = Modifier.defaultMinSize(minWidth = 76.dp)) {
                                    Icon(imageVector = icons[i].toImageVector(weight = SymbolWeights.Medium), contentDescription = t)
                                    Text(t, fontSize = 11.sp, lineHeight = 14.sp)
                                }
                            }
                        }
                    }
                }
            ) { inner ->
                Box(Modifier.then(if (pageBackdrop != null) Modifier.layerBackdrop(pageBackdrop) else Modifier)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(top = inner.calculateTopPadding() + 24.dp, bottom = inner.calculateBottomPadding() + 110.dp)
                    ) {
                        item {
                            Text(if (!data.verified || page == 0) "罗嘉瑞自动回复" else titles[page],
                                style = MiuixTheme.textStyles.title1,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp))
                        }
                        if (!data.verified) {
                            item {
                                HomePager(state = homeState(false), actions = homeActions)
                                SectionCard {
                                    SmallTitle("卡密验证")
                                    if (data.forceLocked) Text("当前版本 v${data.version} 不是最新版，必须更新到最新版后才能进入，输入卡密也不能进入。",
                                        color = MiuixTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                                    Field("卡密", card, { card = it }, hint = "请输入卡密")
                                }
                                if (data.forceLocked) BigButton("立即更新到最新版") { cb.update() }
                                BigButton("验证并进入") { cb.verify(card.trim()) }
                                BigButton("打开卡网购买卡密") { cb.shop() }
                            }
                        } else when (page) {
                            0 -> item {
                                HomePager(state = homeState(true), actions = homeActions)
                                SectionCard {
                                    GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "运行模式",
                                        summary = when (modeIdx) { 0 -> "LSPosed 注入"; 2 -> "root免LSP · 自动放行"; else -> "无障碍 + 通知监听" },
                                        items = listOf("LSPosed 模式", "无障碍模式", "root免LSP模式"), selectedIndex = modeIdx,
                                        onSelectedIndexChange = { modeIdx = it; cb.mode(when (it) { 1 -> "noroot"; 2 -> "rootnolsp"; else -> "root" }) })
                                    data.permRows.forEach { row ->
                                        ArrowPreference(title = row[0], summary = row[1], onClick = { if (row.size > 2) cb.perm(row[2]) })
                                    }
                                }
                                SectionCard {
                                    SmallTitle("回复范围")
                                    Field("只回复这些 QQ 号（留空 = 全部私聊）", allowlist, { allowlist = it })
                                    SwitchPreference(title = "群聊自动回复", summary = "QQ 群聊也自动回复", checked = group, onCheckedChange = { group = it })
                                }
                                BigButton("保存设置") { save() }
                            }
                            1 -> item {
                                SectionCard {
                                    InfoRow(icons[1], "套餐", data.planLabel)
                                    InfoRow(icons[0], "模型", if (data.officialPlan) "deepseek-chat" else if (data.modelPlan) data.bridgeModels[bridgeIdx] else model.ifBlank { "未填" })
                                    InfoRow(icons[3], "连接状态", if (data.modelPlan || apiKey.isNotBlank()) "已连接" else "未连接")
                                }
                                SectionCard {
                                    if (data.modelPlan) {
                                        ArrowPreference(title = data.planLabel + "已启用", summary = if (data.officialPlan) "无需填写 API Key · DeepSeek 官方直连" else "无需填写 API Key · 自动换渠道三渠道竞速中", onClick = {})
                                        if (data.officialPlan) {
                                            ArrowPreference(title = "模型", summary = "deepseek-chat（DeepSeek 官方）", onClick = {})
                                        } else {
                                            GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "模型",
                                                summary = "OmniAi / OpenMinds / Jarvis 同时请求，谁先回用谁",
                                                items = data.bridgeModels.toList(), selectedIndex = bridgeIdx,
                                                onSelectedIndexChange = { bridgeIdx = it })
                                        }
                                        ArrowPreference(title = "连接状态", summary = "已连接 · 自动切换中", onClick = {})
                                    } else {
                                        GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "渠道",
                                            items = data.channels.toList(), selectedIndex = channelIdx,
                                            onSelectedIndexChange = { channelIdx = it })
                                        if (channelIdx == 0) {
                                            GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "官方渠道",
                                                summary = data.officialUrls[presetIdx],
                                                items = data.official.toList(), selectedIndex = presetIdx,
                                                onSelectedIndexChange = { presetIdx = it })
                                        } else {
                                            Field("中转地址 Base URL", baseUrl, { baseUrl = it }, hint = "https://example.com/v1")
                                        }
                                        GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "协议",
                                            items = data.protos.toList(), selectedIndex = protoIdx,
                                            onSelectedIndexChange = { protoIdx = it })
                                        Field("API Key", apiKey, { apiKey = it }, password = true, hint = "sk-...")
                                        Field("模型", model, { model = it })
                                        ArrowPreference(title = "连接状态",
                                            summary = if (apiKey.isBlank()) "未填写 API Key" else "已填写 · ${model}", onClick = {})
                                    }
                                }
                                BigButton("保存设置") { save() }
                            }
                            2 -> item {
                                SectionCard {
                                    InfoRow(icons[2], "语气", data.tones[toneIdx])
                                    InfoRow(icons[0], "回复长度", data.lengths[lenIdx])
                                    InfoRow(icons[1], "回复范围", if (allowlist.isBlank()) "全部私聊" else "指定 QQ")
                                }
                                SectionCard {
                                    Field("人设 / 风格", persona, { persona = it }, multi = true)
                                    GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "语气",
                                        items = data.tones.toList(), selectedIndex = toneIdx,
                                        onSelectedIndexChange = { toneIdx = it })
                                    GlassDropdownPreference(backdrop = LocalPageBackdrop.current, title = "回复长度",
                                        items = data.lengths.toList(), selectedIndex = lenIdx,
                                        onSelectedIndexChange = { lenIdx = it })
                                }
                                BigButton("保存设置") { save() }
                            }
                            else -> item {
                                SectionCard {
                                    InfoRow(icons[3], "版本", "v${data.version}")
                                    InfoRow(icons[1], "授权", "已验证")
                                    InfoRow(icons[2], "作者", "大师兄罗嘉瑞和可爱的小师妹")
                                }
                                SectionCard {
                                    ArrowPreference(title = "检查更新", summary = "当前 v${data.version}", onClick = { cb.update() })
                                    ArrowPreference(title = "打开卡网购买卡密", summary = "续费 / 升级套餐", onClick = { cb.shop() })
                                    ArrowPreference(title = "退出验证", summary = "清除本机卡密令牌", onClick = { cb.logout() })
                                }
                                SectionCard {
                                    ArrowPreference(title = "关于", summary = "作者：大师兄罗嘉瑞和可爱的小师妹", onClick = {})
                                    ArrowPreference(title = "开源声明", summary = "UI 基于 KernelSU 开源项目（GPL-3.0），源码随包提供", onClick = {})
                                }
                                BigButton("保存设置") { save() }
                            }
                        }
                    }
                }
            }
        }
    }
}
