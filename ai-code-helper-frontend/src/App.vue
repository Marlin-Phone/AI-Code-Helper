<template>
  <div class="chat-container">
    <header>
      <h1>AI 编程小助手</h1>
    </header>

    <main class="chat-messages" ref="messageBox">
      <div 
        v-for="(msg, index) in messages" 
        :key="index" 
        :class="['message', msg.role]"
      >
        <div class="avatar">{{ msg.role === 'user' ? 'U' : 'AI' }}</div>
        <div class="content">{{ msg.content }}</div>
      </div>
    </main>

    <footer class="input-area">
      <input 
        v-model="userInput" 
        @keyup.enter="sendMessage" 
        placeholder="请输入编程问题..." 
        :disabled="isSending"
      />
      <button @click="sendMessage" :disabled="isSending || !userInput.trim()">
        {{ isSending ? '发送中...' : '发送' }}
      </button>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue';

const userInput = ref('');
const messages = ref([]);
const isSending = ref(false);
const messageBox = ref(null);
const memoryId = ref(0);

// 生成唯一的会话 ID
onMounted(() => {
  const storedId = sessionStorage.getItem('chat_memory_id');
  if (storedId) {
    memoryId.value = parseInt(storedId);
  } else {
    const newId = Math.floor(Math.random() * 1000000);
    memoryId.value = newId;
    sessionStorage.setItem('chat_memory_id', newId.toString());
  }
});

const scrollToBottom = async () => {
  await nextTick();
  if (messageBox.value) {
    messageBox.value.scrollTop = messageBox.value.scrollHeight;
  }
};

const sendMessage = async () => {
  if (!userInput.value.trim() || isSending.value) return;

  const userMsg = userInput.value;
  messages.value.push({ role: 'user', content: userMsg });
  userInput.value = '';
  isSending.value = true;
  
  // 添加一个空的 AI 消息占位
  const aiMsgIndex = messages.value.length;
  messages.value.push({ role: 'assistant', content: '' });
  
  await scrollToBottom();

  try {
    const url = `http://localhost:11432/api/chat?memoryId=${memoryId.value}&message=${encodeURIComponent(userMsg)}`;
    const eventSource = new EventSource(url);

    eventSource.onmessage = (event) => {
      // 后端传输的是字符串片段
      messages.value[aiMsgIndex].content += event.data;
      scrollToBottom();
    };

    eventSource.onerror = (err) => {
      console.error("SSE Error:", err);
      eventSource.close();
      isSending.value = false;
    };

    // 如果后端在流结束时发送特定的关闭信号（可选），这里处理
    // 由于 Flux 结束会自动关闭连接，或者我们可以监听特定的 data: [DONE]
    
  } catch (error) {
    console.error("Failed to send message:", error);
    messages.value[aiMsgIndex].content = "发送失败，请检查后端服务是否启动。";
    isSending.value = false;
  } finally {
    // 延时关闭状态，实际应该配合后端结束标志
    setTimeout(() => { isSending.value = false; }, 1000);
  }
};
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 90vh;
  max-width: 800px;
  margin: 20px auto;
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #f9f9f9;
}

header {
  padding: 15px;
  background: #42b983;
  color: white;
  text-align: center;
  border-radius: 8px 8px 0 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 80%;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.assistant {
  align-self: flex-start;
}

.avatar {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  background: #eee;
  flex-shrink: 0;
}

.user .avatar {
  background: #42b983;
  color: white;
}

.assistant .avatar {
  background: #35495e;
  color: white;
}

.content {
  padding: 10px 15px;
  border-radius: 15px;
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
}

.user .content {
  background: #e3f2fd;
}

.input-area {
  padding: 20px;
  border-top: 1px solid #ddd;
  display: flex;
  gap: 10px;
}

input {
  flex: 1;
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  outline: none;
}

button {
  padding: 0 20px;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:disabled {
  background: #ccc;
}
</style>
