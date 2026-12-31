package jp.co.sfrontier.ss3.app.user.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jp.co.sfrontier.ss3.app.user.dto.UserInfoResponse;
import jp.co.sfrontier.ss3.app.user.dto.UserSearchRequest;
import jp.co.sfrontier.ss3.app.user.dto.UserUpdateRequest;
import jp.co.sfrontier.ss3.app.user.service.UserInfoService;
import lombok.RequiredArgsConstructor;

/**
 * ユーザー管理画面を制御するクラス
 */
@Controller
@RequiredArgsConstructor
public class UserInfoController {
	
	private final UserInfoService service;
	
	/**
	 * 一覧表示(初期表示)
	 */
	@GetMapping("/user/list")
	public String showList(Model model) {

		List<UserInfoResponse> userList = service.findAll();

		model.addAttribute("userlist", userList);
		model.addAttribute("userSearchRequest", new UserSearchRequest());
		model.addAttribute("activeMenu", "user");
		
		return "user/search";
	}
	
	/**
	 * 検索
	 */
	@PostMapping("/user/search")
	public String search(
			@ModelAttribute UserSearchRequest userSearchRequest,
			Model model) {

		List<UserInfoResponse> userList = service.search(userSearchRequest);

		model.addAttribute("userlist", userList);
		model.addAttribute("userSearchRequest",userSearchRequest);

		return "user/search";
	}
	
	/**
	 * 編集画面表示(status変更)
	 */
	@GetMapping("/user/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {

		UserInfoResponse user = service.findById(id);

		UserUpdateRequest request = new UserUpdateRequest();
		request.setUserId(user.getUserId());
		request.setStatus(user.getStatus());
		request.setVersion(user.getVersion());

		model.addAttribute("user", user);
		model.addAttribute("userUpdateRequest", request);

		return "user/edit";
	}

	@PostMapping("/user/status/update")
	public String updateStatus(
			@ModelAttribute UserUpdateRequest userUpdateRequest,
			RedirectAttributes redirectAttributes) {

		try {
			boolean updated = service.updateStatus(userUpdateRequest);

			if (updated) {
				redirectAttributes.addFlashAttribute(
						"successMessage", "ユーザーのステータスを更新しました。");
			} else {
				redirectAttributes.addFlashAttribute(
						"errorMessage", "ユーザーのステータスを更新できませんでした。");
			}
		} catch (RuntimeException e) {
			redirectAttributes.addFlashAttribute(
					"errorMessage", "更新中にエラーが発生しました。");
		}

		return "redirect:/user/list";
	}

}
