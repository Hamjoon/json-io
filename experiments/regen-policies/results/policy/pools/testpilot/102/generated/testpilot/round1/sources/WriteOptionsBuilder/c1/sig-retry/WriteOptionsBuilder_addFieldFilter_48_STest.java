package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that actually holds the filters
        WriteOptions options = builder.build();

        // Use reflection to inspect the private field that stores the filters inside WriteOptions
        try {
            // The field name in WriteOptions may differ between library versions.
            // Try the most likely names, falling back to a generic search if needed.
            Field field;
            try {
                field = WriteOptions.class.getDeclaredField("fieldFilters");
            } catch (NoSuchFieldException e) {
                // alternative name used in some versions
                field = WriteOptions.class.getDeclaredField("fieldFilterMap");
            }
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) field.get(options);

            assertNotNull("Internal filter map should not be null", filterMap);
            assertEquals("Filter map should contain exactly one entry", 1, filterMap.size());
            assertTrue("Filter map should contain the key 'myFilter'", filterMap.containsKey("myFilter"));
            assertSame("Stored filter should be the same instance that was added",
                    mockFilter, filterMap.get("myFilter"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing fieldFilters: " + e);
        }
    }
}
