package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Helper method to obtain a Resolver instance from a JsonReader.
     * The JsonReader constructor that accepts {@link ReadOptions} creates an internal
     * resolver that is capable of converting simple {@link JsonObject}s into Java
     * objects (including {@link Throwable}s and {@link StackTraceElement}s).
     */
    private Resolver getResolver() {
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Verify that a non‑null {@code detailMessage} value is passed unchanged to the
     * constructed {@link Throwable}.
     */
    @Test
    public void testMessageIsPreserved() throws Exception {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "boom!");

        Resolver resolver = getResolver();

        ThrowableFactory factory = new ThrowableFactory();
        IllegalArgumentException ex = (IllegalArgumentException) factory.newInstance(
                IllegalArgumentException.class, json, resolver);

        assertEquals("boom!", ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    /**
     * When {@code detailMessage} is {@code null} the factory converts it to an empty
     * string before invoking the constructor.  This test confirms that behaviour.
     */
    @Test
    public void testNullMessageConvertedToEmptyString() throws Exception {
        JsonObject json = new JsonObject();
        json.put("detailMessage", null);   // explicit null

        Resolver resolver = getResolver();

        ThrowableFactory factory = new ThrowableFactory();
        IllegalArgumentException ex = (IllegalArgumentException) factory.newInstance(
                IllegalArgumentException.class, json, resolver);

        assertEquals("", ex.getMessage());
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    /**
     * Ensure that a supplied {@code stackTrace} array is converted into
     * {@link StackTraceElement}s and attached to the created {@link Throwable}.
     */
    @Test
    public void testStackTraceIsConvertedAndSet() throws Exception {
        // Build a single stack‑trace element as a JsonObject
        JsonObject element = new JsonObject();
        element.put("className", "com.example.MyClass");
        element.put("methodName", "myMethod");
        element.put("fileName", "MyClass.java");
        element.put("lineNumber", 123);

        // The outer JSON object contains the message and the stackTrace array
        JsonObject json = new JsonObject();
        json.put("detailMessage", "oops");
        json.put("stackTrace", new Object[] { element });

        Resolver resolver = getResolver();

        ThrowableFactory factory = new ThrowableFactory();
        IllegalArgumentException ex = (IllegalArgumentException) factory.newInstance(
                IllegalArgumentException.class, json, resolver);

        assertEquals("oops", ex.getMessage());

        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        StackTraceElement ste = trace[0];
        assertEquals("com.example.MyClass", ste.getClassName());
        assertEquals("myMethod", ste.getMethodName());
        assertEquals("MyClass.java", ste.getFileName());
        assertEquals(123, ste.getLineNumber());
    }

    /**
     * Verify that when a {@code cause} object is present the factory creates the
     * cause via the resolver and attaches it to the newly created {@link Throwable}
     * using {@link Throwable#initCause(Throwable)}.
     *
     * The cause is represented as a simple {@link JsonObject} that contains its own
     * {@code detailMessage}.  The resolver supplied by {@link JsonReader} knows how
     * to turn this into an {@link Exception}.
     */
    @Test
    public void testCauseIsCreatedAndAttached() throws Exception {
        // Cause JSON object
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "root cause");

        // Main JSON object includes the cause under the key "cause"
        JsonObject json = new JsonObject();
        json.put("detailMessage", "wrapper");
        json.put("cause", causeJson);

        Resolver resolver = getResolver();

        ThrowableFactory factory = new ThrowableFactory();
        IllegalArgumentException wrapper = (IllegalArgumentException) factory.newInstance(
                IllegalArgumentException.class, json, resolver);

        assertEquals("wrapper", wrapper.getMessage());

        Throwable cause = wrapper.getCause();
        assertNotNull("Cause should be attached", cause);
        assertEquals("root cause", cause.getMessage());
        assertTrue("Cause should be an instance of Exception", cause instanceof Exception);
    }

    /**
     * Confirm that when the underlying {@link Throwable} constructor does not
     * accept a {@code cause} argument (e.g., {@link NullPointerException}), the
     * factory still attaches the cause via {@code initCause}.
     */
    @Test
    public void testInitCauseUsedWhenConstructorLacksCauseParameter() throws Exception {
        // Cause JSON object
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "inner");

        // Main JSON object includes the cause
        JsonObject json = new JsonObject();
        json.put("detailMessage", "outer");
        json.put("cause", causeJson);

        Resolver resolver = getResolver();

        ThrowableFactory factory = new ThrowableFactory();
        NullPointerException npe = (NullPointerException) factory.newInstance(
                NullPointerException.class, json, resolver);

        assertEquals("outer", npe.getMessage());

        Throwable cause = npe.getCause();
        assertNotNull(cause);
        assertEquals("inner", cause.getMessage());
    }
}
