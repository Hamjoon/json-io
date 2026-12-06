package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**--------------------------------------------------------------------
     * Helper resolver that can be programmed to return specific objects for
     * particular JsonObject inputs. All abstract methods that are not needed
     * for the tests are given empty implementations.
     * --------------------------------------------------------------------*/
    private static class SimpleResolver extends Resolver {
        private final Object causeToReturn;
        private final StackTraceElement stackTraceElementToReturn;

        SimpleResolver(Object causeToReturn, StackTraceElement stackTraceElementToReturn) {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
            this.causeToReturn = causeToReturn;
            this.stackTraceElementToReturn = stackTraceElementToReturn;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            // If the caller is trying to resolve the cause JsonObject, return the pre‑programmed cause.
            if (rootObj == causeJsonObject && causeToReturn != null) {
                @SuppressWarnings("unchecked")
                T t = (T) causeToReturn;
                return t;
            }
            // If the caller is trying to resolve a StackTraceElement JsonObject, return the pre‑programmed element.
            if (rootType == StackTraceElement.class && stackTraceElementToReturn != null) {
                @SuppressWarnings("unchecked")
                T t = (T) stackTraceElementToReturn;
                return t;
            }
            // Default: return null (used for fields that are not needed in the test)
            return null;
        }

        // The following abstract methods are not used by ThrowableFactory.newInstance()
        // and therefore can stay empty or return harmless defaults.
        @Override
        public void traverseFields(JsonObject jsonObj) { }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { }

        @Override
        protected void traverseArray(JsonObject jsonObj) { }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }

        // expose the cause JsonObject used in the test so the resolver can recognise it
        private JsonObject causeJsonObject;
        void setCauseJsonObject(JsonObject obj) { this.causeJsonObject = obj; }
    }

    /**--------------------------------------------------------------------
     * 1. Public method signatures extracted from ThrowableFactory
     * --------------------------------------------------------------------*/
    // public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)

    /**--------------------------------------------------------------------
     * 2. Basic functionality tests
     * --------------------------------------------------------------------*/

    @Test
    public void testNewInstanceWithOnlyMessage() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "simple message");

        SimpleResolver resolver = new SimpleResolver(null, null);
        ThrowableFactory factory = new ThrowableFactory();

        Object result = factory.newInstance(Exception.class, json, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;

        assertEquals("simple message", ex.getMessage());
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    public void testNewInstanceWithNullMessage() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", null);   // explicit null

        SimpleResolver resolver = new SimpleResolver(null, null);
        ThrowableFactory factory = new ThrowableFactory();

        Exception ex = (Exception) factory.newInstance(RuntimeException.class, json, resolver);
        // According to the implementation a null message is converted to empty string
        assertEquals("", ex.getMessage());
    }

    /**--------------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * --------------------------------------------------------------------*/

    @Test
    public void testNewInstanceWithCauseResolved() {
        // Prepare a JsonObject that represents the cause
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "inner cause");

        // The resolver will return a specific exception when asked to resolve the causeJson
        Exception expectedCause = new IllegalArgumentException("inner cause");
        SimpleResolver resolver = new SimpleResolver(expectedCause, null);
        resolver.setCauseJsonObject(causeJson); // allow the resolver to recognise the cause object

        JsonObject json = new JsonObject();
        json.put("detailMessage", "outer message");
        json.put("cause", causeJson);   // link the cause

        ThrowableFactory factory = new ThrowableFactory();
        Exception outer = (Exception) factory.newInstance(RuntimeException.class, json, resolver);

        assertEquals("outer message", outer.getMessage());
        assertNotNull(outer.getCause());
        assertSame(expectedCause, outer.getCause());
    }

    @Test
    public void testNewInstanceWithUnresolvableCause() {
        // Cause JSON present but resolver will return null (cannot resolve)
        JsonObject causeJson = new JsonObject();
        SimpleResolver resolver = new SimpleResolver(null, null);
        resolver.setCauseJsonObject(causeJson);

        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");
        json.put("cause", causeJson);

        ThrowableFactory factory = new ThrowableFactory();
        Exception ex = (Exception) factory.newInstance(Exception.class, json, resolver);

        // Message should be present, cause remains null because resolver gave null
        assertEquals("msg", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void testNewInstanceWithStackTrace() {
        // Prepare two stack‑trace element JSON objects
        JsonObject st1 = new JsonObject();
        JsonObject st2 = new JsonObject();

        StackTraceElement element1 = new StackTraceElement("ClassA", "methodA", "FileA.java", 10);
        StackTraceElement element2 = new StackTraceElement("ClassB", "methodB", "FileB.java", 20);

        SimpleResolver resolver = new SimpleResolver(null, element1); // we will ignore the element argument and always return element1, then element2 manually
        // We'll override toJavaObjects to differentiate based on the passed JsonObject
        resolver = new SimpleResolver(null, null) {
            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
                if (rootType == StackTraceElement.class) {
                    if (rootObj == st1) {
                        @SuppressWarnings("unchecked")
                        T t = (T) element1;
                        return t;
                    } else if (rootObj == st2) {
                        @SuppressWarnings("unchecked")
                        T t = (T) element2;
                        return t;
                    }
                }
                return null;
            }
        };

        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");
        json.put("stackTrace", new Object[]{st1, st2});

        ThrowableFactory factory = new ThrowableFactory();
        Exception ex = (Exception) factory.newInstance(RuntimeException.class, json, resolver);

        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertEquals(element1, trace[0]);
        assertEquals(element2, trace[1]);
    }

    @Test
    public void testNewInstanceWithNullStackTraceElements() {
        // One of the stack‑trace entries is null
        JsonObject st1 = new JsonObject();
        StackTraceElement element1 = new StackTraceElement("Cls", "mth", "File.java", 1);

        SimpleResolver resolver = new SimpleResolver(null, null) {
            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
                if (rootType == StackTraceElement.class && rootObj == st1) {
                    @SuppressWarnings("unchecked")
                    T t = (T) element1;
                    return t;
                }
                return null;
            }
        };

        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");
        json.put("stackTrace", new Object[]{st1, null}); // second entry is null

        ThrowableFactory factory = new ThrowableFactory();
        Exception ex = (Exception) factory.newInstance(RuntimeException.class, json, resolver);

        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertEquals(element1, trace[0]);
        assertNull(trace[1]);   // the null entry should be preserved as null
    }
}
