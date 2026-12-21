package com.ved.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A quiz question with 4 answers: the meaning of the word and 3 wrong meanings.
 */
public class MultipleChoiceQuestion extends Question {

    private final List<String> options; // 4 answers in random order

    /** wrongAnswers: meanings of other words (at least 3). */
    public MultipleChoiceQuestion(Word word, List<String> wrongAnswers) {
        super(word);
        options = new ArrayList<>();
        options.add(word.getShortMeaning());
        for (String wrong : wrongAnswers) {
            // no duplicates, so there is only one right answer
            if (options.size() < 4 && !options.contains(wrong)) {
                options.add(wrong);
            }
        }
        Collections.shuffle(options); // the right answer is not always first
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public String getPrompt() {
        return "What does \"" + word.getWord() + "\" mean?";
    }

    @Override
    public String getCorrectAnswer() {
        return word.getShortMeaning();
    }

    @Override
    public boolean checkAnswer(String answer) {
        return getCorrectAnswer().equals(answer);
    }

    @Override
    public int getPoints() {
        return 10;
    }
}
