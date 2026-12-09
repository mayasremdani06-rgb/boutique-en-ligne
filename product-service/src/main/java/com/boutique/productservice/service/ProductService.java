package com.boutique.productservice.service;

import com.boutique.productservice.entity.Product;
import com.boutique.productservice.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
    }

    public Product create(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    public Product update(Long id, Product data) {
        Product existing = findById(id);
        existing.setName(data.getName());
        existing.setPrice(data.getPrice());
        existing.setStock(data.getStock());
        return repository.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }

    @Transactional
    public Product decreaseStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
        }
        Product p = findById(id);
        if (p.getStock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant pour " + p.getName());
        }
        p.setStock(p.getStock() - quantity);
        return repository.save(p);
    }

    @Transactional
    public Product increaseStock(Long id, int quantity) {
        Product p = findById(id);
        p.setStock(p.getStock() + quantity);
        return repository.save(p);
    }
}