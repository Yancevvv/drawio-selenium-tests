package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class ActionNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ActionNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public ActionNodeDialog setText(String text) {
        WebElement textarea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".mxWindowPane textarea")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", textarea);

        textarea.sendKeys(Keys.CONTROL + "a");
        textarea.sendKeys(Keys.DELETE);
        textarea.sendKeys(text);

        return this;
    }

    public ActionNodeDialog setVariable(String name) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='New variable']")
        ));
        input.clear();
        input.sendKeys(name);
        return this;
    }

    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
}
