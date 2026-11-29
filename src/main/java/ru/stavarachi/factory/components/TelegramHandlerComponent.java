package ru.stavarachi.factory.components;

import ru.stavarachi.handler.*;

public record TelegramHandlerComponent(
        CommandHandler commandHandler,
        GroupCallbackHandler groupCallbackHandler,
        SettingsCallbackHandler settingsCallbackHandler,
        FeedbackCallbackHandler feedbackCallbackHandler,
        DayOfWeekCallbackHandler dayOfWeekCallbackHandler
) {
}
