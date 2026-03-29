// 用户异步路由
import { RouteRecordRaw } from "vue-router";

const userRoutes: RouteRecordRaw = {
  path: "/user",
  component: () => import("@/layout/index.vue"),
  name: "user",
  meta: {
    title: "用户中心",
    hidden: true,
    roles: ["user", "admin"]
  },
  children: [
    {
      path: "home",
      component: () => import("@/views/home/index.vue"),
      name: "home",
      meta: {
        title: "主页",
        hidden: false,
        icon: "HomeFilled"
      }
    },
    {
      path: "spot",
      component: () => import("@/views/user/spot/index.vue"),
      name: "spot",
      meta: {
        title: "景点",
        hidden: false,
        icon: "Sunny"
      }
    },
    {
      path: "spot-route",
      component: () => import("@/views/user/spotRoute/index.vue"),
      name: "spotRoute",
      meta: {
        title: "景点路线",
        hidden: false,
        icon: "TrendCharts"
      }
    },
    {
      path: "notice",
      component: () => import("@/views/user/notice/index.vue"),
      name: "notice",
      meta: {
        title: "旅游公告",
        hidden: false,
        icon: "Bell"
      }
    },
    {
      path: "message",
      component: () => import("@/views/user/message/index.vue"),
      name: "message",
      meta: {
        title: "旅客留言",
        hidden: false,
        icon: "Mouse"
      }
    },
    {
      path: "post",
      component: () => import("@/views/user/post/index.vue"),
      name: "post",
      meta: {
        title: "旅游攻略",
        hidden: false,
        icon: "Postcard"
      }
    },
    {
      path: "ai-talk",
      component: () => import("@/views/user/AITalk/index.vue"),
      name: "AiTalk",
      meta: {
        title: "AI 对话",
        hidden: false,
        icon: "Microphone"
      }
    },
    {
      path: "ranking-list",
      component: () => import("@/views/user/rankingList/index.vue"),
      name: "rankingList",
      meta: {
        title: "热门景点",
        hidden: false,
        icon: "List"
      }
    },
    {
      path: "account",
      component: () => import("@/views/user/account/index.vue"),
      name: "account",
      meta: {
        title: "个人主页",
        hidden: true,
        icon: "UserFilled"
      }
    }
  ]
};

export default userRoutes;
