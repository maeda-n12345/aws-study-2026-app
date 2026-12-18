
package jp.co.sfrontier.ss3.app.statistics.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * ゲーム種別ごとの対戦成績を画面に表示するためのDTO。
 */
@Getter
@RequiredArgsConstructor
public class StatisticsRow {

    /** ゲーム種別の表示名 */
    private final String gameTypeName;

    /** 対戦回数 */
    private final long matchCount;

    /** 勝利数 */
    private final long winCount;

    /** 敗北数 */
    private final long loseCount;

    /** 引き分け数 */
    private final long drawCount;

    /** 
     * 勝率（％）<p>
     * BigDecimalでは任意精度の小数を扱うことができる。
     */
    private final BigDecimal winRate;
}
