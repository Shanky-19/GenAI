package com.genai.AIHarness.HarnessDemo.models;

import java.util.ArrayList;
import java.util.List;

public class TaskState {

    public String id;
    public String version;
    public String mode;
    public String status = "RUNNING";
    public String tickets = "";
    public String draft = "";
    public String error = "";
    public int attempt = 0;

    // History and task state are separte ideas, even though both live here
    public List<String> history = new ArrayList<>();
    public List<String> steps = new ArrayList<>();

    public TaskState(String id, String version, String mode) {
        this.id = id;
        this.version = version;
        this.mode = mode;
    }

}
