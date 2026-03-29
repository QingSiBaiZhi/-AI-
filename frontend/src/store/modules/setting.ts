// layout 组件相关配置仓库
import { defineStore } from "pinia";
import { ref } from "vue";

const useLayOutSettingStore = defineStore("SettingStore", () => {
  // 响应式状态：控制菜单折叠还是收起
  const fold = ref(false);
  // 响应式状态：用于控制刷新效果 (使用时间戳避免重复触发)
  const refsh = ref(0);

  // 刷新方法：增加时间戳确保每次变化都是唯一的
  const triggerRefresh = () => {
    refsh.value = Date.now();
  };

  return { fold, refsh, triggerRefresh };
});

export default useLayOutSettingStore;
