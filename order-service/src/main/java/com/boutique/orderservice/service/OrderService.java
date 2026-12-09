package com.boutique.orderservice.service;

import com.boutique.orderservice.client.CustomerRestClient;
import com.boutique.orderservice.client.ProductRestClient;
import com.boutique.orderservice.entity.Order;
import com.boutique.orderservice.entity.OrderDetails;
import com.boutique.orderservice.entity.OrderStatus;
import com.boutique.orderservice.model.Product;
import com.boutique.orderservice.repository.OrderRepository;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRestClient customerClient;
    private final ProductRestClient productClient;

    public OrderService(OrderRepository orderRepository,
                        CustomerRestClient customerClient,
                        ProductRestClient productClient) {
        this.orderRepository = orderRepository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    public Order placeOrder(Order request) {
        Order order = new Order();
        order.setCustomerId(request != null ? request.getCustomerId() : null);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        // Lignes dont le stock a déjà été décrémenté (pour la compensation)
        List<OrderDetails> decreased = new ArrayList<>();

        try {
            if (request == null || request.getCustomerId() == null
                    || request.getDetails() == null || request.getDetails().isEmpty()) {
                throw new IllegalStateException("Requête invalide : client ou articles manquants");
            }

            try {
                customerClient.getCustomer(request.getCustomerId());
            } catch (FeignException.NotFound e) {
                throw new IllegalStateException("Client introuvable : " + request.getCustomerId());
            }

            double total = 0;
            for (OrderDetails item : request.getDetails()) {
                if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                    throw new IllegalStateException("Article invalide");
                }

                Product product;
                try {
                    product = productClient.getProduct(item.getProductId());
                } catch (FeignException.NotFound e) {
                    throw new IllegalStateException("Produit introuvable : " + item.getProductId());
                }

                if (product.getStock() == null || product.getStock() < item.getQuantity()) {
                    throw new IllegalStateException("Stock insuffisant pour " + product.getName());
                }

                try {
                    productClient.decreaseStock(item.getProductId(), item.getQuantity());
                } catch (FeignException.Conflict e) {
                    throw new IllegalStateException("Stock insuffisant pour " + product.getName());
                }
                decreased.add(item);

                OrderDetails line = new OrderDetails();
                line.setOrder(order);
                line.setProductId(product.getId());
                line.setProductName(product.getName());
                line.setUnitPrice(product.getPrice());
                line.setQuantity(item.getQuantity());
                order.getDetails().add(line);

                total += product.getPrice() * item.getQuantity();
            }

            order.setTotalAmount(total);
            order.setStatus(OrderStatus.CONFIRMED);
            return orderRepository.save(order);

        } catch (IllegalStateException e) {
            compensate(decreased);
            return reject(order, e.getMessage());
        } catch (FeignException e) {
            compensate(decreased);
            return reject(order, "Service indisponible, commande annulée");
        } catch (RuntimeException e) {
            compensate(decreased);
            throw e;
        }
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }

    private void compensate(List<OrderDetails> decreased) {
        for (OrderDetails item : decreased) {
            try {
                productClient.increaseStock(item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                log.error("Compensation échouée pour le produit {} (quantité {})",
                        item.getProductId(), item.getQuantity(), e);
            }
        }
    }

    private Order reject(Order order, String reason) {
        order.getDetails().clear();
        order.setTotalAmount(0.0);
        order.setStatus(OrderStatus.REJECTED);
        order.setRejectionReason(reason);
        return orderRepository.save(order);
    }
}