package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_SBDTest {

    /**
     * Subclass of Resolver that makes the protected {@code traverseMap} method
     * public for testing and records calls to {@code buildCollection}.
     */
    private static class TestResolver extends Resolver {
        final List<Object[]> builtCollections = new ArrayList<>();

        // expose the package‑private prettyMaps field from Resolver
        List<Object[]> getPrettyMaps() {
            return prettyMaps;
        }

        // make traverseMap public for the test
        public void callTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        // intercept the protected buildCollection calls
        @Override
        protected void buildCollection(Object[] array) {
            builtCollections.add(array);
        }

        // Resolver has an abstract method that must be implemented
        @Override
        protected void assignField(JsonObject jsonObject, Injector injector, Object target) {
            // No‑op for this test – we are not exercising field assignment
        }
    }

    @Test
    public void testTraverseMap() {
        TestResolver resolver = new TestResolver();

        // ---------- 1. both keys and items are null (no exception, nothing recorded) ----------
        JsonObject nullBoth = Mockito.mock(JsonObject.class);
        Mockito.when(nullBoth.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, null));

        resolver.callTraverseMap(nullBoth);
        assertTrue("No collections should be built when both arrays are null", resolver.builtCollections.isEmpty());
        assertTrue("prettyMaps should stay empty when both arrays are null", resolver.getPrettyMaps().isEmpty());

        // ---------- 2. unbalanced nulls (keys null, items non‑null) ----------
        JsonObject unbalanced = Mockito.mock(JsonObject.class);
        Object[] someItems = new Object[]{"value"};
        Mockito.when(unbalanced.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(null, someItems));

        try {
            resolver.callTraverseMap(unbalanced);
            fail("Expected JsonIoException for unbalanced null/nonnull arrays");
        } catch (JsonIoException e) {
            // expected
        }

        // ---------- 3. mismatched lengths ----------
        JsonObject mismatched = Mockito.mock(JsonObject.class);
        Object[] keys = new Object[]{"k1", "k2"};
        Object[] items = new Object[]{"v1"};
        Mockito.when(mismatched.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(keys, items));

        try {
            resolver.callTraverseMap(mismatched);
            fail("Expected JsonIoException for mismatched array lengths");
        } catch (JsonIoException e) {
            // expected
        }

        // ---------- 4. correct balanced map ----------
        JsonObject balanced = Mockito.mock(JsonObject.class);
        Object[] goodKeys = new Object[]{"a", "b"};
        Object[] goodItems = new Object[]{1, 2};
        Mockito.when(balanced.asTwoArrays())
                .thenReturn(new AbstractMap.SimpleEntry<>(goodKeys, goodItems));

        resolver.callTraverseMap(balanced);

        // buildCollection should have been called twice (once for keys, once for items)
        assertEquals("Two collections (keys and items) should have been built", 2, resolver.builtCollections.size());
        assertSame("First built collection should be the keys array", goodKeys, resolver.builtCollections.get(0));
        assertSame("Second built collection should be the items array", goodItems, resolver.builtCollections.get(1));

        // prettyMaps should contain one entry with the json object and the two arrays
        List<Object[]> pm = resolver.getPrettyMaps();
        assertEquals("prettyMaps should contain exactly one entry after a successful traversal", 1, pm.size());
        Object[] entry = pm.get(0);
        assertSame("prettyMaps entry should reference the original JsonObject", balanced, entry[0]);
        assertSame("prettyMaps entry should contain the keys array", goodKeys, entry[1]);
        assertSame("prettyMaps entry should contain the items array", goodItems, entry[2]);
    }
}
