# AI Code Helper Agent 文档

本项目是一个基于 **Spring Boot** 和 **LangChain4j** 构建的智能编程与求职辅助 Agent。它利用 LLM（通常为阿里巴巴通义千问 Qwen）的能力，结合 RAG（检索增强生成）和工具调用技术，为用户提供专业的编程学习建议、面试技巧及求职指导。

## 1. 核心架构

Agent 的核心实现在 `AiCodeHelperServiceFactory` 类中，通过 LangChain4j 的 `AiServices` 声明式定义。

### 关键组件：
- **LLM 模型**: 接入 DashScope 中的通义千问（Qwen）聊天模型，支持同步和流式响应。
- **流式聊天模型 (StreamingChatModel)**: 配置了 `QwenStreamingChatModel` 以支持服务器发送事件（SSE）流式输出。
- **对话记忆 (Chat Memory)**: 使用 `MessageWindowChatMemory` 保留最近 10 条消息，支持多轮会话上下文理解。
- **系统提示词 (System Prompt)**: 统一配置在 `src/main/resources/system-prompt.txt` 中，明确了 Agent 的四大人格定位：编程学习路线规划、项目学习建议、求职指南、高频面试题分享。
- **输入保护机制 (Input Guardrail)**: 集成 `SafeInputGuardrail` 对用户输入进行敏感词过滤，防止不当内容。
- **MCP 工具提供者 (MCP Tool Provider)**: 通过 `McpConfig` 配置连接外部 MCP 服务（如文心一言 MCP 服务），扩展工具调用能力。

## 2. RAG (检索增强生成) 逻辑

为了提供更准确、更实时的信息（例如项目特定的文档或最新的求职攻略），项目集成了 RAG 机制。

- **文档加载**: `RagConfig` 类负责自动加载 `src/main/resources/docs` 目录下的 Markdown 文档。
- **预处理**: 使用 `DocumentByParagraphSplitter` 将长文档按段落切分（每段约 1000 字符，200 字符重叠）。
- **向量存储**: 采用 `InMemoryEmbeddingStore`（内存向量数据库）存储经过 Embedding 模型向量化后的文本片段。
- **检索逻辑**: 配置了 `EmbeddingStoreContentRetriever`，在用户提问时检索最相关的 5 个片段，相关度阈值设定为 0.75。

## 3. 工具调用 (Tool Use)

Agent 具备扩展能力，能够执行 Java 定义的各种“工具”来获取外部实时信息。

### 已实现工具：
1. **`InterviewQuestionTool`**
   - **功能**: 从指定的网页 URL 中抓取并解析面试题和答案。
   - **实现原理**: 利用 **Jsoup** 对网页进行爬取，过滤掉无用的 HTML 标签（如 script, nav, footer 等），提取核心文本内容（h1-h4, p, li）。
   - **交互流程**: 当 LLM 判定需要从特定网页获取面试题时，会自动调用 `scrapeInterviewQuestions(url)` 方法，并将结果整合进最终回复。

2. **MCP 工具提供者 (MCP Tool Provider)**
   - **功能**: 通过 Model Context Protocol (MCP) 连接外部工具服务，扩展 Agent 的能力边界。
   - **实现原理**: 在 `McpConfig` 中配置 HTTP 传输，连接文心一言 MCP 服务（支持网络搜索等工具）。
   - **交互流程**: LLM 根据用户需求自动选择调用 MCP 工具，通过 `mcpToolProvider` 统一管理。

## 4. 接口与调用

项目通过 REST API 暴露 AI 能力，并提供了完整的 Vue.js 前端聊天界面。

### 后端 API
1. **流式对话接口** (主要)
   - 端点: `GET /api/chat?memoryId={id}&message={用户消息}`
   - 协议: Server-Sent Events (SSE)
   - 响应格式: `Flux<ServerSentEvent<String>>`，实时返回 AI 回复的文本片段
   - 控制器: `QwenChatModelController`，调用 `AiCodeHelperService.chatStream()`
   - 会话管理: 通过 `memoryId` 参数区分不同会话，支持多轮对话上下文

2. **同步对话接口** (兼容)
   - 端点: `AiCodeHelperService.chat()` 方法
   - 返回完整回复字符串，适用于非流式场景

3. **结构化输出接口**
   - `AiCodeHelperService.chatForReport()` 返回 `Report` 对象，包含名字和建议列表，方便前端展示。

### 前端聊天界面
- **技术栈**: Vue.js + Vite，通过 EventSource 连接后端 SSE 流
- **核心功能**:
  - 实时显示用户和 AI 对话消息
  - 流式输出：AI 回复逐字显示
  - 会话持久化：使用 `sessionStorage` 保存 `memoryId`，刷新页面不丢失上下文
  - 响应式布局，支持移动端
- **部署**: 前端独立运行于 Vite 开发服务器，后端 Spring Boot 服务运行于 `http://localhost:8081`，通过 CORS 配置允许跨域请求。

## 5. 项目结构参考

```text
src/main/java/com/marlin/aicodehelper/
├── ai/
│   ├── AiCodeHelperService.java           # AI 服务接口定义
│   ├── AiCodeHelperServiceFactory.java    # Agent 组装工厂（含流式、MCP、保护机制）
│   ├── AiCodeHelper.java                  # 应用主类（可选）
│   ├── rag/
│   │   └── RagConfig.java                 # RAG 文档检索配置
│   ├── tools/
│   │   └── InterviewQuestionTool.java     # 面试题爬虫工具
│   ├── mcp/
│   │   └── McpConfig.java                 # MCP 工具提供者配置
│   ├── guardrail/
│   │   └── SafeInputGuardrail.java        # 输入保护机制（敏感词过滤）
│   ├── model/
│   │   └── QwenChatModelConfig.java       # 通义千问模型配置（含监听器）
│   └── listener/
│       └── MyConfiguration.java           # 聊天模型监听器配置
├── config/
│   └── CorsConfig.java                    # 全局跨域配置
└── Controller/
    └── QwenChatModelController.java       # 控制层接口（流式 SSE 响应）

ai-code-helper-frontend/                  # Vue.js 前端项目
├── src/
│   ├── App.vue                            # 聊天界面主组件
│   └── main.js                            # 应用入口
├── index.html
└── package.json
```

## 6. 未来展望

### 已实现的功能 ✅
- **流式输出**: 已支持 `StreamingChatModel` 并通过 Server-Sent Events (SSE) 提供实时响应。
- **MCP 集成**: 已接入 Model Context Protocol (MCP)，连接文心一言 MCP 服务，扩展工具调用能力。
- **输入保护机制**: 已集成 `SafeInputGuardrail` 对用户输入进行敏感词过滤。
- **前端聊天界面**: 已开发 Vue.js 前端，实现流式对话界面。

### 待开发的功能 🚀
- **多会话管理**: 当前使用简单内存存储，未来可扩展至持久化存储（如 Redis）。
- **用户认证与授权**: 增加用户登录、权限管理，实现个性化对话历史。
- **更多工具集成**: 扩展 MCP 工具生态，接入更多外部服务（如代码执行、文档搜索等）。
- **部署优化**: 容器化部署（Docker），前后端一体化打包。
