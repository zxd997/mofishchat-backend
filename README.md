# 摸鱼聊天室后端服务

## 项目简介

这是摸鱼聊天室的Java Spring Boot后端服务，负责处理聊天消息的存储和API接口。

## 技术栈

- Java 17
- Spring Boot 3.5.4
- MyBatis Plus 3.5.8
- MySQL 8.0+
- Maven

## 数据库配置

### 1. 创建数据库

```sql
CREATE DATABASE mofishchat CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

### 2. 创建聊天消息表

```sql
USE mofishchat;

CREATE TABLE `chat_content` (
  `id` bigint NOT NULL,
  `user_id` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '发送消息的用户id，如果不是用户消息，这里为-1',
  `type` int NOT NULL COMMENT '消息类型：0普通用户消息，1系统消息，2机器人消息',
  `content` varchar(5000) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `creator` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `modifier` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
```

### 3. 修改数据库连接配置

编辑 `src/main/resources/application.properties`，修改数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mofishchat?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
spring.datasource.username=你的数据库用户名
spring.datasource.password=你的数据库密码
```

## 启动步骤

### 1. 安装依赖

```bash
mvn clean install
```

### 2. 启动服务

```bash
mvn spring-boot:run
```

或者在IDE中直接运行 `MofishchatBackendApplication.java`

### 3. 验证服务

访问健康检查接口：
```
GET http://localhost:8081/api/chat/health
```

期望返回：
```json
{
  "code": 200,
  "message": "success",
  "data": "聊天服务运行正常"
}
```

## API接口

### 1. 保存聊天消息

```
POST /api/chat/save
Content-Type: application/json

{
  "content": "消息内容",
  "author": "发送者昵称",
  "type": 0,
  "userId": "用户ID"
}
```

### 2. 获取最新消息

```
GET /api/chat/latest?limit=50
```

### 3. 获取所有消息

```
GET /api/chat/all
```

## 项目结构

```
src/main/java/com/donggua/mofishchatbackend/
├── entity/           # 实体类
├── dto/             # 数据传输对象
├── mapper/          # MyBatis Mapper接口（DAO层）
├── service/         # 业务逻辑层
├── controller/      # 控制器层
├── common/          # 通用类
└── config/          # 配置类
```

## 消息类型说明

- 0：普通用户消息
- 1：系统消息
- 2：机器人消息

## 注意事项

1. 确保MySQL服务已启动
2. 确保数据库连接配置正确
3. 前端服务需要运行在不同端口（如3000），避免端口冲突
4. 本服务默认允许所有跨域请求，生产环境请配置具体的域名 