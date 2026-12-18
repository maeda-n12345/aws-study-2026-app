package jp.co.sfrontier.ss3.app.auth.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminListGroupsForUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDeleteUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotFoundException;

@SpringBootTest
@EnabledIfEnvironmentVariable(
        named = "RUN_COGNITO_REGISTER_TEST",
        matches = "true")
class CognitoRegisterServiceTest {

    @Autowired
    private CognitoUserService cognitoUserService;

    @Autowired
    private CognitoIdentityProviderClient cognitoClient;

    @Value("${aws.cognito.user-pool-id}")
    private String userPoolId;

    /**
     * Cognitoへのユーザー登録と削除を確認する。
     */
    @Test
    void testRegisterAndDeleteUser() {

        String username = "register-test-" + UUID.randomUUID();
        String mailAddress = username + "@example.invalid";
        String password = System.getenv("REGISTER_TEST_PASSWORD");

        assertNotNull(password, "環境変数が設定されていません");
        assertFalse(password.isBlank(), "パスワードが空です");

        // ユーザーを新規登録する
        String cognitoSub = cognitoUserService.registerUser(
                username, mailAddress, password);

        AdminGetUserRequest request = AdminGetUserRequest.builder()
                .userPoolId(userPoolId)
                .username(username)
                .build();

        try {
            // subが取得できていることを確認する
            assertNotNull(cognitoSub);
            assertFalse(cognitoSub.isBlank());

            // Cognitoのユーザー情報を取得する
            var user = cognitoClient.adminGetUser(request);

            // ユーザーの状態を確認する
            assertTrue(user.enabled());
            assertEquals("CONFIRMED", user.userStatusAsString());

            // subが一致することを確認する
            assertTrue(user.userAttributes().stream()
                    .anyMatch(attribute ->
                            "sub".equals(attribute.name())
                            && cognitoSub.equals(attribute.value())));

            // 所属グループを確認する
            var groups = cognitoClient.adminListGroupsForUser(
                    AdminListGroupsForUserRequest.builder()
                            .userPoolId(userPoolId)
                            .username(username)
                            .build());

            assertEquals(1, groups.groups().size());
            assertEquals("USER", groups.groups().get(0).groupName());

            System.out.println("Cognitoユーザー新規登録成功！");

            // ユーザーを削除する
            cognitoUserService.deleteUser(cognitoSub);

            // 削除されたことを確認する
            assertThrows(UserNotFoundException.class,
                    () -> cognitoClient.adminGetUser(request));

            System.out.println("Cognitoユーザー削除成功！");

        } finally {
            // テストに失敗した場合もユーザーを削除する
            try {
                cognitoClient.adminDeleteUser(
                        AdminDeleteUserRequest.builder()
                                .userPoolId(userPoolId)
                                .username(username)
                                .build());
            } catch (UserNotFoundException e) {
                // 既に削除されている場合は何もしない
            }
        }
    }
}