package shop;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Категорія товару (наприклад, "Електроніка", "Одяг").
 *
 * Lombok замість ручного коду з презентації:
 *   @Getter / @Setter      -> getId(), setId(), getName(), setName()
 *   @AllArgsConstructor    -> Category(int id, String name)
 *   @NoArgsConstructor     -> Category()
 *   @EqualsAndHashCode     -> порівняння категорій за id
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Category {

    @EqualsAndHashCode.Include
    private int id;        // Унікальний ідентифікатор категорії
    private String name;   // Назва категорії

    // toString залишаємо власним, щоб вивід був українською, як у презентації
    @Override
    public String toString() {
        return "Категорія{" +
                "id=" + id +
                ", назва='" + name + '\'' +
                '}';
    }
}
