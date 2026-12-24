package io.github.nxckywhxte.card.game.engine.core;

import java.util.Arrays;
import java.util.Objects;

/**
 * Неизменяемый снимок состояния детерминированного генератора случайных чисел.
 *
 * @param algorithmName наименование алгоритма генерации
 * @param seed исходное число партии
 * @param drawsCount количество выполненных выборок с начала партии
 * @param stateBytes сериализованное состояние генератора
 */
public record RngSnapshot(String algorithmName, long seed, long drawsCount, byte[] stateBytes) {

  /** Создаёт снимок генератора случайных чисел с защитным копированием байтового состояния. */
  public RngSnapshot {
    Objects.requireNonNull(
        algorithmName, "Наименование алгоритма генератора не может быть пустой ссылкой");
    Objects.requireNonNull(stateBytes, "Состояние генератора не может быть пустой ссылкой");
    if (algorithmName.isBlank()) {
      throw new IllegalArgumentException("Наименование алгоритма генератора не может быть пустым");
    }
    if (drawsCount < 0) {
      throw new IllegalArgumentException(
          "Число выборок генератора не может быть отрицательным: получено " + drawsCount);
    }
    stateBytes = stateBytes.clone();
  }

  /**
   * Возвращает защитную копию байтового состояния генератора случайных чисел.
   *
   * @return копия массива байтов состояния
   */
  @Override
  public byte[] stateBytes() {
    return stateBytes.clone();
  }

  /**
   * Сравнивает снимки по всем полям, включая побайтовое содержимое состояния генератора.
   *
   * @param other объект для сравнения
   * @return {@code true}, если снимки эквивалентны
   */
  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other
        instanceof
        RngSnapshot(
            var otherAlgorithmName,
            long otherSeed,
            long otherDrawsCount,
            byte[] otherStateBytes))) {
      return false;
    }
    return seed == otherSeed
        && drawsCount == otherDrawsCount
        && algorithmName.equals(otherAlgorithmName)
        && Arrays.equals(stateBytes, otherStateBytes);
  }

  /**
   * Вычисляет хэш-код снимка с учётом содержимого массива состояния.
   *
   * @return значение хэш-кода
   */
  @Override
  public int hashCode() {
    int result = Objects.hash(algorithmName, seed, drawsCount);
    result = 31 * result + Arrays.hashCode(stateBytes);
    return result;
  }

  /**
   * Возвращает строковое представление снимка с содержимым массива состояния.
   *
   * @return строковое описание снимка
   */
  @Override
  public String toString() {
    return "RngSnapshot["
        + "algorithmName="
        + algorithmName
        + ", seed="
        + seed
        + ", drawsCount="
        + drawsCount
        + ", stateBytes="
        + Arrays.toString(stateBytes)
        + "]";
  }
}
