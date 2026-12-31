# AI 智能对话助手

基于 Spring AI 的大模型对话应用后端服务，接入 DeepSeek 模型，支持多轮会话记忆、日志拦截与流式回复。

## 技术栈

- Java 21 / Spring Boot 3.4
- Spring AI 1.0
- Maven / Lombok

## 接口说明

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/chat/sync?message=...&chatId=...` | 同步对话接口，`chatId` 用于隔离会话（可选，默认 `default`） |
| GET | `/api/chat/stream?message=...&chatId=...` | SSE 流式对话接口，逐段返回模型文本 |

## 运行说明

服务默认端口 `8088`。模型密钥通过环境变量注入，请勿写入代码仓库：

```bash
# Windows PowerShell
$env:DEEPSEEK_API_KEY="你的密钥"
# Linux / macOS
export DEEPSEEK_API_KEY="你的密钥"

mvn spring-boot:run
```
