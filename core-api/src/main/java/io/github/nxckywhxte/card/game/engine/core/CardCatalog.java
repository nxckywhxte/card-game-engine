package io.github.nxckywhxte.card.game.engine.core;

import java.util.List;
import java.util.Objects;

/** Неизменяемый справочник партии, сопоставляющий каждый идентификатор экземпляра его описанию. */
public final class CardCatalog {

  private final List<CardSpecification> specificationsById;

  private CardCatalog(List<CardSpecification> specificationsById) {
    this.specificationsById = specificationsById;
  }

  /**
   * Создаёт каталог карт из упорядоченного списка описаний экземпляров.
   *
   * @param specifications список описаний карт (индекс элемента совпадает с числовым
   *     идентификатором)
   * @return неизменяемый каталог карт партии
   * @throws IllegalArgumentException если список описаний пуст
   */
  public static CardCatalog of(List<CardSpecification> specifications) {
    Objects.requireNonNull(specifications, "Список описаний карт не может быть пустой ссылкой");
    if (specifications.isEmpty()) {
      throw new IllegalArgumentException("Каталог карт партии не может быть пустым");
    }
    return new CardCatalog(List.copyOf(specifications));
  }

  /**
   * Возвращает описание карты по её идентификатору экземпляра.
   *
   * @param cardId идентификатор экземпляра карты
   * @return описание признаков карты
   * @throws IndexOutOfBoundsException если идентификатор выходит за пределы каталога
   */
  public CardSpecification specificationOf(CardIdentifier cardId) {
    Objects.requireNonNull(cardId, "Идентификатор карты не может быть пустой ссылкой");
    return specificationsById.get(cardId.value());
  }

  /**
   * Возвращает общее количество физических карт в каталоге партии.
   *
   * @return количество карт
   */
  public int size() {
    return specificationsById.size();
  }
}
