package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class JsonValue_getTarget_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear reference to help GC; not strictly required.
        jsonValue = null;
    }

    @Test
    @DisplayName("getTarget() should return null when no target has been set")
    void testGetTargetInitiallyNull() {
        assertNull(jsonValue.getTarget(), "Expected getTarget() to return null before any target is assigned");
    }

    @Test
    @DisplayName("getTarget() should return the object previously set via setTarget")
    void testGetTargetAfterSet() {
        String expected = "sample target";
        jsonValue.setTarget(expected);
        Object actual = jsonValue.getTarget();
        assertSame(expected, actual, "getTarget() should return the exact instance that was set with setTarget()");
    }

    @Test
    @DisplayName("getTarget() should continue to return the same object after multiple calls")
    void testGetTargetIdempotent() {
        Integer expected = 42;
        jsonValue.setTarget(expected);
        // Call getTarget multiple times and verify the same reference is returned each time.
        for (int i = 0; i < 5; i++) {
            assertSame(expected, jsonValue.getTarget(), "Subsequent calls to getTarget() must return the same instance");
        }
    }

    @Test
    @DisplayName("setTarget(null) should result in getTarget() returning null")
    void testSetTargetExplicitNull() {
        // Explicitly set a null target.
        jsonValue.setTarget(null);
        assertNull(jsonValue.getTarget(), "After setTarget(null), getTarget() must return null");
    }

    @Test
    @DisplayName("setFinishedTarget(value, true) stores the value and getTarget() returns it")
    void testSetFinishedTargetWithFinishedFlag() {
        // The method under test is setFinishedTarget; the 'isFinished' flag is true.
        Integer expected = 42;
        jsonValue.setFinishedTarget(expected, true);
        assertSame(expected, jsonValue.getTarget(), "setFinishedTarget(..., true) should store the value; getTarget() must return it");
    }

    @Test
    @DisplayName("setFinishedTarget(empty list, false) stores the list and getTarget() returns it")
    void testSetFinishedTargetWithUnfinishedFlag() {
        List<String> emptyList = new ArrayList<>();
        jsonValue.setFinishedTarget(emptyList, false);
        assertSame(emptyList, jsonValue.getTarget(), "setFinishedTarget(..., false) should store the list; getTarget() must return the same instance");
        assertTrue(((List<?>) jsonValue.getTarget()).isEmpty(), "The stored list should be empty");
    }

    @Test
    @DisplayName("clear() resets the target to null")
    void testClearResetsTarget() {
        // First assign a non‑null target.
        jsonValue.setTarget("will be cleared");
        assertNotNull(jsonValue.getTarget(), "Precondition: target should be non‑null before clear()");
        // Now clear the JsonValue.
        jsonValue.clear();
        // Verify that the target has been reset.
        assertNull(jsonValue.getTarget(), "After clear(), getTarget() must return null");
    }
}
