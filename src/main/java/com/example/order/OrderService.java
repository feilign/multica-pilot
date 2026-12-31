package com.example.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 订单服务：内存实现，供演示与单测使用。 */
public class OrderService {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public Order create(String orderId, BigDecimal amount) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        Order order = new Order(orderId, amount);
        orders.put(orderId, order);
        return order;
    }

    public Order get(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("order not found: " + orderId);
        }
        return order;
    }

    public void pay(String orderId) {
        Order order = get(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("only CREATED order can be paid");
        }
        order.setStatus(OrderStatus.PAID);
    }

    /**
     * 计算订单折扣后的金额。
     *
     * @param orderId 订单 ID
     * @param percent 折扣百分比，必须大于 0 且小于等于 100，最多保留 2 位小数
     * @return 折扣后金额，保留 2 位小数（四舍五入）
     */
    public BigDecimal applyDiscount(String orderId, BigDecimal percent) {
        if (percent == null || percent.compareTo(BigDecimal.ZERO) <= 0
                || percent.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("percent must be in (0, 100]");
        }
        if (percent.scale() > 2) {
            throw new IllegalArgumentException("percent must have at most 2 decimal places");
        }
        Order order = get(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("only CREATED order can apply discount");
        }
        BigDecimal multiplier = BigDecimal.ONE.subtract(percent.movePointLeft(2));
        return order.getAmount().multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
