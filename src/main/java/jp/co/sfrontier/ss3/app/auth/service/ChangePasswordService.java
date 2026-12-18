package jp.co.sfrontier.ss3.app.auth.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * パスワード再設定処理のサービス
 */
@Service
@RequiredArgsConstructor
public class ChangePasswordService {

	private final CognitoAuthService cognitoAuthService;

	private final CognitoUserService cognitoUserService;

	/**
	 * パスワード再設定用の確認コードを送信する。
	 *
	 * @param userNameOrMailAddress ユーザー名またはメールアドレス
	 */
	public void sendConfirmationCode(String userNameOrMailAddress) {

		// 一般ユーザーであることを確認する
		validateGeneralUser(userNameOrMailAddress);

		// 確認コードを送信する
		cognitoAuthService.forgotPassword(userNameOrMailAddress);
	}

	/**
	 * 確認コードを検証し、パスワードを再設定する。
	 *
	 * @param userNameOrMailAddress ユーザー名またはメールアドレス
	 * @param confirmationCode      確認コード
	 * @param newPassword           新しいパスワード
	 */
	public void changePassword(String userNameOrMailAddress, String confirmationCode, String newPassword) {

		// 一般ユーザーであることを確認する
		validateGeneralUser(userNameOrMailAddress);

		// パスワードを再設定する
		cognitoAuthService.confirmForgotPassword(userNameOrMailAddress, confirmationCode, newPassword);
	}

	/**
	 * パスワード再設定が可能な一般ユーザーであることを確認する。
	 *
	 * @param userNameOrMailAddress ユーザー名またはメールアドレス
	 * @throws AccessDeniedException 再設定が許可されていない場合
	 */
	private void validateGeneralUser(String userNameOrMailAddress) {

		if (!cognitoUserService.isGeneralUser(userNameOrMailAddress)) {
			throw new AccessDeniedException("パスワード再設定が許可されていません");
		}
	}
}