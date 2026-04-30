package com.observer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Observer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("deprecation")
class FileEditorTest {

    @TempDir
    Path tempDir;

    private FileEditor fileEditor;
    private Path testPath;

    @BeforeEach
    void setUp() {
        testPath = tempDir.resolve("test.txt");
        try {
            Files.createFile(testPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        fileEditor = new FileEditor(testPath);
    }

    @Test
    void testNoArgConstructorExists() {
        FileEditor editor = new FileEditor();
        assertNotNull(editor);
        assertNull(editor.getPath());
    }

    @Test
    void testPathInitialization() {
        assertEquals(testPath, fileEditor.getPath());
    }

    @Test
    void testSetPath() {
        Path newPath = tempDir.resolve("new.txt");
        fileEditor.setPath(newPath);
        assertEquals(newPath, fileEditor.getPath());
    }

    @Test
    void testGetFile() {
        fileEditor.openFile();
        assertNotNull(fileEditor.getFile());
        assertEquals(testPath.toFile(), fileEditor.getFile());
    }

    @Test
    void testOpenFile() {
        File result = fileEditor.openFile();
        assertNotNull(result);
        assertEquals(testPath.toFile(), result);
        assertTrue(result.exists());
    }

    @Test
    void testOpenFileNotifiesObservers() {
        Observer mockObserver = mock(Observer.class);
        fileEditor.addObserver(mockObserver);
        fileEditor.openFile();
        verify(mockObserver, times(1)).update(eq(fileEditor), any());
    }

    @Test
    void testWriteFileSuccess() throws Exception {
        fileEditor.openFile();
        String message = "Hello world";
        boolean result = fileEditor.writeFile(message);
        assertTrue(result);
        String content = Files.readString(testPath);
        assertEquals(message, content);
    }

    @Test
    void testWriteFileWithNewline() throws Exception {
        fileEditor.openFile();
        String message = "\nHello world";
        boolean result = fileEditor.writeFile(message);
        assertTrue(result);
        String content = Files.readString(testPath);
        assertEquals(message, content);
    }

    @Test
    void testWriteFileNotifiesObserversOnSuccess() throws Exception {
        Observer mockObserver = mock(Observer.class);
        fileEditor.addObserver(mockObserver);
        fileEditor.openFile();
        String message = "Test message";
        fileEditor.writeFile(message);
        verify(mockObserver, times(2)).update(eq(fileEditor), any());
        String content = Files.readString(testPath);
        assertEquals(message, content);
    }

    @Test
    void testWriteFileNotifiesObserversOnFailure() {
        fileEditor = new FileEditor(Path.of("/nonexistent/invalid/path.txt"));
        Observer mockObserver = mock(Observer.class);
        fileEditor.addObserver(mockObserver);
        fileEditor.openFile();
        fileEditor.writeFile("This should fail");
        verify(mockObserver, times(2)).update(eq(fileEditor), any());
    }

    @Test
    void testOpenFileWithNullPath() {
        FileEditor editor = new FileEditor();
        Observer mockObserver = mock(Observer.class);
        editor.addObserver(mockObserver);
        assertNull(editor.openFile());
        verify(mockObserver, times(1)).update(eq(editor), eq("File opened"));
        assertNull(editor.getFile());
    }

    @Test
    void testWriteFileWithoutOpeningFile() {
        FileEditor editor = new FileEditor(testPath);
        Observer mockObserver = mock(Observer.class);
        editor.addObserver(mockObserver);
        assertFalse(editor.writeFile("No open"));
        verify(mockObserver, times(1)).update(eq(editor), eq("Tried to write file"));
    }
}
