package com.relatosdepapel.orders.service;

import com.relatosdepapel.orders.client.CatalogueClient;
import com.relatosdepapel.orders.dto.BookDto;
import com.relatosdepapel.orders.dto.OrderItemRequest;
import com.relatosdepapel.orders.dto.OrderRequest;
import com.relatosdepapel.orders.dto.OrderResponse;
import com.relatosdepapel.orders.dto.OrderItemResponse;
import com.relatosdepapel.orders.event.OrderCreatedEvent;
import com.relatosdepapel.orders.model.Order;
import com.relatosdepapel.orders.model.OrderItem;
import com.relatosdepapel.orders.repository.OrderRepository;
import feign.FeignException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final CatalogueClient catalogueClient;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(OrderRepository repository, CatalogueClient catalogueClient,
                        ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.catalogueClient = catalogueClient;
        this.eventPublisher = eventPublisher;
    }

    public OrderResponse createOrder(OrderRequest req, String customerEmail) {
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : req.getItems()) {
            BookDto book = fetchAndValidateBook(itemReq.getBookId(), itemReq.getQuantity());

            OrderItem item = new OrderItem();
            item.setBookId(book.getId());
            item.setBookTitle(book.getTitle());
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(book.getPrice());

            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            items.add(item);
        }

        Order order = new Order();
        order.setUserId(req.getUserId());
        order.setTotal(total);
        order.setStatus("COMPLETED");
        order.setItems(items);
        items.forEach(item -> item.setOrder(order));

        Order saved = repository.save(order);
        eventPublisher.publishEvent(new OrderCreatedEvent(saved, customerEmail));
        return mapToResponse(saved);
    }

    public List<OrderResponse> getOrdersByUser(String userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BookDto fetchAndValidateBook(Long bookId, int requestedQuantity) {
        BookDto book;
        try {
            book = catalogueClient.getBookById(bookId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Book not found: " + bookId);
        }

        if (Boolean.FALSE.equals(book.getVisible())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Book is not available: " + bookId);
        }

        if (book.getStock() < requestedQuantity) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Insufficient stock for book: " + bookId
                            + ". Available: " + book.getStock()
                            + ", requested: " + requestedQuantity);
        }

        return book;
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getBookId(),
                        item.getBookTitle(),
                        item.getQuantity(),
                        item.getUnitPrice()))
                .collect(Collectors.toList());

        String createdAt = order.getCreatedAt() != null
                ? order.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                : null;

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotal(),
                createdAt,
                items
        );
    }
}
