## 核心目标
- **把“绘本→动画视频”能力服务化**：由 Domino 后端统一编排生成任务，前端只负责提交/展示/下载。
- **充分利用 Wan2.2 的画质与动作能力**：优先采用 Wan2.2 的 I2V/T2V 能力生成镜头，再进行合成输出。
- **保持成本可控且“免费”**：不依赖付费第三方 API；采用本地/自建 GPU 节点（模型与推理链路开源）。

## 关键约束（必须先锁定）
- **硬件约束**：Wan2.2（尤其 14B MoE）对显存/吞吐要求高；生产环境需明确 GPU 型号/显存/并发上限。
- **时延约束**：视频生成是秒级到分钟级任务，必须采用异步任务模型（Job），不能走同步 HTTP。
- **一致性约束**：生成视频应尽可能保留绘本角色/画风；优先 I2V（用绘本页图做首帧/参考）而不是纯 T2V。
- **安全约束**：对外暴露的生成接口必须鉴权、限流、配额；避免被滥用导致 GPU 被打满。
- **可维护性约束**：不把 ComfyUI/Wan 的复杂依赖塞进 Domino 主进程；保持“可替换模型、可替换工作流”。

## 技术选型（折中方案的落地形态）
- **视频生成执行器**：ComfyUI（单独部署在 GPU 机器上，提供 HTTP API）。
- **生成模型**：Wan2.2（优先 I2V；若硬件不足，降级 Wan2.1 / CogVideoX-5B）。
- **Domino 后端职责**：
  - 生成任务编排（队列/并发控制/超时/重试）
  - Prompt/工作流参数组装（把绘本文本、角色描述、风格、镜头长度转为 ComfyUI workflow 输入）
  - 结果管理（输出视频存储、下载、过期清理）
- **前端职责**：
  - 提交生成请求、展示进度、预览/下载结果
  - 保留现有浏览器本地导出作为“无 GPU/离线 fallback”（现有 WebCodecs 方案可继续用）

## 总体架构设计
- **GPU 节点（ComfyUI 服务）**
  - 固化 1~2 个 workflow 模板：
    - I2V：输入绘本页图 +（可选）运动/镜头提示词 → 输出短镜头视频
    -（可选）T2V：无图情况下生成 B-roll/转场镜头
  - 输出落地到 ComfyUI output 目录或对象存储挂载目录
- **Domino 后端（Spring Boot）**
  - 新增“视频生成 Job API”（异步）
  - 新增 ComfyUI Connector（/prompt、/history、/view 等接口封装）
  - 新增 Job 存储（数据库或本地文件元数据；至少包含状态、参数、输出文件路径/URL）
- **前端（Vue）**
  - 新增“云端生成”入口：选择页/风格/时长/质量 → 提交 → 轮询状态 → 预览/下载

## 模块划分（建议）
1. **comfyui-connector 模块（后端）**
   - 负责与 ComfyUI 通信：提交 workflow、查询任务、获取输出文件。
2. **video-generation 模块（后端）**
   - Job 状态机：PENDING/RUNNING/SUCCEEDED/FAILED/CANCELED
   - 并发控制：每台 GPU 同时跑 N 个任务（配置化）
   - 超时与重试策略：可配置（例如单镜头超时、总任务超时）
3. **prompt/workflow-builder 模块（后端）**
   - 从绘本页文本/图片提取角色/场景要素，生成 I2V prompt
   - 兼容中文输入：保留中文 +（可选）内部翻译为英文 prompt（若模型对中文不稳定）
4. **frontend 云端生成 UI（前端）**
   - Job 提交、进度展示、结果预览

## 接口定义（后端对前端）
- **POST /api/video/jobs**
  - 入参：source（pdfId/pageIndex/base64ImageUrl）、pageText、style、seconds、quality、seed 等
  - 出参：jobId
- **GET /api/video/jobs/{jobId}**
  - 出参：status、progress（可粗粒度）、eta、errorMessage、resultUrl（成功时）
- **GET /api/video/jobs/{jobId}/result**
  - 直接下载 mp4（或返回可下载 URL）
- **POST /api/video/jobs/{jobId}/cancel**
  - 取消任务（尽力而为）

## ComfyUI 工作流约定（后端对 ComfyUI）
- 后端维护 workflow 模板（JSON），只替换以下变量：
  - input_image（绘本页图）
  - positive/negative prompt（含角色描述、镜头语言、风格、动作）
  - frames/fps/width/height（镜头长度与规格）
  - seed / cfg / steps（质量与一致性控制）
- 输出文件命名规则：包含 jobId，方便回溯与清理

## 分阶段实施（不含时间排期，仅里程碑）
1. **阶段 A：目标与约束固化 + POC**
   - 在 GPU 机器上跑通 ComfyUI + Wan2.2 I2V 示例 workflow
   - 选定分辨率/帧率/时长的默认组合，并确定最低硬件门槛与单镜头耗时范围
2. **阶段 B：后端 Job 化编排**
   - 增加 Job API、状态机、并发控制、超时/重试
   - 实现 ComfyUI Connector；能提交、查询并取回 output
3. **阶段 C：前端集成**
   - 新增云端生成入口（与现有本地导出并存）
   - 支持选择页/批量页（多镜头）并生成最终合成视频（可先做单镜头 MVP）
4. **阶段 D：多镜头合成与一致性增强**
   - 多页生成 → 后端合成（拼接/转场/配音可选）
   -（可选）接入现有 story-animation-service 做文本分析/角色抽取，提升 prompt 稳定性
5. **阶段 E：测试、性能评估、上线与监控**
   - 集成测试：模拟任务队列、异常、重试、取消
   - 性能评估：并发上限、GPU 利用率、平均耗时
   - 监控：健康检查、队列长度、失败率、GPU 饱和度告警

## 测试与验收标准
- 功能：单页 I2V 可生成 mp4；多页可批量生成并可下载
- 稳定性：服务异常/超时可恢复；任务状态一致
- 性能：在目标 GPU 上满足预期吞吐；有明确并发限制
- 成本：不依赖付费 API；仅硬件成本

## 文档与质量保证（不新增说明文档文件，优先复用现有机制）
- 后端：Swagger/OpenAPI 描述补齐（接口、参数、返回）
- 前端：对外 UI 文案与错误提示完善
- 代码质量：统一日志字段（jobId）、异常分层、可配置项集中管理

---
如果您确认该计划，我将从“阶段 A 的 POC（ComfyUI + Wan2.2 I2V workflow）”开始落地：先把 ComfyUI 端 workflow 参数标准化，再在 Domino 后端做 Job API 和 Connector，最后接上前端 UI。