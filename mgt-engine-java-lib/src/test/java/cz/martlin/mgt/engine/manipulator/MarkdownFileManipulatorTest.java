package cz.martlin.mgt.engine.manipulator;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.testing.SampleData;
import cz.martlin.mgt.engine.testing.SampleFiles;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link MarkdownFileManipulator}.
 */
class MarkdownFileManipulatorTest {

    private final MarkdownFileManipulator manipulator = new MarkdownFileManipulator();

    @Test
    void parse() {
        String inputContents = SampleFiles.read("hello.md");

        Tasklist actualTasklist = manipulator.parse(inputContents);
        Tasklist expectedTasklist = SampleData.hello();

        assertEquals(expectedTasklist, actualTasklist);
    }

    @Test
    void generate() {
        Tasklist inputTasklist = SampleData.hello();

        String expectedContents = manipulator.generate(inputTasklist);
        String actualContents = SampleFiles.read("hello.md");
        assertEquals(actualContents, expectedContents);
    }
}