package jp.co.sfrontier.ss3.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;

@Configuration
public class CognitoConfig {

	@Bean
	public CognitoIdentityProviderClient cognitoIdentityProviderClient(@Value("${aws.cognito.region}") String region) {

		return CognitoIdentityProviderClient.builder().region(Region.of(region)).build();
	}

	/**
	 * CognitoのIDトークンを検証するためのJwtDecoderを生成する。
	 *
	 * @param region     AWSのリージョン
	 * @param userPoolId CognitoのユーザープールID
	 * @param clientId   CognitoのアプリクライアントID
	 * @return JWT検証用のJwtDecoder
	 */
	@Bean
	public JwtDecoder jwtDecoder(@Value("${aws.cognito.region}") String region,
			@Value("${aws.cognito.user-pool-id}") String userPoolId,
			@Value("${aws.cognito.client-id}") String clientId) {

		String issuer = "https://cognito-idp." + region + ".amazonaws.com/" + userPoolId;

		String jwkSetUri = issuer + "/.well-known/jwks.json";

		NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

		// 発行元と有効期限などの検証
		OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);

		// 発行対象の検証
		OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<java.util.List<String>>("aud",
				aud -> aud != null && aud.contains(clientId));

		// トークンの用途の検証
		OAuth2TokenValidator<Jwt> tokenUseValidator = new JwtClaimValidator<String>("token_use", "id"::equals);

		// 有効期限が存在することの検証
		OAuth2TokenValidator<Jwt> expirationValidator = new JwtClaimValidator<java.time.Instant>("exp",
				exp -> exp != null);

		// すべての検証条件を設定
		decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator,
				tokenUseValidator, expirationValidator));

		return decoder;
	}
}
