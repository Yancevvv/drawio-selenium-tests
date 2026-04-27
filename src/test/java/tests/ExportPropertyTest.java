package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.ExportConstructorsPage;
import pages.ClassConstructorDialog;
import pages.PropertiesConstructorDialog;
import java.nio.file.Path;
import utils.FileDownloadUtil;
import java.nio.file.Files;
import utils.ScreenshotUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ExportPropertyTest extends BaseTest{
    @Test
    void shouldExportPropertyToCSV() throws Exception {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);

        // ---------- 1. Создаем класс ----------
        menu.openDictionaryConstructor();
        menu.openClassConstructor();
        new ClassConstructorDialog(driver, wait)
                .setClassName(1, "token")
                .create();

        // ---------- 2. Добавляем property ----------
        menu.openDictionaryConstructor();
        menu.openPropertiesConstructor();
        new PropertiesConstructorDialog(driver, wait)
                .setName("value")
                .setMinMax("0", "9")
                .create();

        // ---------- 3. Экспорт ----------
        exportMenu.openExportProperty();

        Path file = FileDownloadUtil.waitForDownload(downloadDir.toString(), "properties.csv", 10);
        String content = Files.readString(file);

        ScreenshotUtil.take(driver, "export-property");

        assertTrue(content.contains("value|INTEGER||FALSE|token|0-9"));
    }
}
