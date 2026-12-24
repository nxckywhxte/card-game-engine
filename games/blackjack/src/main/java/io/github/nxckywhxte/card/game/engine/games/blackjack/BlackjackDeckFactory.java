package io.github.nxckywhxte.card.game.engine.games.blackjack;

import io.github.nxckywhxte.card.game.engine.core.CardCatalog;
import io.github.nxckywhxte.card.game.engine.core.CardSpecification;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Фабрика стандартного каталога из пятидесяти двух карт для блэкджека. */
public final class BlackjackDeckFactory {

  private static final List<String> SUITS = List.of("SPADES", "HEARTS", "DIAMONDS", "CLUBS");
  private static final List<String> RANKS =
      List.of(
          "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN", "EIGHT", "NINE", "TEN", "JACK", "QUEEN",
          "KING", "ACE");

  private BlackjackDeckFactory() {}

  /**
   * Создаёт неизменяемый каталог из пятидесяти двух стандартных карт.
   *
   * @return каталог карт для партии в блэкджек
   */
  public static CardCatalog createStandardCatalog() {
    List<CardSpecification> specs = new ArrayList<>(SUITS.size() * RANKS.size());
    for (String suit : SUITS) {
      String color = ("HEARTS".equals(suit) || "DIAMONDS".equals(suit)) ? "RED" : "BLACK";
      for (String rank : RANKS) {
        specs.add(
            new CardSpecification(
                suit,
                rank,
                color,
                Set.of("STANDARD_52"),
                Map.of("value", String.valueOf(baseValueOf(rank)))));
      }
    }
    return CardCatalog.of(specs);
  }

  /**
   * Возвращает базовую стоимость карты без учёта мягкого туза.
   *
   * @param rank достоинство карты
   * @return числовая стоимость карты
   */
  public static int baseValueOf(String rank) {
    return switch (rank) {
      case "TWO" -> 2;
      case "THREE" -> 3;
      case "FOUR" -> 4;
      case "FIVE" -> 5;
      case "SIX" -> 6;
      case "SEVEN" -> 7;
      case "EIGHT" -> 8;
      case "NINE" -> 9;
      case "TEN", "JACK", "QUEEN", "KING" -> 10;
      case "ACE" -> 11;
      default -> throw new IllegalArgumentException("Неизвестное достоинство карты: " + rank);
    };
  }
}
