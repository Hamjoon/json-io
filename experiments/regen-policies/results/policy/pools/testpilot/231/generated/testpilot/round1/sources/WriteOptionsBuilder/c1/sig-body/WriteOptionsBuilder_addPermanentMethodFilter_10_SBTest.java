package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SBTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static BASE_METHOD_FILTERS map via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state before the test
        baseMethodFilters.clear();

        // Create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Add the filter using the method under test
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", mockFilter);

        // Verify that the map now contains the entry
        assertTrue("BASE_METHOD_FILTERS should contain the added key", baseMethodFilters.containsKey("myTestFilter"));
        assertEquals("The stored filter should be the same instance that was added",
                mockFilter, baseMethodFilters.get("myTestFilter"));

        // Adding another filter with the same name should replace the previous one
        MethodFilter anotherMock = Mockito.mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", anotherMock);

        assertEquals("The filter should be replaced with the new instance",
                anotherMock, baseMethodFilters.get("myTestFilter"));
        assertEquals("Map size should remain 1 after replacement", 1, baseMethodFilters.size());

        // Clean up after test to avoid side‑effects for other tests
        baseMethodFilters.clear();
    }
}
