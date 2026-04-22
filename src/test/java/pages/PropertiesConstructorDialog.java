package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;

public class PropertiesConstructorDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PropertiesConstructorDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public PropertiesConstructorDialog setName(String name) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Name']")
        ));
        input.clear();
        input.sendKeys(name);
        return this;
    }

    public PropertiesConstructorDialog setMinMax(String min, String max) {
        List<WebElement> numberInputs = driver.findElements(By.cssSelector("input[type='number']"));
        if (numberInputs.size() >= 2) {
            numberInputs.get(0).sendKeys(min);
            numberInputs.get(1).sendKeys(max);
        }
        return this;
    }

    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }

    public boolean isClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("input[placeholder='Name']")
        ));
    }
}
