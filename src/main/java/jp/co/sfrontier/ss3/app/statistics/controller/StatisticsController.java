
package jp.co.sfrontier.ss3.app.statistics.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jp.co.sfrontier.ss3.app.auth.service.LoginUserDetails;
import jp.co.sfrontier.ss3.app.statistics.dto.StatisticsPage;
import jp.co.sfrontier.ss3.app.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;

/**
 * 対戦成績画面へのリクエストを処理するクラス。
 */
@Controller
@RequiredArgsConstructor
public class StatisticsController {

    /** 対戦成績の取得および算出を行うService */
    private final StatisticsService statisticsService;

    /**
     * ログインユーザーの対戦成績画面を表示する。
     *
     * @param loginUser ログインユーザー情報
     * @param model 画面へのデータ受け渡し用Model
     * @return 対戦成績画面のテンプレート名
     */
    @GetMapping("/statistics")
    public String showStatistics(
            @AuthenticationPrincipal LoginUserDetails loginUser,
            Model model) {

    	//ユーザーIDを取得
        Long userId = loginUser.getUser().getUserId();

        StatisticsPage statistics =
                statisticsService.findStatistics(userId);

        model.addAttribute("statistics", statistics);
        model.addAttribute("activeMenu", "statistics");

        return "statistics/statistics";
    }
}
