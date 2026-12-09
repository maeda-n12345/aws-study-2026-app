package jp.co.sfrontier.ss3.app.game.highlow.service;

import java.util.Objects;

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

    private final RandomCardProvider cardProvider;
    private final HighLowRule rule = new HighLowRule();

    private Card currentDealerCard;
    private Card nextDealerCard;
    private int winningStreak;

    public HighLowService(RandomCardProvider cardProvider) {
        this.cardProvider = cardProvider;
    }

    /** 
     * 予想待ちの親カードを返す。まだなければ次の親カードを用意する。 
     */
    public synchronized Card start() {
        if (currentDealerCard == null) {
            currentDealerCard = nextDealerCard == null ? cardProvider.draw() : nextDealerCard;
        }
        return currentDealerCard;
    }

    /** 
     * 予想待ちの親カードがある場合だけ、予想を1回受け付ける。 
     * @throws Exception 
     */
    public synchronized HighLowResult play(Prediction prediction) throws Exception {
        if (currentDealerCard == null) {
            throw new Exception();
        }
        Objects.requireNonNull(prediction, "予想は必須です");

        Card dealerCard = currentDealerCard;
        Card playerCard = cardProvider.drawDifferentFrom(dealerCard);
        GameResult gameResult = rule.judge(dealerCard, playerCard, prediction);

        if (gameResult == GameResult.WIN) {
            winningStreak++;
            nextDealerCard = playerCard;
        } else {
            winningStreak = 0;
            nextDealerCard = null;
        }

        HighLowResult result = new HighLowResult(dealerCard, playerCard,
                prediction, gameResult, winningStreak);
        currentDealerCard = null;
        return result;
    }
}
