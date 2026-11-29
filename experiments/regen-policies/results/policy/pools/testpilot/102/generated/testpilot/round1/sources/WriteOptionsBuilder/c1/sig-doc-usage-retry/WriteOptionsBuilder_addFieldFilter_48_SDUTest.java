package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = org.mockito.Mockito.mock(FieldFilter.class);

        // Act: add the filter with a specific name
        builder.addFieldFilter("my-filter", mockFilter);

        // Build the WriteOptions instance – the filters are stored inside this object
        WriteOptions options = builder.build();

        // Use reflection to obtain the private field that stores the filters in WriteOptions
        Field filtersField = WriteOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filtersMap = (Map<String, FieldFilter>) filtersField.get(options);

        // Assert: the map contains exactly the filter we added
        assertNotNull("fieldFilters map should not be null", filtersMap);
        assertEquals("There should be exactly one filter registered", 1, filtersMap.size());
        assertTrue("The filter name should be present", filtersMap.containsKey("my-filter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filtersMap.get("my-filter"));
    }
}
