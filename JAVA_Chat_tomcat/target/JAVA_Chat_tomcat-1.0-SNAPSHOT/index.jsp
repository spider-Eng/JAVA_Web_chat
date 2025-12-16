<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 获取用户名参数
    String username = request.getParameter("username");
    // 如果没有用户名，重定向到登录页面
    if (username == null || username.trim().isEmpty()) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>聊天室</title>
    <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
    <div class="header">
        <h1>聊天室</h1>
        <div class="user-info">
            当前用户: <span id="current-username"><%= username %></span>
        </div>
    </div>

    <div class="main-content">
        <div class="sidebar">
            <h3>在线用户 (<span id="online-count">0</span>)</h3>
            <ul id="user-list"></ul>
        </div>

        <div class="chat-area">
            <div class="chat-history" id="chat-history"></div>
            <div class="message-input">
                <textarea id="message-input" placeholder="输入消息..." maxlength="500"></textarea>
                <button id="send-button">发送</button>
            </div>
        </div>
    </div>
</div>

<script src="js/chat.js"></script>
</body>
</html>