# AI 智能对话助手

基于 Spring AI 的大模型对话应用后端服务，接入 DeepSeek 模型，提供简洁的 HTTP 对话接口。

## 技术栈

- Java 21 / Spring Boot 3.4
- Spring AI 1.0
- Maven / Lombok

## 接口说明

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/chat/sync?message=...` | 同步对话接口，返回模型生成的文本回复 |

## 运行说明

服务默认端口 `8088`。模型密钥通过环境变量注入，请勿写入代码仓库：

```bash
# Windows PowerShell
$env:DEEPSEEK_API_KEY="你的密钥"
# Linux / macOS
export DEEPSEEK_API_KEY="你的密钥"

mvn spring-boot:run
```
