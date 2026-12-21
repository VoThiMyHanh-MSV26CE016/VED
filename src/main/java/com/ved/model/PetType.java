package com.ved.model;

/**
 * The 12 animals of the Vietnamese zodiac (12 con giap) that the user can choose as a pet.
 * In Vietnam the 4th animal (Mao) is the cat, not the rabbit.
 * The code saved in the database is the name in lower case (at most 10 letters).
 */
public enum PetType {
    RAT("Rat"),
    OX("Ox"),
    TIGER("Tiger"),
    CAT("Cat"),
    DRAGON("Dragon"),
    SNAKE("Snake"),
    HORSE("Horse"),
    GOAT("Goat"),
    MONKEY("Monkey"),
    ROOSTER("Rooster"),
    DOG("Dog"),
    PIG("Pig");

    private final String label;

    PetType(String label) {
        this.label = label;
    }

    /** The value saved in the database, e.g. "cat". */
    public String getCode() {
        return name().toLowerCase();
    }

    /** Turns "dog" from the database back into DOG. Unknown text gives CAT. */
    public static PetType fromCode(String code) {
        for (PetType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return CAT;
    }

    /** Shown in the combo box. */
    @Override
    public String toString() {
        return label;
    }
}
