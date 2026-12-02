// vite.config.ts
import vue from "file:///D:/workspace/xiaoc/xccxcc/hehe-webui/node_modules/@vitejs/plugin-vue/dist/index.mjs";
import { resolve } from "path";
import { defineConfig, loadEnv } from "file:///D:/workspace/xiaoc/xccxcc/hehe-webui/node_modules/vite/dist/node/index.js";
import { createHtmlPlugin } from "file:///D:/workspace/xiaoc/xccxcc/hehe-webui/node_modules/vite-plugin-html/dist/index.mjs";
import tsconfigPaths from "file:///D:/workspace/xiaoc/xccxcc/hehe-webui/node_modules/vite-tsconfig-paths/dist/index.js";
import { createSvgIconsPlugin } from "file:///D:/workspace/xiaoc/xccxcc/hehe-webui/node_modules/vite-plugin-svg-icons/dist/index.mjs";
var __vite_injected_original_dirname = "D:\\workspace\\xiaoc\\xccxcc\\hehe-webui";
var vite_config_default = (config) => {
  const mode = config.mode;
  return defineConfig({
    base: "./",
    plugins: [
      vue(),
      createHtmlPlugin({
        minify: true,
        inject: {
          data: {
            apiURL: loadEnv(mode, process.cwd()).VITE_APP_API,
            title: ""
          },
          tags: [
            {
              injectTo: "body-prepend",
              tag: "div",
              attrs: {
                id: "tag"
              }
            }
          ]
        }
      }),
      tsconfigPaths(),
      createSvgIconsPlugin({
        iconDirs: [resolve(__vite_injected_original_dirname, "src/assets/icons/svg")],
        symbolId: "icon-[dir]-[name]"
      })
    ],
    build: {
      chunkSizeWarningLimit: 1024,
      commonjsOptions: {
        include: /node_modules|lib/
      },
      rollupOptions: {
        output: {
          manualChunks: {
            lodash: ["lodash"],
            "vue-core": ["vue", "vue-router"],
            "element-plus": ["element-plus"]
          }
        }
      }
    },
    resolve: {
      alias: {
        // 配置别名
        "@": resolve(__vite_injected_original_dirname, "./src")
      }
    },
    server: {
      open: false,
      // 自动启动浏览器
      host: "0.0.0.0",
      // localhost
      port: 8001,
      // 端口号
      hmr: { overlay: false }
    }
  });
};
export {
  vite_config_default as default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsidml0ZS5jb25maWcudHMiXSwKICAic291cmNlc0NvbnRlbnQiOiBbImNvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9kaXJuYW1lID0gXCJEOlxcXFx3b3Jrc3BhY2VcXFxceGlhb2NcXFxceGNjeGNjXFxcXGhlaGUtd2VidWlcIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfZmlsZW5hbWUgPSBcIkQ6XFxcXHdvcmtzcGFjZVxcXFx4aWFvY1xcXFx4Y2N4Y2NcXFxcaGVoZS13ZWJ1aVxcXFx2aXRlLmNvbmZpZy50c1wiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9pbXBvcnRfbWV0YV91cmwgPSBcImZpbGU6Ly8vRDovd29ya3NwYWNlL3hpYW9jL3hjY3hjYy9oZWhlLXdlYnVpL3ZpdGUuY29uZmlnLnRzXCI7aW1wb3J0IHZ1ZSBmcm9tIFwiQHZpdGVqcy9wbHVnaW4tdnVlXCI7XHJcbmltcG9ydCB7IHJlc29sdmUgfSBmcm9tIFwicGF0aFwiO1xyXG5pbXBvcnQgeyBkZWZpbmVDb25maWcsIGxvYWRFbnYsIFVzZXJDb25maWcsIFVzZXJDb25maWdFeHBvcnQgfSBmcm9tIFwidml0ZVwiO1xyXG5pbXBvcnQgeyBjcmVhdGVIdG1sUGx1Z2luIH0gZnJvbSBcInZpdGUtcGx1Z2luLWh0bWxcIjtcclxuaW1wb3J0IHRzY29uZmlnUGF0aHMgZnJvbSBcInZpdGUtdHNjb25maWctcGF0aHNcIjtcclxuaW1wb3J0IHsgY3JlYXRlU3ZnSWNvbnNQbHVnaW4gfSBmcm9tIFwidml0ZS1wbHVnaW4tc3ZnLWljb25zXCI7XHJcblxyXG5leHBvcnQgZGVmYXVsdCAoY29uZmlnOiBVc2VyQ29uZmlnKTogVXNlckNvbmZpZ0V4cG9ydCA9PiB7XHJcbiAgY29uc3QgbW9kZSA9IGNvbmZpZy5tb2RlIGFzIHN0cmluZztcclxuICByZXR1cm4gZGVmaW5lQ29uZmlnKHtcclxuICAgIGJhc2U6IFwiLi9cIixcclxuICAgIHBsdWdpbnM6IFtcclxuICAgICAgdnVlKCksXHJcbiAgICAgIGNyZWF0ZUh0bWxQbHVnaW4oe1xyXG4gICAgICAgIG1pbmlmeTogdHJ1ZSxcclxuICAgICAgICBpbmplY3Q6IHtcclxuICAgICAgICAgIGRhdGE6IHtcclxuICAgICAgICAgICAgYXBpVVJMOiBsb2FkRW52KG1vZGUsIHByb2Nlc3MuY3dkKCkpLlZJVEVfQVBQX0FQSSxcclxuICAgICAgICAgICAgdGl0bGU6IFwiXCJcclxuICAgICAgICAgIH0sXHJcbiAgICAgICAgICB0YWdzOiBbXHJcbiAgICAgICAgICAgIHtcclxuICAgICAgICAgICAgICBpbmplY3RUbzogJ2JvZHktcHJlcGVuZCcsXHJcbiAgICAgICAgICAgICAgdGFnOiAnZGl2JyxcclxuICAgICAgICAgICAgICBhdHRyczoge1xyXG4gICAgICAgICAgICAgICAgaWQ6ICd0YWcnXHJcbiAgICAgICAgICAgICAgfVxyXG4gICAgICAgICAgICB9XHJcbiAgICAgICAgICBdXHJcbiAgICAgICAgfVxyXG4gICAgICB9KSxcclxuICAgICAgdHNjb25maWdQYXRocygpLFxyXG4gICAgICBjcmVhdGVTdmdJY29uc1BsdWdpbih7XHJcbiAgICAgICAgaWNvbkRpcnM6IFtyZXNvbHZlKF9fZGlybmFtZSwgXCJzcmMvYXNzZXRzL2ljb25zL3N2Z1wiKV0sXHJcbiAgICAgICAgc3ltYm9sSWQ6IFwiaWNvbi1bZGlyXS1bbmFtZV1cIlxyXG4gICAgICB9KVxyXG4gICAgXSxcclxuICAgIGJ1aWxkOiB7XHJcbiAgICAgIGNodW5rU2l6ZVdhcm5pbmdMaW1pdDogMTAyNCxcclxuICAgICAgY29tbW9uanNPcHRpb25zOiB7XHJcbiAgICAgICAgaW5jbHVkZTogL25vZGVfbW9kdWxlc3xsaWIvXHJcbiAgICAgIH0sXHJcbiAgICAgIHJvbGx1cE9wdGlvbnM6IHtcclxuICAgICAgICBvdXRwdXQ6IHtcclxuICAgICAgICAgIG1hbnVhbENodW5rczoge1xyXG4gICAgICAgICAgICBsb2Rhc2g6IFtcImxvZGFzaFwiXSxcclxuICAgICAgICAgICAgXCJ2dWUtY29yZVwiOiBbXCJ2dWVcIiwgXCJ2dWUtcm91dGVyXCJdLFxyXG4gICAgICAgICAgICBcImVsZW1lbnQtcGx1c1wiOiBbXCJlbGVtZW50LXBsdXNcIl1cclxuICAgICAgICAgIH1cclxuICAgICAgICB9XHJcbiAgICAgIH1cclxuICAgIH0sXHJcbiAgICByZXNvbHZlOiB7XHJcbiAgICAgIGFsaWFzOiB7XHJcbiAgICAgICAgLy8gXHU5MTREXHU3RjZFXHU1MjJCXHU1NDBEXHJcbiAgICAgICAgXCJAXCI6IHJlc29sdmUoX19kaXJuYW1lLCBcIi4vc3JjXCIpXHJcbiAgICAgIH1cclxuICAgIH0sXHJcbiAgICBzZXJ2ZXI6IHtcclxuICAgICAgb3BlbjogZmFsc2UsIC8vIFx1ODFFQVx1NTJBOFx1NTQyRlx1NTJBOFx1NkQ0Rlx1ODlDOFx1NTY2OFxyXG4gICAgICBob3N0OiBcIjAuMC4wLjBcIiwgLy8gbG9jYWxob3N0XHJcbiAgICAgIHBvcnQ6IDgwMDEsIC8vIFx1N0FFRlx1NTNFM1x1NTNGN1xyXG4gICAgICBobXI6IHsgb3ZlcmxheTogZmFsc2UgfVxyXG4gICAgfVxyXG4gIH0pO1xyXG59O1xyXG4iXSwKICAibWFwcGluZ3MiOiAiO0FBQXdTLE9BQU8sU0FBUztBQUN4VCxTQUFTLGVBQWU7QUFDeEIsU0FBUyxjQUFjLGVBQTZDO0FBQ3BFLFNBQVMsd0JBQXdCO0FBQ2pDLE9BQU8sbUJBQW1CO0FBQzFCLFNBQVMsNEJBQTRCO0FBTHJDLElBQU0sbUNBQW1DO0FBT3pDLElBQU8sc0JBQVEsQ0FBQyxXQUF5QztBQUN2RCxRQUFNLE9BQU8sT0FBTztBQUNwQixTQUFPLGFBQWE7QUFBQSxJQUNsQixNQUFNO0FBQUEsSUFDTixTQUFTO0FBQUEsTUFDUCxJQUFJO0FBQUEsTUFDSixpQkFBaUI7QUFBQSxRQUNmLFFBQVE7QUFBQSxRQUNSLFFBQVE7QUFBQSxVQUNOLE1BQU07QUFBQSxZQUNKLFFBQVEsUUFBUSxNQUFNLFFBQVEsSUFBSSxDQUFDLEVBQUU7QUFBQSxZQUNyQyxPQUFPO0FBQUEsVUFDVDtBQUFBLFVBQ0EsTUFBTTtBQUFBLFlBQ0o7QUFBQSxjQUNFLFVBQVU7QUFBQSxjQUNWLEtBQUs7QUFBQSxjQUNMLE9BQU87QUFBQSxnQkFDTCxJQUFJO0FBQUEsY0FDTjtBQUFBLFlBQ0Y7QUFBQSxVQUNGO0FBQUEsUUFDRjtBQUFBLE1BQ0YsQ0FBQztBQUFBLE1BQ0QsY0FBYztBQUFBLE1BQ2QscUJBQXFCO0FBQUEsUUFDbkIsVUFBVSxDQUFDLFFBQVEsa0NBQVcsc0JBQXNCLENBQUM7QUFBQSxRQUNyRCxVQUFVO0FBQUEsTUFDWixDQUFDO0FBQUEsSUFDSDtBQUFBLElBQ0EsT0FBTztBQUFBLE1BQ0wsdUJBQXVCO0FBQUEsTUFDdkIsaUJBQWlCO0FBQUEsUUFDZixTQUFTO0FBQUEsTUFDWDtBQUFBLE1BQ0EsZUFBZTtBQUFBLFFBQ2IsUUFBUTtBQUFBLFVBQ04sY0FBYztBQUFBLFlBQ1osUUFBUSxDQUFDLFFBQVE7QUFBQSxZQUNqQixZQUFZLENBQUMsT0FBTyxZQUFZO0FBQUEsWUFDaEMsZ0JBQWdCLENBQUMsY0FBYztBQUFBLFVBQ2pDO0FBQUEsUUFDRjtBQUFBLE1BQ0Y7QUFBQSxJQUNGO0FBQUEsSUFDQSxTQUFTO0FBQUEsTUFDUCxPQUFPO0FBQUE7QUFBQSxRQUVMLEtBQUssUUFBUSxrQ0FBVyxPQUFPO0FBQUEsTUFDakM7QUFBQSxJQUNGO0FBQUEsSUFDQSxRQUFRO0FBQUEsTUFDTixNQUFNO0FBQUE7QUFBQSxNQUNOLE1BQU07QUFBQTtBQUFBLE1BQ04sTUFBTTtBQUFBO0FBQUEsTUFDTixLQUFLLEVBQUUsU0FBUyxNQUFNO0FBQUEsSUFDeEI7QUFBQSxFQUNGLENBQUM7QUFDSDsiLAogICJuYW1lcyI6IFtdCn0K
