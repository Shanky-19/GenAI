package com.genai.AIHarness.HarnessDemo;

import com.genai.AIHarness.HarnessDemo.models.TaskState;
import org.springframework.web.bind.annotation.*;

@RestController
public class HarnessController {
    private final HarnessService harnessService;

    public HarnessController(HarnessService harnessService) {
        this.harnessService = harnessService;
    }

    @PostMapping("/run")
    public TaskState run(@RequestParam String version,
                         @RequestParam(defaultValue = "normal") String mode) {
        return harnessService.run(version, mode);
    }

    @GetMapping("/task/{id}")
    public TaskState getTask(@PathVariable String id) {
        return harnessService.getTask(id);
    }


}
