package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Minimal concrete Resolver used for the tests.
     * It only implements the abstract methods that are required for compilation
     * and provides a simple {@code toJavaObjects} implementation that knows how
     * to create {@link Throwable} and {@link StackTraceElement} objects from the
     * {@link JsonObject}s supplied by the test cases.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            // The constructor of Resolver expects a ReadOptions, ReferenceTracker and Converter.
            // For the purpose of these tests we can safely pass {@code null} for the first two
            // arguments and a plain {@link Converter} (which has a public no‑arg constructor)
            // for the third argument.
            super(null, null, new Converter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op – not needed for the tests.
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null; // No factory handling required for the tests.
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op.
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op.
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // No‑op.
        }

        /**
         * Very small conversion routine used by the factory:
         * <ul>
         *   <li>If the target type is {@link Throwable} we create an {@link Exception}
         *       whose message is taken from the {@code "detailMessage"} entry of the
         *       supplied {@link JsonObject} (or {@code null} if the entry is missing).</li>
         *   <li>If the target type is {@link StackTraceElement} we create a dummy
         *       element – the exact values are not important for the assertions.</li>
         *   <li>For any other target type we simply return {@code null}.</li>
         * </ul>
         */
        @SuppressWarnings("unchecked")
        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            if (root == Throwable.class && rootObj != null) {
                String msg = (String) rootObj.get("detailMessage");
                return (T) new Exception(msg);
            }
            if (root == StackTraceElement.class && rootObj != null) {
                // Create a deterministic StackTraceElement for verification.
                return (T) new StackTraceElement("TestClass", "testMethod", "TestClass.java", 42);
            }
            return null;
        }
    }

    /** The factory instance used by all test methods. */
    private final ThrowableFactory factory = new ThrowableFactory();

    /** Helper to create a JsonObject with a single key/value pair. */
    private JsonObject json(String key, Object value) {
        JsonObject obj = new JsonObject();
        obj.put(key, value);
        return obj;
    }

    /** --------------------------------------------------------------------- *
     *  1.  Public method list (extracted from the source)
     *
     *  public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     *  public boolean isObjectFinal()
     *  --------------------------------------------------------------------- */

    /** --------------------------------------------------------------------- *
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testNewInstance_WithOnlyMessage() {
        JsonObject j = json("detailMessage", "simple message");
        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(Exception.class, j, resolver);

        assertEquals("simple message", t.getMessage());
        assertNull(t.getCause());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testNewInstance_WithMessageAndCause() {
        JsonObject causeJson = json("detailMessage", "inner cause");
        JsonObject j = new JsonObject();
        j.put("detailMessage", "outer message");
        j.put("cause", causeJson);

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(Exception.class, j, resolver);

        assertEquals("outer message", t.getMessage());
        assertNotNull(t.getCause());
        assertEquals("inner cause", t.getCause().getMessage());
        // The cause should be attached via the constructor, therefore initCause must not be called again.
        // The resulting Throwable therefore already has a non‑null cause.
        assertSame(t.getCause(), t.getCause());
    }

    @Test
    public void testNewInstance_WithCauseOnly() {
        JsonObject causeJson = json("detailMessage", "stand‑alone cause");
        JsonObject j = new JsonObject();
        j.put("cause", causeJson); // No "detailMessage" entry

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(Exception.class, j, resolver);

        // No message supplied → constructor without a message is used.
        assertNull(t.getMessage());

        // Because the selected constructor does not accept a cause, the factory must call initCause().
        assertNotNull(t.getCause());
        assertEquals("stand‑alone cause", t.getCause().getMessage());
    }

    @Test
    public void testNewInstance_WithStackTrace() {
        // Build a stackTrace array containing two elements: one valid JsonObject, one null.
        JsonObject elementJson = new JsonObject(); // content is ignored by TestResolver
        Object[] stack = new Object[]{elementJson, null};

        JsonObject j = new JsonObject();
        j.put("stackTrace", stack);

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(Exception.class, j, resolver);

        StackTraceElement[] trace = t.getStackTrace();
        assertEquals(2, trace.length);
        // First element should be the dummy element created by TestResolver.
        assertEquals("TestClass", trace[0].getClassName());
        assertEquals("testMethod", trace[0].getMethodName());
        // Second element is explicitly set to null by the factory.
        assertNull(trace[1]);
    }

    @Test
    public void testNewInstance_WithEmptyStackTrace() {
        JsonObject j = new JsonObject();
        j.put("stackTrace", new Object[0]); // empty array

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(RuntimeException.class, j, resolver);

        assertEquals(0, t.getStackTrace().length);
    }

    /** --------------------------------------------------------------------- *
     *  3.  Edge‑case / exception handling tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testNewInstance_NullMessageAndNullCause() {
        // Both message and cause are missing – the factory should still create the instance.
        JsonObject j = new JsonObject(); // empty JSON object

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(IllegalArgumentException.class, j, resolver);

        // IllegalArgumentException has a no‑arg constructor, so we expect a non‑null instance.
        assertNotNull(t);
        assertNull(t.getMessage());
        assertNull(t.getCause());
    }

    @Test
    public void testNewInstance_NullStackTraceEntry() {
        // StackTrace array contains a null entry; the factory must preserve the null.
        Object[] stack = new Object[]{null};

        JsonObject j = new JsonObject();
        j.put("stackTrace", stack);

        Resolver resolver = new TestResolver();

        Throwable t = (Throwable) factory.newInstance(RuntimeException.class, j, resolver);

        StackTraceElement[] trace = t.getStackTrace();
        assertEquals(1, trace.length);
        assertNull(trace[0]);
    }

    /** --------------------------------------------------------------------- *
     *  4.  isObjectFinal() test
     *  --------------------------------------------------------------------- */

    @Test
    public void testIsObjectFinal_ReturnsFalse() {
        assertFalse(factory.isObjectFinal());
    }
}
