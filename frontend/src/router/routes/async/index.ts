// 汇总所有异步路由模块
import adminRoutes from "./admin";
import userRoutes from "./user";

export const asyncRoutes = [adminRoutes, userRoutes];
