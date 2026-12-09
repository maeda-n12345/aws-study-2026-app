package jp.co.sfrontier.ss3.app.home.dto;

import java.math.BigDecimal;
import lombok.Data;

/** 管理者ホームのシステム利用状況。 */
@Data
public class AdminHomeStats {
    private long registeredUsers;
    private long totalGames;
    private BigDecimal averageWinRate;
}
