package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_isFinished_Test {

    private JsonValue jsonValue;

    /**
     * Simple concrete subclass used for testing the abstract {@code JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract members are already implemented in the
        // parent class (e.g., clear(), getCol(), etc.) and are not needed for
        // the current tests, so they are left as inherited.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and ensure no accidental reuse.
        jsonValue = null;
    }

    @Test
    @DisplayName("isFinished() returns false by default")
    void testDefaultIsFinishedIsFalse() {
        // GIVEN a newly constructed JsonValue (via TestJsonValue)
        // WHEN checking the finished flag
        boolean result = jsonValue.isFinished();
        // THEN it should be false
        assertFalse(result, "New JsonValue instances must report isFinished() == false");
    }

    @Test
    @DisplayName("isFinished() returns true after setFinished()")
    void testIsFinishedAfterSetFinished() {
        // GIVEN a JsonValue instance
        // WHEN setFinished() is invoked
        jsonValue.setFinished();
        // THEN isFinished() should return true
        assertTrue(jsonValue.isFinished(), "After calling setFinished(), isFinished() must return true");
    }

    @Test
    @DisplayName("isFinished() reflects the flag passed to setFinishedTarget")
    void testIsFinishedAfterSetFinishedTarget() {
        // GIVEN a JsonValue instance and an arbitrary target object
        Object dummyTarget = new Object();
        // WHEN setFinishedTarget is called with isFinished = true
        Object returned = jsonValue.setFinishedTarget(dummyTarget, true);
        // THEN the method should return the supplied target object
        assertSame(dummyTarget, returned, "setFinishedTarget should return the supplied target object");
        // AND isFinished() must now be true
        assertTrue(jsonValue.isFinished(), "After setFinishedTarget(..., true), isFinished() must be true");
        // WHEN setFinishedTarget is called with isFinished = false on a fresh instance
        // reset
        jsonValue = new TestJsonValue();
        returned = jsonValue.setFinishedTarget(dummyTarget, false);
        // THEN the returned object is still the supplied target
        assertSame(dummyTarget, returned, "setFinishedTarget should still return the supplied target object");
        // AND isFinished() must be false
        assertFalse(jsonValue.isFinished(), "After setFinishedTarget(..., false), isFinished() must be false");
    }

    @Test
    @DisplayName("isFinished() remains false after unrelated setters")
    void testIsFinishedUnaffectedByOtherSetters() {
        // GIVEN a fresh JsonValue instance
        // WHEN we invoke setters that are unrelated to the finished flag
        jsonValue.setId(12345L);
        jsonValue.setJavaType(String.class);
        jsonValue.setReferenceId(67890L);
        jsonValue.setTarget(new Object());
        jsonValue.setHintType(Integer.class);
        // THEN isFinished() should still be false
        assertFalse(jsonValue.isFinished(), "Unrelated setters must not modify the isFinished flag");
    }
}
