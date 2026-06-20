package com.relatosdepapel.orders.event;

import com.relatosdepapel.orders.model.Order;

public class OrderCreatedEvent {

    private final Order order;
    private final String customerEmail;

    public OrderCreatedEvent(Order order, String customerEmail) {
        this.order = order;
        this.customerEmail = customerEmail;
    }

    public Order getOrder() {
        return order;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }
}
