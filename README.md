<div align="center">

# PlainCraft Voice Chat Auth Retry

**在 EasyAuth 登录或注册完成后自动重试 Simple Voice Chat 密钥握手**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Loader Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![Version 0.1.0-local](https://img.shields.io/badge/Version-0.1.0--local-2F81F7?style=flat-square)
![Environment Client](https://img.shields.io/badge/Env-%E5%AE%A2%E6%88%B7%E7%AB%AF-555555?style=flat-square)
![License MIT](https://img.shields.io/badge/License-MIT-green?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-VoiceChat-Auth-Retry?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-VoiceChat-Auth-Retry/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-VoiceChat-Auth-Retry?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-VoiceChat-Auth-Retry/issues)

</div>

---

## 简介

`PlainCraft Voice Chat Auth Retry` 是针对 **Simple Voice Chat** 与 **EasyAuth** 联机场景的客户端兼容模组。

当服务端启用 EasyAuth 认证拦截时，玩家刚进服完成输入密码或注册的耗时可能超过 Simple Voice Chat 首次密钥握手窗口，导致语音连接保持未建立状态。本模组在客户端检测到语音会话尚未建立连接时，以固定 5 秒间隔自动重发 `RequestSecretPacket`，直到语音连接就绪。

## 工作机制

```mermaid
sequenceDiagram
    participant C as 客户端 Tick
    participant S as RetrySchedule
    participant V as Simple Voice Chat
    participant SV as 服务端

    C->>V: ClientManager.getClient()
    alt 刚切换或新建 ClientVoicechat 实例
        C->>C: 记录 observedClient，设定 nextRetryNanos = now + 5s
    else client.getConnection() != null
        C->>C: 语音已连接，清零重试计时器与计数
    else 尚未连接且 RetrySchedule.due(now, nextRetryNanos) 为真
        C->>S: 判断 deadline > 0 && now - deadline >= 0
        C->>SV: 发送 RequestSecretPacket(COMPATIBILITY_VERSION)
        C->>C: 重设 nextRetryNanos = now + 5s
    end
```

- **实例变更防抖**：首次观测到新的 `ClientVoicechat` 实例时不立即重发，而是等待 5 秒（`5_000_000_000L` ns），避免与上游首次正常握手竞争。
- **连接完成即止**：一旦 `client.getConnection()` 非空或客户端退出语音会话（`client == null`），立即重置状态并停止发包。

## 模组信息与依赖

| 项目 | 值 |
| --- | --- |
| **Mod ID** | `plaincraft-voicechat-auth-retry` |
| **当前版本** | `0.1.0-local` |
| **运行环境** | `client`（仅客户端） |
| **强制依赖** | `fabricloader >= 0.16.0`、`minecraft = 1.21.1`、`voicechat *` |
| **元数据定义** | [fabric.mod.json](src/main/resources/fabric.mod.json) |

## 构建与测试

本工程采用 **Fabric Intermediary 映射** 与 **JDK 21** 构建，编译期需要通过 `-PvoicechatJar` 传入目标版本 Simple Voice Chat 的 Fabric JAR（例如 `2.6.21`）。

```powershell
.\gradlew build -PvoicechatJar="<Voice Chat Fabric JAR 路径>"
```

### 自测说明

- [build.gradle](build.gradle) 注册了 `retryScheduleSelfTest` 任务（并接入 `test` 任务依赖），在构建期间自动运行 [VoicechatRetryScheduleSelfTest.java](src/test/java/local/plaincraftvoicechatauthretry/VoicechatRetryScheduleSelfTest.java)。
- 自测覆盖 `RetrySchedule.due(now, deadline)` 的 4 项边界条件：`deadline == 0` 禁用重试、未到期不触发、恰好到期触发、过期触发。
- 仓库另附 [build.ps1](build.ps1) 用于本地直调 `javac` / `jar` 打包（内含本地环境路径配置，跨环境构建请优先使用 Gradle 命令）。

## 目录结构

```text
plaincraft-voicechat-auth-retry/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   │   ├── bug_report.md
│   │   └── feature_request.md
│   └── PULL_REQUEST_TEMPLATE.md
├── src/
│   ├── main/
│   │   ├── java/local/plaincraftvoicechatauthretry/
│   │   │   ├── PlainCraftVoicechatAuthRetryClient.java   # 客户端 Tick 握手重试逻辑
│   │   │   └── RetrySchedule.java                        # 纳秒截止时间判断辅助类
│   │   └── resources/
│   │       └── fabric.mod.json
│   └── test/java/local/plaincraftvoicechatauthretry/
│       └── VoicechatRetryScheduleSelfTest.java           # 重试调度边界自测
├── build.gradle
├── build.ps1
├── gradle.properties
└── settings.gradle
```

## 许可证

[fabric.mod.json](src/main/resources/fabric.mod.json) 声明本模组使用 **MIT** 许可证（仓库根目录未单独放置 `LICENSE` 文件）。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
