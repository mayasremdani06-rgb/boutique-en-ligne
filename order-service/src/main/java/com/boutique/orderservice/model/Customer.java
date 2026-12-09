package com.boutique.orderservice.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class Customer {
    private Long id;
    private String lastName;
    private String firstName;
    private String email;
}