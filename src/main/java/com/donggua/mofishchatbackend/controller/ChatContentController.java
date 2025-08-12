package com.donggua.mofishchatbackend.controller;

import com.donggua.mofishchatbackend.common.Result;
import com.donggua.mofishchatbackend.dto.ChatMessageDto;
import com.donggua.mofishchatbackend.service.ChatContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天内容控制器
 */
@RestController
@RequestMapping("/api/chat")
public class ChatContentController {

    @Autowired
    private ChatContentService chatContentService;

    /**
     * 保存聊天消息
     */
    @PostMapping("/save")
    public Result<ChatMessageDto> saveChatMessage(@RequestBody ChatMessageDto chatMessageDto) {
        try {
            ChatMessageDto savedMessage = chatContentService.saveChatMessage(chatMessageDto);
            return Result.success(savedMessage);
        } catch (Exception e) {
            return Result.error("保存消息失败: " + e.getMessage());
        }
    }

    /**
     * 获取最新的聊天消息
     */
    @GetMapping("/latest")
    public Result<List<ChatMessageDto>> getLatestMessages(@RequestParam(defaultValue = "50") int limit) {
        try {
            List<ChatMessageDto> messages = chatContentService.getLatestMessages(limit);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error("获取最新消息失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有聊天消息
     */
    @GetMapping("/all")
    public Result<List<ChatMessageDto>> getAllMessages() {
        try {
            List<ChatMessageDto> messages = chatContentService.getAllMessages();
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error("获取所有消息失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("聊天服务运行正常");
    }
}
