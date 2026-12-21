package com.ved.model;

/**
 * A flashcard: the front shows the word, the back shows its meaning.
 * The user answers "known" or "not yet" themself.
 */
public class FlashcardQuestion extends Question {

    public static final String KNOWN = "known";
    public static final String NOT_YET = "not yet";

    public FlashcardQuestion(Word word) {
        super(word);
    }

    @Override
    public String getPrompt() {
        return word.getWord();
    }

    /** The back of the card: pronunciation and the first meaning. */
    @Override
    public String getCorrectAnswer() {
        return word.getShortMeaning();
    }

    @Override
    public boolean checkAnswer(String answer) {
        return KNOWN.equals(answer);
    }

    @Override
    public int getPoints() {
        return 5;
    }
}
