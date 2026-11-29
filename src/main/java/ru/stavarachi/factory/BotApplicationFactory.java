package ru.stavarachi.factory;

import org.jetbrains.annotations.NotNull;
import ru.stavarachi.bootstrap.BotApplication;
import ru.stavarachi.config.*;
import ru.stavarachi.factory.components.*;

import java.io.IOException;

public final class BotApplicationFactory {
    private BotApplicationFactory() {}

    @NotNull
    public static BotApplication create(String botToken, String userName, DatabaseComponent databaseComponent, AppConfig appConfig) throws Exception {
        ScheduleConfig scheduleConfig = new ScheduleConfig();
        PathConfig pathConfig = new PathConfig();

        ExcelComponent excelComponent = ExcelFactory.create(scheduleConfig);
        ScheduleComponent scheduleComponent = ScheduleFactory.create(pathConfig, scheduleConfig, excelComponent);
        TelegramComponent telegramComponent = TelegramFactory.create(databaseComponent, scheduleComponent);
        CommandHandlerComponent commandHandlerComponent = CommandHandlerFactory.Create(telegramComponent, scheduleComponent, scheduleConfig, appConfig);
        TelegramHandlerComponent telegramHandlerComponent = TelegramHandlerFactory.create(telegramComponent, commandHandlerComponent);

        return new BotApplication(
                botToken,
                userName,
                telegramHandlerComponent.commandHandler(),
                telegramHandlerComponent.groupCallbackHandler(),
                telegramHandlerComponent.settingsCallbackHandler(),
                telegramHandlerComponent.feedbackCallbackHandler(),
                telegramHandlerComponent.dayOfWeekCallbackHandler()
        );
    }
}
