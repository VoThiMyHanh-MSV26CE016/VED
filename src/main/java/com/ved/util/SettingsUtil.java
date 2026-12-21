package com.ved.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Saves small settings (the remembered username) in a text file
 * "ved.properties" in the user's home folder.
 */
public class SettingsUtil {

    private static final File FILE = new File(System.getProperty("user.home"), "ved.properties");
    private static final String KEY_USERNAME = "remembered.username";

    private SettingsUtil() {
    }

    /** The remembered username, or "" if there is none. */
    public static String loadRememberedUsername() {
        if (!FILE.exists()) {
            return "";
        }
        Properties props = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream(FILE);
            props.load(in);
            return props.getProperty(KEY_USERNAME, "");
        } catch (IOException e) {
            return ""; // file unreadable: just start with an empty box
        } finally {
            closeQuietly(in);
        }
    }

    /** Remembers a username. Pass "" to forget it. */
    public static void saveRememberedUsername(String username) {
        Properties props = new Properties();
        props.setProperty(KEY_USERNAME, (username == null) ? "" : username);
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(FILE);
            props.store(out, "VED settings");
        } catch (IOException e) {
            // Not important: the app works without this file
            System.err.println("Could not save settings: " + e.getMessage());
        } finally {
            closeQuietly(out);
        }
    }

    private static void closeQuietly(java.io.Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }
}
