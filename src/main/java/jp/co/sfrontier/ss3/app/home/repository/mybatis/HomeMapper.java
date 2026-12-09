
package jp.co.sfrontier.ss3.app.home.repository.mybatis;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import jp.co.sfrontier.ss3.app.history.dto.HistoryRow;
import jp.co.sfrontier.ss3.app.home.dto.AdminHomeStats;
import jp.co.sfrontier.ss3.app.home.dto.UserHomeStats;

/**
 * ホーム画面に表示する統計情報および対戦履歴を取得するMapper。
 */
@Mapper
public interface HomeMapper {

    /**
     * 一般ユーザーホームに表示する統計情報を取得する。
     *
     * @param userId ユーザーID
     * @param winResultId 勝利を表す対戦結果ID
     * @param monthStart 対象月の開始日時
     * @param nextMonthStart 対象月の翌月開始日時
     * @return 一般ユーザーの統計情報
     */
    UserHomeStats findUserStats(
            @Param("userId") Long userId,
            @Param("winResultId") int winResultId,
            @Param("monthStart") LocalDateTime monthStart,
            @Param("nextMonthStart") LocalDateTime nextMonthStart);

    /**
     * 管理者ホームに表示する統計情報を取得する。
     *
     * @param winResultId 勝利を表す対戦結果ID
     * @return 管理者ホーム用の統計情報
     */
    AdminHomeStats findAdminStats(
            @Param("winResultId") int winResultId);

    /**
     * 管理者ホームに表示する直近の対戦履歴を取得する。
     *
     * @param limit 取得件数の上限
     * @return 対戦履歴の一覧
     */
    List<HistoryRow> findAdminRecentHistory(
            @Param("limit") int limit);

}
