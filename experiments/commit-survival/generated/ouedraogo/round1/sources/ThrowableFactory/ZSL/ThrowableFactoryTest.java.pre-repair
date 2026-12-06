package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Helper method to create a JsonReader whose internal Resolver can be reused for all tests.
     */
    private static Resolver getResolver() {
        // An empty JSON document is sufficient – we only need the internal Resolver instance.
        JsonReader reader = new JsonReader(new ByteArrayInputStream("{}".getBytes()), new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Builds a JsonObject that mimics the structure expected by {@link ThrowableFactory#newInstance}.
     *
     * @param message   the value for the "detailMessage" field (may be {@code null})
     * @param causeObj  a JsonObject representing the cause (may be {@code null})
     * @param stackObjs an array of JsonObject representing stack‑trace elements (may be {@code null})
     * @return a JsonObject ready to be passed to the factory
     */
    private static JsonObject buildThrowableJson(String message, JsonObject causeObj, Object[] stackObjs) {
        JsonObject root = new JsonObject();
        if (message != null) {
            root.put("detailMessage", message);
        }
        if (causeObj != null) {
            root.put("cause", causeObj);
        }
        if (stackObjs != null) {
            root.put("stackTrace", stackObjs);
        }
        return root;
    }

    /**
     * Creates a JsonObject that represents a Throwable of the given type with the supplied message.
     *
     * @param type    fully‑qualified class name of the Throwable (e.g. "java.lang.Exception")
     * @param message the detail message for the Throwable
     * @return a JsonObject that the Resolver can turn into a Throwable instance
     */
    private static JsonObject buildCauseJson(String type, String message) {
        JsonObject cause = new JsonObject();
        cause.put("$type", type);
        if (message != null) {
            cause.put("detailMessage", message);
        }
        return cause;
    }

    /**
     * Creates a JsonObject that represents a StackTraceElement.
     *
     * @param className  the class name
     * @param methodName the method name
     * @param fileName   the file name (may be {@code null})
     * @param lineNumber the line number
     * @return a JsonObject suitable for conversion to {@link StackTraceElement}
     */
    private static JsonObject buildStackTraceElementJson(String className,
                                                          String methodName,
                                                          String fileName,
                                                          int lineNumber) {
        JsonObject ste = new JsonObject();
        ste.put("$type", "java.lang.StackTraceElement");
        ste.put("className", className);
        ste.put("methodName", methodName);
        ste.put("fileName", fileName);
        ste.put("lineNumber", lineNumber);
        return ste;
    }

    @Test
    public void testNewInstance_WithMessageCauseAndStackTrace() {
        Resolver resolver = getResolver();

        // Build cause JsonObject (java.lang.Exception with its own message)
        JsonObject causeJson = buildCauseJson("java.lang.Exception", "Root cause message");

        // Build two stack‑trace elements
        JsonObject ste1 = buildStackTraceElementJson("com.example.Foo", "doSomething", "Foo.java", 10);
        JsonObject ste2 = buildStackTraceElementJson("com.example.Bar", "run", "Bar.java", 20);
        Object[] stackArray = new Object[]{ste1, ste2};

        // Build the main Throwable JsonObject (java.lang.RuntimeException)
        JsonObject root = buildThrowableJson("Top level message", causeJson, stackArray);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, root, resolver);

        assertTrue("Result should be a RuntimeException", result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Verify message
        assertEquals("Top level message", ex.getMessage());

        // Verify cause
        Throwable cause = ex.getCause();
        assertNotNull("Cause should not be null", cause);
        assertTrue("Cause should be an Exception", cause instanceof Exception);
        assertEquals("Root cause message", cause.getMessage());

        // Verify stack trace
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull("Stack trace should not be null", trace);
        assertEquals(2, trace.length);
        assertEquals("com.example.Foo", trace[0].getClassName());
        assertEquals("doSomething", trace[0].getMethodName());
        assertEquals("Foo.java", trace[0].getFileName());
        assertEquals(10, trace[0].getLineNumber());

        assertEquals("com.example.Bar", trace[1].getClassName());
        assertEquals("run", trace[1].getMethodName());
        assertEquals("Bar.java", trace[1].getFileName());
        assertEquals(20, trace[1].getLineNumber());
    }

    @Test
    public void testNewInstance_OnlyStackTrace_NoMessageNoCause() {
        Resolver resolver = getResolver();

        // Build a single stack‑trace element and also include a null entry to test null handling
        JsonObject ste = buildStackTraceElementJson("org.sample.Test", "execute", null, 42);
        Object[] stackArray = new Object[]{ste, null};

        JsonObject root = buildThrowableJson(null, null, stackArray);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(IllegalArgumentException.class, root, resolver);

        assertTrue(result instanceof IllegalArgumentException);
        IllegalArgumentException iae = (IllegalArgumentException) result;

        // No message should be set
        assertNull("Message should be null when not supplied", iae.getMessage());

        // No cause should be set
        assertNull("Cause should be null when not supplied", iae.getCause());

        // Stack trace should contain the element and a null entry (null is ignored by setStackTrace)
        StackTraceElement[] trace = iae.getStackTrace();
        assertNotNull(trace);
        assertEquals(2, trace.length);
        assertEquals("org.sample.Test", trace[0].getClassName());
        assertEquals("execute", trace[0].getMethodName());
        assertNull(trace[0].getFileName());
        assertEquals(42, trace[0].getLineNumber());

        // The second element should be null (setStackTrace accepts null entries)
        assertNull("Second stack‑trace element should be null", trace[1]);
    }

    @Test
    public void testInitCauseOnlyWhenConstructorDoesNotSetCause() {
        Resolver resolver = getResolver();

        // Use a Throwable type that has a constructor (String, Throwable) – IllegalStateException fits
        JsonObject causeJson = buildCauseJson("java.lang.Exception", "Underlying cause");
        JsonObject root = buildThrowableJson("Message for IllegalStateException", causeJson, null);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(IllegalStateException.class, root, resolver);

        assertTrue(result instanceof IllegalStateException);
        IllegalStateException ise = (IllegalStateException) result;

        // The IllegalStateException(String, Throwable) constructor should have been chosen,
        // therefore the cause will already be set and initCause() must NOT be called again.
        assertEquals("Message for IllegalStateException", ise.getMessage());
        assertNotNull("Cause should be present", ise.getCause());
        assertEquals("Underlying cause", ise.getCause().getMessage());
    }

    @Test
    public void testIsObjectFinal_ReturnsFalse() {
        ThrowableFactory factory = new ThrowableFactory();
        assertFalse("ThrowableFactory.isObjectFinal() should return false", factory.isObjectFinal());
    }
}
