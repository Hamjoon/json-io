package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#removeFieldFilter(String)}.
 */
public class WriteOptionsBuilder_removeFieldFilter_49_SBDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange: create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = Mockito.mock(FieldFilter.class);
        builder.addFieldFilter("myFilter", dummyFilter);

        // Use reflection to obtain the internal fieldFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a Map<String, FieldFilter> called fieldFilters
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the filter was added
        assertTrue("Filter should be present after addFieldFilter", fieldFilters.containsKey("myFilter"));
        assertSame("Stored filter should be the same instance", dummyFilter, fieldFilters.get("myFilter"));

        // Act: remove the filter by name
        builder.removeFieldFilter("myFilter");

        // Assert: the filter is no longer present in the map
        assertFalse("Filter should be removed after removeFieldFilter", fieldFilters.containsKey("myFilter"));
    }
}
