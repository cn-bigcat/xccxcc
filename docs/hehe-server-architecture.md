# hehe-server 系统架构

> 禾禾管理系统服务端。基于 Spring Boot 4.0.5 的模块化单体，共 2 个 Maven 模块、5 个业务包，
> 认证采用 Sa-Token，数据访问采用 MyBatis-Plus，支持 5 种数据库切换。
> 本文档基于 5.5.0 版本源码整理。

## 1. 总体架构

![hehe-server 整体架构](hehe-server-architecture.svg)

## 2. 工程结构

| Maven 模块 | 打包 | 说明 |
|---|---|---|
| hehe-server | pom | 父工程，Spring Boot 4.0.5 / Java 17，统一管理依赖版本 |
| hehe-admin | jar | 可执行应用，入口 `io.hehe.AdminApplication`，同时继承 `SpringBootServletInitializer` 兼容 war 部署 |
| hehe-common | jar | 无业务的基础库，被 admin 依赖 |

### 2.1 技术栈

| 领域 | 选型 |
|---|---|
| 框架 | Spring Boot 4.0.5（Web MVC、Validation、AOP、Data Redis） |
| 认证 | Sa-Token 1.44.0（spring-boot3-starter + redis-jackson） |
| 密码 | spring-security-crypto（BCrypt） |
| ORM | MyBatis-Plus 3.5.16 + mybatis-plus-jsqlparser |
| 连接池 | Druid 1.2.28（druid-spring-boot-4-starter） |
| 数据库 | MySQL（默认）/ Oracle / SQLServer / PostgreSQL / 达梦 8 |
| 缓存 | Redis（Lettuce，`hehe.redis.open` 条件启用） |
| 定时任务 | Quartz 2.5.2 |
| 文件存储 | 七牛 / 阿里云 OSS / 腾讯云 COS（OSSFactory 工厂切换） |
| Excel | EasyExcel 3.2.1 |
| 验证码 | easy-captcha 1.6.2 |
| API 文档 | SpringDoc + Knife4j（prod 关闭） |
| 工具库 | Hutool 5.8.43、Jsoup（XSS 清洗）、Lombok |

### 2.2 包结构

```
hehe-admin
├── io.hehe.admin                  # 横切层
│   ├── annotation/LogOperation    #   操作日志注解
│   ├── aspect/LogOperationAspect  #   操作日志切面
│   ├── config/                    #   MybatisPlusConfig、SwaggerConfig
│   ├── exception/                 #   HeheExceptionHandler 全局异常
│   ├── handler/FieldMetaObjectHandler  # 审计字段自动填充
│   ├── utils/ExcelUtils           #   Excel 导入导出
│   └── validator/group            #   OSS 云厂商分组校验
├── io.hehe.modules
│   ├── sec/                       # 认证安全（见 §3）
│   ├── sys/                       # 用户/角色/菜单/部门/字典/参数 + 数据权限
│   ├── log/                       # 登录/操作/异常三类审计日志
│   ├── job/                       # Quartz 定时任务
│   └── oss/                       # 文件存储（cloud/ 三厂商 + OSSFactory）
├── resources/
│   ├── mapper/{job,log,oss,sys}/  # MyBatis XML（按模块组织）
│   └── application{,-dev,-test,-prod}.yml
└── db/                            # 5 套数据库 DDL（mysql/oracle/sqlserver/postgresql/dm8）

hehe-common
├── entity/BaseEntity              # id/creator/updater/dates 基类
├── utils/Result                   # 统一响应封装
├── exception/                     # HeheException、ErrorCode、ExceptionUtils
├── query/PageQuery                # 分页参数 + PageQueryUtils
├── redis/                         # RedisConfig、RedisUtils、RedisKeys
├── xss/                           # XssFilter + HttpServletRequestWrapper + Jsoup 清洗
├── validator/                     # AssertUtils、ValidatorUtils、校验分组
└── utils/                         # ConvertUtils、TreeUtils、JsonUtils、IpUtils 等
```

## 3. 认证与授权（modules/sec）

登录链路（POST /login）：

![登录认证链路](hehe-server-login-flow.svg)

关键组件：

| 类 | 职责 |
|---|---|
| `SaTokenConfig` | `SaInterceptor` 拦截 `/**`，放行 /login、/captcha、swagger 资源等白名单 |
| `SaTokenDaoConfig` | 条件装配：`hehe.redis.open=true` 时注册 Sa-Token Redis 会话 DAO（排除官方无条件自动装配） |
| `StpInterfaceImpl` | Sa-Token 权限/角色供给，从数据库读取（多角色 join 已 distinct 去重） |
| `LoginAttemptService` | 登录防爆破：Redis 模式（INCR + TTL 锁定键）跨实例共享；内存模式仅单实例开发用 |
| `SysAuthorizationService`（modules/sys） | 为认证模块提供菜单权限、角色和部门范围查询，Mapper 由 sys 持有 |
| `CurrentActor` / `SessionCurrentActor` | sys 控制器通过接口获取操作者并传给业务服务；Sa-Token 会话读取实现在 sec |
| `FilterConfig` / `WebMvcConfig` / `HeheCorsProperties` | XSS/Druid 过滤器注册、CORS 白名单（配置化，禁反射任意 Origin） |

授权模型（modules/sys）：

- RBAC：用户—角色—菜单（SysRoleUser / SysRoleMenu），菜单挂按钮级权限标识；
- 数据权限：SysRoleDataScope 按角色配部门范围，service 层以参数化部门 ID 列表预编译注入查询，禁止 SQL 拼接；
- 超级管理员（SuperAdminEnum）绕过 join 直接取全量权限。

## 4. 横切机制

| 机制 | 实现 |
|---|---|
| 统一响应 | `Result` + 全局 `HeheExceptionHandler`，错误码走 `ErrorCode` + i18n（hehe-common resources/i18n） |
| 操作审计 | `@LogOperation` 注解 + AOP 切面 → sys_log_operation |
| 登录/异常审计 | 登录成败 → sys_log_login；未捕获异常 → sys_log_error |
| 审计字段 | `FieldMetaObjectHandler` 自动填充 creator/updater/createDate/updateDate |
| XSS 防护 | `XssFilter` 全局包装请求，Jsoup 清洗 |
| 参数缓存 | `SysParamsRedis`（Redis 开启时） |
| 定时任务 | Quartz `ScheduleConfig` + `JobCommandLineRunner` 启动恢复任务状态 |

## 5. 运行与部署

| 项 | 值 |
|---|---|
| 端口 / 监听地址 | 8080，仅 `127.0.0.1`（回环），对外需反向代理 |
| Context Path | `/hehe-admin` |
| Profile | dev / test / prod；prod 关闭 SpringDoc、Swagger UI、knife4j、Druid 监控台 |
| Token 契约 | 请求头 `token`，uuid，12h，同账号多端共享同一 token |
| 多实例约束 | 生产必须 `hehe.redis.open=true`（会话与登录锁定状态跨实例共享），内存模式仅限开发 |
| 数据库 | dev 默认 MySQL `localhost:3307/hehe_sec`；dev 开 Druid 监控台（带账号密码），prod 关闭 |
| CORS 白名单 | dev 放行 `http://localhost:8001` / `127.0.0.1:8001` |

## 6. 已知合规与注意点

- 项目基于 renren-security（Apache-2.0）二次开发：分发时须保留原始 LICENSE 与上游版权声明，不得以 renren 名义营销；
- MySQL 官方 JDBC 驱动为 GPL-2.0，闭源商用分发建议替换为 LGPL 的 MariaDB 驱动；
- 前端契约：token 请求头名称 `token` 不可变更（hehe-webui 依赖）。
