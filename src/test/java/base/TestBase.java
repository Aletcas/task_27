package base;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import utils.AuthStateManager;

public abstract class TestBase {
    protected static Playwright playwright;
    protected static Browser browser;

    protected BrowserContext context;
    protected Page page;

    @BeforeAll
    static void initBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(100) // Для наглядности
        );
    }

    @BeforeEach
    void initTest() {
        createBrowserContext();
        createPage();
    }

    protected void createBrowserContext() {
        // По умолчанию создаём чистый контекст
        // Для аутентифицированных тестов нужно переопределить
        context = browser.newContext();
    }

    protected void createPage() {
        page = context.newPage();
        page.setDefaultTimeout(15000);
    }

    @AfterEach
    void cleanupTest() {
        if (page != null) page.close();
        if (context != null) context.close();
    }

    @AfterAll
    static void cleanupBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}