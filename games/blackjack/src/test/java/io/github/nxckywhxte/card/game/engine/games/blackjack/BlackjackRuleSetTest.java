package io.github.nxckywhxte.card.game.engine.games.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import io.github.nxckywhxte.card.game.engine.core.CardCatalog;
import io.github.nxckywhxte.card.game.engine.core.GameAction;
import io.github.nxckywhxte.card.game.engine.core.GameSnapshot;
import io.github.nxckywhxte.card.game.engine.core.PhaseDescriptor;
import io.github.nxckywhxte.card.game.engine.runtime.MatchSessionCoordinator;
import io.github.nxckywhxte.card.game.engine.runtime.TransitionOutcome;
import org.junit.jupiter.api.Test;

final class BlackjackRuleSetTest {

  @Test
  void sameSeedProducesIdenticalMatchOutcomeAndEvents() {
    CardCatalog catalog = BlackjackDeckFactory.createStandardCatalog();
    BlackjackRuleSet ruleSet = new BlackjackRuleSet();

    MatchSessionCoordinator first = new MatchSessionCoordinator(catalog, ruleSet, 2026L);
    MatchSessionCoordinator second = new MatchSessionCoordinator(catalog, ruleSet, 2026L);

    assertInstanceOf(
        TransitionOutcome.Applied.class, first.dispatch(new GameAction.StartMatch(0L, 2026L)));
    assertInstanceOf(
        TransitionOutcome.Applied.class, second.dispatch(new GameAction.StartMatch(0L, 2026L)));

    assertInstanceOf(
        TransitionOutcome.Applied.class,
        first.dispatch(new GameAction.PassTurn(1L, BlackjackRuleSet.PLAYER_SEAT)));
    assertInstanceOf(
        TransitionOutcome.Applied.class,
        second.dispatch(new GameAction.PassTurn(1L, BlackjackRuleSet.PLAYER_SEAT)));

    assertEquals(first.currentSnapshot(), second.currentSnapshot());
    assertEquals(first.events(), second.events());
    assertInstanceOf(PhaseDescriptor.TerminalPhase.class, first.currentSnapshot().phase());
  }

  @Test
  void cardCountIsConservedAfterDealAndStand() {
    CardCatalog catalog = BlackjackDeckFactory.createStandardCatalog();
    MatchSessionCoordinator coordinator =
        new MatchSessionCoordinator(catalog, new BlackjackRuleSet(), 7L);

    coordinator.dispatch(new GameAction.StartMatch(0L, 7L));
    coordinator.dispatch(new GameAction.PassTurn(1L, BlackjackRuleSet.PLAYER_SEAT));

    GameSnapshot snapshot = coordinator.currentSnapshot();
    int totalCards = snapshot.zones().values().stream().mapToInt(zone -> zone.cards().size()).sum();

    assertEquals(52, totalCards);
  }
}
