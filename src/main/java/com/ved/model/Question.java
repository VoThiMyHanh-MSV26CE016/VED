package com.ved.model;

/**
 * One question about a word. Flashcards and Quiz use different kinds of questions,
 * so this class is abstract: it says WHAT every question has, the subclasses say HOW
 * (Ch.8: abstract class, inheritance, polymorphism).
 */
public abstract class Question {

    protected final Word word;

    protected Question(Word word) {
        this.word = word;
    }

    public Word getWord() {
        return word;
    }

    /** The text shown to the user, e.g. "book" or "What does "book" mean?". */
    public abstract String getPrompt();

    /** The correct answer, shown after the user answers. */
    public abstract String getCorrectAnswer();

    /** True if the user's answer is right. */
    public abstract boolean checkAnswer(String answer);

    /** Experience points for a right answer (used later by the pet). */
    public abstract int getPoints();
}
