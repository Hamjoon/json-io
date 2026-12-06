package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

public class WriteOptionsBuilder_removeFieldFilter_51_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", dummyFilter);

        // Use reflection to obtain the internal fieldFilters map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the filter was added
        assertTrue("Filter should be present after addition", fieldFilters.containsKey("myFilter"));
        assertEquals("Stored filter should be the same instance", dummyFilter, fieldFilters.get("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter map no longer contains the entry
        assertFalse("Filter should be removed after removeFieldFilter call", fieldFilters.containsKey("myFilter"));
    }
}
