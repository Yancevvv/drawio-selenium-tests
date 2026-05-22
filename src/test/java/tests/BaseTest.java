package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.junit.jupiter.api.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected static Path downloadDir;
    @BeforeAll
    public static void setupLogging() {
        // Подавление предупреждений Selenium
        System.setProperty("webdriver.chrome.silentOutput", "true");
        System.setProperty("selenium.silent", "true");

        // Настройка логирования
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);
        Logger.getLogger("org.openqa.selenium.devtools").setLevel(Level.SEVERE);
        Logger.getLogger("org.openqa.selenium.chromium").setLevel(Level.SEVERE);
    }
    @BeforeEach
    void setUp() {
        downloadDir = Paths.get(System.getProperty("user.dir"), "target", "downloads");
        downloadDir.toFile().mkdirs();

        System.out.println("Download directory: " + downloadDir.toAbsolutePath());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-gpu");
        // используем prefs для директории скачивания
        java.util.Map<String, Object> prefs = new java.util.HashMap<>();
        prefs.put("download.default_directory", downloadDir.toAbsolutePath().toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.manage().window().setSize(new Dimension(1920, 1080));

        driver.get(getBaseUrl());
        waitForEditor();
    }

    protected String getBaseUrl() {
        return System.getProperty("drawio.url",
                System.getenv().getOrDefault("DRAWIO_URL",
                        "http://localhost:8080/draw/?plugins=comprehension"));
    }

    protected void waitForEditor() {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".geDiagramContainer")
        ));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }
}
