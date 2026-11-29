package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance to inspect the internal map that stores field filters.
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores field filters.
        // The field is declared in WriteOptions (not in the builder).
        Field mapField = WriteOptions.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the map contains the added filter under the correct name.
        assertNotNull("Internal fieldFilters map should not be null", filterMap);
        assertTrue("fieldFilters should contain the added filter name", filterMap.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get(filterName));
    }
}
