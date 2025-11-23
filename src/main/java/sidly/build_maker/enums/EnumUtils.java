package sidly.build_maker.enums;

import sidly.build_maker.ApiUtils;

public class EnumUtils {
    public static <E extends Enum<E>> E safeValueOf(Class<E> enumClass, String value) {
        if (value == null) return null;

        String normalized = enumify(value);

        try { return Enum.valueOf(enumClass, normalized);
        } catch (IllegalArgumentException e) {
            String string = "Unknown enum value for " + enumClass.getSimpleName() + ": " + normalized + " " + value;
            ApiUtils.unknownEnumValues.add(string);
            try {
                return Enum.valueOf(enumClass, "UNKNOWN");
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
    }

    public static String enumify(String s) {
        return s
                .trim()
                .replaceAll("[^\\x00-\\x7F]", "")  // remove non-ASCII
                .replaceAll(" - ", "_")
                .replaceAll(" ", "_")
                .replaceAll("-", "_")
                .replaceAll("1st", "First")
                .replaceAll("2nd", "Second")
                .replaceAll("3rd", "Third")
                .replaceAll("4th", "Fourth")
                .replaceAll("([a-z])([A-Z])", "$1_$2") // camelCase -> SNAKE_CASE
                .replaceAll("\\?{10}", "TEN_QUESTION_MARKS")   // exactly 10
                .replaceAll("\\?{3}", "TRIPLE_QUESTION_MARK")  // exactly 3
                .replaceAll("[\\^'()]", "")
                .toUpperCase();
    }

}
