package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableFactory_newInstance_1_SBTest {

    // Simple Throwable subclass with (String, Throwable) constructor
    public static class CustomThrowable extends Exception {
        public CustomThrowable(String message) {
            super(message);
        }

        public CustomThrowable(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @Test
    public void testNewInstance() {
        // ----- Arrange -----
        // Mock the JsonObject that represents the root object
        JsonObject root = Mockito.mock(JsonObject.class);
        // Message
        Mockito.when(root.get(ThrowableFactory.DETAIL_MESSAGE)).thenReturn("test message");

        // ----- Cause -----
        JsonObject causeJson = Mockito.mock(JsonObject.class);
        // The type stored in the JSON for the cause
        Mockito.when(causeJson.getType()).thenReturn(IllegalArgumentException.class);
        // The root object should return the cause JsonObject
        Mockito.when(root.get(ThrowableFactory.CAUSE)).thenReturn(causeJson);

        // ----- Stack trace -----
        JsonObject stackElemJson = Mockito.mock(JsonObject.class);
        Object[] stackArray = new Object[]{stackElemJson};
        Mockito.when(root.get(ThrowableFactory.STACK_TRACE)).thenReturn(stackArray);

        // ----- Resolver -----
        Resolver resolver = Mockito.mock(Resolver.class);
        // Resolve the cause
        IllegalArgumentException causeThrowable = new IllegalArgumentException("inner cause");
        Mockito.when(resolver.toJavaObjects(causeJson, IllegalArgumentException.class))
                .thenReturn(causeThrowable);
        // Resolve the stack trace element
        StackTraceElement expectedElement = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);
        Mockito.when(resolver.toJavaObjects(stackElemJson, StackTraceElement.class))
                .thenReturn(expectedElement);
        // Converter (not used by ClassUtilities for this simple case)
        Mockito.when(resolver.getConverter()).thenReturn(null);

        // ----- Act -----
        Throwable result = (Throwable) new ThrowableFactory()
                .newInstance(CustomThrowable.class, root, resolver);

        // ----- Assert -----
        assertThat(result, instanceOf(CustomThrowable.class));
        assertThat(result.getMessage(), is("test message"));
        assertThat(result.getCause(), sameInstance(causeThrowable));
        assertThat(result.getStackTrace(), arrayContaining(expectedElement));
    }
}
