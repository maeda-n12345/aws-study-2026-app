package jp.co.sfrontier.ss3.app.game.highlow.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowRule;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Prediction;

/**
 * ハイローの対戦処理を行うクラス
 */
@Service
@SessionScope
public class HighLowService {
	
	// DBに登録されているCPUのユーザーID
	private static final Long CPU_USER_ID = 0L;
	
	private final HighLowHistoryRecorder historyRecorder;
	
	private final HighLowRule rule = new HighLowRule();

	private final RandomCardProvider cardProvider;

	private Card currentDealerCard;
	private Card nextDealerCard;
	private int winningStreak;

	public HighLowService(RandomCardProvider cardProvider, HighLowHistoryRecorder historyRecorder) {
		this.cardProvider = cardProvider;
		this.historyRecorder = historyRecorder;
	}

	/** 
	 * 親カードを返す。前回から引き継いだカードがあればそれを用いる
	 * @return 親カード
	 */
	public synchronized Card prepareDealerCard() {
		if (currentDealerCard == null) {
			currentDealerCard = nextDealerCard == null ? cardProvider.draw() : nextDealerCard;
		}
		return currentDealerCard;
	}

	/** 
	 * 予想を受け取り、対戦を実行する
	 * <br>対戦後は対戦履歴を保存する
	 * @param playerId
	 * @param prediction
	 * @return 両者のカード、プレイヤーの予想、勝敗、連取数
	 */
	public synchronized HighLowResult play(Long playerId, Prediction prediction) {
		//親カードが既に消費されていた場合、例外を返す
		if (currentDealerCard == null) {
			throw new IllegalStateException("予想待ちの親カードがありません");
		}

		//このカードを決定し、親との数値比較・予想から勝敗を決定する
		Card dealerCard = currentDealerCard;
		Card playerCard = cardProvider.drawDifferentFrom(dealerCard);
		GameResult gameResult = rule.judge(dealerCard, playerCard, prediction);

		//勝ったら連勝数を+1して、結果を履歴として保存
		boolean won = gameResult == GameResult.WIN;
		int updatedWinningStreak = won ? winningStreak + 1 : 0;
		HighLowResult result = new HighLowResult(dealerCard, playerCard,
		        prediction, gameResult, updatedWinningStreak);
		historyRecorder.record(playerId, CPU_USER_ID, result);
		
		//連勝数、親のカードを更新して終了
		winningStreak = updatedWinningStreak;
		nextDealerCard = won ? playerCard : null;
		currentDealerCard = null;
		return result;
	}
}