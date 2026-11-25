package cz.martlin.mgt.engine.manipulator;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.markdown.MarkdownRenderer;

import java.util.List;

/**
 * Provides functionality to parse and generate Markdown files representing tasklists.
 */
public class MarkdownFileManipulator {

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Parses the given Markdown content and returns a {@link Tasklist} instance.
     *
     * @param content the Markdown content to parse
     * @return a {@link Tasklist} instance representing the parsed content
     */
    public Tasklist parse(String content) {
        var document = parseMarkdownContent(content);

        return readMarkdownDocument(document);
    }

    private static Node parseMarkdownContent(String content) {
        var parser = Parser.builder().build();
        var document = parser.parse(content);
        return document;
    }

    private static Tasklist readMarkdownDocument(Node document) {
        TaskListBuilder taskListBuilder = new TaskListBuilder();

        for (Node node = document.getFirstChild(); node != null; node = node.getNext()) {
            if (node instanceof Heading heading) {
                readHeaderNode(heading, taskListBuilder);

            } else if (node instanceof Paragraph paragraph) {
                readParagraphNode(paragraph, taskListBuilder);
            } else if (node instanceof BulletList bulletList) {
                readListNode(bulletList, taskListBuilder);
            } else {
                throw new IllegalArgumentException("Unsupported node type: " + node.getClass().getSimpleName());
            }
        }

        return taskListBuilder.build();
    }

    private static void readHeaderNode(Heading heading, TaskListBuilder taskListBuilder) {
        int level = heading.getLevel();
        if (level == 1) {
            String headingText = extractText(heading);
            taskListBuilder.setHeading(headingText);
        }
    }
    private static void readParagraphNode(Paragraph paragraph, TaskListBuilder taskListBuilder) {
        String paragraphText = extractText(paragraph);
        taskListBuilder.addDescription(paragraphText);
    }

    private static void readListNode(BulletList bulletList, TaskListBuilder taskListBuilder) {
        for (Node listItemNode = bulletList.getFirstChild(); listItemNode != null; listItemNode = listItemNode.getNext()) {
            if (listItemNode instanceof ListItem listItem) {
                readListItemNode(taskListBuilder, listItem);
            }
        }
    }

    private static void readListItemNode(TaskListBuilder taskListBuilder, ListItem listItem) {
        String listItemText = extractText(listItem);
        taskListBuilder.addListItem(listItemText);
    }

    private static String extractText(Node listItem) {
        StringBuilder textContent = new StringBuilder();
        for (Node child = listItem.getFirstChild(); child != null; child = child.getNext()) {
            if (child instanceof Text text) {
                textContent.append(text.getLiteral());
            } else if (child instanceof SoftLineBreak) {
                textContent.append("\n");
            } else if (child instanceof HardLineBreak) {
                textContent.append("\n");
            } else if (child instanceof Paragraph paragraph) {
                textContent.append(extractText(paragraph));
            } else if (child instanceof Emphasis emphasis) {
                textContent.append(extractText(emphasis));
            } else if (child instanceof StrongEmphasis strongEmphasis) {
                textContent.append(extractText(strongEmphasis));
            } else if (child instanceof Link link) {
                textContent.append(extractText(link));
            } else if (child instanceof Image image) {
                textContent.append(extractText(image));
            }
        }
        return textContent.toString();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Generates a Markdown representation of the given {@link Tasklist}.
     *
     * @param tasklist the {@link Tasklist} to generate Markdown for
     * @return a Markdown representation of the {@link Tasklist}
     */
    public String generate(Tasklist tasklist) {
        var document = generateMarkdownDocument(tasklist);

        return generateMarkdownContent(document);
    }

    private static Document generateMarkdownDocument(Tasklist tasklist) {
        var document = new Document();

        generateHeading(tasklist.getName(), document);
        generateDescription(tasklist.getDescription(), document);
        generateTasks(tasklist.getTasks(), document);
;
        return document;
    }

    private static void generateHeading(String name, Document document) {
        var heading = new Heading();
        heading.setLevel(1);

        Text text = new Text(name);
        heading.appendChild(text);

        document.appendChild(heading);
    }

    private static void generateDescription(String description, Document document) {
        var paragraph = new Paragraph();

        Text text = new Text(description);
        paragraph.appendChild(text);

        document.appendChild(paragraph);
    }

    private static void generateTasks(List<String> tasks, Document document) {
        var bulletList = new BulletList();
        bulletList.setTight(true);

        for (String task : tasks) {
            generateTask(task, bulletList);
        }

        document.appendChild(bulletList);
    }

    private static void generateTask(String task, BulletList bulletList) {
        var listItem = new ListItem();

        var paragraph = new Paragraph();
        Text text = new Text(task);
        paragraph.appendChild(text);
        listItem.appendChild(paragraph);

        bulletList.appendChild(listItem);
    }

    private static String generateMarkdownContent(Document document) {
        var renderer = MarkdownRenderer.builder().build();
        return renderer.render(document);
    }

}
