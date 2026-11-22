package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_getTarget_Test {

    /**
     * Instance of a concrete {@code JsonValue} used in each test.
     */
    private JsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract contract of JsonValue is satisfied by the
        // default implementations in the superclass, so no further methods
        // are required for the tests that focus on {@code getTarget()}.
    }

    /**
     * Helper POJO used in the “custom object” test case.
     */
    private static class Custom {

        private final long id;

        Custom(long id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Custom{id=" + id + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Custom))
                return false;
            Custom custom = (Custom) o;
            return id == custom.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no stray references remain.
        jsonValue = null;
    }

    static Stream<Object> nonNullTargetProvider() {
        return Stream.of("testString", Integer.valueOf(12345));
    }

    /**
     * Verify that a newly created {@code JsonValue} returns {@code null}
     * from {@code getTarget()} because no target has been set yet.
     */
    @Test
    void getTarget_ShouldReturnNull_WhenNotSet() {
        // Given – a fresh JsonValue instance (created in @BeforeEach)
        // When
        Object result = jsonValue.getTarget();
        // Then
        assertNull(result, "Expected target to be null before any assignment.");
    }

    /**
     * Verify that after setting a target via {@code setTarget(Object)},
     * {@code getTarget()} returns the same instance.
     */
    @Test
    void getTarget_ShouldReturnAssignedObject_AfterSetTarget() {
        // Given
        String expected = "sample target";
        jsonValue.setTarget(expected);
        // When
        Object actual = jsonValue.getTarget();
        // Then
        assertSame(expected, actual, "getTarget should return the object previously set.");
    }

    /**
     * Verify that {@code getTarget()} consistently returns the current target
     * when the target is changed multiple times.
     */
    @Test
    void getTarget_ShouldReflectLatestTarget_WhenChangedMultipleTimes() {
        // Given
        String first = "first";
        String second = "second";
        jsonValue.setTarget(first);
        assertSame(first, jsonValue.getTarget(), "First assignment should be reflected.");
        // When
        jsonValue.setTarget(second);
        // Then
        assertSame(second, jsonValue.getTarget(), "Second assignment should replace the first.");
    }

    /**
     * Verify that after setting a target, then resetting it to {@code null},
     * {@code getTarget()} reflects the null state.
     */
    @Test
    void getTarget_ShouldReturnNull_AfterSettingNonNullThenNull() {
        // Given
        jsonValue.setTarget("temp");
        assertNotNull(jsonValue.getTarget(), "Pre‑condition: target should be non‑null.");
        // When
        jsonValue.setTarget(null);
        // Then
        assertNull(jsonValue.getTarget(), "Target should be null after being reset to null.");
    }

    /**
     * Verify that {@code setFinishedTarget(value, true)} stores the value
     * and marks the JsonValue as finished.
     */
    @Test
    void getTarget_ShouldReturnFinishedValue_AndBeMarkedFinished() {
        // When
        Object result = jsonValue.setFinishedTarget("finishedValue", true);
        // Then
        assertSame("finishedValue", jsonValue.getTarget(), "Finished target should be stored and returned by getTarget().");
        assertTrue(jsonValue.isFinished(), "JsonValue should be marked as finished when isFinished flag is true.");
        // The method contract returns the previously stored target (null here),
        // but we only care about side‑effects for this test.
        assertNull(result, "setFinishedTarget should return the previous target (null).");
    }

    /**
     * Verify that {@code setFinishedTarget(value, false)} stores the value
     * without marking the JsonValue as finished.
     */
    @Test
    void getTarget_ShouldReturnFinishedValue_AndNotBeMarkedFinished() {
        // When
        Object result = jsonValue.setFinishedTarget(42, false);
        // Then
        assertSame(42, jsonValue.getTarget(), "Target should be stored even when isFinished flag is false.");
        assertFalse(jsonValue.isFinished(), "JsonValue should remain not finished when isFinished flag is false.");
        assertNull(result, "setFinishedTarget should return the previous target (null).");
    }

    /**
     * Verify that a mutable collection stored as the target is kept by reference.
     * Modifying the collection after {@code setTarget} should be observable via {@code getTarget()}.
     */
    @Test
    void getTarget_ShouldReturnSameMutableCollectionReference() {
        // Given
        List<String> original = new ArrayList<>(List.of("a", "b", "c"));
        jsonValue.setTarget(original);
        // When – modify the collection after setting it
        original.add("d");
        // Then
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) jsonValue.getTarget();
        assertSame(original, retrieved, "The collection reference should be identical.");
        assertEquals(List.of("a", "b", "c", "d"), retrieved, "Modifications to the original collection must be reflected in the retrieved target.");
    }

    /**
     * Verify that an array stored as the target is kept by reference.
     */
    @Test
    void getTarget_ShouldReturnSameArrayReference() {
        // Given
        int[] array = new int[] { 1, 2, 3 };
        jsonValue.setTarget(array);
        // When
        Object retrieved = jsonValue.getTarget();
        // Then
        assertSame(array, retrieved, "The int[] instance should be returned unchanged.");
        assertArrayEquals(new int[] { 1, 2, 3 }, (int[]) retrieved, "Array contents must match the original values.");
    }

    /**
     * Verify that a custom POJO with overridden {@code equals} is stored and
     * returned exactly as the same instance.
     */
    @Test
    void getTarget_ShouldReturnCustomObjectInstance() {
        // Given
        Custom custom = new Custom(7);
        jsonValue.setTarget(custom);
        // When
        Object retrieved = jsonValue.getTarget();
        // Then
        assertSame(custom, retrieved, "Custom object instance should be stored and returned unchanged.");
        assertEquals("Custom{id=7}", retrieved.toString(), "toString representation must match the expected format.");
    }
}
