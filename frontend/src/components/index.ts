import SvgIcon from "./SvgIcon/index.vue";
import type { App } from "vue";
// 引入ElementUi Plus图标库
import * as ElementPlusIconsVue from "@element-plus/icons-vue";
const allGlobalComponent: any = { SvgIcon };
export default {
  install(app: App) {
    Object.keys(allGlobalComponent).forEach((key: string) => {
      app.component(key, allGlobalComponent[key]);
    });
    // 将ElementUi-Plus图标库 注册为全局组件
    for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
      app.component(key, component);
    }
  }
};
