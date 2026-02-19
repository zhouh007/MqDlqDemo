package com.example.mqdlq.service;

import com.example.mqdlq.dto.OrderDTO;
import com.example.mqdlq.exception.BusinessCheckException;
import com.example.mqdlq.exception.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 订单业务：模拟成功、幂等冲突、业务校验失败、暂时性异常
 */
@Service
public class OrderService {

    /**
     * 处理订单。根据 orderId 或内容模拟不同异常场景，便于测试。
     */
    public void process(OrderDTO order) {
        if (order == null) {
            throw new IllegalArgumentException("order is null");
        }
        String orderId = order.getOrderId();
        if (orderId == null || orderId.isBlank()) {
            throw new BusinessCheckException("orderId 不能为空");
        }
        // 模拟：orderId 以 "dup-" 开头视为重复消费（幂等拦截）
        if (orderId.startsWith("dup-")) {
            throw new DuplicateKeyException("主键冲突，已处理过: " + orderId);
        }
        // 模拟：orderId 以 "stock-" 开头视为库存不足
        if (orderId.startsWith("stock-")) {
            throw new BusinessCheckException("库存不足: " + orderId);
        }
        // 模拟：orderId 以 "timeout-" 开头视为暂时性 DB 超时（用于测试重试）
        if (orderId.startsWith("timeout-")) {
            throw new RuntimeException("模拟数据库超时，请重试");
        }
        // 模拟：orderId 以 "npe-" 开头触发 NPE（代码 Bug）
        if (orderId.startsWith("npe-")) {
            throw new NullPointerException("模拟代码 Bug: NPE");
        }
        // 正常处理
        // ...
    }
}
