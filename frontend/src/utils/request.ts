import axios from "axios";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/modules/user";
const request = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL,
  timeout: 60000,
  withCredentials: true
});
request.interceptors.request.use((config) => {
  // 获取用户相关的小仓库，获取仓库内部的token,登录成功以后携带给服务器
  const userStore = useUserStore();
  if (userStore.token) {
    config.headers.satoken = userStore.token;
  }
  config.headers.Authorization =
    "Bearer " + window.localStorage.getItem("TOKEN");
  return config;
});
request.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    const status = error?.response?.status ?? 0;
    const backendMessage =
      error?.response?.data?.message || error?.response?.data?.msg;
    let msg = backendMessage || "";
    if (!msg) {
      switch (status) {
        case 401:
          msg = "token过期";
          break;
        case 403:
          msg = "无权访问";
          break;
        case 404:
          msg = "请求地址错误";
          break;
        case 500:
          msg = "服务器出现问题";
          break;
        default:
          msg = "无网络";
      }
    }
    ElMessage({
      type: "error",
      message: msg
    });
    return Promise.reject(error);
  }
);
export default request;
