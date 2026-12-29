package jp.co.sfrontier.ss3.app.game.highlow.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card.Suit;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Prediction;

/**
 * {@link HighLowService} の勝敗処理と、対戦をまたいだ状態変化のテスト。
 * <p>カード抽選をモックで固定し、実際の勝敗判定を通す。履歴の記録は
 * モックへの呼び出しを検証するため、データベースへの接続は不要。</p>
 */
class HighLowServiceTest {

	private static final Long PLAYER_ID = 5L;
	private static final Long CPU_ID = 0L;

	// テストごとに抽選結果と履歴記録を設定できるようにする。
	private final RandomCardProvider cardProvider = mock(RandomCardProvider.class);
	private final HighLowHistoryRecorder historyRecorder = mock(HighLowHistoryRecorder.class);
	private final HighLowService service = new HighLowService(cardProvider, historyRecorder);

	/**
	 * 初めて勝った場合のテスト
	 * 以下を確認する
	 * ・予想前に画面を読み込み直したとき、親のカードが変わらないこと
	 * ・結果と保存する情報に相違がないこと
	 * ・連勝数が0→1になること
	 * ・プレイヤーのカードが次の親のカードになること
	 * ・親のカードの抽選が一回だけ行われていること
	 * ・履歴の保存が行われていること
	 */
	@Test
	void firstWinReturnsOneAndCarriesPlayerCardForward() {
		//抽選結果を固定する
		Card dealer = new Card(6, Suit.HEART);
		Card player = new Card(9, Suit.SPADE);
		when(cardProvider.draw()).thenReturn(dealer);
		when(cardProvider.drawDifferentFrom(dealer)).thenReturn(player);

		// 予想前に画面を開き直す
		Card initialDealer = service.prepareDealerCard();
		Card reopenedDealer = service.prepareDealerCard();
		
		//勝利後に次の対戦を開く。
		HighLowResult result = service.play(PLAYER_ID, Prediction.HIGH);
		Card nextDealer = service.prepareDealerCard();

		assertAll("初勝利と次の対戦",
				() -> assertEquals(dealer, initialDealer, "最初に表示する親カード"),
				() -> assertEquals(dealer, reopenedDealer, "再表示した親カード"),
				() -> assertEquals(dealer, result.dealerCard(), "結果の親カード"),
				() -> assertEquals(player, result.playerCard(), "結果のプレイヤーのカード"),
				() -> assertEquals(GameResult.WIN, result.gameResult()),
				() -> assertEquals(1, result.winningStreak()),
				() -> assertEquals(player, nextDealer, "次の親カード"),
				() -> verify(cardProvider).draw(),
				() -> verify(historyRecorder).record(PLAYER_ID, CPU_ID, result));
	}

	/**
	 * 負けた場合のテスト
	 * 連勝数が1→0になること、次の親のカードが新しく引き直されることを確認する
	 */
	@Test
	void lossResetsStreakAndNextRoundDrawsNewDealer() {
		//初回と、2回目の抽選結果をそれぞれ固定する
		Card firstDealer = new Card(6, Suit.HEART);
		Card firstPlayer = new Card(9, Suit.SPADE);
		Card secondPlayer = new Card(7, Suit.CLUB);
		Card newDealer = new Card(12, Suit.DIAMOND);
		when(cardProvider.draw()).thenReturn(firstDealer, newDealer);
		when(cardProvider.drawDifferentFrom(firstDealer)).thenReturn(firstPlayer);
		when(cardProvider.drawDifferentFrom(firstPlayer)).thenReturn(secondPlayer);

		service.prepareDealerCard();
		service.play(PLAYER_ID, Prediction.HIGH);
		service.prepareDealerCard();
		HighLowResult loss = service.play(PLAYER_ID, Prediction.HIGH);
		Card nextDealer = service.prepareDealerCard();

		assertAll("敗北と次の対戦",
				() -> assertEquals(GameResult.LOSE, loss.gameResult()),
				() -> assertEquals(0, loss.winningStreak()),
				() -> assertEquals(newDealer, nextDealer, "引き直した親カード"),
				//初回と敗北後の2回、親の抽選が行われている
				() -> verify(cardProvider, times(2)).draw(),
				() -> verify(historyRecorder).record(PLAYER_ID, CPU_ID, loss));
	}

	/**
	 * 親カードを用意する前の予想を拒否することを確認する
	 */
	@Test
	void predictionBeforePreparingDealerIsRejectedWithoutRecording() {
		// prepareDealerCard() を呼ばずに予想を送る。
		assertAll("親カードの準備前",
				() -> assertThrows(IllegalStateException.class, () -> service.play(PLAYER_ID, Prediction.HIGH)),
				() -> verifyNoInteractions(cardProvider, historyRecorder));
	}

	/**
	 * 対戦終了後、次の親カードを用意する前の再送信を拒否することを確認する
	 */
	@Test
	void repeatedSubmissionWithoutPreparingNextRoundIsRejected() {
		//抽選結果を固定する
		Card dealer = new Card(6, Suit.HEART);
		Card player = new Card(9, Suit.SPADE);
		when(cardProvider.draw()).thenReturn(dealer);
		when(cardProvider.drawDifferentFrom(dealer)).thenReturn(player);
		
		// 次の親カードを画面に出す前に送信する
		service.prepareDealerCard();
		HighLowResult result = service.play(PLAYER_ID, Prediction.HIGH);

		 //履歴記録が1回だけとなっていることの確認
		assertAll("同じ対戦への二重送信",
				() -> assertThrows(IllegalStateException.class, () -> service.play(PLAYER_ID, Prediction.HIGH)),
				() -> verify(historyRecorder, only()).record(PLAYER_ID, CPU_ID, result));
	}

	/**
	 * 履歴保存に失敗した対戦を、同じ親カードで再試行できることを確認する
	 * <p>履歴記録を1回目だけ失敗させ、同じ予想を再試行する。
	 * 親カードが引き直されず、成功後に返る連勝数が1で、次の親カードに勝ったカードが使われることを確認する。</p>
	 */
	@Test
	void failedHistorySaveLeavesRoundPendingAndDoesNotAdvanceStreak() {
		Card dealer = new Card(6, Suit.HEART);
		Card player = new Card(9, Suit.SPADE);
		when(cardProvider.draw()).thenReturn(dealer);
		when(cardProvider.drawDifferentFrom(dealer)).thenReturn(player);
		
		// 履歴記録の1回目は例外、2回目は何もせず正常終了させる
		doThrow(new IllegalStateException("履歴保存に失敗")).doNothing()
				.when(historyRecorder).record(eq(PLAYER_ID), eq(CPU_ID), any(HighLowResult.class));
		service.prepareDealerCard();
		assertThrows(IllegalStateException.class, () -> service.play(PLAYER_ID, Prediction.HIGH));
		
		Card retryDealer = service.prepareDealerCard();
		HighLowResult retry = service.play(PLAYER_ID, Prediction.HIGH);
		Card nextDealer = service.prepareDealerCard();

		// 記録の呼び出しは失敗分も含めて2回。連勝数に入るのは成功した1回。
		assertAll("履歴保存の再試行",
				() -> assertEquals(dealer, retryDealer, "失敗前と同じ親カード"),
				() -> assertEquals(1, retry.winningStreak(), "保存に成功した対戦だけを数える"),
				() -> assertEquals(player, nextDealer),
				() -> verify(cardProvider).draw(),
				() -> verify(historyRecorder, times(2)).record(PLAYER_ID, CPU_ID, retry));
	}
}
