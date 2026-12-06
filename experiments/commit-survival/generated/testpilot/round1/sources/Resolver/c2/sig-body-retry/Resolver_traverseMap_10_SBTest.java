package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SBTest {

    /**
     * Minimal concrete subclass of {@link Resolver} that makes the protected
     * {@code traverseMap} method public for testing and provides access to the
     * private {@code prettyMaps} field via reflection. The abstract
     * {@code assignField} method is implemented as a no‑op because it is not
     * needed for the {@code traverseMap} tests.
     */
    private static class TestResolver extends Resolver {
        @Override
        protected void assignField(JsonObject jsonObj, Injector injector, Object target) {
            // No‑op – not required for these tests.
        }

        /** Expose {@code traverseMap} for the test. */
        public void callTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        /** Retrieve the private {@code prettyMaps} list via reflection. */
        @SuppressWarnings("unchecked")
        public List<Object[]> getPrettyMaps() {
            try {
                java.lang.reflect.Field f = Resolver.class.getDeclaredField("prettyMaps");
                f.setAccessible(true);
                return (List<Object[]>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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
            // Expected – no further assertions on the message are required.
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
            // Expected – no further assertions on the message are required.
        }

        // -----------------------------------------------------------------
        // 4. Properly balanced keys and items – should add an entry to prettyMaps.
        // -----------------------------------------------------------------
        Object[] keys = new Object[]{"a", "b"};
        Object[] items = new Object[]{1, 2};

        JsonObject balanced = Mockito.mock(JsonObject.class);
        Mockito.when(balanced.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(keys, items));

        resolver.callTraverseMap(balanced);

        // Verify that prettyMaps now contains one entry with the expected components
        List<Object[]> pretty = resolver.getPrettyMaps();
        assertEquals("prettyMaps should contain one entry after successful traversal", 1, pretty.size());

        Object[] entry = pretty.get(0);
        assertSame("prettyMaps entry should hold the original JsonObject", balanced, entry[0]);
        assertSame("prettyMaps entry should hold the keys array", keys, entry[1]);
        assertSame("prettyMaps entry should hold the items array", items, entry[2]);
    }
}
