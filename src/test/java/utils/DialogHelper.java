package utils;

import org.openqa.selenium.*;
public class DialogHelper {
    public static void close(WebDriver driver) {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
    }
}
