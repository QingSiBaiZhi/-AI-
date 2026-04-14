<template>
  <div class="apple-page account-page">
    <header>
      <h1 class="apple-page-title">个人中心</h1>
      <p class="apple-page-subtitle">
        在一个页面中管理个人资料、收藏内容、订单和旅行记录。
      </p>
    </header>

    <section class="profile-shell apple-card">
      <div class="profile-main">
        <el-avatar :src="currentAvatar || undefined" :size="84" />
        <div class="profile-copy">
          <h3>{{ user.userName || "用户" }}</h3>
          <p>用户编号：{{ user.id || "-" }}</p>
          <p>角色：{{ user.userRole || "-" }}</p>
        </div>
      </div>
      <div class="profile-form">
        <div class="avatar-uploader">
          <el-input
            id="avatarUrlInput"
            v-model="newUserAvatar"
            placeholder="请输入头像图片 HTTP/HTTPS 链接"
          />
          <span class="avatar-uploader__tip">
            仅支持 http:// 或 https:// 开头的图片链接
          </span>
        </div>
        <el-input
          id="editUserNameInput"
          v-model="newUserName"
          placeholder="显示名称"
        />
        <el-input
          id="userProfileInput"
          v-model="user.userProfile"
          type="textarea"
          :rows="3"
          placeholder="个人简介"
        />
        <el-button type="primary" @click="updateUserInfo">保存资料</el-button>
      </div>
    </section>

    <section class="apple-section">
      <el-tabs v-model="activeName">
        <el-tab-pane label="收藏攻略" name="posts">
          <Post />
        </el-tab-pane>
        <el-tab-pane label="收藏景点" name="spots">
          <SpotList :spot-list="spotList" />
        </el-tab-pane>
        <el-tab-pane label="我的评论" name="comments">
          <MyComment />
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/modules/user";
import { GET_ID } from "@/utils/token";
import { getUserVoByIdUsingGet, updateMyUserUsingPost } from "@/api/userController";
import { listUserSpotFavoritesVoByPageUsingPost } from "@/api/userSpotFavoritesController";
import Post from "@/components/Post/index.vue";
import MyComment from "@/components/MyComment/index.vue";
import SpotList from "@/components/SpotList/index.vue";

const activeName = ref("posts");
const userStore = useUserStore();
const newUserAvatar = ref("");
const newUserName = ref("");
const spotList = ref<any[]>([]);

const user = ref({
  id: 0,
  userAvatar: "",
  userName: "",
  userProfile: "",
  userRole: ""
});

const currentAvatar = computed(() => newUserAvatar.value || user.value.userAvatar || "");

const getUserInformationById = async () => {
  const id = GET_ID();
  const result: any = await getUserVoByIdUsingGet({ id });
  if (result.code !== 200) {
    return;
  }
  user.value = result.data;
  newUserAvatar.value = user.value.userAvatar || "";
  newUserName.value = user.value.userName || "";
};

const loadSpotList = async () => {
  try {
    const res = await listUserSpotFavoritesVoByPageUsingPost({
      current: 1,
      pageSize: 10,
      userId: GET_ID(),
      status: 1
    });
    if (res.code !== 200) {
      ElMessage.error("获取收藏景点失败");
      return;
    }
    spotList.value = (res.data.records || []).map((item: any) => ({
      ...item,
      id: item.spotId
    }));
  } catch {
    ElMessage.error("获取收藏景点失败");
  }
};

const isValidAvatarUrl = (url: string) => /^https?:\/\/\S+$/i.test(url);

const updateUserInfo = async () => {
  const avatarUrl = newUserAvatar.value.trim();
  if (avatarUrl && !isValidAvatarUrl(avatarUrl)) {
    ElMessage.error("头像链接格式错误，请使用 http:// 或 https:// 开头");
    return;
  }

  const res = await updateMyUserUsingPost({
    userAvatar: avatarUrl || user.value.userAvatar,
    userName: newUserName.value || user.value.userName,
    userProfile: user.value.userProfile
  });
  if (res.code !== 200) {
    ElMessage.error("更新用户信息失败");
    return;
  }
  await userStore.updateAvatar(avatarUrl || user.value.userAvatar);
  ElMessage.success("用户信息更新成功");
  await getUserInformationById();
};

onMounted(() => {
  getUserInformationById();
  loadSpotList();
});
</script>

<style scoped lang="scss">
.account-page {
  padding-top: 28px;
}

.profile-shell {
  margin-top: 22px;
  padding: 20px;
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 20px;
}

.profile-main {
  display: flex;
  align-items: center;
  gap: 14px;
}

.profile-copy h3 {
  font-size: 24px;
  line-height: 1.15;
}

.profile-copy p {
  margin-top: 6px;
  color: var(--apple-text-secondary);
}

.profile-form {
  display: grid;
  gap: 10px;
}

.avatar-uploader {
  display: grid;
  gap: 6px;
}

.avatar-uploader__tip {
  color: var(--apple-text-secondary);
  font-size: 12px;
}

:deep(.el-tabs__item) {
  font-weight: 600;
}

@media (max-width: 900px) {
  .profile-shell {
    grid-template-columns: 1fr;
  }
}
</style>
