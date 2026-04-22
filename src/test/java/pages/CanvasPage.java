package pages;

import org.openqa.selenium.*;
public class CanvasPage {

    private final WebDriver driver;

    public CanvasPage(WebDriver driver) {
        this.driver = driver;
    }

    public int countElements() {
        return driver.findElements(
                By.xpath("//*[name()='svg']//*[name()='g' and @transform]")
        ).size();
    }

    public boolean hasNewElements(int before) {
        return countElements() > before;
    }
}
