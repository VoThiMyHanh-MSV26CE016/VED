package com.ved.model;

import com.ved.exception.WordValidationException;

public class Word {

    public static final String LANG_EN = "en";
    public static final String LANG_VI = "vi";

    public static final int MAX_WORD_LENGTH = 100;
    public static final int MAX_PRONUNCIATION_LENGTH = 100;
    public static final int MAX_WORD_TYPE_LENGTH = 50;

    private static final String EN_WORD_PATTERN = "[a-z][a-z '.-]*";
    private static final String VI_WORD_PATTERN = "\\p{L}[\\p{L}\\p{M} '.-]*";

    private int id;
    private String word;
    private String pronunciation;
    private String wordType;
    private String meaning;
    private String example;
    private String lang;

    public Word() {
        this("", "", "", "", "", LANG_EN);
    }

    public Word(String word, String pronunciation, String wordType,
                String meaning, String example, String lang) {
        setWord(word);
        setPronunciation(pronunciation);
        setWordType(wordType);
        setMeaning(meaning);
        setExample(example);
        setLang(lang);
    }

    public Word(int id, String word, String pronunciation, String wordType,
                String meaning, String example, String lang) {
        this(word, pronunciation, wordType, meaning, example, lang);
        this.id = id;
    }

    public void validate() throws WordValidationException {
        if (!LANG_EN.equals(lang) && !LANG_VI.equals(lang)) {
            throw new WordValidationException("Language must be \"en\" or \"vi\".");
        }
        if (word.isEmpty()) {
            throw new WordValidationException("Word is required.");
        }
        if (word.length() > MAX_WORD_LENGTH) {
            throw new WordValidationException(
                "Word must be at most " + MAX_WORD_LENGTH + " characters.");
        }
        String pattern = isEnglish() ? EN_WORD_PATTERN : VI_WORD_PATTERN;
        if (!word.matches(pattern)) {
            throw new WordValidationException(
                "Word may only contain letters, spaces, apostrophes, dots and hyphens.");
        }
        if (meaning.isEmpty()) {
            throw new WordValidationException("Meaning is required.");
        }
        if (pronunciation.length() > MAX_PRONUNCIATION_LENGTH) {
            throw new WordValidationException(
                "Pronunciation must be at most " + MAX_PRONUNCIATION_LENGTH + " characters.");
        }
        if (wordType.length() > MAX_WORD_TYPE_LENGTH) {
            throw new WordValidationException(
                "Word type must be at most " + MAX_WORD_TYPE_LENGTH + " characters.");
        }
    }

    public boolean isEnglish() {
        return LANG_EN.equals(lang);
    }

    private static String clean(String value) {
        return (value == null) ? "" : value.trim();
    }

    public int getId() { return id; }
    public String getWord() { return word; }
    public String getPronunciation() { return pronunciation; }
    public String getWordType() { return wordType; }
    public String getMeaning() { return meaning; }
    public String getExample() { return example; }
    public String getLang() { return lang; }

    public void setId(int id) { this.id = id; }
    public void setWord(String word) {
        this.word = clean(word).replaceAll("\\s+", " ").toLowerCase();
    }
    public void setPronunciation(String pronunciation) { this.pronunciation = clean(pronunciation); }
    public void setWordType(String wordType) { this.wordType = clean(wordType).toLowerCase(); }
    public void setMeaning(String meaning) { this.meaning = clean(meaning); }
    public void setExample(String example) { this.example = clean(example); }
    public void setLang(String lang) { this.lang = clean(lang).toLowerCase(); }

    /** The first short meaning, e.g. "sách" for "book". Used in lists and quizzes. */
    public String getShortMeaning() {
        for (String line : meaning.split("\n")) {
            String text = line.trim();
            if (text.startsWith("- ")) {
                text = text.substring(2).trim();
            }
            // Skip empty lines, headers like "[danh từ]" and idioms like "• to be ..."
            if (!text.isEmpty() && !text.startsWith("[") && !text.startsWith("\u2022")) {
                return (text.length() > 60) ? text.substring(0, 57) + "..." : text;
            }
        }
        return meaning;
    }

    @Override
    public String toString() {
        return word;
    }
}
