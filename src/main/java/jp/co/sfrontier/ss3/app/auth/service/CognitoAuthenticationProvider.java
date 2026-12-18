package jp.co.sfrontier.ss3.app.auth.service;

import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import jp.co.sfrontier.ss3.app.user.entity.UserInformation;
import jp.co.sfrontier.ss3.app.auth.domain.UserRole;
import jp.co.sfrontier.ss3.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.NotAuthorizedException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserNotFoundException;

/**
 * Amazon Cognitoを利用してユーザー認証を行うクラス
 */
@Component
@RequiredArgsConstructor
public class CognitoAuthenticationProvider implements AuthenticationProvider {

	// Cognito認証サービス
	private final CognitoAuthService cognitoAuthService;

	// JWT検証用のデコーダー
	private final JwtDecoder jwtDecoder;

	// ユーザー情報リポジトリ
	private final UserRepository userRepository;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {

		// ログイン画面から入力されたユーザー名またはメールアドレスを取得
		String username = authentication.getName();

		// パスワードを取得
		Object credentials = authentication.getCredentials();

		if (!(credentials instanceof String password) || username.isBlank() || password.isBlank()) {
			throw new BadCredentialsException("ログイン情報が入力されていません");
		}

		// Cognitoで認証する
		InitiateAuthResponse response;

		try {
			response = cognitoAuthService.authenticate(username, password);

		} catch (NotAuthorizedException | UserNotFoundException e) {
			throw new BadCredentialsException("ユーザー名またはパスワードが正しくありません");

		} catch (SdkException e) {
			throw new AuthenticationServiceException("Cognito認証処理に失敗しました", e);
		}

		// 追加認証が必要な場合はログインを拒否する
		if (response.challengeName() != null) {
			throw new BadCredentialsException("追加認証が必要です");
		}

		// 認証結果を確認する
		if (response.authenticationResult() == null) {
			throw new BadCredentialsException("認証に失敗しました");
		}

		// IDトークンを取得する
		String idToken = response.authenticationResult().idToken();

		if (idToken == null || idToken.isBlank()) {
			throw new AuthenticationServiceException("IDトークンを取得できませんでした");
		}

		// IDトークンを検証する
		Jwt jwt;

		try {
			jwt = jwtDecoder.decode(idToken);

		} catch (JwtException e) {
			throw new BadCredentialsException("IDトークンの検証に失敗しました", e);
		}

		// Cognitoのユーザー固有ID（sub）を取得する
		String cognitoSub = jwt.getSubject();

		if (cognitoSub == null || cognitoSub.isBlank()) {
			throw new BadCredentialsException("ユーザー固有IDを取得できませんでした");
		}

		// subを使ってDBからユーザー情報を取得する
		UserInformation user = userRepository.findByCognitoSub(cognitoSub)
				.orElseThrow(() -> new BadCredentialsException("ユーザー情報が見つかりません"));

		// ユーザーが有効であることを確認する
		if (user.getStatus() != 1) {
			throw new DisabledException("ユーザーが無効です");
		}

		// DBのパスワード情報を保持しないようにする
		user.setPassword(null);

		// Cognitoのグループ情報を取得する
		List<String> groups = jwt.getClaimAsStringList("cognito:groups");

		// グループ情報が存在しない場合はログインを拒否する
		if (groups == null || groups.isEmpty()) {
			throw new BadCredentialsException("グループ情報が存在しません");
		}

		// 所属グループを確認する
		boolean isAdmin = groups.contains(UserRole.ADMIN.name());
		boolean isUser = groups.contains(UserRole.USER.name());

		// 権限を判定する
		List<GrantedAuthority> authorities;

		if (isAdmin && !isUser) {
		    authorities = List.of(new SimpleGrantedAuthority(UserRole.ADMIN.getAuthority()));
		} else if (isUser && !isAdmin) {
		    authorities = List.of(new SimpleGrantedAuthority(UserRole.USER.getAuthority()));
		} else {
		    throw new BadCredentialsException("グループの設定が正しくありません");
		}

		// ログインユーザー情報を生成する
		LoginUserDetails loginUserDetails = new LoginUserDetails(user, authorities);

		// 認証済みの認証情報を生成して返す
		return UsernamePasswordAuthenticationToken.authenticated(loginUserDetails, null, authorities);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}
}