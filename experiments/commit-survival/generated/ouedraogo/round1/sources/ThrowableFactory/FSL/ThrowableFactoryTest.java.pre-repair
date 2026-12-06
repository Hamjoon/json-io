package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Helper that creates a Resolver that is fully functional for the tests.
     * JsonReader builds a concrete Resolver implementation internally, so we can
     * obtain one from a fresh JsonReader instance.
     */
    private static Resolver getResolver() {
        // JsonReader has a constructor that accepts a ReadOptions instance.
        // ReadOptions has a public no‑arg constructor in the library.
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Builds a JsonObject that represents a StackTraceElement.
     */
    private static JsonObject createStackTraceElementObject(String className,
                                                             String methodName,
                                                             String fileName,
                                                             int lineNumber) {
        JsonObject ste = new JsonObject();
        ste.put("className", className);
        ste.put("methodName", methodName);
        ste.put("fileName", fileName);
        ste.put("lineNumber", lineNumber);
        return ste;
    }

    @Test
    public void testCreateThrowableWithMessageOnly() {
        Resolver resolver = getResolver();

        JsonObject json = new JsonObject();
        json.put("detailMessage", "simple message");

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("simple message", ex.getMessage());
        assertNull("Cause should be null when not supplied", ex.getCause());
        assertNotNull("Stack trace must never be null", ex.getStackTrace());
    }

    @Test
    public void testCreateThrowableWithMessageAndCause() {
        Resolver resolver = getResolver();

        // Build cause JSON
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "inner cause");

        // Build main exception JSON
        JsonObject json = new JsonObject();
        json.put("detailMessage", "outer message");
        json.put("cause", causeJson);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Verify outer message
        assertEquals("outer message", ex.getMessage());

        // Verify cause was created and attached
        Throwable cause = ex.getCause();
        assertNotNull("Cause must be present", cause);
        assertEquals("inner cause", cause.getMessage());
    }

    @Test
    public void testCreateThrowableWithOnlyCause() {
        Resolver resolver = getResolver();

        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "stand‑alone cause");

        JsonObject json = new JsonObject();
        json.put("cause", causeJson);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // No message supplied
        assertNull("Message should be null when not supplied", ex.getMessage());

        // Cause should be attached via initCause (because the constructor used has no cause argument)
        assertNotNull("Cause must be present", ex.getCause());
        assertEquals("stand‑alone cause", ex.getCause().getMessage());
    }

    @Test
    public void testCreateThrowableWithStackTrace() {
        Resolver resolver = getResolver();

        // Build a single StackTraceElement JSON representation
        JsonObject steJson = createStackTraceElementObject(
                "com.example.TestClass",
                "testMethod",
                "TestClass.java",
                42
        );

        // Stack trace array – the factory expects an Object[] where each entry is a JsonObject
        Object[] stackTraceArray = new Object[]{steJson};

        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg with stack");
        json.put("stackTrace", stackTraceArray);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Verify message
        assertEquals("msg with stack", ex.getMessage());

        // Verify stack trace elements
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        StackTraceElement element = trace[0];
        assertEquals("com.example.TestClass", element.getClassName());
        assertEquals("testMethod", element.getMethodName());
        assertEquals("TestClass.java", element.getFileName());
        assertEquals(42, element.getLineNumber());
    }

    @Test
    public void testCreateThrowableWithNullStackTraceElement() {
        Resolver resolver = getResolver();

        // Stack trace array containing a null entry
        Object[] stackTraceArray = new Object[]{null};

        JsonObject json = new JsonObject();
        json.put("detailMessage", "null stack element");
        json.put("stackTrace", stackTraceArray);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Verify that the resulting stack trace contains a single null element (converted to a null entry)
        StackTraceElement[] trace = ex.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        assertNull(trace[0]);
    }

    @Test
    public void testCreateThrowableWithNoMessageNoCause() {
        Resolver resolver = getResolver();

        JsonObject json = new JsonObject(); // empty object

        // Use a Throwable subclass that has a public no‑arg constructor
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(IllegalStateException.class, json, resolver);

        assertTrue(result instanceof IllegalStateException);
        IllegalStateException ex = (IllegalStateException) result;

        // Both message and cause should be null
        assertNull(ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testIsObjectFinalReturnsFalse() {
        ThrowableFactory factory = new ThrowableFactory();
        assertFalse("isObjectFinal should return false for ThrowableFactory", factory.isObjectFinal());
    }
}
