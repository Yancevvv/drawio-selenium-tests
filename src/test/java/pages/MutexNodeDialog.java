package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class MutexNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MutexNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public MutexNodeDialog setValue(String value) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Value']")
        ));
        input.clear();
        input.sendKeys(value);
        return this;
    }

    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
}
