package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SBTest {

    /**
     * Subclass of Resolver that makes the protected {@code traverseMap} method public
     * and records calls to {@code buildCollection} as well as exposing the
     * {@code prettyMaps} list for verification.
     */
    private static class TestResolver extends Resolver {
        final List<Object[]> builtCollections = new ArrayList<>();

        @Override
        protected void buildCollection(Object[] array) {
            // Record the array that would be built.
            builtCollections.add(array);
        }

        public void callTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        @SuppressWarnings("unchecked")
        public List<Object[]> getPrettyMaps() {
            return (List<Object[]>) super.prettyMaps;
        }
    }

    @Test
    public void testTraverseMap() {
        TestResolver resolver = new TestResolver();

        // -----------------------------------------------------------------
        // 1. Both keys and items are null – should be a no‑op, no exception.
        // -----------------------------------------------------------------
        JsonObject nullBoth = Mockito.mock(JsonObject.class);
        Mockito.when(nullBoth.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(null, null));

        resolver.callTraverseMap(nullBoth);
        assertTrue("prettyMaps should stay empty when both arrays are null",
                resolver.getPrettyMaps().isEmpty());
        assertTrue("buildCollection should not be called when both arrays are null",
                resolver.builtCollections.isEmpty());

        // -----------------------------------------------------------------
        // 2. Keys null, items non‑null – should throw JsonIoException.
        // -----------------------------------------------------------------
        JsonObject unbalancedNull = Mockito.mock(JsonObject.class);
        Mockito.when(unbalancedNull.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(null, new Object[]{"value"}));

        try {
            resolver.callTraverseMap(unbalancedNull);
            fail("Expected JsonIoException when keys are null but items are not");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unbalanced"));
        }

        // -----------------------------------------------------------------
        // 3. Keys and items of different lengths – should throw JsonIoException.
        // -----------------------------------------------------------------
        JsonObject diffLengths = Mockito.mock(JsonObject.class);
        Mockito.when(diffLengths.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(
                       new Object[]{"k1", "k2"},
                       new Object[]{"v1"}));

        try {
            resolver.callTraverseMap(diffLengths);
            fail("Expected JsonIoException when keys and items have different lengths");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("different sizes"));
        }

        // -----------------------------------------------------------------
        // 4. Properly balanced keys and items – should invoke buildCollection
        //    for both arrays and add an entry to prettyMaps.
        // -----------------------------------------------------------------
        Object[] keys = new Object[]{"a", "b"};
        Object[] items = new Object[]{1, 2};

        JsonObject balanced = Mockito.mock(JsonObject.class);
        Mockito.when(balanced.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(keys, items));

        resolver.callTraverseMap(balanced);

        // Verify that buildCollection was called exactly twice (keys then items)
        assertEquals("buildCollection should be called twice for balanced map",
                2, resolver.builtCollections.size());
        assertSame("First built collection should be the keys array", keys, resolver.builtCollections.get(0));
        assertSame("Second built collection should be the items array", items, resolver.builtCollections.get(1));

        // Verify that prettyMaps now contains one entry with the expected components
        List<Object[]> pretty = resolver.getPrettyMaps();
        assertEquals("prettyMaps should contain one entry after successful traversal", 1, pretty.size());

        Object[] entry = pretty.get(0);
        assertSame("prettyMaps entry should hold the original JsonObject", balanced, entry[0]);
        assertSame("prettyMaps entry should hold the keys array", keys, entry[1]);
        assertSame("prettyMaps entry should hold the items array", items, entry[2]);
    }
}
