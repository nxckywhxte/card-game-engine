package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;

/**
 * Неизменяемый идентификатор области хранения карт (колода, рука, сброс, стол, взятка).
 *
 * @param name непустое имя области хранения
 */
public record ZoneIdentifier(String name) {

  /**
   * Создаёт идентификатор области хранения и проверяет его корректность.
   *
   * @throws NullPointerException если имя области равно {@code null}
   * @throws IllegalArgumentException если имя области пустое или состоит только из пробелов
   */
  public ZoneIdentifier {
    Objects.requireNonNull(name, "Имя области хранения не может быть пустой ссылкой");
    if (name.isBlank()) {
      throw new IllegalArgumentException("Имя области хранения не может быть пустым");
    }
  }
}
