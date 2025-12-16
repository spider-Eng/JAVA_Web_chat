// 获取当前用户名
const username = document.getElementById('current-username').textContent;

// 建立WebSocket连接
// 检测是否是HTTPS环境，如果是则使用wss协议
const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
// 更可靠的获取应用上下文路径
const basePath = window.location.pathname.substring(0, window.location.pathname.indexOf('/', 1));
const wsUrl = protocol + '//' + window.location.host + basePath + '/chat';
const ws = new WebSocket(wsUrl);

// 获取DOM元素
const chatHistory = document.getElementById('chat-history');
const messageInput = document.getElementById('message-input');
const sendButton = document.getElementById('send-button');
const userList = document.getElementById('user-list');
const onlineCount = document.getElementById('online-count');

// WebSocket连接打开时的处理
ws.onopen = function(event) {
    console.log('WebSocket连接已建立');
    // 发送用户名和第一条消息
    ws.send(username + '|加入了聊天室');
};

// 收到WebSocket消息时的处理
ws.onmessage = function(event) {
    const data = event.data;
    
    // 检查是否是用户列表更新消息
    if (data.startsWith('USER_LIST|')) {
        const userListData = JSON.parse(data.substring(10));
        updateUserList(userListData);
    } else {
        // 显示普通聊天消息
        displayMessage(data);
    }
};

// WebSocket连接关闭时的处理
ws.onclose = function(event) {
    console.log('WebSocket连接已关闭');
    showMessage('系统消息: 连接已断开');
};

// WebSocket发生错误时的处理
ws.onerror = function(error) {
    console.error('WebSocket错误:', error);
    showMessage('系统消息: 连接发生错误');
};

// 发送按钮点击事件
sendButton.addEventListener('click', sendMessage);

// 输入框回车事件（Ctrl+Enter换行，Enter发送）
messageInput.addEventListener('keydown', function(event) {
    if (event.key === 'Enter' && !event.ctrlKey) {
        event.preventDefault();
        sendMessage();
    }
});

// 发送消息函数
function sendMessage() {
    const content = messageInput.value.trim();
    
    // 检查消息是否为空
    if (content === '') {
        alert('消息内容不能为空');
        return;
    }
    
    // 通过WebSocket发送消息（仅消息内容）
    ws.send(content);
    
    // 清空输入框
    messageInput.value = '';
}

// 显示消息到聊天历史记录中
function displayMessage(message) {
    // 创建消息元素
    const messageElement = document.createElement('div');
    messageElement.className = 'message';
    
    // 解析消息格式: [时间] 用户名: 内容
    const timestampRegex = /^\[(\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2})\] (.+?): (.+)$/;
    const match = message.match(timestampRegex);
    
    if (match) {
        // 标准格式消息
        const time = match[1];
        const user = match[2];
        const content = match[3];
        
        messageElement.innerHTML = `
            <div class="message-header">
                <span class="message-user">${user}</span>
                <span class="message-time">${time}</span>
            </div>
            <div class="message-content">${content}</div>
        `;
    } else {
        // 系统消息或其他格式
        messageElement.innerHTML = `<div class="message-content">${message}</div>`;
    }
    
    // 添加到聊天历史记录
    chatHistory.appendChild(messageElement);
    
    // 滚动到底部
    chatHistory.scrollTop = chatHistory.scrollHeight;
}

// 显示系统消息
function showMessage(message) {
    const messageElement = document.createElement('div');
    messageElement.className = 'message';
    messageElement.innerHTML = `<div class="message-content" style="color: #dc3545;">${message}</div>`;
    chatHistory.appendChild(messageElement);
    chatHistory.scrollTop = chatHistory.scrollHeight;
}

// 更新用户列表
function updateUserList(users) {
    // 清空现有列表
    userList.innerHTML = '';
    
    // 添加每个用户到列表
    users.forEach(user => {
        const userItem = document.createElement('li');
        userItem.textContent = user;
        userList.appendChild(userItem);
    });
    
    // 更新在线用户数量
    onlineCount.textContent = users.length;
}

// 页面加载完成后获取历史消息
window.addEventListener('DOMContentLoaded', function() {
    // 由于我们现在不持久化消息，所以不需要获取历史消息
    // 如果将来需要实现此功能，可以在这里添加相关代码
    console.log('消息不持久化，无需加载历史记录');
});