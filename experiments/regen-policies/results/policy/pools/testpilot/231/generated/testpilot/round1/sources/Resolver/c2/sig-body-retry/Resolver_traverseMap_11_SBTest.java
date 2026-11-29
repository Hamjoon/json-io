package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.AbstractMap;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SBTest {

    /**
     * Subclass of {@link Resolver} that:
     * <ul>
     *   <li>exposes the protected {@code traverseMap} method for testing,</li>
     *   <li>records calls to {@code buildCollection}, and</li>
     *   <li>provides reflective access to the private {@code mapsToRehash} list.</li>
     * </ul>
     */
    private static class TestResolver extends Resolver {
        private final List<Object[]> builtCollections = new ArrayList<>();

        /** Returns the internal {@code mapsToRehash} list via reflection. */
        List<JsonObject> getMapsToRehash() {
            try {
                Field f = Resolver.class.getDeclaredField("mapsToRehash");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<JsonObject> list = (List<JsonObject>) f.get(this);
                return list;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        List<Object[]> getBuiltCollections() {
            return builtCollections;
        }

        @Override
        protected void buildCollection(Object[] arr) {
            // Record the array that would be built into a collection
            builtCollections.add(arr);
        }

        // Required abstract method – not used in these tests
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // Simple fallback implementation
            return list;
        }

        // expose the protected method for the test
        void invokeTraverseMap(JsonObject obj) {
            super.traverseMap(obj);
        }
    }

    @Test
    public void testTraverseMap() {
        // -------------------------------------------------
        // Case 1: JsonObject is already finished – method should return early
        // -------------------------------------------------
        JsonObject finishedObj = Mockito.mock(JsonObject.class);
        Mockito.when(finishedObj.isFinished()).thenReturn(true);

        TestResolver resolver1 = new TestResolver();
        resolver1.invokeTraverseMap(finishedObj);

        // setFinished must never be called
        Mockito.verify(finishedObj, Mockito.never()).setFinished();
        // No collections should be built and no map should be queued for rehash
        assertTrue(resolver1.getBuiltCollections().isEmpty());
        assertTrue(resolver1.getMapsToRehash().isEmpty());

        // -------------------------------------------------
        // Case 2: Normal map with non‑null keys and values
        // -------------------------------------------------
        JsonObject normalObj = Mockito.mock(JsonObject.class);
        Mockito.when(normalObj.isFinished()).thenReturn(false);
        Object[] keys = new Object[]{"key1"};
        Object[] items = new Object[]{"value1"};
        Map.Entry<Object[], Object[]> entry = new AbstractMap.SimpleEntry<>(keys, items);
        Mockito.when(normalObj.asTwoArrays()).thenReturn(entry);

        TestResolver resolver2 = new TestResolver();
        resolver2.invokeTraverseMap(normalObj);

        // setFinished must be called exactly once
        Mockito.verify(normalObj).setFinished();
        // Both key and value arrays must be passed to buildCollection
        assertEquals(2, resolver2.getBuiltCollections().size());
        assertSame(keys, resolver2.getBuiltCollections().get(0));
        assertSame(items, resolver2.getBuiltCollections().get(1));
        // The JsonObject must be added to the rehash list
        assertEquals(1, resolver2.getMapsToRehash().size());
        assertSame(normalObj, resolver2.getMapsToRehash().get(0));

        // -------------------------------------------------
        // Case 3: JsonObject with null keys (and thus null items)
        // -------------------------------------------------
        JsonObject nullKeysObj = Mockito.mock(JsonObject.class);
        Mockito.when(nullKeysObj.isFinished()).thenReturn(false);
        Map.Entry<Object[], Object[]> nullEntry = new AbstractMap.SimpleEntry<>(null, null);
        Mockito.when(nullKeysObj.asTwoArrays()).thenReturn(nullEntry);

        TestResolver resolver3 = new TestResolver();
        resolver3.invokeTraverseMap(nullKeysObj);

        // setFinished must be called
        Mockito.verify(nullKeysObj).setFinished();
        // No collections should be built because keys are null
        assertTrue(resolver3.getBuiltCollections().isEmpty());
        // JsonObject must NOT be added to the rehash list
        assertTrue(resolver3.getMapsToRehash().isEmpty());
    }
}
