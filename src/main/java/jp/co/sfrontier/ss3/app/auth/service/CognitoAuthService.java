package jp.co.sfrontier.ss3.app.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;

/**
 * Cognitoを利用したログイン認証を行うサービスクラス
 */
@Service
public class CognitoAuthService {

	private final CognitoIdentityProviderClient cognitoClient;
	private final String clientId;
	private final String clientSecret;

	public CognitoAuthService(CognitoIdentityProviderClient cognitoClient,
			@Value("${aws.cognito.client-id}") String clientId,
			@Value("${aws.cognito.client-secret}") String clientSecret) {

		this.cognitoClient = cognitoClient;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
	}

	/**
	 * Cognitoにログイン認証を依頼するメソッド
	 * @param username
	 * @param password
	 * @return
	 */
	public InitiateAuthResponse authenticate(String username, String password) {

		InitiateAuthRequest request = InitiateAuthRequest.builder()
				.authFlow(AuthFlowType.USER_PASSWORD_AUTH)
				.clientId(clientId)
				.authParameters(Map.of(
						"USERNAME", username,
						"PASSWORD", password,
						"SECRET_HASH", calculateSecretHash(username)))
				.build();

		return cognitoClient.initiateAuth(request);
	}

	/**
	 * 認証に必要なSECRET_HASHを計算するメソッド
	 * @param username
	 * @return
	 */
	private String calculateSecretHash(String username) {

	    try {
	        String message = username + clientId;

	        Mac mac = Mac.getInstance("HmacSHA256");

	        SecretKeySpec keySpec = new SecretKeySpec(
	                clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

	        mac.init(keySpec);

	        byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));

	        return Base64.getEncoder().encodeToString(hash);

	    } catch (Exception e) {
	        throw new IllegalStateException("SECRET_HASHの計算に失敗しました", e);
	    }
	}
}
