package com.observer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation")
class LoggerTest {

    private Logger logger;
    private FileEditor fileEditor;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        logger = new Logger();
        fileEditor = new FileEditor(tempDir.resolve("test.txt"));
    }

    @Test
    void testSetAndGetLog() {
        logger.setLog("Initial log");
        assertEquals("Initial log", logger.getLog());
    }

    @Test
    void testAppendMessageAddsTimestamp() {
        logger.appendMessage("Test message");
        String log = logger.getLog();
        assertNotNull(log);
        assertTrue(log.trim().matches("\\[.*\\] - Test message"));
    }

    @Test
    void testAppendMessageMultipleLines() {
        logger.appendMessage("First message");
        logger.appendMessage("Second message");
        String log = logger.getLog();
        assertNotNull(log);
        assertTrue(log.contains("[") && log.contains("] - First message\n"));
        assertTrue(log.contains("[") && log.contains("] - Second message\n"));
    }

    @Test
    void testUpdateOnOpenFileNotification() {
        logger = new Logger();
        fileEditor.addObserver(logger);
        fileEditor.openFile();
        String log = logger.getLog();
        assertNotNull(log);
        assertTrue(log.trim().matches("\\[.*\\] - File opened.*"));
    }

    @Test
    void testUpdateOnWriteFileNotification() {
        logger = new Logger();
        fileEditor.addObserver(logger);
        fileEditor.openFile();
        fileEditor.writeFile("Hello world");
        String log = logger.getLog();
        assertNotNull(log);
        assertTrue(log.matches("(?s).*\\[.*\\] - .*writ.*\\n.*"));
    }

    @Test
    void testUpdateWithNullArg() {
        logger.update(fileEditor, null);
        assertNull(logger.getLog());
    }
}
