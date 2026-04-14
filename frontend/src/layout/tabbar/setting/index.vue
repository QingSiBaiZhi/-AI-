<template>
  <el-button
    size="small"
    @click="updateRefsh"
    icon="Refresh"
    circle
  ></el-button>
  <el-button
    size="small"
    @click="fullScren"
    icon="FullScreen"
    circle
  ></el-button>

  <el-popover placement="bottom" title="主题设置" :width="300" trigger="click">
    <div style="display: flex; flex-direction: column; gap: 12px">
      <div
        style="
          display: flex;
          align-items: center;
          justify-content: space-between;
        "
      >
        <span style="font-size: 14px; color: #606266">主题颜色</span>
        <el-color-picker
          v-model="color"
          @change="setColor"
          :teleported="false"
          size="small"
          show-alpha
          :predefine="predefineColors"
        />
      </div>
      <div
        style="
          display: flex;
          align-items: center;
          justify-content: space-between;
        "
      >
        <span style="font-size: 14px; color: #606266">暗黑模式</span>
        <el-switch
          v-model="dark"
          @change="changeDark"
          inline-prompt
          active-icon="MoonNight"
          inactive-icon="Sunny"
        />
      </div>
    </div>
    <template #reference>
      <el-button size="small" icon="Setting" circle></el-button>
    </template>
  </el-popover>
  <img
    :src="userStore.avatar"
    style="width: 24px; height: 24px; margin: 0 0 0 10px; border-radius: 50%"
  />
  
  <el-dropdown>
    <span class="el-dropdown-link">
      {{ userStore.userAccount }}
      <el-icon class="el-icon--right">
        <arrow-down />
      </el-icon>
    </span>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item icon="UserFilled" @click="goPersonalHomePage"
          >个人主页
        </el-dropdown-item>
        
        <el-dropdown-item
          v-if="userStore.userRole === 'admin'"
          icon="Monitor"
          @click="switchToUserDashboard"
        >
          切换到用户主页
        </el-dropdown-item>
        
        <el-dropdown-item
          v-if="isInUserModeAsAdmin"
          icon="OfficeBuilding"
          @click="switchToAdminDashboard"
        >
          切换到管理员主页
        </el-dropdown-item>
        <el-dropdown-item @click="logout" icon="CircleClose"
          >退出登录
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
import { onMounted, ref, computed } from "vue";
import userUserStore from "@/store/modules/user";
import useLayOutSettingStore from "@/store/modules/setting";
import { GET_ID } from "@/utils/token";
import { UserData } from "@/api/user/type";
import { getUserVoByIdUsingGet } from "@/api/userController";
import { ElMessage } from "element-plus";
let $router = useRouter();
let layOutSettingStore = useLayOutSettingStore();
let userStore = userUserStore();
let dark = ref<boolean>(false);
const user = ref<UserData>({
  id: 0,
  userName: "",
  userAccount: "",
  userAvatar: "",
  gender: 0,
  userRole: "",
  userPassword: "",
  accessKey: "",
  secretKey: "",
  invitationCode: "",
  email: "",
  balance: 0,
  createTime: "",
  updateTime: "",
  isDelete: 0,
  tokenValue: ""
});
onMounted(() => {
  getUserInformationById();
});

const getUserInformationById = async () => {
  const id = GET_ID();
  if (id == null) {
    return ElMessage.info("获取用户信息失败");
  }
  const stringId = BigInt(id as string) as any;
  let result: any = await getUserVoByIdUsingGet({
    id: stringId
  });
  if (result.code == 200) {
    user.value = result.data;
  }
  getUserAvatar();
  getUserAccount();
};
const getUserAvatar = () => {
  userStore.avatar = user.value.userAvatar;
};
const getUserAccount = () => {
  userStore.userAccount = user.value.userAccount;
};

// 判断是否是以管理员身份但处于用户模式
const isInUserModeAsAdmin = computed(() => {
  // 如果原始角色是管理员但当前处于用户模式，则显示切换到管理员的选项
  const originalRole = localStorage.getItem("originalUserRole");
  // 确保当前用户的真实角色是admin，但界面角色是user
  return (
    originalRole === "admin" &&
    userStore.userRole === "user" &&
    user.value.userRole === "admin"
  );
});
const updateRefsh = () => {
  layOutSettingStore.triggerRefresh();
};
const fullScren = () => {
  // Dom对象的一个属性: 可以用来判断当前是否为全屏模式(trueORfalse)
  let full = document.fullscreenElement;
if (!full) {
    // 文档根节点的方法requestFullscreen实现全屏模式
    document.documentElement.requestFullscreen();
  } else {
document.exitFullscreen();
  }
};
const goPersonalHomePage = () => {
  $router.push("/user/account");
};
const logout = async () => {
  await userStore.userLogout();
  // 使用 window.location.href 强制跳转，避免路由 matcher 已被重置的问题
  window.location.href = '/login';
};
const switchToUserDashboard = () => {
const originalRole = user.value.userRole; // 保存真实的用户角色
  localStorage.setItem("originalUserRole", originalRole);

  // 设置当前角色为'user'，这将导致菜单更新
  userStore.userRole = "user";
userStore.userInfo();
$router.push("/user");
};
const switchToAdminDashboard = () => {
const originalRole = localStorage.getItem("originalUserRole") || "admin";

  // 设置当前角色为'admin'，这将导致菜单更新
  userStore.userRole = originalRole;
userStore.userInfo();
$router.push("/admin");
};
const color = ref("rgba(255, 120, 0)");
const predefineColors = ref([
  "#ff4500",
  "#ff8c00",
  "#ffd700",
  "#90ee90",
  "#00ced1",
  "#1e90ff",
  "#c71585",
  "rgba(255, 69, 0, 0.68)",
  "rgb(255, 120, 0)",
  "hsv(51, 100, 98)",
  "hsva(120, 40, 94, 0.5)",
  "hsl(181, 100%, 37%)",
  "hsla(209, 100%, 56%, 0.73)",
  "#c7158577"
]);

//switch开关的chang事件进行暗黑模式的切换
const changeDark = () => {
let html = document.documentElement;
dark.value ? (html.className = "dark") : (html.className = "");
};
const setColor = () => {
  //通知js修改根节点的样式对象的属性与属性值
  const html = document.documentElement;
  html.style.setProperty("--el-color-primary", color.value);
};
</script>
<script lang="ts">
export default {
  name: "Setting"
};
</script>
<style scoped lang="scss">
.el-dropdown-link {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: var(--el-text-color-regular);
  line-height: 1;
}

.el-icon--right {
  margin-left: 4px;
}
</style>
