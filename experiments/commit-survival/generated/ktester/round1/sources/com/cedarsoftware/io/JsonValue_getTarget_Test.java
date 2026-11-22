package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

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
     */
    private static Stream<Arguments> provideSetTargetCases() {
        return Stream.of(Arguments.of("Hello World", "Hello World", "After setTarget(\"Hello World\"), getTarget() should return the exact String instance that was set."), Arguments.of(null, null, "When setTarget(null) is invoked explicitly, getTarget() must return null."), // Use the same Integer instance for both the value to set and the expected value.
        // This guarantees reference equality for the assertSame check.
        Arguments.of(createInteger(), createInteger(), "After setTarget(Integer.valueOf(12345)), getTarget() should return the Integer object with value 12345."));
    }

    /**
     * Helper method that creates a single Integer instance for reuse in the arguments stream.
     */
    private static Integer createInteger() {
        return Integer.valueOf(12345);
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
        Double second = 3.14;
        jsonValue.setTarget(second);
        assertSame(second, jsonValue.getTarget(), "After resetting, getTarget() should return the new object.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSetTargetCases")
    void getTargetAfterSetTarget(Object setValue, Object expected, String description) {
        JsonValue jsonValue = new TestJsonValue();
        jsonValue.setTarget(setValue);
        if (expected == null) {
            assertNull(jsonValue.getTarget(), description);
        } else {
            assertSame(expected, jsonValue.getTarget(), description);
        }
    }
}
