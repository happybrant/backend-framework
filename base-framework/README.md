# base-framework 基础框架模块

框架的基础能力模块，提供统一返回、统一异常、MyBatis-Plus、Redis、Swagger、线程池等通用能力，是所有业务模块的公共依赖。

## 一、功能特性

### 1. 统一返回结构

- `ResponseData<T>`：统一返回结果对象，包含 `code` / `message` / `data` 三个字段。
- `@ResponseResult`：类或方法级注解，配合 `MyResponseBodyAdvice` 对 Controller 返回值统一封装为 `ResponseData`，业务代码无需手动包装。

### 2. 统一异常处理

- `GlobalExceptionHandler`：全局异常处理器，统一处理：
  - 业务异常 `BusinessException`（可携带自定义 `ResultCode`）；
  - 参数校验异常 `MethodArgumentNotValidException`（返回字段级错误信息）。

### 3. 结果码

- `ResultCode`：统一结果码枚举，实现 `IErrorCode`，涵盖成功、失败、未授权、资源不存在、禁止访问、登录等场景。

### 4. MyBatis-Plus 增强

- 分页插件 `PaginationInnerInterceptor`。
- 实体基类 `MyBaseEntity`：统一提供主键（UUID）、创建人/时间、更新人/时间、分页参数等公共字段。
- 分页对象 `MyPage<T>`：继承 MyBatis-Plus 的 `Page`，封装 `pageSize` / `currentPage`。

### 5. Redis 支持

- `RedisConfig`：配置 `RedisTemplate` 与 `StringRedisTemplate` 的序列化器（key 使用 String，value 使用 JSON）。
- `RedisCache`：封装常用缓存操作方法（set / get / expire 等）。

### 6. Swagger 接口文档

- 基于 springdoc-openapi 的 `Swagger3Config`，统一配置了 `x-auth-token` 请求头认证。

### 7. 其它通用能力

- 线程池：`ThreadPoolConfig` 提供 `asyncExecutor` 线程池。
- 日期时间：`LocalDateTimeGlobalConfig` 统一 `yyyy-MM-dd HH:mm:ss` 序列化格式。
- 工具类：`IpUtils`（获取客户端 IP）、`SpringBeanUtils`（获取 Spring Bean）、`RedisCache`。
- 默认配置加载：`DefaultPropertiesEnvironmentPostProcessor` 以最低优先级加载各模块 `*-default.properties`，业务项目同名配置可直接覆盖。

## 二、模块依赖

| 依赖 | 说明 |
| --- | --- |
| `spring-boot-starter-web` | Web 支持 |
| `mybatis-plus-spring-boot3-starter` | MyBatis-Plus ORM |
| `spring-boot-starter-data-redis` | Redis |
| `springdoc-openapi-starter-webmvc-ui` | Swagger 3 接口文档 |
| `spring-boot-starter-validation` | 参数校验 |
| `mysql-connector-java` | MySQL 驱动 |
| `hutool-all` / `commons-lang3` / `fastjson` | 工具类 |

## 三、配置项

默认配置位于 `framework-default.properties`（低优先级，可被业务项目覆盖）：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `mybatis-plus.configuration.log-impl` | `Slf4jImpl` | MyBatis-Plus SQL 日志走统一日志框架 |
| `logging.file.name` | `logs/app.log` | 日志输出到文件 |
| `logging.logback.rollingpolicy.*` | 见默认配置 | 日志滚动策略（按天 + 大小，保留 15 天） |

## 四、数据库初始化

建表脚本位于 `src/main/resources/sql/schema.sql`，包含用户/角色/资源、字典、附件等全部框架表。

## 五、核心类说明

| 类 | 说明 |
| --- | --- |
| `ResponseData` | 统一返回结果 |
| `MyResponseBodyAdvice` + `@ResponseResult` | 统一封装 Controller 返回值 |
| `GlobalExceptionHandler` | 全局异常处理 |
| `BusinessException` | 业务异常 |
| `ResultCode` | 结果码枚举 |
| `MyBaseEntity` | 实体基类 |
| `MyPage` | 分页对象 |
| `RedisCache` | Redis 缓存工具 |