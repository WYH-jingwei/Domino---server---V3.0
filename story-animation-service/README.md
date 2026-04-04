# 绘本动画生成微服务 (Story Animation Service)

## 项目简介

这是一个独立的微服务，用于将英文文本或绘本内容转换为解释句意的动画。该服务采用模块化设计，便于后续升级为完整的绘本动画服务。

## 核心功能

### 1. 文本分析模块
- 句子分割与解析
- 词性标注（POS Tagging）
- 命名实体识别（NER）
- 情感分析
- 关键词提取
- 句子复杂度计算

### 2. 动画生成模块
- 基于Lottie格式的动画生成
- 支持多种动画风格（卡通、写实、极简、教育）
- 可配置动画质量和帧率
- 自动生成背景、角色和动作

### 3. 文本-动画对齐融合算法
- 基于语义的句子对齐
- 单词级别的动画动作映射
- 置信度评估
- 对齐优化建议

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                    API Layer                              │
│  ┌──────────────────────────────────────────────────────┐ │
│  │         AnimationController                          │ │
│  │  - /api/v1/animation/generate                      │ │
│  │  - /api/v1/animation/analyze                       │ │
│  │  - /api/v1/animation/align                         │ │
│  └──────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                  Service Layer                             │
│  ┌──────────────────┐  ┌──────────────────┐            │
│  │ TextAnalysis      │  │ Animation        │            │
│  │ Service           │  │ Generation       │            │
│  │                  │  │ Service          │            │
│  │ - 句子分析       │  │ - Lottie生成     │            │
│  │ - 词性标注       │  │ - 风格适配       │            │
│  │ - 情感分析       │  │ - 帧计算         │            │
│  └──────────────────┘  └──────────────────┘            │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐ │
│  │         AlignmentService (专利创新点)                  │ │
│  │  - 语义对齐算法                                       │ │
│  │  - 动作映射                                           │ │
│  │  - 置信度计算                                         │ │
│  │  - 优化建议                                           │ │
│  └──────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   Infrastructure Layer                     │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐            │
│  │ Caffeine │  │   H2     │  │  Swagger  │            │
│  │  Cache   │  │ Database │  │   API    │            │
│  └──────────┘  └──────────┘  └──────────┘            │
└─────────────────────────────────────────────────────────────┘
```

## 快速开始

### 环境要求
- Java 17+
- Maven 3.6+
- (可选) MySQL 8.0+ (生产环境)

### 安装步骤

1. 克隆项目
```bash
git clone <repository-url>
cd story-animation-service
```

2. 编译项目
```bash
mvn clean install
```

3. 运行服务
```bash
mvn spring-boot:run
```

服务将在 `http://localhost:8001` 启动

## API 文档

### 1. 健康检查

**GET** `/api/v1/animation/health`

检查服务是否正常运行。

**响应示例:**
```json
{
  "status": "healthy",
  "service": "story-animation-service",
  "timestamp": "2024-01-21T14:00:00"
}
```

### 2. 生成文本动画

**POST** `/api/v1/animation/generate`

将输入的文本转换为Lottie动画。

**请求体:**
```json
{
  "text": "The cat sat on the mat. It was very happy.",
  "style": "CARTOON",
  "quality": "MEDIUM",
  "includeSubtitles": true,
  "loop": false,
  "duration": 10,
  "fps": 30,
  "backgroundColor": "#ffffff",
  "textColor": "#000000"
}
```

**响应示例:**
```json
{
  "success": true,
  "message": "动画生成成功",
  "animationId": "550e8400-e29b-41d4-a716-446655440000",
  "animation": {
    "lottieJson": "{...}",
    "format": "lottie",
    "duration": 10,
    "fps": 30,
    "frameCount": 300,
    "width": 512,
    "height": 512
  },
  "alignments": [
    {
      "sentenceIndex": 0,
      "sentence": "The cat sat on the mat.",
      "startTime": 0.0,
      "endTime": 5.0,
      "words": [
        {
          "word": "The",
          "wordIndex": 0,
          "startTime": 0.0,
          "endTime": 0.5,
          "action": {
            "type": "display",
            "description": "Display word",
            "parameters": {}
          }
        }
      ],
      "confidence": 0.85
    }
  ],
  "metadata": {
    "animationId": "550e8400-e29b-41d4-a716-446655440000",
    "style": "CARTOON",
    "quality": "MEDIUM",
    "totalSentences": 2,
    "totalWords": 9,
    "totalDuration": 10.0,
    "createdAt": "2024-01-21T14:00:00"
  }
}
```

### 3. 分析文本

**POST** `/api/v1/animation/analyze`

对输入的文本进行句子分析和语义理解。

**请求体:**
```json
{
  "text": "The cat sat on the mat. It was very happy."
}
```

**响应示例:**
```json
{
  "success": true,
  "message": "文本分析成功",
  "sentences": [
    {
      "originalSentence": "The cat sat on the mat.",
      "normalizedSentence": "The cat sat on the mat.",
      "sentenceIndex": 0,
      "words": [
        {
          "word": "The",
          "lemma": "the",
          "posTag": "IN",
          "index": 0,
          "isStopWord": true,
          "nerTag": "O",
          "importance": 0.2
        }
      ],
      "type": "DECLARATIVE",
      "sentiment": "NEUTRAL",
      "keywords": ["cat", "mat"],
      "entities": [],
      "complexity": 3.5
    }
  ],
  "totalSentences": 2,
  "totalWords": 9
}
```

### 4. 文本-动画对齐

**POST** `/api/v1/animation/align`

将文本分析与动画时间轴进行对齐。

**请求体:**
```json
{
  "text": "The cat sat on the mat.",
  "duration": 10,
  "fps": 30
}
```

**响应示例:**
```json
{
  "success": true,
  "message": "对齐成功",
  "alignments": [...],
  "optimizations": [
    {
      "sentenceIndex": 0,
      "wordsPerSecond": 1.8,
      "wordCount": 6,
      "duration": 3.33,
      "confidence": 0.85,
      "recommendation": "optimal",
      "reason": "Optimal pacing"
    }
  ]
}
```

### 5. 获取支持的动画风格

**GET** `/api/v1/animation/styles`

返回所有支持的动画风格列表。

**响应示例:**
```json
{
  "success": true,
  "styles": {
    "CARTOON": "卡通风格",
    "REALISTIC": "写实风格",
    "MINIMALIST": "极简风格",
    "EDUCATIONAL": "教育风格"
  }
}
```

### 6. 获取支持的动画质量

**GET** `/api/v1/animation/qualities`

返回所有支持的动画质量级别。

**响应示例:**
```json
{
  "success": true,
  "qualities": {
    "HIGH": "高质量",
    "MEDIUM": "中等质量",
    "LOW": "低质量"
  }
}
```

### 7. 计算句子相似度

**POST** `/api/v1/animation/similarity`

计算两个句子之间的语义相似度。

**请求体:**
```json
{
  "sentence1": "The cat sat on the mat.",
  "sentence2": "A cat is sitting on a mat."
}
```

**响应示例:**
```json
{
  "success": true,
  "similarity": {
    "similarity": 0.75,
    "keywordOverlap": 0.8,
    "entityOverlap": 0.0,
    "sentimentMatch": 1.0,
    "typeMatch": 1.0
  }
}
```

## 配置说明

### application.yml

```yaml
server:
  port: 8001

spring:
  application:
    name: story-animation-service

  datasource:
    url: jdbc:h2:mem:story_animation
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  cache:
    type: caffeine
    caffeine:
      spec:
        expire-after-write: 30m
        maximum-size: 1000

animation:
  text-analysis:
    enabled: true
    max-sentences: 100
    max-words-per-sentence: 50

  animation-generation:
    enabled: true
    default-fps: 30
    default-duration: 10
    max-duration: 60

  cache:
    enabled: true
    ttl: 1800
    max-size: 500

  alignment:
    enabled: true
    algorithm: semantic
    confidence-threshold: 0.7
```

## 模块化设计

### 当前模块
1. **文本分析模块** - 实现句子解析和语义理解
2. **动画生成模块** - 基于Lottie的动画生成
3. **对齐融合模块** - 文本与动画的对齐算法

### 未来扩展
1. **图像识别模块** - 绘本图片的OCR和场景理解
2. **多模态融合模块** - 文本与图像的联合分析
3. **语音合成模块** - 为动画添加语音旁白
4. **视频导出模块** - 将Lottie动画导出为MP4视频

## 专利创新点

### 语义对齐算法
本服务的核心创新在于实现了文本语义与动画动作的智能对齐：

1. **多层次对齐** - 从句子、短语到单词的多粒度对齐
2. **语义感知** - 基于词性、情感、实体等语义信息进行对齐
3. **动态调整** - 根据文本复杂度和动画时长自动调整对齐策略
4. **置信度评估** - 提供对齐质量的量化评估
5. **优化建议** - 基于对齐结果提供动画节奏优化建议

## 性能优化

1. **缓存机制** - 使用Caffeine缓存文本分析和动画生成结果
2. **并行处理** - 支持多句子的并行分析
3. **资源限制** - 限制最大句子数和单词数，防止资源耗尽

## 测试

运行测试：
```bash
mvn test
```

## 部署

### Docker部署
```bash
docker build -t story-animation-service .
docker run -p 8001:8001 story-animation-service
```

### Kubernetes部署
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: story-animation-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: story-animation-service
  template:
    metadata:
      labels:
        app: story-animation-service
    spec:
      containers:
      - name: story-animation-service
        image: story-animation-service:latest
        ports:
        - containerPort: 8001
```

## 许可证

Copyright © 2024. All rights reserved.

## 联系方式

如有问题或建议，请联系开发团队。
