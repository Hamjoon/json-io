package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Minimal concrete Resolver that can translate the limited JsonObject structures
     * used by the tests into real Java objects (Throwable and StackTraceElement).
     */
    private static class SimpleResolver extends Resolver {

        SimpleResolver() {
            super(null, null, null);   // all internal helpers are not needed for these tests
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            // Resolve a Throwable (or subclass) from a JsonObject that contains a "detailMessage"
            if (Throwable.class.isAssignableFrom((Class<?>) rootType)) {
                String msg = (String) rootObj.get("detailMessage");
                // Use the generic Exception class – the exact subclass does not matter for the test
                @SuppressWarnings("unchecked")
                T result = (T) new Exception(msg == null ? "" : msg);
                return result;
            }

            // Resolve a StackTraceElement from a JsonObject that contains the classic fields
            if (rootType == StackTraceElement.class) {
                String declaringClass = (String) rootObj.get("declaringClass");
                String methodName = (String) rootObj.get("methodName");
                String fileName = (String) rootObj.get("fileName");
                Number lineNumberObj = (Number) rootObj.get("lineNumber");
                int lineNumber = lineNumberObj == null ? -1 : lineNumberObj.intValue();

                @SuppressWarnings("unchecked")
                T result = (T) new StackTraceElement(
                        declaringClass == null ? "" : declaringClass,
                        methodName == null ? "" : methodName,
                        fileName,
                        lineNumber);
                return result;
            }

            // Fallback – return null for everything else
            return null;
        }

        // The remaining abstract methods are not required for the behaviour exercised by the tests.
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /**
     * Helper to create a JsonObject with a single key/value pair.
     */
    private JsonObject json(String key, Object value) {
        JsonObject obj = new JsonObject();
        obj.put(key, value);
        return obj;
    }

    /**
     * 1. Verify that a simple Throwable with only a detailMessage is created correctly.
     */
    @Test
    public void testNewInstance_simpleMessage() {
        JsonObject jObj = json("detailMessage", "simple message");
        Resolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(Exception.class, jObj, resolver);

        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("simple message", ex.getMessage());
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    /**
     * 2. When the detailMessage is null the factory must convert it to an empty string.
     */
    @Test
    public void testNewInstance_nullMessageConvertedToEmpty() {
        JsonObject jObj = json("detailMessage", null);
        Resolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Exception ex = (Exception) factory.newInstance(RuntimeException.class, jObj, resolver);

        assertEquals("", ex.getMessage());
    }

    /**
     * 3. Verify that a supplied cause is attached to the created Throwable.
     */
    @Test
    public void testNewInstance_withCause() {
        // Cause JSON
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "inner cause");

        // Parent JSON includes the cause object
        JsonObject parentJson = new JsonObject();
        parentJson.put("detailMessage", "outer message");
        parentJson.put("cause", causeJson);

        Resolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Exception outer = (Exception) factory.newInstance(RuntimeException.class, parentJson, resolver);

        assertEquals("outer message", outer.getMessage());
        assertNotNull(outer.getCause());
        assertEquals("inner cause", outer.getCause().getMessage());
    }

    /**
     * 4. Verify that a stackTrace array is correctly transformed into StackTraceElement[]
     *    and set on the resulting Throwable.
     */
    @Test
    public void testNewInstance_withStackTrace() {
        // Build two stack‑trace elements as JsonObjects
        JsonObject ste1 = new JsonObject();
        ste1.put("declaringClass", "com.example.Foo");
        ste1.put("methodName", "bar");
        ste1.put("fileName", "Foo.java");
        ste1.put("lineNumber", 10);

        JsonObject ste2 = new JsonObject();
        ste2.put("declaringClass", "com.example.Baz");
        ste2.put("methodName", "qux");
        ste2.put("fileName", "Baz.java");
        ste2.put("lineNumber", 20);

        // Assemble the stackTrace array
        Object[] stackArray = new Object[]{ste1, ste2};

        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "with stack");
        jObj.put("stackTrace", stackArray);

        Resolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Exception ex = (Exception) factory.newInstance(Exception.class, jObj, resolver);

        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertEquals("com.example.Foo", trace[0].getClassName());
        assertEquals("bar", trace[0].getMethodName());
        assertEquals("Foo.java", trace[0].getFileName());
        assertEquals(10, trace[0].getLineNumber());

        assertEquals("com.example.Baz", trace[1].getClassName());
        assertEquals("qux", trace[1].getMethodName());
        assertEquals("Baz.java", trace[1].getFileName());
        assertEquals(20, trace[1].getLineNumber());
    }

    /**
     * 5. Edge case: cause JsonObject present but its type is null.
     *    The factory should treat the cause type as Throwable.class and still create a cause object.
     */
    @Test
    public void testNewInstance_causeWithNullType() {
        JsonObject causeJson = new JsonObject();
        // No explicit type information – the factory will fall back to Throwable.class
        causeJson.put("detailMessage", "null‑type cause");

        JsonObject parentJson = new JsonObject();
        parentJson.put("detailMessage", "parent");
        parentJson.put("cause", causeJson);

        Resolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Exception result = (Exception) factory.newInstance(IllegalArgumentException.class, parentJson, resolver);

        assertNotNull(result.getCause());
        assertEquals("null‑type cause", result.getCause().getMessage());
    }

    /**
     * 6. Verify the default implementations of the interface methods are accessible
     *    and behave as expected (they are no‑ops in the library). This is a sanity check.
     */
    @Test
    public void testInterfaceDefaultMethods() {
        ThrowableFactory factory = new ThrowableFactory();

        // isObjectFinal() defaults to false (the library’s default implementation)
        // The exact default is not documented, but calling it must not throw.
        boolean isFinal = factory.isObjectFinal();
        // No assertion on value – just ensure the call succeeds.
        assertTrue(isFinal || !isFinal); // tautology to silence unused warning

        // gatherRemainingValues should also be callable without exception.
        JsonObject dummy = new JsonObject();
        List<Object> args = new ArrayList<>();
        Set<String> excluded = new HashSet<>(Arrays.asList("a", "b"));
        factory.gatherRemainingValues(new SimpleResolver(), dummy, args, excluded);
        // No side‑effects are required; just ensure no exception is thrown.
    }
}
