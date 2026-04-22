package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
public class RelationshipConstructorDialog {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public RelationshipConstructorDialog(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public RelationshipConstructorDialog setName(String name) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Relationship name']")
        ));
        input.clear();
        input.sendKeys(name);
        return this;
    }

    public RelationshipConstructorDialog addRelation() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'+')]")
        )).click();
        return this;
    }

    public RelationshipConstructorDialog selectTargetClass(String text) {
        WebElement select = driver.findElements(By.cssSelector("select"))
                .stream()
                .filter(s -> s.getText().contains(text))
                .findFirst().orElseThrow();

        new Select(select).selectByVisibleText(text);
        return this;
    }

    public RelationshipConstructorDialog enableBetweenClasses() {
        WebElement check = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(), 'is relationship between classes')]/following-sibling::input[@type='checkbox']")
        ));
        if (!check.isSelected()) check.click();
        return this;
    }

    public RelationshipConstructorDialog setType(String type) {
        WebElement select = driver.findElements(By.cssSelector("select"))
                .stream()
                .filter(s -> s.getText().contains("One to"))
                .findFirst().orElseThrow();

        new Select(select).selectByVisibleText(type);
        return this;
    }

    public void create() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create')]")
        )).click();
    }
}
