package jp.co.sfrontier.ss3.app.game.highlow.service;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card.Suit;

/**
 * 52枚の中からランダムにカードを引く
 */
@Component
public class RandomCardProvider {

    private static final Suit[] SUITS = Suit.values();
    /**
     * カードの抽選
     * @return ランダムなカード
     */
    public Card draw() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new Card(random.nextInt(2, 15), SUITS[random.nextInt(SUITS.length)]);
    }

    /**
     * カードの抽選<br>
     * 親のカードと同じカードだった場合、引き直す
     * @param dealerCard
     * @return 親とは違うランダムなカード
     */
    public Card drawDifferentFrom(Card dealerCard) {
        Card card;
        do {
            card = draw();
        } while (card.equals(dealerCard));
        return card;
    }
}
