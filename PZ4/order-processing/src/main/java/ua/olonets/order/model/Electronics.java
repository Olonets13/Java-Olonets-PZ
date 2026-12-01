package ua.olonets.order.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Електроніка.
 *
 * Патерн Builder через Lombok @Builder. Анотація стоїть на конструкторі, а не на класі:
 * так у білдер потрапляють і поля батьківського класу (id, name, price).
 * @Builder на класі бачив би лише brand і warrantyMonths.
 *
 * Створення:
 *   Electronics.builder().id(1).name("Ноутбук").price(30000).brand("Lenovo").warrantyMonths(24).build();
 */
@Getter
@ToString(callSuper = true)
public final class Electronics extends Product {

    private final String brand;
    private final int warrantyMonths;

    @Builder
    public Electronics(long id, String name, double price, String brand, int warrantyMonths) {
        super(id, name, price);
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.ELECTRONICS;
    }
}
