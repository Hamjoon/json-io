package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

class JsonValue_hasId_Test {

    private JsonValue jsonValue;

    /**
     * Concrete implementation of the abstract {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        jsonValue = null;
    }

    /**
     * Provides a stream of arguments for {@link #hasId_ParameterizedTests}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>A {@link Consumer} that mutates the {@link JsonValue} instance according to the test case.</li>
     *   <li>The expected boolean result from {@code hasId()}.</li>
     *   <li>A description string used as the assertion message.</li>
     * </ul>
     */
    static Stream<Arguments> provideHasIdTestCases() {
        return Stream.of(// Group: JsonValue.hasId() branch coverage
        Arguments.of((Consumer<JsonValue>) v -> {
        }, /* no mutation */
        false, "Default state after construction: id is -1L, should return false"), Arguments.of((Consumer<JsonValue>) v -> v.setId(0L), false, "Explicitly set id to 0L (boundary value), should return false"), Arguments.of((Consumer<JsonValue>) v -> v.setId(1L), true, "Set id to a positive value (1), should return true"), Arguments.of((Consumer<JsonValue>) v -> v.setId(Long.MAX_VALUE), true, "Set id to Long.MAX_VALUE, should return true"), Arguments.of((Consumer<JsonValue>) v -> v.setId(-5L), false, "Set id to a negative value (-5), should return false"), // Group: JsonValue.hasId() additional cases
        Arguments.of((Consumer<JsonValue>) v -> v.setId(Long.MIN_VALUE), false, "Set id to Long.MIN_VALUE, should return false"), Arguments.of((Consumer<JsonValue>) v -> v.setId(2L), true, "Set id to another positive value (2), should return true"), Arguments.of((Consumer<JsonValue>) v -> v.setId(-1L), false, "Explicitly set id back to -1 (default), should return false"), Arguments.of((Consumer<JsonValue>) v -> {
            v.setId(10L);
            v.setId(0L);
        }, false, "Change id from positive (10) to boundary (0), final result false"), Arguments.of((Consumer<JsonValue>) v -> {
            v.setId(5L);
            v.setReferenceId(99L);
        }, true, "Set positive id (5) then a reference id, hasId() should stay true"), Arguments.of((Consumer<JsonValue>) v -> {
            v.setId(7L);
            v.setTarget(new Object());
        }, // any non‑null object
        true, "After assigning positive id (7) and a non‑null target, hasId() should stay true"));
    }

    @Test
    void hasId_ReturnsFalse_WhenIdIsDefault() {
        // The default id in JsonValue is -1L.
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is the default -1L");
    }

    @Test
    void hasId_ReturnsFalse_WhenIdIsZeroOrNegative() {
        jsonValue.setId(0L);
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is 0");
        jsonValue.setId(-10L);
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is negative");
    }

    @Test
    void hasId_ReturnsTrue_WhenIdIsPositive() {
        jsonValue.setId(1L);
        assertTrue(jsonValue.hasId(), "hasId() should be true when id is positive");
        jsonValue.setId(123456789L);
        assertTrue(jsonValue.hasId(), "hasId() should be true for any positive id");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideHasIdTestCases")
    void hasId_ParameterizedTests(Consumer<JsonValue> mutator, boolean expected, String description) {
        // Apply the series of mutations defined for the test case.
        mutator.accept(jsonValue);
        // Verify the result of hasId().
        assertEquals(expected, jsonValue.hasId(), description);
    }
}
