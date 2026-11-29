package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tests for the protected Resolver.traverseMap(JsonObject) method.
 */
public class Resolver_traverseMap_11_SBTest {

    /**
     * Subclass of Resolver that:
     * <ul>
     *   <li>Provides a concrete implementation of the abstract {@code resolveArray} method.</li>
     *   <li>Exposes the private {@code mapsToRehash} field via reflection.</li>
     *   <li>Provides a public wrapper to invoke the protected {@code traverseMap} method.</li>
     * </ul>
     */
    private static class TestResolver extends Resolver {
        /** Concrete stub for the abstract method in {@link Resolver}. */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // Simple stub – just return the list as an array.
            return list.toArray();
        }

        /** Expose the internal {@code mapsToRehash} list (it is private in {@link Resolver}). */
        @SuppressWarnings("unchecked")
        List<JsonObject> getMapsToRehash() {
            try {
                java.lang.reflect.Field f = Resolver.class.getDeclaredField("mapsToRehash");
                f.setAccessible(true);
                return (List<JsonObject>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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

        // Use a Mockito spy so we can verify calls to the protected buildCollection method.
        TestResolver resolver2 = spy(new TestResolver());
        resolver2.callTraverseMap(normalObj);

        // Verify that setFinished() was called.
        verify(normalObj, times(1)).setFinished();

        // Verify that buildCollection was called for both the keys and the items arrays.
        verify(resolver2, times(1)).buildCollection(same(keys));
        verify(resolver2, times(1)).buildCollection(same(items));

        // Verify that the JsonObject was added to mapsToRehash.
        List<JsonObject> rehashList = resolver2.getMapsToRehash();
        assertEquals("mapsToRehash should contain exactly one entry", 1, rehashList.size());
        assertSame("The JsonObject added to mapsToRehash should be the one processed",
                normalObj, rehashList.get(0));
    }
}
