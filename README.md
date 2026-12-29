<div align="center">

![罗嘉瑞自动回复](assets/banner.png)

# 罗嘉瑞自动回复

**安卓 QQ 自动回复 —— 有人发消息，AI 帮你回。三种模式，有没有 Root 都能用。**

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
| 🔀 三种模式 | Root+LSPosed / Root免框架 / 无Root，按你的手机情况选 |
| 🌙 熄屏也能回 | 熄屏保活、防冻结，来消息自动亮屏解锁回复 |

## 三种模式

| 模式 | 需要什么 | 怎么工作 |
|---|---|---|
| **① Root + LSPosed** | Root + LSPosed 框架 | Hook QQ 消息收发，最稳最强；熄屏保活、防冻结、积压补触发 |
| **② Root 免框架** | 只要 Root，不用 LSPosed | Root 自动放行无障碍+通知监听等全部权限，来消息自动亮屏解锁回复，回完退桌面熄屏 |
| **③ 无 Root** | 什么都不用刷 | 无障碍 + 通知监听实现自动回复，熄屏来消息自动亮屏解锁（需无锁屏密码） |

没 Root 选③，有 Root 不想装框架选②，追求最稳选①。

## 怎么用

1. 安装 APK，打开后先选模式（上面三种选一种）
2. 按界面提示把该模式要的权限开好（Root 模式大多自动放行）
3. 填入你的 AI 接口：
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

## 关键词

罗嘉瑞 · 罗嘉瑞自动回复 · luojiarui · QQ自动回复 · QQ机器人 · QQ自动答复 · 安卓自动回复 · 无Root自动回复 · Root自动回复 · LSPosed模块 · Xposed模块 · 无障碍自动回复 · 通知监听自动回复 · AI聊天机器人 · 群聊自动回复 · 私聊自动回复 · 熄屏自动回复 · KernelSU · Magisk

QQ auto reply · QQ bot · Android auto reply · LSPosed module · Xposed module · AI chatbot · accessibility auto reply · no-root auto reply

## 许可证

[GPL-3.0](LICENSE-GPL-3.0.txt)
