package com.chat.handler;

import com.chat.entity.ChatMessage;
import com.chat.entity.User;
import com.chat.util.DatabaseUtil;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket处理器，处理聊天室中的实时消息
 */
@ServerEndpoint("/chat")
public class ChatWebSocketHandler {

    // 存储所有连接的会话
    private static Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
    
    // 存储在线用户，使用线程安全的ConcurrentHashMap
    private static ConcurrentHashMap<String, User> onlineUsers = new ConcurrentHashMap<>();
    
    // 存储会话与用户名的映射关系
    private static Map<Session, String> sessionUserMap = new ConcurrentHashMap<>();

    /**
     * 当有新连接建立时调用
     *
     * @param session 新建立的会话
     */
    @OnOpen
    public void onOpen(Session session) {
        // 将新会话添加到会话集合中
        sessions.add(session);
        System.out.println("新的WebSocket连接已建立，当前会话ID: " + session.getId());
    }

    /**
     * 当收到客户端消息时调用
     *
     * @param message 客户端发送的消息内容
     * @param session 发送消息的会话
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            // 获取该会话对应的用户名
            String username = sessionUserMap.get(session);
            
            // 如果还没有关联用户名，则认为这是第一条消息，格式为USERNAME|MESSAGE_CONTENT
            if (username == null) {
                String[] parts = message.split("\\|", 2);
                if (parts.length < 2) {
                    session.getBasicRemote().sendText("错误: 消息格式不正确");
                    return;
                }
                
                username = parts[0];
                String content = parts[1];
                
                // 检查用户名是否已存在
                if (isUsernameExists(username)) {
                    session.getBasicRemote().sendText("错误: 用户名已被占用");
                    session.close();
                    return;
                }
                
                // 将会话与用户名关联
                sessionUserMap.put(session, username);
                
                // 添加用户到在线用户列表
                onlineUsers.put(username, new User(username));
                
                // 广播更新后的用户列表
                broadcastUserList();
                
                // 如果内容不是"加入了聊天室"，才发送消息
                if (!"加入了聊天室".equals(content)) {
                    // 创建聊天消息对象
                    ChatMessage chatMessage = new ChatMessage(username, content, LocalDateTime.now());
                    
                    // 保存消息到内存
                    DatabaseUtil.saveMessage(chatMessage);
                    
                    // 广播消息给所有连接的客户端
                    broadcastMessage(chatMessage.toString());
                }
            } else {
                // 如果已经有用户名关联，则直接处理消息内容
                String content = message;
                
                // 如果消息内容为空，则不处理
                if (content.trim().isEmpty()) {
                    session.getBasicRemote().sendText("错误: 消息内容不能为空");
                    return;
                }
                
                // 创建聊天消息对象
                ChatMessage chatMessage = new ChatMessage(username, content, LocalDateTime.now());
                
                // 保存消息到内存
                DatabaseUtil.saveMessage(chatMessage);
                
                // 广播消息给所有连接的客户端
                broadcastMessage(chatMessage.toString());
            }
        } catch (Exception e) {
            try {
                session.getBasicRemote().sendText("错误: 消息处理失败");
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
            e.printStackTrace();
        }
    }

    /**
     * 当连接关闭时调用
     *
     * @param session 关闭的会话
     * @param reason  关闭原因
     */
    @OnClose
    public void onClose(Session session, CloseReason reason) {
        // 从会话集合中移除关闭的会话
        sessions.remove(session);
        
        // 获取关闭会话对应的用户名
        String username = sessionUserMap.remove(session);
        
        // 如果找到了对应的用户名，检查是否需要从在线用户列表中移除
        if (username != null) {
            // 检查该用户名是否还有其他会话
            boolean userStillConnected = sessionUserMap.containsValue(username);
            
            // 如果该用户没有其他会话了，则从在线用户列表中移除
            if (!userStillConnected) {
                onlineUsers.remove(username);
            }
            
            // 广播更新后的用户列表
            broadcastUserList();
        }
        
        System.out.println("WebSocket连接已关闭，会话ID: " + session.getId() + "，原因: " + reason);
    }

    /**
     * 当发生错误时调用
     *
     * @param session 发生错误的会话
     * @param throwable 错误异常
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket发生错误，会话ID: " + session.getId());
        throwable.printStackTrace();
    }

    /**
     * 广播消息给所有连接的客户端
     *
     * @param message 要广播的消息
     */
    private void broadcastMessage(String message) {
        synchronized (sessions) {
            for (Session session : sessions) {
                try {
                    // 异步发送消息
                    session.getAsyncRemote().sendText(message);
                } catch (Exception e) {
                    System.err.println("发送消息失败: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 广播在线用户列表给所有连接的客户端
     */
    private void broadcastUserList() {
        // 构建用户列表JSON字符串
        StringBuilder userListJson = new StringBuilder();
        userListJson.append("[");
        boolean first = true;
        for (String username : onlineUsers.keySet()) {
            if (!first) {
                userListJson.append(",");
            }
            userListJson.append("\"").append(username).append("\"");
            first = false;
        }
        userListJson.append("]");

        // 广播用户列表
        synchronized (sessions) {
            for (Session session : sessions) {
                try {
                    session.getAsyncRemote().sendText("USER_LIST|" + userListJson.toString());
                } catch (Exception e) {
                    System.err.println("发送用户列表失败: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 获取当前在线用户数量
     *
     * @return 在线用户数量
     */
    public static int getOnlineUserCount() {
        return onlineUsers.size();
    }

    /**
     * 检查用户名是否已经存在
     *
     * @param username 要检查的用户名
     * @return 如果用户名已存在返回true，否则返回false
     */
    public static boolean isUsernameExists(String username) {
        return onlineUsers.containsKey(username);
    }

    /**
     * 添加用户到在线用户列表
     *
     * @param username 用户名
     */
    public static void addUser(String username) {
        onlineUsers.put(username, new User(username));
        // 注意：由于静态方法无法直接调用实例方法，
        // 广播用户列表的操作应在实例方法中进行
    }

    /**
     * 从在线用户列表中移除用户
     *
     * @param username 用户名
     */
    public static void removeUser(String username) {
        onlineUsers.remove(username);
        // 注意：由于静态方法无法直接调用实例方法，
        // 广播用户列表的操作应在实例方法中进行
    }
}