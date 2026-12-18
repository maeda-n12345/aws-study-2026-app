package jp.co.sfrontier.ss3.app.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_COGNITO_TEST", matches = "true")
class CognitoAuthServiceTest {

	@Autowired
	private CognitoAuthService cognitoAuthService;

	@Autowired
	private JwtDecoder jwtDecoder;

	@Test
	void testAuthenticate() {

		String username = "testuser01";
		String password = System.getenv("COGNITO_TEST_PASSWORD");

		assertNotNull(password, "環境変数が設定されていません");
		assertFalse(password.isBlank(), "パスワードが空です");

		InitiateAuthResponse response = cognitoAuthService.authenticate(username, password);

		assertNotNull(response.authenticationResult(), "認証が完了していません");

		assertNotNull(response.authenticationResult().idToken(), "IDトークンが取得できませんでした");

		System.out.println("Cognito認証成功！");

		// IDトークンの取得
		String idToken = response.authenticationResult().idToken();

		// IDトークンの検証
		Jwt jwt = jwtDecoder.decode(idToken);

		// ユーザー情報の確認
		assertEquals(System.getenv("COGNITO_TEST_SUB"), jwt.getSubject());
		assertEquals("testuser01", jwt.getClaimAsString("cognito:username"));
		assertNotNull(jwt.getClaimAsStringList("cognito:groups"));
		assertTrue(jwt.getClaimAsStringList("cognito:groups").contains("USER"));

		System.out.println("JWT検証成功！");
	}
}