package ru.schoolchallenge;

public record Question(String text, String[] options, int correctIndex, int difficulty) {
    public Question {
        if (options.length != 4) {
            throw new IllegalArgumentException("A question must have 4 options");
        }
        if (correctIndex < 0 || correctIndex > 3) {
            throw new IllegalArgumentException("Invalid answer index");
        }
        if (difficulty < 1 || difficulty > 3) {
            throw new IllegalArgumentException("Difficulty must be 1, 2 or 3");
        }
    }

    // Compatibility constructor: old questions are treated as easy.
    public Question(String text, String[] options, int correctIndex) {
        this(text, options, correctIndex, 1);
    }
}
