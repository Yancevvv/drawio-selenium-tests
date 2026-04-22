package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.junit.jupiter.api.*;
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox", "--disable-gpu");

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
