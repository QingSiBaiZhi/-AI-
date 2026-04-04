<template>
  <div class="spot-import-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span>景点数据导入</span>
          <el-tag type="warning">仅管理员可用</el-tag>
        </div>
      </template>

      <el-form :model="form" label-width="90px" @submit.prevent>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="城市">
              <el-input v-model.trim="form.city" placeholder="例如：海口" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="关键词">
              <el-input
                v-model.trim="form.keyword"
                placeholder="例如：景点 / 公园 / 博物馆"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="数量">
              <el-input-number
                v-model="form.maxCount"
                :min="1"
                :max="500"
                :step="10"
                :controls-position="'right'"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="actions">
          <el-button type="primary" :loading="searchLoading" @click="handleSearch">
            先搜索预览
          </el-button>
          <el-button type="success" :loading="importLoading" @click="handleImport">
            按条件导入
          </el-button>
          <el-button
            type="danger"
            :loading="importLoading500"
            @click="handleQuickImport500"
          >
            一键导入 500 条测试数据
          </el-button>
        </div>
      </el-form>
    </el-card>

    <el-alert
      v-if="importResult"
      class="result-alert"
      type="success"
      :closable="false"
      show-icon
    >
      <template #title>
        导入完成：{{ importResult.importedCount }} 条
      </template>
      <div class="result-detail">
        <p>城市：{{ importResult.city }}</p>
        <p v-if="importResult.keyword">关键词：{{ importResult.keyword }}</p>
        <p>请求数量：{{ importResult.maxCount }}</p>
      </div>
    </el-alert>

    <el-card v-if="searchResults.length > 0" class="preview-card" shadow="never">
      <template #header>
        <div class="header-row">
          <span>搜索预览（{{ searchResults.length }} 条）</span>
        </div>
      </template>
      <el-table :data="searchResults" border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="spotName" label="景点名称" min-width="180" />
        <el-table-column
          prop="spotLocation"
          label="位置"
          min-width="220"
          show-overflow-tooltip
        />
        <el-table-column prop="rating" label="评分" width="90" />
        <el-table-column prop="phone" label="电话" min-width="140" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import {
  importSpotsByKeywordUsingPost,
  importSpotsUsingPost,
  searchSpotsUsingGet
} from "@/api/spotController";

type ImportResult = {
  importedCount: number;
  city: string;
  keyword?: string;
  maxCount: number;
};

type SpotPreview = {
  spotName?: string;
  spotLocation?: string;
  rating?: string | number;
  phone?: string;
  [key: string]: any;
};

const form = reactive({
  city: "海口",
  keyword: "景点",
  maxCount: 100
});

const searchLoading = ref(false);
const importLoading = ref(false);
const importLoading500 = ref(false);
const searchResults = ref<SpotPreview[]>([]);
const importResult = ref<ImportResult | null>(null);

const isSuccess = (code?: number) => code === 200 || code === 0;

const validateCity = () => {
  if (!form.city.trim()) {
    ElMessage.warning("请输入城市名称");
    return false;
  }
  return true;
};

const handleSearch = async () => {
  if (!validateCity()) {
    return;
  }
  searchLoading.value = true;
  try {
    const response = await searchSpotsUsingGet({
      city: form.city.trim(),
      keyword: form.keyword.trim(),
      maxCount: form.maxCount
    } as any);
    if (isSuccess(response?.code)) {
      searchResults.value = response?.data ?? [];
      ElMessage.success(`已获取 ${searchResults.value.length} 条预览数据`);
      return;
    }
    ElMessage.error(response?.message || "搜索失败");
  } catch (error: any) {
    ElMessage.error(error?.message || "搜索失败");
  } finally {
    searchLoading.value = false;
  }
};

const doImport = async (targetCount: number) => {
  if (!validateCity()) {
    return;
  }

  const requestBody: Record<string, any> = {
    city: form.city.trim(),
    maxCount: targetCount
  };
  const keyword = form.keyword.trim();
  if (keyword) {
    requestBody.keyword = keyword;
  }

  const response = keyword
    ? await importSpotsByKeywordUsingPost(requestBody as any)
    : await importSpotsUsingPost(requestBody as any);

  if (!isSuccess(response?.code) || !response?.data) {
    ElMessage.error(response?.message || "导入失败");
    return;
  }

  const result = response.data as ImportResult;
  importResult.value = {
    importedCount: Number(result.importedCount || 0),
    city: String(result.city || form.city.trim()),
    keyword: result.keyword || keyword,
    maxCount: Number(result.maxCount || targetCount)
  };
  ElMessage.success(`导入成功：${importResult.value.importedCount} 条`);
  await handleSearch();
};

const handleImport = async () => {
  importLoading.value = true;
  try {
    await doImport(form.maxCount);
  } catch (error: any) {
    ElMessage.error(error?.message || "导入失败");
  } finally {
    importLoading.value = false;
  }
};

const handleQuickImport500 = async () => {
  importLoading500.value = true;
  try {
    await doImport(500);
  } catch (error: any) {
    ElMessage.error(error?.message || "导入失败");
  } finally {
    importLoading500.value = false;
  }
};
</script>

<style scoped lang="scss">
.spot-import-page {
  padding: 20px;
}

.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.result-alert {
  margin-top: 16px;
}

.result-detail {
  margin-top: 8px;

  p {
    margin: 0 0 4px;
  }
}

.preview-card {
  margin-top: 16px;
}
</style>
