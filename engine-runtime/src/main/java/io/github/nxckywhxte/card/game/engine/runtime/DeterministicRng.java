package io.github.nxckywhxte.card.game.engine.runtime;

import io.github.nxckywhxte.card.game.engine.core.RngSnapshot;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Детерминированный генератор случайных чисел для воспроизводимых партий и повторов.
 *
 * <p>Экземпляр не является потокобезопасным сам по себе и должен использоваться в рамках одного
 * вычисления перехода или под защитой координатора сессии.
 */
public final class DeterministicRng {

  private static final String ALGORITHM_NAME = "SplitMix64-State";

  private final long seed;
  private long state;
  private long drawsCount;

  private DeterministicRng(long seed, long state, long drawsCount) {
    this.seed = seed;
    this.state = state;
    this.drawsCount = drawsCount;
  }

  /**
   * Создаёт генератор случайных чисел из начального числа партии.
   *
   * @param seed начальное число партии
   * @return новый экземпляр генератора
   */
  public static DeterministicRng fromSeed(long seed) {
    return new DeterministicRng(seed, seed, 0L);
  }

  /**
   * Восстанавливает генератор случайных чисел из неизменяемого снимка.
   *
   * @param snapshot снимок состояния генератора
   * @return восстановленный генератор
   * @throws IllegalArgumentException если формат снимка не поддерживается
   */
  public static DeterministicRng fromSnapshot(RngSnapshot snapshot) {
    Objects.requireNonNull(
        snapshot, "Снимок генератора случайных чисел не может быть пустой ссылкой");
    if (!ALGORITHM_NAME.equals(snapshot.algorithmName())) {
      throw new IllegalArgumentException(
          "Неподдерживаемый алгоритм генератора случайных чисел: " + snapshot.algorithmName());
    }
    byte[] bytes = snapshot.stateBytes();
    if (bytes.length != Long.BYTES) {
      throw new IllegalArgumentException(
          "Некорректный размер состояния генератора случайных чисел: ожидалось "
              + Long.BYTES
              + " байт, получено "
              + bytes.length);
    }
    long restoredState = ByteBuffer.wrap(bytes).getLong();
    return new DeterministicRng(snapshot.seed(), restoredState, snapshot.drawsCount());
  }

  /**
   * Возвращает следующее псевдослучайное целое число в диапазоне {@code [0, bound)}.
   *
   * @param bound верхняя граница диапазона (строго больше нуля)
   * @return выбранное значение
   */
  public int nextInt(int bound) {
    if (bound <= 0) {
      throw new IllegalArgumentException(
          "Верхняя граница выборки должна быть положительной: получено " + bound);
    }
    long value = nextLongInternal();
    long unsigned = value >>> 1;
    return (int) (unsigned % bound);
  }

  /**
   * Перемешивает массив идентификаторов карт на месте по алгоритму Фишера — Йетса.
   *
   * @param values массив значений для перестановки
   */
  public void shuffleInts(int[] values) {
    Objects.requireNonNull(
        values, "Массив значений для перемешивания не может быть пустой ссылкой");
    for (int i = values.length - 1; i > 0; i--) {
      int j = nextInt(i + 1);
      int tmp = values[i];
      values[i] = values[j];
      values[j] = tmp;
    }
  }

  /**
   * Формирует неизменяемый снимок текущего состояния генератора.
   *
   * @return снимок состояния генератора случайных чисел
   */
  public RngSnapshot snapshot() {
    byte[] bytes = ByteBuffer.allocate(Long.BYTES).putLong(state).array();
    return new RngSnapshot(ALGORITHM_NAME, seed, drawsCount, bytes);
  }

  /**
   * Возвращает базовый генератор стандартной библиотеки для вспомогательных задач.
   *
   * @return генератор {@link RandomGenerator}
   */
  public long drawsCount() {
    return drawsCount;
  }

  private long nextLongInternal() {
    long z = (state += 0x9e3779b97f4a7c15L);
    z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
    z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
    drawsCount++;
    return z ^ (z >>> 31);
  }
}
