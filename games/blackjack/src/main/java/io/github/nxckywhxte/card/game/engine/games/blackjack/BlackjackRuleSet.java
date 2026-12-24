package io.github.nxckywhxte.card.game.engine.games.blackjack;

import io.github.nxckywhxte.card.game.engine.core.CardCatalog;
import io.github.nxckywhxte.card.game.engine.core.CardIdentifier;
import io.github.nxckywhxte.card.game.engine.core.GameAction;
import io.github.nxckywhxte.card.game.engine.core.GameEvent;
import io.github.nxckywhxte.card.game.engine.core.GameSnapshot;
import io.github.nxckywhxte.card.game.engine.core.PhaseDescriptor;
import io.github.nxckywhxte.card.game.engine.core.SeatIdentifier;
import io.github.nxckywhxte.card.game.engine.core.ValidationResult;
import io.github.nxckywhxte.card.game.engine.core.VisibilityPolicy;
import io.github.nxckywhxte.card.game.engine.core.ZoneIdentifier;
import io.github.nxckywhxte.card.game.engine.core.ZoneSnapshot;
import io.github.nxckywhxte.card.game.engine.runtime.DeterministicRng;
import io.github.nxckywhxte.card.game.engine.runtime.RuleSet;
import io.github.nxckywhxte.card.game.engine.runtime.TransitionOutcome;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Минимальный набор правил блэкджека для проверки вертикального среза движка. */
public final class BlackjackRuleSet implements RuleSet {

  /** Версия набора правил для контроля совместимости повторов. */
  public static final String RULESET_VERSION = "blackjack-slice-1.0.0";

  /** Идентификатор места игрока. */
  public static final SeatIdentifier PLAYER_SEAT = new SeatIdentifier("player");

  /** Идентификатор места дилера. */
  public static final SeatIdentifier DEALER_SEAT = new SeatIdentifier("dealer");

  /** Область хранения основной колоды (закрытая). */
  public static final ZoneIdentifier STOCK_ZONE = new ZoneIdentifier("STOCK");

  /** Область хранения руки игрока. */
  public static final ZoneIdentifier PLAYER_HAND = new ZoneIdentifier("PLAYER_HAND");

  /** Область хранения руки дилера. */
  public static final ZoneIdentifier DEALER_HAND = new ZoneIdentifier("DEALER_HAND");

  @Override
  public String version() {
    return RULESET_VERSION;
  }

  @Override
  public GameSnapshot initialSnapshot(CardCatalog catalog, long seed) {
    Objects.requireNonNull(catalog, "Каталог карт не может быть пустой ссылкой");
    DeterministicRng rng = DeterministicRng.fromSeed(seed);

    List<CardIdentifier> deck = shuffledDeck(catalog.size(), rng);
    Map<ZoneIdentifier, ZoneSnapshot> zones = createInitialZones(deck);

    PhaseDescriptor initialPhase =
        new PhaseDescriptor.StandardPhase("WAIT_START", Set.of(PLAYER_SEAT));
    return new GameSnapshot(RULESET_VERSION, 0L, initialPhase, zones, rng.snapshot());
  }

  private static List<CardIdentifier> shuffledDeck(int catalogSize, DeterministicRng rng) {
    int[] order = new int[catalogSize];
    for (int i = 0; i < order.length; i++) {
      order[i] = i;
    }
    rng.shuffleInts(order);

    List<CardIdentifier> deck = new ArrayList<>(order.length);
    for (int cardIndex : order) {
      deck.add(new CardIdentifier(cardIndex));
    }
    return deck;
  }

  private static Map<ZoneIdentifier, ZoneSnapshot> createInitialZones(List<CardIdentifier> deck) {
    Map<ZoneIdentifier, ZoneSnapshot> zones = new LinkedHashMap<>();
    zones.put(
        STOCK_ZONE, new ZoneSnapshot(STOCK_ZONE, Optional.empty(), VisibilityPolicy.HIDDEN, deck));
    zones.put(
        PLAYER_HAND,
        new ZoneSnapshot(
            PLAYER_HAND, Optional.of(PLAYER_SEAT), VisibilityPolicy.OWNER_ONLY, List.of()));
    zones.put(
        DEALER_HAND,
        new ZoneSnapshot(
            DEALER_HAND, Optional.of(DEALER_SEAT), VisibilityPolicy.PUBLIC, List.of()));
    return zones;
  }

  @Override
  public ValidationResult validate(
      CardCatalog catalog, GameSnapshot currentSnapshot, GameAction action) {
    Objects.requireNonNull(catalog, "Каталог карт не может быть пустой ссылкой");
    Objects.requireNonNull(
        currentSnapshot, "Текущий снимок состояния не может быть пустой ссылкой");
    Objects.requireNonNull(action, "Действие участника не может быть пустой ссылкой");

    if (currentSnapshot.phase() instanceof PhaseDescriptor.TerminalPhase) {
      return new ValidationResult.Rejected("MATCH_FINISHED", "Партия уже завершена");
    }

    return switch (action) {
      case GameAction.StartMatch _ when "WAIT_START".equals(currentSnapshot.phase().name()) ->
          new ValidationResult.Accepted();
      case GameAction.StartMatch _ ->
          new ValidationResult.Rejected("ALREADY_STARTED", "Партия уже запущена");
      case GameAction.PassTurn pass
          when "PLAYER_TURN".equals(currentSnapshot.phase().name())
              && PLAYER_SEAT.equals(pass.actorSeat()) ->
          new ValidationResult.Accepted();
      case GameAction.PassTurn _ ->
          new ValidationResult.Rejected(
              "INVALID_TURN", "Передача хода недопустима на текущем этапе");
      default ->
          new ValidationResult.Rejected(
              "UNSUPPORTED_ACTION",
              "Действие не поддерживается на этапе " + currentSnapshot.phase().name());
    };
  }

  @Override
  public TransitionOutcome apply(
      CardCatalog catalog, GameSnapshot currentSnapshot, GameAction action) {
    ValidationResult validation = validate(catalog, currentSnapshot, action);
    if (validation instanceof ValidationResult.Rejected rejected) {
      return new TransitionOutcome.Rejected(rejected);
    }

    long nextStep = currentSnapshot.stepNumber() + 1L;
    return switch (action) {
      case GameAction.StartMatch start -> applyStart(currentSnapshot, nextStep, start.seed());
      case GameAction.PassTurn _ -> applyStand(catalog, currentSnapshot, nextStep);
      default ->
          throw new IllegalStateException(
              "Недопустимое действие после успешной проверки: " + action);
    };
  }

  private TransitionOutcome.Applied applyStart(GameSnapshot snapshot, long nextStep, long seed) {
    List<CardIdentifier> stock = new ArrayList<>(snapshot.zones().get(STOCK_ZONE).cards());
    List<CardIdentifier> player = new ArrayList<>();
    List<CardIdentifier> dealer = new ArrayList<>();
    List<GameEvent> events = new ArrayList<>();

    events.add(new GameEvent.MatchStarted(nextStep, seed));
    moveTopCard(stock, player, PLAYER_HAND, nextStep, events);
    moveTopCard(stock, dealer, DEALER_HAND, nextStep, events);
    moveTopCard(stock, player, PLAYER_HAND, nextStep, events);
    moveTopCard(stock, dealer, DEALER_HAND, nextStep, events);

    PhaseDescriptor nextPhase =
        new PhaseDescriptor.StandardPhase("PLAYER_TURN", Set.of(PLAYER_SEAT));
    events.add(new GameEvent.PhaseChanged(nextStep, snapshot.phase(), nextPhase));

    Map<ZoneIdentifier, ZoneSnapshot> nextZones = new LinkedHashMap<>(snapshot.zones());
    nextZones.put(
        STOCK_ZONE, new ZoneSnapshot(STOCK_ZONE, Optional.empty(), VisibilityPolicy.HIDDEN, stock));
    nextZones.put(
        PLAYER_HAND,
        new ZoneSnapshot(
            PLAYER_HAND, Optional.of(PLAYER_SEAT), VisibilityPolicy.OWNER_ONLY, player));
    nextZones.put(
        DEALER_HAND,
        new ZoneSnapshot(DEALER_HAND, Optional.of(DEALER_SEAT), VisibilityPolicy.PUBLIC, dealer));

    GameSnapshot nextSnapshot =
        new GameSnapshot(RULESET_VERSION, nextStep, nextPhase, nextZones, snapshot.rngSnapshot());
    return new TransitionOutcome.Applied(nextSnapshot, events);
  }

  private TransitionOutcome.Applied applyStand(
      CardCatalog catalog, GameSnapshot snapshot, long nextStep) {
    List<CardIdentifier> stock = new ArrayList<>(snapshot.zones().get(STOCK_ZONE).cards());
    List<CardIdentifier> dealer = new ArrayList<>(snapshot.zones().get(DEALER_HAND).cards());
    List<GameEvent> events = new ArrayList<>();

    while (handScore(catalog, dealer) < 17 && !stock.isEmpty()) {
      moveTopCard(stock, dealer, DEALER_HAND, nextStep, events);
    }

    int playerScore = handScore(catalog, snapshot.zones().get(PLAYER_HAND).cards());
    int dealerScore = handScore(catalog, dealer);
    String summary = resolveSummary(playerScore, dealerScore);

    PhaseDescriptor terminal = new PhaseDescriptor.TerminalPhase("FINISHED", summary);
    events.add(new GameEvent.PhaseChanged(nextStep, snapshot.phase(), terminal));
    events.add(new GameEvent.MatchFinished(nextStep, summary));

    Map<ZoneIdentifier, ZoneSnapshot> nextZones = new LinkedHashMap<>(snapshot.zones());
    nextZones.put(
        STOCK_ZONE, new ZoneSnapshot(STOCK_ZONE, Optional.empty(), VisibilityPolicy.HIDDEN, stock));
    nextZones.put(
        DEALER_HAND,
        new ZoneSnapshot(DEALER_HAND, Optional.of(DEALER_SEAT), VisibilityPolicy.PUBLIC, dealer));

    GameSnapshot nextSnapshot =
        new GameSnapshot(RULESET_VERSION, nextStep, terminal, nextZones, snapshot.rngSnapshot());
    return new TransitionOutcome.Applied(nextSnapshot, events);
  }

  private static void moveTopCard(
      List<CardIdentifier> stock,
      List<CardIdentifier> target,
      ZoneIdentifier targetZone,
      long stepNumber,
      List<GameEvent> events) {
    CardIdentifier card = stock.removeLast();
    target.add(card);
    events.add(new GameEvent.CardMoved(stepNumber, card, STOCK_ZONE, targetZone));
  }

  /**
   * Подсчитывает сумму очков руки с учётом понижения тузов с одиннадцати до одного при переборе.
   *
   * @param catalog каталог карт партии
   * @param hand список идентификаторов карт в руке
   * @return итоговое количество очков
   */
  public static int handScore(CardCatalog catalog, List<CardIdentifier> hand) {
    int sum = 0;
    int aces = 0;
    for (CardIdentifier cardId : hand) {
      String rank = catalog.specificationOf(cardId).rank();
      sum += BlackjackDeckFactory.baseValueOf(rank);
      if ("ACE".equals(rank)) {
        aces++;
      }
    }
    while (sum > 21 && aces > 0) {
      sum -= 10;
      aces--;
    }
    return sum;
  }

  private static String resolveSummary(int playerScore, int dealerScore) {
    if (playerScore > 21) {
      return "Победа дилера: перебор у игрока (" + playerScore + ")";
    }
    if (dealerScore > 21) {
      return "Победа игрока: перебор у дилера (" + dealerScore + ")";
    }
    if (playerScore > dealerScore) {
      return "Победа игрока: " + playerScore + " против " + dealerScore;
    }
    if (dealerScore > playerScore) {
      return "Победа дилера: " + dealerScore + " против " + playerScore;
    }
    return "Ничья: " + playerScore + " против " + dealerScore;
  }
}
