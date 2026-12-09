package jp.co.sfrontier.ss3.app.home;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.sfrontier.ss3.app.auth.service.LoginUserDetails;
import jp.co.sfrontier.ss3.app.home.service.HomeService;
import lombok.RequiredArgsConstructor;

/** ログインしているユーザに応じたホーム画面を制御する。 */
@Controller
@RequiredArgsConstructor
public class HomeController {
    private final HomeService homeService;

    @GetMapping("/home")
    public String showHome(@AuthenticationPrincipal LoginUserDetails loginUser, Model model) {
        boolean isAdmin = loginUser.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("activeMenu", "home");

        if (isAdmin) {
            model.addAttribute("adminHome", homeService.findAdminHome(loginUser));
            return "home/adminhome";
        }
        model.addAttribute("userHome", homeService.findUserHome(loginUser));
        return "home/home";
    }
}
