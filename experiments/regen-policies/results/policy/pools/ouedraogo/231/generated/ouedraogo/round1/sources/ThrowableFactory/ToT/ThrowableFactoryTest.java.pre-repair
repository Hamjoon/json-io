package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Minimal concrete Resolver needed for the tests.  It only implements the abstract
     * methods with no‑op bodies and provides a tiny {@code toJavaObjects} implementation
     * that knows how to turn the JSON structures used in the tests into real Java
     * objects (Throwable and StackTraceElement).
     */
    private static class SimpleResolver extends Resolver {
        public SimpleResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for test
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        /**
         * Very small conversion logic required by {@link ThrowableFactory}.
         *
         * @param rootObj the JSON representation
         * @param rootType the desired target type
         * @param <T> generic return type
         * @return a concrete object matching {@code rootType}
         */
        @SuppressWarnings("unchecked")
        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            if (rootObj == null) {
                return null;
            }
            // Convert a JSON object that represents a Throwable into an IllegalArgumentException
            if (rootType == Throwable.class) {
                // The test JSON does not carry a specific type; we simply return a known Throwable.
                return (T) new IllegalArgumentException("cause from json");
            }

            // Convert a JSON object that represents a StackTraceElement
            if (rootType == StackTraceElement.class) {
                String className = (String) rootObj.get("className");
                String methodName = (String) rootObj.get("methodName");
                String fileName = (String) rootObj.get("fileName");
                Number lineNumberNum = (Number) rootObj.get("lineNumber");
                int lineNumber = lineNumberNum != null ? lineNumberNum.intValue() : -1;
                return (T) new StackTraceElement(className, methodName, fileName, lineNumber);
            }

            // Fallback – not needed for the current tests
            return null;
        }
    }

    /**
     * Helper that creates a {@link JsonObject} with the required fields for a Throwable.
     *
     * @param message the value for "detailMessage" (may be {@code null})
     * @param causeJsonObject the JSON representation of the cause (may be {@code null})
     * @param stackTraceArray an array of {@link JsonObject} representing the stack trace (may be {@code null})
     * @return a populated {@link JsonObject}
     */
    private JsonObject buildThrowableJson(String message, JsonObject causeJsonObject, Object[] stackTraceArray) {
        JsonObject json = new JsonObject();
        json.put("detailMessage", message);
        json.put("cause", causeJsonObject);
        json.put("stackTrace", stackTraceArray);
        return json;
    }

    /**
     * Helper that builds a JSON representation of a single {@link StackTraceElement}.
     */
    private JsonObject buildStackTraceElementJson(String className, String methodName, String fileName, int lineNumber) {
        JsonObject element = new JsonObject();
        element.put("className", className);
        element.put("methodName", methodName);
        element.put("fileName", fileName);
        element.put("lineNumber", lineNumber);
        return element;
    }

    @Test
    public void testMessageOnly_NoCauseNoStackTrace() {
        // Arrange
        JsonObject json = buildThrowableJson("my message", null, null);
        SimpleResolver resolver = new SimpleResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        Object result = factory.newInstance(Exception.class, json, resolver);

        // Assert
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("my message", ex.getMessage());
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    public void testNullMessageConvertedToEmptyString() {
        // Arrange: the JSON contains a null for detailMessage
        JsonObject json = buildThrowableJson(null, null, null);
        SimpleResolver resolver = new SimpleResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("", ex.getMessage()); // null must be converted to empty string
    }

    @Test
    public void testCauseIsConvertedAndInitCauseIsCalled() {
        // Arrange: a non‑null cause JsonObject; the resolver will turn it into an IllegalArgumentException
        JsonObject causeJson = new JsonObject(); // content is irrelevant for SimpleResolver
        JsonObject json = buildThrowableJson("outer exception", causeJson, null);
        SimpleResolver resolver = new SimpleResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        Object result = factory.newInstance(Exception.class, json, resolver);

        // Assert
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("outer exception", ex.getMessage());

        // The cause should be the IllegalArgumentException created by SimpleResolver
        Throwable cause = ex.getCause();
        assertNotNull(cause);
        assertTrue(cause instanceof IllegalArgumentException);
        assertEquals("cause from json", cause.getMessage());

        // The factory should have called initCause because the Throwable constructor used
        // only the message argument.
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testStackTraceIsRecreatedFromJson() {
        // Arrange: build two stack‑trace elements, the second one being null
        JsonObject element1 = buildStackTraceElementJson("com.example.Foo", "doIt", "Foo.java", 42);
        JsonObject element2 = null; // test handling of a null entry inside the array
        JsonObject element3 = buildStackTraceElementJson("com.example.Bar", "run", "Bar.java", 10);

        Object[] stackArray = new Object[]{element1, element2, element3};

        JsonObject json = buildThrowableJson("exception with stack", null, stackArray);
        SimpleResolver resolver = new SimpleResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        Object result = factory.newInstance(Exception.class, json, resolver);

        // Assert
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        StackTraceElement[] trace = ex.getStackTrace();

        // Verify length matches the array length
        assertEquals(3, trace.length);

        // First element should match the data we supplied
        assertEquals("com.example.Foo", trace[0].getClassName());
        assertEquals("doIt", trace[0].getMethodName());
        assertEquals("Foo.java", trace[0].getFileName());
        assertEquals(42, trace[0].getLineNumber());

        // Second element was null in JSON, so it must be null in the resulting array
        assertNull(trace[1]);

        // Third element verification
        assertEquals("com.example.Bar", trace[2].getClassName());
        assertEquals("run", trace[2].getMethodName());
        assertEquals("Bar.java", trace[2].getFileName());
        assertEquals(10, trace[2].getLineNumber());
    }

    @Test
    public void testCauseAndStackTraceTogether() {
        // Arrange: combine a cause with a stack trace
        JsonObject causeJson = new JsonObject(); // resolver will turn this into IllegalArgumentException
        JsonObject element = buildStackTraceElementJson("org.sample.Test", "testMethod", "Test.java", 99);
        Object[] stackArray = new Object[]{element};

        JsonObject json = buildThrowableJson("combined test", causeJson, stackArray);
        SimpleResolver resolver = new SimpleResolver();
        ThrowableFactory factory = new ThrowableFactory();

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Message
        assertEquals("combined test", ex.getMessage());

        // Cause
        Throwable cause = ex.getCause();
        assertNotNull(cause);
        assertTrue(cause instanceof IllegalArgumentException);
        assertEquals("cause from json", cause.getMessage());

        // Stack trace
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(1, trace.length);
        assertEquals("org.sample.Test", trace[0].getClassName());
        assertEquals("testMethod", trace[0].getMethodName());
        assertEquals("Test.java", trace[0].getFileName());
        assertEquals(99, trace[0].getLineNumber());
    }
}
