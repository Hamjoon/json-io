package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_STest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a fresh builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder (fluent API)
        WriteOptionsBuilder returnedBuilder = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the method should return the same builder instance (fluent)
        assertSame("addFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Build the WriteOptions instance – the filters are stored there, not directly in the builder
        WriteOptions options = builder.build();

        // Use reflection to inspect the private field that stores the filters inside WriteOptions
        try {
            Field fieldFiltersField = WriteOptions.class.getDeclaredField("fieldFilters");
            fieldFiltersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

            // Verify the internal map is not null and contains the expected entry
            assertNotNull("Internal fieldFilters map should not be null", fieldFilters);
            assertTrue("fieldFilters should contain the key 'myFilter'", fieldFilters.containsKey("myFilter"));
            assertSame("The stored filter should be the same instance that was added",
                    mockFilter, fieldFilters.get("myFilter"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing fieldFilters: " + e);
        }
    }
}
