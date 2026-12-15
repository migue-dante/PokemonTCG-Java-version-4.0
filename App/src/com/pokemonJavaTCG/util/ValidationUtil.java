package com.pokemonJavaTCG.util;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

    // ; separa campos en archivos
    public static boolean hasForbiddenChar(String name) {
        return name != null && name.contains(";");
    }

    public static boolean isPlayerNameEntered(String name, String placeholder) {
        return hasText(name) && !name.trim().isEmpty() && !name.trim().equals(placeholder);
    }
}
