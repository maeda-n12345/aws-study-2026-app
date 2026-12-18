
package jp.co.sfrontier.ss3.app.home.repository.mybatis;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.history.dto.HistoryRow;
import jp.co.sfrontier.ss3.app.home.dto.AdminHomeStats;
import jp.co.sfrontier.ss3.app.home.dto.UserHomeStats;
import jp.co.sfrontier.ss3.app.home.repository.HomeRepository;
import lombok.RequiredArgsConstructor;

/**
 * MyBatisを利用して、ホーム画面に表示する
 * 統計情報および対戦履歴を取得するRepository実装クラス。
 */
@Repository
@RequiredArgsConstructor
public class MyBatisHomeRepository implements HomeRepository {

    /** ホーム画面のデータ取得を行うMapper */
    private final HomeMapper homeMapper;

    /**
     * 一般ユーザーホームに表示する統計情報を取得する。
     *
     * @param userId ユーザーID
     * @param monthStart 対象月の開始日時
     * @param nextMonthStart 対象月の翌月開始日時
     * @return 一般ユーザーの統計情報
     */
    @Override
    public UserHomeStats findUserStats(
            Long userId,
            LocalDateTime monthStart,
            LocalDateTime nextMonthStart) {

        return homeMapper.findUserStats(
                userId,
                GameResult.WIN.getId(),
                monthStart,
                nextMonthStart);
    }

    /**
     * 管理者ホームに表示する統計情報を取得する。
     *
     * @return 管理者ホーム用の統計情報
     */
    @Override
    public AdminHomeStats findAdminStats() {

        return homeMapper.findAdminStats(GameResult.WIN.getId());
    }

    /**
     * 管理者ホームに表示する直近の対戦履歴を取得する。
     *
     * @param limit 取得件数の上限
     * @return 対戦履歴の一覧
     */
    @Override
    public List<HistoryRow> findAdminRecentHistory(int limit) {

        return homeMapper.findAdminRecentHistory(limit);
    }

}
