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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class Resolver_traverseMap_10_SBDTest {

    /**
     * Subclass of {@link Resolver} that makes {@code buildCollection} observable
     * and exposes the {@code prettyMaps} list for verification.
     */
    private static class TestResolver extends Resolver {
        final List<Object[]> builtCollections = new ArrayList<>();

        @Override
        protected void buildCollection(Object[] arr) {
            builtCollections.add(arr);
        }

        List<Object[]> getPrettyMaps() {
            return prettyMaps;          // prettyMaps is protected in Resolver
        }
    }

    @Test
    public void testTraverseMap() {
        TestResolver resolver = new TestResolver();

        // -------------------------------------------------
        // 1. Both keys and items are null – should return silently.
        // -------------------------------------------------
        JsonObject nullBoth = Mockito.mock(JsonObject.class);
        Mockito.when(nullBoth.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, null));

        resolver.traverseMap(nullBoth);
        assertTrue("No collections should be built for null keys/items", resolver.builtCollections.isEmpty());
        assertTrue("prettyMaps should stay empty for null keys/items", resolver.getPrettyMaps().isEmpty());

        // -------------------------------------------------
        // 2. Keys null, items non‑null – should throw JsonIoException.
        // -------------------------------------------------
        JsonObject nullKeys = Mockito.mock(JsonObject.class);
        Mockito.when(nullKeys.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, new Object[0]));

        try {
            resolver.traverseMap(nullKeys);
            fail("Expected JsonIoException when keys are null but items are not");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unbalanced { } in JSON"));
        }

        // -------------------------------------------------
        // 3. Keys and items of different lengths – should throw JsonIoException.
        // -------------------------------------------------
        Object[] keysDiff = new Object[]{"onlyKey"};
        Object[] itemsDiff = new Object[]{"value1", "value2"};
        JsonObject diffLengths = Mockito.mock(JsonObject.class);
        Mockito.when(diffLengths.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(keysDiff, itemsDiff));

        try {
            resolver.traverseMap(diffLengths);
            fail("Expected JsonIoException when keys and items have different lengths");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unbalance { } in JSON"));
        }

        // -------------------------------------------------
        // 4. Properly balanced keys and items – should invoke buildCollection
        //    for both arrays and record the map in prettyMaps.
        // -------------------------------------------------
        Object[] keysOk = new Object[]{"k1", "k2"};
        Object[] itemsOk = new Object[]{"v1", "v2"};
        JsonObject balanced = Mockito.mock(JsonObject.class);
        Mockito.when(balanced.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(keysOk, itemsOk));

        resolver.traverseMap(balanced);

        // Verify that buildCollection was called exactly twice with the correct arrays.
        assertEquals("Two collections (keys and items) should have been built", 2, resolver.builtCollections.size());
        assertSame("First built collection must be the keys array", keysOk, resolver.builtCollections.get(0));
        assertSame("Second built collection must be the items array", itemsOk, resolver.builtCollections.get(1));

        // Verify that prettyMaps now contains a single entry with the expected components.
        List<Object[]> pretty = resolver.getPrettyMaps();
        assertEquals("prettyMaps should contain exactly one entry after a successful map traversal", 1, pretty.size());

        Object[] entry = pretty.get(0);
        assertEquals("Entry should contain three elements (jsonObj, keys, items)", 3, entry.length);
        assertSame("First element must be the original JsonObject", balanced, entry[0]);
        assertSame("Second element must be the keys array", keysOk, entry[1]);
        assertSame("Third element must be the items array", itemsOk, entry[2]);
    }
}
