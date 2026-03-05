package com.marlin.aicodehelper.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marlin.aicodehelper.ai.chatMemory.ChatMessageEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessageEntity> {
}
