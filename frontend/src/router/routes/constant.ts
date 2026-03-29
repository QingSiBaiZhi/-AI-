// 常量路由：全部用户都可以访问到的路由
import { RouteRecordRaw } from "vue-router";

export const constantRoutes: RouteRecordRaw[] = [
  // 根路径重定向到登录页（后续可改为动态跳转到角色首页）
  {
    path: "/",
    redirect: "/login",
    meta: {
      title: null,
      hidden: true
    }
  },
  // 登录页
  {
    path: "/login",
    component: () => import("@/views/login/index.vue"),
    name: "login",
    meta: {
      title: "登录",
      hidden: true,
      icon: "Promotion"
    }
  },
  // 注册页
  {
    path: "/register",
    component: () => import("@/views/register/index.vue"),
    name: "register",
    meta: {
      title: "注册",
      hidden: true,
      icon: "Promotion"
    }
  },
  // 404 页面
  {
    path: "/404",
    component: () => import("@/views/404/index.vue"),
    name: "404",
    meta: {
      title: "404",
      hidden: true,
      icon: "DocumentDelete"
    }
  }
];
