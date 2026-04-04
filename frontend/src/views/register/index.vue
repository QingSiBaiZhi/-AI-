<template>
  <div class="auth-page">
    <header class="auth-header">
      <div class="auth-header__inner">
        <router-link to="/login" class="brand">
          <img src="@/assets/images/logo.png" alt="平台标识" />
          <span>智能 AI 旅游推荐平台</span>
        </router-link>
        <el-button text @click="backToLogin">返回登录</el-button>
      </div>
    </header>

    <main class="auth-main">
      <section class="auth-intro">
        <p class="intro-kicker">创建账号</p>
        <h1>立即开始更高效、更清晰的智能旅游规划。</h1>
        <p class="intro-desc">
          一次注册，即可在统一界面中管理景点路线、社区攻略和 AI 出行建议。
        </p>
      </section>

      <section class="auth-card">
        <div class="auth-card__title">
          <h2>注册</h2>
          <p>请填写以下信息继续。</p>
        </div>

        <el-form ref="registerForms" :model="registerForm" :rules="rules">
          <el-form-item prop="userAccount" label="账号">
            <el-input
              id="registerUserAccount"
              v-model="registerForm.userAccount"
              :prefix-icon="User"
              placeholder="请输入 4-15 位账号"
              size="large"
              clearable
            />
          </el-form-item>

          <el-form-item prop="userPassword" label="密码">
            <el-input
              id="registerUserPassword"
              v-model="registerForm.userPassword"
              type="password"
              :prefix-icon="Lock"
              placeholder="请输入 8-15 位密码"
              size="large"
              show-password
            />
          </el-form-item>

          <el-form-item prop="checkPassword" label="确认密码">
            <el-input
              id="checkPassword"
              v-model="registerForm.checkPassword"
              type="password"
              :prefix-icon="Lock"
              placeholder="请再次输入密码"
              size="large"
              show-password
              @keyup.enter="register"
            />
          </el-form-item>

          <el-form-item>
            <el-button class="primary-btn" :loading="loading" @click="register">
              {{ loading ? "创建中..." : "创建账号" }}
            </el-button>
          </el-form-item>
        </el-form>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { Lock, User } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { ElMessage } from "element-plus";
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { userRegisterUsingPost } from "@/api/userController";

const router = useRouter();
const loading = ref(false);
const registerForms = ref<FormInstance>();

const registerForm = reactive({
  userAccount: "",
  userPassword: "",
  checkPassword: ""
});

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
  if (/^\w{8,15}$/.test(value)) {
    callback();
    return;
  }
  callback(new Error("密码长度应在 8 到 15 位之间"));
};

const validatorCheckPassword = (
  _rule: unknown,
  value: string,
  callback: (error?: Error) => void
) => {
  if (registerForm.userPassword !== value) {
    callback(new Error("两次输入的密码不一致"));
    return;
  }
  callback();
};

const rules = {
  userAccount: [{ trigger: "change", validator: validatorUserName }],
  userPassword: [{ trigger: "change", validator: validatorPassword }],
  checkPassword: [{ trigger: "change", validator: validatorCheckPassword }]
};

const register = async () => {
  if (!registerForms.value) return;
  try {
    await registerForms.value.validate();
  } catch {
    ElMessage.error("表单参数不合法");
    return;
  }

  loading.value = true;
  try {
    const result: any = await userRegisterUsingPost(registerForm);
    if (result.code !== 200) {
      ElMessage.error(result.message || "注册失败");
      return;
    }
    ElMessage.success("注册成功");
    router.push("/login");
  } finally {
    loading.value = false;
  }
};

const backToLogin = () => {
  router.push("/login");
};
</script>

<style scoped lang="scss">
.auth-page {
  min-height: 100vh;
  background: radial-gradient(circle at 80% 20%, #eef4ff 0%, #f5f5f7 48%, #f4f4f6 100%);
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

.intro-kicker {
  color: var(--apple-accent);
  text-transform: uppercase;
  letter-spacing: 0.14em;
  font-size: 12px;
}

.auth-intro h1 {
  margin-top: 14px;
  font-size: clamp(34px, 5vw, 64px);
  line-height: 1.05;
  letter-spacing: -0.03em;
  max-width: 15ch;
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
