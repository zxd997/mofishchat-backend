package com.donggua.mofishchatbackend.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ChatWebSocketHandler implements WebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 存储连接的用户
    private final Map<WebSocketSession, UserInfo> users = new ConcurrentHashMap<>();
    
    // 消息历史（内存存储，实际应用中可以存数据库）
    private final List<Map<String, Object>> messages = Collections.synchronizedList(new ArrayList<>());
    
    // 消息类型常量
    private static final String USER_JOIN = "user_join";
    private static final String USER_LEAVE = "user_leave";
    private static final String CHAT_MESSAGE = "chat_message";
    private static final String ROBOT_COMMAND = "robot_command";
    private static final String TOPIC_CHANGE = "topic_change";
    private static final String USER_LIST = "user_list";
    private static final String MESSAGE_HISTORY = "message_history";
    
    // 机器人回复
    private final Map<String, List<String>> robotResponses = new HashMap<>();
    
    // 话题列表
    private final List<String> topics = Arrays.asList(
        "今天你装忙了吗？",
        "分享一个摸鱼小技巧", 
        "老板不在的时候你在干什么？",
        "最喜欢的摸鱼网站是什么？",
        "如果摸鱼是一门艺术，你是什么级别？",
        "说说你的摸鱼日常",
        "摸鱼被发现的尴尬时刻",
        "理想的工作状态是什么样的？"
    );
    
    private String currentTopic = topics.get(0);
    
    public ChatWebSocketHandler() {
        initRobotResponses();
    }
    
    private void initRobotResponses() {
        robotResponses.put("/joke", Arrays.asList(
            "为什么程序员总是分不清圣诞节和万圣节？\n因为 Oct 31 == Dec 25 😄",
            "为什么程序员喜欢黑暗？\n因为光明会产生bug！💡➡️🐛", 
            "程序员的三大美德：懒惰、急躁、傲慢\n所以我们才需要摸鱼 😎",
            "为什么程序员总是戴耳机？\n因为这样别人就不会打扰我们摸鱼了 🎧"
        ));
        
        robotResponses.put("/excuse", Arrays.asList(
            "🏥 建议：家里水管爆了，需要在家等维修师傅\n成功率：⭐⭐⭐⭐☆\n使用过的同事：还没有人用过哦～",
            "🚗 建议：车子突然坏了，需要等拖车\n成功率：⭐⭐⭐☆☆\n使用过的同事：2人",
            "👵 建议：奶奶生病了，需要陪她去医院\n成功率：⭐⭐⭐⭐⭐\n使用过的同事：1人",
            "📱 建议：手机丢了，需要去补办卡\n成功率：⭐⭐⭐☆☆\n使用过的同事：3人"
        ));
        
        robotResponses.put("/rant", Arrays.asList(
            "老板又在画饼了，说什么\"我们是一家人\"，家人会让你996吗？😤",
            "为什么开会总是没有结论？大家聚在一起就是为了浪费时间吗？🙄", 
            "说好的工作量，怎么越做越多？这就是传说中的工作膨胀吗？📈",
            "同事总是甩锅，出了问题就找别人背责任，太难了 😮‍💨"
        ));
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("👋 新用户连接: {}", session.getId());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        try {
            String payload = message.getPayload().toString();
            JsonNode messageNode = objectMapper.readTree(payload);
            String type = messageNode.get("type").asText();
            
            switch (type) {
                case USER_JOIN:
                    handleUserJoin(session, messageNode);
                    break;
                case CHAT_MESSAGE:
                    handleChatMessage(session, messageNode);
                    break;
                case TOPIC_CHANGE:
                    handleTopicChange();
                    break;
                default:
                    log.warn("未知消息类型: {}", type);
            }
        } catch (Exception e) {
            log.error("❌ 消息处理错误", e);
        }
    }
    
    private void handleUserJoin(WebSocketSession session, JsonNode messageNode) throws IOException {
        String nickname = messageNode.get("nickname").asText();
        String userId = UUID.randomUUID().toString();
        
        UserInfo userInfo = new UserInfo(userId, nickname, LocalDateTime.now());
        users.put(session, userInfo);
        
        log.info("✅ 用户 {} 加入聊天室", nickname);
        
        // 发送历史消息给新用户
        ObjectNode historyMessage = objectMapper.createObjectNode();
        historyMessage.put("type", MESSAGE_HISTORY);
        historyMessage.set("messages", objectMapper.valueToTree(messages.subList(Math.max(0, messages.size() - 20), messages.size())));
        historyMessage.put("currentTopic", currentTopic);
        session.sendMessage(new TextMessage(historyMessage.toString()));
        
        // 广播用户加入消息
        Map<String, Object> joinMessage = createMessage(nickname + " 加入了聊天室 🎉", "系统", "system");
        messages.add(joinMessage);
        
        ObjectNode joinBroadcast = objectMapper.createObjectNode();
        joinBroadcast.put("type", "system");
        joinBroadcast.putAll((ObjectNode) objectMapper.valueToTree(joinMessage));
        broadcast(joinBroadcast.toString(), null);
        
        // 更新用户列表
        sendUserList();
    }
    
    private void handleChatMessage(WebSocketSession session, JsonNode messageNode) throws IOException {
        UserInfo user = users.get(session);
        if (user == null) return;
        
        String content = messageNode.get("content").asText();
        
        // 检查是否是机器人命令
        if (content.startsWith("/")) {
            handleRobotCommand(session, user, content);
        } else {
            // 普通聊天消息
            Map<String, Object> chatMessage = createMessage(content, user.getNickname(), CHAT_MESSAGE);
            messages.add(chatMessage);
            
            ObjectNode messageBroadcast = objectMapper.createObjectNode();
            messageBroadcast.put("type", CHAT_MESSAGE);
            messageBroadcast.putAll((ObjectNode) objectMapper.valueToTree(chatMessage));
            broadcastMessage(messageBroadcast.toString(), session);
            
            log.info("💬 {}: {}", user.getNickname(), content);
        }
    }
    
    private void handleRobotCommand(WebSocketSession session, UserInfo user, String command) throws IOException {
        // 先广播用户的命令消息
        Map<String, Object> userMessage = createMessage(command, user.getNickname(), CHAT_MESSAGE);
        messages.add(userMessage);
        
        ObjectNode userBroadcast = objectMapper.createObjectNode();
        userBroadcast.put("type", CHAT_MESSAGE);
        userBroadcast.putAll((ObjectNode) objectMapper.valueToTree(userMessage));
        broadcastMessage(userBroadcast.toString(), session);
        
        // 延迟发送机器人回复
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    String robotResponse = generateRobotResponse(command.split(" ")[0]);
                    Map<String, Object> robotMessage = createMessage(robotResponse, "🤖 摸鱼机器人", "robot");
                    messages.add(robotMessage);
                    
                    ObjectNode robotBroadcast = objectMapper.createObjectNode();
                    robotBroadcast.put("type", "robot");
                    robotBroadcast.putAll((ObjectNode) objectMapper.valueToTree(robotMessage));
                    broadcast(robotBroadcast.toString(), null);
                } catch (IOException e) {
                    log.error("机器人回复发送失败", e);
                }
            }
        }, 1000);
    }
    
    private void handleTopicChange() throws IOException {
        // 更换话题
        String oldTopic = currentTopic;
        do {
            currentTopic = topics.get(new Random().nextInt(topics.size()));
        } while (currentTopic.equals(oldTopic));
        
        Map<String, Object> topicMessage = createMessage("话题已更新：" + currentTopic, "系统", "system");
        messages.add(topicMessage);
        
        ObjectNode topicBroadcast = objectMapper.createObjectNode();
        topicBroadcast.put("type", TOPIC_CHANGE);
        topicBroadcast.put("newTopic", currentTopic);
        topicBroadcast.putAll((ObjectNode) objectMapper.valueToTree(topicMessage));
        broadcast(topicBroadcast.toString(), null);
        
        log.info("📝 话题更换为: {}", currentTopic);
    }
    
    private String generateRobotResponse(String command) {
        List<String> responses = robotResponses.get(command);
        if (responses != null && !responses.isEmpty()) {
            return responses.get(new Random().nextInt(responses.size()));
        }
        return "我不太理解你的意思呢，试试这些命令：\n/joke - 讲个冷笑话\n/excuse - 生成请假理由\n/rant - 吐槽老板";
    }
    
    private Map<String, Object> createMessage(String content, String author, String type) {
        Map<String, Object> message = new HashMap<>();
        message.put("id", UUID.randomUUID().toString());
        message.put("content", content);
        message.put("author", author);
        message.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        message.put("type", type);
        return message;
    }
    
    // 广播消息给所有用户
    private void broadcast(String message, WebSocketSession excludeSession) throws IOException {
        for (WebSocketSession session : users.keySet()) {
            if (session.isOpen() && !session.equals(excludeSession)) {
                session.sendMessage(new TextMessage(message));
            }
        }
    }
    
    // 发送消息给所有用户，包括发送者（但标记isOwn）
    private void broadcastMessage(String messageJson, WebSocketSession sender) throws IOException {
        ObjectNode messageNode = (ObjectNode) objectMapper.readTree(messageJson);
        
        for (WebSocketSession session : users.keySet()) {
            if (session.isOpen()) {
                ObjectNode messageToSend = messageNode.deepCopy();
                messageToSend.put("isOwn", session.equals(sender));
                session.sendMessage(new TextMessage(messageToSend.toString()));
            }
        }
    }
    
    // 发送用户列表
    private void sendUserList() throws IOException {
        List<Map<String, Object>> userList = new ArrayList<>();
        for (UserInfo user : users.values()) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("nickname", user.getNickname());
            userMap.put("joinTime", user.getJoinTime().toString());
            userList.add(userMap);
        }
        
        ObjectNode userListMessage = objectMapper.createObjectNode();
        userListMessage.put("type", USER_LIST);
        userListMessage.set("users", objectMapper.valueToTree(userList));
        
        broadcast(userListMessage.toString(), null);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("❌ WebSocket传输错误", exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        UserInfo user = users.get(session);
        if (user != null) {
            log.info("👋 用户 {} 离开聊天室", user.getNickname());
            
            // 广播用户离开消息
            Map<String, Object> leaveMessage = createMessage(
                user.getNickname() + " 离开了聊天室 👋", "系统", "system");
            messages.add(leaveMessage);
            
            ObjectNode leaveBroadcast = objectMapper.createObjectNode();
            leaveBroadcast.put("type", "system");
            leaveBroadcast.putAll((ObjectNode) objectMapper.valueToTree(leaveMessage));
            
            // 从用户列表中移除
            users.remove(session);
            
            // 广播离开消息和更新用户列表
            broadcast(leaveBroadcast.toString(), null);
            sendUserList();
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
    
    // 用户信息内部类
    private static class UserInfo {
        private final String id;
        private final String nickname;
        private final LocalDateTime joinTime;
        
        public UserInfo(String id, String nickname, LocalDateTime joinTime) {
            this.id = id;
            this.nickname = nickname;
            this.joinTime = joinTime;
        }
        
        public String getId() { return id; }
        public String getNickname() { return nickname; }
        public LocalDateTime getJoinTime() { return joinTime; }
    }
}
