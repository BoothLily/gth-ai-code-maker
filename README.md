# GTH AI Code Maker

**GTH AI Code Maker** 是一款基于大语言模型的 AI 应用生成平台。用户只需用自然语言描述需求，系统即可自动生成可预览、可迭代、可部署的 Web 应用，并支持一键发布与代码下载。

项目采用前后端分离架构：后端负责 AI 编排、代码生成与部署；前端提供对话式创作界面与管理后台。

---

## 功能特性

### 核心能力

- **对话式生成**：在聊天界面中输入需求，AI 以 SSE 流式返回生成过程与结果。
- **智能生成模式路由**：创建应用时，由 AI 根据初始 Prompt 自动选择最合适的代码生成类型。
- **多种生成模式**：
  - **原生 HTML 模式**：单页 HTML 应用，适合简单展示页。
  - **原生多文件模式**：HTML + CSS + JS 等多文件结构。
  - **Vue 工程模式**：完整 Vue 项目，支持构建后部署。
- **可视化迭代**：在预览区点选页面元素，将选中元素信息带入对话，实现「指哪改哪」的增量修改。
- **一键部署**：将生成产物发布到本地部署目录，获得可访问的部署链接。
- **代码下载**：支持将应用源码打包下载。
- **应用广场**：展示精选应用与个人应用列表。

### AI 与工作流

- 基于 **LangChain4j** 封装多模型对话、工具调用与流式输出。
- 基于 **LangGraph4j** 编排代码生成工作流，包含：
  - 图片资源收集（内容图、插画、架构图、Logo 等）
  - Prompt 增强
  - 代码生成与质量检查
  - Vue 项目构建（按需）
- AI **工具集**：文件读写、目录浏览、内容修改、任务退出等，支撑 Agent 式自主编码。
- **输入安全护栏**、**限流**、**对话记忆**（Redis）等工程化能力。

### 平台能力

- 用户注册 / 登录（Session + Redis）
- 应用与对话历史管理
- 管理员后台：用户管理、应用管理、对话管理
- 部署后自动网页截图并更新应用封面（Selenium）
- 对象存储（腾讯云 COS）用于静态资源
- 接口文档：Knife4j（Swagger 中文版）

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21、Spring Boot 3.5、MyBatis-Flex、MySQL |
| AI | LangChain4j、LangGraph4j、OpenAI 兼容 API、阿里云 DashScope |
| 缓存 / 会话 | Redis、Spring Session、Caffeine、Redisson |
| 前端 | Vue 3、TypeScript、Vite 7、Ant Design Vue、Pinia、Vue Router |
| 其他 | Knife4j、Hutool、腾讯云 COS、Selenium |

---

## 项目结构

```
gth-ai-code-maker/
├── src/                              # 后端源码（Spring Boot）
│   └── main/java/com/gth/gthaicodemaker/
│       ├── ai/                       # AI 服务、工具、护栏
│       ├── controller/               # REST 接口
│       ├── core/                     # 代码解析、保存、流式处理
│       ├── langgraph4j/              # 工作流与图片收集节点
│       ├── service/                  # 业务逻辑
│       └── ...
├── src/main/resources/
│   ├── application.yml               # 公共配置
│   └── prompt/                       # AI 系统提示词
├── gth-ai-code-maker-frontend/       # 前端工程（Vue 3）
│   └── src/
│       ├── pages/                    # 页面（首页、对话、管理后台等）
│       ├── api/                      # 接口封装（可由 OpenAPI 生成）
│       └── components/
├── sql/
│   └── create_table.sql              # 数据库初始化脚本
└── pom.xml
```

---

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+
- Node.js 18+（推荐 22）
- MySQL 8+
- Redis 6+
- 可访问的 **OpenAI 兼容大模型 API**（或按项目配置使用其他模型）
- （可选）腾讯云 COS 账号，用于封面上传等
- （可选）Chrome / Chromium，供 Selenium 截图使用

### 1. 初始化数据库

执行 `sql/create_table.sql` 创建数据库与表（默认库名：`ai_cdoe_maker`）。

```bash
mysql -u root -p < sql/create_table.sql
```

### 2. 配置后端

在 `src/main/resources/` 下新建 **`application-dev.yml`**（该文件已在 `.gitignore` 中，需自行创建），至少配置：

- `spring.datasource`：MySQL 连接
- `spring.data.redis`：Redis 连接
- `langchain4j.open-ai.streaming-chat-model`：主对话 / 代码生成模型
- `langchain4j.open-ai.reasoning-streaming-chat-model`：推理模型（按需）
- `langchain4j.open-ai.routing-chat-model`：生成类型路由模型
- `cos.client`：腾讯云 COS（若使用封面上传等功能）

配置示例（请替换为真实值）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_cdoe_maker?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password:
      database: 0

langchain4j:
  open-ai:
    streaming-chat-model:
      base-url: https://api.openai.com/v1
      api-key: your-api-key
      model-name: gpt-4o
      max-tokens: 8192
      temperature: 0.7
    reasoning-streaming-chat-model:
      base-url: https://api.openai.com/v1
      api-key: your-api-key
      model-name: o1-mini
    routing-chat-model:
      base-url: https://api.openai.com/v1
      api-key: your-api-key
      model-name: gpt-4o-mini

cos:
  client:
    host: https://your-bucket.cos.region.myqcloud.com
    secret-id: your-secret-id
    secret-key: your-secret-key
    region: ap-guangzhou
    bucket: your-bucket
```

### 3. 启动后端

```bash
# 在项目根目录
./mvnw spring-boot:run
# Windows 可使用
mvnw.cmd spring-boot:run
```

- 服务地址：`http://localhost:8080/api`
- API 文档：`http://localhost:8080/api/doc.html`（Knife4j）

### 4. 启动前端

```bash
cd gth-ai-code-maker-frontend
npm install
npm run dev
```

前端开发服务器默认通过 Vite 代理将 `/api` 转发到 `http://localhost:8080`。

环境变量可参考 `gth-ai-code-maker-frontend/src/config/env.example.ts`，或在 `gth-ai-code-maker-frontend/.env.development` 中配置：

```env
VITE_DEPLOY_DOMAIN=http://localhost
VITE_API_BASE_URL=/api
```

### 5. 使用流程

1. 注册并登录账号。
2. 在首页输入应用描述，创建应用。
3. 进入 **应用对话页**，与 AI 交互生成或修改代码。
4. 在右侧预览区查看效果；可点选元素进行定向修改。
5. 满意后点击 **部署应用**，获取访问链接；或通过 **下载代码** 获取源码。

---

## 代码生成产物目录

生成与部署的本地目录（可在 `AppConstant` 中查看）：

| 目录 | 说明 |
|------|------|
| `tmp/code_output/` | AI 生成的源码（按 `{类型}_{appId}` 分目录） |
| `tmp/code_deploy/` | 已部署的静态站点（按 `deployKey` 分目录） |

部署访问地址格式：`{CODE_DEPLOY_HOST}/{deployKey}/`（开发环境默认为 `http://localhost/{deployKey}/`）。

---

## 前端页面说明

| 路径 | 说明 |
|------|------|
| `/` | 首页：创建应用、我的应用、精选应用 |
| `/user/login`、`/user/register` | 登录 / 注册 |
| `/app/chat/:id` | 应用对话与预览、部署 |
| `/app/edit/:id` | 编辑应用信息 |
| `/admin/userManage` | 用户管理（管理员） |
| `/admin/appManage` | 应用管理（管理员） |
| `/admin/chatManage` | 对话管理（管理员） |

---

## 开发说明

### 重新生成前端 API 类型

后端接口变更后，可在前端目录执行：

```bash
npm run openapi2ts
```

### MyBatis 代码生成

修改表结构后，可运行 `MyBatisCodeGenerator`（需已配置 `application-dev.yml`）。

### 运行测试

```bash
./mvnw test
```

---

## 注意事项

1. **`application-dev.yml` / `application-prod.yml` 不会提交到 Git**，部署前请自行准备配置文件并妥善保管 API Key、数据库密码等敏感信息。
2. **Vue 工程模式** 部署前会在服务端执行构建，请确保运行环境已安装 Node.js 与 npm。
3. AI 生成与部署依赖外部服务（大模型、Redis、MySQL 等），请保证网络与配额可用。
4. `tmp/` 目录用于存放生成代码与部署产物，已在 `.gitignore` 中忽略。

---

## 许可证

本项目为学习与实战用途。使用第三方 AI 服务、云存储等资源时，请遵守相应服务商的使用条款。
