package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.List;

/**
 * Tests for the protected Resolver.traverseMap(JsonObject) method.
 */
public class Resolver_traverseMap_10_SBTest {

    /**
     * Subclass of Resolver that makes {@code traverseMap} public and overrides
     * the abstract methods so that the method can be exercised without side‑effects.
     */
    private static class TestResolver extends Resolver {

        /** No‑op implementation of the abstract method required by Resolver. */
        @Override
        protected void assignField(JsonObject json, Injector injector, Object target) {
            // intentionally left blank for the purpose of this test
        }

        /** No‑op implementation of the abstract collection builder. */
        @Override
        protected void buildCollection(Object collection) {
            // intentionally left blank – we only care about the side‑effect on prettyMaps
        }

        /** Expose the protected {@code traverseMap} for testing. */
        public void publicTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }
    }

    /** Utility to read a private field from Resolver. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testTraverseMap() throws Exception {
        // --------------------------------------------------------------------
        // 1. Both keys and items are null – should be a no‑op, no exception.
        // --------------------------------------------------------------------
        TestResolver resolver = new TestResolver();
        JsonObject jsonNull = Mockito.mock(JsonObject.class);
        Mockito.when(jsonNull.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(null, null));

        resolver.publicTraverseMap(jsonNull);
        @SuppressWarnings("unchecked")
        List<Object[]> prettyMaps1 = (List<Object[]>) getField(resolver, "prettyMaps");
        assertEquals("prettyMaps should stay empty when both arrays are null", 0, prettyMaps1.size());

        // --------------------------------------------------------------------
        // 2. Unbalanced null – keys null, items non‑null – expect JsonIoException.
        // --------------------------------------------------------------------
        JsonObject jsonUnbalancedNull = Mockito.mock(JsonObject.class);
        Mockito.when(jsonUnbalancedNull.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(null, new Object[0]));

        try {
            resolver.publicTraverseMap(jsonUnbalancedNull);
            fail("Expected JsonIoException for unbalanced null arrays");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unbalanced"));
        }

        // --------------------------------------------------------------------
        // 3. Mismatched lengths – keys length != items length – expect JsonIoException.
        // --------------------------------------------------------------------
        JsonObject jsonMismatched = Mockito.mock(JsonObject.class);
        Object[] keys = new Object[1];
        Object[] items = new Object[2];
        Mockito.when(jsonMismatched.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(keys, items));

        try {
            resolver.publicTraverseMap(jsonMismatched);
            fail("Expected JsonIoException for mismatched array lengths");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unbalance"));
        }

        // --------------------------------------------------------------------
        // 4. Normal case – equal non‑null arrays – should add an entry to prettyMaps.
        // --------------------------------------------------------------------
        JsonObject jsonNormal = Mockito.mock(JsonObject.class);
        Object[] normalKeys = new Object[] { "key1", "key2" };
        Object[] normalItems = new Object[] { 10, 20 };
        Mockito.when(jsonNormal.asTwoArrays())
               .thenReturn(new AbstractMap.SimpleEntry<>(normalKeys, normalItems));

        resolver.publicTraverseMap(jsonNormal);
        @SuppressWarnings("unchecked")
        List<Object[]> prettyMaps2 = (List<Object[]>) getField(resolver, "prettyMaps");
        assertEquals("prettyMaps should contain exactly one entry after normal processing", 1, prettyMaps2.size());

        Object[] entry = prettyMaps2.get(0);
        assertSame("First element of stored entry must be the original JsonObject", jsonNormal, entry[0]);
        assertSame("Second element must be the keys array", normalKeys, entry[1]);
        assertSame("Third element must be the items array", normalItems, entry[2]);
    }
}
