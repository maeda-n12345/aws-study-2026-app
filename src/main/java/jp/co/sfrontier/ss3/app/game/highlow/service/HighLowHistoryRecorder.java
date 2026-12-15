package jp.co.sfrontier.ss3.app.game.highlow.service;

import java.time.LocalDateTime;
import java.util.Objects;

import org.springframework.stereotype.Service;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.common.GameType;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowResult;
import jp.co.sfrontier.ss3.app.history.entity.ResultHistory;
import jp.co.sfrontier.ss3.app.history.service.ResultHistoryService;


/**
 * ハイアンドローの対戦履歴を保存する。
 */
@Service
public class HighLowHistoryRecorder {

    private final ResultHistoryService historyService;

    public HighLowHistoryRecorder(ResultHistoryService historyService) {
        this.historyService = historyService;
    }

	/**
	 * 両者の履歴を作成し、保存する
	 *
	 * @param playerId プレイヤーのユーザーID
	 * @param opponentId 対戦相手のユーザーID
	 * @param result 対戦結果。勝敗はプレイヤー側の視点
     */
    public void record(Long playerId, Long opponentId, HighLowResult result) {
        Objects.requireNonNull(playerId, "playerId は必須です");
        Objects.requireNonNull(opponentId, "opponentId は必須です");
        Objects.requireNonNull(result, "result は必須です");

        LocalDateTime now = LocalDateTime.now();
        GameResult playerResult = result.gameResult();
        ResultHistory playerHistory = createHistory(
                playerId, opponentId, result.prediction().name(), playerResult, now);

        Card dealerCard = result.dealerCard();
        String dealerChoice = dealerCard.suit().name() + "_" + dealerCard.getLabel();
        ResultHistory opponentHistory = createHistory(
                opponentId, playerId, dealerChoice, playerResult.reverse(), now);

        historyService.save(playerHistory, opponentHistory);
    }

    /**
     * ユーザー視点の履歴データを作成する。
     * @param userId
     * @param opponentId
     * @param choice
     * @param result
     * @param now
     * @return 履歴データ
     */
    private ResultHistory createHistory(Long userId, Long opponentId, String choice,
            GameResult result, LocalDateTime now) {
        return ResultHistory.builder()
                .userId(userId)
                .opponentUserId(opponentId)
                .gameType(GameType.HIGHLOW)
                .gameResult(result)
                .userChoice(choice)
                .executeDatetime(now)
                .createDatetime(now)
                .updateDatetime(now)
                .version(1)
                .build();
    }
}
