package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;

public class WriteOptionsBuilder_addFieldFilter_50_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the filters are stored there, not in the builder
        WriteOptions options = builder.build();

        // Use reflection to inspect the private field that stores the filters inside WriteOptions
        Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Verify that the map contains the newly added filter
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertThat("fieldFilters should contain the filter name", fieldFilters.keySet(), hasItem("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get("myFilter"));
    }
}
