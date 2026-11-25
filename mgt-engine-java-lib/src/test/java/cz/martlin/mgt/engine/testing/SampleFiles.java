package cz.martlin.mgt.engine.testing;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Provides access to sample files for testing.
 */
public class SampleFiles {

    /**
     * Reads the content of a sample file from the resources.
     *
     * @param name the name of the sample file
     * @return the content of the sample file as a string
     */
    public static String read(String name) {
        try (InputStream stream = SampleFiles.class.getResourceAsStream("/samples/" + name)) {
            if (stream == null) {
                throw new IllegalArgumentException("Sample file not found: " + name);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static File makeTemporary(String name) {
        try {
            var tempFile = File.createTempFile("sample_", "_" + name);
            tempFile.deleteOnExit();
            String content = read(name);
            Files.writeString(tempFile.toPath(), content, StandardCharsets.UTF_8);
            return tempFile;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
