/* eslint-disable no-console */
import { defineStore } from "pinia";
import type { loginFormData } from "@/api/user/type";
import type { UserState } from "./types/type";
import {
  GET_ROLE,
  GET_AVATAR,
  GET_USER_NAME,
  GET_TOKEN,
  REMOVE_ROLE,
  REMOVE_TOKEN,
  REMOVE_USERINFO,
  SET_AVATAR,
  SET_ID,
  SET_ROLE,
  SET_TOKEN,
  SET_USER_NAME
} from "@/utils/token";
import { constantRoutes } from "@/router/routes/constant";
import { asyncRoutes } from "@/router/routes/async";
import router from "@/router";
import { userLoginUsingPost } from "@/api/userController";

const isRouteName = (name: unknown): name is string | symbol =>
  typeof name === "string" || typeof name === "symbol";

const useUserStore = defineStore("User", {
  state: (): UserState => ({
    token: GET_TOKEN(),
    userName: GET_USER_NAME(),
    menuRoutes: [],
    avatar: GET_AVATAR(),
    buttons: [],
    userRole: "",
    id: "",
    dynamicRoutesAdded: false
  }),

  actions: {
    async userLogin(data: loginFormData) {
      const result: any = await userLoginUsingPost(data);

      if (result?.code !== 200) {
        return Promise.reject(new Error(result?.message || "登录失败"));
      }

      this.userName = result?.data?.userName || "";
      this.userRole = result?.data?.userRole || "";
      this.avatar = result?.data?.userAvatar || "";
      this.id = result?.data?.id ?? "";

      this.generateMenuRoutes(this.userRole);

      const token = (result?.hashMap?.token ||
        result?.data?.token ||
        "") as string;
      this.token = token;
      SET_TOKEN(token);
      SET_ID(String(this.id));
      SET_ROLE(this.userRole);
      SET_AVATAR(this.avatar || "");
      SET_USER_NAME(this.userName || "");

      this.dynamicRoutesAdded = false;
      return "ok";
    },

    async userInfo() {
      const role = GET_ROLE();
      if (!role) {
        return Promise.reject(new Error("角色不存在"));
      }

      this.userRole = role;
      this.generateMenuRoutes(role);
      return Promise.resolve();
    },

    generateMenuRoutes(role: string) {
      if (role === "admin") {
        this.menuRoutes = asyncRoutes;
      } else if (role === "user") {
        this.menuRoutes = asyncRoutes.filter((route) => route.path === "/user");
      } else {
        this.menuRoutes = [];
      }

      console.log(
        "当前用户菜单路由:",
        this.menuRoutes.map((route) => route.path)
      );
    },

    async addDynamicRoutes() {
      if (this.dynamicRoutesAdded) {
        console.log("[动态路由] 已添加，跳过");
        return Promise.resolve();
      }

      try {
        console.log(
          "[动态路由] 开始添加，menuRoutes:",
          this.menuRoutes.map((route) => route.path)
        );

        this.menuRoutes.forEach((route) => {
          router.addRoute(route);
        });

        if (!router.hasRoute("CatchAll")) {
          router.addRoute({
            path: "/:pathMatch(.*)*",
            redirect: "/404",
            name: "CatchAll",
            meta: { hidden: true }
          });
        }

        const hasHome = router.hasRoute("home");
        const hasAdminNotice = router.hasRoute("noticeManagement");
        const hasSpotManagement = router.hasRoute("spotManagement");
        const allRoutes = router.getRoutes();

        console.log(
          "[动态路由] 添加结果 - home:",
          hasHome,
          "admin notice:",
          hasAdminNotice,
          "spot management:",
          hasSpotManagement
        );
        console.log(
          "[动态路由] 所有已注册路由:",
          allRoutes
            .map((route) => `${String(route.name ?? "")}( ${route.path} )`)
            .join(", ")
        );

        this.dynamicRoutesAdded = true;
        return Promise.resolve();
      } catch (error) {
        console.error("[动态路由] 添加失败:", error);
        return Promise.reject(error);
      }
    },

    async userLogout() {
      console.log("执行登出操作...");

      this.resetRouter();

      this.token = "";
      this.userName = "";
      this.userRole = "";
      this.avatar = "";
      this.menuRoutes = [];
      this.dynamicRoutesAdded = false;

      REMOVE_TOKEN();
      REMOVE_ROLE();
      REMOVE_USERINFO();

      console.log("登出完成，状态已重置");
      return "ok";
    },

    resetRouter() {
      console.log("[重置路由] 开始恢复初始路由表");

      const preserveRouteNames = new Set(
        constantRoutes.map((route) => route.name).filter(isRouteName)
      );

      router.getRoutes().forEach((route) => {
        if (isRouteName(route.name) && !preserveRouteNames.has(route.name)) {
          router.removeRoute(route.name);
        }
      });

      this.dynamicRoutesAdded = false;
      console.log("[重置路由] 完成");
    },

    async updateAvatar(newAvatar: string) {
      this.avatar = newAvatar;
      SET_AVATAR(newAvatar);
    }
  },

  getters: {}
});

export default useUserStore;
