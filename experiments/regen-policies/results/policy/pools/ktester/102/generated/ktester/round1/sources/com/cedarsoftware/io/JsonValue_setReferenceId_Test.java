package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class JsonValue_setReferenceId_Test {

    private JsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the {@code setReferenceId} method.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract members are already implemented in the real library.
        // For compilation we only need to provide the abstract {@code isArray()} method.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection; not strictly required.
        jsonValue = null;
    }

    /**
     * Supplies test data for {@link #setReferenceId_variousScenarios(Long, Long, Long, String)}.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>initial reference id (may be {@code null}) – the state before the method under test is called,
     *   <li>new id to pass to {@code setReferenceId},
     *   <li>expected final reference id,
     *   <li>description – used only for readability of the test output.
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> referenceIdProvider() {
        return Stream.of(// fresh instance, non‑null id
        org.junit.jupiter.params.provider.Arguments.of(null, 123L, 123L, "Assign a non‑null reference id when no prior id exists."), // fresh instance, null id
        org.junit.jupiter.params.provider.Arguments.of(null, null, null, "Assign a null reference id to a fresh instance."), // overwrite existing non‑null id with null
        org.junit.jupiter.params.provider.Arguments.of(5L, null, null, "Overwrite an existing non‑null reference id with null."), // overwrite existing non‑null id with another non‑null id
        org.junit.jupiter.params.provider.Arguments.of(5L, 999L, 999L, "Overwrite an existing reference id with a new non‑null id."));
    }

    @Test
    void setReferenceId_withNonNullValue_setsIdAndMarksFinished() {
        // GIVEN
        Long expectedRefId = 12345L;
        // WHEN
        jsonValue.setReferenceId(expectedRefId);
        // THEN
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "Reference ID should be stored exactly as provided");
        assertTrue(jsonValue.isFinished(), "Calling setReferenceId should mark the JsonValue as finished");
    }

    @Test
    void setReferenceId_withNull_clearsReferenceId_andMarksFinished() {
        // GIVEN
        // set an initial value to ensure it changes
        jsonValue.setReferenceId(99L);
        // WHEN
        jsonValue.setReferenceId(null);
        // THEN
        assertNull(jsonValue.getReferenceId(), "Reference ID should become null when setReferenceId(null) is called");
        assertTrue(jsonValue.isFinished(), "Calling setReferenceId(null) should still mark the JsonValue as finished");
    }

    @Test
    void setReferenceId_multipleCalls_updatesReferenceId_andKeepsFinishedTrue() {
        // GIVEN
        Long firstId = 1L;
        Long secondId = 2L;
        // WHEN
        jsonValue.setReferenceId(firstId);
        jsonValue.setReferenceId(secondId);
        // THEN
        assertEquals(secondId, jsonValue.getReferenceId(), "The latest call to setReferenceId should overwrite the previous value");
        assertTrue(jsonValue.isFinished(), "JsonValue should remain finished after subsequent calls");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("referenceIdProvider")
    void setReferenceId_variousScenarios(Long initialRefId, Long newId, Long expectedRefId, String description) {
        // GIVEN – optionally set an initial reference id
        if (initialRefId != null) {
            jsonValue.setReferenceId(initialRefId);
            // sanity check that the initial state is as we expect
            assertEquals(initialRefId, jsonValue.getReferenceId(), "Pre‑condition failed: initial refId should be set correctly");
        }
        // WHEN – call the method under test with the new id (may be null)
        jsonValue.setReferenceId(newId);
        // THEN – verify the final state
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "Reference ID after setReferenceId should match the expected value");
        assertTrue(jsonValue.isFinished(), "JsonValue must be marked as finished after setReferenceId");
    }

    @Test
    void setReferenceId_overwriteSameId_keepsSameValueAndIsFinished() {
        // GIVEN – an instance that already holds a reference id of 5L
        Long initialId = 5L;
        jsonValue.setReferenceId(initialId);
        assertEquals(initialId, jsonValue.getReferenceId(), "Pre‑condition: refId should be 5L before the overwrite call");
        // WHEN – set the same id again
        jsonValue.setReferenceId(initialId);
        // THEN – the refId stays unchanged and isFinished remains true
        assertEquals(initialId, jsonValue.getReferenceId(), "RefId should remain unchanged when the same value is set again");
        assertTrue(jsonValue.isFinished(), "JsonValue should still be marked as finished after overwriting with the same id");
    }
}
