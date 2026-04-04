<template>
  <div class="apple-page route-detail-page">
    <section class="route-hero apple-card">
      <img :src="route.spotRouteAvatar || fallbackCover" alt="路线封面" />
      <div class="route-hero__copy">
        <p class="kicker">路线详情</p>
        <h1>{{ route.spotRouteDescription || "景点路线" }}</h1>
        <p>创建时间：{{ route.createTime || "-" }}</p>
          <p>管理员编号：{{ route.adminId || "-" }}</p>
      </div>
    </section>

    <section class="apple-card route-spots">
      <h2>包含景点</h2>
      <p>{{ route.spotNameList.join(" · ") || "暂无景点名称数据" }}</p>
      <ul>
        <li v-for="(distance, index) in route.spotDistanceList" :key="index">
          第 {{ index + 1 }} 段：{{ distance.toFixed(2) }} 公里
        </li>
      </ul>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { getSpotRouteVoByIdUsingGet } from "@/api/spotRouteController";

const routeInfo = useRoute();
const routeId = routeInfo.params.id as string;
const fallbackCover = "https://pic.yupi.icu/5563/202502241320811.jpg";

const route = ref({
  spotNameList: [] as string[],
  spotDistanceList: [] as number[],
  adminId: 0,
  spotRouteAvatar: "",
  spotRouteDescription: "",
  createTime: ""
});

const fetchRouteDetail = async () => {
  try {
    const res = await getSpotRouteVoByIdUsingGet({ id: routeId });
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取路线详情失败");
      return;
    }
    route.value = res.data;
  } catch {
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

.route-spots p {
  margin-top: 10px;
  color: var(--apple-text-secondary);
}

.route-spots ul {
  margin-top: 12px;
  display: grid;
  gap: 6px;
}

@media (max-width: 860px) {
  .route-hero {
    grid-template-columns: 1fr;
  }
}
</style>
