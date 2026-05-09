# 商品交易系统（Transaction System）

基于 **Spring Boot 3** 的 Maven 多模块示例项目：领域驱动设计（DDD）分层、**MySQL** + **Flyway** 管理 schema、REST API、幂等与乐观锁、可配置的日终结算任务；可选 **Spring Modulith** 与架构测试约束模块边界。

## 技术栈

| 类别 | 选型 |
|------|------|
| 运行时 | Java 17、Spring Boot 3.4.x |
| Web | Spring MVC、Bean Validation、Problem Details 风格异常处理 |
| 持久化 | Spring Data JPA、Hibernate、HikariCP |
| 数据库迁移 | Flyway（MySQL） |
| 文档 | springdoc-openapi（Swagger UI） |
| 可观测性 | Spring Boot Actuator（health / prometheus） |
| 弹性 | Spring Cloud Circuit Breaker（Resilience4j） |
| 测试 | JUnit 5、H2（集成测试配置）、JaCoCo 覆盖率门禁 |

## 模块结构

```
transaction-system/
├── tx-domain-shared      # 共享值对象与领域异常等
├── tx-domain-user        # 用户/钱包等领域模型
├── tx-domain-merchant    # 商户、SKU、库存等
├── tx-domain-order       # 订单等领域模型
├── tx-application        # 应用服务与端口接口
├── tx-infrastructure     # JPA、Flyway 迁移、适配器实现
└── tx-bootstrap          # 启动模块：REST、OpenAPI、定时任务、全局配置
```

## 前置条件

- **JDK 17**
- **Apache Maven 3.9+**（或与 Boot 兼容的版本）
- **MySQL 5.7+ / 8.x**（建议本地实例）

## 数据库准备

1. 创建数据库与用户（默认值与 `application.yml` 一致，可通过环境变量覆盖）：

   ```sql
   CREATE DATABASE txsystem CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'tx'@'%' IDENTIFIED BY 'tx';
   GRANT ALL PRIVILEGES ON txsystem.* TO 'tx'@'%';
   FLUSH PRIVILEGES;
   ```

2. 首次启动时 **Flyway** 会执行 `tx-infrastructure/src/main/resources/db/migration/` 下的脚本。  
   - 若库里**已有业务表**但**没有** Flyway 历史表，配置里已启用 `baseline-on-migrate`，可减少首次冲突。  
   - 若曾执行过旧版迁移脚本后又修改了本地 SQL 文件，可能出现 **checksum 不匹配**：开发环境可对 Flyway 执行 **repair**、手工修正历史表，或**清空库后重建**。

可用环境变量覆盖连接（示例）：

| 变量 | 含义 | 默认 |
|------|------|------|
| `DB_HOST` | 主机 | `localhost` |
| `DB_PORT` | 端口 | `3306` |
| `DB_NAME` | 库名 | `txsystem` |
| `DB_USER` | 用户名 | `tx` |
| `DB_PASSWORD` | 密码 | `tx` |
| `SERVER_PORT` | HTTP 端口 | `8080` |

## 构建与运行

在仓库**根目录**执行：

```bash
# 编译整个工程（推荐）
mvn clean verify

# 启动应用（务必带上 -am，这样会一并构建依赖模块并避免 ~/.m2 中旧的 SNAPSHOT 不含 MySQL 驱动）
mvn -pl tx-bootstrap -am spring-boot:run
```

说明：**不要在仅聚合的根模块上执行 `spring-boot:run` 期望启动应用**——根 POM 默认跳过 Spring Boot 插件；真正入口在 **`tx-bootstrap`**。

打包可执行 Jar：

```bash
mvn -pl tx-bootstrap -am package -DskipTests
java -jar tx-bootstrap/target/tx-bootstrap-1.0.0-SNAPSHOT.jar
```

## API 与文档

应用默认监听 **`http://localhost:8080`**。

| 用途 | 路径 |
|------|------|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api/v3/api-docs |

主要 REST 前缀（节选）：

- `POST /api/v1/users` — 用户注册  
- `POST /api/v1/merchants` — 商户注册  
- `GET|POST …/api/v1/users/{userId}/wallet` — 用户钱包相关  
- `GET|POST …/api/v1/merchants/{merchantId}/wallet` — 商户钱包相关  
- `…/merchants/{merchantId}/inventory` — 库存  
- `POST …/api/v1/orders` — 下单  

完整契约请以 Swagger UI 为准。

健康检查示例：`GET http://localhost:8080/actuator/health`

## 日终结算

`application.yml` 中 `settlement.cron` / `settlement.zone` 配置定时任务（默认每天 **UTC 02:00**）。可按需改为本地时区或 Cron 表达式。

## 设计与文档

仓库内 **`docs/TECHNICAL_DESIGN.docx`** 为技术设计说明（可由 `docs/generate_technical_design_docx.py` 重新生成，需本机 Python 与依赖）。

## 许可证

若仓库未单独声明许可证文件，使用前请自行补充许可证条款。
