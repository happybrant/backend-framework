# base-utility 工具模块

提供附件管理与字典管理等通用工具能力。

## 一、附件管理（attachment）

### 功能

- 文件上传、下载。
- 支持两种存储方式，通过配置项切换：
  - 本地存储：`LocalFileOperator`；
  - MinIO 对象存储：`MinIoFileOperator`。

### 接口

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/utility/attachment/upload` | POST | 附件上传（`multipart/form-data`，参数 `file`） |
| `/utility/attachment/download` | GET | 附件下载（参数 `attachmentId`） |

## 二、字典管理（dict）

### 功能

- 字典的新增、修改、删除、分页查询。
- 按字典编码查询树形字典。
- `@DicSet` 注解：标记实体字段为字典集，JSON 序列化时附带字典信息。

### 接口

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/utility/dict/add` | POST | 新增字典 |
| `/utility/dict/update` | POST | 修改字典 |
| `/utility/dict/delete` | POST | 批量删除字典 |
| `/utility/dict/pageList` | POST | 分页查询字典 |
| `/utility/dict/getOne/{id}` | GET | 查询单条字典 |
| `/utility/dict/listByCode/{code}` | GET | 按编码查询树形字典 |

## 三、配置项

默认配置位于 `utility-default.properties`（低优先级，可被业务项目覆盖）：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `spring.servlet.multipart.max-file-size` | `200MB` | 上传文件大小限制 |
| `spring.servlet.multipart.max-request-size` | `200MB` | 上传请求大小限制 |
| `base.utility.file.operator` | `localFileOperator` | 文件操作实现（`localFileOperator` / `minIoFileOperator`） |
| `base.utility.file.dir` | `c:/upload` | 本地存储目录（`LocalFileOperator` 使用） |
| `minio.bucketName` | `framework` | MinIO 桶名称 |
| `minio.endpoint` | 见默认配置 | MinIO 服务地址 |
| `minio.accessKey` | 见默认配置 | MinIO 访问密钥 |
| `minio.secretKey` | 见默认配置 | MinIO 密钥 |

## 四、模块依赖

| 依赖 | 说明 |
| --- | --- |
| `base-framework` | 基础框架 |

> 附件相关表 `utility_attachment`、字典表 `utility_dict` 的建表语句见 `base-framework/src/main/resources/sql/schema.sql`。