package ru.stavarachi.infrastructure.telegram.handler;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.stavarachi.application.service.UserService;
import ru.stavarachi.application.service.schedule.ScheduleService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.application.util.TimeUtil;
import ru.stavarachi.config.StorageConfig;
import ru.stavarachi.config.loader.ResourceLoader;
import ru.stavarachi.domain.user.UserSettings;
import ru.stavarachi.infrastructure.telegram.keyboards.DayOfWeekKeyboardService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public class ScheduleCommandHandler {
    private final UserService userService;
    private final ScheduleService scheduleService;
    private final DayOfWeekKeyboardService dayOfWeekKeyboardService;
    private final MessageUtil messageUtil;
    private final TimeUtil timeUtil;

    private static final String SCHEDULE_ALERT_MESSAGE = "⚠️Сначала выберите группу через /setdefaultgroup";

    public ScheduleCommandHandler(UserService userService, ScheduleService scheduleService, DayOfWeekKeyboardService dayOfWeekKeyboardService, MessageUtil messageUtil, TimeUtil timeUtil) {
        this.userService = userService;
        this.scheduleService = scheduleService;
        this.dayOfWeekKeyboardService = dayOfWeekKeyboardService;
        this.messageUtil = messageUtil;
        this.timeUtil = timeUtil;
    }

    public void raspCommand(TelegramLongPollingBot bot, Long chatId, UserSettings settings) throws Exception {
        if (!userService.hasDefaultGroup(chatId)) {
            messageUtil.sendMessage(bot, chatId, SCHEDULE_ALERT_MESSAGE);
            return;
        }

        messageUtil.sendMessage(bot, chatId, "Идёт получение расписания, пожалуйста подождите⌛");

        String group = userService.getDefaultGroup(chatId).orElseThrow();
        Path path = scheduleService.generateScheduleImage(StorageConfig.scheduleExcel(), group, timeUtil.getDayOfWeek(), settings, timeUtil.getMonth());

        messageUtil.sendPhoto(bot, chatId, "🗓️Расписание для " + group + "\n" + timeUtil.getDayOfWeek() + ": " + timeUtil.getNumeratorOrDenominator() + "\n[Изменения в расписании](https://1drv.ms/x/c/31511f965faf70b6/IQDyk8xKWRQKRbGz_6v0skl8AVb0i5u5S50vRRH7SabQ38g)", path);
    }

    public void nextRaspCommand(TelegramLongPollingBot bot, Long chatId, UserSettings settings, String day) throws Exception {
        if (!userService.hasDefaultGroup(chatId)) {
            messageUtil.sendMessage(bot, chatId, "⚠️Сначала выберите группу через /setdefaultgroup");
            return;
        }

        messageUtil.sendMessage(bot, chatId, "Идёт получение расписания, пожалуйста подождите⌛");

        String group = userService.getDefaultGroup(chatId).orElseThrow();
        Path pathForNextDay = scheduleService.generateScheduleImage(StorageConfig.scheduleExcel(), group, day, settings, timeUtil.getMonth());

        messageUtil.sendPhoto(
                bot,
                chatId,
                "🗓️Расписание для "
                        + day
                        + "\n"
                        + timeUtil.getDayOfWeekPlusDay()
                        + ": " + timeUtil.getNumeratorOrDenominator(),
                pathForNextDay
        );
    }

    public void setDayForRaspCommand(TelegramLongPollingBot bot, Long chatId) {
        InlineKeyboardMarkup markup = dayOfWeekKeyboardService.build();
        messageUtil.sendKeyboard(bot, chatId, "📆выберите день:", markup);
    }

    public void zvonkiCommand(TelegramLongPollingBot bot, Long chatId, String path) {
        try (InputStream inputStream = ResourceLoader.resourceStream(path)) {
            messageUtil.sendPhoto(bot, chatId, new InputFile(inputStream, "calls.jpg"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
