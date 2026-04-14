<template>
  <div class="apple-page message-page">
    <header>
      <h1 class="apple-page-title">旅游留言</h1>
      <p class="apple-page-subtitle">
        以弹幕方式分享你的旅行想法与即时心情。
      </p>
    </header>

    <section class="danmaku-shell">
      <img src="@/assets/images/animeboySkyMin.jpg" alt="背景图" class="bg-image" />

      <vue-danmaku
        ref="danmaku"
        class="danmaku-layer"
        v-model:danmus="danmus"
        :top="25"
        useSlot
        loop
        :speeds="speeds"
        :channels="12"
      >
        <template #dm="{ danmu }">
          <span class="bullet-item" :style="{ color: getRandomColor() }">
            <img :src="danmu.userAvatar" alt="用户头像" />
            {{ danmu.message }}
          </span>
        </template>
      </vue-danmaku>

      <div class="danmaku-controls apple-card">
        <el-button round @click="play">继续</el-button>
        <el-button round @click="pause">暂停</el-button>
        <el-button round @click="show">显示</el-button>
        <el-button round @click="hide">隐藏</el-button>
        <el-button round @click="increaseSpeed">加速</el-button>
        <el-button round @click="decreaseSpeed">减速</el-button>
      </div>
    </section>

    <section class="input-shell apple-card">
      <el-input
        id="messageCommentInput"
        v-model="comment"
        type="textarea"
        autosize
        maxlength="50"
        show-word-limit
        placeholder="请输入留言内容（50 字以内）"
      />
      <el-button type="primary" :disabled="!comment.trim()" @click="addDanmu">
        发送
      </el-button>
    </section>
  </div>
</template>

<script setup lang="ts">
import vueDanmaku from "vue3-danmaku";
import { onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { GET_AVATAR } from "@/utils/token";
import { addBarrageUsingPost, listBarrageVoByPageUsingPost } from "@/api/barrageController";

const colorList = ref([
  "rgb(204,255,255)",
  "#ffffff",
  "rgb(204,255,204)",
  "#ffffff",
  "rgb(0,255,255)",
  "#ffffff",
  "rgb(255,204,255)",
  "pink"
]);

const speeds = ref(150);
const comment = ref("");
const danmus = ref<any[]>([]);
const danmaku = ref<any>();

const getRandomColor = () => {
  return colorList.value[Math.floor(Math.random() * colorList.value.length)];
};

const getBarrageList = async () => {
  const res = await listBarrageVoByPageUsingPost({
    pageSize: 100,
    current: 1
  });
  if (res.code !== 200) {
    ElMessage.error("获取弹幕列表失败");
    return;
  }
  danmus.value = res.data.records || [];
};

const addDanmu = async () => {
  if (!comment.value.trim()) return;
  const res = await addBarrageUsingPost({
    message: comment.value.trim(),
    userAvatar: GET_AVATAR()
  });
  if (res.code !== 200) {
    ElMessage.error("发送弹幕失败");
    return;
  }
  ElMessage.success("发送弹幕成功");
  await getBarrageList();
  comment.value = "";
  danmaku.value?.play();
};

const play = () => danmaku.value?.play();
const pause = () => danmaku.value?.pause();
const show = () => danmaku.value?.show();
const hide = () => danmaku.value?.hide();
const increaseSpeed = () => {
  speeds.value += 10;
};
const decreaseSpeed = () => {
  speeds.value = Math.max(30, speeds.value - 10);
};

onMounted(() => {
  getBarrageList();
});
</script>

<style scoped lang="scss">
.message-page {
  padding-top: 28px;
}

.danmaku-shell {
  position: relative;
  margin-top: 22px;
  height: min(66vh, 760px);
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid var(--apple-border);
  box-shadow: var(--apple-shadow-sm);
}

.bg-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(105%);
}

.danmaku-layer {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.bullet-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 2px 14px 2px 4px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.52);
  color: #fff;
  white-space: pre-line;
}

.bullet-item img {
  width: 28px;
  height: 28px;
  border-radius: 50%;
}

.danmaku-controls {
  position: absolute;
  left: 16px;
  bottom: 16px;
  padding: 10px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  background: rgba(255, 255, 255, 0.82);
}

.input-shell {
  margin-top: 18px;
  padding: 14px;
  display: grid;
  gap: 10px;
}
</style>
