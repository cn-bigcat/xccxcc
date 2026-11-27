# hehe-webui 开发规范

> 面向新加入的前端同学。配套阅读：[hehe-webui-architecture.md](hehe-webui-architecture.md)（架构）、[hehe-dev-conventions.md](hehe-dev-conventions.md)（后端规范）。
> 目标：新页面写出来与现有 sys/job/oss 页面"像一套东西"。
> 最小样板：`views/sys/params.vue` + `params-add-or-update.vue`（参数管理），抄它就对了。

## 1. 总原则：先找模板，再动手

- 标准列表页 + 弹窗 → 抄 `views/sys/params.vue` + `params-add-or-update.vue`
- 带数据权限选择（部门树）→ 抄 `views/sys/user.vue`
- 树形管理页 → 抄 `views/sys/menu.vue` / `dept.vue`
- 富文本 → 用 `components/wang-editor`
- 新业务组件 → 参照 `hehe-select` 的目录结构

## 2. 新增列表页的固定四步

1. **建文件**：`src/views/<模块>/xxx.vue`（列表页）+ `xxx-add-or-update.vue`（新增/修改弹窗，命名后缀固定，不叫 dialog/form）；
2. **配 useView**：列表页 `<script setup>` 里只写配置，不写业务逻辑：

   ```ts
   const state = useView({
     getDataListURL: "/sys/xxx/page",
     getDataListIsPage: true,
     deleteURL: "/sys/xxx",
     deleteIsBatch: true,
     dataForm: { /* 查询条件 */ }
   });
   ```

3. **路由自动接入**：文件路径 = 路由 path（下划线转横线），由后端菜单数据驱动注册，**不要手写路由表**；后端菜单表里配上 `sys/xxx` 菜单和按钮权限；
4. **按钮挂权限**：`v-if="state.hasPermission('sys:xxx:save')"`，权限标识与后端三段式一致。

模板结构固定：查询表单（`el-form :model="state.dataForm"`）→ 表格（`el-table :data="state.dataList"`）→ 分页（`el-pagination`）→ 弹窗组件（`<add-or-update ref @refreshDataList="state.getDataList">`）。

## 3. 数据交互规范

- **只用 `baseService`**（`src/service/baseService.ts`），禁止直接 import axios、禁止自建 fetch 封装；
- 泛型取数：`baseService.get<PageResult<Xxx>>(...)`，返回 `IHttpResponse<T>`；
- **错误不用自己 catch 弹错**——拦截器已统一 `ElMessage.error` 并 reject，业务代码只在需要额外处理时才 catch；
- 不要手工处理 token：请求层自动注入，登录/登出走 `cache.ts`；
- 导出用 `state.exportHandle()`（token 随 URL 下发），不要自己拼下载逻辑；
- **Long 精度契约**：后端所有 Long（含 id）序列化为字符串，拿 id 直接当 string 用；`total` 由 useView 转回数字，不要重复处理。

## 4. 状态与路由规范

- 全局状态只进 `useAppStore`（扁平 state + `$patch`/直接赋值），**禁止新建第二个 store**、禁止把组件私有状态提进全局；
- 组件内状态用 `ref/reactive` + `<script setup>`，不用 Options API；
- 事件总线走 `utils/emits`（mitt）+ `EMitt` 枚举，不要自造 event 名字符串；
- 路由守卫逻辑集中在 `router/index.ts`，页面上不要写导航拦截类逻辑。

## 5. 组件规范

- 新业务组件目录结构照抄 `hehe-select`：`hehe-<name>/index.ts`（导出）+ `src/hehe-<name>.vue`（实现）；
- 组件命名前缀 `hehe-`，**禁止出现 renren/rr/ren- 类命名**（视为事故）；
- 通用下拉/树选择优先复用 `hehe-select`、`hehe-dept-tree`、`hehe-region-tree`、`hehe-radio-group`，不要重复造轮子；
- 图标走 `assets/icons/svg` + `svg-icon` 组件，不引第三方图标库。

## 6. 样式与主题规范

- **改主题色只改 `constants/config.ts` 的 `themeSetting.themeColor`**，一处配置自动派生全套色阶；不要在页面里写死 Element Plus 覆盖色；
- `assets/theme/` 与 `utils/theme.ts` 的皮肤层不要动，除非做整套视觉改版；
- 布局类样式集中在 `layout/` 与 `assets/css/`，业务页只写本页 scoped 样式；
- 响应式断点沿用 `assets/theme/mobile.less` 的既有方案。

## 7. 类型与代码风格

- 全量 TS（`<script lang="ts" setup>`），动态字典/菜单等松散对象可用 `IObject`，**业务实体要建 interface**（参照 `types/interface.ts`）；
- 不引 `any` 除非对接第三方库类型缺口；公共函数写中文 JSDoc；
- 提交前自动 lint-staged（eslint --fix）；合入标准沿用三项验证：**vue-tsc 零错误、eslint 零 error、`npm run build` 成功**；
- 依赖升级须同步跑三项验证（历史上 Element Plus / vue 生态大版本升级曾暴露类型问题）。

## 8. 红线（禁止事项）

1. 不改请求头 token 名 `token`（后端契约，改了全线断）；
2. 不自建 axios/fetch 封装、不绕过 baseService；
3. 不手写路由表、不改动态路由映射规则（`/src/views{path}.vue`）；
4. 不新建第二个 Pinia store；
5. 不绕过 useView 自造列表逻辑（分页/删除/导出全部走模板方法，特殊需求通过配置字段满足）；
6. 不在页面写死颜色覆盖主题体系；
7. 不引入 renren 时代命名与新依赖重复的组件库。

## 9. 新人自查清单

- [ ] 页面文件路径与后端菜单 path 一致（下划线转横线规则）
- [ ] useView 配置齐全：列表 URL / 删除 URL / dataForm 查询条件
- [ ] 每个写操作按钮挂了 `hasPermission` 且标识与后端一致
- [ ] 弹窗命名 `xxx-add-or-update.vue`，通过 `init(id)` + `@refreshDataList` 交互
- [ ] 无手写路由、无第二个 store、无直连 axios
- [ ] vue-tsc / eslint / build 三项验证通过
- [ ] 无 renren 残留命名

## 10. 典型样板索引

| 需求 | 参照 |
|---|---|
| 最小列表页 + 弹窗 | `views/sys/params.vue` + `params-add-or-update.vue` |
| 带部门树/角色分配的用户管理 | `views/sys/user.vue` + `user-add-or-update.vue` |
| 树形表格页 | `views/sys/menu.vue` / `views/sys/dept.vue` |
| 字典数据从表 | `views/sys/dict-data.vue` |
| 日志查询页（无弹窗） | `views/sys/log-login.vue` / `log-operation.vue` |
| 文件上传 | `views/oss/oss-upload.vue` + `components` |
| 新业务组件 | `components/hehe-select`（目录结构样板） |
