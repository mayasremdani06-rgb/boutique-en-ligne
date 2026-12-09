package com.boutique.customerservice.service;

import com.boutique.customerservice.entity.Customer;
import com.boutique.customerservice.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> findAll() {
        return repository.findAll();
    }

    public Customer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Client introuvable : " + id));
    }

    public Customer create(Customer customer) {
        customer.setId(null);
        return repository.save(customer);
    }

    public Customer update(Long id, Customer data) {
        Customer existing = findById(id);
        existing.setLastName(data.getLastName());
        existing.setFirstName(data.getFirstName());
        existing.setEmail(data.getEmail());
        return repository.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        repository.deleteById(id);
    }
}