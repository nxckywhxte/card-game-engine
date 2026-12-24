package io.github.nxckywhxte.card.game.engine.core;

import java.util.Objects;
import java.util.Set;

/** Замкнутое описание текущего этапа партии и допустимых участников для переходов. */
public sealed interface PhaseDescriptor
    permits PhaseDescriptor.StandardPhase, PhaseDescriptor.SubPhase, PhaseDescriptor.TerminalPhase {

  /**
   * Возвращает имя этапа партии.
   *
   * @return непустое имя этапа
   */
  String name();

  /**
   * Обычный этап партии с набором активных мест.
   *
   * @param name имя этапа
   * @param activeSeats места, которым разрешены действия на этом этапе
   */
  record StandardPhase(String name, Set<SeatIdentifier> activeSeats) implements PhaseDescriptor {
    public StandardPhase {
      Objects.requireNonNull(name, "Имя этапа не может быть пустой ссылкой");
      Objects.requireNonNull(activeSeats, "Набор активных мест не может быть пустой ссылкой");
      activeSeats = Set.copyOf(activeSeats);
    }
  }

  /**
   * Подэтап многошагового действия (например, выбор карты или цели).
   *
   * @param name имя подэтапа
   * @param parentPhaseName имя родительского этапа
   * @param activeSeats места, которым разрешён текущий шаг
   */
  record SubPhase(String name, String parentPhaseName, Set<SeatIdentifier> activeSeats)
      implements PhaseDescriptor {
    public SubPhase {
      Objects.requireNonNull(name, "Имя подэтапа не может быть пустой ссылкой");
      Objects.requireNonNull(
          parentPhaseName, "Имя родительского этапа не может быть пустой ссылкой");
      Objects.requireNonNull(activeSeats, "Набор активных мест не может быть пустой ссылкой");
      activeSeats = Set.copyOf(activeSeats);
    }
  }

  /**
   * Завершающий этап партии.
   *
   * @param name имя завершающего этапа
   * @param reason описание причины завершения партии на русском языке
   */
  record TerminalPhase(String name, String reason) implements PhaseDescriptor {
    public TerminalPhase {
      Objects.requireNonNull(name, "Имя завершающего этапа не может быть пустой ссылкой");
      Objects.requireNonNull(reason, "Причина завершения партии не может быть пустой ссылкой");
    }
  }
}
