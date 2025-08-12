package com.donggua.mofishchatbackend.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 聊天消息DTO
 */
@Data
@Accessors(chain = true)
public class ChatMessageDto {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 发送消息的用户ID
     */
    private String userId;

    /**
     * 消息类型：0普通用户消息，1系统消息，2机器人消息
     */
    @NotNull(message = "消息类型不能为空")
    private Integer type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 创建人/发送者昵称
     */
    private String author;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 时间戳（格式化后的时间）
     */
    private String timestamp;

    /**
     * 是否为当前用户发送的消息
     */
    private Boolean isOwn;
}
