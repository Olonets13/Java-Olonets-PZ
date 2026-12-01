package ua.olonets.order.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductCategory {
    ELECTRONICS("Електроніка"),
    CLOTHING("Одяг");

    private final String title;
}
