package ru.stavarachi.factory;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import ru.stavarachi.factory.components.CommandHandlerComponent;
import ru.stavarachi.factory.components.TelegramComponent;
import ru.stavarachi.factory.components.TelegramHandlerComponent;
import ru.stavarachi.handler.*;

public final class TelegramHandlerFactory {
    private TelegramHandlerFactory() {}

    @NotNull
    @Contract("_, _ -> new")
    public static TelegramHandlerComponent create(@NotNull TelegramComponent telegramComponent, CommandHandlerComponent commandHandlerComponent) {

        CommandHandler commandHandler = new CommandHandler(
                telegramComponent.botCommandService(),
                telegramComponent.userSettingService(),
                commandHandlerComponent
        );

        GroupCallbackHandler groupCallbackHandler = new GroupCallbackHandler(
                telegramComponent.userService(),
                telegramComponent.groupKeyboardService(),
                telegramComponent.messageUtil()
        );

        SettingsCallbackHandler settingsCallbackHandler = new SettingsCallbackHandler(
                telegramComponent.messageUtil(),
                telegramComponent.userSettingService(),
                telegramComponent.settingsKeyboardService()
        );

        FeedbackCallbackHandler feedbackCallbackHandler = new FeedbackCallbackHandler(
                telegramComponent.messageUtil(),
                telegramComponent.feedbackKeyboardService(),
                telegramComponent.feedbackService()
        );

        DayOfWeekCallbackHandler dayOfWeekCallbackHandler = new DayOfWeekCallbackHandler(
                telegramComponent.messageUtil(),
                telegramComponent.userSettingService(),
                commandHandlerComponent.scheduleCommandHandler()
        );

        return new TelegramHandlerComponent(
                commandHandler,
                groupCallbackHandler,
                settingsCallbackHandler,
                feedbackCallbackHandler,
                dayOfWeekCallbackHandler
        );
    }
}
