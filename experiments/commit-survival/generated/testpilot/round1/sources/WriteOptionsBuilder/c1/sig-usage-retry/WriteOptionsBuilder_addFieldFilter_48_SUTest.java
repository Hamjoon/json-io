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

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that actually holds the filters
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the filters inside WriteOptions
        Field mapField = WriteOptions.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(options);

        // Verify the map is not null and contains the expected entry
        assertNotNull("Internal fieldFilters map should not be null", filterMap);
        assertEquals("There should be exactly one filter registered", 1, filterMap.size());
        assertTrue("Filter map should contain the key 'myFilter'", filterMap.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }
}
