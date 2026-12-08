package jp.co.sfrontier.ss3.app.auth.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jp.co.sfrontier.ss3.app.auth.domain.UserRole;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminAddUserToGroupRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDeleteUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminListGroupsForUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminSetUserPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GroupType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.MessageActionType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;

/**
 * Amazon Cognitoのユーザー情報を管理するサービスクラス
 */
@Service
public class CognitoUserService {

	// Cognitoクライアント
	private final CognitoIdentityProviderClient cognitoClient;

	// CognitoのユーザープールID
	private final String userPoolId;

	public CognitoUserService(CognitoIdentityProviderClient cognitoClient,
			@Value("${aws.cognito.user-pool-id}") String userPoolId) {

		this.cognitoClient = cognitoClient;
		this.userPoolId = userPoolId;
	}

	/**
	 * Cognitoのユーザーを無効化する。
	 *
	 * @param cognitoSub Cognitoのユーザー固有ID
	 */
	public void disableUser(String cognitoSub) {

	    // subからCognitoのユーザー名を取得する
	    String username = findUsernameBySub(cognitoSub);

	    // ユーザー無効化リクエストを生成する
	    AdminDisableUserRequest request = AdminDisableUserRequest.builder()
	            .userPoolId(userPoolId)
	            .username(username)
	            .build();

	    // Cognitoのユーザーを無効化する
	    cognitoClient.adminDisableUser(request);
	}

	/**
	 * Cognitoのユーザーを有効化する。
	 *
	 * @param cognitoSub Cognitoのユーザー固有ID
	 */
	public void enableUser(String cognitoSub) {

	    // subからCognitoのユーザー名を取得する
	    String username = findUsernameBySub(cognitoSub);

	    // ユーザー有効化リクエストを生成する
	    AdminEnableUserRequest request = AdminEnableUserRequest.builder()
	            .userPoolId(userPoolId)
	            .username(username)
	            .build();

	    // Cognitoのユーザーを有効化する
	    cognitoClient.adminEnableUser(request);
	}

	/**
	 * Cognitoのユーザー固有IDからユーザー名を取得する。
	 *
	 * @param cognitoSub Cognitoのユーザー固有ID
	 * @return Cognitoのユーザー名
	 * @throws IllegalArgumentException subが指定されていない場合
	 * @throws IllegalStateException ユーザーを一意に特定できない場合
	 */
	private String findUsernameBySub(String cognitoSub) {

	    // Cognitoのユーザー固有IDを確認する
	    if (cognitoSub == null || cognitoSub.isBlank()) {
	        throw new IllegalArgumentException(
	                "Cognitoのユーザー固有IDが指定されていません");
	    }

	    // ユーザー検索リクエストを生成する
	    ListUsersRequest request = ListUsersRequest.builder()
	            .userPoolId(userPoolId)
	            .filter("sub = \"" + cognitoSub + "\"")
	            .build();

	    // Cognitoからユーザー情報を取得する
	    List<UserType> users = cognitoClient.listUsersPaginator(request)
	            .users()
	            .stream()
	            .toList();

	    // ユーザーを一意に特定できることを確認する
	    if (users.size() != 1) {
	        throw new IllegalStateException(
	                "Cognitoのユーザーを一意に特定できませんでした");
	    }

	    // ユーザー名を返す
	    return users.get(0).username();
	}

	/**
	 * Cognitoに一般ユーザーを新規登録する。
	 *
	 * @param userName ユーザー名
	 * @param mailAddress メールアドレス
	 * @param password パスワード
	 * @return Cognitoのユーザー固有ID（sub）
	 */
	public String registerUser(String userName, String mailAddress, String password) {

	    // ユーザー作成リクエストを生成する
	    AdminCreateUserRequest createRequest = AdminCreateUserRequest.builder()
	            .userPoolId(userPoolId)
	            .username(userName)
	            .userAttributes(
	                    AttributeType.builder()
	                            .name("email")
	                            .value(mailAddress)
	                            .build())
	            .messageAction(MessageActionType.SUPPRESS)
	            .build();

	    // Cognitoにユーザーを作成する
	    var response = cognitoClient.adminCreateUser(createRequest);
	    String username = response.user().username();

	    try {
	        // パスワードを設定する
	        AdminSetUserPasswordRequest passwordRequest =
	                AdminSetUserPasswordRequest.builder()
	                        .userPoolId(userPoolId)
	                        .username(username)
	                        .password(password)
	                        .permanent(true)
	                        .build();

	        cognitoClient.adminSetUserPassword(passwordRequest);

	        // 一般ユーザー用のグループに追加する
	        AdminAddUserToGroupRequest groupRequest =
	                AdminAddUserToGroupRequest.builder()
	                        .userPoolId(userPoolId)
	                        .username(username)
	                        .groupName(UserRole.USER.name())
	                        .build();

	        cognitoClient.adminAddUserToGroup(groupRequest);

	        // Cognitoのユーザー固有ID（sub）を取得する
	        return response.user().attributes().stream()
	                .filter(attribute -> "sub".equals(attribute.name()))
	                .map(AttributeType::value)
	                .filter(sub -> sub != null && !sub.isBlank())
	                .findFirst()
	                .orElseThrow(() ->
	                        new IllegalStateException("subを取得できませんでした"));

	    } catch (RuntimeException e) {

	        // 登録途中で失敗した場合は作成したユーザーを削除する
	        try {
	            cognitoClient.adminDeleteUser(
	                    AdminDeleteUserRequest.builder()
	                            .userPoolId(userPoolId)
	                            .username(username)
	                            .build());
	        } catch (RuntimeException cleanupException) {
	            e.addSuppressed(cleanupException);
	        }

	        throw e;
	    }
	}

	/**
	 * Cognitoのユーザーを削除する。
	 *
	 * @param cognitoSub Cognitoのユーザー固有ID
	 */
	public void deleteUser(String cognitoSub) {

	    // subからCognitoのユーザー名を取得する
	    String username = findUsernameBySub(cognitoSub);

	    // ユーザー削除リクエストを生成する
	    AdminDeleteUserRequest request = AdminDeleteUserRequest.builder()
	            .userPoolId(userPoolId)
	            .username(username)
	            .build();

	    // Cognitoのユーザーを削除する
	    cognitoClient.adminDeleteUser(request);
	}

	/**
	 * 指定されたユーザーが有効な一般ユーザーであるかを確認する。
	 *
	 * @param userNameOrMailAddress ユーザー名またはメールアドレス
	 * @return 有効な一般ユーザーの場合はtrue
	 */
	public boolean isGeneralUser(String userNameOrMailAddress) {

	    // Cognitoから対象ユーザーの情報を取得する
	    AdminGetUserRequest userRequest = AdminGetUserRequest.builder()
	            .userPoolId(userPoolId)
	            .username(userNameOrMailAddress)
	            .build();

	    var user = cognitoClient.adminGetUser(userRequest);

	    // 無効なユーザーの場合はfalseを返す
	    if (!Boolean.TRUE.equals(user.enabled())) {
	        return false;
	    }

	    // 所属グループの取得リクエストを生成する
	    AdminListGroupsForUserRequest groupRequest =
	            AdminListGroupsForUserRequest.builder()
	                    .userPoolId(userPoolId)
	                    .username(user.username())
	                    .build();

	    // 所属グループを取得する
	    List<String> groups = cognitoClient
	            .adminListGroupsForUserPaginator(groupRequest)
	            .groups()
	            .stream()
	            .map(GroupType::groupName)
	            .toList();

	    // 所属グループを確認する
	    boolean isAdmin = groups.contains(UserRole.ADMIN.name());
	    boolean isUser = groups.contains(UserRole.USER.name());

	    // 一般ユーザーであり、管理者ではない場合のみtrueを返す
	    return isUser && !isAdmin;
	}
}