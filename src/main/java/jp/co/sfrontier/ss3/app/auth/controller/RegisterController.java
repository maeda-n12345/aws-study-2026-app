package jp.co.sfrontier.ss3.app.auth.controller;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jp.co.sfrontier.ss3.app.auth.dto.RegisterForm;
import jp.co.sfrontier.ss3.app.auth.service.RegisterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InvalidPasswordException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UsernameExistsException;

/**
 * 新規ユーザー登録処理を行うコントローラークラス
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class RegisterController {

	private final RegisterService service;

	/**
	 * 登録画面を表示する
	 */
	@GetMapping("/register")
	public String showRegisterPage(Model model) {
		model.addAttribute("registerForm", new RegisterForm());
		return "auth/register";
	}

	/**
	 * 新規ユーザーを登録する
	 */
	@PostMapping("/register")
	public String registerUser(@Validated @ModelAttribute("registerForm") RegisterForm form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {

		// 入力項目のバリデーションチェックを行う
		if (bindingResult.hasErrors()) {
			return "auth/register";
		}

		try {
			// ユーザー名とメールアドレスの重複チェックを行う
			RegisterService.UserCheckResult result = service.checkUserExists(form.getUserName(), form.getMailAddress());

			if (result == RegisterService.UserCheckResult.FOUND) {
				model.addAttribute("registerError", "ユーザー名またはメールアドレスは既に使用されています。");
				return "auth/register";
			}

			// ユーザーの新規登録を行う
			service.register(form.getUserName(), form.getMailAddress(), form.getPassword());

		} catch (UsernameExistsException | DuplicateKeyException e) {

			model.addAttribute("registerError", "ユーザー名またはメールアドレスは既に使用されています。");
			return "auth/register";

		} catch (InvalidPasswordException e) {

			model.addAttribute("registerError", "パスワードが設定条件を満たしていません。");
			return "auth/register";

		} catch (RuntimeException e) {

			// パスワードなどの機密情報はログに出力しない
			log.error("ユーザー登録処理に失敗しました。例外種別: {}", e.getClass().getSimpleName());

			model.addAttribute("registerError", "ユーザー登録に失敗しました。");
			return "auth/register";
		}

		// 登録完了後、ログイン画面に遷移する
		redirectAttributes.addFlashAttribute("loginMessage", "登録が完了しました。ログインしてください。");

		return "redirect:/login";
	}
}