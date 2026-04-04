# API 文档

## 1. WebSocket 实时消息推送

### 连接信息
- **Endpoint**: `/ws`
- **Protocol**: SockJS + STOMP
- **Allowed Origins**: `*`

### 订阅主题 (Topics)

#### 视频生成任务进度
- **Topic**: `/topic/jobs/{jobId}`
- **消息格式**: JSON
  ```json
  {
    "jobId": "string",
    "status": "PENDING | RUNNING | SUCCEEDED | FAILED | CANCELED",
    "progress": 0-100,
    "message": "当前状态描述"
  }
  ```

## 2. 视频生成 API (Video Job)

### 提交任务
- **URL**: `/api/video/jobs`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "provider": "MOCK | FAL_AI",
    "seconds": 5,
    "shots": [
      {
        "imageDataUrl": "data:image/...",
        "pageText": "提示词"
      }
    ]
  }
  ```
- **Response**:
  ```json
  {
    "jobId": "unique-job-id"
  }
  ```

### 查询任务详情
- **URL**: `/api/video/jobs/{jobId}`
- **Method**: `GET`
- **Response**: 包含任务状态、进度及结果URL。
