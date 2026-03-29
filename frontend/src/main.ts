import { createApp } from "vue";
import ElementPlus from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import "element-plus/dist/index.css";
import App from "./App.vue";
import "@/styles/index.scss";
import router from "./router";
import pinia from "./store";
import "./permission.ts";
import "element-plus/theme-chalk/dark/css-vars.css";
import "@/assets/fonts/iconfont.css";
import globalComponent from "@/components/index";

const app = createApp(App);

// 1. 先安装 Pinia (必须在路由之前)
app.use(pinia);

// 2. 再使用路由 (此时路由守卫可以安全使用 useStore)
app.use(router);

// 3. 现在可以使用 useStore 了 (Pinia 已安装)
// 注意：不在这里调用 useStore，而是在 App.vue 中使用
// 这样可以确保在组件生命周期内正确管理资源

// 使用 ElementPlus 组件库
app.use(ElementPlus, {
  locale: zhCn
});

// 注册全局组件
app.use(globalComponent);

app.mount("#app");
