package io.github.nxckywhxte.card.game.engine.runtime;

import io.github.nxckywhxte.card.game.engine.core.CardCatalog;
import io.github.nxckywhxte.card.game.engine.core.GameAction;
import io.github.nxckywhxte.card.game.engine.core.GameEvent;
import io.github.nxckywhxte.card.game.engine.core.GameSnapshot;
import io.github.nxckywhxte.card.game.engine.core.ValidationResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Потокобезопасный координатор сессии партии с проверкой ожидаемого номера шага.
 *
 * <p>Сочетает {@link ReentrantLock} для линеаризации переходов и {@link AtomicReference} для
 * неблокирующего чтения актуального снимка состояния.
 */
public final class MatchSessionCoordinator {

  private final CardCatalog catalog;
  private final RuleSet ruleSet;
  private final ReentrantLock transitionLock = new ReentrantLock(true);
  private final AtomicReference<GameSnapshot> currentSnapshot;
  private final List<GameEvent> recordedEvents = new ArrayList<>();

  /**
   * Создаёт координатор сессии и инициализирует начальный снимок партии.
   *
   * @param catalog каталог карт партии
   * @param ruleSet набор правил
   * @param seed начальное число генератора случайных чисел
   */
  public MatchSessionCoordinator(CardCatalog catalog, RuleSet ruleSet, long seed) {
    this.catalog = Objects.requireNonNull(catalog, "Каталог карт не может быть пустой ссылкой");
    this.ruleSet = Objects.requireNonNull(ruleSet, "Набор правил не может быть пустой ссылкой");
    GameSnapshot initial = ruleSet.initialSnapshot(catalog, seed);
    this.currentSnapshot = new AtomicReference<>(initial);
  }

  /**
   * Возвращает актуальный неизменяемый снимок состояния партии.
   *
   * @return текущий снимок состояния
   */
  public GameSnapshot currentSnapshot() {
    return currentSnapshot.get();
  }

  /**
   * Возвращает неизменяемую копию журнала всех зафиксированных событий.
   *
   * @return список событий с начала партии
   */
  public List<GameEvent> events() {
    transitionLock.lock();
    try {
      return List.copyOf(recordedEvents);
    } finally {
      transitionLock.unlock();
    }
  }

  /**
   * Пытается атомарно применить действие к сессии с проверкой {@code action.expectedStep()}.
   *
   * @param action команда на изменение состояния
   * @return результат перехода (новый снимок и события либо отказ)
   */
  public TransitionOutcome dispatch(GameAction action) {
    Objects.requireNonNull(action, "Действие участника не может быть пустой ссылкой");
    transitionLock.lock();
    try {
      GameSnapshot snapshot = currentSnapshot.get();
      if (action.expectedStep() != snapshot.stepNumber()) {
        return new TransitionOutcome.Rejected(
            new ValidationResult.Rejected(
                "STALE_STEP",
                "Устаревший номер шага: ожидался "
                    + snapshot.stepNumber()
                    + ", получено "
                    + action.expectedStep()));
      }

      ValidationResult validation = ruleSet.validate(catalog, snapshot, action);
      if (validation instanceof ValidationResult.Rejected rejected) {
        return new TransitionOutcome.Rejected(rejected);
      }

      TransitionOutcome outcome = ruleSet.apply(catalog, snapshot, action);
      if (outcome
          instanceof TransitionOutcome.Applied(GameSnapshot nextSnapshot, List<GameEvent> events)) {
        currentSnapshot.set(nextSnapshot);
        recordedEvents.addAll(events);
      }
      return outcome;
    } finally {
      transitionLock.unlock();
    }
  }
}
