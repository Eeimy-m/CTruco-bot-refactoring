package com.local.aah.refactor.me;

import com.bueno.spi.model.CardRank;
import com.bueno.spi.model.CardToPlay;
import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;
import com.bueno.spi.service.BotServiceProvider;

import java.util.Comparator;
import java.util.List;

public class RefactorMePleaseBot implements BotServiceProvider {
    private static final int MAO_DE_ONZE = 11;
    private static final int MAX_HAND_POINTS = 12;
    private static final int RELATIVE_VALUE_THRESHOLD = 8;

    @Override
    public boolean getMaoDeOnzeResponse(GameIntel intel) {
        if (intel.getOpponentScore() == MAO_DE_ONZE) {
            return true;
        }
        HandStrength handStrength = HandEvaluator.getPowerRankFirstRound(
                intel.getCards(),
                intel.getVira());

        return handStrength == HandStrength.GOOD || handStrength == HandStrength.EXCELLENT;
    }

    @Override
    public boolean decideIfRaises(GameIntel intel) {
        if (cannotRaise(intel)) {
            return false;
        }

        List<GameIntel.RoundResult> rounds = intel.getRoundResults();

        if (rounds.isEmpty()) {
            return shouldRaiseOnFirstRound(intel);
        }

        return shouldRaiseAfterFirstRound(intel, rounds.get(0));
    }

    @Override
    public CardToPlay chooseCard(GameIntel intel) {
        if (isFirstRound(intel)) {
            return chooseCardFirstRound(intel);
        } else {
            return chooseCardSubsequentRound(intel);
        }
    }

    private boolean isFirstRound(GameIntel intel) {
        return intel.getRoundResults().isEmpty();
    }

    private CardToPlay chooseCardFirstRound(GameIntel intel) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (HandEvaluator.hasCopasAndZap(hand, vira)) {
            return CardToPlay.of(HandEvaluator.getWeakestCardInHand(intel));
        }

        if (intel.getOpponentCard().isEmpty()) {
            return CardToPlay.of(HandEvaluator.getStrongestCardInHand(intel));
        }

        TrucoCard opponentCard = intel.getOpponentCard().orElseThrow();
        TrucoCard strongestCardInHand = HandEvaluator.getStrongestCardInHand(intel);

        if (strongestCardInHand.compareValueTo(opponentCard, vira) <= 0) {
            return CardToPlay.of(HandEvaluator.getWeakestCardInHand(intel));
        }

        if (opponentCard.relativeValue(vira) < RELATIVE_VALUE_THRESHOLD) {
            return CardToPlay.of(
                    HandEvaluator.weakestCapableOfWin(opponentCard, vira, hand)
            );
        }

        return CardToPlay.of(strongestCardInHand);
    }

    private CardToPlay chooseCardSubsequentRound(GameIntel intel) {
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        TrucoCard vira = intel.getVira();
        List<TrucoCard> hand = intel.getCards();

        if (opponentCardIsHiddenOrZap(intel)) {
            return CardToPlay.of(HandEvaluator.getWeakestCardInHand(intel));
        }

        GameIntel.RoundResult firstRoundResult = rounds.get(0);

        if (firstRoundResult == GameIntel.RoundResult.DREW || firstRoundResult == GameIntel.RoundResult.LOST) {
            return CardToPlay.of(HandEvaluator.getStrongestCardInHand(intel));
        }

        if (firstRoundResult == GameIntel.RoundResult.WON) {
            TrucoCard strongestCardInHand = HandEvaluator.getStrongestCardInHand(intel);
            TrucoCard weakestCardInHand = HandEvaluator.getWeakestCardInHand(intel);

            if (strongestCardInHand.isZap(vira) && rounds.size() == 1) {
                return CardToPlay.of(weakestCardInHand);
            }
        }

        return CardToPlay.of(hand.get(0));
    }

    private boolean opponentCardIsHiddenOrZap(GameIntel intel) {
        TrucoCard vira = intel.getVira();

        return intel.getOpponentCard()
                .map(opponentCard ->
                        opponentCard.getRank().equals(CardRank.HIDDEN) ||
                                opponentCard.isZap(vira)
                )
                .orElse(false);
    }


    @Override
    public int getRaiseResponse(GameIntel intel) {
        List<GameIntel.RoundResult> rounds = intel.getRoundResults();
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        HandStrength handStrength = HandEvaluator.getPowerRankFirstRound(hand, vira);

        if (HandEvaluator.hasTwoManilhas(intel)) return 0;

        if (!rounds.isEmpty()) {
            if (rounds.get(0).equals(GameIntel.RoundResult.WON)) {
                handStrength = HandEvaluator.getPowerRankSecondRound(hand, vira);
                return switch (handStrength) {
                    case EXCELLENT -> RaiseResponse.RAISE.getValue();
                    case GOOD -> RaiseResponse.ACCEPT.getValue();
                    default -> RaiseResponse.RUN.getValue();
                };
            }
            return RaiseResponse.RUN.getValue();
        }

        return switch (handStrength) {
            case EXCELLENT -> RaiseResponse.RAISE.getValue();
            case GOOD -> RaiseResponse.ACCEPT.getValue();
            default -> RaiseResponse.RUN.getValue();
        };
    }

    private boolean cannotRaise(GameIntel intel) {
        return intel.getScore() == MAO_DE_ONZE ||
                intel.getOpponentScore() == MAO_DE_ONZE ||
                intel.getHandPoints() == MAX_HAND_POINTS;
    }

    private boolean shouldRaiseOnFirstRound(GameIntel intel) {
        HandStrength handStrength = HandEvaluator.getPowerRankFirstRound(
                intel.getCards(),
                intel.getVira()
        );

        return handStrength == HandStrength.EXCELLENT ||
                handStrength == HandStrength.GOOD;
    }

    private boolean shouldRaiseAfterFirstRound(
            GameIntel intel,
            GameIntel.RoundResult firstRoundResult
    ) {
        List<TrucoCard> hand = intel.getCards();
        TrucoCard vira = intel.getVira();

        if (firstRoundResult == GameIntel.RoundResult.LOST &&
                HandEvaluator.hasCopasAndZap(hand, vira)) {
            return true;
        }

        HandStrength handStrength = HandEvaluator.getPowerRankSecondRound(hand, vira);

        return switch (firstRoundResult) {
            case WON -> handStrength == HandStrength.WEAK ||
                    handStrength == HandStrength.REGULAR;

            case DREW -> handStrength == HandStrength.EXCELLENT;

            case LOST -> handStrength == HandStrength.GOOD ||
                    handStrength == HandStrength.EXCELLENT;
        };
    }

}