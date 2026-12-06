package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /** Helper that creates a JsonObject and populates it with the supplied key/value pairs. */
    private JsonObject jsonObject(Object... keyValues) {
        JsonObject obj = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            obj.put(keyValues[i], keyValues[i + 1]);
        }
        return obj;
    }

    /** Obtain a ready‑to‑use Resolver from the library (the default implementation used by JsonReader). */
    private Resolver defaultResolver() {
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testMessageOnly() {
        // {"detailMessage":"my message"}
        JsonObject jObj = jsonObject("detailMessage", "my message");

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        assertEquals("my message", ex.getMessage());
        assertNull("Cause must be null when not supplied", ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    public void testNullMessageConvertedToEmptyString() {
        // {"detailMessage":null}
        JsonObject jObj = jsonObject("detailMessage", null);

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        // The factory converts a null message to an empty string before calling the constructor.
        assertEquals("", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testCausePropagation() {
        // Cause JsonObject: {"detailMessage":"inner"}
        JsonObject causeObj = jsonObject("detailMessage", "inner");

        // Main JsonObject with cause: {"detailMessage":"outer","cause":causeObj}
        JsonObject jObj = jsonObject(
                "detailMessage", "outer",
                "cause", causeObj
        );

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        assertEquals("outer", ex.getMessage());
        assertNotNull("Cause should have been created", ex.getCause());
        assertEquals("inner", ex.getCause().getMessage());
    }

    @Test
    public void testStackTracePropagation() {
        // Build a JsonObject that represents a single StackTraceElement
        JsonObject ste = jsonObject(
                "declaringClass", "com.example.MyClass",
                "methodName", "myMethod",
                "fileName", "MyClass.java",
                "lineNumber", 42
        );

        // StackTrace array – the factory expects an Object[] stored under the key "stackTrace"
        Object[] stackArray = new Object[]{ste};

        // Main JsonObject with a stack trace
        JsonObject jObj = jsonObject(
                "detailMessage", "with stack",
                "stackTrace", stackArray
        );

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        assertEquals("with stack", ex.getMessage());

        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        assertEquals("com.example.MyClass", trace[0].getClassName());
        assertEquals("myMethod", trace[0].getMethodName());
        assertEquals("MyClass.java", trace[0].getFileName());
        assertEquals(42, trace[0].getLineNumber());
    }

    @Test
    public void testNullCauseAndStackTrace() {
        // {"detailMessage":"only message","cause":null,"stackTrace":null}
        JsonObject jObj = jsonObject(
                "detailMessage", "only message",
                "cause", null,
                "stackTrace", null
        );

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        assertEquals("only message", ex.getMessage());
        assertNull("Cause should be null when JSON supplies null", ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    /**
     * Verify that a custom {@link Throwable} subclass that only provides a (String) constructor
     * still receives the cause via {@code initCause} when the factory supplies a non‑null cause.
     */
    public static class SimpleThrowable extends Throwable {
        public SimpleThrowable(String message) {
            super(message);
        }
    }

    @Test
    public void testInitCauseWhenConstructorDoesNotAcceptCause() {
        // Cause object
        JsonObject causeObj = jsonObject("detailMessage", "inner cause");

        // Main object
        JsonObject jObj = jsonObject(
                "detailMessage", "outer message",
                "cause", causeObj
        );

        Resolver resolver = defaultResolver();
        ThrowableFactory factory = new ThrowableFactory();

        SimpleThrowable t = (SimpleThrowable) factory.newInstance(SimpleThrowable.class, jObj, resolver);

        assertEquals("outer message", t.getMessage());
        // The constructor of SimpleThrowable does not set a cause, so the factory must call initCause.
        assertNotNull("Cause must have been set via initCause", t.getCause());
        assertEquals("inner cause", t.getCause().getMessage());
    }
}
