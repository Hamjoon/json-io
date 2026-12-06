package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange: create a distinct FieldFilter instance
        final String filterName = "myTestPermanentFilter";
        FieldFilter testFilter = new FieldFilter() {
            @Override
            public boolean accept(Accessor accessor) {
                // simple deterministic logic – accept only static fields (just for illustration)
                return accessor.isStatic();
            }
        };

        // Act: register the filter using the static method under test
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, testFilter);

        // Use reflection to obtain the private static map that holds permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Assert: the map must contain the newly added filter under the correct key
        assertNotNull("Permanent field filter map should not be null after registration", permanentFilters);
        assertTrue("Permanent field filter map should contain the key '" + filterName + "'",
                permanentFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                testFilter, permanentFilters.get(filterName));

        // Clean‑up: remove the test entry so it does not affect other tests
        permanentFilters.remove(filterName);
    }
}
