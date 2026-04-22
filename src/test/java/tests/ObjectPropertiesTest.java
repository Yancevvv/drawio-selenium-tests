package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.CanvasPage;
import utils.DialogHelper;
import pages.ClassConstructorDialog;
import pages.ActionNodeDialog;
import pages.PropertiesConstructorDialog;
import utils.ScreenshotUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ObjectPropertiesTest extends BaseTest {

    @Test
    void shouldCreateActionNodeAndAddPropertyToObject() {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);

        DialogHelper.close(driver);

        // Создаём класс
        menu.openDictionaryConstructor();
        menu.openClassConstructor();
        new ClassConstructorDialog(driver, wait)
                .setClassName(1,"Person")
                .create();

        // Создаём Action Node
        menu.openNodeConstructor();
        menu.openActionNodeConstructor();

        new ActionNodeDialog(driver, wait)
                .setText("John")
                .setVariable("myPerson")
                .create();

        int before = canvas.countElements();

        // Добавляем свойство объекту
        menu.openDictionaryConstructor();
        menu.openPropertiesConstructor();

        new PropertiesConstructorDialog(driver, wait)
                .setName("age")
                .setMinMax("0", "9")
                .create();

        ScreenshotUtil.take(driver, "object-prop-created");

        assertTrue(canvas.hasNewElements(before));
    }
}
