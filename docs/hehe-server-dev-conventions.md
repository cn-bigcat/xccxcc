# hehe-server 开发规范

## 1. 总原则：先找模板，再动手

新增功能 = 找一个结构最相近的现有模块，从 controller → service → mapper → XML → 菜单权限 SQL 完整对齐一遍。统一优先于个人偏好——任何"我想换个写法"的念头，先确认现有模式确实覆盖不了。

- 简单 CRUD → 抄 `sys/params`（参数管理）
- 带数据权限 → 抄 `sys/user`（用户管理）
- 带树结构 → 抄 `sys/dept` / `sys/menu`（TreeNode + TreeUtils）
- 带缓存 → 抄 `SysParamsRedis`（参数缓存双模式）

## 2. 模块六件套（固定目录结构）

在 `io.hehe.modules.<新模块>/` 下建齐：

```
controller/  XxxController     # REST 层
service/     XxxService         # 直接实现类，不拆接口 + Impl（全项目无 Impl）
mapper/      XxxMapper          # MyBatis-Plus 接口
entity/      XxxEntity           # 继承 BaseEntity
dto/         XxxDTO             # 对外传输对象，字段带校验注解 + 分组
query/       XxxQuery            # 查询条件（GET 查询参数对象）
excel/       XxxExcel            # 仅需要导出的模块才建
```

约定：

- Entity 继承 `BaseEntity`，`id/creator/updater/createDate/updateDate` 由 `FieldMetaObjectHandler` 自动填充，**不要手动 set 这些字段**；
- 复杂 SQL 才写 XML，放 `resources/mapper/<模块名>/`；简单 CRUD 直接用 MyBatis-Plus API；
- 主键类型沿用全局 `ASSIGN_ID`（Long），前端序列化契约已处理。

## 3. Controller 规范

七个标准动作、命名、注解顺序全项目一致：

| 方法 | 路由 | 注解组合（自上而下） |
|---|---|---|
| `page` | GET `sys/xxx/page` | `@Operation` → `@Parameters` → `@SaCheckPermission` |
| `get` | GET `sys/xxx/{id}` | `@Operation` → `@SaCheckPermission` |
| `save` | POST | `@Operation` → `@LogOperation("保存")` → `@SaCheckPermission` |
| `update` | PUT | `@Operation` → `@LogOperation("修改")` → `@SaCheckPermission` |
| `delete` | DELETE | `@Operation` → `@LogOperation("删除")` → `@SaCheckPermission`（body 传 `Long[]`） |
| `export` | GET `sys/xxx/export` | `@Operation` → `@LogOperation("导出")` → `@SaCheckPermission` |

硬性细节：

- **权限标识三段式**：`sys:params:page`（模块:资源:动作），并同步在 `sys_menu` 表插入对应按钮权限记录，否则除超管外无人可访问；
- **统一返回 `Result<T>`**：读操作 `new Result<T>().ok(data)`，写操作 `new Result<>()`；禁止直接返回裸对象 / 裸 Page / Map；
- 类上 `@RestController @RequestMapping("sys/xxx") @Tag(name="...") @AllArgsConstructor`，依赖一律 `private final`，禁止字段 `@Autowired`；
- 分页接口入参用 Query 对象（`@Valid` + `@Parameters` 文档照抄格式），常量取自 `Constant.PAGE/LIMIT/ORDER_FIELD/ORDER`；
- 保存/修改入口手动调用校验：保存 `ValidatorUtils.validateEntity(dto, AddGroup.class, DefaultGroup.class)`，修改用 `UpdateGroup`；
- 删除入口 `AssertUtils.isArrayEmpty(ids, "id")`；
- Swagger 注解照抄现有格式；prod 环境文档端点已整体关闭，不影响安全。

## 4. Service 规范

- `@Service @AllArgsConstructor` 单类实现，**不建接口**；
- 写操作必须 `@Transactional(rollbackFor = Exception.class)`；
- 实体 ↔ DTO 转换一律 `ConvertUtils.sourceToTarget(...)`；
- 分页一律 `PageQueryUtils.build(query, 默认排序字段, ..., ALLOWED_ORDER_FIELDS)`：

  ```java
  private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "param_code");
  ```

  **排序字段必须白名单**，禁止把请求传入的字段名直接用于 orderBy；
- 条件构造用 `LambdaQueryWrapper` 条件重载：`wrapper.like(StrUtil.isNotBlank(q.getX()), Entity::getX, q.getX())`；
- 业务异常抛 `HeheException(ErrorCode.XXX)`，错误码不够就往 `ErrorCode` 里加；禁止 `throw RuntimeException("中文消息")`，禁止往 Result 手塞错误字符串；
- 涉及数据权限的查询，参照 SysRoleDataScope：**参数化部门 ID 列表**注入条件。

## 5. 安全红线（违反 = 破坏设计）

这些是本项目的架构决策，新代码不允许回退：

1. **SQL 只走预编译**：禁止拼接 SQL / 排序 / 表名；数据权限必须参数化部门 ID 列表。
2. **安全相关状态必须可多实例共享**：计数、锁定、会话——只能走 Redis（`RedisUtils` + `RedisKeys` 常量），且兼容 `hehe.redis.open=false` 的双模式（Redis 关闭时退化为内存实现）；禁止纯 JVM 内存方案用于安全状态。
3. **不建 token 表、不引入 Shiro/其他认证框架**：认证统一 Sa-Token；新接口默认被 `SaInterceptor` 全量拦截，不需要也不许自建登录拦截器。
4. **删除操作必须带事务 + 越权防护**：参照 `SysUserService.delete` —— 禁止删除超级管理员和当前登录用户。
5. **CORS 不许反射任意 Origin**：新前端源加入 `hehe.cors.allowed-origins` 配置白名单，禁止代码级放行。
6. **配置不硬编码**：密钥、白名单、开关进 application.yml 的 `hehe.*` 命名空间；prod 覆盖项（springdoc/druid 关闭）不要回退。
7. **公共资源不放 resources/public/**：静态文件目录会被打进 jar 且受登录拦截，文档类资源放 docs/。

## 6. 命名与注释纪律

- 类头：中文一句话职责 + `@author 你的名字` + `@since`；
- 公共方法写中文 Javadoc（@param/@return）；私有方法逻辑自明则不写；
- 前缀纪律：包名 `io.hehe.*`、配置键 `hehe.*`、Redis 键走 `RedisKeys` 常量；

## 7. 新人自查清单

- [ ] 六件套齐全，XML 在 `mapper/<模块>/` 下
- [ ] 每个写操作有 `@LogOperation` + `@SaCheckPermission` + `@Transactional`
- [ ] 排序字段进了白名单，SQL 无拼接
- [ ] 菜单/权限 SQL 已准备（三段式权限标识）
- [ ] 新增配置在 yml 且给 prod 覆盖
- [ ] 安全状态类功能实现了 Redis 双模式

## 8. 典型样板索引

| 需求 | 参照 |
|---|---|
| 最小 CRUD | `modules/sys/controller/SysParamsController` + `service/SysParamsService` |
| 数据权限 + 越权防护 | `SysUserController` / `SysUserService` / `SysRoleDataScopeService` |
| 树形结构 | `SysDeptController` / `SysMenuService`（TreeNode + TreeUtils） |
| 缓存双模式 | `SysParamsRedis` / `RedisUtils` / `RedisKeys` |
| 登录防爆破（Redis 原子） | `modules/sec/service/LoginAttemptService` |
| 定时任务 | `modules/job`（ITask 接口 + ScheduleUtils） |
| 文件上传 | `modules/oss`（OSSFactory + CloudStorageConfig） |
| Excel 导入导出 | `ExcelUtils` + `SysParamsExcel` |
