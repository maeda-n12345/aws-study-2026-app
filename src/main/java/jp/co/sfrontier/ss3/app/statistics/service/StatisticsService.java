
package jp.co.sfrontier.ss3.app.statistics.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jp.co.sfrontier.ss3.app.common.GameType;
import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsCount;
import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsPage;
import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsRow;
import jp.co.sfrontier.ss3.app.statistics.repository.StatisticsRepository;
import lombok.RequiredArgsConstructor;

/**
 * ユーザーの対戦成績の取得および算出を行うクラス。
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    /** 対戦成績を取得するRepository */
    private final StatisticsRepository repository;

    /**
     * 指定されたユーザーの対戦成績を取得する。
     *
     * @param userId ユーザーID
     * @return 画面表示用の対戦成績
     */
    public StatisticsPage findStatistics(Long userId) {

        Objects.requireNonNull(userId);

        List<StatisticsCount> counts =
                repository.findStatisticsByUserId(userId);

        List<StatisticsRow> rows = createRows(counts);

        //総合成績の算出
        long totalMatchCount = rows.stream()
                .mapToLong(StatisticsRow::getMatchCount)
                .sum();

        long totalWinCount = rows.stream()
                .mapToLong(StatisticsRow::getWinCount)
                .sum();

        long totalLoseCount = rows.stream()
                .mapToLong(StatisticsRow::getLoseCount)
                .sum();

        long totalDrawCount = rows.stream()
                .mapToLong(StatisticsRow::getDrawCount)
                .sum();

        BigDecimal totalWinRate =
                calculateWinRate(totalWinCount, totalMatchCount);

        return new StatisticsPage(
                totalMatchCount,
                totalWinCount,
                totalLoseCount,
                totalDrawCount,
                totalWinRate,
                rows);
    }

    /**
     * ゲーム種別ごとの画面表示用DTOを生成する。
     * 対戦履歴が存在しないゲーム種別は0件として扱う。
     *
     * @param counts 対戦成績の集計結果
     * @return ゲーム種別ごとの対戦成績
     */
    private List<StatisticsRow> createRows(
            List<StatisticsCount> counts) {

        Map<GameType, StatisticsCount> countMap = counts.stream()
                .collect(Collectors.toMap(
                        StatisticsCount::getGameTypeId,
                        Function.identity()));

        List<StatisticsRow> rows = new ArrayList<>();

        for (GameType gameType : GameType.values()) {

        	//Mapに指定したキーが存在すれば、その値を取得。存在しなければ、第2引数に指定した値を返す
            StatisticsCount count = countMap.getOrDefault(
                    gameType,
                    new StatisticsCount(gameType.getId(), 0, 0, 0, 0));

            BigDecimal winRate = calculateWinRate(
                    count.getWinCount(),
                    count.getMatchCount());

            rows.add(new StatisticsRow(
                    gameType.getLabel(),
                    count.getMatchCount(),
                    count.getWinCount(),
                    count.getLoseCount(),
                    count.getDrawCount(),
                    winRate));
        }

        return rows;
    }

    /**
     * 勝率を算出する。
     * 小数点第2位以下を切り捨て、
     * 対戦回数が0回の場合は0.0を返す。
     *
     * @param winCount 勝利数
     * @param matchCount 対戦回数
     * @return 勝率（％）
     */
    private BigDecimal calculateWinRate(
            long winCount, long matchCount) {

    	//対戦回数が0回の場合に、0除算による ArithmeticExceptionが発生することを防ぐ
        if (matchCount == 0) {
            return BigDecimal.ZERO.setScale(1);
        }

        //勝率の計算
        return BigDecimal.valueOf(winCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(matchCount),
                        1,
                        RoundingMode.DOWN);
    }
}
