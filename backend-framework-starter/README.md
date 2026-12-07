# backend-framework-starter 启动器

框架的一站式聚合启动器，业务项目只需引入本模块即可获得全部框架能力。

## 一、聚合依赖

| 依赖 | 说明 |
| --- | --- |
| `base-framework` | 基础框架 |
| `base-security` | 安全认证模块 |
| `base-utility` | 工具模块 |

## 二、使用方式

业务项目在 `pom.xml` 中引入即可：

```xml
<dependency>
    <groupId>com.framework.backend</groupId>
    <artifactId>backend-framework-starter</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

引入后自动获得：统一返回/异常、MyBatis-Plus、Redis、Swagger、认证鉴权、操作日志、附件、字典等全部框架能力。