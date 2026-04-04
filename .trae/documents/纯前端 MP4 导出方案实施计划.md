# 纯前端 MP4 导出方案 (mp4-muxer)

## 1. 依赖安装
*   安装 `mp4-muxer` 库：这是一个轻量级的 JavaScript 库，用于在浏览器中将视频帧封装为 MP4 文件。它利用了浏览器原生的 `WebCodecs` API 进行硬件加速编码。
    ```bash
    npm install mp4-muxer
    ```

## 2. 代码重构 (`AnimationPreview.vue`)
*   **移除旧逻辑**：删除 `MediaRecorder` 和 `canvas.captureStream` 相关代码。
*   **引入 Muxer**：导入 `mp4-muxer`。
*   **实现 `exportToMP4` 方法**：
    1.  **初始化 Muxer**：配置目标格式为 `mp4`，视频编码为 `avc` (H.264)，指定宽高和比特率。
    2.  **创建 VideoEncoder**：使用 `VideoEncoder` API 配置编码参数（如 30fps, 关键帧间隔等）。
    3.  **逐帧渲染与编码**：
        *   控制 Lottie 实例跳转到特定帧 (`goToAndStop`)。
        *   等待 Canvas 渲染完成。
        *   创建 `VideoFrame` 对象（从 Canvas）。
        *   将帧发送给 `VideoEncoder` 进行编码。
        *   编码后的数据块由 `Muxer` 接收并封装。
    4.  **完成与下载**：所有帧处理完毕后，调用 `muxer.finalize()`，生成 Blob 并触发下载。

## 3. 优势对比
| 特性 | 旧方案 (MediaRecorder) | **新方案 (mp4-muxer)** |
| :--- | :--- | :--- |
| **输出格式** | WebM (VP8/VP9) | **MP4 (H.264)** |
| **兼容性** | 差 (Windows 需插件) | **极好 (原生支持)** |
| **渲染方式** | 实时录制 (易掉帧/黑屏) | **逐帧合成 (画质完美)** |
| **依赖** | 无 (原生 API) | `mp4-muxer` (轻量库) |

## 4. 验证计划
*   在 Edge 和 Chrome 中分别测试导出。
*   验证生成的 `.mp4` 文件能否在 Windows 媒体播放器中直接播放。
*   检查画面是否完整，无黑屏或卡顿。
