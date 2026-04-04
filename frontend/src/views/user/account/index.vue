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
          <el-upload
            class="avatar-uploader__trigger"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
            :http-request="handleAvatarUpload"
          >
            <el-button plain :loading="uploadingAvatar">上传头像</el-button>
          </el-upload>
          <span class="avatar-uploader__tip">
            支持 JPG / PNG / WEBP / SVG，且文件不超过 1MB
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
        <el-tab-pane label="我的订单" name="orders">
          <SpotOrderList :spot-order-list="spotOrderList" />
        </el-tab-pane>
        <el-tab-pane label="我的评论" name="comments">
          <MyComment />
        </el-tab-pane>
        <el-tab-pane label="旅行日历" name="calendar">
          <HeatmapChart :data="chartData" :year="selectedYear" />
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage, type UploadRawFile, type UploadRequestOptions } from "element-plus";
import useUserStore from "@/store/modules/user";
import { GET_ID } from "@/utils/token";
import { getUserVoByIdUsingGet, updateMyUserUsingPost } from "@/api/userController";
import { listUserSpotFavoritesVoByPageUsingPost } from "@/api/userSpotFavoritesController";
import { getTravelDataUsingGet, listSpotOrderVoByPageUsingPost } from "@/api/spotOrderController";
import { uploadFileUsingPost } from "@/api/fileController";
import Post from "@/components/Post/index.vue";
import MyComment from "@/components/MyComment/index.vue";
import SpotOrderList from "@/components/SpotOrderList/index.vue";
import SpotList from "@/components/SpotList/index.vue";
import HeatmapChart from "@/components/CalendarChart/index.vue";

const activeName = ref("posts");
const userStore = useUserStore();
const uploadingAvatar = ref(false);
const newUserAvatar = ref("");
const newUserName = ref("");
const spotOrderList = ref<any[]>([]);
const chartData = ref<{ date: string; value: number }[]>([]);
const selectedYear = ref("2025");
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

const fetchTravelData = async (userId: number | string, payStatus: number) => {
  try {
    const res = await getTravelDataUsingGet({ userId, payStatus });
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取旅行数据失败");
      return;
    }
    chartData.value = res.data || [];
  } catch {
    ElMessage.error("获取旅行数据失败");
  }
};

const loadSpotOrderList = async () => {
  try {
    const res = await listSpotOrderVoByPageUsingPost({
      current: 1,
      pageSize: 10,
      userId: GET_ID()
    });
    if (res.code !== 200) {
      ElMessage.error("获取订单列表失败");
      return;
    }
    spotOrderList.value = res.data.records || [];
  } catch {
    ElMessage.error("获取订单列表失败");
  }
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

const updateUserInfo = async () => {
  const res = await updateMyUserUsingPost({
    userAvatar: newUserAvatar.value || user.value.userAvatar,
    userName: newUserName.value || user.value.userName,
    userProfile: user.value.userProfile
  });
  if (res.code !== 200) {
    ElMessage.error("更新用户信息失败");
    return;
  }
  await userStore.updateAvatar(newUserAvatar.value || user.value.userAvatar);
  ElMessage.success("用户信息更新成功");
  await getUserInformationById();
};

const beforeAvatarUpload = (file: UploadRawFile) => {
  const fileName = file.name || "";
  const fileSuffix = fileName.includes(".")
    ? fileName.split(".").pop()?.toLowerCase() || ""
    : "";
  const isImageMime = file.type ? file.type.startsWith("image/") : false;
  const isAllowedSuffix = ["jpeg", "jpg", "png", "webp", "svg"].includes(fileSuffix);

  if (!isImageMime && !isAllowedSuffix) {
    ElMessage.error("仅支持 JPG / PNG / WEBP / SVG 格式");
    return false;
  }

  const isLtOneMB = file.size / 1024 / 1024 < 1;
  if (!isLtOneMB) {
    ElMessage.error("头像大小不能超过 1MB");
    return false;
  }
  return true;
};

const handleAvatarUpload = async (options: UploadRequestOptions) => {
  uploadingAvatar.value = true;
  try {
    const uploadRes = await uploadFileUsingPost({}, { biz: "user_avatar" }, options.file as File);
    if (uploadRes.code !== 200 || !uploadRes.data) {
      const message = uploadRes.message || "头像上传失败";
      ElMessage.error(message);
      options.onError?.(new Error(message));
      return;
    }

    const avatarUrl = uploadRes.data;
    const saveRes = await updateMyUserUsingPost({ userAvatar: avatarUrl });
    if (saveRes.code !== 200) {
      const message = saveRes.message || "头像保存失败";
      ElMessage.error(message);
      options.onError?.(new Error(message));
      return;
    }

    newUserAvatar.value = avatarUrl;
    user.value.userAvatar = avatarUrl;
    await userStore.updateAvatar(avatarUrl);
    options.onSuccess?.(uploadRes);
    ElMessage.success("头像上传并保存成功");
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || error?.message || "头像上传失败";
    options.onError?.(error);
    ElMessage.error(errorMessage);
  } finally {
    uploadingAvatar.value = false;
  }
};

onMounted(() => {
  getUserInformationById();
  loadSpotList();
  loadSpotOrderList();
  fetchTravelData(GET_ID() as string, 1);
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
