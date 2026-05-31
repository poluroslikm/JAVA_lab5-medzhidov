package org.example;

import java.util.HashMap;
import java.util.Map;

public class TextProcessor {

    // Алфавит для шифра Атбаш
    private static final String RUSSIAN_ALPHABET_LOWER = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    private static final String RUSSIAN_ALPHABET_UPPER = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";

    // Карты для быстрого шифрования
    private static final Map<Character, Character> ATBASH_MAP_LOWER = new HashMap<>();
    private static final Map<Character, Character> ATBASH_MAP_UPPER = new HashMap<>();

    static {
        // Заполняем карты для шифра Атбаш
        int length = RUSSIAN_ALPHABET_LOWER.length();
        for (int i = 0; i < length; i++) {
            char original = RUSSIAN_ALPHABET_LOWER.charAt(i);
            char encrypted = RUSSIAN_ALPHABET_LOWER.charAt(length - 1 - i);
            ATBASH_MAP_LOWER.put(original, encrypted);
        }

        for (int i = 0; i < length; i++) {
            char original = RUSSIAN_ALPHABET_UPPER.charAt(i);
            char encrypted = RUSSIAN_ALPHABET_UPPER.charAt(length - 1 - i);
            ATBASH_MAP_UPPER.put(original, encrypted);
        }
    }

    /**
     * Применяет шифр Атбаш к тексту
     * @param text Исходный текст
     * @return Зашифрованный текст
     */
    public static String applyAtbash(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {
            if (ATBASH_MAP_LOWER.containsKey(c)) {
                result.append(ATBASH_MAP_LOWER.get(c));
            } else if (ATBASH_MAP_UPPER.containsKey(c)) {
                result.append(ATBASH_MAP_UPPER.get(c));
            } else {
                // Символы, не входящие в русский алфавит, остаются без изменений
                result.append(c);
            }
        }

        return result.toString();
    }

    /**
     * Декодирует текст (для шифра Атбаш шифрование и дешифрование одинаковы)
     * @param text Зашифрованный текст
     * @return Расшифрованный текст
     */
    public static String decodeAtbash(String text) {
        return applyAtbash(text); // Шифр Атбаш симметричен
    }

    /**
     * Обрабатывает сообщение и возвращает ответ
     * @param message Исходное сообщение
     * @return Обработанное сообщение с описанием
     */
    public static String processMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "Пожалуйста, введите текст для шифрования.";
        }

        String encrypted = applyAtbash(message);

        return String.format(
                "🔐 *Шифр Атбаш*\n\n" +
                        "📝 *Исходный текст:*\n%s\n\n" +
                        "🔒 *Зашифрованный текст:*\n%s\n\n" +
                        "💡 *Примечание:* Шифр Атбаш заменяет букву на противоположную по порядку (а↔я, б↔ю и т.д.)",
                message,
                encrypted
        );
    }
}