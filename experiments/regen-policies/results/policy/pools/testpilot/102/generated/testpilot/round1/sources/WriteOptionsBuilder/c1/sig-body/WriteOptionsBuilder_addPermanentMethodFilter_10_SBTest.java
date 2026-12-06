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
        // Obtain the private static map that holds the permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state for the test
        baseMethodFilters.clear();

        // Create a mock MethodFilter
        MethodFilter firstFilter = Mockito.mock(MethodFilter.class);
        MethodFilter secondFilter = Mockito.mock(MethodFilter.class);

        // Add the first filter
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", firstFilter);
        assertTrue("Map should contain the added filter", baseMethodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the first filter", firstFilter, baseMethodFilters.get("myFilter"));

        // Add another filter with the same name – it should replace the previous one
        WriteOptionsBuilder.addPermanentMethodFilter("myFilter", secondFilter);
        assertTrue("Map should still contain the key after replacement", baseMethodFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the second filter after replacement", secondFilter, baseMethodFilters.get("myFilter"));

        // Clean up after test
        baseMethodFilters.clear();
    }
}
