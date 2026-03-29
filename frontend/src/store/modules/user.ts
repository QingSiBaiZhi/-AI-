//创建用户相关的小仓库

import { defineStore } from "pinia";
//引入接口
import type { loginFormData } from "@/api/user/type";
import type { UserState } from "./types/type";
//引入操作本地存储的工具方法
import {
  GET_ROLE,
  GET_TOKEN,
  REMOVE_TOKEN,
  REMOVE_ROLE,
  REMOVE_USERINFO,
  SET_AVATAR,
  SET_ID,
  SET_ROLE,
  SET_TOKEN,
  SET_USER_NAME
} from "@/utils/token";
//引入路由 (常量路由和异步路由)
import { constantRoutes } from "@/router/routes/constant";
import { asyncRoutes } from "@/router/routes/async";
import router from "@/router";
import { createRouter, createWebHistory } from "vue-router";
import { userLoginUsingPost } from "@/api/userController";

//创建用户小仓库
const useUserStore = defineStore("User", {
  //小仓库存储数据地方
  state: (): UserState => {
    return {
      token: GET_TOKEN(), //用户唯一标识 token
      userName: "",
      menuRoutes: [], //存储当前角色的路由菜单（用于左侧菜单渲染）
      avatar: "",
      //存储当前用户是否包含某一个按钮
      buttons: [],
      userRole: "",
      id: "",
      dynamicRoutesAdded: false // 防止重复添加动态路由的标志
    };
  },
  //异步 | 逻辑的地方
  actions: {
    //用户登录的方法
    async userLogin(data: loginFormData) {
      //登录请求
      const result: any = await userLoginUsingPost(data);
      //登录请求：成功 200->token
      //登录请求：失败 201->登录失败错误的信息
      if (result.code == 200) {
        // console.log(result);
        this.userName = result.data.userName;
        this.userRole = result.data.userRole;
        this.avatar = result.data.userAvatar;
        this.id = result.data.id;

        // 根据角色生成菜单路由
        this.generateMenuRoutes(result.data.userRole);

        //pinia 仓库存储一下 token
        //由于 pinia|vuex 存储数据其实利用 js 对象
        this.token = result.hashMap.token as string;
        //本地存储持久化存储一份
        SET_TOKEN(result.hashMap.token as string);
        // 本地存储用户 id
        SET_ID(result.data.id as string);
        // 本地存储用户角色
        SET_ROLE(this.userRole);
        // 本地存储用户头像
        SET_AVATAR(result.data.userAvatar as string);
        // 本地存储用户昵称
        SET_USER_NAME(result.data.userName);

        // 重置动态路由添加标志，以便下次刷新时重新添加
        this.dynamicRoutesAdded = false;

        //能保证当前 async 函数返回一个成功的 promise
        return "ok";
      } else {
        return Promise.reject(new Error(result.data as any));
      }
    },
    //获取用户信息方法（从本地存储恢复角色）
    async userInfo() {
      //获取用户信息进行存储仓库当中 [用户头像、名字]
      const role = GET_ROLE();
      if (!role) {
        return Promise.reject("角色不存在");
      }

      this.userRole = role; // 关键修复：设置角色状态

      // 根据角色生成菜单路由
      this.generateMenuRoutes(role);

      return Promise.resolve();
    },

    // 根据角色生成菜单路由（辅助方法）
    generateMenuRoutes(role: string) {
      if (role === "admin") {
        // 管理员可以看到所有路由
        this.menuRoutes = asyncRoutes;
      } else if (role === "user") {
        // 普通用户只保留用户路由
        this.menuRoutes = asyncRoutes.filter((route) => route.path === "/user");
      } else {
        this.menuRoutes = [];
      }

      console.log(
        "当前用户菜单路由:",
        this.menuRoutes.map((r) => r.path)
      );
    },

    // 添加动态路由（由路由守卫调用，保证只添加一次）
    async addDynamicRoutes() {
      if (this.dynamicRoutesAdded) {
        console.log("[动态路由] 已添加过，跳过");
        return Promise.resolve();
      }

      try {
        console.log(
          "[动态路由] 开始添加，menuRoutes:",
          this.menuRoutes.map((r) => r.path)
        );

        // 添加当前角色对应的路由模块
        this.menuRoutes.forEach((route) => {
          router.addRoute(route);
        });

        // 添加 404 兜底路由（仅在未添加时）
        if (!router.hasRoute("404")) {
          router.addRoute({
            path: "/:pathMatch(.*)*",
            redirect: "/404",
            name: "CatchAll",
            meta: { hidden: true }
          });
        }

        // 验证关键路由是否添加成功
        const hasHome = router.hasRoute("home");
        const hasAdminNotice = router.hasRoute("noticeManagement");
        const hasSpotManagement = router.hasRoute("spotManagement");
        const allRoutes = router.getRoutes();

        console.log(
          "[动态路由] 添加结果 - home 路由存在:",
          hasHome,
          "admin 通知路由存在:",
          hasAdminNotice,
          "景点管理路由存在:",
          hasSpotManagement
        );
        console.log(
          "[动态路由] 所有已注册路由路径:",
          allRoutes.map((r) => `${r.name}(${r.path})`).join(", ")
        );

        this.dynamicRoutesAdded = true;
        return Promise.resolve();
      } catch (error) {
        console.error("[动态路由] 添加失败:", error);
        return Promise.reject(error);
      }
    },
    //退出登录
    async userLogout() {
      console.log("执行登出操作...");

      // 重置动态路由
      this.resetRouter();

      //重置所有状态
      this.token = "";
      this.userName = "";
      this.userRole = "";
      this.avatar = "";
      this.menuRoutes = [];
      this.dynamicRoutesAdded = false;

      //清除本地存储
      REMOVE_TOKEN();
      REMOVE_ROLE();
      REMOVE_USERINFO();

      console.log("登出完成，状态已重置");
      return "ok";
    },

    // 重置路由（登出时清理动态路由）
    resetRouter() {
      console.log("[重置路由] 开始恢复初始路由表");
      // 通过重新创建 router 实例来重置 matcher
      const newRouter = createRouter({
        history: createWebHistory(),
        routes: constantRoutes
      });
      // 替换全局 router 的 matcher
      router.matcher = newRouter.matcher;
      console.log("[重置路由] 完成");
    },
    // 更新头像的方法
    async updateAvatar(newAvatar: string) {
      this.avatar = newAvatar;
      SET_AVATAR(newAvatar); // 同步更新本地存储
    }
  },
  getters: {}
});
//对外暴露获取小仓库方法
export default useUserStore;
