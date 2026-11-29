package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_traverseMap_11_SBDTest {

    /**
     * Subclass of {@link Resolver} that makes the protected {@code traverseMap}
     * method public and records calls to {@code buildCollection}.
     */
    private static class TestResolver extends Resolver {
        final List<Object[]> builtCollections = new ArrayList<>();

        /** expose the internal list that stores maps awaiting re‑hash */
        List<JsonReader.JsonObject> getMapsToRehash() {
            return super.mapsToRehash;
        }

        /** public wrapper for the protected method under test */
        void callTraverseMap(JsonReader.JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }

        @Override
        protected void buildCollection(Object[] collection) {
            builtCollections.add(collection);
        }
    }

    @Test
    public void testTraverseMap() {
        /* -------------------------------------------------
         *  Scenario 1 – jsonObj not finished
         * ------------------------------------------------- */
        JsonReader.JsonObject jsonObj = Mockito.mock(JsonReader.JsonObject.class);
        // isFinished() returns false the first time
        Mockito.when(jsonObj.isFinished()).thenReturn(false);
        // capture the call to setFinished()
        final boolean[] finishedFlag = new boolean[1];
        Mockito.doAnswer(invocation -> {
            finishedFlag[0] = true;
            return null;
        }).when(jsonObj).setFinished();

        // prepare keys and values arrays
        Object[] keys   = new Object[] { "k1", "k2" };
        Object[] values = new Object[] { "v1", "v2" };
        Map.Entry<Object[], Object[]> entry = new AbstractMap.SimpleEntry<>(keys, values);
        Mockito.when(jsonObj.asTwoArrays()).thenReturn(entry);

        TestResolver resolver = new TestResolver();
        resolver.callTraverseMap(jsonObj);

        // verify that setFinished() was invoked
        assertTrue("setFinished should have been called", finishedFlag[0]);

        // verify that buildCollection was called twice with the exact arrays
        assertEquals("Two collections (keys & values) must be built", 2, resolver.builtCollections.size());
        assertSame("First built collection must be the keys array", keys, resolver.builtCollections.get(0));
        assertSame("Second built collection must be the values array", values, resolver.builtCollections.get(1));

        // verify that the jsonObj was added to the re‑hash list
        assertThat("mapsToRehash must contain the processed JsonObject",
                resolver.getMapsToRehash(), contains(jsonObj));

        /* -------------------------------------------------
         *  Scenario 2 – jsonObj already finished
         * ------------------------------------------------- */
        JsonReader.JsonObject finishedObj = Mockito.mock(JsonReader.JsonObject.class);
        Mockito.when(finishedObj.isFinished()).thenReturn(true);

        TestResolver resolver2 = new TestResolver();
        resolver2.callTraverseMap(finishedObj);

        // No collections should have been built and no re‑hash entry added
        assertTrue("No collections should be built when already finished", resolver2.builtCollections.isEmpty());
        assertTrue("mapsToRehash must stay empty when already finished", resolver2.getMapsToRehash().isEmpty());

        // setFinished() must never be called in this branch
        Mockito.verify(finishedObj, Mockito.never()).setFinished();
    }
}
