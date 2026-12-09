package jp.co.sfrontier.ss3.app.home.dto;

import java.util.List;

import jp.co.sfrontier.ss3.app.history.dto.HistoryRow;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 一般ユーザホームの表示用データ。 */
@Getter
@RequiredArgsConstructor
public class UserHomeDto {
    private final UserHomeStats stats;
    private final List<HistoryRow> recentHistory;
}
