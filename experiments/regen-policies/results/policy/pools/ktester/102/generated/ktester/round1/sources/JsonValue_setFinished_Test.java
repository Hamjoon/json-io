package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class JsonValue_setFinished_Test {

    private JsonValue jsonValue;

    /**
     * Simple concrete implementation of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract members are already implemented in JsonValue,
        // so no further overrides are required for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        jsonValue = new TestJsonValue();
        // Verify pre‑condition: a newly created instance must not be finished.
        assertFalse(jsonValue.isFinished(), "Pre‑condition: JsonValue should not be finished initially");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        jsonValue = null;
    }

    @Test
    void setFinished_changesIsFinishedToTrue() {
        // Given – jsonValue is freshly created (isFinished == false)
        // When
        jsonValue.setFinished();
        // Then
        assertTrue(jsonValue.isFinished(), "setFinished() should set isFinished to true");
    }

    @Test
    void setFinished_isIdempotent() {
        // Given – jsonValue is already finished
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "Pre‑condition: isFinished must be true before second call");
        // When – call setFinished again
        jsonValue.setFinished();
        // Then – state should remain true and no exception should be thrown
        assertTrue(jsonValue.isFinished(), "Calling setFinished() again should leave isFinished true");
    }

    @Test
    void setFinished_doesNotAlterOtherFields() {
        // Given – set some other fields to known values
        jsonValue.setId(123L);
        jsonValue.setReferenceId(456L);
        jsonValue.setTarget("someTarget");
        jsonValue.setType(String.class);
        // When
        jsonValue.setFinished();
        // Then – only isFinished changes; other fields stay the same
        assertEquals(123L, jsonValue.getId(), "Id should remain unchanged after setFinished()");
        assertEquals(456L, jsonValue.getReferenceId(), "ReferenceId should remain unchanged after setFinished()");
        assertEquals("someTarget", jsonValue.getTarget(), "Target should remain unchanged after setFinished()");
        assertEquals(String.class, jsonValue.getRawType(), "Raw type should remain unchanged after setFinished()");
        assertTrue(jsonValue.isFinished(), "isFinished must be true after setFinished()");
    }

    /**
     * Specific regression test for the {@code id} field: after setting a known id,
     * invoking {@code setFinished()} must keep the id intact.
     */
    @Test
    void setFinished_doesNotAlterId() {
        // Given – a known id
        long expectedId = 12_345L;
        jsonValue.setId(expectedId);
        assertEquals(expectedId, jsonValue.getId(), "Pre‑condition: id must be set correctly before setFinished()");
        // When
        jsonValue.setFinished();
        // Then
        assertTrue(jsonValue.isFinished(), "isFinished must be true after setFinished()");
        assertEquals(expectedId, jsonValue.getId(), "Id should remain unchanged after setFinished()");
    }
}
