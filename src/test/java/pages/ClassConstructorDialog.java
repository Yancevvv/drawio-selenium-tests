package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class ClassConstructorDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ClassConstructorDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public ClassConstructorDialog setClassName(int index, String name) {
        String xpath = "(//input[@placeholder='Class name'])[" + index + "]";
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        input.clear();
        input.sendKeys(name);
        return this;
    }

    public ClassConstructorDialog setExtend(String text) {
        driver.findElement(By.cssSelector("input[placeholder='Extend']")).sendKeys(text);
        return this;
    }

    public ClassConstructorDialog setExpression(String text) {
        driver.findElement(By.cssSelector("textarea[placeholder='Expression']")).sendKeys(text);
        return this;
    }
    public ClassConstructorDialog addClass() {
        WebElement add = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Add Class')]")
        ));
        add.click();
        return this;
    }
    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }

    public boolean isClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("input[placeholder='Class name']")
        ));
    }
}
