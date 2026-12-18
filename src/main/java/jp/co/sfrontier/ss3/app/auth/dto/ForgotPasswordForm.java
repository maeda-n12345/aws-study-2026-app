package jp.co.sfrontier.ss3.app.auth.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

/**
 * パスワード再設定用の確認コード送信フォーム
 */
@Getter
@Setter
public class ForgotPasswordForm {

	@NotBlank(message = "登録しているユーザー名またはメールアドレスを入力してください。")
	private String userNameOrMailAddress;
}