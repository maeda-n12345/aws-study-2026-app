package jp.co.sfrontier.ss3.app.auth.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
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
}