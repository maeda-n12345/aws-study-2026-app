package jp.co.sfrontier.ss3.app.auth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * ログイン処理を行うコントローラークラス
 */
@Controller
public class LoginController {

	/**
	 * ログイン画面を表示する。
	 *
	 * @param error 認証失敗時のリクエストパラメータ
	 * @param model 画面に情報を渡すためのオブジェクト
	 * @return ログイン画面のテンプレート名
	 */
	@GetMapping("/login")
	public String showLoginPage(@RequestParam(name = "error", required = false) String error, Model model) {

		// 認証に失敗した場合はエラーメッセージを設定する
		if (error != null) {
			model.addAttribute("loginMessage", "ユーザ名またはパスワードが正しくありません。");
		}

		return "auth/login";
	}
}
