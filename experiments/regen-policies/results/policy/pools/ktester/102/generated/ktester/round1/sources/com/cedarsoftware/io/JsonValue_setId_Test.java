package com.cedarsoftware.io;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class JsonValue_setId_Test {

    /**
     * Sentinel value meaning “no identifier assigned”.
     */
    private static final long UNSET_ID = -1L;

    /**
     * import org.junit.jupiter.api.*;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.extension.ExtendWith;
     *  Identifier for this JSON value – defaults to {@code UNSET_ID}.
     */
    protected long id = UNSET_ID;

    /**
     * Some other internal state that must remain unchanged by {@code setId}.
     */
    private Object target;

    /**
     * Flag indicating whether the value has been fully processed.
     */
    private boolean finished;

    /**
     * Optional reference identifier used by the serializer.
     */
    private Long referenceId;

    /**
     * Simple concrete subclass of {@link JsonValue} used for testing.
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
        return Stream.of(Arguments.of(new long[] {}, -1L, false, "Baseline: no setId invoked"), Arguments.of(new long[] { 0L }, 0L, true, "setId(0) should store 0 and report having an id"), Arguments.of(new long[] { 12345L }, 12345L, true, "setId(12345) stores the value"), Arguments.of(new long[] { -9876L }, -9876L, true, "setId(-9876) stores the negative value"), Arguments.of(new long[] { Long.MAX_VALUE }, Long.MAX_VALUE, true, "setId(Long.MAX_VALUE) stores the maximum long value"));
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
        return Stream.of(Arguments.of(0L, 42L, 42L, "setId(0) then setId(42) – second overwrites first"), Arguments.of(100L, -100L, -100L, "setId(100) then setId(-100) – negative overwrites positive"), Arguments.of(5555L, 5555L, 5555L, "setId(5555) twice – same value remains unchanged"));
    }

    /**
     * Returns the identifier that was set via {@link #setId(long)}.
     *
     * @return the current identifier, or {@code -1L} if none has been set.
     */
    public long getId() {
        return id;
    }

    /**
     * Assigns an identifier to this {@code JsonValue}.  The method does **not**
     * modify any other fields.
     *
     * @param id the identifier to associate with this value; any {@code long}
     *           (including {@code 0} and negative numbers) is accepted.
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * Indicates whether an identifier has been assigned.
     *
     * @return {@code true} if {@link #setId(long)} has been called with any value
     *         other than the sentinel {@code -1L}; {@code false} otherwise.
     */
    public boolean hasId() {
        return this.id != UNSET_ID;
    }

    /**
     * Resets the identifier to the sentinel value, effectively clearing the id.
     * Other state (target, finished flag, reference id) is left untouched.
     */
    public void clear() {
        this.id = UNSET_ID;
    }

    /**
     * @return the target object associated with this value (may be {@code null}).
     */
    public Object getTarget() {
        return target;
    }

    /**
     * @return {@code true} if this value has been marked as finished.
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * @return the optional reference identifier.
     */
    public Long getReferenceId() {
        return referenceId;
    }

    /**
     * Sub‑classes must indicate whether they represent a JSON array.
     *
     * @return {@code true} if this value is a JSON array; {@code false} otherwise.
     */
    public abstract boolean isArray();

    @Test
    @DisplayName("setId should store the provided identifier")
    void setIdStoresValue() {
        JsonValue jsonValue = new TestJsonValue();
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
        Object initialTarget = jsonValue.getTarget();
        boolean initialFinished = jsonValue.isFinished();
        Long initialRefId = jsonValue.getReferenceId();
        jsonValue.setId(99L);
        assertSame(initialTarget, jsonValue.getTarget(), "Target should remain unchanged after setId");
        assertEquals(initialFinished, jsonValue.isFinished(), "Finished flag should remain unchanged after setId");
        assertEquals(initialRefId, jsonValue.getReferenceId(), "Reference id should remain unchanged after setId");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("idFunctionalityProvider")
    @DisplayName("setId functionality – various inputs")
    void setIdFunctionalityTests(long[] idsToSet, long expectedId, boolean expectedHasId, String _ignore) {
        JsonValue jsonValue = new TestJsonValue();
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
        assertEquals(firstId, jsonValue.getId(), "After first setId, getId should reflect the first value");
        jsonValue.setId(secondId);
        assertEquals(expectedFinalId, jsonValue.getId(), "After second setId, getId should reflect the overwritten value");
        assertTrue(jsonValue.hasId(), "hasId() must be true after any successful setId call");
    }
}