<template>
  <div class="spot-route-admin">
    <el-card style="margin-bottom: 10px">
      <el-row :gutter="12">
        <el-col :span="6">
          <el-form-item label="路线名字">
            <el-input
              v-model="queryParams.spotRouteName"
              placeholder="请输入路线名字"
              clearable
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="路线描述">
            <el-input
              v-model="queryParams.spotRouteDescription"
              placeholder="请输入路线描述"
              clearable
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="发布者编号">
            <el-input
              v-model="queryParams.adminId"
              placeholder="请输入发布者编号"
              clearable
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item>
            <el-button @click="resetQuery">重置</el-button>
            <el-button type="primary" @click="getSpotRouteList">查询</el-button>
            <el-button type="primary" :icon="Promotion" @click="showAddDialog">
              创建路线
            </el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-card>

    <el-card>
      <el-table :data="spotRouteList" :loading="loading" style="width: 100%">
        <el-table-column prop="id" label="路线编号" width="150" />
        <el-table-column prop="spotRouteName" label="路线名字" min-width="180" />
        <el-table-column prop="spotRouteDescription" label="路线描述" min-width="240">
          <template #default="{ row }">
            <el-tooltip
              :content="row.spotRouteDescription || '-'"
              placement="top"
              popper-class="multiline-table-tooltip"
            >
              <div class="multiline-table-cell">{{ row.spotRouteDescription || "-" }}</div>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="spotIdList" label="景点列表" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag
              v-for="spotId in row.spotIdList || []"
              :key="spotId"
              style="margin-right: 6px; margin-bottom: 4px"
            >
              {{ spotId }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="spotRouteAvatar" label="封面" width="100">
          <template #default="{ row }">
            <img :src="row.spotRouteAvatar" alt="cover" class="route-avatar" />
          </template>
        </el-table-column>
        <el-table-column prop="adminId" label="发布者" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="updateTime" label="更新时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" @click="showEditDialog(row.id)">编辑</el-button>
            <el-popconfirm
              title="确认删除该路线吗？"
              @confirm="deleteSpotRoute(row)"
            >
              <template #reference>
                <el-button type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 20px"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[5, 10, 20]"
        :current-page="paginationConfig.current"
        :total="paginationConfig.total"
        :page-size="paginationConfig.pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog
      v-model="editDialogVisible"
      title="编辑路线"
      width="60%"
      @close="resetEditField"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="路线名字" prop="spotRouteName">
          <el-input v-model="editForm.spotRouteName" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item label="路线描述" prop="spotRouteDescription">
          <el-input
            v-model="editForm.spotRouteDescription"
            type="textarea"
            :rows="3"
            maxlength="400"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="封面链接" prop="spotRouteAvatar">
          <el-input v-model="editForm.spotRouteAvatar" />
        </el-form-item>
        <el-form-item label="景点多选" prop="spotIdList">
          <el-select
            v-model="editForm.spotIdList"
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
        <el-button @click="resetEditField">取消</el-button>
        <el-button type="primary" @click="editSpotRoute">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="addDialogVisible"
      title="创建路线"
      width="60%"
      @close="resetAddField"
    >
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="路线名字" prop="spotRouteName">
          <el-input v-model="addForm.spotRouteName" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item label="路线描述" prop="spotRouteDescription">
          <el-input
            v-model="addForm.spotRouteDescription"
            type="textarea"
            :rows="3"
            maxlength="400"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="封面链接" prop="spotRouteAvatar">
          <el-input v-model="addForm.spotRouteAvatar" />
        </el-form-item>
        <el-form-item label="景点多选" prop="spotIdList">
          <el-select
            v-model="addForm.spotIdList"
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
        <el-button @click="resetAddField">取消</el-button>
        <el-button type="primary" @click="addSpotRoute">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { Promotion } from "@element-plus/icons-vue";
import { listSpotVoByPageUsingPost } from "@/api/spotController";
import {
  addSpotRouteUsingPost,
  deleteSpotRouteUsingPost,
  getSpotRouteVoByIdUsingGet,
  listSpotRouteVoByPageUsingPost,
  updateSpotRouteUsingPost
} from "@/api/spotRouteController";

const queryParams = ref({
  spotRouteName: "",
  spotRouteDescription: "",
  adminId: ""
});

const spotRouteList = ref<any[]>([]);
const loading = ref(false);
const spotOptions = ref<any[]>([]);
const spotLoading = ref(false);

const paginationConfig = ref({
  pageSize: 10,
  total: 0,
  current: 1
});

const createEmptyForm = () => ({
  id: 0,
  spotRouteName: "",
  spotRouteDescription: "",
  spotRouteAvatar: "",
  spotIdList: [] as string[]
});

const editDialogVisible = ref(false);
const addDialogVisible = ref(false);
const editFormRef = ref<FormInstance>();
const addFormRef = ref<FormInstance>();
const editForm = ref(createEmptyForm());
const addForm = ref(createEmptyForm());

const formRules: FormRules = {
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

const fetchSpotOptions = async (keyword = "") => {
  spotLoading.value = true;
  try {
    const res = await listSpotVoByPageUsingPost({
      current: 1,
      pageSize: 50,
      spotName: keyword || undefined,
      sortField: "createTime",
      sortOrder: "descend"
    });
    if (res.code !== 200) {
      ElMessage.error(res.message || "获取景点列表失败");
      return;
    }
    spotOptions.value = res.data?.records || [];
  } catch (error) {
    ElMessage.error("获取景点列表失败");
  } finally {
    spotLoading.value = false;
  }
};

const handleSpotSearch = (keyword: string) => {
  fetchSpotOptions(keyword.trim());
};

const mergeSelectedSpotOptions = (spotIdList: string[] = [], spotNameList: string[] = []) => {
  spotIdList.forEach((spotId, index) => {
    if (spotOptions.value.some((item) => String(item.id) === String(spotId))) {
      return;
    }
    spotOptions.value.push({
      id: String(spotId),
      spotName: spotNameList[index] || `景点 ${spotId}`
    });
  });
};

const getSpotRouteList = async () => {
  loading.value = true;
  try {
    const res = await listSpotRouteVoByPageUsingPost({
      ...queryParams.value,
      current: paginationConfig.value.current,
      pageSize: paginationConfig.value.pageSize,
      sortField: "createTime",
      sortOrder: "descend"
    });
    if (res.code === 200) {
      spotRouteList.value = res.data?.records || [];
      paginationConfig.value.total = Number(res.data?.total) || 0;
    } else {
      ElMessage.error(res.message || "获取景点路线列表失败");
    }
  } catch (error) {
    ElMessage.error("获取景点路线列表失败");
  } finally {
    loading.value = false;
  }
};

const resetQuery = () => {
  queryParams.value = {
    spotRouteName: "",
    spotRouteDescription: "",
    adminId: ""
  };
  paginationConfig.value.current = 1;
  getSpotRouteList();
};

const showEditDialog = async (id: number) => {
  loading.value = true;
  try {
    const res = await getSpotRouteVoByIdUsingGet({ id });
    if (res.code !== 200 || !res.data) {
      ElMessage.error(res.message || "获取路线信息失败");
      return;
    }
    editForm.value = {
      id: Number(res.data.id || 0),
      spotRouteName: res.data.spotRouteName || "",
      spotRouteDescription: res.data.spotRouteDescription || "",
      spotRouteAvatar: res.data.spotRouteAvatar || "",
      spotIdList: (res.data.spotIdList || []).map((item) => String(item))
    };
    mergeSelectedSpotOptions(
      editForm.value.spotIdList,
      (res.data.spotNameList || []).map((item) => String(item))
    );
    editDialogVisible.value = true;
  } catch (error) {
    ElMessage.error("获取路线信息失败");
  } finally {
    loading.value = false;
  }
};

const editSpotRoute = async () => {
  if (!editFormRef.value) {
    return;
  }
  try {
    await editFormRef.value.validate();
  } catch (error) {
    return;
  }
  try {
    const payload = {
      id: editForm.value.id,
      spotRouteName: editForm.value.spotRouteName.trim(),
      spotRouteDescription: editForm.value.spotRouteDescription.trim(),
      spotRouteAvatar: editForm.value.spotRouteAvatar.trim(),
      spotIdList: editForm.value.spotIdList.map((id) => String(id))
    };
    const res = await updateSpotRouteUsingPost(payload);
    if (res.code === 200) {
      ElMessage.success("修改路线成功");
      editDialogVisible.value = false;
      await getSpotRouteList();
    } else {
      ElMessage.error(res.message || "修改路线失败");
    }
  } catch (error) {
    ElMessage.error("修改路线失败");
  }
};

const addSpotRoute = async () => {
  if (!addFormRef.value) {
    return;
  }
  try {
    await addFormRef.value.validate();
  } catch (error) {
    return;
  }
  try {
    const payload = {
      spotRouteName: addForm.value.spotRouteName.trim(),
      spotRouteDescription: addForm.value.spotRouteDescription.trim(),
      spotRouteAvatar: addForm.value.spotRouteAvatar.trim(),
      spotIdList: addForm.value.spotIdList.map((id) => String(id))
    };
    const res = await addSpotRouteUsingPost(payload);
    if (res.code === 200) {
      ElMessage.success("创建路线成功");
      addDialogVisible.value = false;
      paginationConfig.value.current = 1;
      await getSpotRouteList();
    } else {
      ElMessage.error(res.message || "创建路线失败");
    }
  } catch (error) {
    ElMessage.error("创建路线失败");
  }
};

const deleteSpotRoute = async (row: any) => {
  try {
    const res = await deleteSpotRouteUsingPost({ id: row.id });
    if (res.code === 200) {
      ElMessage.success("删除路线成功");
      await getSpotRouteList();
    } else {
      ElMessage.error(res.message || "删除路线失败");
    }
  } catch (error) {
    ElMessage.error("删除路线失败");
  }
};

const resetEditField = () => {
  editDialogVisible.value = false;
  editForm.value = createEmptyForm();
  editFormRef.value?.clearValidate();
};

const resetAddField = () => {
  addDialogVisible.value = false;
  addForm.value = createEmptyForm();
  addFormRef.value?.clearValidate();
};

const handleSizeChange = (size: number) => {
  paginationConfig.value.pageSize = size;
  paginationConfig.value.current = 1;
  getSpotRouteList();
};

const handleCurrentChange = (page: number) => {
  paginationConfig.value.current = page;
  getSpotRouteList();
};

const showAddDialog = async () => {
  addDialogVisible.value = true;
  if (spotOptions.value.length === 0) {
    await fetchSpotOptions();
  }
};

onMounted(async () => {
  await fetchSpotOptions();
  await getSpotRouteList();
});
</script>

<style scoped>
.spot-route-admin {
  padding: 20px;
}

.route-avatar {
  width: 42px;
  height: 42px;
  border-radius: 6px;
  object-fit: cover;
}
</style>
