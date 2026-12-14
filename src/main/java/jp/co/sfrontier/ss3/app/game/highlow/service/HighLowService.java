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
	private static final Long CPU_USER_ID = 0L;
	
    private final RandomCardProvider cardProvider;
    private final HighLowHistoryRecorder historyRecorder;
    private final HighLowRule rule = new HighLowRule();

    private Card currentDealerCard;
    private Card nextDealerCard;
    private int winningStreak;

    public HighLowService(RandomCardProvider cardProvider, HighLowHistoryRecorder historyRecorder) {
        this.cardProvider = cardProvider;
        this.historyRecorder = historyRecorder;
    }

    /** 
     * 予想待ちの親カードを返す。まだなければ次の親カードを用意する。 
     */
    public synchronized Card prepareDealerCard() {
        if (currentDealerCard == null) {
            currentDealerCard = nextDealerCard == null ? cardProvider.draw() : nextDealerCard;
        }
        return currentDealerCard;
    }

    /** 
     * 予想待ちの親カードがある場合だけ、予想を1回受け付ける。 
     * @throws Exception 
     */
    public synchronized HighLowResult play(Long playerId, Prediction prediction){
        if (currentDealerCard == null) {
            throw new IllegalStateException("予想待ちの親カードがありません");
        }

        Card dealerCard = currentDealerCard;
        Card playerCard = cardProvider.drawDifferentFrom(dealerCard);
        GameResult gameResult = rule.judge(dealerCard, playerCard, prediction);

        boolean won = gameResult == GameResult.WIN;
        int updatedWinningStreak = won ? winningStreak + 1 : 0;
        HighLowResult result = new HighLowResult(dealerCard, playerCard,
                prediction, gameResult, winningStreak);
        
        // 履歴の保存が成功してから、セッションの対戦状態を進める。
        historyRecorder.record(playerId, CPU_USER_ID, result);
        winningStreak = updatedWinningStreak;
        nextDealerCard = won ? playerCard : null;
        currentDealerCard = null;
        return result;
    }
    
    /**
     * 予想の受付前に、対戦画面を開き直す必要がある状態。
     */
    public static final class NoPendingGameException extends IllegalStateException {
        public NoPendingGameException() {
            super("予想待ちの親カードがありません");
        }
    }
}