package jp.co.sfrontier.ss3.app.auth.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jp.co.sfrontier.ss3.app.auth.dto.ChangePasswordForm;
import jp.co.sfrontier.ss3.app.auth.dto.ForgotPasswordForm;
import jp.co.sfrontier.ss3.app.auth.service.ChangePasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CodeMismatchException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ExpiredCodeException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InvalidPasswordException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.LimitExceededException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.TooManyRequestsException;

/**
 * パスワード再設定画面を制御するクラス
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class ChangePasswordController {

    private final ChangePasswordService service;

    /**
     * 確認コード送信画面を表示する。
     */
    @GetMapping("/forgotPassword")
    public String showForgotPasswordPage(Model model) {

        model.addAttribute("forgotPasswordForm", new ForgotPasswordForm());

        return "auth/forgotPassword";
    }

    /**
     * パスワード再設定用の確認コードを送信する。
     */
    @PostMapping("/forgotPassword")
    public String sendConfirmationCode(
            @Valid @ModelAttribute("forgotPasswordForm") ForgotPasswordForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // 入力項目のバリデーションチェックを行う
        if (bindingResult.hasErrors()) {
            return "auth/forgotPassword";
        }

        try {
            // Cognitoから確認コードを送信する
            service.sendConfirmationCode(
                    form.getUserNameOrMailAddress());

        } catch (RuntimeException e) {

            // ユーザーの存在有無などを画面に公開しない
            log.warn("確認コード送信処理に失敗しました。例外種別: {}",
                    e.getClass().getSimpleName());
        }

        // パスワード再設定画面へユーザー名を引き渡す
        redirectAttributes.addFlashAttribute(
                "resetUsername",
                form.getUserNameOrMailAddress());

        redirectAttributes.addFlashAttribute(
                "message",
                "再設定可能なアカウントの場合、登録済みのメールアドレスに確認コードが送信されます。");

        return "redirect:/changePassword";
    }

    /**
     * パスワード再設定画面を表示する。
     */
    @GetMapping("/changePassword")
    public String showChangePasswordPage(Model model) {

        ChangePasswordForm form = new ChangePasswordForm();

        // 確認コード送信画面から引き渡されたユーザー名を設定する
        Object username = model.getAttribute("resetUsername");

        if (username instanceof String value) {
            form.setUserNameOrMailAddress(value);
        }

        model.addAttribute("changePasswordForm", form);

        return "auth/changePassword";
    }

    /**
     * 確認コードを検証し、パスワードを再設定する。
     */
    @PostMapping("/changePassword")
    public String changePassword(
            @Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        // 入力項目のバリデーションチェックを行う
        if (bindingResult.hasErrors()) {
            return "auth/changePassword";
        }

        try {
            // Cognitoのパスワードを再設定する
            service.changePassword(
                    form.getUserNameOrMailAddress(),
                    form.getConfirmationCode(),
                    form.getNewPassword());

        } catch (CodeMismatchException e) {

            model.addAttribute("errorMessage",
                    "確認コードが正しくありません。");

            return "auth/changePassword";

        } catch (ExpiredCodeException e) {

            model.addAttribute("errorMessage",
                    "確認コードの有効期限が切れています。再度送信してください。");

            return "auth/changePassword";

        } catch (InvalidPasswordException e) {

            model.addAttribute("errorMessage",
                    "パスワードが設定条件を満たしていません。");

            return "auth/changePassword";

        } catch (LimitExceededException | TooManyRequestsException e) {

            model.addAttribute("errorMessage",
                    "操作回数の上限に達しました。時間をおいて再度お試しください。");

            return "auth/changePassword";

        } catch (RuntimeException e) {

            log.error("パスワード再設定処理に失敗しました。例外種別: {}",
                    e.getClass().getSimpleName());

            model.addAttribute("errorMessage",
                    "パスワードを再設定できませんでした。");

            return "auth/changePassword";
        }

        // 再設定完了後、ログイン画面へ遷移する
        redirectAttributes.addFlashAttribute(
                "loginMessage",
                "パスワードを変更しました。ログインしてください。");

        return "redirect:/login";
    }
}