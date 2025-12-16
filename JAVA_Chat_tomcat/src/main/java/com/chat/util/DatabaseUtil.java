package com.chat.util;

import com.chat.entity.ChatMessage;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 内存存储工具类，用于管理聊天消息的内存存储
 */
public class DatabaseUtil {
    // 使用线程安全的List存储聊天消息
    private static final List<ChatMessage> messages = new CopyOnWriteArrayList<>();

    /**
     * 保存聊天消息到内存
     *
     * @param message 要保存的聊天消息
     */
    public static void saveMessage(ChatMessage message) {
        messages.add(message);
    }

    /**
     * 从内存获取所有聊天消息
     *
     * @return 聊天消息列表的不可变视图
     */
    public static List<ChatMessage> getAllMessages() {
        return Collections.unmodifiableList(messages);
    }
}