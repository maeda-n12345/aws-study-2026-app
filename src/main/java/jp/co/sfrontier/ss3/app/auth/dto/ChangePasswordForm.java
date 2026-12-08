package jp.co.sfrontier.ss3.app.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * パスワード再設定フォームの入力情報
 */
@Getter
@Setter
public class ChangePasswordForm {

	@NotBlank(message = "ユーザー名またはメールアドレスを入力してください。")
	private String userNameOrMailAddress;

	@NotBlank(message = "確認コードを入力してください。")
	@Pattern(regexp = "^[0-9]{6}$", message = "確認コードは6桁の数字で入力してください。")
	private String confirmationCode;

	@NotBlank(message = "新しいパスワードを入力してください。")
	@Size(min = 8, max = 32, message = "パスワードは8～32文字で入力してください。")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\p{Punct}]).+$", message = "パスワードは英大文字・英小文字・数字・記号を含める必要があります。")
	private String newPassword;

	@NotBlank(message = "確認用のパスワードを入力してください。")
	@Size(min = 8, max = 32, message = "パスワードは8～32文字で入力してください。")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\p{Punct}]).+$", message = "パスワードは英大文字・英小文字・数字・記号を含める必要があります。")
	private String confirmPassword;

	/**
	 * 新しいパスワードが確認用パスワードと同じか比較する。
	 *
	 * @return 一致する場合はtrue
	 */
	@AssertTrue(message = "確認用のパスワードが一致しません。")
	public boolean isPasswordMatched() {

		// 未入力の場合は個別のバリデーションで検出する
		if (newPassword == null || newPassword.isBlank() || confirmPassword == null || confirmPassword.isBlank()) {
			return true;
		}

		return newPassword.equals(confirmPassword);
	}
}