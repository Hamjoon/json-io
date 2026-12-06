package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    private ThrowableFactory factory;
    private Resolver resolver;

    @Before
    public void setUp() {
        // Use the default resolver that JsonReader creates.
        JsonReader reader = new JsonReader(new ReadOptions());
        this.resolver = reader.getResolver();
        this.factory = new ThrowableFactory();
    }

    /**
     * Verify that a null {@code detailMessage} is converted to an empty string.
     */
    @Test
    public void testNullDetailMessageIsConvertedToEmptyString() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", null); // explicit null

        // No cause, no stack trace
        Throwable t = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);

        assertEquals("The message should be an empty string when the JSON value is null",
                "", t.getMessage());
        assertNull("Cause should be null when not supplied", t.getCause());
        assertEquals("Stack trace should be empty by default", 0, t.getStackTrace().length);
    }

    /**
     * Verify that a normal message is passed through unchanged and that a supplied
     * cause (represented as a JsonObject) is correctly materialised and attached.
     */
    @Test
    public void testMessageAndCauseAreHandledCorrectly() {
        // Build the JSON representation of the inner exception (the cause)
        JsonObject causeJson = new JsonObject();
        causeJson.put("$type", "java.lang.IllegalArgumentException");
        causeJson.put("detailMessage", "inner cause message");

        // Build the outer exception JSON
        JsonObject json = new JsonObject();
        json.put("detailMessage", "outer exception message");
        json.put("cause", causeJson);

        Throwable outer = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);

        // Verify outer exception
        assertEquals("outer exception message", outer.getMessage());

        // Verify the cause was deserialized and attached
        Throwable cause = outer.getCause();
        assertNotNull("Cause should have been deserialized", cause);
        assertTrue("Cause should be an IllegalArgumentException", cause instanceof IllegalArgumentException);
        assertEquals("inner cause message", cause.getMessage());
    }

    /**
     * Verify that a supplied stackTrace array is correctly transformed into a
     * {@code StackTraceElement[]} and attached to the created Throwable.
     * The test includes a {@code null} element to exercise the null‑handling path.
     */
    @Test
    public void testStackTraceIsSetCorrectly() {
        // First element is null
        Object[] stackArray = new Object[2];
        stackArray[0] = null;

        // Second element is a JsonObject that represents a StackTraceElement
        JsonObject elementJson = new JsonObject();
        elementJson.put("$type", "java.lang.StackTraceElement");
        elementJson.put("className", "com.example.MyClass");
        elementJson.put("methodName", "myMethod");
        elementJson.put("fileName", "MyClass.java");
        elementJson.put("lineNumber", 123);
        stackArray[1] = elementJson;

        JsonObject json = new JsonObject();
        json.put("detailMessage", "exception with stack trace");
        json.put("stackTrace", stackArray);

        Throwable t = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);
        StackTraceElement[] trace = t.getStackTrace();

        assertNotNull("Stack trace should not be null", trace);
        assertEquals("Stack trace length should match input array length", 2, trace.length);
        assertNull("First stack trace element should be null as supplied", trace[0]);

        StackTraceElement elem = trace[1];
        assertEquals("com.example.MyClass", elem.getClassName());
        assertEquals("myMethod", elem.getMethodName());
        assertEquals("MyClass.java", elem.getFileName());
        assertEquals(123, elem.getLineNumber());
    }

    /**
     * Verify that when both a cause and a stack trace are supplied, all
     * information is correctly populated on the resulting Throwable.
     */
    @Test
    public void testCauseAndStackTraceTogether() {
        // Cause JSON
        JsonObject causeJson = new JsonObject();
        causeJson.put("$type", "java.lang.IllegalStateException");
        causeJson.put("detailMessage", "cause message");

        // Stack trace JSON (single element)
        JsonObject steJson = new JsonObject();
        steJson.put("$type", "java.lang.StackTraceElement");
        steJson.put("className", "org.sample.SampleClass");
        steJson.put("methodName", "sampleMethod");
        steJson.put("fileName", "SampleClass.java");
        steJson.put("lineNumber", 77);
        Object[] stackArray = new Object[]{ steJson };

        // Outer exception JSON
        JsonObject json = new JsonObject();
        json.put("detailMessage", "outer message");
        json.put("cause", causeJson);
        json.put("stackTrace", stackArray);

        Throwable result = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);

        // Verify message and cause
        assertEquals("outer message", result.getMessage());
        assertNotNull(result.getCause());
        assertTrue(result.getCause() instanceof IllegalStateException);
        assertEquals("cause message", result.getCause().getMessage());

        // Verify stack trace
        StackTraceElement[] trace = result.getStackTrace();
        assertEquals(1, trace.length);
        StackTraceElement elem = trace[0];
        assertEquals("org.sample.SampleClass", elem.getClassName());
        assertEquals("sampleMethod", elem.getMethodName());
        assertEquals("SampleClass.java", elem.getFileName());
        assertEquals(77, elem.getLineNumber());
    }
}
