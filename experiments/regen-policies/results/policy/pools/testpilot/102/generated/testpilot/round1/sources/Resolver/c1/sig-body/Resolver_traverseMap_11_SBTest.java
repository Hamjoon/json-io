package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tests for the protected Resolver.traverseMap(JsonObject) method.
 */
public class Resolver_traverseMap_11_SBTest {

    /**
     * Subclass of Resolver that exposes the protected traverseMap method and records
     * calls to buildCollection as well as the internal mapsToRehash list.
     */
    private static class TestResolver extends Resolver {
        private final List<Object[]> builtCollections = new ArrayList<>();

        @Override
        protected void buildCollection(Object[] arr) {
            // Record the array that would be built.
            builtCollections.add(arr);
        }

        /** Expose the recorded collections for assertions. */
        List<Object[]> getBuiltCollections() {
            return builtCollections;
        }

        /** Expose the internal mapsToRehash list (protected in Resolver). */
        List<JsonObject> getMapsToRehash() {
            return mapsToRehash;
        }

        /** Public wrapper to invoke the protected method under test. */
        void callTraverseMap(JsonObject obj) {
            super.traverseMap(obj);
        }
    }

    @Test
    public void testTraverseMap() {
        // ------------------------------------------------------------
        // Scenario 1: jsonObj.isFinished() == true  -> early return
        // ------------------------------------------------------------
        JsonObject finishedObj = mock(JsonObject.class);
        when(finishedObj.isFinished()).thenReturn(true);

        TestResolver resolver1 = new TestResolver();
        resolver1.callTraverseMap(finishedObj);

        // No collections should have been built and nothing added to mapsToRehash.
        assertTrue("No collections should be built when finished flag is true",
                resolver1.getBuiltCollections().isEmpty());
        assertTrue("mapsToRehash should remain empty when finished flag is true",
                resolver1.getMapsToRehash().isEmpty());

        // ------------------------------------------------------------
        // Scenario 2: jsonObj.isFinished() == false -> normal processing
        // ------------------------------------------------------------
        JsonObject normalObj = mock(JsonObject.class);
        when(normalObj.isFinished()).thenReturn(false);
        // setFinished() is a void method; we just let it do nothing.
        doNothing().when(normalObj).setFinished();

        // Prepare key/value arrays.
        Object[] keys = new Object[] { "key1", "key2" };
        Object[] items = new Object[] { "value1", "value2" };
        Map.Entry<Object[], Object[]> entry = new AbstractMap.SimpleEntry<>(keys, items);
        when(normalObj.asTwoArrays()).thenReturn(entry);

        TestResolver resolver2 = new TestResolver();
        resolver2.callTraverseMap(normalObj);

        // Verify that setFinished() was called.
        verify(normalObj, times(1)).setFinished();

        // Verify that buildCollection was called twice with the correct arrays.
        List<Object[]> built = resolver2.getBuiltCollections();
        assertEquals("Two collections (keys and items) should be built", 2, built.size());
        assertThat("First built collection should be the keys array",
                built.get(0), Matchers.sameInstance(keys));
        assertThat("Second built collection should be the items array",
                built.get(1), Matchers.sameInstance(items));

        // Verify that the JsonObject was added to mapsToRehash.
        List<JsonObject> rehashList = resolver2.getMapsToRehash();
        assertEquals("mapsToRehash should contain exactly one entry", 1, rehashList.size());
        assertSame("The JsonObject added to mapsToRehash should be the one processed",
                normalObj, rehashList.get(0));
    }
}
