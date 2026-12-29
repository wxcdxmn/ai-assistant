# 第一个AI项目

基于 Spring Boot 3 + Java 21 + Spring AI 的个人大模型应用开发实践，记录从零搭建 AI 应用并逐步增加能力的完整过程。

## 技术栈

- Java 21 / Spring Boot 3.4
- Spring AI 1.0（通过 OpenAI 兼容协议接入 DeepSeek 模型）
- Maven / Lombok

## 当前进度（第一阶段）

已完成最基础的后端工程骨架与单轮对话模块：

- `FirstAiApplication`：服务启动入口
- `WebConfig`：全局跨域配置
- `ChatController` / `ChatService`：基础同步对话接口（`GET /api/chat/sync?message=...`）

## 后续开发计划

- [ ] 接入 `ChatMemory` 与 `MessageChatMemoryAdvisor` 实现多轮上下文记忆
- [ ] 增加 SSE 流式输出接口，降低对话等待感
- [ ] 自定义 Advisor 切面（请求日志、提示词增强）
- [ ] 接入本地向量模型与 RAG 知识库问答
- [ ] 集成 Tool Calling 工具调用与智能体循环

## 本地运行配置说明

模型密钥不提交到代码仓库，通过环境变量注入：

```bash
# Windows PowerShell
$env:DEEPSEEK_API_KEY="你的密钥"
# Linux / macOS
export DEEPSEEK_API_KEY="你的密钥"
```
