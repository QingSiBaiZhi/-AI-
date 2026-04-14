import { RouteRecordRaw } from "vue-router";

const adminRoutes: RouteRecordRaw = {
  path: "/admin",
  component: () => import("@/layout/index.vue"),
  name: "admin",
  meta: {
    title: "管理后台",
    hidden: true,
    roles: ["admin"]
  },
  children: [
    {
      path: "user-management",
      component: () => import("@/views/admin/userManagement/index.vue"),
      name: "userManagement",
      meta: {
        title: "用户管理",
        hidden: false,
        icon: "Management"
      }
    },
    {
      path: "notice-management",
      component: () => import("@/views/admin/noticeManagement/index.vue"),
      name: "noticeManagement",
      meta: {
        title: "公告管理",
        hidden: false,
        icon: "VideoCamera"
      }
    },
    {
      path: "post-management",
      component: () => import("@/views/admin/postManagement/index.vue"),
      name: "postManagement",
      meta: {
        title: "攻略管理",
        hidden: false,
        icon: "Scissor"
      }
    },
    {
      path: "ai-management",
      component: () => import("@/views/admin/aiManagement/index.vue"),
      name: "aiManagement",
      meta: {
        title: "AI 管理",
        hidden: false,
        icon: "Mic"
      }
    },
    {
      path: "spot-management",
      component: () => import("@/views/admin/spotManagement/index.vue"),
      name: "spotManagement",
      meta: {
        title: "景点管理",
        hidden: false,
        icon: "Sunny"
      }
    },
    {
      path: "spot-import",
      component: () => import("@/views/admin/spotImport/index.vue"),
      name: "spotImport",
      meta: {
        title: "景点导入",
        hidden: true,
        icon: "UploadFilled"
      }
    },
    {
      path: "spot-route-management",
      component: () => import("@/views/admin/spotRouteManagement/index.vue"),
      name: "spotRouteManagement",
      meta: {
        title: "路线管理",
        hidden: false,
        icon: "VideoCameraFilled"
      }
    }
  ]
};

export default adminRoutes;
