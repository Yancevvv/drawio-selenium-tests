import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DrawIoAddRectangleTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String DRAWIO_URL =
            System.getProperty("drawio.url",
                    System.getenv().getOrDefault("DRAWIO_URL", "http://localhost:8080"));

    @BeforeAll
    public void setUp() {
        System.out.println("Draw.io URL: " + DRAWIO_URL);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        // Для CI используем headless режим
        if ("true".equalsIgnoreCase(System.getenv("CI"))) {
            options.addArguments("--headless=new");
        }

        // WebDriverManager автоматически скачает нужную версию драйвера
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver(options);
        System.out.println("✓ ChromeDriver started");

        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get(DRAWIO_URL);
        System.out.println("✓ Page loaded: " + driver.getTitle());

        waitForEditor();
    }

    private void waitForEditor() {
        System.out.println("Waiting for editor...");

        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".geSidebar")),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".geSidebarContainer"))
        ));

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".geDiagramContainer")
        ));

        System.out.println("✓ Editor is ready");
    }

    @Test
    @DisplayName("Add rectangle to canvas")
    public void testAddRectangle() {
        try {
            closeDialogs();

            WebElement shape = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".geSidebar .geItem, .geSidebarContainer .geItem")
            ));

            System.out.println("Found shape element");
            shape.click();

            WebElement canvas = driver.findElement(By.cssSelector(".geDiagramContainer"));
            canvas.click();
            System.out.println("Clicked on canvas");

            Thread.sleep(1000); // Даем время на отрисовку

            List<WebElement> canvasElements = driver.findElements(
                    By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
            );

            Assertions.assertTrue(canvasElements.size() > 0,
                    "Shape should be added to canvas. Found: " + canvasElements.size() + " elements");

            System.out.println("✓ Shape successfully added to canvas");
            takeScreenshot("success");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during test", e);
        } catch (Exception e) {
            takeScreenshot("error");
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void closeDialogs() {
        try {
            WebElement body = driver.findElement(By.tagName("body"));
            body.sendKeys(Keys.ESCAPE);
            Thread.sleep(500);
            System.out.println("Closed dialogs with ESC");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("No dialogs to close");
        }
    }

    private void takeScreenshot(String name) {
        try {
            if (driver instanceof TakesScreenshot) {
                File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                Path targetDir = Paths.get("target", "screenshots");
                Files.createDirectories(targetDir);
                Path targetFile = targetDir.resolve(name + ".png");
                Files.copy(screenshot.toPath(), targetFile);
                System.out.println("Screenshot saved: " + targetFile.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }

    @AfterAll
    public void tearDown() {
        if (driver != null) {
            try {
                takeScreenshot("final_state");
            } catch (Exception ignored) {}
            driver.quit();
            System.out.println("✓ Browser closed");
        }
    }
}