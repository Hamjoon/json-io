package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

public class WriteOptionsBuilder_addFieldFilter_50_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions, the fieldFilters map holds the filters
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Verify that the filter was stored with the correct name and instance
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey("myFilter"));
        assertSame("fieldFilters should contain the exact filter instance that was added",
                mockFilter, fieldFilters.get("myFilter"));
    }
}
