package jp.co.sfrontier.ss3.app.statistics.repository;

import java.util.List;

import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsCount;

/**
 * 対戦成績の取得を行うためのインターフェース。
 */
public interface StatisticsRepository {

    /**
     * 指定されたユーザーの対戦成績を
     * ゲーム種別ごとに取得する。
     *
     * @param userId ユーザーID
     * @return ゲーム種別ごとの対戦成績の集計結果
     */
    List<StatisticsCount> findStatisticsByUserId(Long userId);

}