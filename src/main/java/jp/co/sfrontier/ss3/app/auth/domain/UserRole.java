package jp.co.sfrontier.ss3.app.auth.domain;

/**
 * Spring Security の認可に使用する権限定義
 */
public enum UserRole {

	/**
	 * 一般ユーザー
	 */
	USER,

	/**
	 * 管理者
	 */
	ADMIN,
	;

	/**
	 * Spring Security で使用する権限名を取得する
	 * 
	 * @return Spring Security で使用する権限名 例：ROLE_USER,ROLE_ADMIN
	 */
	public String getAuthority() {
		return "ROLE_" + name();
	}
}
