package com.gerrithoskins.capacitor.clarity;

import com.microsoft.clarity.models.LogLevel;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/** Validates raw bridge arguments with the same rules as src/validation.ts. */
final class ClarityArgs {

    private ClarityArgs() {}

    static String text(Object value, String name, int max) {
        if (!(value instanceof String) || ((String) value).trim().isEmpty() || ((String) value).length() > max) {
            throw new IllegalArgumentException(name + " must be a nonblank string of 1–" + max + " UTF-16 code units.");
        }
        return (String) value;
    }

    static String text(Object value, String name) {
        return text(value, name, 255);
    }

    static String projectId(Object value) {
        String projectId = text(value, "projectId");
        if (!projectId.matches("[a-zA-Z0-9]+")) throw new IllegalArgumentException("projectId must be alphanumeric.");
        return projectId;
    }

    // Absent means none; an explicit null is rejected like any other non-string.
    static LogLevel logLevel(Object value) {
        String level = value == null ? "none" : text(value, "logLevel");
        if (!level.matches("verbose|debug|info|warning|error|none")) throw new IllegalArgumentException("Invalid logLevel.");
        return LogLevel.valueOf(level.substring(0, 1).toUpperCase(Locale.ROOT) + level.substring(1));
    }

    // fallback applies only when the option is absent, never to an explicit null.
    static boolean bool(Object value, String name, Boolean fallback) {
        if (value == null && fallback != null) return fallback;
        if (!(value instanceof Boolean)) throw new IllegalArgumentException(name + " must be a boolean.");
        return (Boolean) value;
    }

    static String[] tagValues(Object value) {
        if (!(value instanceof JSONArray)) return new String[] { text(value, "value") };
        JSONArray array = (JSONArray) value;
        if (array.length() == 0) throw new IllegalArgumentException("value must contain at least one string.");
        String[] values = new String[array.length()];
        for (int index = 0; index < array.length(); index++) values[index] = text(array.opt(index), "value");
        return values;
    }

    // An explicit null resets the screen name; an absent name is invalid.
    static String screenName(Object value) {
        return value == JSONObject.NULL ? null : text(value, "name");
    }
}
