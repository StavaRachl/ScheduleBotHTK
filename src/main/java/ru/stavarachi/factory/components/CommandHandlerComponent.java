package ru.stavarachi.factory.components;

import ru.stavarachi.infrastructure.telegram.handler.*;

public record CommandHandlerComponent(
        AdminCommandHandler adminCommandHandler,
        FeedbackCommandHandler feedbackCommandHandler,
        GroupCommandHandler groupCommandHandler,
        InfoCommandHandler infoCommandHandler,
        ScheduleCommandHandler scheduleCommandHandler,
        SettingsCommandHandler settingsCommandHandler,
        StartCommandHandler startCommandHandler
) {
}
