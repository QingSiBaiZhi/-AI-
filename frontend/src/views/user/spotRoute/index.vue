<template>
  <div class="apple-page route-page">
    <header class="route-header">
      <h1 class="apple-page-title">景点路线</h1>
      <p class="apple-page-subtitle">
        浏览用户分享路线，也可以创建并分享你的专属路线。
      </p>
      <div class="route-actions">
        <el-button type="primary" plain @click="openShareDialog">
          分享路线
        </el-button>
        <el-button type="primary" @click="goAiTalk">前往 AI 对话</el-button>
      </div>
    </header>

    <el-dialog
      v-model="shareDialogVisible"
      title="分享我的路线"
      width="640px"
      class="share-dialog"
      @closed="handleShareDialogClosed"
    >
      <el-form
        ref="shareFormRef"
        :model="shareForm"
        :rules="shareFormRules"
        label-width="100px"
      >
        <el-form-item label="路线名字" prop="spotRouteName">
          <el-input
            v-model="shareForm.spotRouteName"
            maxlength="128"
            show-word-limit
            placeholder="例如：杭州西湖一日路线"
          />
        </el-form-item>
        <el-form-item label="路线描述" prop="spotRouteDescription">
          <el-input
            v-model="shareForm.spotRouteDescription"
            type="textarea"
            :rows="3"
            maxlength="400"
            show-word-limit
            placeholder="填写行程亮点、适合人群、游玩建议等"
          />
        </el-form-item>
        <el-form-item label="封面链接" prop="spotRouteAvatar">
          <el-input
            v-model="shareForm.spotRouteAvatar"
            placeholder="请输入 HTTP / HTTPS 图片链接"
          />
        </el-form-item>
        <el-form-item label="景点多选" prop="spotIdList">
          <el-select
            v-model="shareForm.spotIdList"
            multiple
            filterable
            clearable
            remote
            reserve-keyword
            :remote-method="handleSpotSearch"
            :loading="spotLoading"
            placeholder="输入景点名称后选择"
          >
            <el-option
              v-for="spot in spotOptions"
              :key="spot.id"
              :label="spot.spotName || `景点 ${spot.id}`"
              :value="String(spot.id)"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shareDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submitShareLoading"
          @click="submitShareRoute"
        >
          发布路线
        </el-button>
      </template>
    </el-dialog>

    <section v-loading="loading" class="route-grid">
      <article
        v-for="item in routeList"
        :key="item.id"
        class="route-card route-card--clickable"
        @click="goRouteDetail(item.id)"
      >
        <div class="route-card__cover">
          <img
            :src="item.spotRouteAvatar || fallbackCover"
            :alt="item.spotRouteName || '路线封面'"
          />
        </div>
        <div class="route-card__body">
          <h3>{{ item.spotRouteName || "未命名路线" }}</h3>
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
import { onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { listSpotVoByPageUsingPost } from "@/api/spotController";
import {
  addSharedSpotRouteUsingPost,
  listSpotRouteVoByPageUsingPost
} from "@/api/spotRouteController";

const router = useRouter();
const fallbackCover = "https://pic.yupi.icu/5563/202502241320811.jpg";

const currentPage = ref(1);
const pageSize = ref(12);
const total = ref(0);
const routeList = ref<any[]>([]);
const loading = ref(false);

const shareDialogVisible = ref(false);
const submitShareLoading = ref(false);
const spotLoading = ref(false);
const shareFormRef = ref<FormInstance>();
const spotOptions = ref<any[]>([]);

const createInitialShareForm = () => ({
  spotRouteName: "",
  spotRouteDescription: "",
  spotRouteAvatar: "",
  spotIdList: [] as string[]
});

const shareForm = reactive(createInitialShareForm());

const shareFormRules: FormRules = {
  spotRouteName: [{ required: true, message: "请输入路线名字", trigger: "blur" }],
  spotRouteDescription: [
    { required: true, message: "请输入路线描述", trigger: "blur" }
  ],
  spotRouteAvatar: [
    { required: true, message: "请输入封面链接", trigger: "blur" },
    {
      validator: (_rule, value) => {
        const url = String(value || "").trim();
        if (!url) {
          return Promise.reject(new Error("请输入封面链接"));
        }
        if (!/^https?:\/\/.+/i.test(url)) {
          return Promise.reject(
            new Error("封面链接需以 http:// 或 https:// 开头")
          );
        }
        return Promise.resolve();
      },
      trigger: "blur"
    }
  ],
  spotIdList: [
    {
      type: "array",
      required: true,
      min: 1,
      message: "请至少选择一个景点",
      trigger: "change"
    }
  ]
};

const fetchRouteList = async () => {
  loading.value = true;
  try {
    const response = await listSpotRouteVoByPageUsingPost({
      current: currentPage.value,
      pageSize: pageSize.value,
      sortField: "createTime",
      sortOrder: "descend"
    });
    if (response.code !== 200) {
      ElMessage.error(response.message || "获取路线列表失败");
      return;
    }
    routeList.value = response.data?.records || [];
    total.value = Number(response.data?.total) || 0;
  } catch (error) {
    ElMessage.error("获取路线列表失败");
  } finally {
    loading.value = false;
  }
};

const fetchSpotOptions = async (keyword = "") => {
  spotLoading.value = true;
  try {
    const response = await listSpotVoByPageUsingPost({
      current: 1,
      pageSize: 50,
      spotName: keyword || undefined,
      sortField: "createTime",
      sortOrder: "descend"
    });
    if (response.code !== 200) {
      ElMessage.error(response.message || "获取景点列表失败");
      return;
    }
    spotOptions.value = response.data?.records || [];
  } catch (error) {
    ElMessage.error("获取景点列表失败");
  } finally {
    spotLoading.value = false;
  }
};

const handleSpotSearch = (keyword: string) => {
  fetchSpotOptions(keyword.trim());
};

const openShareDialog = async () => {
  shareDialogVisible.value = true;
  if (spotOptions.value.length === 0) {
    await fetchSpotOptions();
  }
};

const resetShareForm = () => {
  Object.assign(shareForm, createInitialShareForm());
  shareFormRef.value?.clearValidate();
};

const handleShareDialogClosed = () => {
  resetShareForm();
};

const submitShareRoute = async () => {
  if (!shareFormRef.value) {
    return;
  }
  try {
    await shareFormRef.value.validate();
  } catch (error) {
    return;
  }

  submitShareLoading.value = true;
  try {
    const response = await addSharedSpotRouteUsingPost({
      spotRouteName: shareForm.spotRouteName.trim(),
      spotRouteDescription: shareForm.spotRouteDescription.trim(),
      spotRouteAvatar: shareForm.spotRouteAvatar.trim(),
      spotIdList: shareForm.spotIdList.map((id) => String(id))
    });
    if (response.code !== 200) {
      ElMessage.error(response.message || "发布路线失败");
      return;
    }
    ElMessage.success("路线发布成功");
    shareDialogVisible.value = false;
    currentPage.value = 1;
    await fetchRouteList();
  } catch (error) {
    ElMessage.error("发布路线失败");
  } finally {
    submitShareLoading.value = false;
  }
};

const handlePageChange = (page: number) => {
  currentPage.value = page;
  fetchRouteList();
};

const goRouteDetail = (id?: number) => {
  if (!id) {
    return;
  }
  router.push({ name: "spotRouteDetail", params: { id } });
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
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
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

.route-card--clickable {
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.route-card--clickable:hover {
  transform: translateY(-4px);
  box-shadow: var(--apple-shadow-md);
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
  padding: 14px 16px 16px;
}

.route-card__body h3 {
  font-size: 19px;
  line-height: 1.3;
  font-weight: 700;
  margin: 0;
}

.share-dialog :deep(.el-select) {
  width: 100%;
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
