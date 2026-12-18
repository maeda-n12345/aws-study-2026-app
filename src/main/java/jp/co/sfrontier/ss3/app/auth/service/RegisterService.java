package jp.co.sfrontier.ss3.app.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import jp.co.sfrontier.ss3.app.user.entity.UserInformation;
import jp.co.sfrontier.ss3.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

/**
 * 新規ユーザーの登録処理
 */
@Service
@RequiredArgsConstructor
public class RegisterService {

	private final UserRepository userRepository;

	private final CognitoUserService cognitoUserService;

	private final TransactionTemplate transactionTemplate;

	/**
	 * ユーザー名・メールアドレスの重複確認結果。
	 */
	public enum UserCheckResult {
		NOT_FOUND, FOUND
	}

	/**
	 * ユーザIDとメールアドレスの重複チェックを行う
	 */
	public UserCheckResult checkUserExists(String userName, String mailAddress) {
		if (userRepository.existsByUserName(userName)
				|| userRepository.existsByMailAddress(mailAddress)) {
			return UserCheckResult.FOUND;
		}
		return UserCheckResult.NOT_FOUND;
	}

	/**
     * 新規ユーザーを登録する
     */
    public void register(String userName, String mailAddress, String password) {

        // Cognitoにユーザーを登録し、subを取得する
        String cognitoSub = cognitoUserService.registerUser(
                userName, mailAddress, password);

        try {
            // DBにユーザー情報を登録する
            transactionTemplate.executeWithoutResult(transactionStatus -> {

                UserInformation user = new UserInformation();
                user.setUserName(userName);
                user.setMailAddress(mailAddress);

                // passwordカラム削除までの暫定値
                user.setPassword("COGNITO_MANAGED");

                user.setStatus(1);
                user.setCognitoSub(cognitoSub);

                int insertedRows = userRepository.insert(user);

                if (insertedRows != 1) {
                    throw new IllegalStateException(
                            "ユーザーの登録件数が不正です: " + insertedRows);
                }
            });

        } catch (RuntimeException e) {

            // DBへの登録に失敗した場合はCognito側の登録を取り消す
            try {
                cognitoUserService.deleteUser(cognitoSub);
            } catch (RuntimeException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }
    }
}
