package com.joas.library_api.model;

import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    protected Customer() {
    }

    public Customer(String name, String email) {
        this.name = name;
        this.email = normalizeEmail(email);
    }

    public void updateDetails(String name, String email) {
        this.name = name;
        this.email = normalizeEmail(email);
    }

    public static String normalizeEmail(String email) {
    	return email.trim().toLowerCase(Locale.ROOT);
    	}

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}