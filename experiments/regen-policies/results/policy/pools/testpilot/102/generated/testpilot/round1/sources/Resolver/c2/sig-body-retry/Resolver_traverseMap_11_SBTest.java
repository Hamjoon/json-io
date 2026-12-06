package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_traverseMap_11_SBTest {

    /**
     * Subclass of {@link Resolver} that makes the protected {@code traverseMap}
     * method publicly accessible and records calls to {@code buildCollection}
     * for verification.
     */
    private static class TestResolver extends Resolver {
        private final List<Object[]> builtCollections = new ArrayList<>();

        /** expose the protected method */
        public void callTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        /** record the arrays passed to buildCollection */
        @Override
        protected void buildCollection(Object collection) {
            if (collection instanceof Object[]) {
                builtCollections.add((Object[]) collection);
            }
        }

        /** expose the internal list that stores maps awaiting re‑hash */
        @SuppressWarnings("unchecked")
        public List<JsonObject> getMapsToRehash() {
            try {
                Field f = Resolver.class.getDeclaredField("mapsToRehash");
                f.setAccessible(true);
                return (List<JsonObject>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        public List<Object[]> getBuiltCollections() {
            return builtCollections;
        }

        /** minimal implementation of the only abstract method required for the test */
        @Override
        protected Object resolveArray(java.lang.reflect.Type type, List<Object> list) {
            // not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testTraverseMap() {
        // ------------------------------------------------------------
        // 1. jsonObj.isFinished() == true  →  early return, nothing happens
        // ------------------------------------------------------------
        JsonObject finishedObj = mock(JsonObject.class);
        when(finishedObj.isFinished()).thenReturn(true);

        TestResolver resolver1 = new TestResolver();
        resolver1.callTraverseMap(finishedObj);

        // verify no side‑effects
        verify(finishedObj, never()).setFinished();
        assertTrue("No collections should be built when finished flag is true",
                resolver1.getBuiltCollections().isEmpty());
        assertTrue("mapsToRehash must stay empty when finished flag is true",
                resolver1.getMapsToRehash().isEmpty());

        // ------------------------------------------------------------
        // 2. jsonObj.isFinished() == false but keys == null → return after setFinished
        // ------------------------------------------------------------
        JsonObject nullKeysObj = mock(JsonObject.class);
        when(nullKeysObj.isFinished()).thenReturn(false);
        // asTwoArrays returns a pair with null key (and thus null value)
        when(nullKeysObj.asTwoArrays()).thenReturn(
                new AbstractMap.SimpleEntry<>(null, null));

        TestResolver resolver2 = new TestResolver();
        resolver2.callTraverseMap(nullKeysObj);

        // setFinished must be called once
        verify(nullKeysObj, times(1)).setFinished();
        // no collections built and no map added for re‑hash
        assertTrue("No collections should be built when keys are null",
                resolver2.getBuiltCollections().isEmpty());
        assertTrue("mapsToRehash must stay empty when keys are null",
                resolver2.getMapsToRehash().isEmpty());

        // ------------------------------------------------------------
        // 3. Normal case: non‑null keys and items → both collections built and map stored
        // ------------------------------------------------------------
        JsonObject normalObj = mock(JsonObject.class);
        when(normalObj.isFinished()).thenReturn(false);
        Object[] keys = new Object[]{"key1", "key2"};
        Object[] items = new Object[]{1, 2};
        when(normalObj.asTwoArrays()).thenReturn(
                new AbstractMap.SimpleEntry<>(keys, items));

        TestResolver resolver3 = new TestResolver();
        resolver3.callTraverseMap(normalObj);

        // setFinished must be called once
        verify(normalObj, times(1)).setFinished();

        // both key and item arrays must have been passed to buildCollection
        List<Object[]> built = resolver3.getBuiltCollections();
        assertEquals("Two collections (keys and items) should be built", 2, built.size());
        assertTrue("First built collection must be the keys array", built.contains(keys));
        assertTrue("Second built collection must be the items array", built.contains(items));

        // the json object must be queued for later re‑hashing
        List<JsonObject> rehash = resolver3.getMapsToRehash();
        assertEquals("mapsToRehash should contain exactly one entry", 1, rehash.size());
        assertSame("The stored JsonObject must be the one we passed", normalObj, rehash.get(0));
    }
}
