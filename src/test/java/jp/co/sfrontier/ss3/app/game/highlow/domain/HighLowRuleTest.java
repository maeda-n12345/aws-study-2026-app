package jp.co.sfrontier.ss3.app.game.highlow.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import jp.co.sfrontier.ss3.app.common.GameResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card.Suit;

class HighLowRuleTest {

	private final HighLowRule rule = new HighLowRule();

	/**
	 * 予想と結果による勝敗の判定パターンのテスト<br>
	 * 予想:(高い・低い・等しい)×結果:(高い・低い・等しい)で9通り
	 * + KとAの大小判定2通りの計11通り
	 * @param dealerRank
	 * @param playerRank
	 * @param prediction
	 * @param expected
	 */
	@ParameterizedTest(name = "[{index}] 親={0}、自分={1}、予想={2}、期待={3}")
	@CsvSource({
			// 親の数字, 自分の数字, 予想, 期待結果
			"7, 8, HIGH, WIN",
			"7, 6, HIGH, LOSE",
			"7, 7, HIGH, LOSE",
			"7, 6, LOW, WIN",
			"7, 8, LOW, LOSE",
			"7, 7, LOW, LOSE",
			"7, 7, EQUAL, WIN",
			"7, 8, EQUAL, LOSE",
			"7, 6, EQUAL, LOSE",
			// A（14）はK（13）より強い
			"13, 14, HIGH, WIN",
			"14, 13, LOW, WIN"
	})
	void judgesEachPrediction(int dealerRank, int playerRank, Prediction prediction,
			GameResult expected) {
		Card dealer = new Card(dealerRank, Suit.HEART);
		Card player = new Card(playerRank, Suit.SPADE);
		
		assertEquals(expected, rule.judge(dealer, player, prediction));
	}
}
