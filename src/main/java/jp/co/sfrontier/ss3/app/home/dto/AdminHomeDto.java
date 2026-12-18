package jp.co.sfrontier.ss3.app.home.dto;

import java.util.List;
import jp.co.sfrontier.ss3.app.history.dto.HistoryRow;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 管理者ホームの表示用データ。 */
@Getter
@RequiredArgsConstructor
public class AdminHomeDto {
    private final AdminHomeStats stats;
    private final List<HistoryRow> recentHistory;
}
