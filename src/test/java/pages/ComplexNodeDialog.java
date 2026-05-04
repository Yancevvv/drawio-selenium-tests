package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class ComplexNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ComplexNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public ComplexNodeDialog setText(String text) {
        WebElement textarea = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".mxWindowPane textarea")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", textarea);

        textarea.sendKeys(Keys.CONTROL + "a");
        textarea.sendKeys(Keys.DELETE);
        textarea.sendKeys(text);

        return this;
    }

    public ComplexNodeDialog setVariable(String var) {
        WebElement input = driver.findElement(
                By.cssSelector("input[placeholder='New variable']")
        );
        input.clear();
        input.sendKeys(var);
        return this;
    }

    public ComplexNodeDialog selectToken() {
        try {
            WebElement select = driver.findElement(By.tagName("select"));
            new Select(select).selectByVisibleText("token");
        } catch (Exception ignored) {}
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
}
