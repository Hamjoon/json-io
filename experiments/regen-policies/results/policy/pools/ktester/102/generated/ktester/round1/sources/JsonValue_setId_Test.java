package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_setId_Test {

    /**
     * Simple concrete subclass of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Provides arguments for {@link #setIdFunctionalityTests}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>array of ids to invoke {@code setId} with (in order)</li>
     *   <li>expected final id after the calls</li>
     *   <li>expected result of {@code hasId()}</li>
     *   <li>description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> idFunctionalityProvider() {
        return Stream.of(// baseline – no setId call
        org.junit.jupiter.params.provider.Arguments.of(new long[] {}, -1L, false, "Baseline: no setId invoked"), // zero
        org.junit.jupiter.params.provider.Arguments.of(new long[] { 0L }, 0L, true, "setId(0) should store 0 and report having an id"), // positive value
        org.junit.jupiter.params.provider.Arguments.of(new long[] { 12345L }, 12345L, true, "setId(12345) stores the value"), // negative value
        org.junit.jupiter.params.provider.Arguments.of(new long[] { -9876L }, -9876L, true, "setId(-9876) stores the negative value"), // Long.MAX_VALUE edge case
        org.junit.jupiter.params.provider.Arguments.of(new long[] { Long.MAX_VALUE }, Long.MAX_VALUE, true, "setId(Long.MAX_VALUE) stores the maximum long value"));
    }

    /**
     * Provides arguments for {@link #setIdOverwritingTests}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>first id to set</li>
     *   <li>second id to set (overwrites the first)</li>
     *   <li>expected final id</li>
     *   <li>description for the test name</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> idOverwritingProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0L, 42L, 42L, "setId(0) then setId(42) – second overwrites first"), org.junit.jupiter.params.provider.Arguments.of(100L, -100L, -100L, "setId(100) then setId(-100) – negative overwrites positive"), org.junit.jupiter.params.provider.Arguments.of(5555L, 5555L, 5555L, "setId(5555) twice – same value remains unchanged"));
    }

    @Test
    @DisplayName("setId should store the provided identifier")
    void setIdStoresValue() {
        JsonValue jsonValue = new TestJsonValue();
        // Default id is -1L as defined in the class.
        assertEquals(-1L, jsonValue.getId(), "Initial id should be -1L");
        long expectedId = 42L;
        jsonValue.setId(expectedId);
        assertEquals(expectedId, jsonValue.getId(), "After calling setId, getId should return the value that was set");
    }

    @Test
    @DisplayName("setId should correctly handle zero and negative values")
    void setIdHandlesZeroAndNegative() {
        JsonValue jsonValue = new TestJsonValue();
        jsonValue.setId(0L);
        assertEquals(0L, jsonValue.getId(), "setId should accept zero");
        jsonValue.setId(-123L);
        assertEquals(-123L, jsonValue.getId(), "setId should accept negative numbers");
    }

    @Test
    @DisplayName("setId does not modify unrelated fields")
    void setIdDoesNotAffectOtherState() {
        TestJsonValue jsonValue = new TestJsonValue();
        // Capture initial state of fields that should remain unchanged.
        Object initialTarget = jsonValue.getTarget();
        boolean initialFinished = jsonValue.isFinished();
        Long initialRefId = jsonValue.getReferenceId();
        jsonValue.setId(99L);
        // Verify those fields are still the same.
        assertSame(initialTarget, jsonValue.getTarget(), "Target should remain unchanged after setId");
        assertEquals(initialFinished, jsonValue.isFinished(), "Finished flag should remain unchanged after setId");
        assertEquals(initialRefId, jsonValue.getReferenceId(), "Reference id should remain unchanged after setId");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("idFunctionalityProvider")
    @DisplayName("setId functionality – various inputs")
    void setIdFunctionalityTests(long[] idsToSet, long expectedId, boolean expectedHasId, String _ignore) {
        JsonValue jsonValue = new TestJsonValue();
        // Apply each id sequentially (if any)
        for (long id : idsToSet) {
            jsonValue.setId(id);
        }
        assertEquals(expectedId, jsonValue.getId(), "getId() should return the expected value after setId calls");
        assertEquals(expectedHasId, jsonValue.hasId(), "hasId() should reflect whether an id has been assigned");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("idOverwritingProvider")
    @DisplayName("setId overwriting – subsequent calls replace previous value")
    void setIdOverwritingTests(long firstId, long secondId, long expectedFinalId, String _ignore) {
        JsonValue jsonValue = new TestJsonValue();
        jsonValue.setId(firstId);
        // verify intermediate state (optional, but clarifies intent)
        assertEquals(firstId, jsonValue.getId(), "After first setId, getId should reflect the first value");
        jsonValue.setId(secondId);
        assertEquals(expectedFinalId, jsonValue.getId(), "After second setId, getId should reflect the overwritten value");
        assertTrue(jsonValue.hasId(), "hasId() must be true after any successful setId call");
    }
}
