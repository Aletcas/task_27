package tests;

import base.AuthTestBase;
import pages.LoginPage;
import pages.SecurePage;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import utils.AuthStateManager;

import static org.junit.jupiter.api.Assertions.*;

public class OptimizedLoginTest extends AuthTestBase {

    @Test
    void testSecureAreaWithCachedAuth() {
        SecurePage securePage = new SecurePage(page);
        securePage.navigate();

        assertTrue(securePage.isLoaded(),
                "Должен быть доступ к защищённой странице через кэшированную аутентификацию");
    }

    @Test
    void testMultipleAccessWithCachedToken() {
        SecurePage securePage = new SecurePage(page);

        // Первый доступ
        securePage.navigate();
        assertTrue(securePage.isLoaded());

        // Второй доступ (должен работать без повторного логина)
        page.navigate("https://the-internet.herokuapp.com/");
        securePage.navigate();
        assertTrue(securePage.isLoaded(),
                "Второй доступ должен работать через кэшированный токен");

        // Проверяем кнопку выхода
        assertTrue(securePage.hasLogoutButton(),
                "Должна быть видна кнопка выхода");
    }

    @Test
    void testAccessDeniedWithoutAuthentication() {
        try (BrowserContext cleanContext = browser.newContext();
             Page cleanPage = cleanContext.newPage()) {

            SecurePage securePage = new SecurePage(cleanPage);
            securePage.navigate();

            assertTrue(cleanPage.url().contains("/login"),
                    "Без аутентификации должны быть перенаправлены на страницу логина");

            // Теперь логинимся
            LoginPage loginPage = new LoginPage(cleanPage);
            loginPage.navigate();
            loginPage.login("tomsmith", "SuperSecretPassword!");

            // Теперь доступ должен быть
            assertTrue(securePage.isLoaded(),
                    "После логина должен быть доступ к защищённой странице");
        }
    }

    @Test
    @DisplayName("Авторизация нового пользователя через Page Object")
    void testNewUserLoginWithPageObject() {
        // Создаём новый контекст для другого "пользователя"
        try (BrowserContext newUserContext = browser.newContext();
             Page newUserPage = newUserContext.newPage()) {

            LoginPage loginPage = new LoginPage(newUserPage);
            loginPage.navigate();
            loginPage.login("tomsmith", "SuperSecretPassword!");

            SecurePage securePage = new SecurePage(newUserPage);
            assertTrue(securePage.isLoaded(),
                    "Новый пользователь должен успешно залогиниться");

            // Можем сохранить состояние для этого пользователя
            AuthStateManager.saveAuthState(newUserContext, "new-user-state.json");
        }
    }

    @Test
    @DisplayName("Выход из системы")
    void testLogout() {
        SecurePage securePage = new SecurePage(page);
        securePage.navigate();

        assertTrue(securePage.isLoaded(),
                "Должны быть авторизованы");

        // Выходим
        securePage.logout();

        // Проверяем, что вышли
        assertTrue(page.url().contains("/login"),
                "После выхода должны быть на странице логина");

        // Пытаемся вернуться на защищённую страницу
        securePage.navigate();
        assertTrue(page.url().contains("/login"),
                "После выхода доступ к защищённой странице должен быть запрещён");
    }
}
