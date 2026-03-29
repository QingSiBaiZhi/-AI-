// 用于项目 Logo | 标题配置

// 设置接口类型定义
interface Setting {
  title: string;
  logo: string;
  logoHidden: boolean;
}

export default {
  title: "智能 AI 旅游推荐平台", // 项目标题
  logo: "/logo.png", // 项目 logo 设置
  logoHidden: true // logo 组件是否隐藏设置
} as Setting;
