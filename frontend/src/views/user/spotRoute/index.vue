<template>
  <div class="apple-page route-page">
    <header class="route-header">
      <h1 class="apple-page-title">景点路线</h1>
      <p class="apple-page-subtitle">
        对比现有路线方案，结合 AI 建议快速完成个性化行程规划。
      </p>
      <div class="route-actions">
        <el-button type="primary" @click="goAiTalk">前往 AI 对话</el-button>
      </div>
    </header>

    <section v-loading="loading" class="route-grid">
      <article v-for="item in routeList" :key="item.id" class="route-card">
        <div class="route-card__cover">
          <img :src="item.spotRouteAvatar || fallbackCover" :alt="item.spotRouteDescription" />
        </div>
        <div class="route-card__body">
          <h3>{{ item.spotRouteDescription || "景点路线" }}</h3>
          <p>创建时间：{{ item.createTime || "-" }}</p>
          <p>管理员编号：{{ item.adminId || "-" }}</p>
          <el-button text type="primary" @click="goRouteDetail(item.id)">
            查看路线详情
          </el-button>
        </div>
      </article>
    </section>

    <el-empty
      v-if="!loading && routeList.length === 0"
      description="暂无路线数据"
    />

    <footer class="pager">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        layout="prev, pager, next, jumper"
        :total="total"
        @current-change="handlePageChange"
      />
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { listSpotRouteVoByPageUsingPost } from "@/api/spotRouteController";

const router = useRouter();
const fallbackCover = "https://pic.yupi.icu/5563/202502241320811.jpg";

const currentPage = ref(1);
const pageSize = ref(12);
const total = ref(0);
const routeList = ref<any[]>([]);
const loading = ref(false);

const fetchRouteList = async () => {
  loading.value = true;
  try {
    const response = await listSpotRouteVoByPageUsingPost({
      current: currentPage.value,
      pageSize: pageSize.value
    });

    if (response.code !== 200) {
      ElMessage.error(response.message || "获取路线列表失败");
      return;
    }

    routeList.value = response.data.records || [];
    total.value = Number(response.data.total) || 0;
  } catch {
    ElMessage.error("获取路线列表失败");
  } finally {
    loading.value = false;
  }
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchRouteList();
};

const goRouteDetail = (id: number) => {
  router.push(`/user/spot-route/detail/${id}`);
};

const goAiTalk = () => {
  router.push({ name: "AiTalk" });
};

onMounted(() => {
  fetchRouteList();
});
</script>

<style scoped lang="scss">
.route-page {
  padding-top: 28px;
}

.route-actions {
  margin-top: 18px;
}

.route-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.route-card {
  border: 1px solid var(--apple-border);
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  box-shadow: var(--apple-shadow-sm);
}

.route-card__cover {
  aspect-ratio: 16 / 9;
}

.route-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.route-card__body {
  padding: 16px;
}

.route-card__body h3 {
  font-size: 19px;
  line-height: 1.3;
}

.route-card__body p {
  margin-top: 6px;
  color: var(--apple-text-secondary);
  font-size: 14px;
}

.route-card__body :deep(.el-button) {
  margin-top: 8px;
  padding-left: 0;
}

.pager {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

@media (max-width: 1080px) {
  .route-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .route-grid {
    grid-template-columns: 1fr;
  }
}
</style>
