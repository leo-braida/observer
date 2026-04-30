package com.observer;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class FileEditor extends Observable {

    private File file;
    private Path path;

    public FileEditor(Path path) {
        this.path = path;
    }

    public FileEditor() {
    }

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public File getFile() {
        return file;
    }

    public File openFile() {
        try {
            if (path != null) {
                file = path.toFile();
            }
            setChanged();
            notifyObservers("File opened");
        } catch (Exception e) {
            setChanged();
            notifyObservers("File opened");
        }
        return file;
    }

    public boolean writeFile(String msg) {
        try {
            if (path != null && file != null) {
                Files.writeString(path, msg, StandardOpenOption.APPEND);
                setChanged();
                notifyObservers("File written");
                return true;
            }
            setChanged();
            notifyObservers("Tried to write file");
            return false;
        } catch (Exception e) {
            setChanged();
            notifyObservers("Tried to write file");
            return false;
        }
    }
}
