# backend-framework 后台开发框架

基于 Spring Boot 3 的多模块后台开发框架，内置统一返回/异常、MyBatis-Plus、Redis、Swagger、认证鉴权、操作日志、附件、字典等能力，业务项目引入聚合启动器即可开箱即用。

## 一、技术栈

| 技术 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.3.4 |
| MyBatis-Plus | 3.5.7 |
| Spring Security | 6.4.2 |
| springdoc-openapi（Swagger 3） | 2.6.0 |
| MySQL | 8.0.27 |
| fastjson | 2.0.51 |
| hutool | 5.8.0.M2 |
| commons-lang3 | 3.18.0 |
| lombok | 1.18.34 |

## 二、模块结构

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| `base-framework` | 基础框架（统一返回/异常、MyBatis-Plus、Redis、Swagger、线程池等） | [README](base-framework/README.md) |
| `base-security` | 安全认证（登录认证、RBAC 权限、操作日志） | [README](base-security/README.md) |
| `base-utility` | 工具模块（附件、字典） | [README](base-utility/README.md) |
| `backend-framework-starter` | 聚合启动器（一键引入全部能力） | [README](backend-framework-starter/README.md) |
| `application-backend` | 示例应用 | [README](application-backend/README.md) |

## 三、模块依赖关系

```
application-backend
    └── backend-framework-starter
            ├── base-framework
            ├── base-security（依赖 base-framework、base-utility）
            └── base-utility（依赖 base-framework）
```

## 四、快速开始

### 1. 环境要求

- JDK 17
- Maven 3.6+
- MySQL 8
- Redis

### 2. 构建

在根目录执行：

```bash
mvn clean install
```

### 3. 初始化数据库

执行 `base-framework/src/main/resources/sql/schema.sql` 初始化框架表。

### 4. 配置

在业务项目 `application.properties` 中配置数据源、Redis 等，并按需覆盖框架默认配置（框架默认配置通过 `EnvironmentPostProcessor` 以最低优先级加载，业务配置可直接覆盖）。

### 5. 启动

运行 `application-backend` 的 `Application` 主类即可启动示例应用。

## 五、接口文档

启动后访问 Swagger 接口文档地址：

```
http://xxx:xxx/swagger-ui/index.html
```