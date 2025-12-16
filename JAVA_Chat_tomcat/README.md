# Jakarta EE 在线聊天室项目

一个基于 Tomcat 10.1+ 和 Jakarta EE 9+ 的实时在线聊天室应用，使用 WebSocket 实现实时通信。

## 功能特性

1. **用户管理**：
   - 无需注册，输入用户名即可加入聊天室
   - 用户名唯一性检查
   - 实时在线用户列表显示

2. **聊天功能**：
   - 实时群聊（公聊）
   - 文本消息支持
   - 消息包含发送者和时间戳

3. **技术特点**：
   - Jakarta EE 9+ (Servlet 6.0, WebSocket 2.2)
   - 线程安全设计
   - 中文编码完整支持
   - 响应式界面设计

## 技术架构

- **后端**：Jakarta EE 9+, Tomcat 10.1+ 或 Tomcat 11
- **前端**：HTML5, CSS3, JavaScript, WebSocket API
- **构建工具**：Maven

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/chat/
│   │       ├── entity/        # 实体类
│   │       ├── handler/       # WebSocket处理器
│   │       ├── servlet/       # Servlet控制器
│   │       └── util/          # 工具类
│   └── webapp/
│       ├── css/               # 样式文件
│       ├── js/                # JavaScript文件
│       ├── WEB-INF/
│       │   └── web.xml        # 配置文件
│       ├── login.jsp          # 登录页面
│       └── index.jsp          # 聊天室主页
├── pom.xml                    # Maven配置文件
└── README.md                  # 项目说明文档
```

## 核心组件说明

### 1. 实体类 (Entity)

- [ChatMessage.java](src/main/java/com/chat/entity/ChatMessage.java)：聊天消息实体
- [User.java](src/main/java/com/chat/entity/User.java)：用户实体

### 2. 工具类 (Util)

- [DatabaseUtil.java](src/main/java/com/chat/util/DatabaseUtil.java)：内存消息存储工具

### 3. 处理器 (Handler)

- [ChatWebSocketHandler.java](src/main/java/com/chat/handler/ChatWebSocketHandler.java)：WebSocket消息处理

### 4. 控制器 (Servlet)

- [LoginServlet.java](src/main/java/com/chat/servlet/LoginServlet.java)：用户登录处理

### 5. 前端页面

- [login.jsp](src/main/webapp/login.jsp)：登录页面
- [index.jsp](src/main/webapp/index.jsp)：聊天室主页面
- [style.css](src/main/webapp/css/style.css)：样式表
- [chat.js](src/main/webapp/js/chat.js)：聊天功能JavaScript

## 部署与运行

### 1. 环境要求

- JDK 11 或更高版本
- Apache Tomcat 10.1+ 或 Tomcat 11
- IntelliJ IDEA 2023+（推荐）

### 2. IntelliJ IDEA 配置步骤

1. 打开 IntelliJ IDEA
2. 选择 "Open" 或 "Import Project"
3. 选择项目根目录
4. 等待 IDEA 识别为 Maven 项目并导入依赖

### 3. Tomcat 服务器配置

1. 打开 IDEA，点击菜单栏 "Run" -> "Edit Configurations..."
2. 点击左上角 "+" 号，选择 "Tomcat Server" -> "Local"
3. 在 "Application server" 中指定 Tomcat 10.1+ 或 Tomcat 11 的安装路径
4. 切换到 "Deployment" 选项卡
5. 点击 "+" 号，选择 "Artifact" -> "JAVA_Chat_tomcat:war exploded"
6. 在 "Application context" 中填写 `/JAVA_Chat_tomcat`
7. 点击 "OK" 保存配置

### 4. 运行项目

1. 确保已完成上述 Tomcat 配置
2. 点击 IDEA 中的 "Run" 按钮或按 `Shift + F10`
3. 等待 Tomcat 启动完成
4. 在浏览器中访问 `http://localhost:8080/JAVA_Chat_tomcat/`


## 核心逻辑说明

### 1. WebSocket 连接管理

[ChatWebSocketHandler.java](src/main/java/com/chat/handler/ChatWebSocketHandler.java) 处理所有 WebSocket 通信：

- `onOpen`: 新连接建立时调用
- `onMessage`: 接收客户端消息时调用
- `onClose`: 连接关闭时调用
- `onError`: 发生错误时调用

### 2. 消息存储逻辑

所有聊天消息都会通过 [DatabaseUtil.java](src/main/java/com/chat/util/DatabaseUtil.java) 保存到内存中：

1. 消息接收后立即保存到内存列表
2. 消息仅在应用运行期间保存，重启后丢失

### 3. 在线用户管理

使用 `ConcurrentHashMap` 存储在线用户信息，保证线程安全：

- 用户登录时添加到在线列表
- 用户断开连接时从列表中移除
- 实时广播更新后的用户列表

## 常见问题排查

### 1. WebSocket 连接失败

**问题现象**：无法建立 WebSocket 连接或连接频繁断开

**解决方案**：
- 检查 WebSocket 地址是否正确：`ws://localhost:8080/JAVA_Chat_tomcat/chat`
- 确认 Tomcat 版本为 10.1+ 或 Tomcat 11（支持 Jakarta EE）
- 检查防火墙设置是否阻止了 WebSocket 通信

### 2. 中文乱码问题

**问题现象**：界面上出现乱码字符

**解决方案**：
- 确认所有 JSP 页面都有正确的编码声明：`<%@ page contentType="text/html;charset=UTF-8" language="java" %>`
- 确认 Servlet 中设置了正确的字符编码：
  ```java
  request.setCharacterEncoding("UTF-8");
  response.setCharacterEncoding("UTF-8");
  response.setContentType("text/html;charset=UTF-8");
  ```

### 3. 用户名重复问题

**问题现象**：多个用户可以使用相同用户名

**解决方案**：
- 检查 [ChatWebSocketHandler.java](src/main/java/com/chat/handler/ChatWebSocketHandler.java) 中的 `isUsernameExists` 方法
- 确认在线用户列表正确维护



## 浏览器兼容性

项目已测试以下浏览器兼容性：
- Google Chrome 最新版
- Mozilla Firefox 最新版
- Microsoft Edge 最新版

## 扩展建议

1. **安全性增强**：
   - 添加 XSS 防护
   - 实现消息过滤和敏感词检测
   - 添加 HTTPS 支持

2. **功能扩展**：
   - 添加私聊功能
   - 支持表情符号和图片传输
   - 实现消息撤回和编辑功能
   - 添加聊天室房间概念

3. **性能优化**：
   - 实现消息分页加载
   - 添加数据库索引优化查询
   - 使用连接池管理数据库连接

## 许可证

本项目仅供学习交流使用，不提供任何商业授权。