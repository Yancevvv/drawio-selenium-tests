package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import utils.FileDownloadUtil;
import pages.*;
import its.model.DomainSolvingModel;

import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.time.LocalDateTime;
import java.io.StringWriter;
import java.io.PrintWriter;
public class TreeValidationFailureTest extends BaseTest {

    private TreeCreationTest treeCreationTest;

    @BeforeEach
    void setUpTree() {
        treeCreationTest = new TreeCreationTest();
        treeCreationTest.driver = this.driver;
        treeCreationTest.wait = this.wait;
        treeCreationTest.actions = this.actions;
    }

    @Test
    void shouldFailValidationWithInvalidModel() throws Exception {
        // ========== 1. Создание дерева ==========
        treeCreationTest.createDecisionTree();

        // ========== 2. Экспорт дерева ==========
        ExportConstructorsPage exportMenu = new ExportConstructorsPage(driver, wait);
        exportMenu.openExportTree();

        Path treePath = FileDownloadUtil.waitForDownload(downloadDir.toString(), ".xml", 15);

        // ========== 3. Создание директории для артефактов ==========
        Path failureDir = Paths.get("test-output", "validation-failure", "failure-" + System.currentTimeMillis());
        Files.createDirectories(failureDir);

        // ========== 4. Сохранение XML диаграммы ==========
        Path savedTreePath = failureDir.resolve("invalid_tree.xml");
        Files.copy(treePath, savedTreePath, StandardCopyOption.REPLACE_EXISTING);

        // ========== 5. Выполнение валидации ==========
        try {
            Path validationDir = Files.createTempDirectory("drawio-validation-invalid");
            Path copiedTreePath = validationDir.resolve("tree.xml");
            Files.copy(treePath, copiedTreePath, StandardCopyOption.REPLACE_EXISTING);

            // Загрузка некорректного domain.loqi из ресурсов
            Path domainLoqiPath = validationDir.resolve("domain.loqi");
            try (var is = getClass().getResourceAsStream("/invalid_domain.loqi")) {
                if (is == null) {
                    throw new RuntimeException("invalid_domain.loqi not found in resources");
                }
                Files.copy(is, domainLoqiPath, StandardCopyOption.REPLACE_EXISTING);
            }

            URI validationUri = validationDir.toUri();
            DomainSolvingModel model = new DomainSolvingModel(
                    validationUri.toURL(),
                    DomainSolvingModel.BuildMethod.LOQI
            );

            model.validate();
            Assertions.fail("Validation should have failed, but it succeeded");

        } catch (Exception e) {
            // ========== 6. Сохранение информации об ошибке ==========
            String errorMessage = e.getMessage();

            Path errorLogPath = failureDir.resolve("validation_error.log");
            String errorLog = String.format(
                    "=== Validation Error ===\nTimestamp: %s\nError type: %s\nError message: %s\n",
                    LocalDateTime.now(),
                    e.getClass().getName(),
                    errorMessage
            );
            Files.writeString(errorLogPath, errorLog);

            // Сохранение stack trace
            Path stackTracePath = failureDir.resolve("stacktrace.log");
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            Files.writeString(stackTracePath, sw.toString());

            // Сохранение diagnostic info
            Path diagnosticPath = failureDir.resolve("diagnostic_info.txt");
            String diagnosticInfo = String.format(
                    "Test: TreeValidationFailureTest.shouldFailValidationWithInvalidModel\n" +
                            "Timestamp: %s\nTree file: %s\nError: %s\n",
                    LocalDateTime.now(),
                    savedTreePath.toAbsolutePath(),
                    errorMessage
            );
            Files.writeString(diagnosticPath, diagnosticInfo);

            // ========== 7. Вывод информации в консоль ==========
            System.err.println("\n========== VALIDATION FAILURE DETECTED ==========");
            System.err.println("Error message: " + errorMessage);
            System.err.println("Artifacts saved to: " + failureDir.toAbsolutePath());
            System.err.println("==================================================\n");

            Assertions.fail("Validation failed as expected: " + errorMessage);
        }
    }
}