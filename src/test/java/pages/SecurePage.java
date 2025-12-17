package pages;

import com.microsoft.playwright.Page;

public class SecurePage {
    private final Page page;

    public SecurePage(Page page) {
        this.page = page;
    }

    public void navigate() {
        page.navigate("https://the-internet.herokuapp.com/secure");
    }

    public boolean isLoaded() {
        return page.url().contains("/secure");
    }

    public boolean hasSecureAreaHeader() {
        return page.locator("h2").textContent().contains("Secure Area");
    }

    public boolean hasLogoutButton() { // Добавленный метод
        return page.locator("a.button.secondary.radius").isVisible();
    }

    public void logout() {
        page.locator("a.button.secondary.radius").click();
    }
}
