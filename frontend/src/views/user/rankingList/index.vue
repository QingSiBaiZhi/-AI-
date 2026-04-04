<template>
  <div class="apple-page ranking-page">
    <header>
      <h1 class="apple-page-title">热门景点</h1>
      <p class="apple-page-subtitle">
        基于景点浏览量的热度分析，帮助你快速把握旅行趋势。
      </p>
    </header>

    <section class="chart-shell apple-card">
      <div ref="chartRef" class="chart-container"></div>
    </section>

    <section class="table-shell apple-card">
      <el-table :data="rankList" stripe border>
        <el-table-column type="index" label="序号" width="70" />
        <el-table-column prop="spotName" label="景点名称" min-width="170" />
        <el-table-column prop="spotLocation" label="景点位置" min-width="220" />
        <el-table-column prop="viewNum" label="浏览量" width="110" />
        <el-table-column prop="favourNum" label="收藏量" width="120" />
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, ref } from "vue";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import { getTop10SpotsByViewsUsingGet } from "@/api/spotController";

const rankList = ref<any[]>([]);
const chartRef = ref<HTMLElement | null>(null);
let chart: echarts.ECharts | null = null;

const renderChart = (data: any[]) => {
  if (!chartRef.value) return;
  if (!chart) {
    chart = echarts.init(chartRef.value);
  }

  const pieData = data.map((item) => ({
    name:
      item.spotName?.length > 12
        ? `${item.spotName.slice(0, 12)}...`
        : item.spotName || "未知",
    value: item.viewNum || 0
  }));

  chart.setOption({
    title: {
      text: "浏览量分布",
      left: "center",
      textStyle: {
        color: "#1d1d1f"
      }
    },
    tooltip: {
      trigger: "item",
      formatter: "{b}: {c} ({d}%)"
    },
    legend: {
      orient: "vertical",
      left: "left"
    },
    series: [
      {
        type: "pie",
        radius: ["34%", "62%"],
        center: ["56%", "54%"],
        data: pieData,
        padAngle: 1,
        itemStyle: {
          borderRadius: 4
        }
      }
    ]
  });
};

const fetchRankList = async () => {
  try {
    const res = await getTop10SpotsByViewsUsingGet();
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取热门景点数据失败");
      return;
    }
    rankList.value = res.data || [];
    await nextTick();
    renderChart(rankList.value);
  } catch {
    ElMessage.error("获取热门景点数据失败");
  }
};

const handleResize = () => {
  chart?.resize();
};

onMounted(() => {
  fetchRankList();
  window.addEventListener("resize", handleResize);
});

onUnmounted(() => {
  window.removeEventListener("resize", handleResize);
  chart?.dispose();
});
</script>

<style scoped lang="scss">
.ranking-page {
  padding-top: 28px;
}

.chart-shell {
  margin-top: 22px;
  padding: 16px;
}

.chart-container {
  width: 100%;
  height: 420px;
}

.table-shell {
  margin-top: 18px;
  padding: 10px;
}
</style>
