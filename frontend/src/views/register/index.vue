<template>
  <div class="register_container">
    <!-- 左侧装饰区 -->
    <div class="register_left">
      <div class="register_left_content">
        <h1 class="welcome-title">智能 AI 旅游推荐平台</h1>
        <p class="welcome-subtitle">开启您的智慧旅行之旅</p>
        <div class="benefits">
          <div class="benefit-item">
            <el-icon :size="24"><CircleCheck /></el-icon>
            <span>免费创建账号</span>
          </div>
          <div class="benefit-item">
            <el-icon :size="24"><Star /></el-icon>
            <span>个性化推荐</span>
          </div>
          <div class="benefit-item">
            <el-icon :size="24"><ChatDotRound /></el-icon>
            <span>AI 智能顾问</span>
          </div>
          <div class="benefit-item">
            <el-icon :size="24"><Collection /></el-icon>
            <span>收藏心仪景点</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单区 -->
    <div class="register_right">
      <div class="register_form_wrapper">
        <div class="register_header">
          <img
            src="../../assets/images/logo.png"
            alt="Logo"
            class="logo-image"
          />
          <h2>创建账号</h2>
          <p>填写以下信息，立即开启旅程</p>
        </div>

        <el-form
          class="register_form"
          :model="registerForm"
          :rules="rules"
          ref="registerForms"
        >
          <el-form-item prop="userAccount" label="账号">
            <el-input
              id="registerUserAccount"
              :prefix-icon="User"
              v-model="registerForm.userAccount"
              placeholder="请输入账号（4-15 位）"
              size="large"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item prop="userPassword" label="密码">
            <el-input
              id="registerUserPassword"
              type="password"
              :prefix-icon="Lock"
              v-model="registerForm.userPassword"
              placeholder="请输入密码（8-15 位）"
              size="large"
              show-password
            ></el-input>
          </el-form-item>

          <el-form-item prop="checkPassword" label="确认密码">
            <el-input
              id="checkPassword"
              type="password"
              :prefix-icon="Lock"
              v-model="registerForm.checkPassword"
              placeholder="请再次输入密码"
              size="large"
              show-password
            ></el-input>
          </el-form-item>

          <el-form-item>
            <div class="register_buttons">
              <el-button
                :loading="loading"
                type="success"
                size="large"
                class="register_btn success"
                @click="register"
                :icon="CircleCheck"
              >
                {{ loading ? "注册中..." : "立即注册" }}
              </el-button>
              <el-button
                type="primary"
                size="large"
                class="register_btn primary"
                @click="backToLogin"
                :icon="Back"
              >
                返回登录
              </el-button>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <div class="login_footer"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  Lock,
  User,
  CircleCheck,
  Back,
  Star,
  ChatDotRound,
  Collection
} from "@element-plus/icons-vue";
import { reactive, ref } from "vue";
// 引入用户相关的小仓库
// import userUserStore from "@/store/modules/user";
// 引入路由
import { useRouter } from "vue-router";
// 引入ElementUI-Plus
import { ElMessage } from "element-plus";
// 引入时间函数
// import { getTime } from "@/utils/time";
import { userRegisterUsingPost } from "@/api/userController";
//收集账号与密码的数据
let registerForm = reactive({
  userAccount: "",
  userPassword: "",
  checkPassword: ""
});

// 获取registerForms组件
let registerForms = ref();
// 定义变量控制按钮加载效果
let loading = ref(false);
// 获取路由器
let $router = useRouter();
// // 获取路由
// let $route = useRoute();
// let userStore = userUserStore();
//登录按钮的回调
const register = async () => {
  // 保证全部表单相校验通过再发请求
  const valid = registerForms.value.validate();
  if (!valid) {
    ElMessage({
      type: "error",
      message: "表单参数不合法",
      duration: 1000
    });
  }

  // 那么开始注册
  let result: any = await userRegisterUsingPost(registerForm);
  if (result.code == 200) {
    ElMessage.success({
      message: "注册用户成功",
      duration: 1500
    });
    // 注册成功，跳转到登录页面
    $router.push("/login");
  } else {
    ElMessage.error({
      message: result.message,
      duration: 1500
    });
  }
  // console.log(result);
};
// 返回登录按钮的回调
const backToLogin = () => {
  $router.push("/login");
};
const validatorUserName = (_rule: any, value: any, callback: any) => {
  if (/^\w{4,15}$/.test(value)) {
    callback();
  } else {
    callback(new Error("账号长度应该在4位-15位之间"));
  }
};
const validatorPassword = (_rule: any, value: any, callback: any) => {
  if (/^\w{8,10}$/.test(value)) {
    callback();
  } else {
    callback(new Error("密码长度应该在8位-15位之间"));
  }
};
const validatorCheckPassword = (_rule: any, value: any, callback: any) => {
  if (registerForm.userPassword != value) {
    callback(new Error("两次输入的密码不一致"));
  }
};
// 定义表单校验参数
const rules = {
  userAccount: [{ trigger: "change", validator: validatorUserName }],
  userPassword: [{ trigger: "change", validator: validatorPassword }],
  checkPassword: [{ trigger: "change", validator: validatorCheckPassword }]
};
</script>
<style scoped lang="scss">
.register_container {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;

  // 左侧装饰区
  .register_left {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 60px;
    color: white;
    position: relative;
    overflow: hidden;

    &::before {
      content: "";
      position: absolute;
      top: -50%;
      left: -50%;
      width: 200%;
      height: 200%;
      background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff' fill-opacity='0.05'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E");
      animation: backgroundMove 20s linear infinite;
    }

    @keyframes backgroundMove {
      0% {
        transform: translate(0, 0);
      }
      100% {
        transform: translate(60px, 60px);
      }
    }

    .register_left_content {
      position: relative;
      z-index: 1;
      text-align: center;

      .welcome-title {
        font-size: 48px;
        font-weight: 700;
        margin-bottom: 16px;
        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
        letter-spacing: 2px;
      }

      .welcome-subtitle {
        font-size: 20px;
        opacity: 0.9;
        margin-bottom: 60px;
        font-weight: 300;
      }

      .benefits {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 30px;

        .benefit-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          gap: 12px;
          padding: 24px;
          background: rgba(255, 255, 255, 0.1);
          backdrop-filter: blur(10px);
          border-radius: 16px;
          transition: all 0.3s ease;
          border: 1px solid rgba(255, 255, 255, 0.2);
          min-height: 120px;

          &:hover {
            transform: translateY(-5px);
            background: rgba(255, 255, 255, 0.15);
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
          }

          .el-icon {
            display: flex;
            align-items: center;
            justify-content: center;
          }

          span {
            font-size: 16px;
            font-weight: 500;
            text-align: center;
          }
        }
      }
    }
  }

  // 右侧注册表单区
  .register_right {
    width: 500px;
    background: white;
    display: flex;
    flex-direction: column;
    position: relative;
    box-shadow: -10px 0 30px rgba(0, 0, 0, 0.1);

    .register_form_wrapper {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;
      padding: 60px 50px;

      .register_header {
        text-align: center;
        margin-bottom: 40px;

        .logo-image {
          width: 100px;
          height: 100px;
          margin-bottom: 20px;
          transition: transform 0.3s ease;

          &:hover {
            transform: scale(1.1) rotate(5deg);
          }
        }

        h2 {
          font-size: 32px;
          color: #1a1a1a;
          margin-bottom: 8px;
          font-weight: 600;
        }

        p {
          font-size: 14px;
          color: #999;
        }
      }

      .register_form {
        .el-form-item {
          margin-bottom: 24px;
        }

        .register_buttons {
          display: flex;
          gap: 16px;
          width: 100%;

          .register_btn {
            flex: 1;
            font-weight: 600;
            font-size: 16px;
            transition: all 0.3s ease;

            &.success {
              background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
              border: none;

              &:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 20px rgba(86, 171, 47, 0.4);
              }
            }

            &.primary {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              border: none;

              &:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
              }
            }
          }
        }
      }
    }

    .login_footer {
      padding: 20px;
      text-align: center;
      border-top: 1px solid #eaeaea;
      background: #fafafa;

      p {
        font-size: 12px;
        color: #999;
        line-height: 1.8;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;

        .iconfont {
          vertical-align: middle;
        }

        img {
          vertical-align: middle;
          margin: 0 4px;
        }

        a {
          color: #667eea;
          text-decoration: none;
          transition: color 0.3s ease;

          &:hover {
            color: #764ba2;
          }
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 1200px) {
  .register_container {
    .register_left {
      display: none;
    }

    .register_right {
      width: 100%;
    }
  }
}

@media (max-width: 768px) {
  .register_container {
    .register_right {
      .register_form_wrapper {
        padding: 40px 30px;

        .register_header {
          h2 {
            font-size: 26px;
          }
        }

        .register_btn {
          font-size: 14px;
        }
      }
    }
  }
}
</style>
