# -*- coding: utf-8 -*-
"""Generate docs/TECHNICAL_DESIGN.docx — run from repo root: python docs/generate_technical_design_docx.py"""
from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Pt

OUT = Path(__file__).resolve().parent / "TECHNICAL_DESIGN.docx"


def p(doc: Document, text: str, bold: bool = False):
    run = doc.add_paragraph().add_run(text)
    run.bold = bold
    run.font.size = Pt(11)


def bullet(doc: Document, text: str):
    para = doc.add_paragraph(text, style="List Bullet")
    para.paragraph_format.left_indent = Pt(18)


def table(doc: Document, headers: list[str], rows: list[list[str]]):
    t = doc.add_table(rows=1 + len(rows), cols=len(headers))
    t.style = "Table Grid"
    for i, h in enumerate(headers):
        t.rows[0].cells[i].text = h
    for ri, row in enumerate(rows, start=1):
        for ci, cell in enumerate(row):
            t.rows[ri].cells[ci].text = cell
    doc.add_paragraph()


def main():
    doc = Document()
    t = doc.add_heading("商品交易系统 — 技术设计文档", 0)
    t.alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("版本：与仓库代码同步（transaction-system 多模块工程）")
    doc.add_paragraph("")

    doc.add_heading("1. 文档目的与范围", level=1)
    p(
        doc,
        "本文描述 transaction-system 的整体技术架构、Maven 模块划分与依赖、Spring Modulith 边界、"
        "对外 REST 接口、应用层出站端口、MySQL 物理库表、横切关注点（事务、幂等、乐观锁、错误模型）、"
        "定时结算任务及配置与构建运行方式，供研发、测试与运维对齐实现细节。",
    )

    doc.add_heading("2. 系统概述", level=1)
    p(
        doc,
        "本系统实现面向笔试/演练场景的「生产级」简化商品交易闭环：用户与商户注册、用户钱包充值、"
        "商户维护 SKU 报价与库存、用户向商户下单扣款与商户入账、账本流水落库、按商户按日对账（订单汇总 vs 账本收入）并持久化差异报告。"
        "采用 Maven 多模块单体、DDD 风格分包、MySQL + Flyway 版本化 schema、Spring Web REST、"
        "Spring Data JPA（Hibernate）及 Spring Modulith 进行模块边界校验。",
    )

    doc.add_heading("3. 技术栈与版本", level=1)
    bullets = [
        "运行环境：JDK 17",
        "构建：Apache Maven，父工程 packaging=pom，可执行模块 tx-bootstrap",
        "框架：Spring Boot 3.4.5，Spring Framework 6.x（随 BOM）",
        "Spring Cloud 2024.0.1：spring-cloud-starter-circuitbreaker-resilience4j（熔断能力预留）",
        "Spring Modulith 1.3.12（模块元数据与架构测试）",
        "数据访问：Spring Data JPA，Hibernate ORM；连接池 HikariCP",
        "迁移：Flyway 10.x（spring-boot 管理），插件 flyway-mysql；运行时 MySQL Connector/J",
        "API 文档：springdoc-openapi 2.8.8（Swagger UI）",
        "校验：Jakarta Validation",
        "错误模型：RFC 7807 Problem Details（spring-web ProblemDetail）",
        "测试：JUnit 5、Mockito、Spring Boot Test、ArchUnit；集成测试内存 H2（MODE=MySQL）",
        "覆盖率：JaCoCo；tx-application 模块要求行覆盖率阈值 ≥ 80%（application 包）",
    ]
    for b in bullets:
        bullet(doc, b)

    doc.add_heading("4. 逻辑分层与依赖方向", level=1)
    p(doc, "自上而下依赖只允许单向向下，领域层不依赖 Spring/JPA：")
    bullet(doc, "tx-bootstrap：进程入口、REST Controller、全局异常、定时任务触发器、OpenAPI、基础设施组装以外的竖切配置")
    bullet(doc, "tx-application：应用服务（用例编排）、出站端口接口（Port）、DTO；依赖各 tx-domain-* 与 tx-domain-shared")
    bullet(doc, "tx-domain-*：聚合根、值对象、领域异常；仅依赖 tx-domain-shared（及 Modulith 注解 provided）")
    bullet(doc, "tx-infrastructure：端口实现（JPA Adapter）、实体、Repository、Flyway 脚本；依赖 tx-application（实现其 Port）")
    p(doc, "tx-bootstrap 依赖 tx-infrastructure，间接拉起全部领域与应用代码。")

    doc.add_heading("5. Maven 模块一览与依赖关系", level=1)
    table(
        doc,
        ["模块 ArtifactId", "职责摘要", "直接依赖（内部）"],
        [
            ["transaction-system", "父 POM / BOM / 插件策略", "—"],
            [
                "tx-domain-shared",
                "通用类型（金额 Money、共享异常等）",
                "—",
            ],
            ["tx-domain-user", "用户、用户钱包领域模型", "tx-domain-shared"],
            ["tx-domain-merchant", "商户、SKU、库存、商户钱包领域模型", "tx-domain-shared"],
            ["tx-domain-order", "销售订单聚合", "tx-domain-shared"],
            [
                "tx-application",
                "应用服务 + Outbound Port 接口",
                "四个 domain 模块",
            ],
            [
                "tx-infrastructure",
                "JPA/Flyway 实现",
                "tx-application",
            ],
            [
                "tx-bootstrap",
                "Spring Boot 启动、Web、调度、springdoc、Modulith starter",
                "tx-infrastructure",
            ],
        ],
    )
    p(doc, "模块编译顺序由 Maven Reactor 按依赖解析；本地启动应用建议使用：mvn -pl tx-bootstrap -am spring-boot:run")

    doc.add_heading("6. Spring Modulith 模块边界", level=1)
    p(
        doc,
        "通过 package-info.java 标注 @ApplicationModule；ModularityStructureTest 校验模块图。"
        "命名模块（Named Module）包括：UserAccount、Merchant、Trading、Settlement；"
        "OPEN 模块包括：application、infrastructure、foundation、各 domain.*（便于领域共享但由测试约束滥用）。",
    )
    table(
        doc,
        ["Java 包前缀", "Modulith 显示名 / 类型", "说明"],
        [
            ["com.transactionsystem.useraccount", "UserAccount", "用户注册与钱包 API"],
            ["com.transactionsystem.merchant", "Merchant", "商户注册、钱包查询、库存 API"],
            ["com.transactionsystem.trading", "Trading", "下单与订单查询 API"],
            ["com.transactionsystem.settlement", "Settlement", "日终对账调度"],
            ["com.transactionsystem.foundation", "（默认）", "DTO、异常处理、时间配置等"],
            ["com.transactionsystem.application", "OPEN", "应用服务"],
            ["com.transactionsystem.infrastructure", "OPEN", "持久化实现"],
            ["com.transactionsystem.domain.*", "OPEN", "领域模型"],
        ],
    )

    doc.add_heading("7. 核心业务场景", level=1)
    doc.add_heading("7.1 用户 / 商户注册", level=2)
    p(doc, "PartyRegistrationService：创建 User/Merchant 及对应钱包行，默认币种取自配置 app.default-currency（如 CNY）。")

    doc.add_heading("7.2 充值（幂等）", level=2)
    p(
        doc,
        "WalletDepositService：增加用户钱包余额并写入 wallet_ledger（DEPOSIT）。"
        "请求头 Idempotency-Key 可选；若重复键命中 idempotency_records 则直接返回已存 payload，避免重复记账。",
    )

    doc.add_heading("7.3 入库 / 调价与库存", level=2)
    p(
        doc,
        "InventoryAdjustmentService：对 SKU 做增量库存；若 product_offers 不存在则创建报价与库存行（单价来自请求）。"
        "库存与钱包类似使用 @Version 乐观锁防止并发写丢失。",
    )

    doc.add_heading("7.4 下单", level=2)
    p(
        doc,
        "PlaceOrderService：校验 SKU、库存扣减、生成 SalesOrder 与明细、用户扣款与商户应收入账、"
        "多笔账本分录（ORDER_PAYMENT / ORDER_REVENUE），在同一事务内完成。"
        "支持 Idempotency-Key，重复下单返回缓存结果。并发下依赖乐观锁；冲突映射 HTTP 409。",
    )

    doc.add_heading("7.5 日终结算（对账）", level=2)
    p(
        doc,
        "SettlementScheduler 按 settlement.cron（默认每天 UTC 02:00）触发 SettlementRunService。"
        "对 settlement.zone 时区下的「前一自然日」[start, end) 窗口：按商户汇总订单金额 sum(total_amount)，"
        "与账本 ORDER_REVENUE 贷方汇总比对，写入 settlement_reports；不一致打 WARN 日志并记录 delta。",
    )

    doc.add_heading("8. REST API 说明", level=1)
    p(doc, "基准路径前缀：/api/v1。以下为摘要；完整 Schema 见 Swagger：/swagger-ui.html ，OpenAPI JSON：/api/v3/api-docs")

    table(
        doc,
        ["方法", "路径", "说明", "典型状态码"],
        [
            ["POST", "/api/v1/users", "创建用户", "201 + { id }"],
            ["GET", "/api/v1/users/{userId}/wallet", "查询用户钱包余额", "200"],
            [
                "POST",
                "/api/v1/users/{userId}/wallet/deposits",
                "充值 JSON { amount }；可选头 Idempotency-Key",
                "200",
            ],
            ["POST", "/api/v1/merchants", "创建商户", "201 + { id }"],
            ["GET", "/api/v1/merchants/{merchantId}/wallet", "查询商户钱包", "200"],
            ["GET", "/api/v1/merchants/{merchantId}/inventory", "列出 SKU 行（报价+库存）", "200"],
            [
                "POST",
                "/api/v1/merchants/{merchantId}/inventory/adjustments",
                "库存调整 { sku, deltaQuantity, unitPrice }",
                "200 + quantityAfter",
            ],
            [
                "POST",
                "/api/v1/orders",
                "下单 { userId, merchantId, sku, quantity }；可选 Idempotency-Key",
                "201",
            ],
            ["GET", "/api/v1/orders/{orderId}", "订单详情（含行）", "200"],
        ],
    )

    doc.add_heading("8.1 主要请求 / 响应 JSON 字段", level=2)
    table(
        doc,
        ["类型", "字段", "约束"],
        [
            ["DepositRequest", "amount", "BigDecimal，正数"],
            ["AdjustInventoryRequest", "sku", "非空"],
            ["AdjustInventoryRequest", "deltaQuantity", "正整数（增量）"],
            ["AdjustInventoryRequest", "unitPrice", "新建报价时需要"],
            ["PlaceOrderRequest", "userId, merchantId", "非空"],
            ["PlaceOrderRequest", "sku", "非空"],
            ["PlaceOrderRequest", "quantity", "正整数"],
            ["CreatedResourceResponse", "id", "新建资源主键"],
            ["WalletBalanceView", "balance, currency", "查询钱包"],
            ["PlaceOrderResult / DepositResult", "业务返回体（含订单号等）", "见代码与 OpenAPI"],
        ],
    )

    doc.add_heading("9. HTTP 错误与业务异常映射", level=1)
    p(doc, "ApiExceptionHandler 统一返回 ProblemDetail：")
    table(
        doc,
        ["异常类型", "HTTP", "标题"],
        [
            ["NotFoundException", "404", "Resource not found"],
            ["OptimisticLockConflictException", "409", "Concurrency conflict"],
            ["InsufficientBalanceException / InsufficientStockException", "409", "Business rule violation"],
            ["IllegalArgumentException", "400", "Bad request"],
            ["MethodArgumentNotValidException", "400", "Invalid payload"],
        ],
    )

    doc.add_heading("10. 应用层出站端口（Port）", level=1)
    p(doc, "定义于 tx-application … application.port.outbound，由 tx-infrastructure 适配器实现：")
    ports = [
        "PartyRegistryPort — 用户/商户持久化",
        "UserWalletPort / MerchantWalletPort — 钱包读写、乐观锁更新",
        "ProductCatalogPort — SKU 报价",
        "InventoryPort / InventoryReadPort — 库存写入与列表视图",
        "SalesOrderPort — 订单加载与持久化",
        "LedgerPort — 账本写入及按商户、按时间聚合查询（结算）",
        "IdempotencyPort — 幂等键存储与读取",
        "SettlementAuditPort — 结算报告持久化",
    ]
    for x in ports:
        bullet(doc, x)

    doc.add_heading("11. 数据库设计（MySQL 8 + InnoDB）", level=1)
    p(
        doc,
        "Flyway 脚本：tx-infrastructure/src/main/resources/db/migration/V1__init.sql。"
        "字符集 utf8mb4，金额 DECIMAL(19,2)，时间 DATETIME(6) UTC 语义由应用层 Hibernate jdbc.time_zone=UTC 约束。"
        "Hibernate ddl-auto=validate，库结构须与实体/Flyway 一致。",
    )
    p(
        doc,
        "Flyway 配置启用了 baseline-on-migrate 与 baseline-version=1，便于在「已有表但无 flyway_schema_history」"
        "的开发库上首次对齐；生产环境建议使用纯净迁移策略并按治理要求评审。",
    )

    tables_doc = [
        (
            "users",
            "用户主档",
            ["id PK AI", "created_at 创建时间"],
        ),
        (
            "merchants",
            "商户主档",
            ["id PK AI", "created_at"],
        ),
        (
            "user_wallets",
            "用户钱包",
            ["user_id PK FK→users", "balance", "currency", "version 乐观锁"],
        ),
        (
            "merchant_wallets",
            "商户钱包",
            ["merchant_id PK FK→merchants", "balance", "currency", "version"],
        ),
        (
            "product_offers",
            "商户 SKU 报价",
            ["(merchant_id, sku) PK", "unit_price", "currency", "FK→merchants"],
        ),
        (
            "inventories",
            "库存",
            ["(merchant_id, sku) PK", "quantity≥0 CHECK", "version", "FK→product_offers"],
        ),
        (
            "sales_orders",
            "订单头",
            ["id PK AI", "user_id FK", "merchant_id FK", "total_amount", "currency", "placed_at"],
        ),
        (
            "sales_order_lines",
            "订单明细",
            ["id PK AI", "order_id FK", "sku", "quantity", "unit_price", "line_total"],
        ),
        (
            "wallet_ledger",
            "账本流水",
            [
                "id PK AI",
                "party_kind USER|MERCHANT",
                "party_id",
                "entry_kind DEPOSIT|ORDER_PAYMENT|ORDER_REVENUE",
                "amount",
                "currency",
                "reference_order_id FK nullable",
                "created_at",
            ],
        ),
        (
            "idempotency_records",
            "幂等记录",
            ["id PK AI", "scope", "idempotency_key", "payload TEXT", "created_at", "UK(scope,key)"],
        ),
        (
            "settlement_reports",
            "日终对账报告",
            [
                "id PK AI",
                "business_date",
                "merchant_id FK",
                "currency",
                "orders_total",
                "ledger_total",
                "delta",
                "matched",
                "created_at",
                "UK(business_date, merchant_id)",
            ],
        ),
    ]
    for idx, (name, desc, cols) in enumerate(tables_doc, start=1):
        doc.add_heading(f"11.{idx} 表 {name}", level=2)
        p(doc, desc)
        for c in cols:
            bullet(doc, c)
    p(doc, "索引：sales_orders(merchant_id, placed_at)；wallet_ledger 上多列索引支持按方与时间范围扫描。")

    doc.add_heading("12. 横切关注点", level=1)
    bullet(doc, "事务：应用服务关键用例使用 Spring @Transactional（默认仅抛运行时异常回滚）")
    bullet(doc, "幂等：充值、下单作用域分立的 scope + Idempotency-Key，持久化原始响应 JSON（TEXT）")
    bullet(doc, "乐观锁：用户钱包、商户钱包、库存表 version 列；冲突抛 OptimisticLockConflictException → 409")
    bullet(doc, "参数校验：Controller DTO + Jakarta Validation；非法请求 400 Problem Detail")
    bullet(doc, "熔断：引入 Resilience4j starter，具体规则可按需在客户端或服务边界扩展")

    doc.add_heading("13. 配置项（application.yml）", level=1)
    table(
        doc,
        ["配置键", "默认值", "含义"],
        [
            ["spring.datasource.url", "jdbc:mysql://localhost:3306/txsystem?…", "MySQL JDBC；可用 DB_HOST/DB_PORT/DB_NAME 覆盖"],
            ["spring.datasource.username/password", "tx / tx", "可用 DB_USER / DB_PASSWORD"],
            ["spring.jpa.hibernate.ddl-auto", "validate", "禁止 Hibernate 自动改表"],
            ["spring.flyway.baseline-on-migrate", "true", "非空库首次迁移基线"],
            ["spring.flyway.baseline-version", "1", "与 V1 对齐"],
            ["server.port", "8080", "HTTP 端口"],
            ["app.default-currency", "CNY", "新建钱包默认币种"],
            ["settlement.cron", "0 0 2 * * *", "对账调度 Cron（秒 分 时）"],
            ["settlement.zone", "UTC", "对账日历日所用时区"],
            ["springdoc.*", "—", "OpenAPI / Swagger UI 路径"],
        ],
    )

    doc.add_heading("14. 构建、测试与运行", level=1)
    bullet(doc, "全量测试与覆盖率门槛：mvn clean verify")
    bullet(doc, "启动应用：mvn -pl tx-bootstrap -am spring-boot:run（需本地 MySQL 已建库与用户权限）")
    bullet(doc, "健康检查：GET /actuator/health ；Prometheus 指标端点随 actuator 暴露配置启用")

    doc.add_heading("15. 已知限制与演进建议", level=1)
    bullet(doc, "当前无认证授权，接口假设可信内网；生产应接入 OAuth2/JWT 或 API 网关")
    bullet(doc, "商户列表、分页查询、订单列表等读模型可按 CQRS 扩展")
    bullet(doc, "结算任务单机 @Scheduled；大规模场景可改为分布式调度或消息驱动")

    doc.save(OUT)
    print(f"Written: {OUT}")


if __name__ == "__main__":
    main()
