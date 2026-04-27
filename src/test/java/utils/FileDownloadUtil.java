package utils;

import java.io.IOException;
import java.nio.file.*;

public class FileDownloadUtil {

    public static Path waitForDownload(String directory, String extension, int timeoutSeconds) throws IOException {
        Path downloadDir = Paths.get(directory);
        Files.createDirectories(downloadDir);

        for (int i = 0; i < timeoutSeconds * 10; i++) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(downloadDir)) {
                for (Path entry : stream) {
                    if (entry.toString().endsWith(extension)) {
                        return entry;
                    }
                }
            }
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }
        throw new IOException("File not downloaded: *" + extension);
    }
}