# MqDlqDemo

mq最终一致性落地demo：MQ 死信队列与异常分类处理示例。

Spring Boot + RabbitMQ 实现：按异常类型进行 Ack/Nack，配合 Spring Retry 与死信队列（DLQ）。

## 前置条件

- JDK 17+
- Maven 3.6+
- RabbitMQ 3.x（本地 5672 或 Docker: `docker run -d -p 5672:5672 -p 15672:15672 rabbitmq:3-management`）

## 运行

确保 RabbitMQ 已启动（本地 5672 或 Docker: `docker run -d -p 5672:5672 -p 15672:15672 rabbitmq:3-management`）。

```bash
mvn spring-boot:run
```

若未安装 Maven，可用 IDE 打开项目后运行 `MqDlqDemoApplication`。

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
