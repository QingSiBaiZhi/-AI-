<template>
  <div class="spot-import-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>高德地图景区数据导入</span>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="城市名称">
              <el-input
                v-model="searchForm.city"
                placeholder="请输入城市名称，如：海口"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="请输入关键词，如：景点、公园"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最大数量">
              <el-input-number
                v-model="searchForm.maxCount"
                :min="1"
                :max="500"
                step-strictly
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button
            type="primary"
            @click="handleSearch"
            :loading="searchLoading"
          >
            搜索景点
          </el-button>
          <el-button
            type="success"
            @click="handleImport"
            :loading="importLoading"
          >
            批量导入
          </el-button>
          <el-button
            type="warning"
            @click="handleImportByKeyword"
            :loading="importLoading"
          >
            按关键词导入
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 搜索结果 -->
      <el-table
        v-if="searchResults.length > 0"
        :data="searchResults"
        border
        style="margin-top: 20px"
        max-height="500"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="spotName" label="景点名称" min-width="150" />
        <el-table-column
          prop="spotLocation"
          label="位置"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column prop="rating" label="评分" width="80" />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column label="坐标" width="180">
          <template #default="{ row }">
            <span v-if="row.longitude && row.latitude">
              {{ row.longitude }}, {{ row.latitude }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 导入统计 -->
      <el-alert
        v-if="importResult"
        :title="`成功导入 ${importResult.importedCount} 条数据`"
        type="success"
        :closable="false"
        style="margin-top: 20px"
        show-icon
      >
        <template #default>
          <div>
            <p>城市：{{ importResult.city }}</p>
            <p v-if="importResult.keyword">
              关键词：{{ importResult.keyword }}
            </p>
            <p>最大数量：{{ importResult.maxCount }}</p>
            <p>实际导入：{{ importResult.importedCount }} 条</p>
          </div>
        </template>
      </el-alert>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { ElMessage } from "element-plus";
import {
  searchSpotsUsingGet,
  importSpotsUsingPost,
  importSpotsByKeywordUsingPost
} from "@/api/spotController";

// 搜索表单
const searchForm = reactive({
  city: "海口",
  keyword: "景点",
  maxCount: 100
});

// 状态
const searchLoading = ref(false);
const importLoading = ref(false);
const searchResults = ref<any[]>([]);
const importResult = ref<any>(null);

/**
 * 搜索景点
 */
const handleSearch = async () => {
  if (!searchForm.city || !searchForm.city.trim()) {
    ElMessage.warning("请输入城市名称");
    return;
  }

  searchLoading.value = true;
  try {
    const response = await searchSpotsUsingGet({
      city: searchForm.city,
      keyword: searchForm.keyword
    });

    if (response.code === 0 && response.data) {
      searchResults.value = response.data;
      ElMessage.success(`找到 ${response.data.length} 个景点`);
    } else {
      ElMessage.error("搜索失败");
    }
  } catch (error: any) {
    ElMessage.error(error.message || "搜索失败");
  } finally {
    searchLoading.value = false;
  }
};

/**
 * 批量导入城市景点
 */
const handleImport = async () => {
  if (!searchForm.city || !searchForm.city.trim()) {
    ElMessage.warning("请输入城市名称");
    return;
  }

  importLoading.value = true;
  try {
    const response = await importSpotsUsingPost({
      city: searchForm.city,
      maxCount: searchForm.maxCount
    });

    if (response.code === 0 && response.data) {
      importResult.value = response.data;
      ElMessage.success(`成功导入 ${response.data.importedCount} 条数据`);

      // 刷新搜索结果
      handleSearch();
    } else {
      ElMessage.error("导入失败");
    }
  } catch (error: any) {
    ElMessage.error(error.message || "导入失败");
  } finally {
    importLoading.value = false;
  }
};

/**
 * 按关键词导入
 */
const handleImportByKeyword = async () => {
  if (!searchForm.city || !searchForm.city.trim()) {
    ElMessage.warning("请输入城市名称");
    return;
  }

  if (!searchForm.keyword || !searchForm.keyword.trim()) {
    ElMessage.warning("请输入关键词");
    return;
  }

  importLoading.value = true;
  try {
    const response = await importSpotsByKeywordUsingPost({
      city: searchForm.city,
      keyword: searchForm.keyword,
      maxCount: searchForm.maxCount
    });

    if (response.code === 0 && response.data) {
      importResult.value = response.data;
      ElMessage.success(
        `成功导入 ${response.data.importedCount} 条 [${searchForm.keyword}] 数据`
      );

      // 刷新搜索结果
      handleSearch();
    } else {
      ElMessage.error("导入失败");
    }
  } catch (error: any) {
    ElMessage.error(error.message || "导入失败");
  } finally {
    importLoading.value = false;
  }
};
</script>

<style scoped lang="scss">
.spot-import-container {
  padding: 20px;

  .box-card {
    margin-bottom: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 18px;
    font-weight: bold;
  }

  .el-form {
    margin-top: 20px;
  }
}
</style>
