package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableFactory_newInstance_1_SBTest {

    /**
     * Verify that {@link ThrowableFactory#newInstance(Class, JsonObject, Resolver)} correctly
     * builds a {@link Throwable} using the supplied JSON data:
     * <ul>
     *   <li>detail message is passed to the constructor</li>
     *   <li>cause is resolved and either passed to the constructor or set via {@code initCause}</li>
     *   <li>stack‑trace elements are resolved and applied</li>
     * </ul>
     */
    @Test
    public void testNewInstance() {
        // ----- arrange -------------------------------------------------------
        // a mock Resolver that will translate JsonObjects into real Java objects
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getConverter()).thenReturn(null); // not needed for this test

        // ----- JSON representing the Throwable -------------------------------
        JsonObject jObj = new JsonObject();

        // 1. detail message (field name matches the one used inside ThrowableFactory)
        jObj.put("detailMessage", "boom!");

        // 2. cause JSON object – we mock it so that getJavaType() returns RuntimeException.class
        JsonObject causeJson = Mockito.mock(JsonObject.class);
        Mockito.<Class<?>>when(causeJson.getJavaType()).thenReturn(RuntimeException.class);
        jObj.put("cause", causeJson);

        // 3. stack‑trace JSON array (single element for simplicity)
        JsonObject stackJson = Mockito.mock(JsonObject.class);
        Object[] stackArray = new Object[]{stackJson};
        jObj.put("stackTrace", stackArray);

        // ----- stub resolver behaviour ----------------------------------------
        RuntimeException expectedCause = new RuntimeException("inner cause");
        Mockito.when(resolver.toJavaObjects(causeJson, RuntimeException.class))
               .thenReturn(expectedCause);

        StackTraceElement expectedElement = new StackTraceElement(
                "com.example.Foo", "bar", "Foo.java", 42);
        Mockito.when(resolver.toJavaObjects(stackJson, StackTraceElement.class))
               .thenReturn(expectedElement);

        // ----- act ------------------------------------------------------------
        // Use a custom exception that only has a (String) constructor so that
        // the factory must call initCause() after construction.
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(MyException.class, jObj, resolver);

        // ----- assert ---------------------------------------------------------
        assertThat(result, instanceOf(MyException.class));
        MyException ex = (MyException) result;

        // message should be the one we supplied
        assertEquals("boom!", ex.getMessage());

        // cause should be the RuntimeException we stubbed
        assertSame(expectedCause, ex.getCause());

        // stack trace should contain the element we supplied
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertThat(trace.length, is(1));
        assertSame(expectedElement, trace[0]);
    }

    /** Simple exception with only a (String) constructor – forces initCause path. */
    public static class MyException extends Exception {
        public MyException(String message) {
            super(message);
        }
    }
}
