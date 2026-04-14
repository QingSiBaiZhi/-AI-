<template>
  <div class="apple-page post-page">
    <header class="post-header">
      <div>
        <h1 class="apple-page-title">旅游攻略</h1>
        <p class="apple-page-subtitle">
          阅读真实游记与经验分享，也可以发布你的路线攻略。
        </p>
      </div>
      <div class="post-actions">
        <el-button v-if="!addPost" type="primary" @click="showAddPost">
          发布攻略
        </el-button>
        <el-button plain @click="addPost = false">返回列表</el-button>
      </div>
    </header>

    <section v-if="!addPost" class="search-panel apple-card">
      <el-input
        id="userPostSearch"
        v-model="searchText"
        placeholder="搜索攻略"
        clearable
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </section>

    <AddPost v-if="addPost" class="apple-section" />

    <section v-if="!addPost" class="post-list">
      <article
        v-for="post in postList"
        :key="post.id"
        class="post-item apple-card"
        @click="goToPostDetail(post.id)"
      >
        <div class="post-item__author">
          <el-avatar :src="post.user?.userAvatar" />
          <div>
            <p class="author-name">{{ post.user?.userName }}</p>
            <p class="post-time">{{ post.createTime }}</p>
          </div>
        </div>

        <h3 class="post-title">{{ post.title }}</h3>
        <p class="post-content multiline-text">{{ truncateContent(post.content, 110) }}</p>

        <footer class="post-footer">
          <div class="tags">
            <el-tag v-for="tag in post.tagList" :key="tag" effect="plain">
              {{ tag }}
            </el-tag>
          </div>
          <div class="metrics">
            <span>点赞 {{ post.thumbNum }}</span>
            <span>收藏 {{ post.favourNum }}</span>
          </div>
        </footer>
      </article>
    </section>

    <footer v-if="!addPost" class="pager">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[5, 10, 15, 20]"
        :current-page="paginationConfig.current"
        :total="paginationConfig.total"
        :page-size="paginationConfig.pageSize"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import { listPostVoByPageUsingPost } from "@/api/postController";
import AddPost from "@/components/AddPost/index.vue";
import eventBus from "@/utils/eventBus";

const searchText = ref("");
const postList = ref<any[]>([]);
const addPost = ref(false);
const router = useRouter();
const paginationConfig = ref({
  current: 1,
  pageSize: 10,
  total: 0
});

const getPostList = async () => {
  try {
    const res = await listPostVoByPageUsingPost({
      searchText: searchText.value,
      current: paginationConfig.value.current,
      pageSize: paginationConfig.value.pageSize
    });
    if (res.code !== 200) {
      ElMessage.error("获取攻略列表失败");
      return;
    }
    postList.value = res.data.records || [];
    paginationConfig.value.total = Number(res.data.total) || 0;
  } catch {
    ElMessage.error("获取攻略列表失败");
  }
};

const goToPostDetail = (postId: number) => {
  router.push({ name: "PostDetail", params: { id: postId } });
};

const showAddPost = () => {
  addPost.value = true;
};

const handleSearch = () => {
  paginationConfig.value.current = 1;
  getPostList();
};

const handlePageChange = (page: number) => {
  paginationConfig.value.current = page;
  getPostList();
};

const handleSizeChange = (size: number) => {
  paginationConfig.value.pageSize = size;
  paginationConfig.value.current = 1;
  getPostList();
};

const truncateContent = (text: string, length: number) => {
  if (!text) return "";
  return text.length > length ? `${text.slice(0, length)}...` : text;
};

onMounted(() => {
  getPostList();
  eventBus.on("refresh-post-list", getPostList);
});

onUnmounted(() => {
  eventBus.off("refresh-post-list", getPostList);
});
</script>

<style scoped lang="scss">
.post-page {
  padding-top: 28px;
}

.post-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
}

.post-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.search-panel {
  margin-top: 22px;
  padding: 16px;
}

.post-list {
  margin-top: 22px;
  display: grid;
  gap: 14px;
}

.post-item {
  padding: 18px;
  cursor: pointer;
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.post-item:hover {
  transform: translateY(-3px);
  box-shadow: var(--apple-shadow-md);
}

.post-item__author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-name {
  font-weight: 600;
}

.post-time {
  color: var(--apple-text-secondary);
  font-size: 13px;
}

.post-title {
  margin-top: 14px;
  font-size: 22px;
  line-height: 1.2;
}

.post-content {
  margin-top: 10px;
  color: var(--apple-text-secondary);
  line-height: 1.7;
}

.post-footer {
  margin-top: 14px;
  display: flex;
  justify-content: space-between;
  gap: 10px;
  align-items: center;
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.metrics {
  display: inline-flex;
  gap: 10px;
  color: var(--apple-text-secondary);
  font-size: 13px;
}

.pager {
  margin-top: 26px;
  display: flex;
  justify-content: center;
}

@media (max-width: 760px) {
  .post-header,
  .post-footer {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
