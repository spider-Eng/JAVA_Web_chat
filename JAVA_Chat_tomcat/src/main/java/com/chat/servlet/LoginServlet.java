package com.chat.servlet;

import com.chat.handler.ChatWebSocketHandler;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 处理用户登录请求的Servlet
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    /**
     * 处理GET请求，显示登录页面
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 转发到登录页面
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    /**
     * 处理POST请求，验证用户名并重定向到聊天室
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 设置请求和响应编码
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 获取用户名参数
        String username = request.getParameter("username");

        // 检查用户名是否为空
        if (username == null || username.trim().isEmpty()) {
            request.setAttribute("errorMessage", "用户名不能为空");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // 不再预先检查用户名是否已存在，让WebSocket处理程序来处理

        // 重定向到聊天室页面，并传递用户名参数
        // 对用户名进行URL编码以避免中文字符问题
        String encodedUsername = java.net.URLEncoder.encode(username, "UTF-8");
        response.sendRedirect("index.jsp?username=" + encodedUsername);
    }
}