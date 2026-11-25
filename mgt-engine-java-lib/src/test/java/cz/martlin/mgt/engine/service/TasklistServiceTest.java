package cz.martlin.mgt.engine.service;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.testing.SampleData;
import cz.martlin.mgt.engine.testing.SampleFiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link TasklistService}.
 */
class TasklistServiceTest {

    private final TasklistService service = new TasklistService();

    @Test
    void testLoad() {
        File file = SampleFiles.makeTemporary("hello.md");
        Tasklist actual = service.load(file);

        assertEquals(SampleData.hello(), actual);
    }

    @Test
    void testSave(@TempDir Path tempDir) throws IOException {
        File file = tempDir.resolve("hello-out.md").toFile();

        service.save(SampleData.hello(), file);

        String actualContent = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        String expectedContent = SampleFiles.read("hello.md");
        assertEquals(expectedContent, actualContent);
    }

    @Test
    void testLoadSaveLoad(@TempDir Path tempDir) {
        File original = SampleFiles.makeTemporary("hello.md");
        File copy = tempDir.resolve("hello-copy.md").toFile();

        Tasklist loaded = service.load(original);
        service.save(loaded, copy);
        Tasklist reloaded = service.load(copy);

        assertEquals(loaded, reloaded);
    }

    @Test
    void testSaveLoadSave(@TempDir Path tempDir) throws IOException {
        Tasklist tasklist = SampleData.hello();
        File first = tempDir.resolve("hello-first.md").toFile();
        File second = tempDir.resolve("hello-second.md").toFile();

        service.save(tasklist, first);
        Tasklist loaded = service.load(first);
        service.save(loaded, second);

        String firstContent = Files.readString(first.toPath(), StandardCharsets.UTF_8);
        String secondContent = Files.readString(second.toPath(), StandardCharsets.UTF_8);
        assertEquals(firstContent, secondContent);
    }
}
