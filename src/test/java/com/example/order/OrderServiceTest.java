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
    void applyDiscountWithFullPercentReturnsZero() {
        OrderService service = new OrderService();
        service.create("O-4", new BigDecimal("99.99"));
        BigDecimal result = service.applyDiscount("O-4", new BigDecimal("100"));
        assertEquals(BigDecimal.ZERO.setScale(2), result);
    }

    @Test
    void applyDiscountRejectsInvalidPercent() {
        OrderService service = new OrderService();
        service.create("O-5", new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-5", new BigDecimal("100.01")));
    }

    @Test
    void applyDiscountRejectsPercentWithMoreThanTwoDecimalPlaces() {
        OrderService service = new OrderService();
        service.create("O-6", new BigDecimal("100.00"));
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-6", new BigDecimal("33.333")));
    }

    @Test
    void applyDiscountAcceptsPercentWithTwoDecimalPlaces() {
        OrderService service = new OrderService();
        service.create("O-6b", new BigDecimal("100.00"));
        BigDecimal result = service.applyDiscount("O-6b", new BigDecimal("33.33"));
        assertEquals(new BigDecimal("66.67"), result);
    }

    @Test
    void applyDiscountAcceptsPercentWithOneDecimalPlace() {
        OrderService service = new OrderService();
        service.create("O-6c", new BigDecimal("100.00"));
        BigDecimal result = service.applyDiscount("O-6c", new BigDecimal("33.3"));
        assertEquals(new BigDecimal("66.70"), result);
    }

    @Test
    void applyDiscountRejectsNonCreatedOrder() {
        OrderService service = new OrderService();
        service.create("O-7", new BigDecimal("10.00"));
        service.pay("O-7");
        assertThrows(IllegalStateException.class, () -> service.applyDiscount("O-7", new BigDecimal("10")));
    }


    @Test
    void applyDiscountRejectsMissingOrder() {
        OrderService service = new OrderService();
        assertThrows(IllegalArgumentException.class, () -> service.applyDiscount("O-7", new BigDecimal("10")));
    }
}
