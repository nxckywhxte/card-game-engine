package io.github.nxckywhxte.card.game.engine.core;

import java.util.Map;
import java.util.Objects;

/**
 * Неизменяемый снимок состояния партии на конкретном монотонно возрастающем шаге.
 *
 * @param ruleSetVersion версия набора правил, сформировавшего снимок
 * @param stepNumber номер шага партии (начинается с нуля)
 * @param phase текущее описание этапа партии
 * @param zones карта областей хранения по их идентификаторам
 * @param rngSnapshot снимок состояния генератора случайных чисел
 */
public record GameSnapshot(
    String ruleSetVersion,
    long stepNumber,
    PhaseDescriptor phase,
    Map<ZoneIdentifier, ZoneSnapshot> zones,
    RngSnapshot rngSnapshot) {

  /** Создаёт неизменяемый снимок состояния партии. */
  public GameSnapshot {
    Objects.requireNonNull(ruleSetVersion, "Версия набора правил не может быть пустой ссылкой");
    Objects.requireNonNull(phase, "Описание этапа партии не может быть пустой ссылкой");
    Objects.requireNonNull(zones, "Карта областей хранения не может быть пустой ссылкой");
    Objects.requireNonNull(
        rngSnapshot, "Снимок генератора случайных чисел не может быть пустой ссылкой");
    if (ruleSetVersion.isBlank()) {
      throw new IllegalArgumentException("Версия набора правил не может быть пустой");
    }
    if (stepNumber < 0) {
      throw new IllegalArgumentException(
          "Номер шага не может быть отрицательным: получено " + stepNumber);
    }
    zones = Map.copyOf(zones);
  }
}
