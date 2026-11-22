package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class JsonValue_setId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern.
        jsonValue = null;
    }

    /**
     * Provides a stream of arguments: the id to set, the expected value returned by {@code getId()},
     * and the expected result of {@code hasId()}.
     *
     * The sentinel value {@code -1L} is *not* included here because its expected
     * {@code hasId()} result differs from the other values.
     */
    private static Stream<Arguments> idProvider() {
        return Stream.of(// typical positive identifier
        Arguments.of(12345L, 12345L, true), // zero (valid edge case)
        Arguments.of(0L, 0L, true), // negative identifier that is not the sentinel
        Arguments.of(-5L, -5L, true), // maximum long value
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, true), // minimum long value (note: this is also a valid id, not the sentinel)
        Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, true));
    }

    @Test
    @DisplayName("setId should store the provided id")
    void setIdStoresProvidedId() {
        long expectedId = 42L;
        jsonValue.setId(expectedId);
        assertEquals(expectedId, jsonValue.getId(), "getId() should return the value passed to setId()");
    }

    @Test
    @DisplayName("setId should overwrite a previously set id")
    void setIdOverwritesPreviousValue() {
        jsonValue.setId(10L);
        assertEquals(10L, jsonValue.getId(), "Initial id should be 10");
        assertTrue(jsonValue.hasId(), "hasId() should be true after first setId");
        jsonValue.setId(20L);
        assertEquals(20L, jsonValue.getId(), "Id should be overwritten to 20");
        assertTrue(jsonValue.hasId(), "hasId() should remain true after overwriting");
    }

    @Test
    @DisplayName("hasId should be true after setId is called")
    void hasIdBecomesTrueAfterSetId() {
        // By default the id is -1L, which means no id has been assigned.
        assertFalse(jsonValue.hasId(), "hasId() should be false before any id is set");
        jsonValue.setId(123L);
        assertTrue(jsonValue.hasId(), "hasId() should be true after setId()");
        assertEquals(123L, jsonValue.getId(), "Stored id should match the value set");
    }

    @ParameterizedTest(name = "setId({0}) → getId()={1}, hasId()={2}")
    @MethodSource("idProvider")
    @DisplayName("setId stores various ids and updates hasId correctly")
    void setIdStoresVariousIds(long inputId, long expectedId, boolean expectedHasId) {
        jsonValue.setId(inputId);
        assertEquals(expectedId, jsonValue.getId(), "getId() should return the value passed to setId()");
        assertEquals(expectedHasId, jsonValue.hasId(), "hasId() should reflect whether the id is the sentinel value");
    }

    @Test
    @DisplayName("setId with sentinel -1 results in hasId() == false")
    void setIdSentinelResultsInNoId() {
        jsonValue.setId(-1L);
        assertEquals(-1L, jsonValue.getId(), "getId() should return the sentinel value -1 when set");
        assertFalse(jsonValue.hasId(), "hasId() must be false when the sentinel value -1 is used");
    }
}
