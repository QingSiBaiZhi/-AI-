<template>
  <div class="auth-page">
    <header class="auth-header">
      <div class="auth-header__inner">
        <router-link to="/login" class="brand">
          <img src="@/assets/images/logo.png" alt="平台标识" />
          <span>智能 AI 旅游推荐平台</span>
        </router-link>
        <el-button text @click="register">注册账号</el-button>
      </div>
    </header>

    <main class="auth-main">
      <section class="auth-intro">
        <p class="intro-kicker">欢迎回来</p>
        <h1>在一个清晰界面中，完成更聪明的出行规划。</h1>
        <p class="intro-desc">
          在同一平台管理景点、路线、公告和 AI 出行建议，
          让决策更高效、更有条理。
        </p>
      </section>

      <section class="auth-card">
        <div class="auth-card__title">
          <h2>登录</h2>
          <p>请输入账号信息继续。</p>
        </div>

        <el-form ref="loginForms" :model="loginForm" :rules="rules">
          <el-form-item prop="userAccount" label="账号">
            <el-input
              id="userAccount"
              v-model="loginForm.userAccount"
              :prefix-icon="User"
              placeholder="请输入账号"
              size="large"
              clearable
            />
          </el-form-item>
          <el-form-item prop="userPassword" label="密码">
            <el-input
              id="userPassword"
              v-model="loginForm.userPassword"
              type="password"
              :prefix-icon="Lock"
              placeholder="请输入密码"
              size="large"
              show-password
              @keyup.enter="login"
            />
          </el-form-item>

          <el-form-item>
            <el-button class="primary-btn" :loading="loading" @click="login">
              {{ loading ? "登录中..." : "登录" }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="auth-note">
          测试账号：
          <el-tag effect="plain">xiaobaitiao / 12345678</el-tag>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { Lock, User } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { ElMessage, ElNotification } from "element-plus";
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import useUserStore from "@/store/modules/user";
import { getTime } from "@/utils/time";

const loginForm = reactive({
  userAccount: "xiaobaitiao",
  userPassword: "12345678"
});

const loginForms = ref<FormInstance>();
const loading = ref(false);
const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const validatorUserName = (
  _rule: unknown,
  value: string,
  callback: (error?: Error) => void
) => {
  if (/^\w{4,15}$/.test(value)) {
    callback();
    return;
  }
  callback(new Error("账号长度应在 4 到 15 位之间"));
};

const validatorPassword = (
  _rule: unknown,
  value: string,
  callback: (error?: Error) => void
) => {
  if (/^\w{6,15}$/.test(value)) {
    callback();
    return;
  }
  callback(new Error("密码长度应在 6 到 15 位之间"));
};

const rules = {
  userAccount: [{ trigger: "change", validator: validatorUserName }],
  userPassword: [{ trigger: "change", validator: validatorPassword }]
};

const login = async () => {
  if (!loginForms.value) return;
  try {
    await loginForms.value.validate();
  } catch {
    ElMessage.error("表单参数不合法");
    return;
  }

  loading.value = true;
  try {
    await userStore.userLogin(loginForm);
    const redirect = route.query.redirect as string | undefined;
    router.push({ path: redirect || "/user/home" });
    ElNotification({
      type: "success",
      message: "欢迎回来",
      title: `你好，${getTime()}`,
      duration: 3000
    });
  } catch {
    ElNotification({
      type: "error",
      message: "账号或密码错误"
    });
  } finally {
    loading.value = false;
  }
};

const register = () => {
  router.push("/register");
};
</script>

<style scoped lang="scss">
.auth-page {
  min-height: 100vh;
  background: radial-gradient(circle at 20% 20%, #eef4ff 0%, #f5f5f7 50%, #f4f4f6 100%);
}

.auth-header {
  position: sticky;
  top: 0;
  z-index: 10;
  backdrop-filter: blur(20px);
  background: rgba(250, 250, 252, 0.82);
  border-bottom: 1px solid var(--apple-border);
}

.auth-header__inner {
  max-width: 1120px;
  height: 62px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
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
  font-size: 15px;
}

.auth-main {
  max-width: 1120px;
  margin: 0 auto;
  padding: 52px 20px;
  display: grid;
  grid-template-columns: 1fr minmax(320px, 430px);
  gap: 28px;
  align-items: center;
}

.auth-intro h1 {
  margin-top: 14px;
  font-size: clamp(34px, 5vw, 64px);
  line-height: 1.05;
  letter-spacing: -0.03em;
  max-width: 14ch;
}

.intro-kicker {
  color: var(--apple-accent);
  text-transform: uppercase;
  letter-spacing: 0.14em;
  font-size: 12px;
}

.intro-desc {
  margin-top: 18px;
  color: var(--apple-text-secondary);
  font-size: 17px;
  max-width: 44ch;
}

.auth-card {
  background: #fff;
  border: 1px solid var(--apple-border);
  border-radius: 22px;
  padding: 30px 26px;
  box-shadow: var(--apple-shadow-md);
}

.auth-card__title h2 {
  font-size: 30px;
}

.auth-card__title p {
  margin-top: 6px;
  color: var(--apple-text-secondary);
}

.primary-btn {
  width: 100%;
  height: 44px;
  background: var(--apple-accent);
  border: none;
}

.primary-btn:hover {
  background: var(--apple-accent-hover);
}

.auth-note {
  margin-top: 16px;
  color: var(--apple-text-secondary);
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

@media (max-width: 920px) {
  .auth-main {
    grid-template-columns: 1fr;
    padding-top: 32px;
  }

  .auth-intro h1 {
    max-width: none;
  }
}
</style>
