package automaton;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Демонстрація: для кожного рядка показує кінцевий стан і шлях по станах
 * для автомата з діаграми і для виправленого автомата.
 *
 * Рядки можна передати аргументами; без аргументів програма читає їх з клавіатури (порожній рядок — вихід).
 */
public class Main {

    private static final Automaton DIAGRAM = new DiagramAutomaton();
    private static final Automaton FIXED = new TestWordAutomaton();

    public static void main(String[] args) {
        if (args.length > 0) {
            for (String input : args) {
                show(input);
            }
            return;
        }

        System.out.println("Приклади із завдання:");
        show("abcTESTabc");
        show("abcTES");
        System.out.println("Рядки, на яких автомат з діаграми помиляється (завдання 3*):");
        show("TTEST");
        show("TETEST");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Введіть рядок (Enter — вихід): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine();
            if (line.isEmpty()) {
                break;
            }
            show(line);
        }
    }

    private static void show(String input) {
        State fixed = FIXED.run(input);
        State diagram = DIAGRAM.run(input);
        System.out.println("  \"" + input + "\" -> " + fixed
                + (fixed == State.F ? "  (TEST знайдено)" : "  (TEST немає)"));
        System.out.println("      шлях: " + path(FIXED.trace(input)));
        if (diagram != fixed) {
            System.out.println("      автомат з діаграми помилково дає " + diagram + ": " + path(DIAGRAM.trace(input)));
        }
    }

    private static String path(List<State> states) {
        return states.stream().map(State::getLabel).collect(Collectors.joining(" → "));
    }
}
