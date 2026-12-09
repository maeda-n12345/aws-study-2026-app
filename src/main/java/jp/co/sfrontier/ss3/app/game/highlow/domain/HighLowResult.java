package jp.co.sfrontier.ss3.app.game.highlow.domain;

import jp.co.sfrontier.ss3.app.common.GameResult;

/** 
 * 1回分の対戦結果。連勝数はこの対戦終了時点の値。
 */
public record HighLowResult(
        Card dealerCard,
        Card playerCard,
        Prediction prediction,
        GameResult gameResult,
        int winningStreak) {
}
