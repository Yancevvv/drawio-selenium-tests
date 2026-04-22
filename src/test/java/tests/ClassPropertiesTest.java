package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.CanvasPage;
import utils.DialogHelper;
import pages.ClassConstructorDialog;
import pages.PropertiesConstructorDialog;
import utils.ScreenshotUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ClassPropertiesTest extends BaseTest {

    @Test
    void shouldAddPropertyToClass() {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        CanvasPage canvas = new CanvasPage(driver);

        DialogHelper.close(driver);

        // Создаём класс
        menu.openDictionaryConstructor();
        menu.openClassConstructor();

        new ClassConstructorDialog(driver, wait)
                .setClassName(1,"Person")
                .create();

        int before = canvas.countElements();

        // Добавляем свойство
        menu.openDictionaryConstructor();
        menu.openPropertiesConstructor();

        new PropertiesConstructorDialog(driver, wait)
                .setName("age")
                .setMinMax("0", "9")
                .create();

        // Небольшая пауза для визуализации
        try{
            Thread.sleep(3000);
        } catch (Exception ignored){
        }

        ScreenshotUtil.take(driver, "property-created");

        assertTrue(canvas.hasNewElements(before));
    }
}
