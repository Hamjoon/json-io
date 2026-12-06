package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SBDTest {

    /**
     * Subclass of Resolver that records calls to {@code buildCollection}
     * and exposes the {@code mapsToRehash} list for verification.
     */
    private static class TestResolver extends Resolver {
        // Records the arrays passed to buildCollection
        final List<Object[]> builtCollections = new ArrayList<>();

        // Expose the protected mapsToRehash list
        List<JsonObject> getMapsToRehash() {
            return super.mapsToRehash;
        }

        // Public wrapper to invoke the protected traverseMap method
        void invokeTraverseMap(JsonObject obj) {
            super.traverseMap(obj);
        }

        @Override
        protected void buildCollection(Object[] arr) {
            builtCollections.add(arr);
        }
    }

    @Test
    public void testTraverseMap() {
        // Arrange ------------------------------------------------------------
        // Mock a JsonObject that simulates a map with two keys and two values
        JsonObject jsonObj = Mockito.mock(JsonObject.class);

        // The object is not finished initially
        Mockito.when(jsonObj.isFinished()).thenReturn(false);

        // Provide deterministic key/value arrays
        Object[] keys = new Object[] {"key1", "key2"};
        Object[] values = new Object[] {"val1", "val2"};
        Map.Entry<Object[], Object[]> entry = new AbstractMap.SimpleEntry<>(keys, values);
        Mockito.when(jsonObj.asTwoArrays()).thenReturn(entry);

        // No-op for setFinished (the default mock behavior does nothing)
        // ---------------------------------------------------------------

        TestResolver resolver = new TestResolver();

        // Act ----------------------------------------------------------------
        resolver.invokeTraverseMap(jsonObj);

        // Assert -------------------------------------------------------------
        // 1. buildCollection should have been called twice – once for keys, once for values
        assertEquals("buildCollection should be called twice", 2, resolver.builtCollections.size());
        assertArrayEquals("First call should receive the keys array", keys, resolver.builtCollections.get(0));
        assertArrayEquals("Second call should receive the values array", values, resolver.builtCollections.get(1));

        // 2. The JsonObject should be added to the mapsToRehash list
        List<JsonObject> rehashList = resolver.getMapsToRehash();
        assertNotNull("mapsToRehash list should not be null", rehashList);
        assertTrue("mapsToRehash should contain the processed JsonObject", rehashList.contains(jsonObj));

        // 3. Verify that the JsonObject was marked as finished
        Mockito.verify(jsonObj).setFinished();
    }
}
