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

    /* ----------------------------------------------------------------------
     *  Helper classes
     * ---------------------------------------------------------------------- */

    /**
     * Very small concrete Resolver used only for the unit‑tests of
     * {@link ThrowableFactory}.  It allows us to pre‑define the objects that
     * {@code toJavaObjects(..)} should return for a given {@link JsonObject}.
     * All other abstract methods are implemented as no‑ops because they are not
     * exercised by the factory under test.
     */
    private static class TestResolver extends Resolver {
        private final Map<JsonObject, Object> stubs = new IdentityHashMap<>();

        public TestResolver() {
            // The super‑constructor requires three arguments; they are not used by the
            // factory logic we are testing, therefore we pass {@code null}.
            super(null, null, null);
        }

        /** Register a return value for a specific JsonObject. */
        public void stub(JsonObject json, Object returnValue) {
            stubs.put(json, returnValue);
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            // Return the stubbed value if present; otherwise fall back to a generic
            // instance that matches the requested type (used for simple cases such as
            // a default cause when the test does not care about its exact value).
            if (stubs.containsKey(rootObj)) {
                @SuppressWarnings("unchecked")
                T result = (T) stubs.get(rootObj);
                return result;
            }
            if (Throwable.class.isAssignableFrom((Class<?>) rootType)) {
                @SuppressWarnings("unchecked")
                T result = (T) new Exception("default");
                return result;
            }
            return null;
        }

        /* The remaining abstract methods are not needed for these tests. */
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override protected void traverseMap(JsonObject jsonObj) {}
        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /* ----------------------------------------------------------------------
     *  Public methods of ThrowableFactory (extracted as per the specification)
     * ---------------------------------------------------------------------- */
    // 1. Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithMessageOnly() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "simple message");
        // No cause, no stackTrace
        TestResolver resolver = new TestResolver();

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("simple message", ex.getMessage());
        assertNull(ex.getCause());
        // default stack trace is non‑null; we only verify that it has not been replaced
        assertNotNull(ex.getStackTrace());
    }

    @Test
    public void testNewInstance_NullDetailMessageConvertedToEmptyString() {
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", null); // explicit null
        TestResolver resolver = new TestResolver();

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        // The factory converts null → "" before passing to the constructor
        assertEquals("", ex.getMessage());
    }

    @Test
    public void testNewInstance_WithCauseProvided_ConstructorSetsCause() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "with cause");

        // Build a cause JsonObject and stub the resolver to return a specific cause
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "inner cause");
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        TestResolver resolver = new TestResolver();
        resolver.stub(causeJson, cause);

        json.put("cause", causeJson);

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("with cause", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testNewInstance_WithCauseAndFactoryUsesInitCause() {
        // This test uses a custom Throwable subclass that does **not** have a
        // (String, Throwable) constructor, forcing the factory to call initCause().
        class SimpleThrowable extends Throwable {
            public SimpleThrowable(String message) { super(message); }
        }

        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");

        JsonObject causeJson = new JsonObject();
        NullPointerException cause = new NullPointerException("null ptr");
        TestResolver resolver = new TestResolver();
        resolver.stub(causeJson, cause);
        json.put("cause", causeJson);

        Object result = factory.newInstance(SimpleThrowable.class, json, resolver);
        assertTrue(result instanceof SimpleThrowable);
        SimpleThrowable t = (SimpleThrowable) result;
        assertEquals("msg", t.getMessage());
        // Because the constructor cannot accept the cause, the factory must have
        // called initCause() after construction.
        assertSame(cause, t.getCause());
    }

    @Test
    public void testNewInstance_WithStackTrace() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "stack test");

        // Create a JsonObject that will be converted to a StackTraceElement
        JsonObject steJson = new JsonObject();
        StackTraceElement expectedElement =
                new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);
        TestResolver resolver = new TestResolver();
        resolver.stub(steJson, expectedElement);

        // Stack trace array containing the single element
        json.put("stackTrace", new Object[]{ steJson });

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;

        // Assert
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(1, trace.length);
        assertEquals(expectedElement, trace[0]);
    }

    @Test
    public void testNewInstance_WithNullStackTraceElements() {
        // Arrange a stack trace array that contains a null entry.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "null element test");
        json.put("stackTrace", new Object[]{ null });

        TestResolver resolver = new TestResolver();

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        RuntimeException ex = (RuntimeException) result;

        // Assert – the resulting stack trace should contain a single null element.
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(1, trace.length);
        assertNull(trace[0]);
    }

    @Test
    public void testNewInstance_WithNoStackTraceFieldLeavesDefault() {
        // Arrange – do not put a "stackTrace" key at all.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "no stack trace");
        TestResolver resolver = new TestResolver();

        // Act
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        RuntimeException ex = (RuntimeException) result;

        // Assert – the stack trace should be whatever the constructor supplied;
        // we only verify that it is not replaced with a null array.
        assertNotNull(ex.getStackTrace());
    }

    @Test(expected = ClassCastException.class)
    public void testNewInstance_WithNonThrowableClassThrowsClassCastException() {
        // The factory always casts the created instance to Throwable.
        // Supplying a class that is not a subclass of Throwable should cause a
        // ClassCastException.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "irrelevant");
        TestResolver resolver = new TestResolver();

        // java.lang.String is not a Throwable.
        factory.newInstance(String.class, json, resolver);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & error‑handling tests identified from source analysis
     * ---------------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithEmptyCauseObject() {
        // An empty JsonObject for the cause should resolve to null and therefore
        // not be added to the argument list.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "empty cause test");

        JsonObject emptyCause = new JsonObject(); // no type/value information
        TestResolver resolver = new TestResolver();
        // The resolver will return null for this empty object
        resolver.stub(emptyCause, null);
        json.put("cause", emptyCause);

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("empty cause test", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testNewInstance_WithCauseJsonMissingTypeFallsBackToThrowable() {
        // If the "cause" JsonObject does not contain a type, the factory
        // defaults to java.lang.Throwable.class.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "missing type");

        JsonObject causeJson = new JsonObject();
        // No entry for the type – simulate incomplete JSON.
        json.put("cause", causeJson);

        TestResolver resolver = new TestResolver();
        // Return a generic Throwable when the resolver is asked for the cause.
        resolver.stub(causeJson, new Throwable("fallback cause"));

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("missing type", ex.getMessage());
        assertNotNull(ex.getCause());
        assertEquals("fallback cause", ex.getCause().getMessage());
    }

    @Test
    public void testNewInstance_WithStackTraceArrayContainingMixedNullAndValidElements() {
        // Mix null and a valid element to ensure the factory preserves order.
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject json = new JsonObject();
        json.put("detailMessage", "mixed stack");

        JsonObject validSte = new JsonObject();
        StackTraceElement expected = new StackTraceElement("Cls", "mth", "Cls.java", 99);
        TestResolver resolver = new TestResolver();
        resolver.stub(validSte, expected);

        json.put("stackTrace", new Object[]{ null, validSte, null });

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        RuntimeException ex = (RuntimeException) result;

        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(3, trace.length);
        assertNull(trace[0]);
        assertEquals(expected, trace[1]);
        assertNull(trace[2]);
    }
}
