<template>
  <div class="spot-admin">
    <!-- 查询区域 -->
    <el-card style="margin-bottom: 10px">
      <el-row :gutter="10">
        <el-col :span="6">
          <el-form-item label="景点名称" label-for="spotQueryName">
            <el-input
              id="spotQueryName"
              v-model="queryParams.spotName"
              placeholder="请输入景点名称"
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="景点坐标" label-for="spotQueryLocation">
            <el-input
              id="spotQueryLocation"
              v-model="queryParams.spotLocation"
              placeholder="请输入描述"
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="标签" label-for="spotQueryTags">
            <el-input-tag
              id="spotQueryTags"
              v-model="queryParams.spotTagList"
              placeholder="请输入标签"
              :max="5"
              :validate="validateTag"
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="管理员编号" label-for="spotQueryAdminId">
            <el-input
              id="spotQueryAdminId"
              v-model="queryParams.adminId"
              placeholder="请输入管理员编号"
            />
          </el-form-item>
        </el-col>
        <el-col :span="6">
          <el-form-item label="封面图" label-for="spotQueryHasAvatar">
            <el-select
              id="spotQueryHasAvatar"
              v-model="queryParams.hasAvatar"
              clearable
              placeholder="全部"
              style="width: 100%"
            >
              <el-option label="有封面图" :value="true" />
              <el-option label="无封面图" :value="false" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item>
            <el-button @click="resetQuery">重置</el-button>
            <el-button type="primary" @click="getSpotList">查询</el-button>
            <el-button type="primary" @click="showAddDialog" :icon="Promotion">
              添加新景点
            </el-button>
            <el-button type="primary" plain @click="goToSpotImport">
              导入景点
            </el-button>
            <el-button
              type="danger"
              plain
              :disabled="selectedIdList.length === 0"
              @click="handleBatchDelete"
            >
              批量删除
            </el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-card>

    <!-- 景点列表表格 -->
    <el-card>
      <el-table
        ref="spotTableRef"
        :data="spotList"
        style="width: 100%"
        :loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column prop="id" label="景点编号" />
        <el-table-column prop="spotName" label="景点名称" />
        <el-table-column prop="spotLocation" label="景点坐标" />
        <el-table-column
          prop="spotDescription"
          label="景点介绍"
          width="200px"
          show-overflow-tooltip
        />
        <el-table-column prop="spotAvatar" label="景点封面图">
          <template #default="scope">
            <img
              :src="scope.row.spotAvatar"
              style="width: 36px; height: 36px"
            />
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="200px">
          <template #default="{ row }">
            <el-tag
              v-for="tag in row.tags"
              :key="tag"
              style="margin-right: 5px"
            >
              {{ tag }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="adminId" label="管理员ID" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column prop="updateTime" label="更新时间" />
        <el-table-column label="操作" width="200px">
          <template #default="{ row }">
            <el-button type="primary" @click="showEditDialog(row.id)"
              >修改
            </el-button>
            <el-popconfirm
              title="你确定要删除该景点吗？"
              @confirm="deleteSpot(row)"
              @cancel="cancelEvent"
            >
              <template #reference>
                <el-button type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top: 20px"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[5, 10, 15, 20]"
        :current-page="paginationConfig.current"
        :total="paginationConfig.total"
        :page-size="paginationConfig.pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <!-- 修改景点的对话框 -->
    <el-dialog
      title="修改景点"
      v-model="editDialogVisible"
      width="50%"
      @close="resetEditField(editFormRef)"
    >
      <el-form :model="editForm" ref="editFormRef" label-width="100px">
        <el-form-item label="景点名称" prop="spotName">
          <el-input id="editSpotName" v-model="editForm.spotName" />
        </el-form-item>
        <el-form-item label="景点坐标" prop="spotLocation">
          <el-input
            id="editSpotLocation"
            type="textarea"
            v-model="editForm.spotLocation"
          />
        </el-form-item>
        <el-form-item label="景点介绍" prop="spotDescription">
          <el-input
            id="editSpotDescription"
            type="textarea"
            v-model="editForm.spotDescription"
          />
        </el-form-item>
        <el-form-item label="景点封面图" prop="spotAvatar">
          <el-input
            id="editSpotAvatar"
            type="textarea"
            v-model="editForm.spotAvatar"
            placeholder="请输入一个 HTTP 链接的图片"
          />
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input-tag
            id="editSpotTags"
            v-model="editForm.spotTagList"
            placeholder="请输入标签"
            :max="5"
            :validate="validateTag"
          />
        </el-form-item>
      </el-form>
      <span class="dialog-footer">
        <slot name="footer">
          <el-button @click="resetEditField(editFormRef)">取消</el-button>
          <el-button type="primary" @click="editSpot">确定</el-button>
        </slot>
      </span>
    </el-dialog>

    <!-- 添加景点的对话框 -->
    <el-dialog
      title="添加景点"
      v-model="addDialogVisible"
      width="70%"
      @close="addDialogClosed"
    >
      <el-row :gutter="20">
        <!-- 左侧：高德地图搜索 -->
        <el-col :span="14">
          <div style="margin-bottom: 10px">
            <el-input
              v-model="searchKeyword"
              placeholder="请输入景点名称进行搜索"
              clearable
              @keyup.enter="searchPlaces"
              style="width: 300px; margin-right: 10px"
            >
              <template #append>
                <el-button @click="searchPlaces" :icon="Promotion"
                  >搜索</el-button
                >
              </template>
            </el-input>
          </div>
          <div
            id="container"
            style="width: 100%; height: 400px; border: 1px solid #ddd"
          ></div>
          <div
            style="
              margin-top: 10px;
              max-height: 200px;
              overflow-y: auto;
              border: 1px solid #eee;
              padding: 10px;
            "
          >
            <div
              v-if="searchResults.length === 0"
              style="color: #999; text-align: center; padding: 20px"
            >
              暂无搜索结果，请在上方输入关键词搜索
            </div>
            <div
              v-for="(place, index) in searchResults"
              :key="index"
              @click="selectPlace(place)"
              style="
                padding: 8px;
                cursor: pointer;
                border-bottom: 1px solid #f0f0f0;
              "
              :style="{
                backgroundColor:
                  selectedPlace?.name === place.name ? '#e6f7ff' : 'white'
              }"
              @mouseenter="
                (e) => (e.currentTarget.style.backgroundColor = '#f5f5f5')
              "
              @mouseleave="
                (e) => {
                  if (selectedPlace?.name !== place.name) {
                    e.currentTarget.style.backgroundColor = 'white';
                  }
                }
              "
            >
              <div style="font-weight: bold">{{ place.name }}</div>
              <div style="font-size: 12px; color: #666; margin-top: 4px">
                {{ place.address }}
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧：表单填写 -->
        <el-col :span="10">
          <el-form :model="addForm" ref="addFormRef" label-width="100px">
            <el-form-item label="景点名称" prop="spotName">
              <el-input id="addSpotName" v-model="addForm.spotName" />
            </el-form-item>
            <el-form-item label="景点坐标" prop="spotLocation">
              <el-input
                id="addSpotLocation"
                type="textarea"
                v-model="addForm.spotLocation"
                :rows="2"
              />
            </el-form-item>
            <el-form-item label="景点介绍" prop="spotDescription">
              <el-input
                id="addSpotDescription"
                type="textarea"
                v-model="addForm.spotDescription"
                :rows="3"
              />
            </el-form-item>
            <el-form-item label="景点封面图" prop="spotAvatar">
              <el-input
                id="addSpotAvatar"
                type="textarea"
                v-model="addForm.spotAvatar"
                placeholder="请输入一个 HTTP 链接的图片"
                :rows="2"
              />
            </el-form-item>
            <el-form-item label="标签">
              <el-input-tag
                id="addSpotTags"
                v-model="addForm.spotTagList"
                placeholder="请输入标签"
                :max="5"
                :validate="validateTag"
              />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
      <span class="dialog-footer" style="margin-left: 100px">
        <slot name="footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="addSpot">添加</el-button>
        </slot>
      </span>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/* eslint-disable no-console */
import { onMounted, ref, nextTick, watch } from "vue";
import { useRouter } from "vue-router";
import {
  ElButton,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElTag,
  FormInstance
} from "element-plus";
import { Promotion } from "@element-plus/icons-vue";
import {
  addSpotUsingPost,
  deleteSpotBatchUsingPost,
  deleteSpotUsingPost,
  getSpotVoByIdUsingGet,
  listSpotByPageUsingPost,
  updateSpotUsingPost
} from "@/api/spotController";

// 高德地图相关
let map: any = null;
let marker: any = null;
let placeSearch: any = null;
const searchKeyword = ref("");
const searchResults = ref<any[]>([]);
const selectedPlace = ref<any>(null);
const router = useRouter();
const spotTableRef = ref<any>(null);
const selectedIdList = ref<Array<number | string>>([]);

// 查询参数
const queryParams = ref<{
  spotName: string;
  spotLocation: string;
  spotTagList: string[];
  adminId: string;
  hasAvatar?: boolean;
}>({
  spotName: "",
  spotLocation: "",
  spotTagList: [],
  adminId: "",
  hasAvatar: undefined
});

// 景点列表
const spotList = ref([]);
const loading = ref<boolean>(false);

// 分页配置
const paginationConfig = ref({
  pageSize: 10,
  total: 0,
  current: 1
});

// 对话框状态
const editDialogVisible = ref(false);
const addDialogVisible = ref(false);

// 表单引用
const editFormRef = ref<FormInstance>();
const addFormRef = ref<FormInstance>();

// 编辑表单数据
const editForm = ref({
  id: 0,
  spotName: "",
  spotLocation: "",
  spotAvatar: "",
  spotTagList: [],
  spotDescription: ""
});

// 添加表单数据
const addForm = ref({
  spotName: "",
  spotLocation: "",
  spotAvatar: "",
  spotTagList: [],
  spotDescription: ""
});

// 解析 tags 字段的辅助函数
const parseTags = (tagsStr: string) => {
  if (!tagsStr) return [];
  try {
    // 先尝试 JSON 解析
    return JSON.parse(tagsStr);
  } catch {
    // 如果失败，按分号或逗号分割
    return tagsStr
      .split(/[;,]/)
      .map((t) => t.trim())
      .filter((t) => t);
  }
};

// 获取景点列表
const getSpotList = async () => {
  loading.value = true;
  try {
    const res = await listSpotByPageUsingPost({
      ...queryParams.value,
      current: paginationConfig.value.current,
      pageSize: paginationConfig.value.pageSize
    });
    console.log("景点列表响应:", res);

    if (res.code === 200) {
      // 处理 tags 数据
      spotList.value = res.data.records.map((item) => ({
        ...item,
        tags: parseTags(item.spotTags)
      }));
      paginationConfig.value.total = Number(res.data.total) ?? 0;
      selectedIdList.value = [];
      spotTableRef.value?.clearSelection?.();
    } else {
      console.error("获取景点列表失败 1:", res);
      ElMessage.error("获取景点列表失败：" + (res.message || "未知错误"));
    }
  } catch (error: any) {
    console.error("获取景点列表失败 2:", error);
    if (error.response) {
      console.error("错误响应:", error.response.data);
      ElMessage.error(
        "获取景点列表失败：" + (error.response.data?.message || error.message)
      );
    } else if (error.request) {
      console.error("无响应:", error.request);
      ElMessage.error("获取景点列表失败：服务器无响应，请检查后端服务");
    } else {
      ElMessage.error("获取景点列表失败：" + (error.message || "未知错误"));
    }
  } finally {
    loading.value = false;
  }
};

const handleSelectionChange = (rows: any[]) => {
  selectedIdList.value = rows
    .map((row) => row.id)
    .filter((id) => {
      if (id === null || id === undefined) {
        return false;
      }
      const text = String(id).trim();
      if (!/^\d+$/.test(text)) {
        return false;
      }
      return !/^0+$/.test(text);
    })
    .map((id) => String(id).trim());
};

const goToSpotImport = () => {
  router.push("/admin/spot-import");
};

// 重置查询条件
const resetQuery = () => {
  queryParams.value = {
    spotName: "",
    spotLocation: "",
    spotTagList: [],
    adminId: "",
    hasAvatar: undefined
  };
  getSpotList();
};

// 显示修改对话框
const showEditDialog = async (id: number) => {
  loading.value = true;
  try {
    const res = await getSpotVoByIdUsingGet({ id });
    if (res.code === 200) {
      // 处理 tags 数据
      editForm.value = res.data;
      editDialogVisible.value = true;
    } else {
      ElMessage.error("获取景点信息失败");
    }
  } catch (error) {
    ElMessage.error("获取景点信息失败");
  } finally {
    loading.value = false;
  }
};

// 修改景点
const editSpot = async () => {
  try {
    const res = await updateSpotUsingPost({
      spotLocation: editForm.value.spotLocation,
      id: editForm.value.id,
      spotTagList: editForm.value.spotTagList,
      spotName: editForm.value.spotName
    });
    if (res.code === 200) {
      ElMessage.success("修改景点成功");
      editDialogVisible.value = false;
      await getSpotList();
    } else {
      ElMessage.error("修改景点失败");
    }
  } catch (error) {
    ElMessage.error("修改景点失败");
  }
};

// 添加景点
const addSpot = async () => {
  console.log("🔴 addSpot 函数被调用");

  try {
    // 先验证必填字段
    if (!addForm.value.spotName) {
      ElMessage.error("请输入景点名称");
      return;
    }

    console.log("=== 添加景点开始 ===");
    console.log("请求参数:", JSON.stringify(addForm.value));
    console.log("景点名称:", addForm.value.spotName);
    console.log("景点坐标:", addForm.value.spotLocation);
    console.log("景点介绍:", addForm.value.spotDescription);
    console.log("标签列表:", addForm.value.spotTagList);

    const res = await addSpotUsingPost(addForm.value);
    console.log("添加景点响应:", res);

    // 检查 res 是否存在
    if (!res) {
      ElMessage.error("添加景点失败：服务器无响应");
      return;
    }

    if (res.code === 200) {
      ElMessage.success("添加景点成功");
      addDialogVisible.value = false;
      await getSpotList();
    } else {
      console.error("添加景点失败:", res);
      ElMessage.error("添加景点失败：" + (res.message || "未知错误"));
    }
  } catch (error: any) {
    console.error("添加景点异常:", error);
    // 详细输出错误信息
    if (error.response) {
      console.error("错误响应状态:", error.response.status);
      console.error("错误响应数据:", error.response.data);
      ElMessage.error(
        "添加景点失败：" + (error.response.data?.message || error.message)
      );
    } else if (error.request) {
      console.error("无响应:", error.request);
      ElMessage.error("添加景点失败：服务器无响应，请检查后端服务");
    } else {
      ElMessage.error("添加景点失败：" + (error.message || "未知错误"));
    }
  }
};

// 删除景点
const deleteSpot = async (row) => {
  try {
    const res = await deleteSpotUsingPost({ id: row.id });
    if (res.code === 200) {
      ElMessage.success("删除景点成功");
      await getSpotList();
    } else {
      ElMessage.error("删除景点失败");
    }
  } catch (error) {
    ElMessage.error("删除景点失败");
  }
};

const handleBatchDelete = async () => {
  if (selectedIdList.value.length === 0) {
    ElMessage.warning("请先选择要删除的景点");
    return;
  }
  try {
    await ElMessageBox.confirm("确认批量删除选中的景点吗？", "提示", {
      type: "warning",
      confirmButtonText: "确认",
      cancelButtonText: "取消"
    });
    const idList = Array.from(
      new Set(selectedIdList.value.map((id) => String(id).trim()))
    );
    const res = await deleteSpotBatchUsingPost({ idList });
    if (res.code === 200) {
      const data = (res.data || {}) as Record<string, any>;
      const successCount = Number(data.successCount || 0);
      const failedCount = Number(data.failedCount || 0);
      if (failedCount > 0) {
        ElMessage.warning(
          `批量删除完成：成功 ${successCount} 条，失败 ${failedCount} 条`
        );
      } else {
        ElMessage.success(`批量删除完成：成功 ${successCount} 条`);
      }
      selectedIdList.value = [];
      await getSpotList();
    } else {
      ElMessage.error(res.message || "批量删除失败");
    }
  } catch (error: any) {
    if (error === "cancel" || error === "close") {
      return;
    }
    ElMessage.error(error?.message || "批量删除失败");
  }
};

// 关闭添加对话框
const addDialogClosed = () => {
  addForm.value = { name: "", description: "", tags: [] };
};

// 关闭修改对话框
const resetEditField = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  editDialogVisible.value = false;
  formEl.resetFields();
};

// 分页处理
const handleSizeChange = (size: number) => {
  paginationConfig.value.pageSize = size;
  getSpotList();
};

const handleCurrentChange = (page: number) => {
  paginationConfig.value.current = page;
  getSpotList();
};

// 标签验证
const validateTag = (tag: string) => {
  if (tag.length > 10) {
    return "标签长度不能超过 10 个字符";
  }
  return true;
};

// 取消删除
const cancelEvent = () => {
  ElMessage.success("取消删除成功");
};

// 显示添加对话框
const showAddDialog = () => {
  addDialogVisible.value = true;
};

// 监听对话框打开，自动初始化地图
watch(addDialogVisible, async (newVal) => {
  if (newVal) {
    // 等待对话框完全渲染
    await nextTick();
    initAMap();
  }
});

// 初始化高德地图
const initAMap = async () => {
  if (!window.AMap) {
    ElMessage.error("高德地图加载失败，请检查网络");
    return;
  }

  // 创建地图
  map = new window.AMap.Map("container", {
    zoom: 11,
    center: [116.397428, 39.90923], // 默认北京
    viewMode: "3D"
  });

  // 异步加载 PlaceSearch 插件
  try {
    await new Promise((resolve) => {
      window.AMap.plugin("AMap.PlaceSearch", () => {
        placeSearch = new window.AMap.PlaceSearch({
          pageSize: 10,
          pageIndex: 1,
          extensions: "all"
        });
        resolve(true);
      });
    });
    console.log("PlaceSearch 插件加载成功");
  } catch (error) {
    console.error("PlaceSearch 插件加载失败:", error);
    ElMessage.error("地图服务加载失败");
  }

  // 地图点击事件
  map.on("click", (e: any) => {
    const lnglat = e.lnglat;
    selectPlace({
      name: "",
      address: `经度:${lnglat.lng}, 纬度:${lnglat.lat}`,
      location: {
        lat: lnglat.lat,
        lng: lnglat.lng
      }
    });
  });
};

// 搜索地点
const searchPlaces = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning("请输入搜索关键词");
    return;
  }

  // 如果地图未初始化，先初始化
  if (!placeSearch) {
    console.log("地图服务未初始化，开始初始化...");
    await initAMap();
    // 等待一小段时间确保插件加载完成
    await new Promise((resolve) => setTimeout(resolve, 500));
  }

  if (!placeSearch) {
    console.error("placeSearch 初始化失败");
    ElMessage.error("地图服务初始化失败");
    return;
  }

  console.log("开始搜索:", searchKeyword.value);
  placeSearch.search(searchKeyword.value, (status: string, result: any) => {
    console.log("搜索回调 - status:", status, "result:", result);
    if (status === "complete") {
      searchResults.value = result.poiList.pois || [];
      if (searchResults.value.length > 0) {
        ElMessage.success(`找到 ${searchResults.value.length} 个结果`);
      } else {
        ElMessage.info("未找到相关地点");
      }
    } else if (status === "error") {
      console.error("搜索出错:", result);
      ElMessage.error("搜索失败:" + (result.message || "未知错误"));
      searchResults.value = [];
    } else {
      ElMessage.error("搜索失败");
      searchResults.value = [];
    }
  });
};

// 选择地点
const selectPlace = (place: any) => {
  selectedPlace.value = place;

  // 自动填充表单
  addForm.value.spotName = place.name || addForm.value.spotName;
  addForm.value.spotLocation = `${place.location?.lng},${place.location?.lat}`;

  // 如果有地址信息，填充到景点介绍
  if (place.address) {
    addForm.value.spotDescription = place.address;
  }

  // 如果有类型信息，转换为标签
  if (place.type) {
    const tags = place.type
      .split(/[;,]/)
      .map((t) => t.trim())
      .filter((t) => t);
    addForm.value.spotTagList = tags.slice(0, 5); // 最多 5 个标签
  }

  // 在地图上标记位置
  if (map && place.location) {
    if (marker) {
      map.remove(marker);
    }
    marker = new window.AMap.Marker({
      position: [place.location.lng, place.location.lat],
      map: map
    });
    map.setCenter([place.location.lng, place.location.lat]);
    map.setZoom(15);
  }

  ElMessage.success("已选择该地点，信息已自动填充到右侧表单");
};

// 初始化加载景点列表
onMounted(() => {
  getSpotList();
});
</script>

<style scoped>
.spot-admin {
  padding: 20px;
}
</style>
