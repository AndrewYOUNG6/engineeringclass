package com.example.computerscience.service;

public interface AIService {
    /**
     * Analyze a question using AI.
     *
     * @param questionContent The content of the question.
     * @param options         The selected options (if any).
     * @param userAnswer      The user's answer.
     * @param correctAnswer   The correct answer.
     * @return The analysis result.
     */
    String analyzeQuestion(String questionContent, String options, String userAnswer, String correctAnswer);
}
