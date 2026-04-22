package utils;

import org.openqa.selenium.*;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
public class ScreenshotUtil {
    public static void take(WebDriver driver, String name) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            Path dir = Paths.get("target/screenshots");
            Files.createDirectories(dir);

            Files.copy(screenshot.toPath(), dir.resolve(name + ".png"));
        } catch (Exception ignored) {}
    }
}
