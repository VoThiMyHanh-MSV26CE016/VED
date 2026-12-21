package com.ved.util;

import java.io.IOException;

/**
 * Reads an English word aloud with the voice that is built into Windows.
 *
 * Java has no text-to-speech of its own, so this class starts a small Windows PowerShell
 * command (System.Speech) with ProcessBuilder. It works offline and needs no extra library.
 * The word is passed in an environment variable, not inside the command text,
 * so a word with a quote such as "o'clock" can never break the command.
 */
public class SpeechUtil {

    private static final String SCRIPT =
            "Add-Type -AssemblyName System.Speech; "
          + "$voice = New-Object System.Speech.Synthesis.SpeechSynthesizer; "
          + "try { $voice.SelectVoiceByHints('NotSet', 'NotSet', 0, "
          + "[System.Globalization.CultureInfo]'en-US') } catch { }; "
          + "$voice.Rate = -1; "
          + "$voice.Speak($env:VED_WORD)";

    private static Process current; // the voice that is speaking now, or null

    // Only static methods are used, so no objects are needed
    private SpeechUtil() {
    }

    /** True on Windows, the only system where the built-in voice is available. */
    public static boolean isSupported() {
        String os = System.getProperty("os.name", "");
        return os.toLowerCase().startsWith("windows");
    }

    /**
     * Starts reading the word aloud and returns at once (the sound plays in the background,
     * so the window does not freeze).
     *
     * @throws IOException if PowerShell cannot be started
     */
    public static void speak(String word) throws IOException {
        if (word == null || word.trim().isEmpty()) {
            return;
        }
        if (!isSupported()) {
            throw new IOException("Pronunciation is only available on Windows.");
        }
        ProcessBuilder builder = new ProcessBuilder(
                "powershell", "-NoProfile", "-NonInteractive", "-Command", SCRIPT);
        builder.environment().put("VED_WORD", word.trim());
        builder.redirectErrorStream(true);
        builder.redirectOutput(ProcessBuilder.Redirect.DISCARD); // we do not need its output
        // Pressing Listen again stops the old voice, so two voices never talk at the same time
        if (current != null && current.isAlive()) {
            current.destroy();
        }
        current = builder.start();
    }
}
