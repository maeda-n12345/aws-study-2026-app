package jp.co.sfrontier.ss3.app.home.dto;

import java.math.BigDecimal;

import lombok.Data;

/** 一般ユーザの戦績集計結果。 */
@Data
public class UserHomeStats {
    private long totalGames;
    private long totalWins;
    private long monthlyPlayDays;
    private BigDecimal winRate;
}
