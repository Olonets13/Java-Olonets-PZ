package finance;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Задача 1.2*: ЧИТАННЯ даних, незалежне від джерела.
 *
 * Клас нічого не знає про транзакції — він лише повертає рядки тексту
 * з будь-якого джерела: URL, файл на диску або ресурс усередині проєкту.
 * Обробкою рядків займається {@link TransactionCSVReader}.
 * Щоб додати нове джерело (наприклад, базу даних), змінюється тільки цей клас.
 *
 * abstract + приватний конструктор (Lombok) — об'єкт цього класу створити неможливо,
 * усі методи статичні.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class LineReader {

    public static final String CLASSPATH_PREFIX = "classpath:";

    /**
     * @param location адреса http(s)://..., "classpath:ім'я_файлу" або шлях до файлу
     */
    public static List<String> readLines(String location) throws IOException {
        if (location.startsWith("http://") || location.startsWith("https://")) {
            try (InputStream in = URI.create(location).toURL().openStream()) {
                return readLines(in);
            }
        }
        if (location.startsWith(CLASSPATH_PREFIX)) {
            String resource = location.substring(CLASSPATH_PREFIX.length());
            try (InputStream in = LineReader.class.getClassLoader().getResourceAsStream(resource)) {
                if (in == null) {
                    throw new FileNotFoundException("Ресурс не знайдено: " + resource);
                }
                return readLines(in);
            }
        }
        return Files.readAllLines(Path.of(location), StandardCharsets.UTF_8);
    }

    // Читає всі рядки з потоку в кодуванні UTF-8
    public static List<String> readLines(InputStream in) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }
}
