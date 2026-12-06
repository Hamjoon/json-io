package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_setFinished_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods (if any) are already implemented in the
        // parent class or are not abstract; no further overrides are required.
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
     * Provides repeat counts for the idempotence test.
     */
    private static Stream<Integer> repeatCounts() {
        return Stream.of(1, 2, 5, 10);
    }

    @Test
    @DisplayName("setFinished() should mark the JsonValue as finished")
    void setFinishedMarksAsFinished() {
        // Given: a freshly created JsonValue (isFinished defaults to false)
        assertFalse(jsonValue.isFinished(), "Pre‑condition: JsonValue should not be finished before calling setFinished()");
        // When: setFinished() is invoked
        jsonValue.setFinished();
        // Then: the isFinished flag should be true and the accessor should reflect it
        assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished after calling setFinished()");
    }

    @Test
    @DisplayName("setFinished() is idempotent")
    void setFinishedIsIdempotent() {
        // Given: JsonValue already finished
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "Pre‑condition: JsonValue must be finished");
        // When: setFinished() is called again
        jsonValue.setFinished();
        // Then: the state remains finished (no exception, no side‑effects)
        assertTrue(jsonValue.isFinished(), "Calling setFinished() on an already‑finished JsonValue should leave it finished");
    }

    @Test
    @DisplayName("Other state of JsonValue remains unchanged after setFinished()")
    void otherStateUnchangedAfterSetFinished() {
        // Given: set some unrelated fields
        jsonValue.setId(123L);
        jsonValue.setReferenceId(456L);
        jsonValue.setJavaType(String.class);
        jsonValue.setHintType(Integer.class);
        jsonValue.setTarget("target");
        jsonValue.line = 7;
        jsonValue.col = 9;
        // When: setFinished() is invoked
        jsonValue.setFinished();
        // Then: verify that those fields retain their values
        assertEquals(123L, jsonValue.getId(), "Id should remain unchanged");
        assertEquals(456L, jsonValue.getReferenceId(), "ReferenceId should remain unchanged");
        assertEquals(String.class, jsonValue.getJavaType(), "JavaType should remain unchanged");
        assertEquals(Integer.class, jsonValue.hintType, "HintType should remain unchanged");
        assertEquals("target", jsonValue.getTarget(), "Target should remain unchanged");
        assertEquals(7, jsonValue.getLine(), "Line should remain unchanged");
        assertEquals(9, jsonValue.getCol(), "Col should remain unchanged");
        assertTrue(jsonValue.isFinished(), "JsonValue must be finished");
    }

    @Test
    @DisplayName("setFinished() does not alter reference status")
    void setFinishedDoesNotChangeReferenceStatus() {
        // Given: a JsonValue that already represents a reference
        jsonValue.setReferenceId(42L);
        assertTrue(jsonValue.isReference(), "Pre‑condition: JsonValue should be a reference before setFinished()");
        // When: setFinished() is called
        jsonValue.setFinished();
        // Then: reference status stays true
        assertTrue(jsonValue.isReference(), "setFinished() must not change the reference status of the JsonValue");
    }

    @Test
    @DisplayName("setFinished() preserves all custom field values")
    void setFinishedPreservesAllCustomFields() {
        // Populate every mutable field with non‑default data
        jsonValue.setId(1234L);
        jsonValue.setReferenceId(5678L);
        jsonValue.setJavaType(String.class);
        jsonValue.setHintType(Integer.class);
        jsonValue.setTarget("payload");
        jsonValue.line = 10;
        jsonValue.col = 20;
        // Sanity check before invoking setFinished()
        assertEquals(1234L, jsonValue.getId());
        assertEquals(5678L, jsonValue.getReferenceId());
        assertEquals(String.class, jsonValue.getJavaType());
        assertEquals(Integer.class, jsonValue.hintType);
        assertEquals("payload", jsonValue.getTarget());
        assertEquals(10, jsonValue.getLine());
        assertEquals(20, jsonValue.getCol());
        assertFalse(jsonValue.isFinished());
        // When
        jsonValue.setFinished();
        // Then: all fields retain the values set above, only isFinished flips
        assertEquals(1234L, jsonValue.getId(), "Id should stay unchanged");
        assertEquals(5678L, jsonValue.getReferenceId(), "ReferenceId should stay unchanged");
        assertEquals(String.class, jsonValue.getJavaType(), "JavaType should stay unchanged");
        assertEquals(Integer.class, jsonValue.hintType, "HintType should stay unchanged");
        assertEquals("payload", jsonValue.getTarget(), "Target should stay unchanged");
        assertEquals(10, jsonValue.getLine(), "Line should stay unchanged");
        assertEquals(20, jsonValue.getCol(), "Col should stay unchanged");
        assertTrue(jsonValue.isFinished(), "isFinished must be true after setFinished()");
    }

    @Test
    @DisplayName("setFinished() leaves default (null/zero) fields untouched")
    void setFinishedLeavesDefaultsUntouched() {
        // No setters called – all fields are at their default values
        assertEquals(-1L, jsonValue.getId(), "Default id should be -1");
        assertNull(jsonValue.getReferenceId(), "Default refId should be null");
        assertNull(jsonValue.getJavaType(), "Default javaType should be null");
        assertNull(jsonValue.hintType, "Default hintType should be null");
        assertNull(jsonValue.getTarget(), "Default target should be null");
        assertEquals(0, jsonValue.getLine(), "Default line should be 0");
        assertEquals(0, jsonValue.getCol(), "Default col should be 0");
        assertFalse(jsonValue.isFinished(), "Pre‑condition: not finished");
        // When
        jsonValue.setFinished();
        // Then: defaults remain the same, only isFinished changes
        assertEquals(-1L, jsonValue.getId(), "Id default must stay -1");
        assertNull(jsonValue.getReferenceId(), "refId default must stay null");
        assertNull(jsonValue.getJavaType(), "javaType default must stay null");
        assertNull(jsonValue.hintType, "hintType default must stay null");
        assertNull(jsonValue.getTarget(), "target default must stay null");
        assertEquals(0, jsonValue.getLine(), "line default must stay 0");
        assertEquals(0, jsonValue.getCol(), "col default must stay 0");
        assertTrue(jsonValue.isFinished(), "isFinished must be true after setFinished()");
    }

    @Test
    @DisplayName("setFinished() does not affect getJavaTypeName() output")
    void setFinishedDoesNotAffectJavaTypeName() {
        // Given: javaType set to String.class
        jsonValue.setJavaType(String.class);
        String before = jsonValue.getJavaTypeName();
        assertEquals("java.lang.String", before, "Java type name should be 'java.lang.String' before setFinished()");
        // When
        jsonValue.setFinished();
        // Then
        String after = jsonValue.getJavaTypeName();
        assertEquals(before, after, "Java type name must remain unchanged after setFinished()");
    }

    @ParameterizedTest(name = "[{index}] call setFinished() {0} time(s)")
    @MethodSource("repeatCounts")
    @DisplayName("setFinished() idempotence verified via isFinished() accessor")
    void setFinishedIdempotenceViaAccessor(int repeatCount) {
        // When: call setFinished() repeatedly
        for (int i = 0; i < repeatCount; i++) {
            jsonValue.setFinished();
        }
        // Then: accessor must always report true
        assertTrue(jsonValue.isFinished(), "After " + repeatCount + " calls, isFinished() must be true");
    }
}