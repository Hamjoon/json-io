package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

class JsonValue_isReference_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used only for testing.
     */
    private static final class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        // The remaining abstract methods are not needed for the current tests,
        // but we provide trivial implementations to keep the class concrete.
        @Override
        public int getCol() {
            return 0;
        }

        @Override
        public long getId() {
            return 0L;
        }

        @Override
        public int getLine() {
            return 0;
        }

        @Override
        public Class<?> getRawType() {
            return Object.class;
        }

        @Override
        public String getRawTypeName() {
            return Object.class.getName();
        }

        @Override
        public Long getReferenceId() {
            return refId;
        }

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public java.lang.reflect.Type getType() {
            return type;
        }

        @Override
        public boolean hasId() {
            return id != -1L;
        }

        @Override
        public boolean isFinished() {
            return isFinished;
        }

        @Override
        public void setFinished() {
            isFinished = true;
        }

        @Override
        public Object setFinishedTarget(Object o, boolean isFinished) {
            this.isFinished = isFinished;
            this.target = o;
            return o;
        }

        @Override
        public void setId(long id) {
            this.id = id;
        }

        @Override
        public void setReferenceId(Long id) {
            this.refId = id;
        }

        @Override
        public Object setTarget(Object target) {
            this.target = target;
            return target;
        }

        @Override
        public void setType(java.lang.reflect.Type type) {
            this.type = type;
        }

        @Override
        public void clear() {
            /* no‑op for test */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly null out the reference to help GC and avoid accidental reuse.
        jsonValue = null;
    }

    /**
     * Supplies the arguments for {@link #testIsReference_singleSet(Long, boolean)}.
     *
     * The data mirrors the JSON test cases that involve a single call to
     * {@code setReferenceId}.
     */
    private static Stream<Arguments> singleReferenceIdProvider() {
        return Stream.of(// Branch‑coverage group
        // newly created instance
        Arguments.of(null, false), // typical non‑null id
        Arguments.of(42L, true), // resetting to null (explicit call)
        Arguments.of(null, false), // zero is a valid non‑null id
        Arguments.of(0L, true), // Additional edge cases
        // largest positive long
        Arguments.of(Long.MAX_VALUE, true), // largest negative long
        Arguments.of(Long.MIN_VALUE, true), // arbitrary negative id
        Arguments.of(-12345L, true), // > Integer.MAX_VALUE
        Arguments.of(1_234_567_890_123_456_789L, true));
    }

    /**
     * Supplies the arguments for {@link #testIsReference_multipleCalls(List, boolean)}.
     *
     * Covers the JSON cases where two calls are made.
     */
    private static Stream<Arguments> multipleReferenceIdProvider() {
        return Stream.of(// Same non‑null value twice – should stay true
        Arguments.of(List.of(42L, 42L), true), // Set then clear – should become false
        Arguments.of(List.of(99L, null), false));
    }

    @Test
    @DisplayName("isReference() returns false when reference id is never set")
    void testIsReferenceWhenRefIdIsNull() {
        // Given: a fresh JsonValue instance with no reference id (default state)
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertFalse(result, "Expected isReference() to be false when refId is null");
    }

    @Test
    @DisplayName("isReference() returns true after setting a non‑null reference id")
    void testIsReferenceWhenRefIdIsSet() {
        // Given:
        Long expectedRefId = 123L;
        jsonValue.setReferenceId(expectedRefId);
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertTrue(result, "Expected isReference() to be true after setting refId");
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "The stored reference id should match the value that was set");
    }

    @Test
    @DisplayName("isReference() returns false after resetting reference id to null")
    void testIsReferenceAfterClearingRefId() {
        // Given:
        jsonValue.setReferenceId(42L);
        assertTrue(jsonValue.isReference(), "Precondition failed: should be a reference after setting id");
        // When:
        jsonValue.setReferenceId(null);
        // Then:
        assertFalse(jsonValue.isReference(), "Expected isReference() to be false after clearing refId");
    }

    /**
     * Parameterized test that covers all cases where {@code setReferenceId}
     * is invoked exactly once (or not at all).
     *
     * @param refId    the value passed to {@code setReferenceId}; may be {@code null}
     * @param expected the expected result of {@code isReference()}
     */
    @ParameterizedTest(name = "[{index}] setReferenceId({0}) → isReference() == {1}")
    @MethodSource("singleReferenceIdProvider")
    void testIsReference_singleSet(Long refId, boolean expected) {
        // Given: a fresh JsonValue instance (refId == null by default)
        // When: we optionally set a reference id
        if (refId != null) {
            jsonValue.setReferenceId(refId);
        } else {
            // Explicitly call with null to mimic the "clear" operation
            jsonValue.setReferenceId(null);
        }
        // Then: isReference() must reflect the presence (or absence) of a reference id
        assertEquals(expected, jsonValue.isReference(), () -> "isReference() returned unexpected result for refId = " + refId);
    }

    /**
     * Parameterized test that covers sequences of {@code setReferenceId} calls.
     *
     * @param calls    ordered list of values to pass to {@code setReferenceId}
     * @param expected the expected result of {@code isReference()} after the last call
     */
    @ParameterizedTest(name = "[{index}] calls={0} → isReference() == {1}")
    @MethodSource("multipleReferenceIdProvider")
    void testIsReference_multipleCalls(List<Long> calls, boolean expected) {
        // Apply each call in order
        for (Long v : calls) {
            jsonValue.setReferenceId(v);
        }
        // Verify the final state
        assertEquals(expected, jsonValue.isReference(), () -> "After calls " + calls + " expected isReference() to be " + expected);
    }
}
