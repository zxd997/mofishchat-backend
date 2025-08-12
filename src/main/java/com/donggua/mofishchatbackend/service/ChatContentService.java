package com.donggua.mofishchatbackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.donggua.mofishchatbackend.dto.ChatMessageDto;
import com.donggua.mofishchatbackend.entity.ChatContent;

import java.util.List;

/**
 * 聊天内容服务接口
 */
public interface ChatContentService extends IService<ChatContent> {

    /**
     * 保存聊天消息
     * @param chatMessageDto 聊天消息DTO
     * @return 保存后的消息
     */
    ChatMessageDto saveChatMessage(ChatMessageDto chatMessageDto);

    /**
     * 获取最新的聊天消息
     * @param limit 限制条数
     * @return 聊天消息列表
     */
    List<ChatMessageDto> getLatestMessages(int limit);

    /**
     * 获取所有聊天消息
     * @return 聊天消息列表
     */
    List<ChatMessageDto> getAllMessages();
} 