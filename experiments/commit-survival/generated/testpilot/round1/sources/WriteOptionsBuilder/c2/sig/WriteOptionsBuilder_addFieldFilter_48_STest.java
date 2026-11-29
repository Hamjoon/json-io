package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        @SuppressWarnings("unchecked")
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter under a specific name
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify the map now contains exactly one entry with the correct key and value
        assertNotNull("Internal fieldFilters map should not be null", filterMap);
        assertEquals("There should be exactly one field filter registered", 1, filterMap.size());
        assertTrue("The map should contain the key 'myFilter'", filterMap.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }
}
