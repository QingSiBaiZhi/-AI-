<template>
  
  <el-icon style="margin-right: 10px" @click="changeIcon">
    <component :is="LayOutSettingStore.fold ? 'Fold' : 'Expand'"></component>
  </el-icon>
  
  <el-breadcrumb separator-icon="ArrowRight">
    
    <el-breadcrumb-item
      v-for="(item, index) in $route.matched"
      :key="index"
      v-show="item.meta.title"
      :to="item.path"
    >
      
      <el-icon>
        <component :is="item.meta.icon"></component>
      </el-icon>
      
      <span>{{ item.meta.title }}</span>
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { useRoute } from "vue-router";
import useLayOutSettingStore from "@/store/modules/setting";

let LayOutSettingStore = useLayOutSettingStore();
let $route = useRoute();
const changeIcon = () => {
  LayOutSettingStore.fold = !LayOutSettingStore.fold;
};
</script>
<script lang="ts">
export default {
  name: "Breadcrumb"
};
</script>
<style scoped lang="scss">
.el-icon {
  cursor: pointer;
  font-size: 20px;
  color: #666;
  transition: all 0.2s ease;
  
  &:hover {
    color: #3498db;
  }
}

:deep(.el-breadcrumb) {
  display: flex;
  align-items: center;
  
  .el-breadcrumb-item {
    display: flex;
    align-items: center;
    
    span {
      margin-left: 4px;
      color: #666;
    }
  }
}
</style>
