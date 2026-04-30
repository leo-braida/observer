package com.observer;

import java.time.Instant;
import java.util.Observable;
import java.util.Observer;

@SuppressWarnings("deprecation")
public class Logger implements Observer {

    private String log;

    public void setLog(String log) {
        this.log = log;
    }

    public String getLog() {
        return log;
    }

    public void appendMessage(String msg) {
        String timestamped = "\n[" + Instant.now() + "] - " + msg + "\n";
        if (this.log != null) this.log += timestamped;
        else this.log = timestamped;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (arg != null) {
            appendMessage(arg.toString() + ": " + ((FileEditor) o).getPath().getFileName());
        }
    }
}
