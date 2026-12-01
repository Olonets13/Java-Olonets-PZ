package ua.olonets.order.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Одяг. Builder створюється так само, як для Electronics (див. пояснення там).
 *
 *   Clothing.builder().id(2).name("Худі").price(1200).size(ClothingSize.M).material("бавовна").color("чорний").build();
 */
@Getter
@ToString(callSuper = true)
public final class Clothing extends Product {

    private final ClothingSize size;
    private final String material;
    private final String color;

    @Builder
    public Clothing(long id, String name, double price, ClothingSize size, String material, String color) {
        super(id, name, price);
        this.size = size;
        this.material = material;
        this.color = color;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.CLOTHING;
    }
}
