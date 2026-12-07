# base-security 安全认证模块

基于 Spring Security 的安全认证与权限管理模块，内置 RBAC（用户-角色-资源）权限模型、登录认证、Redis 会话共享、操作日志记录等能力，业务项目引入后开箱即用。

## 一、功能特性

### 1. 用户认证

- 账号密码登录，登录参数为 `account` / `password`。
- 登录接口同时兼容 `application/x-www-form-urlencoded` 表单与 `application/json` 两种请求格式（由自定义登录过滤器 `MyLoginFilter` 实现）。
- 密码采用 BCrypt 加密存储。
- 支持密码强度校验，校验正则可通过配置项自定义。
- 新增用户未传密码时，自动使用配置的默认密码。
- 会话基于 Redis 共享（spring-session-data-redis），并通过请求头 `X-Auth-Token` 解析 session id，支持分布式会话。

### 2. 权限管理（RBAC）

- 采用「用户 - 角色 - 资源」三级权限模型：
  - 用户与角色：多对多，关联表 `security_user_role_rel`；
  - 角色与资源：多对多，授权表 `security_authorization`。
- 用户最终权限 = 角色权限（`ROLE_角色编码`）+ 资源权限（资源编码），由自定义 `UserDetailsService` 统一加载。
- 支持方法级权限控制，例如：`@PreAuthorize("hasAuthority('ROLE_admin')")`。

### 3. 操作日志

- 通过 `@Log` 注解 + AOP 切面自动记录操作日志，业务代码零侵入。
- 注解的 `value` 支持 SpEL 表达式，可动态生成操作描述。
- 自动记录：操作内容、模块、请求 IP、User-Agent、操作人、执行耗时、执行结果（成功/失败）、失败原因。
- 提供日志分页查询接口。

### 4. 统一认证/授权异常处理

- 未登录访问受限资源：由 `MyAuthenticationEntryPoint` 统一处理，路由不存在返回 404、未认证返回 401。
- 已登录但无权限：由 `MyAccessDeniedHandler` 返回 403。
- 登录成功、登录失败、登出成功均有自定义处理，统一返回 JSON 结果。

## 二、数据模型

| 表名 | 说明 |
| --- | --- |
| `security_user` | 用户表 |
| `security_role` | 角色表 |
| `security_resource` | 资源表 |
| `security_user_role_rel` | 用户-角色关联表 |
| `security_authorization` | 角色-资源授权表 |
| `security_log` | 操作日志表 |

建表脚本见 `base-framework/src/main/resources/sql/schema.sql`。

## 三、模块依赖

| 依赖 | 说明 |
| --- | --- |
| `base-framework` | 基础框架（统一返回、异常处理、MyBatis-Plus、Redis、Swagger 等） |
| `base-utility` | 工具模块（附件、字典等） |
| `spring-boot-starter-security` | Spring Security |
| `spring-session-data-redis` | 基于 Redis 的会话共享 |
| `spring-boot-starter-aop` | AOP 支持（操作日志切面） |

## 四、配置项

默认配置位于 `security-default.properties`，业务项目可在自己的 `application.properties` 中覆盖同名配置：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `base.security.default.pwd` | `User@6375` | 新增用户未传密码时的默认密码 |
| `base.security.login.password.regexp` | 见默认配置 | 密码强度校验正则 |
| `base.security.permit.urls` | 空 | 额外放行的匿名访问 URL，多个以逗号分隔 |
| `base.security.login.url` | `/security/user/login` | 登录处理地址 |

> 默认密码强度规则：8~16 位，必须同时包含大小写字母、数字和特殊字符。

## 五、接口清单

### 用户管理（`/security/user`）

| 接口 | 方法 | 说明 | 权限 |
| --- | --- | --- | --- |
| `/login` | POST | 用户登录（由 Spring Security 处理） | 匿名 |
| `/logout` | POST | 用户登出 | 登录用户 |
| `/pageList` | POST | 分页查询用户 | 登录用户 |
| `/getOne` | POST | 查询单条用户 | 登录用户 |
| `/add` | POST | 新增用户 | `ROLE_admin` |
| `/update` | POST | 修改用户信息 | 登录用户 |
| `/updatePwd` | POST | 修改本人密码 | 登录用户 |
| `/resetPwd` | POST | 重置用户密码 | `ROLE_admin` |
| `/active` | POST | 启用用户 | `ROLE_admin` |
| `/disabled` | POST | 停用用户 | `ROLE_admin` |
| `/listUserByRole` | POST | 查询角色下的用户 | 登录用户 |
| `/bindUserRole` | POST | 绑定用户下的角色 | 登录用户 |
| `/bindRoleUser` | POST | 绑定角色下的用户 | 登录用户 |

### 角色管理（`/security/role`）

| 接口 | 方法 | 说明 | 权限 |
| --- | --- | --- | --- |
| `/add` | POST | 新增角色 | `ROLE_admin` |
| `/update` | POST | 修改角色 | `ROLE_admin` |
| `/delete` | POST | 批量删除角色 | `ROLE_admin` |
| `/active` | POST | 启用角色 | `ROLE_admin` |
| `/disabled` | POST | 停用角色 | `ROLE_admin` |
| `/bindRoleResource` | POST | 绑定角色下的资源 | 登录用户 |

### 资源管理（`/security/resource`）

| 接口 | 方法 | 说明 | 权限 |
| --- | --- | --- | --- |
| `/add` | POST | 新增资源 | `ROLE_admin` |
| `/update` | POST | 修改资源 | `ROLE_admin` |
| `/delete` | POST | 批量删除资源 | `ROLE_admin` |
| `/active` | POST | 启用资源 | `ROLE_admin` |
| `/disabled` | POST | 停用资源 | `ROLE_admin` |

### 日志管理（`/security/log`）

| 接口 | 方法 | 说明 | 权限 |
| --- | --- | --- | --- |
| `/pageList` | POST | 分页查询操作日志 | 登录用户 |

> 说明：登录/登出接口在 Controller 中为空实现，实际由 Spring Security 的认证过滤器处理，Controller 方法仅用于生成 Swagger 接口文档。

## 六、快速接入

1. 在业务项目 `pom.xml` 中引入 `backend-framework-starter`（或直接引入 `base-security`）。
2. 执行 `base-framework/src/main/resources/sql/schema.sql` 初始化数据库表。
3. 按需在业务项目 `application.properties` 中覆盖 `base.security.*` 配置。
4. 在 Controller 方法上使用 `@PreAuthorize` 控制接口权限、使用 `@Log` 记录操作日志。
5. 获取当前登录用户可使用 `SecurityUtils.getCurrentUser()`。

## 七、认证流程

1. 前端调用 `/security/user/login`，携带 `account`、`password` 登录。
2. 登录成功返回统一 JSON 结果（`ResponseData<User>`，包含用户信息）；登录失败返回 403 及具体失败原因。
3. 后续请求通过请求头 `X-Auth-Token` 传递 session id，服务端从 Redis 会话中恢复登录态。
4. 未登录访问受限资源返回 401，已登录但无权限返回 403。