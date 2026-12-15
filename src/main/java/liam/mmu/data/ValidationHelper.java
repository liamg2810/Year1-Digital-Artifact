package liam.mmu.data;

/**
 * Shared validation helpers for domain models and data sets.
 */
public final class ValidationHelper {

    private ValidationHelper() {
    }

    /**
     * Ensures a string value is neither null nor blank.
     *
     * @param value     the string to validate
     * @param fieldName the field label used in exception messages
     * @return the validated string
     * @throws IllegalArgumentException if {@code value} is null or blank
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value;
    }
}
