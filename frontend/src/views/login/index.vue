<template>
  <div class="login_container">
    <!-- 左侧装饰区 -->
    <div class="login_left">
      <div class="login_left_content">
        <h1 class="welcome-title">智能 AI 旅游推荐平台</h1>
        <p class="welcome-subtitle">AI 驱动 · 个性化推荐 · 智慧出行</p>
        <div class="features">
          <div class="feature-item">
            <el-icon :size="24"><Position /></el-icon>
            <span>智能路线规划</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><Picture /></el-icon>
            <span>景点深度解析</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><ChatDotRound /></el-icon>
            <span>AI 旅游顾问</span>
          </div>
          <div class="feature-item">
            <el-icon :size="24"><Star /></el-icon>
            <span>个性化推荐</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单区 -->
    <div class="login_right">
      <div class="login_form_wrapper">
        <div class="login_header">
          <img
            src="../../assets/images/logo.png"
            alt="Logo"
            class="logo-image"
          />
          <h2>欢迎回来</h2>
          <p>请输入您的账号信息</p>
        </div>

        <el-form
          class="login_form"
          :model="loginForm"
          :rules="rules"
          ref="loginForms"
        >
          <el-form-item prop="userAccount" label="账号">
            <el-input
              id="userAccount"
              :prefix-icon="User"
              v-model="loginForm.userAccount"
              placeholder="请输入账号"
              size="large"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item prop="userPassword" label="密码">
            <el-input
              id="userPassword"
              type="password"
              :prefix-icon="Lock"
              v-model="loginForm.userPassword"
              placeholder="请输入密码"
              size="large"
              show-password
              @keyup.enter="login"
            ></el-input>
          </el-form-item>

          <el-form-item>
            <div class="login_buttons">
              <el-button
                :loading="loading"
                type="primary"
                size="large"
                class="login_btn primary"
                @click="login"
                :icon="CircleCheck"
              >
                {{ loading ? "登录中..." : "登 录" }}
              </el-button>
              <el-button
                :loading="loading"
                type="success"
                size="large"
                class="login_btn success"
                @click="register"
                :icon="Plus"
              >
                注 册
              </el-button>
            </div>
          </el-form-item>
        </el-form>

        <div class="login_tips">
          <span>默认测试账号：</span>
          <el-tag size="small" effect="plain">xiaobaitiao / 12345678</el-tag>
        </div>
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
  Plus,
  Position,
  Picture,
  ChatDotRound,
  Star
} from "@element-plus/icons-vue";
import { onMounted, reactive, ref } from "vue";
// 引入用户相关的小仓库
// import userUserStore from "@/store/modules/user";
// 引入路由
import { useRoute, useRouter } from "vue-router";
// 引入ElementUI-Plus
import { ElMessage, ElNotification } from "element-plus";
// 引入时间函数
import { getTime } from "@/utils/time";
import useUserStore from "@/store/modules/user";
//收集账号与密码的数据
let loginForm = reactive({
  // userAccount: "yupi",
  userAccount: "xiaobaitiao",
  userPassword: "12345678"
});
// 获取loginForms组件
let loginForms = ref();
// 定义变量控制按钮加载效果
let loading = ref(false);
// 获取路由器
let $router = useRouter();
// 获取路由
let $route = useRoute();
let userStore = useUserStore();
// let userStore = userUserStore();
//登录按钮的回调
const login = async () => {
  // 保证全部表单相校验通过再发请求
  await loginForms.value.validate(async (valid: any) => {
    if (!valid) {
      ElMessage({
        type: "error",
        message: "表单参数不合法",
        duration: 1000
      });
    } else {
      // 点击按钮后发送登录请求，请求成功->首页展示数据的地方,请你失败->弹出登录失败的信息
      loading.value = true;
      try {
        await userStore.userLogin(loginForm);
        // 登录成功，跳转到展示数据的页面
        // 判断登录的时候，如果路由路径中有 query 参数，那么往 query 参数跳转，没有的话跳转到首页
        let redirect: any = $route.query.redirect;
        $router.push({ path: redirect || "/user/home" });
        // 提示信息
        ElNotification({
          type: "success",
          message: "欢迎回来",
          title: `HI,${getTime()}好`,
          duration: 3000
        });
      } catch (error) {
        // console.log(error);
        ElNotification({
          type: "error",
          message: "用户名或密码错误"
        });
      } finally {
        loading.value = false;
      }
    }
  });
};

onMounted(async () => {
  // console.log(1);
  // const res = await UserControllerService.userLoginUsingPost({
  //   userAccount: "yupi",
  //   userPassword: "12345678"
  // });
  // console.log(res);
});

// 注册按钮回调
const register = () => {
  $router.push("/register");
};
const validatorUserName = (_rule: any, value: any, callback: any) => {
  if (/^\w{4,15}$/.test(value)) {
    callback();
  } else {
    callback(new Error("账号长度应该在4位-15位之间"));
  }
};
const validatorPassword = (_rule: any, value: any, callback: any) => {
  if (/^\w{6,10}$/.test(value)) {
    callback();
  } else {
    callback(new Error("密码长度应该在6位-15位之间"));
  }
};
// 定义表单校验参数
const rules = {
  userAccount: [{ trigger: "change", validator: validatorUserName }],
  userPassword: [{ trigger: "change", validator: validatorPassword }]
};
</script>
<style scoped lang="scss">
.login_container {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;

  // 左侧装饰区
  .login_left {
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

    .login_left_content {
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

      .features {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 30px;

        .feature-item {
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

  // 右侧登录表单区
  .login_right {
    width: 500px;
    background: white;
    display: flex;
    flex-direction: column;
    position: relative;
    box-shadow: -10px 0 30px rgba(0, 0, 0, 0.1);

    .login_form_wrapper {
      flex: 1;
      display: flex;
      flex-direction: column;
      justify-content: center;
      padding: 60px 50px;

      .login_header {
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

      .login_form {
        .el-form-item {
          margin-bottom: 24px;
        }

        .login_buttons {
          display: flex;
          gap: 16px;
          width: 100%;

          .login_btn {
            flex: 1;
            font-weight: 600;
            font-size: 16px;
            transition: all 0.3s ease;

            &.primary {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              border: none;

              &:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
              }
            }

            &.success {
              background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
              border: none;

              &:hover {
                transform: translateY(-2px);
                box-shadow: 0 8px 20px rgba(86, 171, 47, 0.4);
              }
            }
          }
        }
      }

      .login_tips {
        margin-top: 24px;
        padding: 16px;
        background: #f8f9fa;
        border-radius: 8px;
        font-size: 13px;
        color: #666;
        display: flex;
        align-items: center;
        justify-content: space-between;

        .el-tag {
          font-family: monospace;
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
  .login_container {
    .login_left {
      display: none;
    }

    .login_right {
      width: 100%;
    }
  }
}

@media (max-width: 768px) {
  .login_container {
    .login_right {
      .login_form_wrapper {
        padding: 40px 30px;

        .login_header {
          h2 {
            font-size: 26px;
          }
        }

        .login_btn {
          font-size: 14px;
        }
      }
    }
  }
}
</style>
