package com.obs;

import com.microsoft.playwright.*;

public class BrowserManager {
    private Browser browser;
    private Playwright playwright;
    private BrowserContext browserContext;

    public void initializeContext() {
        this.playwright = Playwright.create();
        this.browser = playwright.chromium()
                .connectOverCDP("http://127.0.0.1:9222");

        if (!this.browser.contexts().isEmpty()) {
            this.browserContext = this.browser.contexts().getFirst();
        }
    }

    public BrowserContext getBrowserContext() {
        return this.browserContext;
    }

    public void closeContext() {
        if (this.browser != null) {
            this.browser.close();
        }
    }
}
