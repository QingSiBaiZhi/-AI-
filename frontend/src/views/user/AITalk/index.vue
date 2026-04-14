<template>
  <div class="apple-page ai-page">
    <header class="ai-header">
      <div class="ai-header__top">
        <h1 class="apple-page-title">AI 旅游对话</h1>
        <el-button :disabled="isLoading" plain @click="startNewConversation">
          新对话
        </el-button>
      </div>
      <p class="apple-page-subtitle">
        告诉 AI 你的出行偏好，快速获取个性化路线建议。
      </p>
    </header>

    <section class="chat-shell">
      <div class="chat-messages" ref="messagesRef">
        <div
          v-for="(message, index) in sseMessages"
          :key="index"
          :class="[
            'message-row',
            message.role === 'user' ? 'message-row--user' : 'message-row--bot'
          ]"
        >
          <el-avatar
            v-if="message.role === 'bot'"
            :size="36"
            src="https://pic.yupi.icu/5563/202502081502809.png"
          />
          <MdPreview
            class="message-bubble"
            editor-id="mdPreview"
            :modelValue="message.content"
            previewTheme="github"
            showCodeRowNumber
          />
          <el-avatar
            v-if="message.role === 'user'"
            :size="36"
            :src="GET_AVATAR()"
          />
        </div>
      </div>

      <div class="chat-input">
        <el-input
          id="aiChatInput"
          v-model="inputMessage"
          type="textarea"
          :disabled="isLoading"
          placeholder="请输入你的位置、预算、时间和旅游偏好"
          @keyup.enter="sendMessage"
        />
        <el-button type="primary" :loading="isLoading" @click="sendMessage">
          发送
        </el-button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { MdPreview } from "md-editor-v3";
import "md-editor-v3/lib/style.css";
import { nextTick, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { GET_AVATAR, GET_ID } from "@/utils/token";
import {
  addUserAiMessageUsingPost,
  listMyUserAiMessageVoByPageUsingPost
} from "@/api/userAiMessageController";

interface Message {
  role: "user" | "bot";
  content: string;
}

const THINKING_PLACEHOLDER = "思考中...";
const WELCOME_MESSAGE =
  "欢迎使用 AI 旅游对话，请告诉我你的目的地偏好、出发时间与交通方式。";
const HISTORY_PAGE_SIZE = 20;

const isLoading = ref(false);
const inputMessage = ref("");
const messagesRef = ref<HTMLElement | null>(null);
const sseMessages = ref<Message[]>([]);
const currentConversationId = ref("");

const getConversationStorageKey = () => {
  const userId = GET_ID() ?? "anonymous";
  return `ai_talk_conversation_${userId}`;
};

const generateConversationId = () => {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return `${Date.now()}_${Math.random().toString(36).slice(2, 10)}`;
};

const setWelcomeMessage = () => {
  sseMessages.value = [{ role: "bot", content: WELCOME_MESSAGE }];
};

const scrollToBottom = () => {
  nextTick(() => {
    if (!messagesRef.value) return;
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight;
  });
};

const ensureConversationId = () => {
  const storageKey = getConversationStorageKey();
  let conversationId = localStorage.getItem(storageKey) ?? "";
  if (!conversationId.trim()) {
    conversationId = generateConversationId();
    localStorage.setItem(storageKey, conversationId);
  }
  currentConversationId.value = conversationId;
};

const loadConversationHistory = async () => {
  if (!currentConversationId.value) {
    setWelcomeMessage();
    return;
  }
  try {
    const res = await listMyUserAiMessageVoByPageUsingPost({
      conversationId: currentConversationId.value,
      current: 1,
      pageSize: HISTORY_PAGE_SIZE,
      sortField: "createTime",
      sortOrder: "ascend"
    });
    const records = res?.data?.records ?? [];
    if (!records.length) {
      setWelcomeMessage();
      return;
    }

    const historyMessages: Message[] = [];
    records.forEach((record) => {
      const userText = record?.userInputText?.trim();
      const aiText = record?.aiGenerateText?.trim();
      if (userText) {
        historyMessages.push({ role: "user", content: userText });
      }
      if (aiText) {
        historyMessages.push({ role: "bot", content: aiText });
      }
    });

    if (!historyMessages.length) {
      setWelcomeMessage();
      return;
    }

    sseMessages.value = historyMessages;
    scrollToBottom();
  } catch (error) {
    setWelcomeMessage();
    ElMessage.warning("加载对话历史失败，已新建会话");
  }
};

const initializeConversation = async () => {
  ensureConversationId();
  await loadConversationHistory();
};

const sendMessage = async () => {
  const content = inputMessage.value.trim();
  if (!content || isLoading.value) return;

  isLoading.value = true;
  ElMessage.success({
    duration: 2500,
    message: "正在生成回答，请稍候..."
  });

  sseMessages.value.push({ role: "user", content });
  scrollToBottom();
  sseMessages.value.push({ role: "bot", content: THINKING_PLACEHOLDER });

  try {
    const res = await addUserAiMessageUsingPost({
      conversationId: currentConversationId.value,
      userInputText: content,
      userId: GET_ID()
    });

    if (res.code !== 200 || !res?.data?.aiGenerateText?.trim()) {
      sseMessages.value.pop();
      ElMessage.error(res.message || "AI 未返回有效内容");
      return;
    }

    const last = sseMessages.value[sseMessages.value.length - 1];
    if (last && last.role === "bot") {
      last.content = res.data.aiGenerateText;
    } else {
      sseMessages.value.push({ role: "bot", content: res.data.aiGenerateText });
    }
    inputMessage.value = "";
    scrollToBottom();
  } catch (error: any) {
    sseMessages.value.pop();
    ElMessage.error(error?.response?.data?.message || "调用 AI 服务失败");
  } finally {
    isLoading.value = false;
  }
};

const startNewConversation = () => {
  const newConversationId = generateConversationId();
  currentConversationId.value = newConversationId;
  localStorage.setItem(getConversationStorageKey(), newConversationId);
  inputMessage.value = "";
  setWelcomeMessage();
  scrollToBottom();
  ElMessage.success("已开启新对话");
};

onMounted(async () => {
  await initializeConversation();
});
</script>

<style scoped lang="scss">
.ai-page {
  padding-top: 28px;
}

.ai-header__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.chat-shell {
  margin-top: 22px;
  border: 1px solid var(--apple-border);
  border-radius: 22px;
  background: #fff;
  box-shadow: var(--apple-shadow-sm);
  overflow: hidden;
}

.chat-messages {
  height: min(62vh, 700px);
  overflow-y: auto;
  padding: 18px;
  background: #fafafc;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 14px;
}

.message-row--user {
  justify-content: flex-end;
}

.message-bubble {
  max-width: min(78%, 820px);
  padding: 12px;
  border-radius: 16px;
  border: 1px solid var(--apple-border);
  background: #fff;
}

.message-row--user .message-bubble {
  background: #f0f7ff;
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 14px;
  border-top: 1px solid var(--apple-border);
}

.chat-input :deep(.el-textarea) {
  flex: 1;
}

@media (max-width: 760px) {
  .message-bubble {
    max-width: 100%;
  }

  .chat-input {
    flex-direction: column;
  }

  .ai-header__top {
    align-items: flex-start;
  }
}
</style>
