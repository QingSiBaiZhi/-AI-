const { defineConfig } = require("@vue/cli-service");
const dotenv = require("dotenv");
const fs = require("fs");
const path = require("path");

// 加载 .env.amap.local 文件
const envFilePath = path.resolve(__dirname, ".env.amap.local");
let env = {};
if (fs.existsSync(envFilePath)) {
  env = dotenv.config({ path: envFilePath }).parsed || {};
}

module.exports = defineConfig({
  transpileDependencies: true,
  css: {
    loaderOptions: {
      // 没有分号会报错
      sass: {
        // data: '@import "@/assets/css/vars.scss";' //旧版 sass-loader 写法 (8.0 以下)
        additionalData: `@import "@/styles/variable.scss";` //新版 scss -loader(8.0 及以上)
      }
    }
  },
  devServer: {
    host: "localhost", // 使用 localhost
    port: 8080,
    allowedHosts: "all", // 允许所有主机访问
    historyApiFallback: true, // 支持 Vue Router 的 History 模式
    proxy: {
      "/api": {
        target: "http://localhost:8889",
        changeOrigin: true,
        pathRewrite: {
          "^/api": "/api"
        }
      }
    },
    client: {
      overlay: false
    }
  },
  // 注入环境变量到 HTML 模板
  chainWebpack: (config) => {
    // 配置 html-webpack-plugin 的模板参数
    config.plugin("html").tap((args) => {
      args[0].templateParameters = Object.assign(
        {},
        args[0].templateParameters,
        {
          BASE_URL: process.env.BASE_URL || "/",
          VITE_AMAP_KEY: env.VITE_AMAP_KEY || "",
          VITE_AMAP_SECURITY_CODE: env.VITE_AMAP_SECURITY_CODE || ""
        }
      );
      return args;
    });
  }
});
