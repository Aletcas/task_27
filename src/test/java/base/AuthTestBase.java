package base;

import pages.SecurePage;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.BeforeAll;
import utils.AuthStateManager;
import java.nio.file.Paths;

public abstract class AuthTestBase extends TestBase {

    private static final String AUTH_STATE_FILE = "state.json";
    private static final String USERNAME = "tomsmith";
    private static final String PASSWORD = "SuperSecretPassword!";

    @BeforeAll
    static void ensureAuthentication() {
        if (!AuthStateManager.isAuthStateValid(AUTH_STATE_FILE, 30)) {
            performLoginAndSaveState();
        }
    }

    private static void performLoginAndSaveState() {
        try (BrowserContext loginContext = browser.newContext();
             Page loginPage = loginContext.newPage()) {

            // Используем Page Object - исправленная строка
            pages.LoginPage loginPageObject = new pages.LoginPage(loginPage); // Исправлено
            loginPageObject.navigate();
            loginPageObject.login(USERNAME, PASSWORD);

            // Сохраняем состояние
            AuthStateManager.saveAuthState(loginContext, AUTH_STATE_FILE);
            System.out.println("✅ Аутентификация сохранена");
        }
    }

    @Override
    protected void createBrowserContext() {
        // Создаём контекст с сохранённой аутентификацией
        context = AuthStateManager.createContextWithSavedAuth(browser, AUTH_STATE_FILE);
    }
}