package cz.martlin.mgt.engine.testing;

import cz.martlin.mgt.engine.datamodel.Tasklist;

import java.util.List;

/**
 * Provides sample data for testing.
 */
public class SampleData {
    /**
     * A tasklist corresponding to a "hello.md" file.
     */
    public static Tasklist hello() {
        return new Tasklist(
                "Try the app",
                "The subject of this task is to try out the application and see how it works.",
                List.of(
                        "open the application",
                        "try to use it",
                        "be happy"
                )
        );
    }
}
