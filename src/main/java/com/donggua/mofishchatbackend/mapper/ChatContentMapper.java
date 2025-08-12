package com.donggua.mofishchatbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.donggua.mofishchatbackend.entity.ChatContent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 聊天内容Mapper
 */
@Mapper
public interface ChatContentMapper extends BaseMapper<ChatContent> {

    /**
     * 获取最新的聊天消息
     * @param limit 限制条数
     * @return 聊天消息列表
     */
    @Select("SELECT * FROM chat_content ORDER BY create_time DESC LIMIT #{limit}")
    List<ChatContent> selectLatestMessages(int limit);
} 