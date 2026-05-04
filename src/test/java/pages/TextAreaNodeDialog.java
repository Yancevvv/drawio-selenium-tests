package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class TextAreaNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TextAreaNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public TextAreaNodeDialog setText(String text) {
        WebElement textarea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".mxWindowPane textarea")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", textarea);

        textarea.sendKeys(Keys.CONTROL + "a");
        textarea.sendKeys(Keys.DELETE);
        textarea.sendKeys(text);

        return this;
    }

    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
    public void apply() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Apply')]")
        )).click();
    }
    public void save() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Save')]")
        )).click();
    }
}
