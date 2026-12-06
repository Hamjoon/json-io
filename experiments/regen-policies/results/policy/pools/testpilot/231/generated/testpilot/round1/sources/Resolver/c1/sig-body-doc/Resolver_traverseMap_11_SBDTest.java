package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected {@code Resolver#traverseMap(JsonObject)} method.
 * The test uses a concrete subclass of {@code Resolver} that exposes the
 * protected {@code traverseMap} method and records calls to the
 * {@code buildCollection} hook as well as the internal {@code mapsToRehash}
 * list.
 */
public class Resolver_traverseMap_11_SBDTest {

    /**
     * A thin wrapper around {@link Resolver} that makes the protected
     * {@code traverseMap} method public and records the arguments passed to
     * {@code buildCollection}. It also provides access to the internal
     * {@code mapsToRehash} list for verification.
     */
    private static class TestResolver extends Resolver {
        // Records each array passed to buildCollection in order.
        final List<Object[]> builtCollections = new ArrayList<>();

        // Expose the internal list that stores JsonObjects awaiting re‑hash.
        List<JsonObject> getMapsToRehash() {
            return super.mapsToRehash;
        }

        // Public entry point for the protected method under test.
        void invokeTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        @Override
        protected void buildCollection(Object[] arr) {
            // Record the array for later assertions.
            builtCollections.add(arr);
        }
    }

    @Test
    public void testTraverseMap() {
        // ----- Arrange -------------------------------------------------------
        // Prepare key and value arrays that mimic the internal representation
        // of a map in JsonObject.
        Object[] keys   = new Object[] { "firstKey", "secondKey" };
        Object[] values = new Object[] { 10, 20 };

        // JsonObject is a concrete class in the library; we mock it because
        // we only need the behaviour of its public methods/fields used by
        // traverseMap. The boolean field `isFinished` defaults to false,
        // which matches the "not yet processed" state.
        JsonObject mockJson = Mockito.mock(JsonObject.class);

        // asTwoArrays() must return a Map.Entry whose key is the keys array
        // and whose value is the values array.
        Map.Entry<Object[], Object[]> entry =
                new AbstractMap.SimpleEntry<>(keys, values);
        Mockito.when(mockJson.asTwoArrays()).thenReturn(entry);

        // setFinished() is a void method; we let the mock do nothing.
        Mockito.doNothing().when(mockJson).setFinished();

        // ----- Act -----------------------------------------------------------
        TestResolver resolver = new TestResolver();
        resolver.invokeTraverseMap(mockJson);

        // ----- Assert --------------------------------------------------------
        // 1. The resolver should have called buildCollection twice: first with
        //    the keys array, then with the values array.
        assertEquals("Two collections should have been built", 2, resolver.builtCollections.size());
        assertSame("First built collection should be the keys array", keys, resolver.builtCollections.get(0));
        assertSame("Second built collection should be the values array", values, resolver.builtCollections.get(1));

        // 2. The JsonObject should have been added to the internal mapsToRehash list.
        List<JsonObject> rehashList = resolver.getMapsToRehash();
        assertThat("mapsToRehash should contain the processed JsonObject",
                rehashList, Matchers.contains(mockJson));

        // 3. Verify that setFinished() was invoked exactly once.
        Mockito.verify(mockJson, Mockito.times(1)).setFinished();

        // 4. Verify that asTwoArrays() was invoked exactly once.
        Mockito.verify(mockJson, Mockito.times(1)).asTwoArrays();
    }
}
