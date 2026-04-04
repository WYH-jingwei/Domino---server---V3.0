# Domino英语音标批量查询程序

![项目Logo](https://placeholder.com/logo.png)

## 项目简介

Domino英语音标批量查询程序是一个高效的英语学习辅助工具，支持批量导入单词文件、查询音标、导出结果以及管理个人学习记录。本项目采用Spring Boot + MyBatis + MySQL + Vue.js架构，提供了完整的前后端解决方案。

### 核心功能

- **批量音标查询**：支持TXT/CSV文件批量导入，高效查询单词音标
- **音标展示**：区分英式音标和美式音标，提供发音链接
- **数据管理**：查询历史记录存储与管理，支持分页查询
- **单词收藏**：个性化单词收藏功能，支持分类管理
- **数据导出**：支持Excel/PDF格式导出查询结果
- **用户系统**：用户注册、登录、订阅管理功能

## 技术架构

### 后端技术栈
- **框架**：Spring Boot 3.x
- **ORM**：MyBatis 3.x + MyBatis Spring Boot Starter
- **数据库**：MySQL 8.0+
- **连接池**：Druid
- **分页插件**：PageHelper
- **文件处理**：Apache POI、iTextPDF
- **构建工具**：Maven

### 前端技术栈
- **框架**：Vue.js 3.x
- **UI组件**：Element Plus
- **HTTP客户端**：Axios

## 项目结构

```
domino-phonetic/
├── src/main/java/com/domino/       # 后端Java源代码
│   ├── entity/                     # 实体类
│   ├── mapper/                     # MyBatis Mapper接口
│   ├── service/                    # 业务服务层
│   ├── controller/                 # REST控制器
│   ├── config/                     # 配置类
│   └── DominoApplication.java      # 应用入口
├── src/main/resources/             # 资源文件
│   ├── mapper/                     # MyBatis XML映射文件
│   ├── application.yml             # Spring Boot配置
│   └── db-schema.sql               # 数据库初始化脚本
├── frontend/                       # 前端Vue.js代码
├── pom.xml                         # Maven项目配置
└── README.md                       # 项目说明文档
```

## 环境要求

- **JDK**：17+
- **Maven**：3.6.0+
- **MySQL**：8.0+
- **Node.js**：16.x+
- **npm**：8.x+

## 快速开始

### 1. 数据库准备

执行数据库初始化脚本，创建所需的表结构：

```bash
mysql -u root -p < src/main/resources/db-schema.sql
```

### 2. 配置调整

修改`src/main/resources/application.yml`文件中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/domino_phonetic?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 3. 后端构建与运行

```bash
# 编译项目
mvn clean package

# 运行应用
java -jar target/domino-phonetic-1.0-SNAPSHOT.jar
```

### 4. 前端构建与运行

进入frontend目录：

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run serve

# 构建生产版本
npm run build
```

## API文档

### 用户管理
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/info` - 获取用户信息
- `PUT /api/users/info` - 更新用户信息

### 查询功能
- `POST /api/query/batch` - 批量查询音标
- `GET /api/query/results/{queryId}` - 获取查询结果
- `GET /api/query/history` - 获取查询历史

### 文件处理
- `POST /api/files/upload` - 上传文件进行批量查询
- `GET /api/files/export/excel/{queryId}` - 导出Excel
- `GET /api/files/export/pdf/{queryId}` - 导出PDF

### 收藏管理
- `POST /api/favorites/add` - 添加单词到收藏
- `GET /api/favorites/list` - 获取收藏列表
- `DELETE /api/favorites/{id}` - 删除收藏

## 性能优化

- **连接池配置**：使用Druid连接池，优化数据库连接管理
- **分页查询**：使用PageHelper实现高效的分页查询
- **并行处理**：批量查询时采用并行处理，提高查询效率
- **缓存机制**：对常用单词的查询结果进行缓存
- **异步处理**：耗时操作采用异步处理，提升用户体验

## 安全措施

- **密码加密**：用户密码采用bcrypt加密存储
- **参数验证**：对所有输入参数进行严格验证
- **SQL注入防护**：使用MyBatis参数绑定，防止SQL注入
- **XSS防护**：对用户输入进行HTML转义
- **CORS配置**：合理配置跨域访问权限

## 常见问题

1. **文件上传失败**
   - 检查文件大小是否超过限制（10MB）
   - 确认文件格式是否为支持的TXT或CSV
   - 检查网络连接是否正常

2. **查询结果为空**
   - 确认单词拼写是否正确
   - 检查API服务是否可用
   - 查看系统日志，排查错误原因

3. **数据库连接失败**
   - 确认数据库服务是否启动
   - 检查数据库连接配置是否正确
   - 验证数据库用户权限是否足够

## 许可证

本项目采用MIT许可证。详见LICENSE文件。

## 联系我们

- 项目负责人：[Your Name]
- 邮箱：[your.email@example.com]
- GitHub：[https://github.com/yourusername/domino-phonetic](https://github.com/yourusername/domino-phonetic)

## 致谢

感谢所有为本项目做出贡献的开发者和使用者！