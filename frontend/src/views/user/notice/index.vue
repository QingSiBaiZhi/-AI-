<template>
  <div class="apple-page notice-page">
    <header>
      <h1 class="apple-page-title">旅游公告</h1>
      <p class="apple-page-subtitle">
        及时查看近期旅游通知与平台运营信息。
      </p>
    </header>

    <section class="notice-marquee apple-card">
      <p>{{ tickerText }}</p>
    </section>

    <section v-loading="loading" class="notice-list">
      <article v-for="item in noticeList" :key="item.id" class="notice-item apple-card">
        <h3>{{ item.noticeTitle }}</h3>
        <p class="notice-meta">{{ item.createTime }}</p>
        <p class="notice-content multiline-text">{{ item.noticeContent }}</p>
      </article>
    </section>

    <el-empty
      v-if="!loading && noticeList.length === 0"
      description="暂无公告"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { listNoticeVoByPageUsingPost } from "@/api/noticeController";

const tickerText = ref(
  "出发前请先查看最新官方旅游公告与提醒信息。"
);
const noticeList = ref<any[]>([]);
const loading = ref(false);

const getNoticeList = async () => {
  loading.value = true;
  try {
    const res = await listNoticeVoByPageUsingPost({
      current: 1,
      pageSize: 15
    });
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取公告失败");
      return;
    }
    noticeList.value = res.data.records || [];
  } catch {
    ElMessage.error("获取公告失败");
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  getNoticeList();
});
</script>

<style scoped lang="scss">
.notice-page {
  padding-top: 28px;
}

.notice-marquee {
  margin-top: 22px;
  padding: 16px 18px;
  overflow: hidden;
}

.notice-marquee p {
  white-space: nowrap;
  animation: scroll 14s linear infinite;
  color: var(--apple-text-secondary);
}

@keyframes scroll {
  from {
    transform: translateX(100%);
  }
  to {
    transform: translateX(-100%);
  }
}

.notice-list {
  margin-top: 22px;
  display: grid;
  gap: 14px;
}

.notice-item {
  padding: 18px;
}

.notice-item h3 {
  font-size: 20px;
  line-height: 1.25;
}

.notice-meta {
  margin-top: 8px;
  color: var(--apple-text-secondary);
  font-size: 13px;
}

.notice-content {
  margin-top: 10px;
  line-height: 1.72;
}
</style>
