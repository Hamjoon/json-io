package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange: create a simple MethodFilter that filters a method named "getSecret"
        // NamedMethodFilter requires the target class and the method name.
        MethodFilter filter = new NamedMethodFilter(Object.class, "getSecret");
        String filterName = "myTestFilter";

        // Act: add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, filter);

        // Use reflection to obtain the private static map that stores permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Assert: the map contains the newly added filter with the correct name and instance
        assertNotNull("The permanent method filter map should not be null", permanentFilters);
        assertTrue("The map should contain the filter name we added", permanentFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance we supplied", filter, permanentFilters.get(filterName));

        // Cleanup: remove the test entry to avoid side‑effects for other tests
        permanentFilters.remove(filterName);
    }
}
