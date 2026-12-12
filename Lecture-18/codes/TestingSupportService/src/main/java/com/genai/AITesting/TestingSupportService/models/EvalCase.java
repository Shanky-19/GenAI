package com.genai.AITesting.TestingSupportService.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvalCase {

    private String id;
    private String question;
    private String expectedAnswer;
    private String expectedBehavior;
    private String expectedTool;
    private String expectedToolArgument;
    private String expectedSource;
}
