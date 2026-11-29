package ru.stavarachi.infrastructure.telegram.handler;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import ru.stavarachi.application.util.MessageUtil;

public class InfoCommandHandler {
    private final MessageUtil messageUtil;

    private static final String INFO_MESSAGE = """
                📋Информация о боте
                🧑‍💻Разработчик: @StavaRaChiii
                🛎️Версия: 7.3.2
                ❗Проект не является официальным продуктом КГБ ПОУ "Хабаровский Технический Колледж"
                ⚙️Информация о настройках:
                ```
                - Тема: отвечает за цветовую гамму изображения расписания
                - Уведомления: отвечает за рассылку сообщений от администратора касаемо информирования о неточностях, обновлениях и т.д.
                ```
                🪲Если вы нашли баг или какую то неточность напишите об этом разработчику @StavaRaChiii
                📃[Политика конфиденциальности](https://telegra.ph/Politika-konfidencialnosti-Telegram-bota-10-01)
                """;

    public InfoCommandHandler(MessageUtil messageUtil) {
        this.messageUtil = messageUtil;
    }

    public void infoCommand(TelegramLongPollingBot bot, Long chatId) {
        messageUtil.sendMessage(bot, chatId, INFO_MESSAGE);
    }
}
