package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SBDTest {

    /**
     * Minimal concrete subclass of {@link Resolver} so we can instantiate it.
     * The {@code assignField} method is not needed for the {@code traverseMap}
     * tests, so we provide a no‑op implementation.
     */
    private static class TestResolver extends Resolver {
        @Override
        protected void assignField(JsonObject jsonObject, Injector injector, Object value) {
            // no‑op – not exercised by these tests
        }
    }

    /**
     * Helper to obtain the {@code prettyMaps} list from a {@link Resolver}
     * instance via reflection (the field is private in the library).
     */
    @SuppressWarnings("unchecked")
    private static List<Object[]> getPrettyMaps(Resolver resolver) throws Exception {
        Field f = Resolver.class.getDeclaredField("prettyMaps");
        f.setAccessible(true);
        return (List<Object[]>) f.get(resolver);
    }

    @Test
    public void testTraverseMap() throws Exception {
        // -----------------------------------------------------------------
        // 1. Both keys and items are null – should return silently.
        // -----------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        // spy the resolver so we can capture calls to the protected buildCollection(...)
        TestResolver spy = Mockito.spy(resolver);
        List<Object[]> builtCollections = new ArrayList<>();
        Mockito.doAnswer(invocation -> {
            Object[] arr = invocation.getArgument(0);
            builtCollections.add(arr);
            return null;
        }).when(spy).buildCollection(Mockito.any());

        JsonObject nullBoth = Mockito.mock(JsonObject.class);
        Mockito.when(nullBoth.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, null));

        spy.traverseMap(nullBoth);
        assertTrue("No collections should be built for null keys/items", builtCollections.isEmpty());
        assertTrue("prettyMaps should stay empty for null keys/items",
                getPrettyMaps(spy).isEmpty());

        // -----------------------------------------------------------------
        // 2. Keys null, items non‑null – should throw JsonIoException.
        // -----------------------------------------------------------------
        JsonObject nullKeys = Mockito.mock(JsonObject.class);
        Mockito.when(nullKeys.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, new Object[0]));

        try {
            spy.traverseMap(nullKeys);
            fail("Expected JsonIoException when keys are null but items are not");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unbalanced { } in JSON"));
        }

        // -----------------------------------------------------------------
        // 3. Keys and items of different lengths – should throw JsonIoException.
        // -----------------------------------------------------------------
        Object[] keysDiff = new Object[]{"onlyKey"};
        Object[] itemsDiff = new Object[]{"value1", "value2"};
        JsonObject diffLengths = Mockito.mock(JsonObject.class);
        Mockito.when(diffLengths.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(keysDiff, itemsDiff));

        try {
            spy.traverseMap(diffLengths);
            fail("Expected JsonIoException when keys and items have different lengths");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unbalance { } in JSON"));
        }

        // -----------------------------------------------------------------
        // 4. Properly balanced keys and items – should invoke buildCollection
        //    for both arrays and record the map in prettyMaps.
        // -----------------------------------------------------------------
        Object[] keysOk = new Object[]{"k1", "k2"};
        Object[] itemsOk = new Object[]{"v1", "v2"};
        JsonObject balanced = Mockito.mock(JsonObject.class);
        Mockito.when(balanced.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(keysOk, itemsOk));

        spy.traverseMap(balanced);

        // Verify that buildCollection was called exactly twice with the correct arrays.
        assertEquals("Two collections (keys and items) should have been built",
                2, builtCollections.size());
        assertSame("First built collection must be the keys array", keysOk, builtCollections.get(0));
        assertSame("Second built collection must be the items array", itemsOk, builtCollections.get(1));

        // Verify that prettyMaps now contains a single entry with the expected components.
        List<Object[]> pretty = getPrettyMaps(spy);
        assertEquals("prettyMaps should contain exactly one entry after a successful map traversal",
                1, pretty.size());

        Object[] entry = pretty.get(0);
        assertEquals("Entry should contain three elements (jsonObj, keys, items)", 3, entry.length);
        assertSame("First element must be the original JsonObject", balanced, entry[0]);
        assertSame("Second element must be the keys array", keysOk, entry[1]);
        assertSame("Third element must be the items array", itemsOk, entry[2]);
    }
}
