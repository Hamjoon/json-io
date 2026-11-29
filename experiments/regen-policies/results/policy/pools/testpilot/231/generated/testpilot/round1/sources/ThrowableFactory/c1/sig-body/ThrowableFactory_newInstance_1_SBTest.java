package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableFactory_newInstance_1_SBTest {

    /**
     * Verify that {@link ThrowableFactory#newInstance(Class, JsonObject, Resolver)} correctly
     * builds a Throwable instance using the supplied JSON data:
     * <ul>
     *   <li>the detail message is passed to the constructor</li>
     *   <li>the cause is resolved and attached (via constructor or initCause)</li>
     *   <li>the stack‑trace array is converted and set on the created instance</li>
     * </ul>
     */
    @Test
    public void testNewInstance() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the constant field names used by ThrowableFactory
        // -----------------------------------------------------------------
        Field detailMessageField = ThrowableFactory.class.getDeclaredField("DETAIL_MESSAGE");
        Field causeField = ThrowableFactory.class.getDeclaredField("CAUSE");
        Field stackTraceField = ThrowableFactory.class.getDeclaredField("STACK_TRACE");
        detailMessageField.setAccessible(true);
        causeField.setAccessible(true);
        stackTraceField.setAccessible(true);
        String DETAIL_MESSAGE = (String) detailMessageField.get(null);
        String CAUSE = (String) causeField.get(null);
        String STACK_TRACE = (String) stackTraceField.get(null);

        // -----------------------------------------------------------------
        // 2. Prepare the JSON objects that will be fed to the factory
        // -----------------------------------------------------------------
        JsonObject jObj = Mockito.mock(JsonObject.class);
        JsonObject jsonCause = Mockito.mock(JsonObject.class);
        JsonObject stackJson = Mockito.mock(JsonObject.class);

        // Message
        when(jObj.get(DETAIL_MESSAGE)).thenReturn("my test message");

        // Cause
        when(jObj.get(CAUSE)).thenReturn(jsonCause);
        when(jsonCause.getType()).thenReturn(RuntimeException.class);
        RuntimeException expectedCause = new RuntimeException("inner cause");
        // Resolver will turn the jsonCause into the RuntimeException above
        Resolver resolver = Mockito.mock(Resolver.class);
        when(resolver.toJavaObjects(jsonCause, RuntimeException.class)).thenReturn(expectedCause);

        // Stack trace (single element)
        when(jObj.get(STACK_TRACE)).thenReturn(new Object[]{stackJson});
        StackTraceElement expectedElement = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);
        when(resolver.toJavaObjects(stackJson, StackTraceElement.class)).thenReturn(expectedElement);

        // The resolver must also be able to supply a Converter for ClassUtilities.
        // The actual type is irrelevant for this test – a simple mock suffices.
        when(resolver.getConverter()).thenReturn(Mockito.mock(Object.class));

        // -----------------------------------------------------------------
        // 3. Invoke the factory
        // -----------------------------------------------------------------
        ThrowableFactory factory = new ThrowableFactory();

        // Use a custom exception type that has a (String, Throwable) constructor
        class MyException extends Exception {
            MyException(String message) { super(message); }
            MyException(String message, Throwable cause) { super(message, cause); }
        }

        Object result = factory.newInstance(MyException.class, jObj, resolver);
        assertNotNull("Factory returned null", result);
        assertTrue("Result should be a MyException", result instanceof MyException);
        MyException ex = (MyException) result;

        // -----------------------------------------------------------------
        // 4. Verify the constructed Throwable
        // -----------------------------------------------------------------
        // Message
        assertEquals("my test message", ex.getMessage());

        // Cause – should be the RuntimeException we supplied
        assertSame("Cause was not set correctly", expectedCause, ex.getCause());

        // Stack trace – should contain exactly the element we supplied
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertThat(trace, arrayWithSize(1));
        assertEquals(expectedElement, trace[0]);
    }

    // Helper to avoid static import clash
    private static <T> T when(T methodCall) {
        return Mockito.when(methodCall);
    }
}
