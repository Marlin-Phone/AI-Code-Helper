package com.marlin.aicodehelper.ai.chatMemory;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("chat_message_history")
public class ChatMessageEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String memoryId;
    private String role;     // USER, AI, SYSTEM
    private String content;  // 消息文本内容
    private String rawJson;  // 整个 ChatMessage 的 JSON（含元数据）
    private LocalDateTime createdAt;
}