# application-backend 示例应用

框架示例应用，演示如何引入框架并启动。

## 一、依赖

仅引入 `backend-framework-starter` 聚合启动器，即可获得全部框架能力。

## 二、配置

配置位于 `application.properties`：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | `8080` | 服务端口 |
| `spring.application.name` | `application-backend` | 应用名 |
| `spring.datasource.*` | 见配置 | MySQL 数据源 |

## 三、启动方式

运行 [Application.java](src/main/java/com/framework/backend/Application.java) 的 `main` 方法即可启动。

## 四、接口文档

启动后访问：`http://localhost:8080/swagger-ui/index.html`。