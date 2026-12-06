package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SBTest {

    /**
     * Subclass of Resolver that makes the protected {@code traverseMap} method public
     * and records calls to {@code buildCollection}.
     */
    private static class TestResolver extends Resolver {
        /** records the objects passed to {@code buildCollection} */
        final List<Object> builtCollections = new ArrayList<>();

        /** capture the collection that Resolver tries to build */
        @Override
        protected void buildCollection(Object collection) {
            builtCollections.add(collection);
        }

        /** dummy implementation – not needed for this test */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        /** dummy implementation – not needed for this test */
        @Override
        protected Object resolveMap(Type type, Map<Object, Object> map) {
            return null;
        }

        /** expose the protected method for testing */
        public void publicTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }
    }

    /** Helper to obtain the private/protected {@code mapsToRehash} list via reflection. */
    @SuppressWarnings("unchecked")
    private static List<JsonObject> getMapsToRehash(Resolver resolver) throws Exception {
        Field f = Resolver.class.getDeclaredField("mapsToRehash");
        f.setAccessible(true);
        return (List<JsonObject>) f.get(resolver);
    }

    @Test
    public void testTraverseMap() throws Exception {
        TestResolver resolver = new TestResolver();

        /* -------------------------------------------------
         * 1. jsonObj.isFinished() == true  → early return
         * ------------------------------------------------- */
        JsonObject finishedObj = Mockito.mock(JsonObject.class);
        Mockito.when(finishedObj.isFinished()).thenReturn(true);

        resolver.publicTraverseMap(finishedObj);

        // setFinished must NOT be called
        Mockito.verify(finishedObj, Mockito.never()).setFinished();
        // No collections built
        assertTrue("No collections should be built for a finished object", resolver.builtCollections.isEmpty());
        // mapsToRehash must stay empty
        assertTrue("mapsToRehash should be empty after processing a finished object",
                getMapsToRehash(resolver).isEmpty());

        /* -------------------------------------------------
         * 2. Normal case – non‑null keys & items
         * ------------------------------------------------- */
        JsonObject normalObj = Mockito.mock(JsonObject.class);
        Mockito.when(normalObj.isFinished()).thenReturn(false);
        Object[] keys = new Object[]{"key1"};
        Object[] items = new Object[]{"value1"};
        Map.Entry<Object[], Object[]> entry = new AbstractMap.SimpleEntry<>(keys, items);
        Mockito.when(normalObj.asTwoArrays()).thenReturn(entry);

        resolver.publicTraverseMap(normalObj);

        // setFinished must be called exactly once
        Mockito.verify(normalObj, Mockito.times(1)).setFinished();
        // buildCollection must have been called for keys then items
        assertEquals("Two collections (keys & items) should be built", 2, resolver.builtCollections.size());
        assertSame("First built collection must be the keys array", keys, resolver.builtCollections.get(0));
        assertSame("Second built collection must be the items array", items, resolver.builtCollections.get(1));
        // mapsToRehash must contain the processed object
        List<JsonObject> rehashAfterNormal = getMapsToRehash(resolver);
        assertEquals("mapsToRehash should contain exactly one entry after normal processing", 1, rehashAfterNormal.size());
        assertSame("The stored JsonObject must be the one we processed", normalObj, rehashAfterNormal.get(0));

        /* -------------------------------------------------
         * 3. Keys are null → early return after setFinished
         * ------------------------------------------------- */
        JsonObject nullKeysObj = Mockito.mock(JsonObject.class);
        Mockito.when(nullKeysObj.isFinished()).thenReturn(false);
        Map.Entry<Object[], Object[]> nullEntry = new AbstractMap.SimpleEntry<>(null, null);
        Mockito.when(nullKeysObj.asTwoArrays()).thenReturn(nullEntry);

        resolver.publicTraverseMap(nullKeysObj);

        // setFinished must be called for this object as well
        Mockito.verify(nullKeysObj, Mockito.times(1)).setFinished();
        // No additional collections should be built (still only the two from step 2)
        assertEquals("No new collections should be built when keys are null", 2, resolver.builtCollections.size());
        // mapsToRehash must remain unchanged (still only the normalObj)
        List<JsonObject> rehashAfterNull = getMapsToRehash(resolver);
        assertEquals("mapsToRehash should still contain only the previously added object", 1, rehashAfterNull.size());
        assertSame("The stored JsonObject must still be the normalObj", normalObj, rehashAfterNull.get(0));
    }
}
