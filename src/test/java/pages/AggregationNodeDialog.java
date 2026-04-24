package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class AggregationNodeDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AggregationNodeDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void selectAnd() {
        click("And");
    }

    public void selectOr() {
        click("Or");
    }

    public void selectHyp() {
        click("HYP");
    }

    private void click(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'" + text + "')]")
        )).click();
    }
}
