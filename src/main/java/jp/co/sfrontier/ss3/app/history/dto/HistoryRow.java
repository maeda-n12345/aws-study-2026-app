package jp.co.sfrontier.ss3.app.history.dto;

import lombok.Data;

/**
 * 対戦履歴に表示する一行分の情報
 */
@Data
public class HistoryRow {

	/**
	 * ユーザー名
	 */
	private String userName;

	/**
	 * "じゃんけん"/"あっちむいてほい"（表示用）
	 */
	private String gameTypeName;

	/**
	 * 対戦日時
	 */
	private String executeDatetime;
	
	/**
	 * 親カードのスート
	 */
	private Integer parentCardSuit;
	
	/**
	 * 親カードの数字
	 */
	private Integer parentCardRank;
	
	/**
	 * 親カード情報
	 */
	private String parentCard;
	
	/**
	 * 子カードのスート
	 */
	private Integer childCardSuit;
	/**
	 * 子カードの数字
	 */
	private Integer childCardRank;
	
	/**
	 * 子カード情報
	 */
	private String childCard;
	
	/**
	 * プレイヤーの予想
	 */
	private String expectation;

	/**
	 * 対戦相手
	 */
	private String opponent;

	/**
	 * 勝敗
	 */
	private String result;
}
