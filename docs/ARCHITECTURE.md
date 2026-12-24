# Архитектура проекта `card-game-engine`

Документ описывает модульную структуру, границы зависимостей, пакетную иерархию, контракты интерфейсов и границы ошибок библиотеки **`card-game-engine`** (группа `io.github.nxckywhxte`, корневой пакет `io.github.nxckywhxte.card.game.engine`).

## 1. Модули и границы ответственности

| Модуль | Назначение | Зависимости времени выполнения | Запреты |
| :--- | :--- | :--- | :--- |
| `build-logic` | Согласованные подключаемые модули сборки, флаги компиляции, документация программного интерфейса, проверки стиля и границ | Только средства сборки Gradle | Не участвует в артефактах библиотеки |
| `core-api` | Чистый доменный контракт: идентификаторы, описания карт, политики видимости, снимки, действия, события, проверки, представления участников, интерфейсы правил | Отсутствуют | Запрет зависимостей от среды выполнения, сериализации, сети, баз данных и графики |
| `engine-runtime` | Воспроизводимый генератор случайных чисел, координатор сессии, построитель представлений, журналы действий, контрольные точки, проверка целостности | `core-api` | Запрет мутабельного общего состояния и неконтролируемых мониторов |
| `rules-support` | Переиспользуемые компоненты правил: колоды, взятки, раунды, расчёт очков, окна заявок, типовые проверки этапов | `core-api`, `engine-runtime` | Запрет жёсткой привязки к одному жанру |
| `testing-kit` | Генераторы допустимых партий, контрактные тесты инвариантов, проверки утечек видимости, многопоточные стресс-тесты, измерители выделений памяти | `core-api`, `engine-runtime`, `rules-support` | Не поставляется как обязательная зависимость ядра |
| `games/blackjack` | Эталонная игра класса сравнения и ставок | `core-api`, `engine-runtime`, `rules-support` | Запрет обращений к внутренним классам других игр |
| `games/uno` | Эталонная игра класса сброса руки | `core-api`, `engine-runtime`, `rules-support` | То же |
| `games/durak` | Эталонная игра класса отбивания с внеочередными реакциями | `core-api`, `engine-runtime`, `rules-support` | То же |

## 2. Целевая структура пакетов (`io.github.nxckywhxte.card.game.engine`)

- `io.github.nxckywhxte.card.game.engine.core.model` — `CardIdentifier`, `SeatIdentifier`, `ZoneIdentifier`, `CardSpecification`, `CardCatalog`, `VisibilityPolicy`, `ZoneSnapshot`, `RngSnapshot`, `GameSnapshot`.
- `io.github.nxckywhxte.card.game.engine.core.protocol` — замкнутые иерархии `GamePhase`, `PlayerAction`, `ValidationResult`, `RejectionReason`, `GameEvent`, `PlayerView`.
- `io.github.nxckywhxte.card.game.engine.core.rules` — `RuleSet`, `ActionValidator`, `TransitionEngine`, `ViewProjector`, `ScoringPolicy`, `RuleSetVersion`.
- `io.github.nxckywhxte.card.game.engine.runtime.session` — `GameSessionCoordinator`, `AtomicSnapshotSession`, `LockedSnapshotSession`, `StepExecutionOutcome`.
- `io.github.nxckywhxte.card.game.engine.runtime.rng` — `DeterministicRng`, `SplitMixState`, `RngCodec`.
- `io.github.nxckywhxte.card.game.engine.runtime.replay` — `ActionJournal`, `CheckpointRecord`, `ReplayVerifier`, `StateDigestCalculator`.
- `io.github.nxckywhxte.card.game.engine.runtime.view` — `DefaultViewProjector`, `VisibilityMasker`.
- `io.github.nxckywhxte.card.game.engine.support.zones` — помощники переноса карт, проверок сохранения множества и упорядочивания.
- `io.github.nxckywhxte.card.game.engine.support.tricks` — контекст взятки, переменный козырь, определение победителя взятки.
- `io.github.nxckywhxte.card.game.engine.support.bids` — окно сбора одновременных заявок и детерминированное закрытие.
- `io.github.nxckywhxte.card.game.engine.testing.contracts` — `RuleSetContractSuite`, `VisibilityLeakChecker`, `ConcurrencyStressRunner`, `AllocationBudgetProbe`.
- `io.github.nxckywhxte.card.game.engine.games.blackjack` — эталонная игра класса сравнения и ставок.
- `io.github.nxckywhxte.card.game.engine.games.uno` — эталонная игра класса сброса руки.
- `io.github.nxckywhxte.card.game.engine.games.durak` — эталонная игра класса отбивания с внеочередными реакциями.

## 3. Направление зависимостей

```text
games/*        -> rules-support  -> engine-runtime -> core-api
testing-kit    -> engine-runtime, core-api
engine-runtime -> core-api
core-api       -> (без внешних зависимостей времени выполнения)
```

Циклические зависимости между модулями запрещены.

## 4. Контракты ключевых интерфейсов (`core-api`)

- `RuleSet`:
  - `RuleSetVersion version()`
  - `ValidationResult validate(GameSnapshot snapshot, SeatIdentifier seat, PlayerAction action)`
  - `TransitionResult apply(GameSnapshot snapshot, SeatIdentifier seat, PlayerAction action)`
  - `boolean isTerminal(GameSnapshot snapshot)`
- `ViewProjector`:
  - `PlayerView project(GameSnapshot snapshot, SeatIdentifier viewerSeat, Set<String> roles)`
- `GameSessionCoordinator`:
  - `GameSnapshot currentSnapshot()`
  - `StepExecutionOutcome submit(SeatIdentifier seat, PlayerAction action)`
  - `StepExecutionOutcome submitExpectingStep(long expectedStep, SeatIdentifier seat, PlayerAction action)`

## 5. Границы ошибок

- **Штатный отказ проверки:** возвращается `ValidationResult.Rejected(RejectionReason, String detailMessage)`. Снимок и состояние генератора случайных чисел не изменяются.
- **Нарушение контракта или повреждение инварианта:** выбрасываются стандартные непроверяемые исключения (`IllegalArgumentException`, `IllegalStateException`) с полным русскоязычным сообщением и контекстом без самописных обёрток над исключениями.