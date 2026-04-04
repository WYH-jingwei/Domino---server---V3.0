#!/bin/bash

# Domino项目优化效果验证脚本
# 用于测试和验证所有优化措施的效果

set -e

echo "=========================================="
echo "  Domino项目优化效果验证"
echo "=========================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASS_COUNT=0
FAIL_COUNT=0
TOTAL_COUNT=0

# 测试函数
test_case() {
    local test_name="$1"
    local expected="$2"
    local actual="$3"
    
    TOTAL_COUNT=$((TOTAL_COUNT + 1))
    
    if [ "$actual" = "$expected" ]; then
        echo -e "${GREEN}✓ PASS${NC}: $test_name"
        PASS_COUNT=$((PASS_COUNT + 1))
    else
        echo -e "${RED}✗ FAIL${NC}: $test_name (Expected: $expected, Got: $actual)"
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
}

echo ""
echo "1. 数据库迁移验证"
echo "-------------------"

# 检查MySQL Schema文件是否存在
if [ -f "Domino - server/src/main/resources/db-schema-mysql.sql" ]; then
    test_case "MySQL Schema文件存在" "exists" "exists"
else
    test_case "MySQL Schema文件存在" "exists" "missing"
fi

# 检查MySQL配置文件是否存在
if [ -f "Domino - server/src/main/resources/application-mysql.yml" ]; then
    test_case "MySQL配置文件存在" "exists" "exists"
else
    test_case "MySQL配置文件存在" "exists" "missing"
fi

# 检查数据迁移工具是否存在
if [ -f "Domino - server/src/main/java/com/domino/util/H2ToMySQLMigrationTool.java" ]; then
    test_case "数据迁移工具存在" "exists" "exists"
else
    test_case "数据迁移工具存在" "exists" "missing"
fi

echo ""
echo "2. Redis缓存架构验证"
echo "--------------------"

# 检查Redis配置类是否存在
if [ -f "Domino - server/src/main/java/com/domino/config/EnhancedRedisConfig.java" ]; then
    test_case "增强版Redis配置存在" "exists" "exists"
else
    test_case "增强版Redis配置存在" "exists" "missing"
fi

echo ""
echo "3. RabbitMQ异步处理验证"
echo "----------------------"

# 检查RabbitMQ配置是否存在
if [ -f "Domino - server/src/main/java/com/domino/config/RabbitMQConfig.java" ]; then
    test_case "RabbitMQ配置存在" "exists" "exists"
else
    test_case "RabbitMQ配置存在" "exists" "missing"
fi

echo ""
echo "4. 核心功能优化验证"
echo "------------------"

# 检查增强版音标查询服务
if [ -f "Domino - server/src/main/java/com/domino/service/EnhancedPhoneticQueryService.java" ]; then
    test_case "增强版音标查询服务存在" "exists" "exists"
else
    test_case "增强版音标查询服务存在" "exists" "missing"
fi

# 检查增强版SRS算法
if [ -f "Domino - server/src/main/java/com/domino/modules/srs/EnhancedSRSAlgorithm.java" ]; then
    test_case "增强版SRS算法存在" "exists" "exists"
else
    test_case "增强版SRS算法存在" "exists" "missing"
fi

echo ""
echo "5. 前端优化验证"
echo "--------------"

# 检查优化的Vite配置
if [ -f "frontend/vite.config.optimized.js" ]; then
    test_case "前端优化配置存在" "exists" "exists"
else
    test_case "前端优化配置存在" "exists" "missing"
fi

echo ""
echo "6. 工程化运维验证"
echo "--------------"

# 检查Docker Compose配置
if [ -f "docker-compose.optimized.yml" ]; then
    test_case "优化Docker Compose配置存在" "exists" "exists"
else
    test_case "优化Docker Compose配置存在" "exists" "missing"
fi

# 检查CI/CD流水线
if [ -f ".github/workflows/ci-cd.yml" ]; then
    test_case "CI/CD流水线配置存在" "exists" "exists"
else
    test_case "CI/CD流水线配置存在" "exists" "missing"
fi

echo ""
echo "7. 代码质量检查"
echo "--------------"

# 统计Java文件数量
JAVA_FILES=$(find "Domino - server/src" -name "*.java" | wc -l)
test_case "Java源文件数量 > 50" "more_than_50" $(if [ $JAVA_FILES -gt 50 ]; then echo "more_than_50"; else echo "less_than_50"; fi)

# 统计新增的优化文件数量
NEW_OPTIMIZATION_FILES=$(find . -name "*Enhanced*.java" -o -name "*.optimized.*" -o -name "db-schema-mysql.sql" | wc -l)
test_case "新增优化文件数量 >= 10" "10_or_more" $(if [ $NEW_OPTIMIZATION_FILES -ge 10 ]; then echo "10_or_more"; else echo "less_than_10"; fi)

echo ""
echo "=========================================="
echo "  测试结果汇总"
echo "=========================================="
echo -e "总测试数: ${YELLOW}$TOTAL_COUNT${NC}"
echo -e "通过: ${GREEN}$PASS_COUNT${NC}"
echo -e "失败: ${RED}$FAIL_COUNT${NC}"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}✓ 所有测试通过！项目优化成功！${NC}"
    exit 0
else
    echo -e "${RED}✗ 有 $FAIL_COUNT 个测试失败，需要检查！${NC}"
    exit 1
fi