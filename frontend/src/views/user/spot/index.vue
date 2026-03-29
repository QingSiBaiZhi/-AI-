<template>
  <div class="spot-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">🏞️</span>
        探索美丽风景
      </h1>
      <p class="page-subtitle">发现世界各地的精彩景点</p>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-section">
      <el-input
        v-model="searchText"
        placeholder="搜索景点名称或地点..."
        clearable
        @keyup.enter="handleSearch"
        class="search-input"
      >
        <template #prefix>
          <span class="search-icon">🔍</span>
        </template>
        <template #append>
          <el-button @click="handleSearch" class="search-btn">
            <span>搜索</span>
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 景点列表 - 网格布局 -->
    <div class="spot-grid" v-loading="loading">
      <div
        v-for="(spot, index) in spotList"
        :key="spot.id || index"
        class="spot-card"
        :style="{ animationDelay: `${index * 0.05}s` }"
      >
        <div class="spot-card-image">
          <img
            :src="
              spot.spotAvatar ||
              'https://via.placeholder.com/400x250?text=暂无图片'
            "
            :alt="spot.spotName"
            class="spot-image"
            @error="
              (e) =>
                (e.target.src =
                  'https://via.placeholder.com/400x250?text=图片加载失败')
            "
          />
          <div class="spot-overlay">
            <div class="spot-stats">
              <span class="stat-item">
                <span class="stat-icon">👁️</span>
                {{ formatNumber(spot.viewNum || 0) }}
              </span>
              <span class="stat-item">
                <span class="stat-icon">❤️</span>
                {{ formatNumber(spot.favourNum || 0) }}
              </span>
            </div>
          </div>
        </div>

        <div class="spot-card-content">
          <h3 class="spot-name" :title="spot.spotName">
            {{ spot.spotName }}
          </h3>
          <p class="spot-location">
            <span class="location-icon">📍</span>
            {{ spot.spotLocation || "未知地点" }}
          </p>
          <p class="spot-description" :title="spot.spotDescription">
            {{ spot.spotDescription || "暂无介绍" }}
          </p>

          <!-- 标签 -->
          <div class="spot-tags" v-if="spot.spotTags">
            <el-tag
              v-for="(tag, idx) in parseTags(spot.spotTags).slice(0, 3)"
              :key="idx"
              size="small"
              class="spot-tag"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty
      v-if="!loading && spotList.length === 0"
      description="暂无景点数据"
      class="empty-state"
    />

    <!-- 分页器 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[18, 36, 54, 72]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="custom-pagination"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { listSpotVoByPageUsingPost } from "@/api/spotController";
import { ElMessage } from "element-plus";

// 景点列表数据
const spotList = ref<any[]>([]);
const loading = ref(false);
const searchText = ref("");

// 分页配置
const pagination = ref({
  current: 1,
  pageSize: 18,
  total: 0
});

// 解析 tags 字段的辅助函数
const parseTags = (tagsStr: string) => {
  if (!tagsStr) return [];
  try {
    return JSON.parse(tagsStr);
  } catch {
    return tagsStr
      .split(/[;,]/)
      .map((t: string) => t.trim())
      .filter((t: string) => t);
  }
};

// 格式化数字 (超过 1 万显示为 w)
const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + "w";
  }
  return num.toString();
};

// 加载景点列表
const loadSpotList = async () => {
  loading.value = true;
  try {
    const res = await listSpotVoByPageUsingPost({
      current: pagination.value.current,
      pageSize: pagination.value.pageSize,
      searchText: searchText.value || undefined
    });
    if (res.code === 200) {
      spotList.value = res.data.records;
      pagination.value.total = Number(res.data.total) ?? 0;
    } else {
      ElMessage.error("获取景点列表失败");
    }
  } catch (error: any) {
    console.error("加载景点列表失败:", error);
    ElMessage.error("获取景点列表失败");
  } finally {
    loading.value = false;
  }
};

// 搜索
const handleSearch = () => {
  pagination.value.current = 1;
  loadSpotList();
};

// 处理每页数量变化
const handleSizeChange = (size: number) => {
  pagination.value.pageSize = size;
  pagination.value.current = 1;
  loadSpotList();
};

// 处理页码变化
const handleCurrentChange = (page: number) => {
  pagination.value.current = page;
  loadSpotList();
};

// 初始化加载数据
onMounted(() => {
  loadSpotList();
});
</script>

<style scoped lang="scss">
.spot-page {
  min-height: 100vh;
  background: #f5f6f7; // 洛谷经典灰色背景
  padding: 20px 40px 60px;

  @media (max-width: 1200px) {
    padding: 20px 30px 40px;
  }
}

// 页面标题 - 洛谷风格
.page-header {
  text-align: left;
  margin-bottom: 30px;

  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: #333;
    margin: 0 0 8px 0;
    display: flex;
    align-items: center;
    gap: 12px;

    .title-icon {
      font-size: 32px;
    }
  }

  .page-subtitle {
    font-size: 14px;
    color: #999;
    margin: 0;
  }
}

// 搜索区域 - 洛谷风格
.search-section {
  max-width: 800px;
  margin: 0 auto 30px;

  .search-input {
    :deep(.el-input__wrapper) {
      border-radius: 4px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      padding: 8px 16px;
      background: white;
      border: 1px solid #e8e8e8;
      transition: all 0.2s ease;

      &:hover {
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
      }

      &.is-focus {
        border-color: #3498db;
        box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.2);
      }
    }

    :deep(.el-input__inner) {
      font-size: 14px;
      color: #333;

      &::placeholder {
        color: #ccc;
      }
    }

    // 搜索图标
    .search-icon {
      font-size: 16px;
      line-height: 1;
    }

    // 搜索按钮 - 洛谷蓝色
    :deep(.search-btn) {
      background: #3498db;
      border: none;
      border-radius: 0 4px 4px 0;
      padding: 10px 24px;
      font-weight: 500;
      font-size: 14px;
      color: white;
      box-shadow: none;
      transition: all 0.2s ease;

      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }

      &:hover {
        background: #2980b9;
      }

      &:active {
        transform: scale(0.98);
      }
    }

    // 清除按钮
    :deep(.el-input__clear) {
      background-color: #f5f5f5;
      color: #999;

      &:hover {
        background-color: #e0e0e0;
      }
    }
  }
}

// 景点网格布局 - 洛谷风格
.spot-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr); // 固定 3 列
  gap: 20px; // 减小间距
  max-width: 1400px;
  margin: 0 auto;

  @media (max-width: 1400px) {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  @media (max-width: 900px) {
    grid-template-columns: 1fr;
    gap: 15px;
  }
}

// 景点卡片 - 洛谷风格
.spot-card {
  background: white;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
  animation: slideUp 0.5s ease-out forwards;
  opacity: 0;
  border: 1px solid #e8e8e8;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    border-color: #d0d0d0;
  }

  .spot-card-image {
    position: relative;
    height: 200px;
    overflow: hidden;
    background: #f5f5f5;

    .spot-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s ease;
    }

    &:hover .spot-image {
      transform: scale(1.05);
    }

    .spot-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(
        to bottom,
        transparent 0%,
        rgba(0, 0, 0, 0.6) 100%
      );
      display: flex;
      align-items: flex-end;
      padding: 16px;
      opacity: 0;
      transition: opacity 0.2s ease;
    }

    &:hover .spot-overlay {
      opacity: 1;
    }

    .spot-stats {
      display: flex;
      gap: 16px;
      color: white;
      font-size: 13px;
      font-weight: 500;

      .stat-item {
        display: flex;
        align-items: center;
        gap: 4px;
        background: rgba(0, 0, 0, 0.5);
        padding: 4px 10px;
        border-radius: 3px;

        .stat-icon {
          font-size: 14px;
        }
      }
    }
  }

  .spot-card-content {
    padding: 16px;

    .spot-name {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin: 0 0 8px 0;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      line-height: 1.4;
    }

    .spot-location {
      font-size: 13px;
      color: #999;
      margin: 0 0 8px 0;
      display: flex;
      align-items: center;
      gap: 4px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .spot-description {
      font-size: 13px;
      color: #666;
      margin: 0 0 12px 0;
      line-height: 1.6;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .spot-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 6px;

      .spot-tag {
        background: #ebf5ff;
        border: 1px solid #b3d8ff;
        color: #3498db;
        font-weight: 500;
        font-size: 12px;
        padding: 3px 10px;
        border-radius: 3px;
      }
    }
  }
}

// 空状态
.empty-state {
  padding: 60px 0;

  :deep(.el-empty__description) {
    color: #999;
    font-size: 16px;
  }
}

// 分页器 - 洛谷风格
.pagination-container {
  margin-top: 30px;
  text-align: center;

  .custom-pagination {
    :deep(.el-pagination) {
      background: white;
      padding: 16px 24px;
      border-radius: 4px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      display: inline-block;
      border: 1px solid #e8e8e8;
    }

    :deep(.el-pager li) {
      background: white;
      color: #666;
      border: 1px solid #e8e8e8;
      border-radius: 3px;
      margin: 0 4px;
      min-width: 32px;
      height: 32px;
      line-height: 32px;
      transition: all 0.2s ease;

      &.active {
        background: #3498db;
        color: white;
        border-color: #3498db;
        font-weight: 600;
      }

      &:hover {
        background: #ebf5ff;
        border-color: #b3d8ff;
        color: #3498db;
      }

      &.more {
        border: none;
        background: transparent;
      }
    }

    :deep(.btn-prev),
    :deep(.btn-next) {
      background: white;
      border: 1px solid #e8e8e8;
      border-radius: 3px;
      color: #666;
      transition: all 0.2s ease;

      &:hover {
        background: #ebf5ff;
        border-color: #b3d8ff;
        color: #3498db;
      }
    }

    :deep(.el-select) {
      .el-input__wrapper {
        border-radius: 3px;
      }
    }
  }
}

// 简单上滑动画
@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
