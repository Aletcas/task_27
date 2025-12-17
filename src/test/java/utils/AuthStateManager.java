package utils;

import com.microsoft.playwright.*;
import java.nio.file.*;
import java.time.Instant;

public class AuthStateManager {
    private static final String DEFAULT_AUTH_DIR = "playwright/.auth";

    public static String getAuthStatePath(String fileName) {
        return Paths.get(DEFAULT_AUTH_DIR, fileName).toString();
    }

    public static void saveAuthState(BrowserContext context, String fileName) {
        createAuthDirectory();
        context.storageState(new BrowserContext.StorageStateOptions()
                .setPath(Paths.get(getAuthStatePath(fileName))));
    }

    public static BrowserContext createContextWithSavedAuth(Browser browser, String fileName) {
        Path statePath = Paths.get(getAuthStatePath(fileName));
        if (!Files.exists(statePath)) {
            throw new RuntimeException("Файл аутентификации не найден: " + statePath);
        }
        return browser.newContext(new Browser.NewContextOptions()
                .setStorageStatePath(statePath));
    }

    public static boolean isAuthStateValid(String fileName, int timeoutMinutes) {
        try {
            Path path = Paths.get(getAuthStatePath(fileName));
            if (!Files.exists(path)) return false;

            long lastModified = Files.getLastModifiedTime(path).toMillis();
            long timeoutAgo = Instant.now().minusSeconds(timeoutMinutes * 60L).toEpochMilli();

            return lastModified > timeoutAgo;
        } catch (Exception e) {
            return false;
        }
    }

    private static void createAuthDirectory() {
        try {
            Path authDir = Paths.get(DEFAULT_AUTH_DIR);
            if (!Files.exists(authDir)) {
                Files.createDirectories(authDir);
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать директорию для аутентификации", e);
        }
    }
}
