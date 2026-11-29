package ru.stavarachi.infrastructure.telegram.handler;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.config.ScheduleConfig;
import ru.stavarachi.infrastructure.telegram.keyboards.GroupKeyboardService;

public class GroupCommandHandler {
    private final GroupKeyboardService groupKeyboardService;
    private final MessageUtil messageUtil;
    private final ScheduleConfig scheduleConfig;

    public GroupCommandHandler(GroupKeyboardService groupKeyboardService, MessageUtil messageUtil, ScheduleConfig scheduleConfig) {
        this.groupKeyboardService = groupKeyboardService;
        this.messageUtil = messageUtil;
        this.scheduleConfig = scheduleConfig;
    }

    public void setDefaultGroupCommand(TelegramLongPollingBot bot, Long chatId) {
        InlineKeyboardMarkup keyboardMarkup = groupKeyboardService.buildKeyboardForGroup(scheduleConfig.getGROUP_NAMES(), 0);
        messageUtil.sendKeyboard(bot, chatId, "Выберите группу:", keyboardMarkup);
    }
}
