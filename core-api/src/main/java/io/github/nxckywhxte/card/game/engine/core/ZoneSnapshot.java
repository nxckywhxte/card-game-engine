package io.github.nxckywhxte.card.game.engine.core;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Неизменяемый снимок содержимого одной области хранения карт.
 *
 * @param zoneId идентификатор области хранения
 * @param ownerSeat optional-идентификатор владельца области (если область привязана к месту)
 * @param visibilityPolicy политика видимости области
 * @param cards упорядоченный неизменяемый список идентификаторов карт в области
 */
public record ZoneSnapshot(
    ZoneIdentifier zoneId,
    Optional<SeatIdentifier> ownerSeat,
    VisibilityPolicy visibilityPolicy,
    List<CardIdentifier> cards) {

  /** Создаёт неизменяемый снимок области хранения. */
  public ZoneSnapshot {
    Objects.requireNonNull(zoneId, "Идентификатор области хранения не может быть пустой ссылкой");
    Objects.requireNonNull(ownerSeat, "Владелец области хранения не может быть пустой ссылкой");
    Objects.requireNonNull(visibilityPolicy, "Политика видимости не может быть пустой ссылкой");
    Objects.requireNonNull(cards, "Список карт области хранения не может быть пустой ссылкой");
    cards = List.copyOf(cards);
  }
}
