package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Minimal concrete Resolver needed for the tests.
     * It stores a map from JsonObject to the Java object that should be returned
     * when {@code toJavaObjects} is invoked.
     */
    private static class SimpleResolver extends Resolver {
        private final Map<JsonObject, Object> backing = new IdentityHashMap<>();

        SimpleResolver() {
            // The super‑constructor requires ReadOptions, ReferenceTracker and Converter.
            // All three have public no‑arg constructors in the library.
            super(new ReadOptions(), new ReferenceTracker(), null);
        }

        /** Register the object that should be returned for a given JsonObject. */
        void register(JsonObject json, Object javaObj) {
            backing.put(json, javaObj);
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            // The test harness registers the expected Java object; just return it.
            @SuppressWarnings("unchecked")
            T result = (T) backing.get(rootObj);
            return result;
        }

        // The remaining abstract methods are not used by ThrowableFactory#newInstance.
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) { /* no‑op */ }
    }

    /** Helper to create a JsonObject that behaves like a normal map. */
    private static JsonObject mapObject(Object... keyValues) {
        JsonObject jo = new JsonObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            jo.put(keyValues[i], keyValues[i + 1]);
        }
        return jo;
    }

    @Test
    public void testIsObjectFinalReturnsFalse() {
        ThrowableFactory factory = new ThrowableFactory();
        assertFalse("isObjectFinal must return false", factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceWithOnlyMessage() {
        String msg = "only message";
        JsonObject src = mapObject("detailMessage", msg);
        SimpleResolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals(msg, ex.getMessage());
        assertNull("Cause must be null when not supplied", ex.getCause());
    }

    @Test
    public void testNewInstanceWithOnlyCause() {
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        JsonObject causeJson = mapObject("javaObj", cause, "javaType", IllegalArgumentException.class);
        JsonObject src = mapObject("cause", causeJson);
        SimpleResolver resolver = new SimpleResolver();
        resolver.register(causeJson, cause);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertNull("Message should be null when not supplied", ex.getMessage());
        assertSame("Cause must be the supplied exception", cause, ex.getCause());
    }

    @Test
    public void testNewInstanceWithMessageAndCause() {
        String msg = "combined test";
        IllegalStateException cause = new IllegalStateException("root cause");
        JsonObject causeJson = mapObject("javaObj", cause, "javaType", IllegalStateException.class);
        JsonObject src = mapObject(
                "detailMessage", msg,
                "cause", causeJson
        );
        SimpleResolver resolver = new SimpleResolver();
        resolver.register(causeJson, cause);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals(msg, ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    public void testNewInstanceWithStackTrace() {
        StackTraceElement ste1 = new StackTraceElement("ClsA", "methodA", "ClsA.java", 10);
        StackTraceElement ste2 = new StackTraceElement("ClsB", "methodB", "ClsB.java", 20);

        JsonObject steJson1 = mapObject("javaObj", ste1);
        JsonObject steJson2 = mapObject("javaObj", ste2);
        Object[] stackArray = new Object[]{steJson1, steJson2};

        JsonObject src = mapObject(
                "detailMessage", "stack test",
                "stackTrace", stackArray
        );

        SimpleResolver resolver = new SimpleResolver();
        resolver.register(steJson1, ste1);
        resolver.register(steJson2, ste2);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertEquals(ste1, trace[0]);
        assertEquals(ste2, trace[1]);
    }

    @Test
    public void testNewInstanceWithNullStackTraceElements() {
        // Include a null entry inside the stackTrace array.
        StackTraceElement ste = new StackTraceElement("Cls", "m", "Cls.java", 1);
        JsonObject steJson = mapObject("javaObj", ste);
        Object[] stackArray = new Object[]{steJson, null};

        JsonObject src = mapObject(
                "detailMessage", "null element test",
                "stackTrace", stackArray
        );

        SimpleResolver resolver = new SimpleResolver();
        resolver.register(steJson, ste);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        RuntimeException ex = (RuntimeException) result;
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertEquals(ste, trace[0]);
        assertNull("Second element must be null as supplied", trace[1]);
    }

    @Test
    public void testNewInstanceWhenCauseIsNullButMessagePresent() {
        // jsonCause is present but resolves to null.
        JsonObject causeJson = mapObject("javaObj", null, "javaType", Throwable.class);
        JsonObject src = mapObject(
                "detailMessage", "msg only",
                "cause", causeJson
        );
        SimpleResolver resolver = new SimpleResolver();
        resolver.register(causeJson, null); // resolve to null

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        RuntimeException ex = (RuntimeException) result;
        assertEquals("msg only", ex.getMessage());
        assertNull("Cause should stay null because resolved cause is null", ex.getCause());
    }

    @Test
    public void testNewInstanceWhenBothMessageAndCauseNull() {
        JsonObject src = new JsonObject(); // empty map – no fields at all
        SimpleResolver resolver = new SimpleResolver();

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, src, resolver);

        RuntimeException ex = (RuntimeException) result;
        assertNull("Message must be null", ex.getMessage());
        assertNull("Cause must be null", ex.getCause());
        // Stack trace is whatever the default constructor provides – we just verify no exception is thrown.
        assertNotNull(ex.getStackTrace());
    }
}
