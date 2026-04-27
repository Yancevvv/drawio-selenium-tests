package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ExportConstructorsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ExportConstructorsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    private void open() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(),'Export')]")
        )).click();
    }

    private void click(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(),'" + text + "')]")
        )).click();
    }

    public void openExportClass()        { open(); click("Export class"); }
    public void openExportProperty()     { open(); click("Export property"); }
    public void openExportRelationship() { open(); click("Export relationship"); }
    public void openExportEnum()         { open(); click("Export enum"); }
    public void openExportTree()         { open(); click("Export tree"); }
}