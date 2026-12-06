package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Helper creates a JsonObject that mimics the JSON structure expected by ThrowableFactory.
     */
    private JsonObject makeThrowableJson(String message, JsonObject cause, Object[] stackTrace) {
        JsonObject obj = new JsonObject();
        obj.put("detailMessage", message);
        if (cause != null) {
            obj.put("cause", cause);
        }
        if (stackTrace != null) {
            obj.put("stackTrace", stackTrace);
        }
        return obj;
    }

    /**
     * Helper creates a JsonObject that represents a Throwable (or subclass) for the resolver.
     * The resolver used by JsonReader recognises the special key "$type" to determine the concrete class.
     */
    private JsonObject makeCauseJson(String className, String message) {
        JsonObject cause = new JsonObject();
        cause.put("$type", className);
        cause.put("detailMessage", message);
        // No nested cause or stack trace for simplicity
        return cause;
    }

    /**
     * Simple custom exception that only defines a (String) constructor.
     * This allows the factory to fall‑back to initCause().
     */
    public static class SimpleException extends Exception {
        public SimpleException(String message) {
            super(message);
        }
    }

    /**
     * Obtain a concrete Resolver instance from a JsonReader.
     */
    private Resolver getResolver() {
        // JsonReader with default options creates a concrete Resolver implementation.
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testNullDetailMessageIsConvertedToEmptyString() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        JsonObject json = makeThrowableJson(null, null, null);
        Object result = factory.newInstance(IllegalArgumentException.class, json, resolver);
        assertTrue(result instanceof IllegalArgumentException);
        IllegalArgumentException ex = (IllegalArgumentException) result;

        // According to the implementation a null message should become an empty string
        assertEquals("", ex.getMessage());
    }

    @Test
    public void testNonNullDetailMessageIsPreserved() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        String msg = "something went wrong";
        JsonObject json = makeThrowableJson(msg, null, null);
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        assertEquals(msg, ex.getMessage());
    }

    @Test
    public void testCauseIsSetWhenConstructorAcceptsCause() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Build a cause JSON that resolves to IllegalArgumentException with message "inner"
        JsonObject causeJson = makeCauseJson(IllegalArgumentException.class.getName(), "inner");
        JsonObject json = makeThrowableJson("outer", causeJson, null);

        Object result = factory.newInstance(IllegalArgumentException.class, json, resolver);
        assertTrue(result instanceof IllegalArgumentException);
        IllegalArgumentException outer = (IllegalArgumentException) result;

        // The outer exception should have the inner as its cause
        Throwable inner = outer.getCause();
        assertNotNull(inner);
        assertTrue(inner instanceof IllegalArgumentException);
        assertEquals("inner", inner.getMessage());

        // Because the constructor (String, Throwable) was used, initCause() must not have been called again
        // The cause should already be set by the constructor; the test above confirms that.
    }

    @Test
    public void testCauseIsSetViaInitCauseWhenConstructorDoesNotAcceptCause() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Use our SimpleException which only has a (String) ctor
        JsonObject causeJson = makeCauseJson(RuntimeException.class.getName(), "inner simple");
        JsonObject json = makeThrowableJson("outer simple", causeJson, null);

        Object result = factory.newInstance(SimpleException.class, json, resolver);
        assertTrue(result instanceof SimpleException);
        SimpleException outer = (SimpleException) result;

        // The outer exception should have its cause set via initCause()
        Throwable inner = outer.getCause();
        assertNotNull(inner);
        assertTrue(inner instanceof RuntimeException);
        assertEquals("inner simple", inner.getMessage());
    }

    @Test
    public void testEmptyStackTraceArrayIsApplied() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Empty stack trace
        Object[] emptyStack = new Object[0];
        JsonObject json = makeThrowableJson("msg with empty stack", null, emptyStack);

        Object result = factory.newInstance(Exception.class, json, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;

        // Verify that the stack trace length is zero (i.e., the empty array was applied)
        assertNotNull(ex.getStackTrace());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    public void testStackTraceWithSingleElementIsApplied() {
        Resolver resolver = getResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Build a JsonObject that represents a StackTraceElement.
        // The resolver expects the standard fields of StackTraceElement.
        JsonObject steJson = new JsonObject();
        steJson.put("declaringClass", "com.example.Foo");
        steJson.put("methodName", "bar");
        steJson.put("fileName", "Foo.java");
        steJson.put("lineNumber", 42);

        Object[] stack = new Object[]{steJson};
        JsonObject json = makeThrowableJson("msg with stack", null, stack);

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        StackTraceElement element = trace[0];
        assertEquals("com.example.Foo", element.getClassName());
        assertEquals("bar", element.getMethodName());
        assertEquals("Foo.java", element.getFileName());
        assertEquals(42, element.getLineNumber());
    }
}
