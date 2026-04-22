package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
public class MainMenuPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MainMenuPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openDictionaryConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(),'Dictionary constructors')]")
        )).click();
    }

    public void openNodeConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(),'Node constructors')]")
        )).click();
    }

    public void openClassConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Classes constructor')]")
        )).click();
    }

    public void openPropertiesConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Class and Object properties constructor')]")
        )).click();
    }

    public void openEnumConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Enum constructor')]")
        )).click();
    }

    public void openRelationshipsConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Relationships constructor')]")
        )).click();
    }

    public void openActionNodeConstructor() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'Action Node Constructor')]")
        )).click();
    }
}
