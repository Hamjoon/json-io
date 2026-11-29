package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_traverseMap_11_SBDTest {

    /**
     * Concrete Resolver used only for the test.  It records every call to
     * {@code buildCollection} so the test can assert on the arguments that were
     * supplied.  All other abstract methods are implemented with dummy returns
     * because they are not exercised by this test.
     */
    private static class TestResolver extends Resolver {
        final List<Object[]> builtCollections = new ArrayList<>();

        List<Object[]> getBuiltCollections() {
            return builtCollections;
        }

        @Override
        protected void buildCollection(Object[] collection) {
            builtCollections.add(collection);
        }

        /* -----------------------------------------------------------------
         *  The following methods are abstract in Resolver.  They are not used
         *  by {@code traverseMap}, therefore they can safely return {@code null}
         *  or a simple default value.
         * ----------------------------------------------------------------- */
        @Override
        public Object resolveArray(Type type, List<Object> list) { return null; }

        @Override
        public Object resolveCollection(Type type, List<Object> list) { return null; }

        @Override
        public Object resolveMap(Type type, Map<Object, Object> map) { return null; }

        @Override
        public Object resolveObject(Type type, Map<String, Object> map) { return null; }

        @Override
        public Object resolveEnum(Type type, String name) { return null; }

        @Override
        public Object resolveReference(Object reference) { return null; }
    }

    /**
     * Helper that uses reflection to invoke the protected {@code traverseMap}
     * method on a {@link Resolver} instance.
     */
    private static void invokeTraverseMap(Resolver resolver, Object jsonObj) throws Exception {
        Method m = Resolver.class.getDeclaredMethod("traverseMap", jsonObj.getClass());
        m.setAccessible(true);
        m.invoke(resolver, jsonObj);
    }

    /**
     * Helper that reads the private {@code mapsToRehash} field from a
     * {@link Resolver} instance.
     */
    @SuppressWarnings("unchecked")
    private static List<Object> getMapsToRehash(Resolver resolver) throws Exception {
        Field f = Resolver.class.getDeclaredField("mapsToRehash");
        f.setAccessible(true);
        return (List<Object>) f.get(resolver);
    }

    @Test
    public void testTraverseMap() throws Exception {
        /* -------------------------------------------------
         *  Load the inner class JsonReader$JsonObject
         * ------------------------------------------------- */
        Class<?> jsonObjectClass = Class.forName("com.cedarsoftware.io.JsonReader$JsonObject");

        /* -------------------------------------------------
         *  Scenario 1 – jsonObj not finished
         * ------------------------------------------------- */
        Object jsonObj = jsonObjectClass.getDeclaredConstructor().newInstance();

        // populate the map with two entries – the default implementation of
        // asTwoArrays() will turn these into the expected key/value arrays
        @SuppressWarnings("unchecked")
        Map<Object, Object> map = (Map<Object, Object>) jsonObj;
        map.put("k1", "v1");
        map.put("k2", "v2");

        TestResolver resolver = new TestResolver();
        invokeTraverseMap(resolver, jsonObj);

        // -----------------------------------------------------------------
        //  Verify that buildCollection was called twice – once for keys,
        //  once for values – and that the exact arrays produced by the
        //  JsonObject implementation were passed.
        // -----------------------------------------------------------------
        List<Object[]> built = resolver.getBuiltCollections();
        assertEquals("Two collections (keys & values) must be built", 2, built.size());

        // the first collection must contain the keys
        Object[] keys = built.get(0);
        assertArrayEquals(new Object[]{"k1", "k2"}, keys);

        // the second collection must contain the values
        Object[] values = built.get(1);
        assertArrayEquals(new Object[]{"v1", "v2"}, values);

        // -----------------------------------------------------------------
        //  Verify that the JsonObject was added to the re‑hash list.
        // -----------------------------------------------------------------
        List<Object> rehash = getMapsToRehash(resolver);
        assertThat("mapsToRehash must contain the processed JsonObject", rehash, contains(jsonObj));

        /* -------------------------------------------------
         *  Scenario 2 – jsonObj already finished
         * ------------------------------------------------- */
        Object finishedObj = jsonObjectClass.getDeclaredConstructor().newInstance();

        // mark the object as finished by calling its public setFinished()
        Method setFinished = jsonObjectClass.getMethod("setFinished");
        setFinished.invoke(finishedObj);

        TestResolver resolver2 = new TestResolver();
        invokeTraverseMap(resolver2, finishedObj);

        // No collections should have been built and no re‑hash entry added
        assertTrue("No collections should be built when already finished",
                resolver2.getBuiltCollections().isEmpty());

        List<Object> rehash2 = getMapsToRehash(resolver2);
        assertTrue("mapsToRehash must stay empty when already finished", rehash2.isEmpty());

        // Verify that setFinished() was never called again – the flag stays true
        Method isFinished = jsonObjectClass.getMethod("isFinished");
        Boolean stillFinished = (Boolean) isFinished.invoke(finishedObj);
        assertTrue("Object should still be marked as finished", stillFinished);
    }
}
