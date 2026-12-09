package jp.co.sfrontier.ss3.app.home.repository;

import java.time.LocalDateTime;
import java.util.List;

import jp.co.sfrontier.ss3.app.history.dto.HistoryRow;
import jp.co.sfrontier.ss3.app.home.dto.AdminHomeStats;
import jp.co.sfrontier.ss3.app.home.dto.UserHomeStats;

public interface HomeRepository {
    /** 指定ユーザの全戦績と当月のプレイ日数を取得する。 */
    UserHomeStats findUserStats(Long userId, LocalDateTime monthStart, LocalDateTime nextMonthStart);

    /** CPU・管理者を除くユーザの利用状況。 */
    AdminHomeStats findAdminStats();

    /** CPU・管理者を除く最新の対戦履歴。 */
    List<HistoryRow> findAdminRecentHistory(int limit);
}
