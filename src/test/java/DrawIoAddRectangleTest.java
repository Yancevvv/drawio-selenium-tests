import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.interactions.Actions;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;

public class DrawIoAddRectangleTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu", "--no-sandbox", "--start-maximized", "--window-size=1920,1080");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-dev-shm-usage");
        options.setExperimentalOption("useAutomationExtension", false);
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
        }

        WebDriverManager.chromedriver().clearDriverCache().setup();
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(60)); // увеличено до 60 сек
        driver.get("https://app.diagrams.net/");
    }

    @Test
    public void testAddRectangle() {
        System.out.println("Ждём исчезновения 'Loading...'...");

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[contains(text(), 'Loading')]")));
        System.out.println("Редактор загружен");

        // Используем elementToBeClickable для гарантии видимости и возможности взаимодействия
        WebElement firstFigure = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".geSidebarContainer .geItem")
        ));
        System.out.println("Найдена и кликабельна фигура: " + firstFigure.getAttribute("title"));


        // Используем Actions API для двойного клика
        Actions actions = new Actions(driver);
        actions.doubleClick(firstFigure).perform(); // Выполняем двойной клик на найденном элементе

        System.out.println("Двойной клик выполнен через Actions API");

        // Ждём фигуру на холсте
        WebElement shapeOnCanvas = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//div[@class='geDiagramContainer']//*[name()='g' and .//*[name()='rect' or name()='path']]")
        ));
        System.out.println("Фигура добавлена");

        // Прокрутка
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", shapeOnCanvas);
    }


    @AfterEach
    public void tearDown() {
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        if (driver != null) driver.quit();
    }
}