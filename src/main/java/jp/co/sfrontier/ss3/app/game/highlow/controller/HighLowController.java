package jp.co.sfrontier.ss3.app.game.highlow.controller;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jp.co.sfrontier.ss3.app.auth.service.LoginUserDetails;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Card;
import jp.co.sfrontier.ss3.app.game.highlow.domain.HighLowResult;
import jp.co.sfrontier.ss3.app.game.highlow.domain.Prediction;
import jp.co.sfrontier.ss3.app.game.highlow.service.HighLowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * ハイローの画面を制御するクラス
 */
@Slf4j
@Controller
@RequestMapping("/highlow")
@RequiredArgsConstructor
public class HighLowController {

	private final HighLowService service;
	
	/**
	 * 対戦画面を表示する
	 * @return 画面テンプレート名
	 */
	@GetMapping("/play")
	public String show(Model model, @AuthenticationPrincipal LoginUserDetails loginUser,
			HttpServletResponse response) {
		Card dealerCard = service.prepareDealerCard();

		log.debug("Game Start");

		model.addAttribute("activeMenu", "highlow");
		model.addAttribute("dealerCard", dealerCard);

		return "highlow/play";
	}

	/**
	 * プレイヤーの予想を受け取り、結果をJSONで返す
	 * 
	 * @param prediction プレイヤーの予想
	 * @param loginUser ログイン中のユーザー情報
	 * @return 両者のカード、プレイヤーの予想、勝敗、連取数
	 */
	@PostMapping("/play")
	@ResponseBody
	public HighLowResult play(@RequestParam("prediction") Prediction prediction,
			@AuthenticationPrincipal LoginUserDetails loginUser) {
		
		// ログイン情報からプレイヤーのIDを取得する
		Long playerId = loginUser.getUser().getUserId();
		
		return service.play(playerId, prediction);
	}
}
