package liam.mmu.data;

import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.function.Function;

/**
 * Shared console formatting helpers for domain models.
 */
public final class FormatHelper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private FormatHelper() {
    }

    public static String formatDateTime(Date date) {
        return DATE_TIME_FORMATTER.format(date.toInstant().atZone(ZoneId.systemDefault()));
    }

    public static String formatDuration(Duration duration) {
        long minutes = duration.toMinutes();
        return minutes + (minutes == 1 ? " min" : " mins");
    }

    public static <T> String formatReference(
            String label,
            int id,
            DbSet<T, Integer> set,
            Function<T, String> displayExtractor) {
        T entity = set.findById(id);
        if (entity == null) {
            return "%s ID: %d".formatted(label, id);
        }
        return "%s: %s (ID: %d)".formatted(label, displayExtractor.apply(entity), id);
    }
}
