<template>
  <template v-for="item in menuList" :key="item.path">
    <!--没有子路由-->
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
    <!-- 有子路由但是只有一个子路由 -->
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
    <!-- 有子路由且个数大于一个，全部展平为一级菜单 -->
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
//获取父组件传递过来的全部路由数组
defineProps(["menuList"]);

//获取路由器对象
let $router = useRouter();
//点击菜单的回调
const goRoute = (vc: any) => {
  //路由跳转
  $router.push(vc.index);
};

// 获取完整路径
const getFullPath = (parentPath: string, childPath: string) => {
  // 如果子路径已经是完整路径（以/开头），直接返回
  if (childPath.startsWith('/')) {
    return childPath;
  }
  // 否则拼接父路径和子路径
  return `${parentPath}/${childPath}`;
};
</script>
<script lang="ts">
export default {
  name: "Menu"
};
</script>

<style scoped></style>
