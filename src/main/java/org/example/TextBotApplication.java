package ru.university.textbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;

    public TextProcessorBot(String botToken) {
        telegramClient = new OkHttpTelegramClient(botToken);
    }

    @Override
    public void consume(Update update) {
        // Проверяем, что полученное обновление содержит текстовое сообщение
        if (update.hasMessage() && update.getMessage().hasText()) {
            String userMessageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getFirstName();

            // Определяем ответ в зависимости от команды
            String answerText;

            if (userMessageText.equals("/start")) {
                answerText = String.format(
                        "👋 Привет, %s! Я бот для шифрования текста шифром Атбаш.\n\n" +
                                "📌 *Доступные команды:*\n" +
                                "/help - показать справку\n" +
                                "/about - информация о шифре\n\n" +
                                "Просто отправь мне любой текст, и я зашифрую его шифром Атбаш!",
                        userName
                );
            } else if (userMessageText.equals("/help")) {
                answerText =
                        "📚 *Справка по использованию бота*\n\n" +
                                "🔹 *Как пользоваться:*\n" +
                                "Отправьте боту любой текст на русском языке, и он вернет его зашифрованную версию.\n\n" +
                                "🔹 *Что такое шифр Атбаш?*\n" +
                                "Это шифр замены, где каждая буква заменяется на противоположную по порядку в алфавите.\n" +
                                "Например: а → я, б → ю, в → э и т.д.\n\n" +
                                "🔹 *Пример:*\n" +
                                "\"привет\" → \"прэцгь\"\n\n" +
                                "🔹 *Доступные команды:*\n" +
                                "/start - начать работу\n" +
                                "/about - подробнее о шифре\n" +
                                "/help - эта справка";
            } else if (userMessageText.equals("/about")) {
                answerText =
                        "ℹ️ *О шифре Атбаш*\n\n" +
                                "Шифр Атбаш (Atbash) — один из древнейших шифров, который использовался еще в библейские времена.\n\n" +
                                "📖 *Принцип работы:*\n" +
                                "Каждая буква заменяется на противоположную по порядку в алфавите.\n" +
                                "Для русского алфавита:\n" +
                                "• а ↔ я\n" +
                                "• б ↔ ю\n" +
                                "• в ↔ э\n" +
                                "• г ↔ ь\n" +
                                "• и так далее...\n\n" +
                                "🔑 *Особенности:*\n" +
                                "• Шифрование и дешифрование одинаковы\n" +
                                "• Небуквенные символы остаются без изменений\n" +
                                "• Сохраняется регистр букв\n\n" +
                                "🌟 *Применение:*\n" +
                                "Используется в криптографии для простого шифрования текста.";
            } else {
                // Обработка обычного текста с помощью шифра Атбаш
                answerText = TextProcessor.processMessage(userMessageText);
            }

            // Создаем и отправляем ответное сообщение
            SendMessage reply = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text(answerText)
                    .parseMode("Markdown") // Для форматирования текста
                    .build();

            try {
                telegramClient.execute(reply);
            } catch (TelegramApiException e) {
                System.err.println("❌ Ошибка отправки сообщения: " + e.getMessage());
                e.printStackTrace();
                // Пробуем отправить сообщение об ошибке без форматирования
                try {
                    SendMessage errorMessage = SendMessage
                            .builder()
                            .chatId(chatId)
                            .text("⚠️ Произошла ошибка при обработке сообщения. Попробуйте еще раз.")
                            .build();
                    telegramClient.execute(errorMessage);
                } catch (TelegramApiException ex) {
                    System.err.println("❌ Не удалось отправить сообщение об ошибке: " + ex.getMessage());
                }
            }
        }
    }

    /**
     * Вспомогательный метод для отправки простого текстового сообщения
     */
    private void sendText(long chatId, String text) {
        SendMessage message = SendMessage
                .builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка отправки сообщения: " + e.getMessage());
        }
    }
}