# hehe-webui 系统架构

> 禾禾管理系统前端。Vue 3.5 + TypeScript + Vite 5 + Pinia + Element Plus 的管理后台 SPA，
> 路由由后端菜单驱动动态注册，列表页业务由 useView 统一模板化。
> 本文档基于 5.5.0 版本源码整理。

## 1. 总体架构

![hehe-webui 整体架构](hehe-webui-architecture.svg)

自上而下：axios 请求层 → baseService 泛型封装 → 应用骨架（路由守卫 / 全局状态 / 列表页 Hook）→ 页面与组件 → 常量与工具。

## 2. 工程结构

| 项 | 值 |
|---|---|
| 构建 | Vite 5.4（@vitejs/plugin-vue、vite-tsconfig-paths、vite-plugin-svg-icons、vite-plugin-html） |
| 框架 | Vue 3.5（`<script setup>` + TS）、vue-router 4（**hash 模式**） |
| 状态 | Pinia 2.3（单一 `useAppStore` 扁平 state） |
| UI | Element Plus 2.10 + @element-plus/icons-vue |
| 图表 | echarts 5 / vue-echarts |
| 富文本 | wangEditor 5 |
| 质量 | ESLint + Prettier + vue-tsc，lint-staged pre-commit 自动修复 |
| dev 端口 | 8001（vite.config.ts），API 地址取 `VITE_APP_API`（.env.development → http://localhost:8080/hehe-admin） |

目录职责：

| 目录 | 职责 |
|---|---|
| `src/router/` | 守卫三分支（已初始化 / 有 token 未初始化 / 未登录）+ 动态路由注册 |
| `src/store/` | `useAppStore`：permissions、user、dicts、routes、menus、tabs 等全局状态 |
| `src/service/` | `baseService`：get/post/put/delete 泛型封装，唯一的数据出口 |
| `src/utils/` | http（axios 拦截器）、cache（token/localStorage）、theme、router（路由合并）、emits（mitt 事件总线） |
| `src/hooks/` | `useView`：列表页通用业务（查询/分页/排序/多选/删除/导出/权限/字典） |
| `src/views/` | 业务页面：sys（用户/角色/菜单/部门/字典/参数/日志）、job（定时任务）、oss（文件） |
| `src/components/` | `hehe-dept-tree`、`hehe-select`、`hehe-radio-group`、`hehe-region-tree`、`wang-editor`、`base/svg-icon` |
| `src/layout/` | header / sidebar / tabs / theme-setting 布局骨架 |
| `src/constants/` | config（themeSetting 主题默认值）、app、cacheKey、enum |

## 3. 登录后初始化链路

![登录后初始化链路](hehe-webui-boot-flow.svg)

路由守卫（`hehe-webui/src/router/index.ts`）三分支：

| 分支 | 条件 | 行为 |
|---|---|---|
| 常规导航 | `store.routes` 已初始化 | 同步 tab、放行渲染 |
| 初始化 | 有 token 但未初始化 | `initApp()` 拉取菜单/权限/用户/字典 → 合并动态路由 → replace 重进目标页 |
| 未登录 | 无 token | 跳 /login（`pop=true` 的新窗口内页除外） |

动态路由映射规则（约定优于配置）：后端菜单 path → `/src/views{path}.vue`（下划线转横线），通过 `import.meta.glob` 预扫描 views 目录实时匹配，**新增页面文件即完成路由接入，不需要手写路由表**。

## 4. 核心机制

| 机制 | 实现 |
|---|---|
| 请求拦截 | `utils/http.ts`：请求头 `token`（不可变更的后端契约）、GET 加 `_t` 防缓存、qs 序列化表单 |
| 响应拦截 | `code !== 0` 统一 `ElMessage` 弹错并 reject；401（HTTP 或业务码）→ redirectLogin |
| 列表页模板 | `useView({ getDataListURL, deleteURL, dataForm, ... })` 返回响应式 state，模板直接 `state.xxx` |
| Long 精度契约 | 后端 Long 统一序列化为字符串防 JS 精度丢失；`total` 在 useView 内转回 Number（否则分页组件不渲染） |
| tab 管理 | tab 以**路径**（不含查询参数）为唯一标识去重，同路径原地替换；keep-alive + closedTabs 失效刷新 |
| 字典 | 登录时一次性拉全量 `dicts`，页面用 `state.getDictLabel(dictType, value)` 取名 |
| 权限 | `state.hasPermission('sys:params:save')` 控制按钮显隐，权限标识与后端菜单表三段式一致 |
| 主题 | `constants/config.ts` 的 `themeSetting.themeColor`（默认 `#17B3A3`）自动派生 Element Plus 色阶；用户自定义主题存 localStorage 会覆盖默认值 |

## 5. 与后端契约

- 请求头 token 名固定 `token`，Sa-Token 超时 12h；
- API 前缀 `/hehe-admin`（`VITE_APP_API`）；
- dev 环境 CORS：后端白名单须包含 `http://localhost:8001` / `127.0.0.1:8001`；
- 导出走 `window.location.href` 拼 query + token（后端导出接口只认 query 传参）。

## 6. 本地开发

```bash
npm run dev        # vite 开发服务器 :8001
npm run lint       # eslint --fix（pre-commit 会自动跑 lint-staged）
npm run build      # 生产构建（vite build --mode production）
```

验证标准：vue-tsc 零类型错误、eslint 零 error、build 成功（沿用重构期的三项验证基线）。
