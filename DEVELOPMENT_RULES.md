# 第一版开发规则

1. **密钥不落代码**：API Key 只从 `application.yml` 的占位符或环境变量读取，代码、SQL、README 不写真实密钥。
2. **统一返回结构**：所有 REST 接口统一返回 `ResultVO`，业务错误抛 `BusinessException`，由全局异常处理器转换。
3. **Controller 保持薄层**：Controller 只负责接收参数、调用 Service、返回结果，不写解析、向量、模型调用等业务细节。
4. **Service 承载业务流程**：上传、删除、异步解析、切块、embedding、检索、prompt 拼接、chat 调用都放在 Service 层。
5. **MyBatis-Plus 优先**：Mapper 继承 `BaseMapper`，常规 CRUD 使用 MyBatis-Plus，不写不必要的 XML。
6. **模型调用可替换**：所有大模型调用必须通过 `LlmClient` 抽象接口，默认实现阿里云百炼 OpenAI 兼容接口，后续可新增 OpenAI、DeepSeek、豆包实现。
7. **解析器可扩展**：PDF、Word、Excel 分别实现 `DocumentParser`，按文件扩展名选择解析器，后续新增格式不影响主流程。
8. **第一版向量检索简单可运行**：embedding 向量先以 JSON 存 MySQL，问答时 Java 内计算余弦相似度 top 5；后续替换 Milvus 或 pgvector 时只改检索实现。
9. **中文注释规则**：核心类、核心方法、复杂流程块加中文注释；getter/setter、简单字段赋值不加机械注释。
10. **异步索引可观测**：上传后立即返回文档记录，后台解析失败时更新文档状态和错误信息。
11. **文件删除尽力而为**：删除文档时先删数据库关联数据，再尽量删除本地文件；文件不存在不阻断接口成功。
12. **最小可运行优先**：第一版不引入登录、权限、审计、分布式任务，先保证单机闭环跑通。
