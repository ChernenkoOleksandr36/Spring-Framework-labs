package org.example.springlab2.catalog.service;

import org.springframework.stereotype.Component;

@Component
public class CatalogValidator {
    public void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва не може бути порожньою");
        }
    }

    public void validatePrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною");
        }
    }
}
