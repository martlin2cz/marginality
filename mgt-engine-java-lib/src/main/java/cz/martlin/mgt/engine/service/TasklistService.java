package cz.martlin.mgt.engine.service;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.manipulator.MarkdownFileManipulator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Service for manipulation with the tasklists.
 */
public class TasklistService {

    private final MarkdownFileManipulator manipulator = new MarkdownFileManipulator();

    /**
     * Loads a tasklist.
     *
     * @param file the file to load the tasklist from
     * @return the loaded tasklist
     */
    public Tasklist load(File file) {
        try {
            String content = Files.readString(file.toPath());
            return manipulator.parse(content);
        } catch (IOException e) {
            throw new RuntimeException("Error occurred while loading tasklist from file: " + file, e);
        }
    }

    /**
     * Saves a tasklist.
     *
     * @param tasklist the tasklist to save
     * @param file     the file to save the tasklist to
     */
    public void save(Tasklist tasklist, File file) {
        try {
            String content = manipulator.generate(tasklist);
            Files.writeString(file.toPath(), content);
        } catch (IOException e) {
            throw new RuntimeException("Error occurred while saving tasklist to file: " + file, e);
        }
    }
}
