package ru.stavarachi.handler;

import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.stavarachi.application.service.UserSettingService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.domain.user.UserSettings;
import ru.stavarachi.infrastructure.telegram.handler.ScheduleCommandHandler;
import ru.stavarachi.infrastructure.telegram.keyboards.DayOfWeekKeyboardService;
import ru.stavarachi.port.Handler;

public class DayOfWeekCallbackHandler implements Handler<Void> {
    private final MessageUtil messageUtil;
    private final UserSettingService userSettingService;
    private final ScheduleCommandHandler scheduleCommandHandler;

    public DayOfWeekCallbackHandler(MessageUtil messageUtil, UserSettingService userSettingService, ScheduleCommandHandler scheduleCommandHandler) {
        this.messageUtil = messageUtil;
        this.userSettingService = userSettingService;
        this.scheduleCommandHandler = scheduleCommandHandler;
    }

    @Override
    public Void handle(@NotNull Update update, TelegramLongPollingBot bot) throws Exception {
        if (!update.hasCallbackQuery()) {
            return null;
        }

        CallbackQuery callbackQuery = update.getCallbackQuery();
        String data = callbackQuery.getData();

        Long chatId = callbackQuery.getMessage().getChatId();

        UserSettings settings = userSettingService.getSetting(chatId).orElseThrow();

        if (!data.startsWith("day:")) {
            return null;
        }

        int index = data.indexOf(':');
        String day = data.substring(index + 1);

        messageUtil.answerCallbackQuery(bot, callbackQuery, null, false);
        scheduleCommandHandler.nextRaspCommand(bot, chatId, settings, day);

        return null;
    }
}
