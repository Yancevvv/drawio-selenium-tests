package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.CanvasPage;
import utils.DialogHelper;
import pages.EnumConstructorDialog;
import utils.ScreenshotUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class EnumCreationTest extends BaseTest {

    @Test
    void shouldCreateEnumWithValues() {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);

        DialogHelper.close(driver);

        menu.openDictionaryConstructor();
        menu.openEnumConstructor();

        EnumConstructorDialog dialog = new EnumConstructorDialog(driver, wait);

        dialog.addEnum();
        dialog.setName("Status");
        dialog.addValue("ACTIVE");
        dialog.addValue("INACTIVE");
        dialog.addValue("PENDING");

        ScreenshotUtil.take(driver, "enum-form");

        int before = canvas.countElements();
        dialog.create();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(canvas.hasNewElements(before));
    }
}
