package com.example.order;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {

    @Test
    void createAndPayOrder() {
        OrderService service = new OrderService();
        Order order = service.create("O-1", new BigDecimal("10.00"));
        assertEquals(OrderStatus.CREATED, order.getStatus());

        service.pay("O-1");
        assertEquals(OrderStatus.PAID, service.get("O-1").getStatus());
    }

    @Test
    void createRejectsInvalidArguments() {
        OrderService service = new OrderService();
        assertThrows(IllegalArgumentException.class, () -> service.create("", new BigDecimal("1.00")));
        assertThrows(IllegalArgumentException.class, () -> service.create("O-2", BigDecimal.ZERO));
    }

    @Test
    void applyDiscountReturnsDiscountedAmount() {
        OrderService service = new OrderService();
        service.create("O-3", new BigDecimal("100.00"));
        BigDecimal result = service.applyDiscount("O-3", new BigDecimal("20"));
        assertEquals(new BigDecimal("80.00"), result);
    }

    @Test
    void applyDiscountRejectsFullPercent() {
        OrderService service = new OrderService();
        service.create("O-4", new BigDecimal("99.99"));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-4", new BigDecimal("100")));
    }

    @Test
    void applyDiscountRejectsInvalidPercent() {
        OrderService service = new OrderService();
        service.create("O-5", new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", new BigDecimal("100")));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", new BigDecimal("100.01")));
    }

    @Test
    void applyDiscountAcceptsJustBelowFullPercent() {
        OrderService service = new OrderService();
        service.create("O-8", new BigDecimal("100.00"));
        BigDecimal result = service.applyDiscount("O-8", new BigDecimal("99.99"));
        assertEquals(new BigDecimal("0.01"), result);
    }

    @Test
    void applyDiscountRejectsNonCreatedOrder() {
        OrderService service = new OrderService();
        service.create("O-6", new BigDecimal("10.00"));
        service.pay("O-6");
        assertThrows(IllegalStateException.class, () -> service.applyDiscount("O-6", new BigDecimal("10")));
    }

    @Test
    void applyDiscountRejectsMissingOrder() {
        OrderService service = new OrderService();
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-7", new BigDecimal("10")));
    }
}
