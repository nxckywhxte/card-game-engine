package io.github.nxckywhxte.card.game.engine.runtime;

import io.github.nxckywhxte.card.game.engine.core.GameEvent;
import io.github.nxckywhxte.card.game.engine.core.GameSnapshot;
import io.github.nxckywhxte.card.game.engine.core.ValidationResult;
import java.util.List;
import java.util.Objects;

/** Замкнутый результат попытки применения действия к снимку состояния партии. */
public sealed interface TransitionOutcome
    permits TransitionOutcome.Applied, TransitionOutcome.Rejected {

  /**
   * Действие принято и применено; возвращается новый снимок и список событий.
   *
   * @param nextSnapshot новый снимок состояния партии
   * @param events упорядоченный список зафиксированных событий
   */
  record Applied(GameSnapshot nextSnapshot, List<GameEvent> events) implements TransitionOutcome {
    public Applied {
      Objects.requireNonNull(nextSnapshot, "Новый снимок состояния не может быть пустой ссылкой");
      Objects.requireNonNull(events, "Список событий не может быть пустой ссылкой");
      events = List.copyOf(events);
    }
  }

  /**
   * Действие отклонено проверкой правил; состояние партии не изменяется.
   *
   * @param validation причина отказа
   */
  record Rejected(ValidationResult.Rejected validation) implements TransitionOutcome {
    public Rejected {
      Objects.requireNonNull(validation, "Результат отклонения не может быть пустой ссылкой");
    }
  }
}
