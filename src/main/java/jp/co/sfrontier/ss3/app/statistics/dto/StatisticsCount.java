package jp.co.sfrontier.ss3.app.statistics.dto;

import jp.co.sfrontier.ss3.app.common.GameType;
import lombok.Data;

/**
 * SQLから取得した1ゲーム種別分の集計結果
 */
@Data
public class StatisticsCount {
	
	/** ゲーム種別 */
	private final GameType gameTypeId;
	
	/** 対戦回数 */
	private final long  matchCount;
	
	/** 勝利数 */
	private final long winCount;
	
	/** 敗北数 */
	private final long loseCount;
	
    /** 引き分け数 */
    private final long drawCount;
	    
    public StatisticsCount(int gameTypeId, long  matchCount, long winCount, long loseCount, long drawCount){
		this.gameTypeId = GameType.fromId(gameTypeId);
		this.matchCount = matchCount;
		this.winCount = winCount;
		this.loseCount = loseCount;
		this.drawCount = drawCount;
	}
	
}
