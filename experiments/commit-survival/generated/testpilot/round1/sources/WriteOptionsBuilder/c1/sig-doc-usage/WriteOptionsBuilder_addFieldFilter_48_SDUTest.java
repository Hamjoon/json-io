package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter under a known name
        builder.addFieldFilter("testFilter", mockFilter);

        // Assert: the internal filter map contains the entry we added.
        // The field that stores the map is private; we locate it via reflection.
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        } catch (NoSuchFieldException e) {
            // Some versions use a different name; try the alternative.
            mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilterMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        assertNotNull("Filter map should not be null", filterMap);
        assertTrue("Filter map should contain the added key", filterMap.containsKey("testFilter"));
        assertSame("Filter map should contain the exact filter instance added",
                mockFilter, filterMap.get("testFilter"));
    }
}
