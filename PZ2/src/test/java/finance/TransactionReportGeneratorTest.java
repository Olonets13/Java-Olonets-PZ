package finance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

class TransactionReportGeneratorTest {

    @Test
    void barLengthIsOneSymbolPerUnit() {
        Assertions.assertEquals(9, TransactionReportGenerator.barLength(9100, 1000));
        Assertions.assertEquals(8, TransactionReportGenerator.barLength(7500, 1000)); // округлення
        Assertions.assertEquals(1, TransactionReportGenerator.barLength(200, 1000),
                "Мала, але ненульова витрата має отримати хоча б один символ");
        Assertions.assertEquals(0, TransactionReportGenerator.barLength(0, 1000));
    }

    @Test
    void categoryReportContainsBars() {
        Map<String, Double> data = new LinkedHashMap<>();
        data.put("Сільпо", 3000.0);
        data.put("Кав'ярня", 600.0);

        String report = TransactionReportGenerator.buildCategoryReport(data, 1000);

        Assertions.assertTrue(report.contains("| *** "), report);
        Assertions.assertTrue(report.contains("| * "), report);
        Assertions.assertTrue(report.indexOf("Сільпо") < report.indexOf("Кав'ярня"), "Порядок категорій зберігається");
    }
}
