package com.obs;

import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.obs.annotation.DelayedExecutor;
import com.obs.annotation.DelayedMethod;
import com.obs.utils.Console;
import com.obs.utils.Wait;

import java.util.Scanner;

import static com.obs.annotation.DelayValues.*;

public class PwHomePageHandler {
    private final PwPageHandler pwPageHandler;

    private static final String MOBILE_NUMBER = "7814773554";
    private static final String PW_HOME_PAGE = "https://www.pw.live/gate/electrical/batches";
    private static final String PW_STUDY_PAGE = "https://www.pw.live/study-v2/study";


    public PwHomePageHandler(PwPageHandler pwPageHandler) {
        this.pwPageHandler = pwPageHandler;
    }

    private Locator pwLoginBtn() {
        return pwPageHandler.getBrowserPage().getByRole(
                AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login/Register")
        );
    }

    @DelayedMethod(secs = DELAY_BEFORE_CHECKING_USER_AUTH)
    private boolean userAuthenticated() {
        return this.pwLoginBtn().count() == 0;
    }

    private void triggerLoginPopup() {
        this.pwLoginBtn().click();
    }

    @DelayedMethod(secs = DELAY_BEFORE_FILLING_NUMBER_FOR_AUTH)
    private void fillNumberForAuthentication() {
        Locator mobileInput = pwPageHandler.getBrowserPage()
                .locator("#pw_auth-v2-input_mobile_number");

        mobileInput.click();
        mobileInput.pressSequentially(
                MOBILE_NUMBER, new Locator.PressSequentiallyOptions().setDelay(200)
        );
    }

    @DelayedMethod(secs = DELAY_BEFORE_CLICKING_GET_OTP_BUTTON)
    private void clickOtpBtn() {
        Locator authLoginSection = pwPageHandler.getBrowserPage()
                .locator("#pw_auth-v2-login-section");

        Locator getOtpBtn = authLoginSection.getByRole(
                AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Get OTP")
        );

        if (getOtpBtn.count() > 0) {
            getOtpBtn.click();
        }
    }

    private void enterOtp() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter OTP: ");

        String otp = scanner.nextLine().trim();

        if (otp.length() != 6 || !otp.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("OTP must be exactly 6 digits");
        }

        Locator otpInput = pwPageHandler.getBrowserPage()
                .locator("#pw_auth-v2-otp-input_0");

        otpInput.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE));

        pwPageHandler.getBrowserPage()
                .keyboard()
                .type(otp, new Keyboard.TypeOptions().setDelay(50));
    }

    public void initiateProcess() {
        if (pwPageHandler.getBrowserContext() != null) {
            Console.step("Opening PW Home page.", 0, 1, 0);

            Wait.forSeconds(DELAY_BEFORE_OPENING_PW_HOME_PAGE);
            pwPageHandler.goToPWPage(PW_HOME_PAGE);
            pwPageHandler.waitForDocumentLoad(1, 0, 0);

            if (!this.userAuthenticated()) {
                DelayedExecutor.execute(this, "triggerLoginPopup");
                DelayedExecutor.execute(this, "fillNumberForAuthentication");
                DelayedExecutor.execute(this, "clickOtpBtn");
                DelayedExecutor.execute(this, "enterOtp");
            } else {
                Console.success("User is Already Authenticated!", 1, 0, 0);

                Console.info("Navigating to \"" + PW_STUDY_PAGE + "\" page.", 1, 1, 0);
                pwPageHandler.goToPWPage(PW_STUDY_PAGE);
                pwPageHandler.waitForDocumentLoad(1, 0, 0);
            }

            Wait.forSeconds(DELAY_AFTER_OPENING_PW_STUDY_PAGE);
            Console.info(
                    String.format("Execution halted for %d seconds: Waiting for dashboard to load.",
                            DELAY_AFTER_OPENING_PW_STUDY_PAGE
                    ), 1, 0, 0
            );
        }
    }
}
