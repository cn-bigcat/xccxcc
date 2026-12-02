### 项目说明

hehe-server 是一套轻量级权限管理系统，采用前后端分离架构，用于快速搭建管理后台的通用底座。

后端基于 Spring Boot 4.x、Sa-Token、MyBatis-Plus，前端（hehe-webui）基于 Vue 3、TypeScript、Element Plus、Pinia 与 Vite。

### 开源声明

本项目是基于开源项目 [renren-security](https://gitee.com/renrenio/renren-security)（[人人开源](https://www.renren.io/)，Apache-2.0 协议）二次开发演进而来，主要变更包括：包名与品牌重塑、Shiro 替换为 Sa-Token、Service 分层重构、统一响应体与分页查询重写、前端 store/http/hooks/路由守卫全链路类型化改造等。原项目版权归 renren-security 原作者所有，本项目随附的 `LICENSE` 即其原始 Apache-2.0 协议文本。商用请遵守 Apache-2.0（保留协议与版权声明、不得使用"renren/人人开源"名义营销）。

### 核心特性

- **登录鉴权**：基于 Sa-Token 的会话管理，token 经请求头传递，默认 12 小时有效；登录失败连续 5 次锁定 15 分钟
- **权限模型**：用户-角色-菜单三级授权，按钮级权限通过注解 `@SaCheckPermission` 声明
- **数据权限**：按部门维度收敛数据可见范围（本部门 / 本部门及子部门 / 自定义部门 / 仅本人），以部门 ID 列表参数化下发，与 SQL 解耦
- **常用后台能力**：用户、角色、部门、菜单、字典、参数管理，登录/操作/异常三类审计日志，OSS 云存储（七牛/阿里/腾讯），Quartz 动态定时任务
- **工程化**：统一响应体（record 实现）、全局异常处理、i18n、多数据库方言（MySQL/Oracle/PostgreSQL/SQL Server/达梦）、OpenAPI 文档（springdoc）

### 模块结构

```
hehe-server
├── hehe-common    通用层：响应体、异常、校验、XSS 过滤、Redis 封装、分页查询基类
└── hehe-admin     应用层：sec（认证）、sys（系统管理）、log（审计）、oss（对象存储）、job（定时任务）
```

父 POM 聚合构建并管理共用依赖的版本；各子模块在自己的 `dependencies` 中声明所需依赖。数据库驱动、连接池和 OpenAPI UI 由 `hehe-admin` 引入，不随 `hehe-common` 传递。

`sec` 管理登录与会话，通过 `sys` 的 `SysAuthorizationService` 查询权限、角色和部门范围，不直接访问 `sys` 的 Mapper。`sys` 不引用 `sec`：需要当前身份的控制器通过 `CurrentActor` 获取操作者，再显式传给业务服务。新增功能沿用这个方向，不要从请求参数接收操作者的权限标志。

独立业务模块只需依赖 `hehe-common` 即可使用 `io.hehe.common.security.CurrentActor`；运行时由 `hehe-admin` 中的 `SessionCurrentActor` 提供 Sa-Token 会话实现。

### 快速开始

1. 准备 MySQL 8+，执行 `hehe-admin/db/mysql.sql` 初始化库表（其他方言脚本在同目录）
2. 修改 `hehe-admin/src/main/resources/application-dev.yml` 中的数据库连接
3. 启动：

```shell
cd hehe-server
mvn spring-boot:run -pl hehe-admin
```

4. 默认服务地址：`http://localhost:8080/hehe-admin`，接口文档见 `/doc.html`（需在配置中开启 knife4j）
5. 默认账号：`admin / admin`

### 配置要点

| 配置 | 说明 |
|---|---|
| `hehe.redis.open` | 是否启用 Redis（false 时验证码走本地缓存、参数缓存自动降级，Sa-Token 用内存会话；true 时 Sa-Token 会话持久化到 Redis，重启不丢、支持多实例） |
| `hehe.cors.allowed-origins` | 跨域来源白名单，为空则不放行跨域 |
| `sa-token.timeout` | 登录态有效期（秒） |
| `spring.datasource.druid.stat-view-servlet.enabled` | Druid 监控台，默认关闭 |

### 安全基线

- 密码使用 BCrypt 存储（spring-security-crypto）
- 请求参数与 JSON 请求体经过 XSS 白名单清洗
- CORS 仅放行显式配置的来源
- 排序字段白名单 + SQL 参数化，杜绝注入

### 前端

管理界面见 [hehe-webui](../hehe-webui)，与后端通过 REST API 交互，token 放置于 `token` 请求头。
