<template>
  <div class="layout_container">
    <!-- 左侧导航栏 -->
    <aside class="layout_slider" :class="{ collapse: isCollapse }">
      <!-- Logo -->
      <div class="slider_header">
        <div class="logo_wrapper">
          <img src="/logo.png" alt="Logo" class="logo_img" />
          <div class="logo_text" v-show="!isCollapse">
            <h1>AI 旅游推荐平台</h1>
            <p>Trip Agent</p>
          </div>
        </div>
      </div>

      <!-- 导航菜单 -->
      <el-scrollbar class="menu_scrollbar">
        <el-menu
          :default-active="activeMenu"
          background-color="#ffffff"
          text-color="#64748b"
          active-text-color="#3498db"
          :unique-opened="true"
          :collapse="isCollapse"
          :collapse-transition="false"
          class="side-menu"
        >
          <!-- 根据路由动态生成菜单 -->
          <Menu :menuList="userStore.menuRoutes"></Menu>
        </el-menu>
      </el-scrollbar>

      <!-- 底部用户信息 -->
      <div class="slider_footer">
        <div class="user_info">
          <el-avatar :size="36" :icon="userStore.avatar ? undefined : 'UserFilled'">
            <img v-if="userStore.avatar" :src="userStore.avatar" alt="avatar" />
          </el-avatar>
          <div class="user_detail" v-show="!isCollapse">
            <span class="username">{{ userStore.userName || '游客' }}</span>
            <span class="role">{{ userStore.userRole === 'admin' ? '管理员' : '普通用户' }}</span>
          </div>
        </div>
        <button 
          @click="handleLogout" 
          class="logout_btn" 
          :disabled="logoutLoading"
          title="退出登录"
        >
          <el-icon v-if="!logoutLoading"><SwitchButton /></el-icon>
          <el-icon v-else class="is-loading"><Loading /></el-icon>
          <span v-show="!isCollapse">{{ logoutLoading ? '退出中...' : '退出登录' }}</span>
        </button>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="layout_main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRoute } from "vue-router";
// 菜单组件
import Menu from "./menu/index.vue";
import userUserStore from "@/store/modules/user";

const userStore = userUserStore();
const $route = useRoute();

// 侧边栏折叠状态
const isCollapse = ref(false);

// 计算当前激活的菜单项
const activeMenu = computed(() => $route.path);

// 登出加载状态
const logoutLoading = ref(false);

// 处理登出
const handleLogout = async () => {
  console.log("[退出按钮被点击]", logoutLoading.value);
  
  if (logoutLoading.value) {
    console.log("[退出中，阻止重复点击]");
    return;
  }
  
  try {
    logoutLoading.value = true;
    console.log("开始退出登录...");
    
    // 调用 store 的登出方法 (内部已清理所有状态和存储)
    await userStore.userLogout();
    
    console.log("退出登录成功，跳转到登录页");
    
    // 使用 window.location.href 强制跳转，避免路由 matcher 已被重置的问题
    window.location.href = '/login';
  } catch (error) {
    console.error("登出失败:", error);
  } finally {
    logoutLoading.value = false;
  }
};
</script>
<script lang="ts">
export default {
  name: "Layout"
};
</script>

<style scoped lang="scss">
// SCSS 变量定义
$primary-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
$info-gradient: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
$sidebar-width: 280px;
$sidebar-collapsed-width: 64px;
$border-color: #e2e8f0;
$hover-bg: #f1f5f9;
$active-bg: $primary-gradient;

.layout_container {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;

  // 左侧导航栏
  .layout_slider {
    width: $sidebar-width;
    height: 100vh;
    background: #ffffff;
    border-right: 1px solid $border-color;
    display: flex;
    flex-direction: column;
    position: relative;
    transition: width 0.3s ease;

    // 折叠状态
    &.collapse {
      width: $sidebar-collapsed-width;
    }

    // Logo 区域
    .slider_header {
      padding: 20px;
      border-bottom: 1px solid $border-color;
      display: flex;
      align-items: center;
      justify-content: center;
      background: $primary-gradient;
      min-height: 80px;
      
      .logo_wrapper {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .logo_img {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          object-fit: cover;
          background: white;
          flex-shrink: 0;
        }
        
        .logo_text {
          h1 {
            font-size: 16px;
            font-weight: bold;
            color: white;
            margin: 0;
            white-space: nowrap;
          }
          
          p {
            font-size: 11px;
            color: rgba(255, 255, 255, 0.8);
            margin: 4px 0 0 0;
            white-space: nowrap;
          }
        }
      }
    }

    // 菜单滚动区域
    .menu_scrollbar {
      flex: 1;
      overflow-y: auto;
      padding: 16px;
      
      :deep(.el-scrollbar__view) {
        height: 100%;
      }
      
      :deep(.el-scrollbar__bar) {
        &.is-horizontal {
          display: none;
        }
        
        &.is-vertical {
          background: rgba(0, 0, 0, 0.05);
          
          .el-scrollbar__thumb {
            background: rgba(0, 0, 0, 0.2);
            border-radius: 4px;
            
            &:hover {
              background: rgba(0, 0, 0, 0.3);
            }
          }
        }
      }
    }

    // 菜单项样式
    :deep(.side-menu) {
      border-right: none;
      background: transparent;
      
      .el-menu-item, .el-sub-menu__title {
        height: 48px;
        line-height: 48px;
        margin: 4px 0;
        border-radius: 12px;
        transition: all 0.2s ease;
        color: #64748b;
        padding: 0 12px !important;
        
        &:hover {
          background-color: $hover-bg;
          color: #3498db;
        }
        
        &.is-active {
          background: $active-bg;
          color: white;
          
          .el-icon {
            color: white;
          }
        }
        
        .el-icon {
          font-size: 18px;
          margin-right: 12px;
          color: #64748b;
          width: 36px;
          height: 36px;
          display: inline-flex;
          align-items: center;
          justify-content: center;
          background: $hover-bg;
          border-radius: 8px;
          transition: all 0.2s ease;
        }
        
        span {
          font-size: 14px;
          font-weight: 500;
        }
      }
      
      // 子菜单样式
      .el-sub-menu {
        .el-sub-menu__title {
          &:hover {
            background-color: $hover-bg;
          }
        }
        
        .el-menu--inline {
          background: #f8fafc;
          border-radius: 8px;
          margin: 4px 0;
          
          .el-menu-item {
            height: 40px;
            line-height: 40px;
            font-size: 13px;
            margin: 2px 0;
            
            &:hover {
              background-color: #e2e8f0;
            }
            
            &.is-active {
              background: $active-bg;
              color: white;
            }
          }
        }
      }
    }

    // 底部用户信息区域
    .slider_footer {
      padding: 16px;
      border-top: 1px solid $border-color;
      
      .user_info {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        padding: 12px;
        background: $info-gradient;
        border-radius: 12px;
        transition: all 0.3s ease;
        
        .user_detail {
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 4px;
          overflow: hidden;
          
          .username {
            font-size: 14px;
            font-weight: 600;
            color: #1e293b;
            white-space: nowrap;
          }
          
          .role {
            font-size: 12px;
            color: #64748b;
            white-space: nowrap;
          }
        }
      }
      
      .logout_btn {
        width: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        padding: 10px;
        background: #fee2e2;
        border: none;
        border-radius: 8px;
        color: #dc2626;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.2s ease;
        
        &:hover:not(:disabled) {
          background: #fecaca;
        }
        
        &:disabled {
          opacity: 0.6;
          cursor: not-allowed;
        }
        
        .el-icon {
          font-size: 18px;
          
          &.is-loading {
            animation: rotating 1s linear infinite;
          }
        }
      }
    }
  }

  // 主内容区
  .layout_main {
    flex: 1;
    height: 100vh;
    overflow-y: auto;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    
    // 路由过渡动画
    :deep(.fade-enter-active),
    :deep(.fade-leave-active) {
      transition: all 0.3s ease;
    }
    
    :deep(.fade-enter-from) {
      opacity: 0;
      transform: translateY(-20px);
    }
    
    :deep(.fade-enter-to) {
      opacity: 1;
      transform: translateY(0);
    }
    
    :deep(.fade-leave-from) {
      opacity: 1;
      transform: translateY(0);
    }
    
    :deep(.fade-leave-to) {
      opacity: 0;
      transform: translateY(20px);
    }
  }
}

// 旋转动画 (用于 loading 图标)
@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 响应式设计
@media (max-width: 1366px) {
  .layout_container {
    .layout_slider {
      width: $sidebar-collapsed-width;
      
      .slider_header {
        padding: 16px 12px;
      }
      
      .menu_scrollbar {
        padding: 8px;
      }
    }
  }
}
</style>
