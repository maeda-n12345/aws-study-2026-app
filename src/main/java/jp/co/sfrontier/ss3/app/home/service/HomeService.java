package jp.co.sfrontier.ss3.app.home.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import jp.co.sfrontier.ss3.app.auth.service.LoginUserDetails;
import jp.co.sfrontier.ss3.app.history.service.HistoryService;
import jp.co.sfrontier.ss3.app.home.dto.AdminHomeDto;
import jp.co.sfrontier.ss3.app.home.dto.UserHomeDto;
import jp.co.sfrontier.ss3.app.home.dto.UserHomeStats;
import jp.co.sfrontier.ss3.app.home.repository.HomeRepository;
import lombok.RequiredArgsConstructor;

/** ホーム画面の表示に必要な情報を取得する。 */
@Service
@RequiredArgsConstructor
public class HomeService {
    private static final int RECENT_HISTORY_SIZE = 5;
    private final HomeRepository homeRepository;
    private final HistoryService historyService;

    @Transactional(readOnly = true)
    public UserHomeDto findUserHome(LoginUserDetails loginUser) {
        Long userId = Objects.requireNonNull(loginUser.getUser().getUserId());

        // 履歴登録と同じく、アプリケーションのローカル日時を使用する。
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime nextMonthStart = monthStart.plusMonths(1);
        UserHomeStats stats = homeRepository.findUserStats(userId, monthStart, nextMonthStart);

        BigDecimal winRate = stats.getTotalGames() == 0
                ? BigDecimal.ZERO.setScale(1)
                : BigDecimal.valueOf(stats.getTotalWins()).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(stats.getTotalGames()), 1, RoundingMode.HALF_UP);
        stats.setWinRate(winRate);

        // 既存の権限制御・並び順・ページング処理を再利用する。
        var recentHistory = historyService.findPage(loginUser, null, 1, RECENT_HISTORY_SIZE).getRows();
        return new UserHomeDto(stats, recentHistory);
    }

    /** 管理者向けの集計・最新履歴を取得する。 */
    @Transactional(readOnly = true)
    public AdminHomeDto findAdminHome(LoginUserDetails loginUser) {
        if (loginUser == null || loginUser.getAuthorities().stream()
                .noneMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()))) {
            throw new AccessDeniedException("管理者権限が必要です。");
        }
        var stats = homeRepository.findAdminStats();
        var rate = stats.getAverageWinRate();
        stats.setAverageWinRate((rate == null ? BigDecimal.ZERO : rate)
                .setScale(1, RoundingMode.HALF_UP));
        return new AdminHomeDto(stats, homeRepository.findAdminRecentHistory(RECENT_HISTORY_SIZE));
    }
}
