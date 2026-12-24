package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;

/**
 * Неизменяемый идентификатор места участника за игровым столом.
 *
 * @param code непустой строковый код места (например, {@code "seat-0"} или {@code "dealer"})
 */
public record SeatIdentifier(String code) {
  /**
   * Создаёт идентификатор места участника и проверяет его корректность.
   *
   * @throws NullPointerException если код места равен {@code null}
   * @throws IllegalArgumentException если код места пустой или состоит только из пробелов
   */
  public SeatIdentifier {
    Objects.requireNonNull(code, "Код места участника не может быть пустой ссылкой");
    if (code.isBlank()) {
      throw new IllegalArgumentException("Код места участника не может быть пустым");
    }
  }
}
