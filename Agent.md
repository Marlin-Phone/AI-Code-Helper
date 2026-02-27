# AI Code Helper Agent 文档

本项目是一个基于 **Spring Boot** 和 **LangChain4j** 构建的智能编程与求职辅助 Agent。它利用 LLM（通常为阿里巴巴通义千问 Qwen）的能力，结合 RAG（检索增强生成）和工具调用技术，为用户提供专业的编程学习建议、面试技巧及求职指导。

## 1. 核心架构

Agent 的核心实现在 `AiCodeHelperServiceFactory` 类中，通过 LangChain4j 的 `AiServices` 声明式定义。

### 关键组件：
- **LLM 模型**: 接入 DashScope 中的通义千问（Qwen）聊天模型。
- **对话记忆 (Chat Memory)**: 使用 `MessageWindowChatMemory` 保留最近 10 条消息，支持多轮会话上下文理解。
- **系统提示词 (System Prompt)**: 统一配置在 `src/main/resources/system-prompt.txt` 中，明确了 Agent 的四大人格定位：编程学习路线规划、项目学习建议、求职指南、高频面试题分享。

## 2. RAG (检索增强生成) 逻辑

为了提供更准确、更实时的信息（例如项目特定的文档或最新的求职攻略），项目集成了 RAG 机制。

- **文档加载**: `RagConfig` 类负责自动加载 `src/main/resources/docs` 目录下的 Markdown 文档。
- **预处理**: 使用 `DocumentByParagraphSplitter` 将长文档按段落切分（每段约 1000 字符，200 字符重叠）。
- **向量存储**: 采用 `InMemoryEmbeddingStore`（内存向量数据库）存储经过 Embedding 模型向量化后的文本片段。
- **检索逻辑**: 配置了 `EmbeddingStoreContentRetriever`，在用户提问时检索最相关的 5 个片段，相关度阈值设定为 0.75。

## 3. 工具调用 (Tool Use)

Agent 具备扩展能力，能够执行 Java 定义的各种“工具”来获取外部实时信息。

### 已实现工具：`InterviewQuestionTool`
- **功能**: 从指定的网页 URL 中抓取并解析面试题和答案。
- **实现原理**: 利用 **Jsoup** 对网页进行爬取，过滤掉无用的 HTML 标签（如 script, nav, footer 等），提取核心文本内容（h1-h4, p, li）。
- **交互流程**: 当 LLM 判定需要从特定网页获取面试题时，会自动调用 `scrapeInterviewQuestions(url)` 方法，并将结果整合进最终回复。

## 4. 接口与调用

项目通过 REST API 暴露 AI 能力：

- **简单对话**: `GET /chat?message=...` (由 `QwenChatModelController` 处理)
- **结构化输出**: `AiCodeHelperService` 支持返回 `Report` 对象，包含名字和建议列表，方便前端展示。

## 5. 项目结构参考

```text
src/main/java/com/marlin/aicodehelper/
├── ai/
│   ├── AiCodeHelperService.java       # AI 服务接口定义
│   ├── AiCodeHelperServiceFactory.java# Agent 组装工厂
│   ├── rag/
│   │   └── RagConfig.java             # RAG 文档检索配置
│   └── tools/
│       └── InterviewQuestionTool.java # 面试题爬虫工具
└── Controller/
    └── QwenChatModelController.java   # 控制层接口
```

## 6. 未来展望

- **流式输出**: 支持 `StreamingChatModel` 以提升用户体验。
- **MCP 集成**: 接入 Model Context Protocol (MCP) 以支持更丰富的外部工具生态。
- **多会话管理**: 当前使用简单内存存储，未来可扩展至持久化存储（如 Redis）。
