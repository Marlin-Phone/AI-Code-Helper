package com.marlin.aicodehelper.ai.chatMemory;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marlin.aicodehelper.Mapper.ChatMessageMapper;
import dev.langchain4j.data.message.*;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PersistentChatMemoryStore implements ChatMemoryStore {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    /**
     * AI 获取历史记忆时调用：只获取最近的 20 条
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        // 1. 从 DB 查询最近 20 条消息，按 ID 倒序
        List<ChatMessageEntity> entities = chatMessageMapper.selectList(
                new LambdaQueryWrapper<ChatMessageEntity>()
                        .eq(ChatMessageEntity::getMemoryId, memoryId.toString())
                        .orderByDesc(ChatMessageEntity::getId)
                        .last("LIMIT 20")
        );

        // 2. 倒序取回来的，需要反转回正序（时间先后顺序）
        Collections.reverse(entities);

        // 3. 将 JSON 还原为 ChatMessage 对象
        return entities.stream()
                .map(entity -> ChatMessageDeserializer.messageFromJson(entity.getRawJson()))
                .collect(Collectors.toList());
    }

    /**
     * 每次有新消息时调用：存入最后一条消息实现“无限追加”
     */
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        if (messages == null || messages.isEmpty()) return;

        // 获取最新的一条消息（通常是刚产生的 UserMessage 或 AiMessage）
        ChatMessage lastMessage = messages.get(messages.size() - 1);

        // 构造实体对象
        ChatMessageEntity entity = ChatMessageEntity.builder()
                .memoryId(memoryId.toString())
                .role(lastMessage.type().name()) // USER, AI, SYSTEM
                .content(extractText(lastMessage))
                .rawJson(ChatMessageSerializer.messageToJson(lastMessage))
                .createdAt(LocalDateTime.now())
                .build();

        // 插入数据库
        chatMessageMapper.insert(entity);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        chatMessageMapper.delete(
                new LambdaQueryWrapper<ChatMessageEntity>()
                        .eq(ChatMessageEntity::getMemoryId, memoryId.toString())
        );
    }

    // 辅助方法：提取消息中的文本内容
    private String extractText(ChatMessage message) {
        if (message instanceof UserMessage) return ((UserMessage) message).contents().get(0).toString(); // 简化处理
        if (message instanceof AiMessage) return ((AiMessage) message).text();
        if (message instanceof SystemMessage) return ((SystemMessage) message).text();
        return "";
    }
}