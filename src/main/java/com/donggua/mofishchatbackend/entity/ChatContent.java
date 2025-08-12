package com.donggua.mofishchatbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 聊天内容实体类
 */
@Data
@Accessors(chain = true)
@TableName("chat_content")
public class ChatContent {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 发送消息的用户ID，如果不是用户消息，这里为-1
     */
    @TableField("user_id")
    private String userId;

    /**
     * 消息类型：0普通用户消息，1系统消息，2机器人消息
     */
    @TableField("type")
    private Integer type;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 创建人
     */
    @TableField("creator")
    private String creator;

    /**
     * 修改人
     */
    @TableField("modifier")
    private String modifier;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField("modify_time")
    private LocalDateTime modifyTime;
} 