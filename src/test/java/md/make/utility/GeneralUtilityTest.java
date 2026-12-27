package md.make.utility;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class GeneralUtilityTest {

    @Test
    void isNullOrBlankRejectsMissingOrWhitespaceValues() {
        assertTrue(GeneralUtility.isNullOrBlank(null));
        assertTrue(GeneralUtility.isNullOrBlank("   "));
        assertFalse(GeneralUtility.isNullOrBlank("value"));
    }

    @Test
    void hasAnyNullOrBlankRejectsEmptyOrInvalidCollections() {
        assertTrue(GeneralUtility.hasAnyNullOrBlank(null));
        assertTrue(GeneralUtility.hasAnyNullOrBlank(List.of()));
        assertTrue(GeneralUtility.hasAnyNullOrBlank(List.of("valid", "  ")));
        assertFalse(GeneralUtility.hasAnyNullOrBlank(List.of("valid", "also valid")));
    }
}
