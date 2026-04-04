# 数据库变更记录

## Iteration 1 & 2

### Schema 变更
本次迭代（Iteration 2）无数据库 Schema 结构变更。

### 数据策略变更
1.  **ID 生成策略**:
    - 引入 Snowflake 算法生成全局唯一 ID (Long类型)。
    - 目前主要用于 `PhoneticQueryService` 中的临时对象 ID 生成。
    - 后续新建表的主键建议采用此策略，替代自增 ID 或 UUID。

### 缓存策略
- 引入 Redis 准备工作已就绪（Docker 环境），后续迭代将迁移 Caffeine 缓存至 Redis。
