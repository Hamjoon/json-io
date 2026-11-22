package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class JsonValue_hasId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of the abstract {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public void clear() {
            /* no‑op */
        }

        @Override
        public int getCol() {
            return col;
        }

        @Override
        public long getId() {
            return id;
        }

        @Override
        public int getLine() {
            return line;
        }

        @Override
        public Class<?> getRawType() {
            return Object.class;
        }

        @Override
        public String getRawTypeName() {
            return "Object";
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
        public Type getType() {
            return type;
        }

        @Override
        public boolean isArray() {
            return false;
        }

        @Override
        public boolean isFinished() {
            return isFinished;
        }

        @Override
        public boolean isReference() {
            return refId != null;
        }

        @Override
        public void setFinished() {
            isFinished = true;
        }

        @Override
        public Object setFinishedTarget(Object o, boolean finished) {
            this.target = o;
            this.isFinished = finished;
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
        public void setType(Type type) {
            this.type = type;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference.
        jsonValue = null;
    }

    /**
     * Supplies the test arguments for {@link #hasId_behaviourAcrossVariousIds}.
     *
     * The data includes both the "branch coverage" group and the "additional boundary values"
     * group from the supplied JSON.
     *
     * @return a stream of arguments: (initialId, expectedResult, description)
     */
    private static Stream<Arguments> idProvider() {
        return Stream.of(// --- JsonValue.hasId() branch coverage ---
        arguments(-1L, false, "Default state of a new JsonValue (id = -1) should not be considered having an id."), arguments(0L, false, "Zero is not greater than 0, therefore hasId() must return false."), arguments(1L, true, "A positive id (1) satisfies the condition id > 0L, so hasId() returns true."), arguments(1234567890123456789L, true, "A large positive id also satisfies the condition; verifies that long overflow is not an issue."), arguments(Long.MIN_VALUE, false, "The minimum long value (Long.MIN_VALUE) is negative, so hasId() must return false."), // --- JsonValue.hasId() additional boundary values ---
        arguments(-100L, false, "A negative id (e.g., -100) is not greater than 0, so hasId() must return false."), arguments(2L, true, "A small positive id greater than 1 (2) satisfies the condition, confirming that any positive long works."), arguments(Long.MAX_VALUE, true, "The maximum long value (Long.MAX_VALUE) is positive, so hasId() must return true without overflow."));
    }

    @Test
    void hasId_returnsFalseWhenIdNotSet() {
        // By default JsonValue.id = -1L
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is the default -1");
    }

    @Test
    void hasId_returnsTrueWhenIdIsPositive() {
        jsonValue.setId(42L);
        assertTrue(jsonValue.hasId(), "hasId() should be true for positive id values");
    }

    @Test
    void hasId_returnsFalseWhenIdIsZero() {
        jsonValue.setId(0L);
        assertFalse(jsonValue.hasId(), "hasId() should be false when id is zero");
    }

    @Test
    void hasId_returnsFalseWhenIdIsNegative() {
        jsonValue.setId(-5L);
        assertFalse(jsonValue.hasId(), "hasId() should be false for negative id values");
    }

    /**
     * Parameterized test that iterates over all supplied id values and verifies
     * the boolean result of {@link JsonValue#hasId()}.
     *
     * The test data originates from the JSON test case description provided in the task.
     *
     * @param initialId   the id to set on the JsonValue instance
     * @param expected    the expected result of {@code hasId()}
     * @param description a human‑readable description for the assertion message
     */
    @ParameterizedTest(name = "{index} => id={0}, expected={1} : {2}")
    @MethodSource("idProvider")
    void hasId_behaviourAcrossVariousIds(long initialId, boolean expected, String description) {
        // Arrange: set the id to the value under test
        jsonValue.setId(initialId);
        // Act & Assert: verify that hasId() returns the expected boolean
        assertEquals(expected, jsonValue.hasId(), () -> "hasId() returned unexpected result for id=" + initialId + ". " + description);
    }
}
