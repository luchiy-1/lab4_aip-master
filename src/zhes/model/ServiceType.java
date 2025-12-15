package zhes.model;

public enum ServiceType {
    WATER("Водоснабжение"),
    ELECTRICITY("Электричество"),
    HEATING("Отопление"),
    GAS("Газоснабжение"),
    MAINTENANCE("Техобслуживание");

    private final String displayName;

    ServiceType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    // ★★★★ ДОБАВЛЯЕМ МЕТОД ДЛЯ ПРЕОБРАЗОВАНИЯ ИЗ СТРОКИ ★★★★
    public static ServiceType fromString(String text) {
        for (ServiceType type : ServiceType.values()) {
            if (type.displayName.equalsIgnoreCase(text)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный тип услуги: " + text);
    }
}