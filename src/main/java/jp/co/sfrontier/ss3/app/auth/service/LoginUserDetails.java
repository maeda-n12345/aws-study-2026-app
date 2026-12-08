package jp.co.sfrontier.ss3.app.auth.service;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jp.co.sfrontier.ss3.app.auth.domain.UserRole;
import jp.co.sfrontier.ss3.app.user.entity.UserInformation;
import lombok.RequiredArgsConstructor;

/**
 * ログインユーザーの情報と権限を保持するクラス
 */
@RequiredArgsConstructor
public class LoginUserDetails implements UserDetails {

	private final UserInformation user;

	// ログインユーザーの権限
	private final Collection<? extends GrantedAuthority> authorities;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return null;
	}

	@Override
	public String getUsername() {
		return user.getUserName();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return user.getStatus() == 1;
	}

	public UserInformation getUser() {
		return user;
	}

	/**
	 * ログインユーザーが管理者かどうかを判定する
	 *
	 * @return 管理者ならtrue、管理者以外ならfalse
	 */
	public boolean isAdmin() {
		return getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals(UserRole.ADMIN.getAuthority()));
	}
}
