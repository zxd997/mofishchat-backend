package com.donggua.mofishchatbackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.donggua.mofishchatbackend.dto.ChatMessageDto;
import com.donggua.mofishchatbackend.entity.ChatContent;
import com.donggua.mofishchatbackend.mapper.ChatContentMapper;
import com.donggua.mofishchatbackend.service.ChatContentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天内容服务实现类
 */
@Service
public class ChatContentServiceImpl extends ServiceImpl<ChatContentMapper, ChatContent> implements ChatContentService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public ChatMessageDto saveChatMessage(ChatMessageDto chatMessageDto) {
        ChatContent chatContent = new ChatContent();
        BeanUtils.copyProperties(chatMessageDto, chatContent);
        
        // 设置创建时间
        chatContent.setCreateTime(LocalDateTime.now());
        chatContent.setModifyTime(LocalDateTime.now());
        
        // 设置创建人
        if (chatMessageDto.getAuthor() != null) {
            chatContent.setCreator(chatMessageDto.getAuthor());
        }
        
        // 如果没有设置用户ID，且是用户消息，则使用作者名作为用户ID
        if (chatContent.getUserId() == null && chatContent.getType() == 0) {
            chatContent.setUserId(chatMessageDto.getAuthor());
        } else if (chatContent.getType() != 0) {
            // 系统消息和机器人消息设置用户ID为-1
            chatContent.setUserId("-1");
        }
        
        // 保存到数据库
        save(chatContent);
        
        // 转换为DTO返回
        return convertToDto(chatContent);
    }

    @Override
    public List<ChatMessageDto> getLatestMessages(int limit) {
        List<ChatContent> chatContents = baseMapper.selectLatestMessages(limit);
        // 反转列表，使最新的消息在最后
        Collections.reverse(chatContents);
        return chatContents.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessageDto> getAllMessages() {
        QueryWrapper<ChatContent> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("create_time");
        List<ChatContent> chatContents = list(queryWrapper);
        return chatContents.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 将实体转换为DTO
     */
    private ChatMessageDto convertToDto(ChatContent chatContent) {
        ChatMessageDto dto = new ChatMessageDto();
        BeanUtils.copyProperties(chatContent, dto);
        
        // 设置作者
        dto.setAuthor(chatContent.getCreator());
        
        // 格式化时间戳
        if (chatContent.getCreateTime() != null) {
            dto.setTimestamp(chatContent.getCreateTime().format(TIME_FORMATTER));
        }
        
        // 设置是否为自己的消息（这里暂时设为false，前端需要根据当前用户判断）
        dto.setIsOwn(false);
        
        return dto;
    }
} 