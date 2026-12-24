package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;

/**
 * Замкнутая иерархия фактов, зафиксированных при успешном применении команды.
 */
public sealed interface GameEvent
        permits GameEvent.MatchStarted, GameEvent.CardMoved, GameEvent.PhaseChanged, GameEvent.MatchFinished {

    /**
     * Возвращает номер шага, на котором произошло событие.
     *
     * @return номер шага
     */
    long stepNumber();

    /**
     * Событие начала партии.
     *
     * @param stepNumber номер шага
     * @param seed использованное начальное число
     */
    record MatchStarted(long stepNumber, long seed) implements GameEvent { }

    /**
     * Событие перемещения карты между областями хранения.
     *
     * @param stepNumber номер шага
     * @param cardId идентификатор перемещённой карты
     * @param fromZone исходная область хранения
     * @param toZone целевая область хранения
     */
    record CardMoved(
            long stepNumber,
            CardIdentifier cardId,
            ZoneIdentifier fromZone,
            ZoneIdentifier toZone
    ) implements GameEvent {
        public CardMoved {
            Objects.requireNonNull(cardId, "Идентификатор карты не может быть пустой ссылкой");
            Objects.requireNonNull(fromZone, "Исходная область хранения не может быть пустой ссылкой");
            Objects.requireNonNull(toZone, "Целевая область хранения не может быть пустой ссылкой");
        }
    }

    /**
     * Событие смены этапа партии.
     *
     * @param stepNumber номер шага
     * @param previousPhase предыдущий этап
     * @param nextPhase новый этап
     */
    record PhaseChanged(long stepNumber, PhaseDescriptor previousPhase, PhaseDescriptor nextPhase) implements GameEvent {
        public PhaseChanged {
            Objects.requireNonNull(previousPhase, "Предыдущий этап не может быть пустой ссылкой");
            Objects.requireNonNull(nextPhase, "Новый этап не может быть пустой ссылкой");
        }
    }

    /**
     * Событие завершения партии.
     *
     * @param stepNumber номер шага
     * @param summary краткое описание исхода партии на русском языке
     */
    record MatchFinished(long stepNumber, String summary) implements GameEvent {
        public MatchFinished {
            Objects.requireNonNull(summary, "Описание исхода партии не может быть пустой ссылкой");
        }
    }
}