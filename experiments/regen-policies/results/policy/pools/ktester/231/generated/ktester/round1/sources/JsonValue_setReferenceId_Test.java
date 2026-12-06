package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class JsonValue_setReferenceId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of the abstract {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods from JsonValue are already implemented
        // (or have default implementations) in the source, so no further overrides are needed.
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonValue = null;
    }

    /**
     * Supplies a range of values (including null and extreme Long values) for the
     * {@link #setReferenceId_VariousValues(Long)} test.
     */
    private static Stream<Arguments> provideReferenceIds() {
        return Stream.of(// null case
        Arguments.of((Long) null), // typical non‑null
        Arguments.of(123L), // another typical value
        Arguments.of(456L), // zero (boundary)
        Arguments.of(0L), // negative (boundary)
        Arguments.of(-1L), // upper extreme
        Arguments.of(Long.MAX_VALUE), // lower extreme
        Arguments.of(Long.MIN_VALUE));
    }

    @Test
    void setReferenceId_WithNonNullId_SetsRefIdAndMarksFinished() {
        // GIVEN
        Long expectedId = 123L;
        assertNull(jsonValue.getReferenceId(), "Reference ID should initially be null");
        assertFalse(jsonValue.isFinished(), "JsonValue should not be finished initially");
        // WHEN
        jsonValue.setReferenceId(expectedId);
        // THEN
        assertEquals(expectedId, jsonValue.getReferenceId(), "Reference ID should be set to the provided value");
        assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished after setting reference ID");
    }

    @Test
    void setReferenceId_WithNull_SetsRefIdToNullAndMarksFinished() {
        // GIVEN
        // set a non‑null first to ensure change
        jsonValue.setReferenceId(999L);
        assertNotNull(jsonValue.getReferenceId(), "Pre‑condition: reference ID should be non‑null");
        assertTrue(jsonValue.isFinished(), "Pre‑condition: should be finished after previous call");
        // Reset state for clarity
        jsonValue = new TestJsonValue();
        // WHEN
        jsonValue.setReferenceId(null);
        // THEN
        assertNull(jsonValue.getReferenceId(), "Reference ID should be null when set with null");
        assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished even when reference ID is null");
    }

    /**
     * Verifies that {@code setReferenceId} stores the supplied id (including {@code null})
     * and always marks the {@link JsonValue} as finished.
     */
    @ParameterizedTest(name = "[{index}] setReferenceId({0}) → refId={0}, isFinished=true")
    @MethodSource("provideReferenceIds")
    void setReferenceId_VariousValues(Long inputId) {
        // GIVEN – a fresh JsonValue (already created by @BeforeEach)
        // pre‑condition checks
        assertNull(jsonValue.getReferenceId(), "Reference ID should initially be null");
        assertFalse(jsonValue.isFinished(), "JsonValue should not be finished initially");
        // WHEN
        jsonValue.setReferenceId(inputId);
        // THEN
        assertEquals(inputId, jsonValue.getReferenceId(), "Reference ID should be set to the provided value");
        assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished after setting reference ID");
    }

    @Test
    void setReferenceId_OverwritesPreviousId() {
        // GIVEN
        Long firstId = 111L;
        Long secondId = 222L;
        jsonValue.setReferenceId(firstId);
        assertEquals(firstId, jsonValue.getReferenceId(), "Pre‑condition: first id should be stored");
        assertTrue(jsonValue.isFinished(), "Pre‑condition: object should be finished after first call");
        // WHEN – set a new id
        jsonValue.setReferenceId(secondId);
        // THEN – the new id replaces the old one, finished flag stays true
        assertEquals(secondId, jsonValue.getReferenceId(), "Reference ID should be overwritten with the second value");
        assertTrue(jsonValue.isFinished(), "Finished flag must remain true after overwriting the id");
    }

    @ParameterizedTest(name = "[{index}] setReferenceId({0}) twice → refId stays {0}")
    @ValueSource(longs = { 999L, 0L, -42L, Long.MAX_VALUE })
    void setReferenceId_Idempotent(long idValue) {
        // autobox for the method signature
        Long id = idValue;
        // FIRST invocation
        jsonValue.setReferenceId(id);
        assertEquals(id, jsonValue.getReferenceId(), "First call should store the provided id");
        assertTrue(jsonValue.isFinished(), "Finished flag should be true after first call");
        // SECOND invocation with the same value
        jsonValue.setReferenceId(id);
        assertEquals(id, jsonValue.getReferenceId(), "Second call with the same id must leave the stored id unchanged");
        assertTrue(jsonValue.isFinished(), "Finished flag must stay true after the second (idempotent) call");
    }
}
