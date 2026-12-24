package jp.co.sfrontier.ss3.app.game.highlow.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.common.GameType;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card.Suit;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Prediction;
import jp.co.sfrontier.ss3.app.history.entity.ResultHistory;
import jp.co.sfrontier.ss3.app.history.service.ResultHistoryService;

class HighLowHistoryRecorderTest {

	/**
	 * プレイヤー側とCPU側のID、予想・親カード、反転した勝敗が保存サービスに渡ることのテスト
	 * @param prediction プレイヤーが選んだ予想
	 * @param playerResult プレイヤー側の勝敗。入力の対戦結果にも使用する
	 * @param cpuResult CPU側の履歴に記録される勝敗
	 * @param winningStreak 入力の対戦結果に含める対戦終了時点の連勝数
	 */
	@ParameterizedTest(name = "[{index}] 予想={0}、プレイヤー={1}、CPU={2}")
	@CsvSource({
		//予想、プレイヤーの勝敗、CPUの勝敗、連勝数。
			"HIGH, WIN, LOSE, 1",
			"LOW, LOSE, WIN, 0"
	})
	void savesPlayerAndCpuHistoriesFromTheirOwnPerspectives(Prediction prediction,
			GameResult playerResult, GameResult cpuResult, int winningStreak) {
		//対戦を実行
		ResultHistoryService historyService = mock(ResultHistoryService.class);
		HighLowHistoryRecorder recorder = new HighLowHistoryRecorder(historyService);
		HighLowResult result = new HighLowResult(
				new Card(10, Suit.DIAMOND), new Card(13, Suit.HEART),
				prediction, playerResult, winningStreak);

		//記録
		recorder.record(5L, 0L, result);

		//履歴から情報を抽出
		ArgumentCaptor<ResultHistory> playerCaptor = ArgumentCaptor.forClass(ResultHistory.class);
		ArgumentCaptor<ResultHistory> cpuCaptor = ArgumentCaptor.forClass(ResultHistory.class);
		verify(historyService).save(playerCaptor.capture(), cpuCaptor.capture());

		ResultHistory player = playerCaptor.getValue();
		ResultHistory cpu = cpuCaptor.getValue();

		//プレイヤーとCPUそれぞれで、実際の対戦結果と履歴・両者の対戦日時を比較する
		assertAll("対戦履歴",
				() -> assertAll("プレイヤー側",
						() -> assertEquals(Long.valueOf(5L), player.getUserId()),
						() -> assertEquals(Long.valueOf(0L), player.getOpponentUserId()),
						() -> assertEquals(GameType.HIGHLOW, player.getGameType()),
						() -> assertEquals(prediction.name(), player.getUserChoice()),
						() -> assertEquals(playerResult, player.getGameResult()),
						() -> assertNotNull(player.getExecuteDatetime()),
						() -> assertEquals(player.getExecuteDatetime(), player.getCreateDatetime()),
						() -> assertEquals(player.getExecuteDatetime(), player.getUpdateDatetime()),
						() -> assertEquals(Integer.valueOf(1), player.getVersion())),
				() -> assertAll("CPU側",
						() -> assertEquals(Long.valueOf(0L), cpu.getUserId()),
						() -> assertEquals(Long.valueOf(5L), cpu.getOpponentUserId()),
						() -> assertEquals(GameType.HIGHLOW, cpu.getGameType()),
						() -> assertEquals("DIAMOND_10", cpu.getUserChoice()),
						() -> assertEquals(cpuResult, cpu.getGameResult()),
						() -> assertNotNull(cpu.getExecuteDatetime()),
						() -> assertEquals(cpu.getExecuteDatetime(), cpu.getCreateDatetime()),
						() -> assertEquals(cpu.getExecuteDatetime(), cpu.getUpdateDatetime()),
						() -> assertEquals(Integer.valueOf(1), cpu.getVersion())),
				() -> assertEquals(player.getExecuteDatetime(), cpu.getExecuteDatetime(),
						"同じ対戦の日時"));
	}
}
