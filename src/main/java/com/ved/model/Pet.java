package com.ved.model;

import java.time.LocalDate;

/**
 * The pet of a user. It gets experience (EXP) when the user studies
 * and loses happiness on days without studying.
 */
public class Pet {

    public static final int EXP_PER_LEVEL = 100;
    public static final int HAPPINESS_LOST_PER_IDLE_DAY = 15;
    public static final int HAPPINESS_PER_ACTION = 5;
    public static final int MAX_NAME_LENGTH = 20;

    private final int userId;
    private PetType type;
    private String name;
    private int exp;
    private int happiness;     // saved value, 0-100
    private LocalDate lastActive;

    public Pet(int userId, PetType type, String name, int exp, int happiness, LocalDate lastActive) {
        this.userId = userId;
        this.type = type;
        this.name = name;
        this.exp = exp;
        this.happiness = happiness;
        this.lastActive = lastActive;
    }

    public int getUserId() { return userId; }
    public PetType getType() { return type; }
    public void setType(PetType type) { this.type = type; }
    public String getName() { return name; }
    public int getExp() { return exp; }
    public LocalDate getLastActive() { return lastActive; }

    public int getLevel() {
        return exp / EXP_PER_LEVEL + 1;
    }

    /** EXP inside the current level (0-99), for the progress bar. */
    public int getExpInLevel() {
        return exp % EXP_PER_LEVEL;
    }

    /**
     * Happiness today: the saved value minus 15 for each full day without studying.
     * Yesterday does not count, so the pet is not sad in the morning.
     */
    public int getHappiness(LocalDate today) {
        long idleDays = today.toEpochDay() - lastActive.toEpochDay() - 1;
        int lost = (idleDays > 0) ? (int) (idleDays * HAPPINESS_LOST_PER_IDLE_DAY) : 0;
        return Math.max(0, happiness - lost);
    }

    public PetMood getMood(LocalDate today) {
        return PetMood.fromHappiness(getHappiness(today));
    }

    /** The user studied: more EXP, a bit happier, active today. */
    public void addExp(int points, LocalDate today) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative.");
        }
        happiness = Math.min(100, getHappiness(today) + HAPPINESS_PER_ACTION);
        exp += points;
        lastActive = today;
    }

    /** Saved happiness (for the database). */
    public int getSavedHappiness() {
        return happiness;
    }

    public void setName(String name) {
        this.name = name;
    }
}
