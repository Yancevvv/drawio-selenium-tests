import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import io.github.bonigarcia.wdm.WebDriverManager;

import java.io.File;
import java.nio.file.*;
import java.time.Duration;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DrawIoAddRectangleTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String DRAWIO_URL =
            System.getProperty("drawio.url",
                    System.getenv().getOrDefault("DRAWIO_URL",
                            "http://localhost:8080/draw/?plugins=comprehension"));

    @BeforeAll
    void setup() {

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        if ("true".equalsIgnoreCase(System.getenv("CI"))) {
            options.addArguments("--headless=new");
        }

        WebDriverManager.chromedriver().setup();

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(driver, Duration.ofSeconds(40));

        driver.get(DRAWIO_URL);

        waitForPageReady();
        waitForEditorReady();

        printDiagnostics("EDITOR READY");
    }

    private void waitForPageReady() {

        wait.until(d ->
                ((JavascriptExecutor) d)
                        .executeScript("return document.readyState")
                        .equals("complete")
        );
    }

    private void waitForEditorReady() {

        wait.until(d ->
                ((JavascriptExecutor) d)
                        .executeScript("return window.EditorUi != null")
        );

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".geDiagramContainer")
        ));
    }

    private WebElement waitForCanvas() {

        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".geDiagramContainer")
        ));
    }

    private WebElement waitForSidebarShape() {

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".geSidebar, .geSidebarContainer")
        ));

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector(".geSidebar .geItem, .geSidebarContainer .geItem"),
                5
        ));

        return wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".geSidebar .geItem, .geSidebarContainer .geItem")
        ));
    }

    @Test
    @DisplayName("Add rectangle to canvas")
    void addRectangleTest() {

        try {

            closeDialogs();

            WebElement shape = waitForSidebarShape();

            printDiagnostics("SIDEBAR READY");

            shape.click();

            WebElement canvas = waitForCanvas();

            canvas.click();

            wait.until(driver -> {

                List<WebElement> shapes = driver.findElements(
                        By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
                );

                return shapes.size() > 0;
            });

            printDiagnostics("SHAPE CREATED");

            Assertions.assertTrue(
                    driver.findElements(
                            By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
                    ).size() > 0,
                    "Shape should exist on canvas"
            );

            takeScreenshot("success");

        } catch (Throwable e) {

            printDiagnostics("TEST FAILED");

            takeScreenshot("failure");

            throw e;
        }
    }

    private void closeDialogs() {

        try {
            WebElement body = driver.findElement(By.tagName("body"));
            body.sendKeys(Keys.ESCAPE);

            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector(".geDialog")
            ));

        } catch (Exception ignored) {
        }
    }

    private void printDiagnostics(String stage) {

        System.out.println("\n==== DIAGNOSTICS : " + stage + " ====");

        System.out.println("URL: " + driver.getCurrentUrl());

        Dimension size = driver.manage().window().getSize();

        System.out.println("Window: " + size.width + "x" + size.height);

        System.out.println("Sidebar count: " +
                driver.findElements(By.cssSelector(".geSidebar, .geSidebarContainer")).size());

        System.out.println("Sidebar items: " +
                driver.findElements(By.cssSelector(".geItem")).size());

        System.out.println("Canvas: " +
                driver.findElements(By.cssSelector(".geDiagramContainer")).size());

        System.out.println("=====================================\n");
    }

    private void takeScreenshot(String name) {

        try {

            File src = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            Path dir = Paths.get("target/screenshots");

            Files.createDirectories(dir);

            Path file = dir.resolve(name + ".png");

            Files.copy(src.toPath(), file,
                    StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Screenshot saved: " + file);

        } catch (Exception e) {

            System.err.println("Screenshot failed: " + e.getMessage());
        }
    }

    @AfterAll
    void teardown() {

        if (driver != null) {

            takeScreenshot("final");

            driver.quit();
        }
    }
}