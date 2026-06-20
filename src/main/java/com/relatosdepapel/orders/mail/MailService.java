package com.relatosdepapel.orders.mail;

import com.relatosdepapel.orders.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger logger = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailService(JavaMailSender mailSender,
                       @Value("${mail.from:no-reply@relatosdepapel.com}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendOrderConfirmation(Order order, String email) {
        if (email == null || email.isBlank()) {
            logger.warn("No customer email provided for order confirmation: {}", order.getId());
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setFrom(fromAddress);
            message.setSubject("Confirmación de pedido Relatos de Papel #" + order.getId());
            message.setText(buildEmailBody(order, email));
            mailSender.send(message);
            logger.info("Confirmation email queued for {} and order {}", email, order.getId());
        } catch (Exception ex) {
            logger.warn("Unable to send confirmation email for order {}: {}", order.getId(), ex.getMessage());
        }
    }

    private String buildEmailBody(Order order, String email) {
        StringBuilder builder = new StringBuilder();
        builder.append("Hola ").append(email).append(",\n\n");
        builder.append("Tu pedido #").append(order.getId()).append(" ha sido confirmado.\n");
        builder.append("Total: €").append(order.getTotal()).append("\n\n");
        builder.append("Gracias por comprar en Relatos de Papel.\n");
        builder.append("Nos pondremos en contacto si hay novedades en el envío.\n\n");
        builder.append("Saludos,\nRelatos de Papel\n");
        return builder.toString();
    }
}
