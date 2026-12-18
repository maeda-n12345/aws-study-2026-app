
package jp.co.sfrontier.ss3.app.statistics.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 対戦成績画面に表示する総合成績と、ゲーム種別ごとの対戦成績を保持するDTO。
 */
@Getter
@RequiredArgsConstructor
public class StatisticsPage {

    /** 総対戦回数 */
    private final long totalMatchCount;

    /** 総勝利数 */
    private final long totalWinCount;

    /** 総敗北数 */
    private final long totalLoseCount;

    /** 総引き分け数 */
    private final long totalDrawCount;

    /** 総合勝率（％） */
    private final BigDecimal totalWinRate;

    /** ゲーム種別ごとの対戦成績 */
    private final List<StatisticsRow> rows;
}
