package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returnedBuilder = builder.addFieldFilter("myFilter", mockFilter);

        // Build the WriteOptions instance to inspect its internal state
        Object writeOptions = builder.build(); // WriteOptions is package‑private, use Object

        // Use reflection to obtain the private fieldFilters map from WriteOptions
        Field fieldFiltersField = writeOptions.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(writeOptions);

        // Assert: the builder returned is the same instance (fluent)
        assertSame("addFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Assert: the map is not null and contains the expected entry
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added", mockFilter, fieldFilters.get("myFilter"));
    }
}
