<template>
  <div class="apple-page route-detail-page">
    <section class="route-hero apple-card">
      <img :src="route.spotRouteAvatar || fallbackCover" alt="路线封面" />
      <div class="route-hero__copy">
        <p class="kicker">路线详情</p>
        <h1>{{ route.spotRouteName || "未命名路线" }}</h1>
        <p class="desc multiline-text">
          {{ route.spotRouteDescription || "暂无路线描述" }}
        </p>
        <p>创建时间：{{ route.createTime || "-" }}</p>
        <p>发布者编号：{{ route.adminId || "-" }}</p>
      </div>
    </section>

    <section class="apple-card route-spots">
      <h2>景点列表</h2>
      <div v-if="route.spotNameList.length" class="spot-tag-list">
        <el-tag
          v-for="(spotName, index) in route.spotNameList"
          :key="`${index}-${spotName}`"
          effect="plain"
        >
          {{ spotName }}
        </el-tag>
      </div>
      <p v-else class="spot-path">暂无景点名称数据</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { getSpotRouteVoByIdUsingGet } from "@/api/spotRouteController";

const routeInfo = useRoute();
const fallbackCover = "https://pic.yupi.icu/5563/202502241320811.jpg";

const getRouteId = (): string => {
  const rawId = routeInfo.params.id;
  if (Array.isArray(rawId)) {
    return String(rawId[0] || "").trim();
  }
  return String(rawId || "").trim();
};

const route = ref({
  spotNameList: [] as string[],
  adminId: "",
  spotRouteAvatar: "",
  spotRouteName: "",
  spotRouteDescription: "",
  createTime: ""
});

const fetchRouteDetail = async () => {
  const routeId = getRouteId();
  if (!routeId || !/^\d+$/.test(routeId)) {
    ElMessage.error("路线参数错误");
    return;
  }
  try {
    const res = await getSpotRouteVoByIdUsingGet({ id: routeId } as any);
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取路线详情失败");
      return;
    }
    route.value = {
      ...route.value,
      ...(res.data || {})
    };
  } catch (error) {
    ElMessage.error("获取路线详情失败");
  }
};

onMounted(() => {
  fetchRouteDetail();
});
</script>

<style scoped lang="scss">
.route-detail-page {
  padding-top: 28px;
  display: grid;
  gap: 16px;
}

.route-hero {
  overflow: hidden;
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
}

.route-hero img {
  width: 100%;
  height: 100%;
  min-height: 260px;
  object-fit: cover;
}

.route-hero__copy {
  padding: 20px;
}

.kicker {
  color: var(--apple-accent);
  text-transform: uppercase;
  letter-spacing: 0.14em;
  font-size: 12px;
}

.route-hero__copy h1 {
  margin-top: 10px;
  font-size: clamp(28px, 4vw, 44px);
  line-height: 1.1;
}

.route-hero__copy .desc {
  margin-top: 12px;
  color: var(--apple-text-main);
  line-height: 1.6;
}

.route-hero__copy p {
  margin-top: 8px;
  color: var(--apple-text-secondary);
}

.route-spots {
  padding: 20px;
}

.route-spots h2 {
  font-size: 24px;
}

.spot-path {
  margin-top: 10px;
  color: var(--apple-text-secondary);
}

.spot-tag-list {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

@media (max-width: 860px) {
  .route-hero {
    grid-template-columns: 1fr;
  }
}
</style>
