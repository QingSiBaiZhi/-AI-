<template>
  <div class="not-found">
    <header class="not-found__header">
      <router-link to="/login" class="brand">
        <img src="@/assets/images/logo.png" alt="平台标识" />
        <span>智能 AI 旅游推荐平台</span>
      </router-link>
    </header>

    <main class="not-found__main">
      <p class="code">404</p>
      <h1>页面不存在或已被移动。</h1>
      <p class="desc">
        请返回首页，继续浏览景点与路线内容。
      </p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
import useUserStore from "@/store/modules/user";

const router = useRouter();
const userStore = useUserStore();

const goHome = () => {
  const home = userStore.userRole === "admin" ? "/admin/user-management" : "/user/home";
  router.push(home);
};
</script>

<style scoped lang="scss">
.not-found {
  min-height: 100vh;
  background: radial-gradient(circle at 50% 0%, #eef4ff 0%, #f5f5f7 45%, #f3f3f5 100%);
}

.not-found__header {
  height: 62px;
  border-bottom: 1px solid var(--apple-border);
  backdrop-filter: blur(14px);
  background: rgba(250, 250, 252, 0.82);
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.brand img {
  width: 30px;
  height: 30px;
  border-radius: 8px;
}

.brand span {
  font-weight: 600;
}

.not-found__main {
  min-height: calc(100vh - 62px);
  display: grid;
  place-content: center;
  gap: 14px;
  text-align: center;
  padding: 24px;
}

.code {
  font-size: clamp(72px, 12vw, 180px);
  line-height: 1;
  letter-spacing: -0.04em;
  font-weight: 700;
  color: #191919;
}

h1 {
  font-size: clamp(28px, 4vw, 48px);
  line-height: 1.12;
  letter-spacing: -0.02em;
}

.desc {
  color: var(--apple-text-secondary);
  max-width: 42ch;
  margin: 0 auto;
}
</style>
