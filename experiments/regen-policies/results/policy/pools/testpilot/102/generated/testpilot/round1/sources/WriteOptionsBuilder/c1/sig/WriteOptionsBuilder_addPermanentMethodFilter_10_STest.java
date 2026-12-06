package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act – add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // Use reflection to obtain the internal static map that stores permanent method filters.
        // The field name in WriteOptionsBuilder is not part of the public API, so we try the
        // two most likely names (camel‑case and ALL_CAPS) and fail fast if neither exists.
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_METHOD_FILTERS");
        }
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(null);
        assertNotNull("The permanent method filter map should not be null", filterMap);

        // Assert – the map contains the newly added filter under the correct key
        assertTrue("The filter map should contain the key we added", filterMap.containsKey(filterName));
        assertSame("The filter stored in the map should be the same instance we passed",
                mockFilter, filterMap.get(filterName));

        // Clean‑up – remove the test entry so that other tests are not affected
        filterMap.remove(filterName);
    }
}
