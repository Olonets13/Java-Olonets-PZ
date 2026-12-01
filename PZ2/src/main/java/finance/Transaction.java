package finance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель банківської транзакції (один рядок CSV-файлу).
 *
 * Lombok замість ручного коду з презентації:
 *   @Data               -> гетери, сетери, toString(), equals(), hashCode()
 *   @AllArgsConstructor -> Transaction(String date, double amount, String description)
 *   @NoArgsConstructor  -> Transaction()
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    private String date;         // Дата у форматі dd-MM-yyyy
    private double amount;       // Сума: від'ємна — витрата, додатна — дохід
    private String description;  // Категорія / опис

    // Витрата — це транзакція з від'ємною сумою
    public boolean isExpense() {
        return amount < 0;
    }
}
