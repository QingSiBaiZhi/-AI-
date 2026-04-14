<template>
  <div class="apple-page spot-page">
    <header class="spot-header">
      <h1 class="apple-page-title">景点</h1>
      <p class="apple-page-subtitle">
        搜索目的地、对比热度，快速找到适合下一次出行的景点。
      </p>
    </header>

    <section class="search-panel apple-card">
      <el-input
        v-model="searchText"
        placeholder="请输入景点名称或地点"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </section>

    <section v-loading="loading" class="spot-grid">
      <article
        v-for="spot in spotList"
        :key="spot.id"
        class="spot-card"
        @click="goDetail(spot.id)"
      >
        <div class="spot-cover">
                <img :src="spot.spotAvatar || fallbackCover" :alt="spot.spotName" />
                <div class="spot-stats">
            <span>浏览 {{ formatNumber(spot.viewNum || 0) }}</span>
            <span>收藏 {{ formatNumber(spot.favourNum || 0) }}</span>
                </div>
              </div>
        <div class="spot-body">
          <h3>{{ spot.spotName }}</h3>
          <p class="spot-location">{{ spot.spotLocation || "未知地点" }}</p>
          <p class="spot-desc multiline-text">
            {{ spot.spotDescription || "暂无景点介绍" }}
          </p>
          <div v-if="spot.spotTags" class="spot-tags">
            <el-tag
              v-for="(tag, idx) in parseTags(spot.spotTags).slice(0, 3)"
              :key="`${spot.id}-${idx}`"
              effect="plain"
            >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </article>
      </section>

    <el-empty v-if="!loading && spotList.length === 0" description="暂无景点数据" />

    <footer class="pager">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[12, 24, 36, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { listSpotVoByPageUsingPost } from "@/api/spotController";

const router = useRouter();
const fallbackCover = "https://pic.yupi.icu/5563/202502241324131.png";

const spotList = ref<any[]>([]);
const loading = ref(false);
const searchText = ref("");
const pagination = ref({
  current: 1,
  pageSize: 12,
  total: 0
});

const parseTags = (tagsStr: string) => {
  if (!tagsStr) return [];
  try {
    return JSON.parse(tagsStr);
  } catch {
    return tagsStr
      .split(/[;,]/)
      .map((tag: string) => tag.trim())
      .filter(Boolean);
  }
};

const formatNumber = (num: number) => {
  if (num >= 10000) return `${(num / 10000).toFixed(1)}w`;
  return `${num}`;
};

const loadSpotList = async () => {
  loading.value = true;
  try {
    const res = await listSpotVoByPageUsingPost({
      current: pagination.value.current,
      pageSize: pagination.value.pageSize,
      searchText: searchText.value || undefined
    });

    if (res.code !== 200) {
      ElMessage.error(res.message || "加载景点列表失败");
      return;
    }

    spotList.value = res.data.records || [];
    pagination.value.total = Number(res.data.total) || 0;
  } catch (error: any) {
    ElMessage.error(
      error?.response?.data?.message || "加载景点列表失败"
    );
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pagination.value.current = 1;
  loadSpotList();
};

const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size;
  pagination.value.current = 1;
  loadSpotList();
};

const handleCurrentChange = (page: number) => {
  pagination.value.current = page;
  loadSpotList();
};

const goDetail = (id: number) => {
  router.push(`/user/spot/detail/${id}`);
};

onMounted(() => {
  loadSpotList();
});
</script>

<style scoped lang="scss">
.spot-page {
  padding-top: 28px;
}

.search-panel {
  margin-top: 24px;
  padding: 16px;
}

.spot-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.spot-card {
  border: 1px solid var(--apple-border);
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  box-shadow: var(--apple-shadow-sm);
  cursor: pointer;
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.spot-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--apple-shadow-md);
}

.spot-cover {
  position: relative;
  aspect-ratio: 16 / 10;
}

.spot-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.spot-stats {
  position: absolute;
  right: 10px;
  bottom: 10px;
  display: inline-flex;
  gap: 8px;
}

.spot-stats span {
  padding: 4px 8px;
  border-radius: 999px;
  background: rgba(17, 17, 17, 0.72);
  color: #fff;
  font-size: 12px;
}

.spot-body {
  padding: 16px;
}

.spot-body h3 {
  font-size: 20px;
  line-height: 1.25;
}

.spot-location {
  margin-top: 8px;
  color: var(--apple-text-secondary);
  font-size: 14px;
}

.spot-desc {
  margin-top: 10px;
  color: var(--apple-text-secondary);
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.spot-tags {
  margin-top: 12px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.pager {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

@media (max-width: 1080px) {
  .spot-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .spot-grid {
    grid-template-columns: 1fr;
  }
}
</style>
