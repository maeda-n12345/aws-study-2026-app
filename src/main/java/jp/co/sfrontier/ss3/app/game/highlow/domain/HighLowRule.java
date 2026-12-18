package jp.co.sfrontier.ss3.app.game.highlow.domain;

import jp.co.sfrontier.ss3.app.common.GameResult;

/**
 * ハイアンドローゲーム固有の処理を提供するクラス
 */
public class HighLowRule {
	/**
	 * プレイヤー側の勝敗を返す
	 * 
	 * @param dealerCard 親のカード
	 * @param playerCard プレイヤーのカード
	 * @param prediction プレイヤーの予想
	 * @return 勝敗
	 */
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
