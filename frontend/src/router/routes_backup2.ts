//对外暴露配置路由 (常量路由):全部用户都可以访问到的路由
import { RouteRecordRaw } from "vue-router";

export const constantRoute: RouteRecordRaw[] = [
  {
    path: "/",
    redirect: "/login",
    meta: {
      title: null,
      hidden: true,
      icon: null
    }
  },
  {
    //登录
    path: "/login",
    component: () => import("@/views/login/index.vue"),
    name: "login",
    meta: {
      title: "登录", //菜单标题
      hidden: true, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Promotion" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },

  {
    // 注册
    path: "/register",
    component: () => import("@/views/register/index.vue"),
    name: "register",
    meta: {
      title: "注册", //菜单标题
      hidden: true, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Promotion" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },

  {
    //用户管理 (管理员)
    path: "/admin/userManagement",
    component: () => import("@/views/admin/userManagement/index.vue"),
    name: "userManagement",
    meta: {
      title: "用户管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Management" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },

  {
    //权限管理页面 (管理员)
    path: "/admin/noticeManagement",
    component: () => import("@/views/admin/noticeManagement/index.vue"),
    name: "noticeManagement",
    meta: {
      title: "公告管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "VideoCamera" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },
  {
    //面经管理页面 (管理员)
    path: "/admin/postManagement",
    component: () => import("@/views/admin/postManagement/index.vue"),
    name: "postManagement",
    meta: {
      title: "攻略管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Scissor" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },
  {
    //面经管理页面 (管理员)
    path: "/admin/aiManagement",
    component: () => import("@/views/admin/aiManagement/index.vue"),
    name: "aiManagement",
    meta: {
      title: "AI 管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Mic" //菜单文字左侧的图标，支持 element-plus 全部图标
    }
  },
  {
    //景点管理页面 (管理员)
    path: "/admin/spotManagement",
    component: () => import("@/layout/index.vue"),
    name: "spotManagement",
    meta: {
      title: "景点管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Sunny" //菜单文字左侧的图标，支持 element-plus 全部图标
    },
    children: [
      {
        path: "",
        component: () => import("@/views/admin/spotManagement/index.vue"),
        name: "spotManagement",
        meta: {
          title: "景点管理",
          icon: "Sunny"
        }
      }
    ]
  },
  {
    //景点路线管理页面 (管理员)
    path: "/admin/spotRouteManagement",
    component: () => import("@/layout/index.vue"),
    name: "spotRouteManagement",
    meta: {
      title: "景点路线管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "VideoCameraFilled" //菜单文字左侧的图标，支持 element-plus 全部图标
    },
    children: [
      {
        path: "",
        component: () => import("@/views/admin/spotRouteManagement/index.vue"),
        name: "spotRouteManagement",
        meta: {
          title: "景点路线管理",
          icon: "VideoCameraFilled"
        }
      }
    ]
  },
  {
    //景点门票管理页面 (管理员)
    path: "/admin/spotFeeManagement",
    component: () => import("@/layout/index.vue"),
    name: "spotFeeManagement",
    meta: {
      title: "景点门票管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Money" //菜单文字左侧的图标，支持 element-plus 全部图标
    },
    children: [
      {
        path: "",
        component: () => import("@/views/admin/spotFeeManagement/index.vue"),
        name: "spotFeeManagement",
        meta: {
          title: "景点门票管理",
          icon: "Money"
        }
      }
    ]
  },
  {
    //景点订单管理页面 (管理员)
    path: "/admin/spotOrderManagement",
    component: () => import("@/layout/index.vue"),
    name: "spotOrderManagement",
    meta: {
      title: "景点订单管理", //菜单标题
      hidden: false, //代表路由标题在菜单中是否隐藏  true:隐藏 false:不隐藏
      icon: "Notebook" //菜单文字左侧的图标，支持 element-plus 全部图标
    },
    children: [
      {
        path: "",
        component: () => import("@/views/admin/spotOrderManagement/index.vue"),
        name: "spotOrderManagement",
        meta: {
          title: "景点订单管理",
          icon: "Notebook"
        }
      }
    ]
  },

  {
    //主页
    path: "/user/home",
    component: () => import("@/layout/index.vue"),
    name: "home",
    meta: {
      title: "主页",
      hidden: false,
      icon: "HomeFilled"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/home/index.vue"),
        name: "home",
        meta: {
          title: "主页",
          icon: "HomeFilled"
        }
      }
    ]
  },

  {
    //景点
    path: "/user/spot",
    component: () => import("@/layout/index.vue"),
    name: "spot",
    meta: {
      title: "景点",
      hidden: false,
      icon: "Sunny"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/spot/index.vue"),
        name: "spot",
        meta: {
          title: "景点",
          icon: "Sunny"
        }
      }
    ]
  },

  {
    //景点路线
    path: "/user/spotRoute",
    component: () => import("@/layout/index.vue"),
    name: "spotRoute",
    meta: {
      title: "景点路线",
      hidden: false,
      icon: "TrendCharts"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/spotRoute/index.vue"),
        name: "spotRoute",
        meta: {
          title: "景点路线",
          icon: "TrendCharts"
        }
      }
    ]
  },

  {
    //旅游公告
    path: "/user/notice",
    component: () => import("@/layout/index.vue"),
    name: "notice",
    meta: {
      title: "旅游公告",
      hidden: false,
      icon: "Bell"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/notice/index.vue"),
        name: "notice",
        meta: {
          title: "旅游公告",
          icon: "Bell"
        }
      }
    ]
  },

  {
    //旅客留言
    path: "/user/message",
    component: () => import("@/layout/index.vue"),
    name: "message",
    meta: {
      title: "旅客留言",
      hidden: false,
      icon: "Mouse"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/message/index.vue"),
        name: "message",
        meta: {
          title: "旅客留言",
          icon: "Mouse"
        }
      }
    ]
  },

  {
    //旅游攻略
    path: "/user/post",
    component: () => import("@/layout/index.vue"),
    name: "post",
    meta: {
      title: "旅游攻略",
      hidden: false,
      icon: "Postcard"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/post/index.vue"),
        name: "post",
        meta: {
          title: "旅游攻略",
          icon: "Postcard"
        }
      }
    ]
  },

  {
    //AI 对话
    path: "/user/AiTalk",
    component: () => import("@/layout/index.vue"),
    name: "AiTalk",
    meta: {
      title: "AI 对话",
      hidden: false,
      icon: "Microphone"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/AITalk/index.vue"),
        name: "AiTalk",
        meta: {
          title: "AI 对话",
          icon: "Microphone"
        }
      }
    ]
  },

  {
    //热门景点
    path: "/user/rankingList",
    component: () => import("@/layout/index.vue"),
    name: "rankingList",
    meta: {
      title: "热门景点",
      hidden: false,
      icon: "List"
    },
    children: [
      {
        path: "",
        component: () => import("@/views/user/rankingList/index.vue"),
        name: "rankingList",
        meta: {
          title: "热门景点",
          icon: "List"
        }
      }
    ]
  },

  {
    //个人主页 (隐藏)
    path: "/user/account",
    component: () => import("@/layout/index.vue"),
    name: "account",
    meta: {
      title: "个人主页",
      hidden: true,
      icon: "UserFilled"
    }
  },

  {
    //404
    path: "/404",
    component: () => import("@/views/404/index.vue"),
    name: "404",
    meta: {
      title: "404",
      hidden: true,
      icon: "DocumentDelete"
    }
  }
];

//任意路由
export const anyRoute = {
  //任意路由
  path: "/:pathMatch(.*)*",
  redirect: { name: "404" },
  name: "Any",
  meta: {
    title: "任意路由",
    hidden: true,
    icon: "DataLine"
  }
};
