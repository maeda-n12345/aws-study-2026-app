package jp.co.sfrontier.ss3.app.game.highlow.domain;

import jp.co.sfrontier.ss3.app.common.GameResult;

/**
 * カードの強さを比べ、プレイヤー側の勝敗を返す。
 */
public class HighLowRule {

    public GameResult judge(Card dealerCard, Card playerCard, Prediction prediction) {
        int comparison = Integer.compare(playerCard.rank(), dealerCard.rank());
        boolean correct = switch (prediction) {
            case HIGH -> comparison > 0;
            case LOW -> comparison < 0;
            case EQUAL -> comparison == 0;
        };
        return correct ? GameResult.WIN : GameResult.LOSE;
    }
}
