# Domino 全栈 Vibe Coding 作战手册

> 目标：让任意智能体在同一标准下，快速判断功能现状、补齐缺失能力，并通过统一质量门禁交付。

## 0. 适用范围与统一约定

- 项目范围：`frontend`（Vue）、`Domino - server`（Spring Boot）、`story-animation-service`（动画分析服务）。
- 目标七项功能：
  1) 批量查询  
  2) 导出单词本  
  3) 绘本生成视频  
  4) 发音检验  
  5) 艾宾浩斯循环学习记忆  
  6) 学习奖励机制  
  7) 评论区
- 统一产出结构（新增能力都按此落地）：
  - 前端：`frontend/src/modules/<feature>/`（`api.js`、`store.js`、`components/`、`views/`、`tests/`）
  - 后端：`Domino - server/src/main/java/com/domino/modules/<feature>/`（`controller/service/repository/dto`）
  - SQL 迁移：`Domino - server/src/main/resources/migrations/`
  - E2E：`frontend/e2e/<feature>/`
  - 文档：`docs/features/<feature>.md`
- 命名规范：
  - API 路径：`/api/v1/<resource>`
  - DTO：`<Feature><Action>Request/Response`
  - 测试：`<ClassName>Test`、`<feature>.spec.ts`
- 提交规范：Conventional Commits  
  - `feat: ...`、`fix: ...`、`refactor: ...`、`test: ...`、`docs: ...`、`chore: ...`
- 质量门禁（所有功能一致）：
  - 单元+集成+E2E 覆盖率 >= 80%
  - Lighthouse（Performance/Best Practices/SEO/Accessibility）>= 90
  - PR 必须包含：设计说明、测试截图/日志、回滚方案。

---

## 1. 七项功能“已实现/未实现”判定标准 + 检测脚本

## 1.1 批量查询

### 判定标准
- 已实现：
  - 存在批量查询 API（可一次提交多个词/句）。
  - 返回逐项结果与失败项原因。
  - 前端可上传文本或粘贴多行并展示结果表格。
- 未实现：任一条件不满足。

### 检测脚本（Node）
```bash
node ./scripts/check-batch-query.mjs
```

```js
// scripts/check-batch-query.mjs
import fetch from "node-fetch";

const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const payload = { text: "apple\nbanana\npronunciation" };

const res = await fetch(`${base}/queries`, {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {})
  },
  body: JSON.stringify(payload)
});

const ok = res.ok;
const body = await res.json().catch(() => ({}));
const hasList = Array.isArray(body?.results) || Array.isArray(body?.data);
console.log(JSON.stringify({ ok, hasList, status: res.status }, null, 2));
process.exit(ok && hasList ? 0 : 1);
```

## 1.2 导出单词本

### 判定标准
- 已实现：
  - 可按用户导出历史或收藏为 CSV/Excel。
  - 导出文件包含单词、音标、释义、时间戳。
- 未实现：导出链路不通、格式缺列、导出为空。

### 检测脚本（Node）
```bash
node ./scripts/check-export-wordbook.mjs
```

```js
// scripts/check-export-wordbook.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const res = await fetch(`${base}/api/files/export/csv?userId=1`, {
  headers: token ? { Authorization: `Bearer ${token}` } : {}
});
const contentType = res.headers.get("content-type") || "";
const ok = res.ok && (contentType.includes("text/csv") || contentType.includes("octet-stream"));
console.log(JSON.stringify({ ok, status: res.status, contentType }, null, 2));
process.exit(ok ? 0 : 1);
```

## 1.3 绘本生成视频

### 判定标准
- 已实现：
  - 上传绘本文本/文件 -> 创建视频任务 -> 可轮询/订阅进度 -> 可下载结果。
  - 后端任务状态至少包含：`PENDING/RUNNING/SUCCEEDED/FAILED`。
- 未实现：缺任一关键步骤。

### 检测脚本（Node）
```bash
node ./scripts/check-picturebook-video.mjs
```

```js
// scripts/check-picturebook-video.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const token = process.env.TOKEN || "";
const create = await fetch(`${base}/api/video/jobs`, {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {})
  },
  body: JSON.stringify({ text: "A cat runs in the garden.", style: "storybook" })
});
const job = await create.json().catch(() => ({}));
const jobId = job?.jobId || job?.id;
if (!create.ok || !jobId) process.exit(1);
const status = await fetch(`${base}/api/video/jobs/${jobId}`, {
  headers: token ? { Authorization: `Bearer ${token}` } : {}
});
console.log(JSON.stringify({ createStatus: create.status, pollStatus: status.status, jobId }, null, 2));
process.exit(status.ok ? 0 : 1);
```

## 1.4 发音检验

### 判定标准
- 已实现：
  - 前端可上传音频或实时录音。
  - 后端异步评分（至少返回准确率、流利度、完整度）。
  - 评分结果可回看并写入学习记录。
- 未实现：当前项目默认视为未实现，需新增模块。

### 检测脚本（预期先失败）
```bash
node ./scripts/check-pronunciation.mjs
```

```js
// scripts/check-pronunciation.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/pronunciation/health`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
```

## 1.5 艾宾浩斯循环学习记忆

### 判定标准
- 已实现：
  - 有复习计划生成逻辑（SRS interval）。
  - 用户完成复习后可更新下次复习时间。
  - 有“今日待复习”查询接口。
- 未实现：任一机制缺失即未实现（当前默认未实现）。

### 检测脚本（预期先失败）
```bash
node ./scripts/check-srs.mjs
```

```js
// scripts/check-srs.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/srs/today?userId=1`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
```

## 1.6 学习奖励机制

### 判定标准
- 已实现：
  - 定义奖励事件（签到、连续学习、复习完成、发音达标）。
  - 奖励发放可幂等，支持重试，不重复发放。
  - 用户可查询积分/徽章流水。
- 未实现：当前默认未实现。

### 检测脚本（预期先失败）
```bash
node ./scripts/check-reward.mjs
```

```js
// scripts/check-reward.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/rewards/balance?userId=1`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
```

## 1.7 评论区

### 判定标准
- 已实现：
  - 评论 CRUD（至少新增/列表/删除）。
  - 支持内容对象关联（单词条目、视频、绘本任务）。
  - 基础风控（长度限制、敏感词、频率限制）。
- 未实现：当前默认未实现。

### 检测脚本（预期先失败）
```bash
node ./scripts/check-comments.mjs
```

```js
// scripts/check-comments.mjs
import fetch from "node-fetch";
const base = process.env.API_BASE || "http://localhost:8080";
const res = await fetch(`${base}/api/v1/comments?targetType=word&targetId=apple`);
console.log("status=", res.status);
process.exit(res.ok ? 0 : 1);
```

---

## 2. MoSCoW 优先级与 <=4 小时微任务拆分

## 2.1 优先级

- **Must**
  - 批量查询稳定化（幂等、限流、错误项回传）
  - 导出单词本（CSV/Excel 一致）
  - 绘本生成视频链路完整（任务可追踪、失败可恢复）
- **Should**
  - 发音检验（MVP：离线上传 + 异步评分）
  - 艾宾浩斯复习（最小 SRS）
- **Could**
  - 学习奖励机制（积分+徽章）
  - 评论区（基础版本）
- **Won't（当前迭代）**
  - 社区复杂运营能力（举报仲裁、推荐流）
  - 高级语音诊断（音素级可视化）  

## 2.2 微任务模板（每项 <=4 小时）

> 每个微任务都必须包含：自动化测试 + 手工走查清单。

### Must-1 批量查询稳定化

- 微任务 A（2h）：新增后端批量接口契约校验（最大条目数、去重、空值过滤）。
  - 自动化验收：`BatchQueryValidationTest` 覆盖边界（空、超长、重复）。
  - 手工走查：
    - 输入 200 条以内成功；
    - 201 条报错；
    - 重复词仅计算一次但返回映射关系。

- 微任务 B（3h）：前端批量查询结果表格 + 失败项重试按钮。
  - 自动化验收：组件测试断言失败项可单独重试。
  - 手工走查：
    - 表格展示“成功/失败/耗时”；
    - 点击重试后状态更新。

### Must-2 导出单词本

- 微任务 A（2h）：后端导出字段标准化（词、音标、释义、来源、时间）。
  - 自动化验收：导出文件快照测试。
  - 手工走查：Excel 打开不乱码，列顺序一致。

- 微任务 B（2h）：前端导出弹窗（范围选择：全部/收藏/时间区间）。
  - 自动化验收：E2E 校验下载触发。
  - 手工走查：三种范围都可下载且条数正确。

### Must-3 绘本生成视频

- 微任务 A（3h）：任务状态机统一（PENDING/RUNNING/SUCCEEDED/FAILED/CANCELLED）。
  - 自动化验收：`VideoJobStateMachineTest`。
  - 手工走查：失败任务可见错误原因。

- 微任务 B（3h）：前端进度订阅重连与回退轮询。
  - 自动化验收：WebSocket 断线 mock 后自动回退轮询。
  - 手工走查：断网恢复后进度继续刷新。

### Should-1 发音检验（MVP）

- 微任务 A（4h）：新增评分任务 API + 队列消费骨架。
  - 自动化验收：提交任务 -> 进入队列 -> 状态可查询。
  - 手工走查：上传 wav 后 10 秒内返回受理状态。

- 微任务 B（3h）：前端录音上传 + 评分结果页。
  - 自动化验收：E2E 覆盖录音上传流程（用 mock 音频）。
  - 手工走查：显示准确率、流利度、完整度三指标。

### Should-2 艾宾浩斯复习

- 微任务 A（3h）：实现 SRS interval 计算器（1,2,4,7,15,30...）。
  - 自动化验收：`SrsSchedulerTest` 参数化测试。
  - 手工走查：连续答对/答错会调整下次复习日。

- 微任务 B（2h）：今日复习列表接口 + 前端卡片页。
  - 自动化验收：`/api/v1/srs/today` 集成测试。
  - 手工走查：今日卡片数量与数据库一致。

### Could-1 奖励机制

- 微任务 A（3h）：事件驱动奖励发放（幂等键：`userId+eventType+eventId`）。
  - 自动化验收：重复事件不会重复加分。
  - 手工走查：同一复习记录重复提交仅加分一次。

### Could-2 评论区

- 微任务 A（4h）：评论基础 CRUD + 限流。
  - 自动化验收：接口鉴权与速率限制测试。
  - 手工走查：可发评论、刷新可见、本人可删。

---

## 3. 分层技术栈清单（目标态）

## 3.1 前端（Vue 主体 + MCP reactbits UI 增强）

- 框架：Vue3 + Vite + Element Plus（保留）  
- 状态管理：Pinia（按领域拆 store：`queryStore/srsStore/rewardStore`）  
- 网络层：Axios（统一拦截器 + 请求追踪 ID）  
- UI 增强（MCP reactbits）：
  - 让智能体执行：
    - “基于 reactbits 生成 Card/Timeline/Progress 交互草图”
    - “输出可迁移到 Vue 的结构化样式 token 与交互动效参数”
  - 落地策略：
    - 不强依赖 React 运行时；
    - 将 reactbits 产出转为 Vue 组件包装（`BaseCard.vue`、`BaseTimeline.vue`、`BaseProgress.vue`）；
    - 共享 Design Token：`frontend/src/theme/tokens.ts`。
- 组件封装规范：
  - 原子组件 `Base*`，业务组件 `Feature*`；
  - Props 必须有类型和默认值；
  - 所有组件暴露 `loading/error/empty` 三态。
- 性能预算（CI 强约束）：
  - Lighthouse 分数 >= 90（PWA 可选）；
  - 首屏 JS < 250KB gzip；
  - LCP < 2.5s，CLS < 0.1，INP < 200ms。

## 3.2 后端（REST + GraphQL 混合）

- REST（主写路径）：
  - 鉴权、任务提交、文件上传、导出下载。
- GraphQL（主读聚合）：
  - 学习看板、奖励汇总、复习统计（减少前端多请求）。
- 数据库选型：
  - 开发：H2（兼容当前）
  - 生产：PostgreSQL（JSONB + 索引 + 分区能力）
- 缓存策略：
  - Redis：词典结果缓存、SRS 今日队列缓存、评论热点缓存；
  - Caffeine 本地缓存用于高频只读配置。
- 文件存储（绘本视频落地）：
  - 开发：本地磁盘 `storage/`
  - 生产：S3/MinIO（对象存储）+ 预签名 URL 下载。
- 队列与异步任务：
  - 视频渲染、发音评分走消息队列（RabbitMQ/Kafka 二选一）；
  - 统一任务表：`job_id/type/status/retry_count/error_code/payload_ref`；
  - 支持重试、死信队列、告警钩子。

## 3.3 DevOps

- CI/CD：GitHub Actions
  - `lint-test.yml`：前后端 lint + unit + integration
  - `build-push.yml`：构建镜像并推送仓库
  - `deploy.yml`：蓝绿发布 + 健康检查
- 分支模型：
  - `main`（稳定）、`develop`（集成）、`feature/*`、`hotfix/*`
- 环境与密钥管理：
  - `.env.example` 仅示例；
  - 真实密钥使用 GitHub Environments/Secrets + Vault；
  - 禁止硬编码 token/secret。
- 蓝绿发布：
  - 蓝环境在线，绿环境部署并健康检查通过后切流；
  - 保留旧版本 30 分钟窗口。
- 回滚策略：
  - 一键切回蓝环境；
  - DB 向后兼容迁移（expand/contract）。

## 3.4 测试体系

- 单元测试：
  - 前端：Vitest + Vue Test Utils
  - 后端：JUnit5 + Mockito
- 集成测试：
  - SpringBootTest + Testcontainers（Postgres/Redis）
- E2E：
  - Playwright（关键用户链路）
- 覆盖率门槛：
  - 全仓 >= 80%，关键模块（鉴权、任务、支付/奖励）>= 90%
- Mock Server：
  - 使用 WireMock/Mock Service Worker；
  - 外部词典、Fal.ai、语音评分服务必须可 mock。
- 自动化发音评分基准数据集：
  - `datasets/pronunciation-benchmark/`
  - 至少包含：年龄段、口音、噪声等级、标准文本；
  - 评估指标：MAE、Pearson、通过率。

## 3.5 监控与可观测性

- 日志：
  - JSON 结构化日志 + TraceId + UserId（脱敏）
- 链路追踪：
  - OpenTelemetry + Jaeger/Tempo
- 错误上报：
  - 前端 Sentry，后端 Sentry/Prometheus Alertmanager
- 业务指标（必须落盘并可视化）：
  - 艾宾浩斯复习命中率
  - 奖励发放成功率
  - 发音评分任务成功率/平均耗时
  - 视频任务成功率/失败原因 TopN

---

## 4. 单功能 0->1 交付流程模板（必须逐步打卡）

1) 需求冻结  
2) 技术方案评审  
3) 数据结构/接口契约  
4) 测试用例评审  
5) 编码  
6) 代码评审  
7) 自动化测试  
8) 合并  
9) 构建  
10) 部署  
11) 灰度  
12) 全量  
13) 数据验证  
14) 复盘文档

### 每一步的最小交付物

- 需求冻结：`docs/features/<feature>-prd.md`
- 技术方案评审：`docs/features/<feature>-adr.md`
- 契约：`docs/contracts/<feature>.yaml`（OpenAPI/GraphQL schema）
- 用例评审：`docs/tests/<feature>-testcases.md`
- 代码阶段：PR + 设计对照清单
- 自动化测试：CI 报告链接
- 灰度/全量：发布记录 + 回滚按钮验证
- 数据验证：`docs/reports/<feature>-validation.md`
- 复盘：`docs/reports/<feature>-postmortem.md`

---

## 5. GitHub Actions 模板（可直接落地）

```yaml
name: ci
on:
  pull_request:
  push:
    branches: [main, develop]
jobs:
  frontend:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: frontend
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: "20" }
      - run: npm ci
      - run: npm run lint
      - run: npm run test -- --coverage
      - run: npm run build
  backend:
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: Domino - server
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"
      - run: ./mvnw -q test
      - run: ./mvnw -q package -DskipTests
```

---

## 6. 给智能体的执行指令模板（可复制投喂）

```md
你是该仓库的功能补全智能体，请严格执行：
1. 先运行 scripts/check-*.mjs 判定七项功能实现状态，并提交状态表。
2. 对未实现项按 MoSCoW 排序，先做 Must，再 Should，再 Could。
3. 每次只做一个 <=4h 微任务；必须先写测试再写实现。
4. 每个微任务交付：代码 + 自动化测试结果 + 手工走查记录。
5. 所有新增代码遵守目录结构、命名规范、Conventional Commits。
6. Lighthouse 分数 <90、覆盖率 <80%、或缺回滚方案，一律不得合并。
```

---

## 7. 当前项目基线判断（起始快照）

- 大概率已具备：批量查询（基础能力）、导出单词本（基础导出）、绘本生成视频（任务链路）
- 大概率未具备：发音检验、艾宾浩斯循环学习、学习奖励机制、评论区
- 建议首个冲刺目标：`Should-1 发音检验 MVP` + `Should-2 SRS 基础版`

> 注：最终以 `scripts/check-*.mjs` 运行结果为准，不以主观判断为准。

