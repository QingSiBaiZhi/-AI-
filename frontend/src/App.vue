<script setup lang="ts">
import { onMounted, onUnmounted } from "vue";
import useLayOutSettingStore from "@/store/modules/setting";
import { throttle } from "lodash-es";

const layoutStore = useLayOutSettingStore();

// **判断是否是手机端 (使用节流优化，100ms 内只触发一次)**
const checkMobile = throttle(() => {
  layoutStore.fold = window.innerWidth < 768; // 小于 768px 认为是手机
}, 100);

// **监听窗口大小变化**
onMounted(() => {
  // 初始化检查
  checkMobile();

  // 添加监听器
  window.addEventListener("resize", checkMobile);
});

// **组件卸载时清理监听器**
onUnmounted(() => {
  // 移除节流函数的监听
  window.removeEventListener("resize", checkMobile);
  // 取消节流函数，释放内存
  checkMobile.cancel();
});
</script>

<template>
  <div>
    <router-view />
  </div>
</template>

<style></style>
