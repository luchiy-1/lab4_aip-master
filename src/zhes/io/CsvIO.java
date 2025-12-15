package zhes.io;

import zhes.model.Service;
import zhes.model.ServiceType;
import zhes.service.ServiceException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvIO {
    private static final String DELIMITER = ";";
    private static final String QUOTE = "\"";
    private static final String ESCAPED_QUOTE = "\"\"";

    /**
     * Экспорт услуг в CSV файл с UTF-8 BOM (для корректного открытия в Excel)
     */
    public static void writeServices(File file, List<Service> services) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            // ★★★★ Добавляем BOM для Excel ★★★★
            writer.write('\uFEFF');

            // Заголовок CSV с русскими названиями
            writer.write(csvLine(new String[]{"ID", "Название", "ФИО", "Тип", "Цена"}));
            writer.newLine();

            // Данные
            for (Service s : services) {
                String[] fields = {
                        String.valueOf(s.getId()),
                        s.getName(),
                        s.getFullName(),
                        s.getType().toString(), // Русское название типа
                        String.format("%.2f", s.getPrice()).replace(',', '.')
                };
                writer.write(csvLine(fields));
                writer.newLine();
            }
        }
    }

    /**
     * Импорт услуг из CSV файла
     */
    public static List<Service> readServices(File file) throws IOException, ServiceException {
        List<Service> services = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            // Пропускаем BOM, если он есть
            reader.mark(1);
            int firstChar = reader.read();
            if (firstChar != 0xFEFF) {
                reader.reset();
            }

            // Читаем заголовок (можем проверить)
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("Файл пустой");
            }

            int lineNumber = 1;
            String line;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = parseCsvLine(line);

                    if (parts.length != 5) {
                        throw new ServiceException("Строка " + lineNumber +
                                ": ожидается 5 полей, получено " + parts.length);
                    }

                    int id = parseInt(parts[0].trim(), "ID", lineNumber);
                    String name = parts[1].trim();
                    String fullName = parts[2].trim();
                    ServiceType type = parseServiceType(parts[3].trim(), lineNumber);
                    double price = parseDouble(parts[4].trim(), "Цена", lineNumber);

                    services.add(new Service(id, name, fullName, type, price));

                } catch (IllegalArgumentException e) {
                    throw new ServiceException("Строка " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        return services;
    }

    // Вспомогательные методы для CSV (оставьте из предыдущей версии)
    private static String csvLine(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(DELIMITER);
            String field = fields[i] != null ? fields[i] : "";
            if (field.contains(DELIMITER) || field.contains(QUOTE) ||
                    field.contains("\n") || field.contains("\r")) {
                sb.append(QUOTE);
                sb.append(field.replace(QUOTE, ESCAPED_QUOTE));
                sb.append(QUOTE);
            } else {
                sb.append(field);
            }
        }
        return sb.toString();
    }

    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == DELIMITER.charAt(0) && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }

    private static int parseInt(String value, String fieldName, int lineNumber) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    String.format("Поле '%s': '%s' не является целым числом", fieldName, value));
        }
    }

    private static double parseDouble(String value, String fieldName, int lineNumber) {
        try {
            String normalizedValue = value.replace(',', '.');
            double result = Double.parseDouble(normalizedValue);
            if (result < 0) {
                throw new IllegalArgumentException(
                        String.format("Поле '%s': цена не может быть отрицательной", fieldName));
            }
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    String.format("Поле '%s': '%s' не является числом", fieldName, value));
        }
    }

    private static ServiceType parseServiceType(String value, int lineNumber) {
        // Ищем по русскому названию
        for (ServiceType type : ServiceType.values()) {
            if (type.toString().equals(value)) {
                return type;
            }
        }

        // Пробуем по английскому (для обратной совместимости)
        try {
            return ServiceType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            StringBuilder validTypes = new StringBuilder();
            for (ServiceType type : ServiceType.values()) {
                validTypes.append("\n- ").append(type.toString());
            }
            throw new IllegalArgumentException(
                    String.format("Неизвестный тип услуги: '%s'. Допустимые:%s",
                            value, validTypes.toString()));
        }
    }
}