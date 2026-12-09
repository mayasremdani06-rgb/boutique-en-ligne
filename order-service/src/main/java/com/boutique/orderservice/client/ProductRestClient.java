package com.boutique.orderservice.client;

import com.boutique.orderservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductRestClient {

    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable("id") Long id);

    @PutMapping("/products/{id}/decrease-stock")
    Product decreaseStock(@PathVariable("id") Long id,
                          @RequestParam("quantity") int quantity);

    @PutMapping("/products/{id}/increase-stock")
    Product increaseStock(@PathVariable("id") Long id,
                          @RequestParam("quantity") int quantity);
}