package jp.co.sfrontier.ss3.app.home;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.sfrontier.ss3.app.auth.service.LoginUserDetails;

/**
 * ログインしているユーザーに応じたホーム画面を制御するクラス
 */
@Controller
public class HomeController {

	@GetMapping("/home")
	public String showHome(@AuthenticationPrincipal LoginUserDetails loginUser, Model model) {

		model.addAttribute("activeMenu", "home");

		if (loginUser.isAdmin()) {
			return "home/adminhome";
		} else {
			return "home/home";
		}
	}
}
