package tests;

import org.junit.jupiter.api.Test;
import pages.MainMenuPage;
import pages.ExportConstructorsPage;
import pages.ClassConstructorDialog;
import java.nio.file.Path;
import java.nio.file.Files;
import utils.ScreenshotUtil;
import utils.FileDownloadUtil;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExportClassTest extends BaseTest {
    @Test
    void shouldExportClassesToCSV() throws Exception {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);

        // ---------- 1. Создание классов ----------
        menu.openDictionaryConstructor();
        menu.openClassConstructor();

        ClassConstructorDialog classDialog = new ClassConstructorDialog(driver, wait);

        classDialog
                .setClassName(1, "operator")
                .addClass()
                .setClassName(2, "token")
                .setExtend("token")
                .setExpression("7")
                .create();

        // ---------- 2. Выполняем экспорт ----------
        exportMenu.openExportClass();

        Path file = FileDownloadUtil.waitForDownload(downloadDir.toString(), "classes.csv", 10);

        String content = Files.readString(file);

        ScreenshotUtil.take(driver, "export-class");

        // ---------- 4. Проверка ----------
        assertTrue(content.contains("token||"), "Should contain first class");
        assertTrue(content.contains("operator|token|<Integer value=\"7\"/>"), "Should contain second class");
    }
}
