package jp.co.sfrontier.ss3.app.user.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import jp.co.sfrontier.ss3.app.user.entity.UserInformation;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_LOCAL_DB_TEST", matches = "true")
class UserRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	/**
	 * Cognitoのsubからユーザー情報を取得できることを確認する。
	 */
	@Test
	void testFindByCognitoSub() {

		String cognitoSub = System.getenv("COGNITO_TEST_SUB");

		assertNotNull(cognitoSub);
		assertFalse(cognitoSub.isBlank());

		UserInformation user = userRepository.findByCognitoSub(cognitoSub).orElseThrow();

		assertEquals("testuser01", user.getUserName());
		assertEquals(1L, user.getUserId());
		assertEquals(cognitoSub, user.getCognitoSub());
		assertEquals(1, user.getStatus());

		System.out.println("DB検索成功！");
	}
}