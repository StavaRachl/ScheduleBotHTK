package ru.stavarachi.factory;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import ru.stavarachi.config.AppConfig;
import ru.stavarachi.config.ScheduleConfig;
import ru.stavarachi.factory.components.CommandHandlerComponent;
import ru.stavarachi.factory.components.ScheduleComponent;
import ru.stavarachi.factory.components.TelegramComponent;
import ru.stavarachi.infrastructure.telegram.AdminAccessService;
import ru.stavarachi.infrastructure.telegram.handler.*;

public class CommandHandlerFactory {
    private CommandHandlerFactory() {}

    @Contract("_, _, _, _ -> new")
    public static @NotNull CommandHandlerComponent Create(@NotNull TelegramComponent telegramComponent, @NotNull ScheduleComponent scheduleComponent, ScheduleConfig scheduleConfig, AppConfig appConfig) {
        AdminAccessService adminAccessService = new AdminAccessService(appConfig);

        AdminCommandHandler adminCommandHandler = new AdminCommandHandler(
                telegramComponent.userReportService(),
                telegramComponent.userStatsService(),
                adminAccessService,
                telegramComponent.messageUtil()
        );

        FeedbackCommandHandler feedbackCommandHandler = new FeedbackCommandHandler(
                telegramComponent.feedbackService(),
                adminAccessService,
                telegramComponent.feedbackKeyboardService(),
                telegramComponent.messageUtil(),
                appConfig
        );

        GroupCommandHandler groupCommandHandler = new GroupCommandHandler(
                telegramComponent.groupKeyboardService(),
                telegramComponent.messageUtil(),
                scheduleConfig
        );

        InfoCommandHandler infoCommandHandler = new InfoCommandHandler(
            telegramComponent.messageUtil()
        );

        ScheduleCommandHandler scheduleCommandHandler = new ScheduleCommandHandler(
                telegramComponent.userService(),
                scheduleComponent.scheduleService(),
                telegramComponent.dayOfWeekKeyboardService(),
                telegramComponent.messageUtil(),
                telegramComponent.timeUtil()
        );

        SettingsCommandHandler settingsCommandHandler = new SettingsCommandHandler(
                telegramComponent.userSettingService(),
                telegramComponent.settingsKeyboardService(),
                telegramComponent.messageUtil()
        );

        StartCommandHandler startCommandHandler = new StartCommandHandler(
                telegramComponent.registrationService(),
                telegramComponent.messageUtil()
        );

        return new CommandHandlerComponent(
                adminCommandHandler,
                feedbackCommandHandler,
                groupCommandHandler,
                infoCommandHandler,
                scheduleCommandHandler,
                settingsCommandHandler,
                startCommandHandler
        );
    }
}
