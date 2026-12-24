package io.github.nxckywhxte.card.game.engine.runtime;

import io.github.nxckywhxte.card.game.engine.core.CardCatalog;
import io.github.nxckywhxte.card.game.engine.core.GameAction;
import io.github.nxckywhxte.card.game.engine.core.GameSnapshot;
import io.github.nxckywhxte.card.game.engine.core.ValidationResult;

/** Контракт детерминированного набора карточных правил. */
public interface RuleSet {

  /**
   * Возвращает версию набора правил для снимков и проверки совместимости повторов.
   *
   * @return непустая версия набора правил
   */
  String version();

  /**
   * Создаёт начальный снимок партии для указанного каталога карт и начального числа.
   *
   * @param catalog каталог карт партии
   * @param seed начальное число генератора случайных чисел
   * @return начальный снимок состояния (шаг {@code 0})
   */
  GameSnapshot initialSnapshot(CardCatalog catalog, long seed);

  /**
   * Проверяет допустимость действия относительно текущего снимка состояния.
   *
   * @param catalog каталог карт партии
   * @param currentSnapshot текущий снимок состояния
   * @param action проверяемое действие
   * @return результат проверки
   */
  ValidationResult validate(CardCatalog catalog, GameSnapshot currentSnapshot, GameAction action);

  /**
   * Вычисляет переход состояния при применении допустимого действия.
   *
   * @param catalog каталог карт партии
   * @param currentSnapshot текущий снимок состояния
   * @param action применяемое действие
   * @return результат перехода (новый снимок и события либо отказ)
   */
  TransitionOutcome apply(CardCatalog catalog, GameSnapshot currentSnapshot, GameAction action);
}
