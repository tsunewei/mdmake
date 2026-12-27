package md.make.utility;

import java.util.Collection;

public final class GeneralUtility {

    private GeneralUtility() {
    }

    public static boolean isNullOrBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isNullOrEmpty(Collection<?> values) {
        return values == null || values.isEmpty();
    }

    public static boolean hasAnyNullOrBlank(Collection<String> values) {
        if (isNullOrEmpty(values)) {
            return true;
        }
        return values.stream().anyMatch(GeneralUtility::isNullOrBlank);
    }
}
