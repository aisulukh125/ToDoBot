package com.example.todobot.bot;

import com.example.todobot.service.TaskService;
import com.example.todobot.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {

    private final UserService userService;
    private final TaskService taskService;
    private final TelegramClient telegramClient;

    public UpdateConsumer(UserService userService, TaskService taskService,   @Value("${bot.token}") String botToken) {
        this.userService = userService;
        this.taskService = taskService;
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }


    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String chatId = update.getMessage().getChatId().toString();
        String text = update.getMessage().getText();
        Long telegramId = update.getMessage().getFrom().getId();

        CommandParser parser = new CommandParser(text);

        switch (parser.getCommand()) {
            case "/start" -> {
                boolean isNew = userService.registerUser(telegramId);
                if (isNew) {
                    sendMessage(chatId, "🎉 Добро пожаловать! Вы успешно зарегистрированы. Теперь можно вести список задач 📝");
                } else {
                    sendMessage(chatId, "ℹ️ Вы уже зарегистрированы 😉");
                }
            }
            case "/add" -> {
                if (parser.getArgs().isEmpty()) {
                    sendMessage(chatId, "❗ Использование: /add <текст задачи>\nНапример: /add Купить хлеб 🍞");
                } else {
                    String result = taskService.addTask(telegramId, parser.getArgs());
                    sendMessage(chatId, "✨ Задача добавлена: \"" + result + "\"");
                }
            }
            case "/list" -> {
                String result = taskService.listTasks(telegramId);
                if (result.isBlank()) {
                    sendMessage(chatId, "📭 У вас пока нет задач. Добавьте первую через /add ✨");
                } else {
                    sendMessage(chatId, "📋 Ваши задачи:\n\n" + result);
                }
            }
            case "/done" -> {
                if (parser.getArgs().isEmpty()) {
                    sendMessage(chatId, "❗ Использование: /done <id задачи>\nНапример: /done 1 ✅");
                } else {
                    try {
                        long taskId = Long.parseLong(parser.getArgs());
                        String result = taskService.markDone(telegramId, taskId);
                        sendMessage(chatId, result);
                    } catch (NumberFormatException e) {
                        sendMessage(chatId, "⚠️ Неверный формат ID задачи. Введите число.");
                    }
                }
            }
            case "/delete" -> {
                if (parser.getArgs().isEmpty()) {
                    sendMessage(chatId, "❗ Использование: /delete <id задачи>\nНапример: /delete 2 🗑️");
                } else {
                    try {
                        long taskId = Long.parseLong(parser.getArgs());
                        String result = taskService.deleteTask(telegramId, taskId);
                        sendMessage(chatId, result);
                    } catch (NumberFormatException e) {
                        sendMessage(chatId, "⚠️ Неверный формат ID задачи. Введите число.");
                    }
                }
            }
            case "/help" -> {
                String helpText = """
            🤖 Я помогу вам управлять вашими делами! Вот список доступных команд:
            
            🆕 /start — регистрация пользователя
            ➕ /add <текст задачи> — добавить задачу
            📋 /list — показать все задачи
            ✅ /done <id> — отметить задачу выполненной
            🗑️ /delete <id> — удалить задачу
            ℹ️ /help — показать это сообщение
            
            Удачного планирования! 🚀
            """;
                sendMessage(chatId, helpText);
            }
            default -> sendMessage(chatId, "❓ Неизвестная команда. Попробуйте /help, чтобы узнать список доступных команд.");
        }
    }

    private void sendMessage(String chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(buildMainMenu())
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private ReplyKeyboardMarkup buildMainMenu() {
        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("/list"));
        row1.add(new KeyboardButton("/add"));

        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("/done"));
        row2.add(new KeyboardButton("/delete"));

        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton("/help"));

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup(java.util.List.of(row1, row2, row3));
        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(false);
        return keyboard;
    }


}
