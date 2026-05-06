# enterprise-kb-chat

技术栈：Spring Boot 3.2、Java 17、MyBatis-Plus、MySQL 8、Maven、Thymeleaf、Apache POI、PDFBox、阿里云百炼 OpenAI 兼容 API。

## 目录结构

```text
.
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java/com/xzy/kb
    │   │   ├── KbChatApplication.java
    │   │   ├── common/ResultVO.java
    │   │   ├── config
    │   │   ├── controller
    │   │   ├── entity
    │   │   ├── enums
    │   │   ├── exception
    │   │   ├── llm
    │   │   ├── mapper
    │   │   ├── parser
    │   │   ├── service
    │   │   ├── service/impl
    │   │   ├── util
    │   │   └── vo
    │   └── resources
    │       ├── application.yml
    │       ├── db/schema.sql
    │       └── templates/index.html
    └── test/java/com/example/kb
```

## 启动步骤

1. 安装 JDK 17、Maven、MySQL 8。
   确认 Maven 使用的是 Java 17：

```powershell
mvn -version
```

   如果本机有多个 JDK，可以在当前 PowerShell 会话临时指定：

```powershell
$env:JAVA_HOME="C:\Users\admin\.jdks\ms-17.0.18"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

2. 执行 `src/main/resources/db/schema.sql` 建库建表。
3. 修改 `src/main/resources/application.yml` 里的 MySQL 用户名和密码。
4. 设置阿里云百炼 API Key：

```powershell
$env:DASHSCOPE_API_KEY="你的API Key"
```

5. 启动：

```powershell
mvn spring-boot:run
```

打开 `http://localhost:8080` 可以使用最小页面。

## 编译打包

```powershell
mvn -DskipTests package
```

打包产物：

```text
target/enterprise-kb-chat-0.0.1-SNAPSHOT.jar
```

## API

- `POST /api/kb/documents/upload`，form-data 字段名：`file`
- `GET /api/kb/documents`
- `DELETE /api/kb/documents/{id}`
- `POST /api/kb/chat`

问答请求示例：

```json
{
  "question": "公司报销制度是什么？"
}
```

## 模型配置

默认使用阿里云百炼北京地域 OpenAI 兼容地址：

```yaml
llm:
  base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
  chat-model: qwen-plus
  embedding-model: text-embedding-v4
  api-key: ${DASHSCOPE_API_KEY:}
```

`llm.LlmClient` 是模型抽象接口。后续切换 OpenAI、DeepSeek、豆包时新增实现类即可。
