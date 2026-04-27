package tests;

import org.junit.jupiter.api.Test;
import pages.*;
import java.nio.file.Path;
import utils.*;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ExportEnumTest extends BaseTest{
    @Test
    void shouldExportEnumCSV() throws Exception {

        MainMenuPage menu = new MainMenuPage(driver, wait);
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);

        // ---------- 1. Создаем enum ----------
        menu.openDictionaryConstructor();
        menu.openEnumConstructor();

        EnumConstructorDialog dlg = new EnumConstructorDialog(driver, wait);

        dlg.addEnum();
        dlg.setName("Status");
        dlg.addValue("ACTIVE");
        dlg.addValue("INACTIVE");
        dlg.addValue("PENDING");

        dlg.create();

        // ---------- 2. Export ----------
        exportMenu.openExportEnum();
        Path file = FileDownloadUtil.waitForDownload(downloadDir.toString(), "enums.csv", 10);

        String content = Files.readString(file);

        ScreenshotUtil.take(driver, "export-enum");

        assertTrue(content.contains("comparisonResult|greater;less;equal;undetermined|FALSE|"));
        assertTrue(content.contains("Status|ACTIVE;INACTIVE;PENDING|FALSE|"));
    }
}
