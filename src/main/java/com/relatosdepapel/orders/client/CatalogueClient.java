package com.relatosdepapel.orders.client;

import com.relatosdepapel.orders.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalogue-service")
public interface CatalogueClient {

    @GetMapping("/books/{id}")
    BookDto getBookById(@PathVariable("id") Long id);
}
