package com.example.order;

import java.math.BigDecimal;

/** 订单实体：状态只允许通过 OrderService 变更。 */
public class Order {

    private final String orderId;
    private final BigDecimal amount;
    private OrderStatus status;

    public Order(String orderId, BigDecimal amount) {
        this.orderId = orderId;
        this.amount = amount;
        this.status = OrderStatus.CREATED;
    }

    public String getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    void setStatus(OrderStatus status) {
        this.status = status;
    }
}
