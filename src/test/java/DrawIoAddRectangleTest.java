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
                    System.getenv().getOrDefault("DRAWIO_URL", "http://localhost:8080/draw/?plugins=comprehension"));

    @BeforeAll
    public void setUp() {
        System.out.println("Draw.io URL: " + DRAWIO_URL);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");

        options.addArguments("user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.7632.116 Safari/537.36");

        options.addArguments("--window-size=1920,1080");
        options.addArguments("--force-device-scale-factor=1");

        if ("true".equalsIgnoreCase(System.getenv("CI"))) {
            options.addArguments("--headless=new");
            options.addArguments("--force-device-scale-factor=1");
            System.out.println("Running in headless mode");
        }

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver(options);
        driver.manage().window().setSize(new Dimension(1920, 1080));
        System.out.println("ChromeDriver started");

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get(DRAWIO_URL);
        System.out.println("Page loaded: " + driver.getTitle());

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

        System.out.println("Editor is ready");
    }

    private void verifyPluginLoaded() {
        System.out.println("\n=== Plugin Diagnostics ===");
        
        // 1. Проверяем наличие тега <script> с плагином
        List<WebElement> pluginScripts = driver.findElements(
            By.xpath("//script[contains(@src, 'comprehension.js')]"));
        
        if (!pluginScripts.isEmpty()) {
            System.out.println("Plugin script tag FOUND (" + pluginScripts.size() + " found)");
            for (WebElement script : pluginScripts) {
                String src = script.getAttribute("src");
                System.out.println("   → " + src);
            }
        } else {
            System.out.println("Plugin script tag NOT FOUND in DOM");
            
            // Дополнительная диагностика: проверяем все скрипты
            List<WebElement> allScripts = driver.findElements(By.tagName("script"));
            System.out.println("   Total script tags: " + allScripts.size());
            
            // Показываем первые 15 скриптов для анализа
            int maxToShow = Math.min(15, allScripts.size());
            for (int i = 0; i < maxToShow; i++) {
                String src = allScripts.get(i).getAttribute("src");
                if (src != null && !src.trim().isEmpty()) {
                    System.out.println("   [" + (i+1) + "] " + src.substring(0, Math.min(80, src.length())));
                }
            }
        }
        
        // 2. Проверяем через JavaScript, загрузился ли плагин в глобальную область
        try {
            Boolean pluginInWindow = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return typeof window.comprehension !== 'undefined' || " +
                "typeof window.ComprehensionPlugin !== 'undefined' || " +
                "(typeof window.Draw !== 'undefined' && window.Draw.plugins && window.Draw.plugins.comprehension);"
            );
            
            if (Boolean.TRUE.equals(pluginInWindow)) {
                System.out.println("Plugin JavaScript object detected in window scope");
                
                // Дополнительная информация о типе объекта
                String pluginType = (String) ((JavascriptExecutor) driver).executeScript(
                    "if (typeof window.comprehension !== 'undefined') return 'window.comprehension (' + typeof window.comprehension + ')'; " +
                    "if (typeof window.ComprehensionPlugin !== 'undefined') return 'window.ComprehensionPlugin (' + typeof window.ComprehensionPlugin + ')'; " +
                    "if (window.Draw && window.Draw.plugins && window.Draw.plugins.comprehension) return 'Draw.plugins.comprehension'; " +
                    "return 'unknown';"
                );
                System.out.println("   Plugin type: " + pluginType);
                
            } else {
                System.out.println("Plugin JavaScript object NOT found in window scope");
                
                // Диагностика: какие глобальные переменные содержат "comprehension"
                @SuppressWarnings("unchecked")
                List<String> matchingGlobals = (List<String>) ((JavascriptExecutor) driver).executeScript(
                    "return Object.keys(window).filter(key => key.toLowerCase().includes('comprehension'));"
                );
                
                if (matchingGlobals != null && !matchingGlobals.isEmpty()) {
                    System.out.println("   Similar global variables found:");
                    for (String varName : matchingGlobals) {
                        System.out.println("     → " + varName);
                    }
                } else {
                    System.out.println("   No global variables containing 'comprehension' found");
                }
            }
        } catch (Exception e) {
            System.out.println("Error checking window scope: " + e.getMessage());
        }
        
        // 3. Проверяем консоль браузера на ошибки загрузки
        try {
            @SuppressWarnings("unchecked")
            List<Object> logs = (List<Object>) ((JavascriptExecutor) driver).executeScript(
                "return window.PluginLogger ? window.PluginLogger.getReport() : [];"
            );
            
            if (logs != null && !logs.isEmpty()) {
                System.out.println("Plugin logger found with " + logs.size() + " entries");
                int errorCount = 0;
                for (int i = 0; i < Math.min(5, logs.size()); i++) {
                    System.out.println("   [" + i + "] " + logs.get(i));
                }
            } else {
                System.out.println("Plugin logger not available (normal if PreConfig.js not loaded)");
            }
        } catch (Exception e) {
            
        }
        
        System.out.println("==========================\n");
    }   

    @Test
    @DisplayName("Add rectangle to canvas")
    public void testAddRectangle() {
        // Добавляем задержку для полной загрузки плагинов
        try {
            Thread.sleep(3000); // Дать время на асинхронную загрузку плагинов
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Выполняем расширенную диагностику
        verifyPluginLoaded();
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