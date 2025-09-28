package sidly.build_maker;

public class FormatUtils {
    public static String formatMillisAsHms(long millis) {
        long seconds = millis / 1000;

        long years = seconds / (365 * 24 * 3600);
        seconds %= 365 * 24 * 3600;

        long months = seconds / (30 * 24 * 3600);
        seconds %= 30 * 24 * 3600;

        long weeks = seconds / (7 * 24 * 3600);
        seconds %= 7 * 24 * 3600;

        long days = seconds / (24 * 3600);
        seconds %= 24 * 3600;

        long hours = seconds / 3600;
        seconds %= 3600;

        long minutes = seconds / 60;
        long secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (years > 0) sb.append(years).append("y ");
        if (months > 0) sb.append(months).append("mo ");
        if (weeks > 0) sb.append(weeks).append("w ");
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        sb.append(secs).append("s");

        return sb.toString().trim();
    }

    public static String removeNonAscii(String input) {
        if (input == null) return null;
        // Keep only ASCII characters (0x00 to 0x7F)
        return input.replaceAll("[^\\x00-\\x7F]", "");
    }

    public static double ignoreFloatingPointErrors(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value == 0.0) return value;

        // Define a tiny epsilon for floating-point noise
        double epsilon = 1e-14;

        // Round to nearest epsilon multiple
        return Math.round(value / epsilon) * epsilon;
    }


}
