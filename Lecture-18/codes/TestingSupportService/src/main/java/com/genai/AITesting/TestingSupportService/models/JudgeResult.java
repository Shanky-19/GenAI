package com.genai.AITesting.TestingSupportService.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JudgeResult {

    private int relevance;
    private int correctness;
    private int faithfulness;
    private int helpfulness;
    private int hallucinationFree;
    private String reason;
}
