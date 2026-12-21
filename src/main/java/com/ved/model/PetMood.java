package com.ved.model;

/**
 * The mood of the pet. An enum is a class with a fixed list of objects:
 * a mood can only be one of these four, never something else.
 */
public enum PetMood {
    HAPPY("Happy", "Your pet loves learning with you!"),
    OK("Okay", "Study a little today to cheer it up."),
    SAD("Sad", "Your pet misses you. Learn some words!"),
    SLEEPY("Sleeping", "Your pet fell asleep. Study to wake it up!");

    private final String label;
    private final String message;

    PetMood(String label, String message) {
        this.label = label;
        this.message = message;
    }

    public String getLabel() {
        return label;
    }

    public String getMessage() {
        return message;
    }

    /** Chooses the mood from the happiness (0-100). */
    public static PetMood fromHappiness(int happiness) {
        if (happiness >= 70) {
            return HAPPY;
        } else if (happiness >= 40) {
            return OK;
        } else if (happiness >= 15) {
            return SAD;
        }
        return SLEEPY;
    }
}
