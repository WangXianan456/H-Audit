# 酒店客服会话智能质检系统 (AutoChatCheck)

## 项目简介
本项目是基于 JDK 17 + Spring Boot 3.5.11 + Mybatis-Plus + MySQL 8.0 + Redis 7.0 开发的酒店客服会话智能质检系统 MVP。
核心功能包括：
- 酒店/客服/会话数据管理
- 可插拔的质检规则引擎（责任链+策略模式）
- 质检报告生成与违规预警
- 质检结果统计

## 技术栈
- **后端框架**: Spring Boot 3.5.11
- **持久层**: MyBatis-Plus 3.5.7
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.0
- **API文档**: Knife4j 4.5.0
- **容器化**: Docker & Docker Compose
- **工具类**: Hutool, FastJSON2, Lombok

**## 快速开始**

### 1. 环境准备
- JDK 17+
- Maven 3.6+
- Docker Desktop (Windows/Mac) 或 Docker Engine (Linux)

### 2. 启动基础服务 (MySQL, Redis, Nginx)
在项目根目录下执行：
```bash
docker-compose up -d mysql redis nginx
```
等待 MySQL 初始化完成（约1-2分钟）。

### 3. 数据初始化
初次启动会自动执行 `mysql/init/schema.sql` 创建数据库表。
如需测试数据，可运行 `com.example.vocustdemo.util.CrossWOZDataCleaner` 中的 `main` 方法生成 SQL 并导入数据库。

### 4. 启动应用
#### 本地启动 (IDEA)
直接运行 `VocustDemoApplication.java`。
访问 API 文档：http://localhost:8080/doc.html

#### Docker 启动应用
构建镜像：
```bash
mvn clean package -DskipTests
docker build -t hotel-quality-system:1.0.0 .
```
启动应用容器：
```bash
docker-compose up -d app
```
如果使用 docker-compose 启动 app，请确保应用配置连接的是 `mysql` 和 `redis` 容器服务名，而不是 `localhost`。

## 接口文档
启动后访问：[http://localhost:8080/doc.html](http://localhost:8080/doc.html)

## 特性说明
- **质检引擎**: 位于 `com.example.vocustdemo.chain` 包，采用责任链+策略模式，易于扩展新规则。
- **配置规则**: 位于 `QualityCheckRule` 表，支持启用/禁用规则、配置分值和关键词。
- **自动预警**: 若单项扣分超过20分（严重违规），系统会自动生成 `SeriousViolationWarning` 记录。

