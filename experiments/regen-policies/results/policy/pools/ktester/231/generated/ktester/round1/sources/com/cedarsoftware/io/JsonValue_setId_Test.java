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
     * Simple concrete subclass of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Executed before each test – creates a fresh instance of the test subject.
     */
    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    /**
     * Executed after each test – clears the reference to help GC.
     */
    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    /**
     * Provides the data for {@link #setId_updatesIdField(long, long)}.
     */
    private static Stream<Arguments> provideTypicalAndBoundaryIds() {
        return Stream.of(// typical positive id
        Arguments.of(12345L, 12345L), // zero is a valid identifier
        Arguments.of(0L, 0L), // sentinel default -1 can be explicitly set
        Arguments.of(-1L, -1L), // maximum long value
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
    }

    private static Stream<Arguments> provideEdgeCaseIds() {
        return Stream.of(// minimum long value
        Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE), // typical negative identifier
        Arguments.of(-12345L, -12345L), // just below Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE - 1, Long.MAX_VALUE - 1));
    }

    /**
     * Verifies that {@code setId} correctly stores the supplied identifier.
     */
    @Test
    void setId_updatesIdField() {
        // given
        long expectedId = 12345L;
        // when
        jsonValue.setId(expectedId);
        // then
        assertEquals(expectedId, jsonValue.getId(), "JsonValue#getId() should return the value set by setId(long)");
    }

    /**
     * Verifies that calling {@code setId} with a negative value updates the field
     *  (the class permits negative ids; behaviour is defined by the caller).
     */
    @Test
    void setId_allowsNegativeValues() {
        // given
        long negativeId = -99L;
        // when
        jsonValue.setId(negativeId);
        // then
        assertEquals(negativeId, jsonValue.getId(), "JsonValue#setId should accept and store negative identifiers");
    }

    /**
     * Additional edge‑case values: {@code Long.MIN_VALUE}, a typical negative,
     * and a large positive just below {@code Long.MAX_VALUE}.
     */
    @ParameterizedTest(name = "[{index}] setId({0}) → getId() = {1}")
    @MethodSource("provideEdgeCaseIds")
    void setId_handlesEdgeCases(long inputId, long expectedId) {
        // when
        jsonValue.setId(inputId);
        // then
        assertEquals(expectedId, jsonValue.getId(), () -> "JsonValue#getId() should correctly store edge case id " + inputId);
    }

    /**
     * Confirms that a second call to {@code setId} overwrites the previously
     * stored identifier.
     */
    @Test
    void setId_overwritesPreviousValue() {
        // given: first identifier
        jsonValue.setId(10L);
        assertEquals(10L, jsonValue.getId(), "Initial setId(10) should store 10");
        // when: second identifier
        jsonValue.setId(20L);
        // then: the new value replaces the old one
        assertEquals(20L, jsonValue.getId(), "After calling setId(20) the stored id should be 20, overwriting the previous value");
    }
}
