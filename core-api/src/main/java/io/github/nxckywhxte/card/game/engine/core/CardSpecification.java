package io.github.nxckywhxte.card.game.engine.core;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Неизменяемое описание признаков карты (масть, достоинство, цвет, метки и дополнительные
 * свойства).
 *
 * @param suit масть или категория карты (например, {@code "SPADES"} или {@code "RED"})
 * @param rank достоинство или номинал карты (например, {@code "ACE"} или {@code "SKIP"})
 * @param color цвет карты при наличии (может быть пустой строкой для бесцветных наборов)
 * @param tags неизменяемый набор меток карты
 * @param attributes неизменяемая карта дополнительных текстовых атрибутов
 */
public record CardSpecification(
    String suit, String rank, String color, Set<String> tags, Map<String, String> attributes) {

  /** Создаёт неизменяемое описание карты с защитным копированием коллекций. */
  public CardSpecification {
    Objects.requireNonNull(suit, "Масть карты не может быть пустой ссылкой");
    Objects.requireNonNull(rank, "Достоинство карты не может быть пустой ссылкой");
    Objects.requireNonNull(color, "Цвет карты не может быть пустой ссылкой");
    Objects.requireNonNull(tags, "Набор меток карты не может быть пустой ссылкой");
    Objects.requireNonNull(attributes, "Набор атрибутов карты не может быть пустой ссылкой");
    if (suit.isBlank()) {
      throw new IllegalArgumentException("Масть карты не может быть пустой");
    }
    if (rank.isBlank()) {
      throw new IllegalArgumentException("Достоинство карты не может быть пустым");
    }
    tags = Set.copyOf(tags);
    attributes = Map.copyOf(attributes);
  }
}
