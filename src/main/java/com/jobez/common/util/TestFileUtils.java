package com.jobez.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class TestFileUtils {

    private static final String TEST_FILES_CLASSPATH = "files/";

    private TestFileUtils() {
    }

    public static Path resolve(String fileNameOrPath) {
        Path directPath = Path.of(fileNameOrPath);
        if (Files.exists(directPath)) {
            return directPath.toAbsolutePath();
        }

        String resourceName = fileNameOrPath.startsWith(TEST_FILES_CLASSPATH)
                ? fileNameOrPath
                : TEST_FILES_CLASSPATH + fileNameOrPath;

        URL resource = TestFileUtils.class.getClassLoader().getResource(resourceName);
        if (resource == null) {
            throw new IllegalArgumentException("Test file not found: " + fileNameOrPath);
        }

        try {
            if ("file".equals(resource.getProtocol())) {
                return Path.of(resource.toURI()).toAbsolutePath();
            }
            Path tempFile = Files.createTempFile("jobez-upload-", "-" + Path.of(fileNameOrPath).getFileName());
            tempFile.toFile().deleteOnExit();
            try (InputStream inputStream = resource.openStream()) {
                Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return tempFile.toAbsolutePath();
        } catch (IOException | URISyntaxException exception) {
            throw new IllegalStateException("Failed to resolve test file: " + fileNameOrPath, exception);
        }
    }
}
