<div align="center">

![罗嘉瑞自动回复](assets/banner.png)

# 罗嘉瑞自动回复

**安卓 QQ 自动回复 LSPosed 模块 —— 有人发消息，AI 帮你回。**

[![Version](https://img.shields.io/badge/version-v2.4.8-blue)](https://github.com/ljr666route/luojiarui-qq-auto-reply)
[![License](https://img.shields.io/badge/license-GPL--3.0-green)](LICENSE-GPL-3.0.txt)
[![Platform](https://img.shields.io/badge/platform-Android-brightgreen)]()
[![LSPosed](https://img.shields.io/badge/LSPosed-module-orange)]()

</div>

---

## 这是干什么的？

装上这个模块后，QQ 里有人给你发消息（群聊 / 私聊），它会自动把消息发给 AI，再把 AI 生成的回复发回去。

不用你一直盯着手机，群里聊天、私聊问答都能自动接话。

## 功能

| 功能 | 说明 |
|---|---|
| 🤖 AI 自动回复 | 接入 AI 接口生成回复，支持自填 Base URL / 模型 / Key |
| 💬 群聊 + 私聊 | 两个场景都能触发，可分别开关 |
| 🛡️ 防刷屏 | 合并窗口，短时间多条消息合并处理，不连环轰炸 |
| 🎨 KernelSU 风格界面 | 管理界面照 KernelSU 源码风格，干净好用 |
| 🔧 LSPosed 模块 | Hook QQ 消息收发，不改 QQ 本体 |

## 怎么用

1. 手机装好 **LSPosed**（需要 Root / KernelSU 等环境）
2. 安装本模块 APK，在 LSPosed 里启用，作用域勾选 **QQ**
3. 打开模块管理界面，填入你的 AI 接口：
   - **Base URL**：你的 AI 服务地址（OpenAI 兼容格式）
   - **模型**：模型名称
   - **Key**：你的 API 密钥
4. 打开自动回复开关，重启 QQ 生效

> 仓库内不含任何真实密钥和服务器地址，接口请填你自己的。

## 自己编译

```bash
./build.sh
```

或用 `manual_build.py` 手动构建。源码结构：

```
src/          模块核心代码（Hook / AI 客户端 / 配置界面）
app/          KernelSU 风格 UI
assets/       模块资源
res/          图标与界面资源
```

## 说明

- 这是 **旧版 v2.4.8** 源码开源，后续新版本开发中，关注仓库等更新 ⭐
- 仅供学习研究，使用后果自负，请遵守 QQ 及相关平台规则
- 界面部分基于 [KernelSU](https://github.com/tiann/KernelSU)（GPL-3.0），见 `NOTICE-KernelSU.md`

## 许可证

[GPL-3.0](LICENSE-GPL-3.0.txt)
