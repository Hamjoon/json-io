package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_hasId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of {@link JsonValue} for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to aid GC; not strictly necessary.
        jsonValue = null;
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the basic branch‑coverage cases.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// default state (id = -1)
        Arguments.of(-1L, false, "Default state (id = -1)"), // zero is not a valid id
        Arguments.of(0L, false, "Zero id"), // simple positive id
        Arguments.of(1L, true, "Positive id (1)"), // maximum long value – still positive
        Arguments.of(Long.MAX_VALUE, true, "Long.MAX_VALUE"), // a negative id
        Arguments.of(-5L, false, "Negative id (-5)"));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for additional edge‑case values.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of(Long.MIN_VALUE, false, "Long.MIN_VALUE (most negative)"), Arguments.of(Long.MAX_VALUE - 1, true, "Long.MAX_VALUE - 1 (large positive)"));
    }

    @Test
    void hasId_ShouldReturnFalse_WhenIdIsDefaultMinusOne() {
        // The default id in JsonValue is -1L.
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is the default -1");
    }

    @Test
    void hasId_ShouldReturnFalse_WhenIdIsZero() {
        jsonValue.setId(0L);
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is zero");
    }

    @Test
    void hasId_ShouldReturnTrue_WhenIdIsPositive() {
        jsonValue.setId(42L);
        assertTrue(jsonValue.hasId(), "hasId() should be true when id is a positive number");
    }

    @Test
    void hasId_ShouldReturnFalse_WhenIdIsNegative() {
        jsonValue.setId(-5L);
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is a negative number");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("branchCoverageProvider")
    void hasId_BasicBranchCoverage(long idToSet, boolean expected, String description) {
        // The default instance already has id = -1; only set when the test case
        // explicitly wants a different value.
        if (idToSet != -1L) {
            jsonValue.setId(idToSet);
        }
        assertEquals(expected, jsonValue.hasId(), () -> "hasId() should be " + expected + " for case: " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("edgeCaseProvider")
    void hasId_EdgeCases(long idToSet, boolean expected, String description) {
        jsonValue.setId(idToSet);
        assertEquals(expected, jsonValue.hasId(), () -> "hasId() should be " + expected + " for case: " + description);
    }

    @Test
    void hasId_ShouldReturnFalse_AfterClearResetsId() {
        // Set a valid positive id, then clear – clear() should reset id to -1.
        jsonValue.setId(42L);
        jsonValue.clear();
        assertFalse(jsonValue.hasId(), "hasId() should be false after clear() resets id to its default (-1)");
    }

    @Test
    void hasId_ShouldReturnTrue_AfterMultiplePositiveAssignments() {
        // Assign two positive ids sequentially; the last one determines the result.
        jsonValue.setId(123L);
        jsonValue.setId(456L);
        assertTrue(jsonValue.hasId(), "hasId() should be true after assigning another positive id");
    }

    @Test
    void hasId_ShouldReturnFalse_AfterPositiveThenZero() {
        jsonValue.setId(10L);
        jsonValue.setId(0L);
        assertFalse(jsonValue.hasId(), "hasId() should be false after setting id to zero following a positive value");
    }

    @Test
    void hasId_ShouldReturnFalse_AfterPositiveThenNegative() {
        jsonValue.setId(5L);
        jsonValue.setId(-3L);
        assertFalse(jsonValue.hasId(), "hasId() should be false after setting id to a negative value following a positive value");
    }
}
