package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class StartNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public StartNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public StartNodeDialog setVariable(String name) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Variable name']")
        ));
        input.clear();
        input.sendKeys(name);
        return this;
    }

    public void create() {
        clickCreate();
    }

    private void clickCreate() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
}