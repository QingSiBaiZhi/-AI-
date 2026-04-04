// 路由鉴权：鉴权，项目当中路由能不能被 xx 的权限的设置 (某一个路由在什么条件下可以访问)
/* eslint-disable no-console */
import router from "@/router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import useUserStore from "./store/modules/user";
import setting from "./setting";

NProgress.configure({ showSpinner: false });

// 白名单路由
const whiteList = ["/login", "/register"];

// 角色首页映射
const roleHomeMap: Record<string, string> = {
  admin: "/admin/user-management",
  user: "/user/home"
};

// 辅助函数：根据角色获取首页路径
function getHomePath(role: string) {
  return roleHomeMap[role] || "/login";
}

// 全局前置守卫
router.beforeEach(async (to, from, next) => {
  document.title = `${setting.title}`;
  NProgress.start();

  // 获取用户 store
  const userStore = useUserStore();
  const token = userStore.token;
  const isLoggedIn = !!token;

  console.log("[路由守卫]", {
    from: from.path,
    to: to.path,
    isLoggedIn,
    userRole: userStore.userRole,
    dynamicRoutesAdded: userStore.dynamicRoutesAdded
  });

  // 1. 未登录，白名单放行，否则跳登录
  if (!isLoggedIn) {
    if (whiteList.includes(to.path)) {
      console.log("[白名单放行]");
      next();
    } else {
      console.log("[未登录重定向到登录页]");
      next({ path: "/login", query: { redirect: to.path } });
    }
    return;
  }

  // 2. 已登录，确保用户角色已加载
  if (!userStore.userRole) {
    try {
      console.log("[获取用户信息]");
      await userStore.userInfo();
    } catch (error) {
      console.error("[获取用户信息失败]", error);
      await userStore.userLogout();
      next({ path: "/login", query: { redirect: to.path }, replace: true });
      return;
    }
  }

  // 3. 确保动态路由已添加 (只添加一次)
  if (!userStore.dynamicRoutesAdded) {
    try {
      console.log("[添加动态路由] 目标路径:", to.path);
      await userStore.addDynamicRoutes();
      userStore.dynamicRoutesAdded = true;

      // 重新导航到目标路径，让新路由生效
      next({ ...to, replace: true });
      return;
    } catch (error) {
      console.error("[动态路由添加失败]", error);
      // 动态路由添加失败，强制登出
      await userStore.userLogout();
      next({ path: "/login", query: { redirect: to.path }, replace: true });
      return;
    }
  }

  // 4. 处理根路径：重定向到角色首页
  if (to.path === "/") {
    const homePath = getHomePath(userStore.userRole);
    console.log("[根路径重定向] 目标:", homePath);
    next({ path: homePath, replace: true });
    return;
  }

  // 5. 权限校验：基于 meta.roles 的权限控制
  const hasPermission = () => {
    // 如果路由没有设置 roles，默认允许访问
    if (!to.meta?.roles) return true;
    // 检查用户角色是否在允许的列表中
    return to.meta.roles.includes(userStore.userRole);
  };

  if (!hasPermission()) {
    console.warn(
      "[权限拒绝] 用户无权限访问:",
      to.path,
      "用户角色:",
      userStore.userRole,
      "需要的角色:",
      to.meta.roles
    );
    const homePath = getHomePath(userStore.userRole);
    next({ path: homePath, replace: true });
    return;
  }

  // 6. 已登录用户访问白名单（如登录页），跳转首页
  if (whiteList.includes(to.path)) {
    const homePath = getHomePath(userStore.userRole);
    console.log("[已登录访问白名单] 重定向到:", homePath);
    next({ path: homePath, replace: true });
    return;
  }

  console.log("[正常放行] 目标路由:", to.path);
  next();
});

// 全局后置守卫
router.afterEach(() => {
  NProgress.done();
});
