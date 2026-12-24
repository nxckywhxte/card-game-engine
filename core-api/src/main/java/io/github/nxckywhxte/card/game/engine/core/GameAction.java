package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;

/** Замкнутая иерархия команд участника или системы на изменение состояния партии. */
public sealed interface GameAction
    permits GameAction.StartMatch,
        GameAction.PlayCard,
        GameAction.PassTurn,
        GameAction.SubmitChoice {

  String ACTOR_SEAT_NOT_NULL = "Место участника не может быть пустой ссылкой";

  /**
   * Возвращает ожидаемый номер шага, против которого проверяется команда.
   *
   * @return ожидаемый номер шага
   */
  long expectedStep();

  /**
   * Команда запуска партии.
   *
   * @param expectedStep ожидаемый номер шага
   * @param seed начальное число генератора случайных чисел
   */
  record StartMatch(long expectedStep, long seed) implements GameAction {}

  /**
   * Команда розыгрыша конкретной карты из области хранения.
   *
   * @param expectedStep ожидаемый номер шага
   * @param actorSeat место участника, подающего команду
   * @param cardId идентификатор разыгрываемой карты
   * @param sourceZone исходная область хранения
   */
  record PlayCard(
      long expectedStep, SeatIdentifier actorSeat, CardIdentifier cardId, ZoneIdentifier sourceZone)
      implements GameAction {
    public PlayCard {
      Objects.requireNonNull(actorSeat, ACTOR_SEAT_NOT_NULL);
      Objects.requireNonNull(cardId, "Идентификатор карты не может быть пустой ссылкой");
      Objects.requireNonNull(sourceZone, "Исходная область хранения не может быть пустой ссылкой");
    }
  }

  /**
   * Команда передачи хода или пропуска действия.
   *
   * @param expectedStep ожидаемый номер шага
   * @param actorSeat место участника, подающего команду
   */
  record PassTurn(long expectedStep, SeatIdentifier actorSeat) implements GameAction {
    public PassTurn {
      Objects.requireNonNull(actorSeat, ACTOR_SEAT_NOT_NULL);
    }
  }

  /**
   * Команда подтверждения выбора в рамках многошагового действия.
   *
   * @param expectedStep ожидаемый номер шага
   * @param actorSeat место участника, подающего команду
   * @param optionKey ключ выбранного варианта
   */
  record SubmitChoice(long expectedStep, SeatIdentifier actorSeat, String optionKey)
      implements GameAction {
    public SubmitChoice {
      Objects.requireNonNull(actorSeat, ACTOR_SEAT_NOT_NULL);
      Objects.requireNonNull(optionKey, "Ключ варианта выбора не может быть пустой ссылкой");
    }
  }
}
