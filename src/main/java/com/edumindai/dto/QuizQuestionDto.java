package com.edumindai.dto;

import com.edumindai.model.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionDto {
    private String question;
    private List<String> options;
    private String correctAnswer;
    private Difficulty difficulty;


}

