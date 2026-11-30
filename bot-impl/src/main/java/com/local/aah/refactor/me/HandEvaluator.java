package com.local.aah.refactor.me;

import com.bueno.spi.model.GameIntel;
import com.bueno.spi.model.TrucoCard;

import java.util.Comparator;
import java.util.List;

final class HandEvaluator {

    private HandEvaluator() {
    }

    static int getHandPower(List<TrucoCard> hand, TrucoCard vira) {
        return hand.stream()
                .mapToInt(card -> card.relativeValue(vira))
                .sum();
    }

    static HandStrength getPowerRankFirstRound(List<TrucoCard> hand, TrucoCard vira     ) {
        int power = getHandPower(hand, vira);

        if (power >= 28 && power <= 36) {
            return HandStrength.EXCELLENT;
        } else if (power >= 20 && power <= 27) {
            return HandStrength.GOOD;
        } else if (power >= 13 && power <= 19) {
            return HandStrength.REGULAR;
        } else {
            return HandStrength.WEAK;
        }
    }

    static HandStrength getPowerRankSecondRound(List<TrucoCard> hand, TrucoCard vira) {
        int power = getHandPower(hand, vira);

        if (power >= 21 && power <= 25) {
            return HandStrength.EXCELLENT;
        } else if (power >= 16 && power <= 20) {
            return HandStrength.GOOD;
        } else if (power >= 11 && power <= 15) {
            return HandStrength.REGULAR;
        } else {
            return HandStrength.WEAK;
        }
    }

    static boolean hasTwoManilhas(GameIntel intel) {
        long manilhaCount = intel.getCards().stream()
                .filter(card -> card.isManilha(intel.getVira()))
                .count();

        return manilhaCount == 2;
    }

    static boolean hasCopasAndZap(List<TrucoCard> hand, TrucoCard vira) {
        boolean hasCopas = hand.stream()
                .anyMatch(card -> card.isCopas(vira));

        boolean hasZap = hand.stream()
                .anyMatch(card -> card.isZap(vira));

        return hasCopas && hasZap;
    }

    static TrucoCard weakestCapableOfWin(TrucoCard opponentCard, TrucoCard vira, List<TrucoCard> hand) {
        TrucoCard weakestCard = null;

        for (TrucoCard card : hand) {
            if (weakestCard == null ||
                    card.compareValueTo(opponentCard, vira) > 0) {

                if (weakestCard == null ||
                        card.compareValueTo(weakestCard, vira) < 0) {
                    weakestCard = card;
                }
            }
        }

        return weakestCard;
    }

    static TrucoCard getExtremeCardInHand(GameIntel intel, Comparator<TrucoCard> comparator) {
        return intel.getCards()
                .stream()
                .min(comparator)
                .orElseThrow();
    }

    static TrucoCard getStrongestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();

        return getExtremeCardInHand(
                intel,
                Comparator.<TrucoCard>comparingInt(card -> card.relativeValue(vira)).reversed()
        );
    }

    static TrucoCard getWeakestCardInHand(GameIntel intel) {
        TrucoCard vira = intel.getVira();

        return getExtremeCardInHand(
                intel,
                Comparator.comparingInt(card -> card.relativeValue(vira))
        );
    }
}