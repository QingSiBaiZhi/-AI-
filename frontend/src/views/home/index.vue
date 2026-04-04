<template>
  <div class="home-page">
    <section class="hero">
      <el-carousel
        class="hero-carousel"
        height="min(78vh, 760px)"
        :interval="5000"
        indicator-position="outside"
        arrow="always"
        autoplay
      >
        <el-carousel-item v-for="slide in slides" :key="slide.title">
          <div class="hero-slide">
            <img :src="slide.image" :alt="slide.title" class="hero-image" />
            <div class="hero-overlay"></div>
            <div class="hero-content">
              <p class="hero-kicker">{{ slide.kicker }}</p>
              <h1>{{ slide.title }}</h1>
              <p>{{ slide.subtitle }}</p>
              <el-button class="hero-btn" @click="goTo(slide.route)">
                {{ slide.actionText }}
              </el-button>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <section class="apple-page apple-section">
      <div class="feature-grid">
        <article v-for="item in highlights" :key="item.title" class="feature-card">
          <p class="feature-kicker">{{ item.kicker }}</p>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
          <el-link type="primary" @click="goTo(item.route)">查看</el-link>
        </article>
      </div>
    </section>

    <section class="apple-page apple-section split-section">
      <div class="split-copy">
        <p class="split-kicker">高效规划</p>
        <h2>景点、路线、攻略与公告，一站式完成旅程决策。</h2>
        <p>
          将路线推荐、景点信息、游客分享与 AI 建议整合在同一工作流中，
          更快完成可执行的出行计划。
        </p>
        <div class="split-actions">
          <el-button type="primary" @click="goTo('/user/spot')">从景点开始</el-button>
          <el-button plain @click="goTo('/user/ai-talk')">前往 AI 对话</el-button>
        </div>
      </div>
      <div class="split-visual">
        <img
          :src="splitImage"
          alt="旅游封面"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
import hero1 from "@/assets/images/home/hero-1.jpg";
import hero2 from "@/assets/images/home/hero-2.jpg";
import hero3 from "@/assets/images/home/hero-3.jpg";
import hero4 from "@/assets/images/home/hero-4.jpg";
import splitImage from "@/assets/images/home/hero-split.jpg";

const router = useRouter();

const slides = [
  {
    kicker: "智能旅游推荐",
    title: "用更清晰的方式，发现下一段旅程目的地。",
    subtitle: "路线规划、景点筛选与实用建议，在一个流程内完成。",
    actionText: "浏览景点",
    route: "/user/spot",
    image: hero1
  },
  {
    kicker: "路线智能",
    title: "不止是路线列表，而是完整的行程结构。",
    subtitle: "在出发前对比路线方案、时间成本与景点密度。",
    actionText: "查看路线",
    route: "/user/spot-route",
    image: hero2
  },
  {
    kicker: "社区 + AI",
    title: "先看真实游客分享，再让 AI 给你下一步建议。",
    subtitle: "把社区攻略与 AI 推荐结合，形成更实用的出行决策。",
    actionText: "查看攻略",
    route: "/user/post",
    image: hero3
  },
  {
    kicker: "实时信息",
    title: "结合公告与热度趋势，让出行决策更稳妥。",
    subtitle: "出发前查看最新公告与热门景点排行，降低不确定性。",
    actionText: "查看排行",
    route: "/user/ranking-list",
    image: hero4
  }
];

const highlights = [
  {
    kicker: "路线",
    title: "景点路线中心",
    desc: "集中管理路线方案，快速对比关键信息。",
    route: "/user/spot-route"
  },
  {
    kicker: "社区",
    title: "旅游攻略广场",
    desc: "阅读并发布真实出行经验，提升决策质量。",
    route: "/user/post"
  },
  {
    kicker: "助手",
    title: "AI 旅游对话",
    desc: "即时获取目的地建议、行李建议与行程安排。",
    route: "/user/ai-talk"
  }
];

const goTo = (path: string) => {
  router.push(path);
};
</script>

<style scoped lang="scss">
.home-page {
  background: var(--apple-bg);
  padding-bottom: 56px;
}

.hero {
  width: 100%;
}

.hero-carousel {
  width: 100%;
}

.hero-slide {
  position: relative;
  width: 100%;
  height: 100%;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    100deg,
    rgba(8, 8, 11, 0.76) 0%,
    rgba(8, 8, 11, 0.42) 42%,
    rgba(8, 8, 11, 0.14) 100%
  );
}

.hero-content {
  position: absolute;
  top: 50%;
  left: clamp(16px, 6vw, 88px);
  transform: translateY(-50%);
  max-width: min(620px, 92vw);
  color: #fff;
}

.hero-kicker {
  font-size: 14px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  opacity: 0.88;
}

.hero-content h1 {
  margin-top: 12px;
  font-size: clamp(34px, 6vw, 64px);
  line-height: 1.04;
  letter-spacing: -0.02em;
}

.hero-content p {
  margin-top: 16px;
  font-size: clamp(16px, 2vw, 22px);
  line-height: 1.5;
  max-width: 48ch;
  color: rgba(255, 255, 255, 0.9);
}

.hero-btn {
  margin-top: 28px;
  height: 42px;
  padding: 0 22px;
}

:deep(.el-carousel__indicator--horizontal .el-carousel__button) {
  width: 24px;
  height: 4px;
  border-radius: 999px;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.feature-card {
  background: #fff;
  border: 1px solid var(--apple-border);
  border-radius: var(--apple-radius-md);
  padding: 26px 24px;
  box-shadow: var(--apple-shadow-sm);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--apple-shadow-md);
}

.feature-kicker {
  color: var(--apple-accent);
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.feature-card h3 {
  margin-top: 8px;
  font-size: 24px;
  line-height: 1.2;
}

.feature-card p {
  margin-top: 10px;
  color: var(--apple-text-secondary);
}

.split-section {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 28px;
  align-items: stretch;
}

.split-copy,
.split-visual {
  background: #fff;
  border-radius: var(--apple-radius-lg);
  border: 1px solid var(--apple-border);
  overflow: hidden;
  box-shadow: var(--apple-shadow-sm);
}

.split-copy {
  padding: clamp(24px, 3vw, 42px);
}

.split-kicker {
  color: var(--apple-accent);
  text-transform: uppercase;
  letter-spacing: 0.14em;
  font-size: 12px;
}

.split-copy h2 {
  margin-top: 12px;
  font-size: clamp(28px, 4vw, 48px);
  line-height: 1.1;
  letter-spacing: -0.02em;
}

.split-copy p {
  margin-top: 16px;
  color: var(--apple-text-secondary);
  max-width: 48ch;
}

.split-actions {
  margin-top: 26px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.split-visual img {
  width: 100%;
  height: 100%;
  min-height: 300px;
  object-fit: cover;
}

@media (max-width: 980px) {
  .feature-grid {
    grid-template-columns: 1fr;
  }

  .split-section {
    grid-template-columns: 1fr;
  }

  .hero-content {
    left: 20px;
  }
}
</style>
