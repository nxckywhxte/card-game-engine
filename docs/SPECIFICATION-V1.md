# Спецификация контрактов версии `1.0.0`

Документ задаёт прикладной контракт переходов, видимости, многошаговых действий, внеочередных реакций, одновременных заявок, повторов и версионирования правил для корневого пакета `io.github.nxckywhxte.card.game.engine`.

## 1. Модель идентификаторов и каталога карт

- `CardIdentifier(int value)` — неотрицательный идентификатор экземпляра карты в пределах партии.
- `SeatIdentifier(int value)` — неотрицательный идентификатор места за столом.
- `ZoneIdentifier(String name)` — каноническое имя области хранения.
- `CardSpecification` — неизменяемая запись признаков карты (канонический ключ, атрибуты, метки).
- `CardCatalog` — неизменяемый справочник партии, сопоставляющий `CardIdentifier` и `CardSpecification` с проверкой отсутствия дубликатов при создании.

## 2. Замкнутые иерархии протокола

- `ValidationResult`:
  - `Accepted`
  - `Rejected(RejectionReason reason, String detailMessage)`
- `PlayerAction`:
  - `StartRound`
  - `PlayCard(CardIdentifier card, ZoneIdentifier targetZone)`
  - `DrawCard(ZoneIdentifier sourceZone, int count)`
  - `PassTurn`
  - `SubmitBid(String payload)`
  - `RespondReaction(String payload)`
  - `SelectTarget(SeatIdentifier targetSeat, ZoneIdentifier targetZone)`
  - `CompositeAction(List<PlayerAction> steps)` — только для неделимых макрокоманд без промежуточного выбора.
- `GameEvent`:
  - `RoundStarted(long step, int roundNumber)`
  - `CardMoved(long step, CardIdentifier card, ZoneIdentifier from, ZoneIdentifier to)`
  - `CardsCountDisclosed(long step, ZoneIdentifier zone, int count)`
  - `PhaseChanged(long step, String previousPhase, String currentPhase)`
  - `BidWindowOpened(long step, int roundNumber)`
  - `BidRecorded(long step, SeatIdentifier seat)`
  - `BidWindowClosed(long step, int roundNumber)`
  - `ScoreAdjusted(long step, SeatIdentifier seat, long delta, long total)`
  - `GameCompleted(long step, String summary)`

## 3. Политики видимости и маскирование

| Политика | Наблюдатель / другое место | Владелец места | Роль с доступом | Сериализация `PlayerView` |
| :--- | :--- | :--- | :--- | :--- |
| `PUBLIC` | Полный список карт | Полный список карт | Полный список карт | Содержит идентификаторы и описания |
| `OWNER_ONLY` | Только счётчик карт | Полный список карт | Полный список карт (если разрешено) | Для чужих мест идентификаторы скрытых карт отсутствуют |
| `HIDDEN_ALL` | Только счётчик карт | Только счётчик карт | Полный список карт (если разрешено) | Идентификаторы скрытых карт отсутствуют |
| `ROLE_BASED` | По матрице доступа этапа | По матрице доступа этапа | Полный список карт | Строгая фильтрация до сериализации |

## 4. Многошаговые, внеочередные и одновременные сценарии

- **Многошаговые действия:** фиксируются явным подэтапом и списком допустимых мест и типов действий.
- **Внеочередные реакции:** активны только в окне реакции с явным пределом вложенности и правилом закрытия.
- **Одновременные заявки:** накапливаются в неизменяемом отображении откликов по `SeatIdentifier`; переход к расчёту выполняется только при закрытии окна или достижении кворума по правилам игры.

## 5. Версионирование и целостность повторов

- Любое изменение правил, способное изменить допустимость хода, порядок случайных выборок или состав событий, обязано увеличивать версию набора правил.
- Контрольная точка фиксирует номер шага, отпечаток состояния и версию набора правил для проверки целостности при перемотке.