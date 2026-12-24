package io.github.nxckywhxte.card.game.engine.core;

/**
 * Неизменяемый идентификатор физического экземпляра карты в пределах одной партии.
 *
 * @param value неотрицательный порядковый номер экземпляра карты
 */
public record CardIdentifier(int value) {
  /**
   * Создаёт идентификатор экземпляра карты и проверяет его корректность.
   *
   * @throws IllegalArgumentException если значение меньше нуля
   */
  public CardIdentifier {
    if (value < 0) {
      throw new IllegalArgumentException(
          "Идентификатор экземпляра карты не может быть отрицательным: получено " + value);
    }
  }
}
