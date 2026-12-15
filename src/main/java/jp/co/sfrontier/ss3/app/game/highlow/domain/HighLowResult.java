package jp.co.sfrontier.ss3.app.game.highlow.domain;

import jp.co.sfrontier.ss3.app.common.GameResult;

/** 
 * ・両者のカード<br>
 * ・プレイヤーの予想<br>
 * ・一回の対戦の勝敗<br>
 * ・現在の連勝数<br>
 * 連勝数はこの対戦終了時点の値。
 */
public record HighLowResult(
        Card dealerCard,
        Card playerCard,
        Prediction prediction,
        GameResult gameResult,
        int winningStreak) {
}
