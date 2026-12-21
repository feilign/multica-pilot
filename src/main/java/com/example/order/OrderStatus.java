package com.example.order;

/** 订单状态。 */
public enum OrderStatus {
    /** 已创建、未支付。 */
    CREATED,
    /** 已支付。 */
    PAID,
    /** 已取消。 */
    CANCELLED
}
