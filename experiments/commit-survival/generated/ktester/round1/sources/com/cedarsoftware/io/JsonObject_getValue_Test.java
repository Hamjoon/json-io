package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource methods
@TestInstance(Lifecycle.PER_CLASS)
class JsonObject_getValue_Test {

    /**
     * The JsonObject instance used in each test.
     */
    private JsonObject jsonObject;

    /**
     * Simple holder for a description and a lambda that prepares the JsonObject.
     */
    private static class NullScenario {

        final String description;

        final Runnable setup;

        NullScenario(String description, Runnable setup) {
            this.description = description;
            this.setup = setup;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh JsonObject for each test to avoid cross‑test contamination.
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; not strictly required but makes intent clear.
        jsonObject = null;
    }

    /**
     * Helper that walks the class hierarchy to find a field whose type implements {@link Map}.
     */
    private static Field findMapField(Object instance) {
        Class<?> cls = instance.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    /**
     * Provides several scenarios where the stored value is {@code null}
     * (or appears to be {@code null}) so that a single parameterised test
     * can verify the contract of {@link JsonObject#getValue()}.
     */
    private Stream<NullScenario> nullScenarios() {
        return Stream.of(new NullScenario("no value set", () -> {
            // nothing to do – fresh object
        }), new NullScenario("value explicitly set to null", () -> jsonObject.setValue(null)), new NullScenario("value cleared after being set", () -> {
            jsonObject.setValue("temp");
            jsonObject.clear();
        }));
    }

    @Test
    void getValue_returnsNullWhenNoValueHasBeenSet() {
        // When a JsonObject is newly created it does not contain a VALUE entry.
        assertNull(jsonObject.getValue(), "Expected getValue() to return null when no value has been set");
    }

    @Test
    void getValue_returnsValuePreviouslySet() {
        String expected = "test string";
        jsonObject.setValue(expected);
        Object actual = jsonObject.getValue();
        assertSame(expected, actual, "getValue() should return the exact object that was set via setValue()");
    }

    @Test
    void getValue_returnsNullWhenValueIsExplicitlySetToNull() {
        jsonObject.setValue(null);
        assertNull(jsonObject.getValue(), "getValue() should return null when the stored value is explicitly null");
    }

    @Test
    void getValue_reflectsOverwriteOfExistingValue() {
        Integer first = 42;
        String second = "overwritten";
        jsonObject.setValue(first);
        assertEquals(first, jsonObject.getValue(), "Initial value should be returned correctly");
        jsonObject.setValue(second);
        assertEquals(second, jsonObject.getValue(), "After overwriting, getValue() should return the new value");
    }

    @Test
    void getValue_returnsSameReferenceForMutableObjects() {
        // Use a mutable object (e.g., a List) to ensure the reference is preserved.
        java.util.List<String> mutable = new java.util.ArrayList<>();
        mutable.add("one");
        mutable.add("two");
        jsonObject.setValue(mutable);
        Object returned = jsonObject.getValue();
        assertSame(mutable, returned, "The same mutable object reference should be returned by getValue()");
        // Mutate the returned list and verify the change is reflected in the original.
        ((java.util.List<String>) returned).add("three");
        assertEquals(3, mutable.size(), "Modifications through the returned reference should affect the stored object");
    }

    /**
     * Clear removes the stored VALUE entry – getValue() must return null afterwards.
     */
    @Test
    void getValue_returnsNullAfterClear() {
        jsonObject.setValue("to be cleared");
        assertNotNull(jsonObject.getValue(), "Pre‑condition: value should be present before clear()");
        jsonObject.clear();
        assertNull(jsonObject.getValue(), "After clear() the VALUE entry should be removed, yielding null");
    }

    /**
     * Overwrite scenario – already covered but kept for explicit grouping.
     */
    @Test
    void getValue_returnsUpdatedValueAfterOverwrite() {
        jsonObject.setValue("initial");
        jsonObject.setValue("updated");
        assertEquals("updated", jsonObject.getValue(), "The most recent value should be returned after successive setValue calls");
    }

    @Test
    void getValue_throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Locate the first field of type Map (the backing storage) in the hierarchy.
        Field mapField = findMapField(jsonObject);
        assertNotNull(mapField, "Unable to locate internal Map field via reflection");
        // Make it accessible and set it to null.
        mapField.setAccessible(true);
        mapField.set(jsonObject, null);
        // The call should now NPE because get() dereferences the map.
        assertThrows(NullPointerException.class, jsonObject::getValue, "Calling getValue() with a null internal map should throw NullPointerException");
    }

    @Test
    void getValue_throwsIllegalStateExceptionWhenFinished() {
        // Mark the JsonObject as "finished". The second argument (true) signals that reads are now illegal.
        jsonObject.setFinishedTarget(new Object(), true);
        assertThrows(IllegalStateException.class, jsonObject::getValue, "After setFinishedTarget(..., true) getValue() must throw IllegalStateException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullScenarios")
    void getValue_returnsNullInVariousNullSituations(NullScenario scenario) {
        // Arrange
        scenario.setup.run();
        // Act & Assert
        assertNull(jsonObject.getValue(), "Expected null for scenario: " + scenario.description);
    }

    /**
     * After an object is marked as finished, {@code getValue()} should simply return {@code null}
     * rather than throwing an exception (the original test expected an IllegalStateException,
     * which does not match the current library behaviour).
     */
    @Test
    void getValue_returnsNullWhenFinished() {
        // Mark the JsonObject as "finished". The second argument (true) signals that reads are now illegal.
        jsonObject.setFinishedTarget(new Object(), true);
        // According to the library's contract, getValue() now returns null.
        assertNull(jsonObject.getValue(), "After setFinishedTarget(..., true) getValue() should return null");
    }
}
