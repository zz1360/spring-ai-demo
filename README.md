# Spring AI Report Analysis Agent

第一版报表分析智能体：输入诊断对象、归因对象和诊断时间段，基于 H2 模拟数据库生成一份静态 HTML 诊断报告。

## Run

依赖下载到指定 Maven 仓库：

```bash
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository test
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository spring-boot:run
```

默认模式不需要 OpenAI API key，会使用确定性的模拟洞察。

启用真实 Spring AI：

```bash
SPRING_PROFILES_ACTIVE=ai OPENAI_API_KEY=your_api_key \
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository spring-boot:run
```

## Generate A Report

```bash
curl -X POST http://localhost:8080/api/reports/diagnosis \
  -H 'Content-Type: application/json' \
  -d '{
    "diagnosisObjectType": "customer",
    "diagnosisObjectId": "C001",
    "diagnosisObjectName": "客户A",
    "attributionObjectType": "person",
    "attributionObjectIds": ["P001", "P002"],
    "startDate": "2026-05-01",
    "endDate": "2026-05-10"
  }'
```

响应会返回 `downloadUrl` 和 `previewUrl`。HTML 文件默认保存到 `reports/`。

打开 [http://localhost:8080](http://localhost:8080) 可以查看报告任务列表，并按“报告未生成”或“报告已生成”过滤。点击“新建报告任务”可以通过页面选择诊断对象、归因对象和时间段；提交后会先创建一条“报告未生成”记录，后台生成成功后自动更新为“报告已生成”。

## API

- `POST /api/reports/diagnosis`: 生成诊断报告。
- `GET /api/reports/{reportId}/download`: 下载 HTML 文件。
- `GET /api/reports/{reportId}/preview`: 在线预览 HTML 文件。

## Pages

- `GET /`: 报告任务列表，支持 `status=PENDING` 或 `status=GENERATED` 查询。
- `GET /reports/new`: 新建报告任务表单。
- `POST /reports`: 保存报告任务并异步生成报告。
