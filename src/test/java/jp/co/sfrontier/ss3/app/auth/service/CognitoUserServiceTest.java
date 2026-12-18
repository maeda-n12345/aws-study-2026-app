package jp.co.sfrontier.ss3.app.auth.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_COGNITO_USER_TEST", matches = "true")
class CognitoUserServiceTest {

	@Autowired
	private CognitoUserService cognitoUserService;

	@Autowired
	private CognitoIdentityProviderClient cognitoClient;

	@Value("${aws.cognito.user-pool-id}")
	private String userPoolId;

	/**
	 * Cognitoのユーザーを無効化・有効化できることを確認する。
	 */
	@Test
	void testDisableAndEnableUser() {

		String cognitoSub = System.getenv("COGNITO_TEST_SUB");

		assertNotNull(cognitoSub, "環境変数が設定されていません");
		assertFalse(cognitoSub.isBlank(), "subが空です");

		AdminGetUserRequest request = AdminGetUserRequest.builder()
		        .userPoolId(userPoolId)
		        .username("testuser01")
		        .build();

		// テスト対象が想定したユーザーであることを確認する
		var user = cognitoClient.adminGetUser(request);

		assertTrue("testuser01".equals(user.username()));
		assertTrue(user.enabled(), "テスト開始時にユーザーが無効です");

		// 環境変数のsubがテスト対象ユーザーのsubと一致することを確認する
		assertTrue(user.userAttributes().stream()
		        .anyMatch(attribute -> "sub".equals(attribute.name())
		                && cognitoSub.equals(attribute.value())),
		        "テスト対象ユーザーのsubが一致しません");

		try {
			// ユーザーを無効化する
			cognitoUserService.disableUser(cognitoSub);

			assertFalse(cognitoClient.adminGetUser(request).enabled());

			System.out.println("Cognitoユーザー無効化成功！");

			// ユーザーを有効化する
			cognitoUserService.enableUser(cognitoSub);

			assertTrue(cognitoClient.adminGetUser(request).enabled());

			System.out.println("Cognitoユーザー有効化成功！");

		} finally {
			// テストに失敗した場合でも有効な状態に戻す
			cognitoUserService.enableUser(cognitoSub);
		}
	}
}