# MqDlqDemo

mq最终一致性落地demo：MQ 死信队列与异常分类处理示例。

Spring Boot + RabbitMQ 实现：按异常类型进行 Ack/Nack，配合 Spring Retry 与死信队列（DLQ）。

## 前置条件

- JDK 17+
- Maven 3.6+
- Docker Desktop（推荐）或本地安装 RabbitMQ 3.x

## 快速启动

### 方式一：使用 Docker Compose（推荐）

```bash
# 启动 RabbitMQ + MySQL（本地消息表）
docker-compose up -d

# 查看服务状态
docker-compose ps

# 停止服务
docker-compose down
```

RabbitMQ 管理界面：http://localhost:15672（用户名/密码：`guest`/`guest`）
MySQL：`localhost:3306`（数据库：`mq_dlq_demo`，用户/密码：`app`/`app`）

### 方式二：使用 Docker 命令

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

### 方式三：本地安装 RabbitMQ

确保 RabbitMQ 运行在 `localhost:5672`

## 运行应用

确保 RabbitMQ + MySQL 已启动后，运行应用：

```bash
# 使用 Maven
mvn spring-boot:run
```

或使用 IDE 打开项目后运行 `MqDlqDemoApplication` 主类。

## 最终一致性（本地消息表 / Outbox）

发送接口 `/send/order` 会先把消息写入 MySQL 的 `outbox_message` 表（`schema.sql` 自动建表），后台定时任务再投递到 RabbitMQ，投递成功后将 outbox 状态更新为 `SENT`。

## 测试场景（通过 `/send/order` 发送不同 orderId）

| orderId 前缀 | 模拟场景       | 预期行为                     |
|-------------|----------------|------------------------------|
| 正常如 `ord-001` | 业务成功       | basicAck，消息移除           |
| `dup-xxx`   | 幂等拦截       | basicAck，消息移除           |
| `stock-xxx` | 业务校验失败   | basicNack → 死信队列         |
| `timeout-xxx` | 暂时性异常     | Spring Retry 3 次后 → 死信队列 |
| `npe-xxx`   | 代码 Bug (NPE) | 重试后 basicNack → 死信队列   |
| 请求体非 JSON / 缺 orderId | 格式/校验错误 | basicNack → 死信队列         |

### 示例请求

```bash
# 成功
curl -X POST http://localhost:8080/send/order -H "Content-Type: application/json" -d "{\"orderId\":\"ord-001\",\"productId\":\"P1\",\"quantity\":2,\"amount\":99.00}"

# 幂等（Ack 视为成功）
curl -X POST http://localhost:8080/send/order -H "Content-Type: application/json" -d "{\"orderId\":\"dup-001\",\"productId\":\"P1\",\"quantity\":1,\"amount\":10}"

# 进死信（业务校验）
curl -X POST http://localhost:8080/send/order -H "Content-Type: application/json" -d "{\"orderId\":\"stock-001\",\"productId\":\"P1\",\"quantity\":1,\"amount\":10}"

# 进死信（格式错误：缺 orderId）
curl -X POST http://localhost:8080/send/order -H "Content-Type: application/json" -d "{\"productId\":\"P1\",\"quantity\":1}"
```

死信消息由 `DlqMonitorConsumer` 消费并打日志，可在此扩展钉钉/邮件告警。

## 配置说明

- `application.yml`：手动 ack、Spring Retry（3 次，间隔 1s/2s/4s），重试耗尽后 Nack 不 requeue，消息进入 DLQ。
- `RabbitConfig`：业务队列绑定 `x-dead-letter-exchange` / `x-dead-letter-routing-key`，Nack 后自动进入 `dlx.queue`。

## 异常与 MQ 指令对照

| 异常类型   | 处理动作   | MQ 指令                    | 后续       |
|-----------|------------|----------------------------|------------|
| 成功      | 确认       | basicAck                   | 消息移除   |
| 幂等拦截  | 确认       | basicAck                   | 消息移除   |
| 致命/格式/业务校验 | 拒绝 | basicNack(false, false)    | 死信队列   |
| 暂时故障  | 重试       | Spring Retry，耗尽后 Nack  | 死信队列   |
| 代码 Bug  | 拒绝       | basicNack(false, false)    | 死信队列   |
