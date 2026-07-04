package com.obs;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.obs.annotation.DelayedMethod;
import com.obs.utils.Console;

import static com.obs.annotation.DelayValues.DELAY_BEFORE_PLAYWRIGHT_PAGE_INSTANTIATION;

public class PwPageHandler extends BrowserManager {
    private Page browserPage;

    public PwPageHandler() {
        super();
        super.initializeContext();
    }

    @DelayedMethod(secs = DELAY_BEFORE_PLAYWRIGHT_PAGE_INSTANTIATION)
    public void initiatePage() {
        this.browserPage = super.getBrowserContext().newPage();
    }

    public void goToPWPage(String pageLink) {
        this.browserPage.navigate(pageLink);
        this.browserPage.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public void waitForDocumentLoad() {
        waitForDocumentLoad(0, 0, 0);
    }

    public void waitForDocumentLoad(int tabs, int preNewLine, int postNewLine) {
        this.browserPage.waitForLoadState(LoadState.LOAD);
        this.browserPage.waitForFunction(
                "() => document.readyState === 'complete'"
        );

        Console.info(
                "Waiting for DOM load to complete.",
                tabs, preNewLine, postNewLine
        );
    }

    public Page getBrowserPage() {
        return this.browserPage;
    }
}
