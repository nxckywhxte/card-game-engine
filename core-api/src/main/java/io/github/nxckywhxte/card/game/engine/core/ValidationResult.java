package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;

/**
 * Замкнутый результат проверки команды относительно текущего снимка состояния.
 */
public sealed interface ValidationResult permits ValidationResult.Accepted, ValidationResult.Rejected {

    /**
     * Команда допущена к применению.
     */
    record Accepted() implements ValidationResult { }

    /**
     * Команда отклонена с указанием кода причины и диагностического сообщения на русском языке.
     *
     * @param code машиночитаемый код отказа
     * @param reason подробное описание причины отказа на русском языке
     */
    record Rejected(String code, String reason) implements ValidationResult {
        public Rejected {
            Objects.requireNonNull(code, "Код отказа не может быть пустой ссылкой");
            Objects.requireNonNull(reason, "Причина отказа не может быть пустой ссылкой");
            if (code.isBlank()) {
                throw new IllegalArgumentException("Код отказа не может быть пустым");
            }
            if (reason.isBlank()) {
                throw new IllegalArgumentException("Причина отказа не может быть пустой");
            }
        }
    }
}