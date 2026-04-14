<template>
  <template v-for="item in menuList" :key="item.path">
    
    <template v-if="!item.children">
      <el-menu-item
        :index="item.path"
        v-if="!item.meta.hidden"
        @click="goRoute"
      >
        <el-icon>
          <component :is="item.meta.icon"></component>
        </el-icon>
        <template #title>
          <span>{{ item.meta.title }}</span>
        </template>
      </el-menu-item>
    </template>
    
    <template v-if="item.children && item.children.length == 1">
      <el-menu-item
        :index="item.children[0].path"
        v-if="!item.children[0].meta.hidden"
        @click="goRoute"
      >
        <el-icon>
          <component :is="item.children[0].meta.icon"></component>
        </el-icon>
        <template #title>
          <span>{{ item.children[0].meta.title }}</span>
        </template>
      </el-menu-item>
    </template>
    
    <template v-if="item.children && item.children.length > 1">
      <template v-for="child in item.children" :key="child.path">
        <el-menu-item
          :index="getFullPath(item.path, child.path)"
          v-if="!child.meta.hidden"
          @click="goRoute"
        >
          <el-icon>
            <component :is="child.meta.icon"></component>
          </el-icon>
          <template #title>
            <span>{{ child.meta.title }}</span>
          </template>
        </el-menu-item>
      </template>
    </template>
  </template>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
defineProps(["menuList"]);
let $router = useRouter();
const goRoute = (vc: any) => {
$router.push(vc.index);
};
const getFullPath = (parentPath: string, childPath: string) => {
  // 如果子路径已经是完整路径（以/开头），直接返回
  if (childPath.startsWith('/')) {
    return childPath;
  }
return `${parentPath}/${childPath}`;
};
</script>
<script lang="ts">
export default {
  name: "Menu"
};
</script>

<style scoped></style>
