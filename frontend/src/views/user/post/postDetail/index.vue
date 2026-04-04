<template>
  <div class="apple-page post-detail-page">
    <article class="post-shell apple-card">
      <header class="post-head">
        <el-avatar :src="post.user?.userAvatar || undefined" />
        <div>
          <p class="author">{{ post.user?.userName || "用户" }}</p>
          <p class="time">{{ post.createTime || "-" }}</p>
        </div>
      </header>

      <h1>{{ post.title }}</h1>
      <MdPreview
        class="post-body"
        editor-id="postDetailPreview"
        :modelValue="post.content"
        previewTheme="github"
        showCodeRowNumber
      />

      <footer class="post-metrics">
        <button class="metric-btn" @click="doThumb">
          <img
            v-if="initLikeStatus === 0"
            src="@/assets/icons/dianzan.svg"
            alt="点赞"
          />
          <img v-else src="@/assets/icons/alreadyLike.svg" alt="已点赞" />
          <span>{{ likeCount }}</span>
        </button>

        <button class="metric-btn" @click="handleCollect">
          <el-icon v-if="initCollectStatus === 0"><Star /></el-icon>
          <el-icon v-else><StarFilled color="#f5b301" /></el-icon>
          <span>{{ collectCount }}</span>
        </button>

        <button class="metric-btn" @click="shareDialogVisible = true">
          <el-icon><Share /></el-icon>
          <span>分享</span>
        </button>
      </footer>
    </article>

    <el-dialog v-model="shareDialogVisible" width="420px">
      <div class="share-dialog-content">
        <h3>分享该攻略</h3>
        <el-card>
          <div class="link-container">
            <span>{{ currentPageUrl }}</span>
            <el-button type="primary" @click="copyLink">复制</el-button>
          </div>
        </el-card>
        <el-card class="qr-card">
          <QRCodeVue3 :value="currentPageUrl" :width="200" :height="200" />
        </el-card>
      </div>
    </el-dialog>

    <Comments :postId="postId" class="apple-section" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { MdPreview } from "md-editor-v3";
import QRCodeVue3 from "qrcode-vue3";
import useClipboard from "vue-clipboard3";
import Comments from "@/components/Comment/index.vue";
import { getPostVoByIdUsingGet } from "@/api/postController";
import { doPostFavourUsingPost } from "@/api/postFavourController";
import { doThumbUsingPost } from "@/api/postThumbController";

const route = useRoute();
const postId = route.params.id;
const shareDialogVisible = ref(false);
const currentPageUrl = ref(window.location.href);

const post = ref<any>({
  id: postId,
  title: "",
  content: "",
  createTime: "",
  user: {
    userName: "",
    userAvatar: ""
  }
});

const likeCount = ref(0);
const collectCount = ref(0);
const initCollectStatus = ref(0);
const initLikeStatus = ref(0);

const fetchPostDetail = async () => {
  try {
    const response = await getPostVoByIdUsingGet({ id: postId });
    if (!response?.data) return;
    post.value = response.data;
  } catch {
    ElMessage.error("获取攻略详情失败");
  }
};

const getPostLikeAndCollect = async () => {
  const res = await getPostVoByIdUsingGet({ id: post.value.id });
  if (res.code !== 200) {
    ElMessage.error("获取攻略互动数据失败");
    return;
  }
  likeCount.value = res.data.thumbNum || 0;
  collectCount.value = res.data.favourNum || 0;
};

// Existing backend currently only exposes toggle endpoints.
// To detect initial status, toggle once to inspect and toggle back immediately.
const getInitCollectAndLikeStatus = async () => {
  const thumbRes = await doThumbUsingPost({ postId: post.value.id });
  initLikeStatus.value = thumbRes.data === 1 ? 0 : 1;
  await doThumbUsingPost({ postId: post.value.id });

  const favourRes = await doPostFavourUsingPost({ postId: post.value.id });
  initCollectStatus.value = favourRes.data === 1 ? 0 : 1;
  await doPostFavourUsingPost({ postId: post.value.id });
};

const doThumb = async () => {
  const res = await doThumbUsingPost({ postId: post.value.id });
  if (res.code !== 200) {
    ElMessage.error("点赞操作失败");
    return;
  }
  initLikeStatus.value = res.data === -1 ? 0 : 1;
  ElMessage.success(res.data === -1 ? "已取消点赞" : "点赞成功");
  await getPostLikeAndCollect();
};

const handleCollect = async () => {
  const res = await doPostFavourUsingPost({ postId });
  if (res.code !== 200) {
    ElMessage.error("收藏操作失败");
    return;
  }
  initCollectStatus.value = initCollectStatus.value === 0 ? 1 : 0;
  ElMessage.success(initCollectStatus.value === 1 ? "收藏成功" : "已取消收藏");
  await getPostLikeAndCollect();
};

const { toClipboard } = useClipboard();
const copyLink = async () => {
  try {
    await toClipboard(currentPageUrl.value);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
};

onMounted(async () => {
  await fetchPostDetail();
  await getPostLikeAndCollect();
  await getInitCollectAndLikeStatus();
});
</script>

<style scoped lang="scss">
.post-detail-page {
  padding-top: 28px;
}

.post-shell {
  padding: 20px;
}

.post-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author {
  font-weight: 600;
}

.time {
  color: var(--apple-text-secondary);
  font-size: 13px;
}

h1 {
  margin-top: 18px;
  font-size: clamp(30px, 4vw, 48px);
  line-height: 1.1;
  letter-spacing: -0.02em;
}

.post-body {
  margin-top: 16px;
}

.post-metrics {
  margin-top: 16px;
  display: flex;
  gap: 10px;
}

.metric-btn {
  border: 1px solid var(--apple-border);
  background: #fff;
  border-radius: 999px;
  height: 36px;
  padding: 0 14px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.metric-btn:hover {
  border-color: var(--apple-accent);
  color: var(--apple-accent);
}

.metric-btn img {
  width: 16px;
  height: 16px;
}

.share-dialog-content {
  display: grid;
  gap: 12px;
}

.share-dialog-content h3 {
  font-size: 24px;
  text-align: center;
}

.link-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.link-container span {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.qr-card {
  width: fit-content;
  margin: 0 auto;
}
</style>
