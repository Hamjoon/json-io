package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_getTarget_Test {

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
     * Provides a stream of arguments for {@link #getTargetAfterSetTarget(Object, Object, String)}.
     * Each argument consists of:
     * <ul>
     *   <li>the value passed to {@code setTarget}</li>
     *   <li>the expected value returned by {@code getTarget}</li>
     *   <li>a description useful for assertion messages</li>
     * </ul>
     */
    private static Stream<Arguments> provideSetTargetCases() {
        return Stream.of(// After calling setTarget("Hello World")
        Arguments.of("Hello World", "Hello World", "After setTarget(\"Hello World\"), getTarget() should return the exact String instance that was set."), // After calling setTarget(null)
        Arguments.of(null, null, "When setTarget(null) is invoked explicitly, getTarget() must return null."), // After calling setTarget(Integer.valueOf(12345))
        Arguments.of(Integer.valueOf(12345), Integer.valueOf(12345), "After setTarget(Integer.valueOf(12345)), getTarget() should return the Integer object with value 12345."));
    }

    @Test
    void getTargetReturnsNullWhenNotSet() {
        JsonValue jsonValue = new TestJsonValue();
        assertNull(jsonValue.getTarget(), "When no target has been set, getTarget() should return null.");
    }

    @Test
    void getTargetReturnsPreviouslySetValue() {
        JsonValue jsonValue = new TestJsonValue();
        String expected = "sample target";
        jsonValue.setTarget(expected);
        assertSame(expected, jsonValue.getTarget(), "getTarget() should return the exact object that was set via setTarget().");
    }

    @Test
    void getTargetReturnsDifferentObjectInstancesCorrectly() {
        JsonValue jsonValue = new TestJsonValue();
        Integer first = 42;
        jsonValue.setTarget(first);
        assertSame(first, jsonValue.getTarget(), "First setTarget value should be returned.");
        // Change the target to a different object
        Double second = 3.14;
        jsonValue.setTarget(second);
        assertSame(second, jsonValue.getTarget(), "After resetting, getTarget() should return the new object.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetTargetCases")
    void getTargetAfterSetTarget(Object setValue, Object expected, String description) {
        JsonValue jsonValue = new TestJsonValue();
        // Act: set the target
        jsonValue.setTarget(setValue);
        // Assert: getTarget() returns the same instance (or null)
        if (expected == null) {
            assertNull(jsonValue.getTarget(), description);
        } else {
            // Using assertSame ensures the exact object reference is returned.
            assertSame(expected, jsonValue.getTarget(), description);
        }
    }
}
