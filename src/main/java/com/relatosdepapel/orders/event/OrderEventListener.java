package com.relatosdepapel.orders.event;

import com.relatosdepapel.orders.mail.MailService;
import com.relatosdepapel.orders.websocket.OrderWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);
    private final MailService mailService;
    private final OrderWebSocketHandler webSocketHandler;

    public OrderEventListener(MailService mailService, OrderWebSocketHandler webSocketHandler) {
        this.mailService = mailService;
        this.webSocketHandler = webSocketHandler;
    }

    @Async
    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        logger.info("Processing order created event for order {}", event.getOrder().getId());
        mailService.sendOrderConfirmation(event.getOrder(), event.getCustomerEmail());
        webSocketHandler.broadcast(String.format("Pedido #%d creado para %s", event.getOrder().getId(), event.getCustomerEmail()));
    }
}
