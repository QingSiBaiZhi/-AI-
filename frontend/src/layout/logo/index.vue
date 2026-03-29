<template>
  <div class="logo" v-if="setting.logoHidden">
    <img :src="setting.logo" />
    <p v-show="!LayOutSettingStore.fold">{{ setting.title }}</p>
  </div>
</template>

<script setup lang="ts">
import setting from "@/setting";
import useLayOutSettingStore from "@/store/modules/setting";

let LayOutSettingStore = useLayOutSettingStore();
</script>
<script lang="ts">
export default {
  name: "Logo"
};
</script>
<style scoped lang="scss">
.logo {
  width: 100%;
  height: $base-menu-logo-height;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  position: relative;
  z-index: 1;
  overflow: hidden; // 防止文字溢出
  white-space: nowrap; // 防止文字换行
  
  // 底部边框
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 20px;
    right: 20px;
    height: 1px;
    background: #e8e8e8;
    transition: all 0.3s ease; // 添加过渡效果
  }
  
  // 折叠时的边框样式
  .layout_slider.fold &::after {
    left: 10px;
    right: 10px;
  }

  img {
    width: 40px;
    height: 40px;
    flex-shrink: 0; // 防止图片被压缩
    transition: transform 0.2s ease;
    
    &:hover {
      transform: scale(1.05);
    }
  }

  p {
    font-size: 17px;
    font-weight: 600;
    margin-left: 12px;
    color: #333;
    transition: opacity 0.3s ease; // 添加淡出动画
    opacity: 1;
    
    &[v-show="false"] {
      opacity: 0;
    }
  }
}
</style>
