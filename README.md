# Spring AI Report Analysis Agent

第一版报表分析智能体：输入诊断对象、归因对象和诊断时间段，基于 MySQL 中的模拟数据生成一份静态 HTML 诊断报告。

## Run

依赖下载到指定 Maven 仓库：

```bash
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository test
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository spring-boot:run
```

默认模式不需要 OpenAI API key，会使用确定性的模拟洞察。

运行环境使用 MySQL。服务器部署时先加载服务器上的 root-only 环境变量文件：

```bash
set -a
. /root/spring-ai-demo-db.env
set +a
mvn spring-boot:run
```

本地连接远程 MySQL 调试时，加载本机保存的受限调试账号：

```bash
set -a
. /Users/zhangzhuang/Documents/script/ssh/spring-ai-demo-db-dev.env
set +a
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository spring-boot:run
```

测试环境仍使用 H2 内存数据库，不依赖远程 MySQL：

```bash
mvn -Dmaven.repo.local=/Users/zhangzhuang/Documents/develop/maven_repository test
```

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

响应会返回 `downloadUrl` 和 `previewUrl`。HTML 文件默认保存到 `reports/`。MySQL 表结构会在启动时幂等初始化，已有报告任务不会因重启而被清空。MySQL 默认配置和样例数据采用补种方式写入：已有配置不会被启动脚本删除或覆盖，样例指标只在样例数据不存在时插入。

打开 [http://localhost:8080](http://localhost:8080) 可以查看报告任务列表，并按“报告未生成”或“报告已生成”过滤。点击“新建报告任务”可以通过页面选择诊断对象、归因对象和时间段；提交后会先创建一条“报告未生成”记录，后台生成成功后自动更新为“报告已生成”。

当前模拟数据支持几组差异明显的入参组合，报告模板保持一致，但标题、关键发现、指标明细和归因排名会随数据变化：

- `customer / C001 / person`: 客户A，人员归因，指标偏运营活跃、转化和异常。
- `customer / C002 / person`: 客户B，人员归因，指标偏订单、复购和客诉。
- `venue / V001 / aoi`: 一号场地，AOI 区域归因，指标偏客流、拥堵、停留和设备异常。

## API

- `POST /api/reports/diagnosis`: 生成诊断报告。
- `POST /api/reports/agent/diagnosis`: 使用报表诊断 Agent 从自然语言生成诊断报告。
- `GET /api/reports/{reportId}/download`: 下载 HTML 文件。
- `GET /api/reports/{reportId}/preview`: 在线预览 HTML 文件。

### Agent Mode

当前系统保留结构化报告接口，同时新增 Spring AI tool-calling Agent 入口。Agent 的规划是：

1. 通过工具列出可用诊断对象，避免模型臆造对象。
2. 通过工具列出归因对象类型和对象，确认归因维度。
3. 通过生成工具查询数据库、计算指标、写入 HTML 报告。
4. Agent 最终返回和普通接口一致的 `ReportGenerationResponse`。

默认 `app.ai.enabled=false` 时，Agent 入口会使用轻量规则解析器兜底，方便本地开发和自动化测试；启用 `SPRING_PROFILES_ACTIVE=ai` 且配置 `OPENAI_API_KEY` 后，会通过 Spring AI `ChatClient` 和 `@Tool` 工具调用完成上述流程。

示例：

```bash
curl -X POST http://localhost:8080/api/reports/agent/diagnosis \
  -H 'Content-Type: application/json' \
  -d '{
    "message": "请生成客户B在2026-05-01到2026-05-10按人员归因的诊断报告"
  }'
```

## Pages

- `GET /`: 报告任务列表，支持 `status=PENDING` 或 `status=GENERATED` 查询。
- `GET /reports/new`: 新建报告任务表单。
- `POST /reports`: 保存报告任务并异步生成报告。
