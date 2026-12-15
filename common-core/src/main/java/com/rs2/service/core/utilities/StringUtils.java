package com.rs2.service.core.utilities;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class StringUtils {

    private StringUtils() {}

    public static String toLowerCase(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    public static String toUpperCase(String string) {
        return string.toUpperCase(Locale.ROOT);
    }

    public static String capitalize(String string) {
        return perform(string, Character::toUpperCase);
    }

    public static String deCapitalize(String string) {
        return perform(string, Character::toLowerCase);
    }

    public static boolean isNullOrEmpty(String string) {
        return Objects.isNull(string) || string.isEmpty();
    }

    public static boolean isNullOrBlank(String string) {
        return Objects.isNull(string) || string.isBlank();
    }

    public static boolean isNotEmpty(String string) {
        return !string.isEmpty();
    }

    public static boolean isNotBlank(String string) {
        return !string.isBlank();
    }

    private static String perform(String string, Function<Character, Character> function) {
        if (isNullOrEmpty(string)) {
            return string;
        }

        var fChar = string.charAt(0);
        var rString = string.substring(1);
        return String.format("%c%s", function.apply(fChar), rString);
    }
}
