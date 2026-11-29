package ru.stavarachi.infrastructure.telegram.handler;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.stavarachi.application.service.UserSettingService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.domain.user.UserSettings;
import ru.stavarachi.infrastructure.telegram.keyboards.SettingsKeyboardService;

public class SettingsCommandHandler {
    private final UserSettingService userSettingService;
    private final SettingsKeyboardService settingsKeyboardService;
    private final MessageUtil messageUtil;

    public SettingsCommandHandler(UserSettingService userSettingService, SettingsKeyboardService settingsKeyboardService, MessageUtil messageUtil) {
        this.userSettingService = userSettingService;
        this.settingsKeyboardService = settingsKeyboardService;
        this.messageUtil = messageUtil;
    }

    public void settings(TelegramLongPollingBot bot, Long chatId) {
        UserSettings settings = userSettingService.getSetting(chatId).get();

        String theme = "🖼️Тема: " + (settings.isDarkTheme() ? "🌙Темная" : "☀️Светлая");
        String notification = "🔔Уведомления: " + (settings.isNotification() ? "✅Включены" : "❌Отключены");

        InlineKeyboardMarkup keyboardMarkup = settingsKeyboardService.buildKeyboard();
        messageUtil.sendKeyboard(bot, chatId, "⚙️Меню настроек\nтекущие значения\n" + theme + "\n" + notification, keyboardMarkup);
    }
}
